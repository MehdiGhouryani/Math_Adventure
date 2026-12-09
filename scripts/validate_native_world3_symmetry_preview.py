#!/usr/bin/env python3
"""Static guard for the isolated World 3 Section 12 page 83 horizontal-symmetry QA preview."""
from __future__ import annotations

import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LESSON = ROOT / "docs/curriculum/vertical_slices/world-3-section-12/g1-world3-number-grid-mirror-001"
CANDIDATES = LESSON / "ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = LESSON / "STAGE_MAP_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3NumberGridMirrorVerticalSliceScreen.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
RENDERER = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/activities/GeometryActivityRenderers.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3NumberGridMirrorVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
DOC = LESSON / "PAGE_83_SYMMETRY_QA_PREVIEW_V0.1_FA.md"

EXPECTED_STAGES = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
EXPECTED_ACTIVITIES = {
    "g1-world3-number-grid-mirror-001-a1": "visual_representation",
    "g1-world3-number-grid-mirror-001-a2": "language_symbol",
    "g1-world3-number-grid-mirror-001-a3": "guided_practice",
    "g1-world3-number-grid-mirror-001-a4": "learning_transfer",
}
EXPECTED_COMPONENTS = [
    "SymmetryBoard", "SymmetryCell", "AxisLine", "UndoResetControls",
    "ProgressiveHintPanel", "FeedbackPanel",
]


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def string_list(block: str, field: str) -> list[str]:
    match = re.search(re.escape(field) + r" = listOf\((.*?)\)", block, re.DOTALL)
    if not match:
        fail("Compose SymmetryTask missing " + field)
    return re.findall(r'"([^"]+)"', match.group(1))


def integer(block: str, field: str) -> int:
    match = re.search(re.escape(field) + r" = (\d+)", block)
    if not match:
        fail("Compose SymmetryTask missing " + field)
    return int(match.group(1))


def main() -> None:
    candidates = load(CANDIDATES)
    stage_map = load(STAGE_MAP)
    pack = load(PACK)
    screen = SCREEN.read_text(encoding="utf-8")
    nav = NAV.read_text(encoding="utf-8")
    renderer = RENDERER.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")
    workflow = WORKFLOW.read_text(encoding="utf-8")
    doc = DOC.read_text(encoding="utf-8")

    if candidates.get("status") != "design_draft_not_for_production" or stage_map.get("status") != "design_draft_not_for_production":
        fail("Candidate and StageMap must remain Draft-only")
    lesson_id = "g1-world3-number-grid-mirror-001"
    if candidates.get("lessonId") != stage_map.get("lessonId") or candidates.get("lessonId") != lesson_id:
        fail("lesson ID mismatch")
    stages = stage_map.get("stages", [])
    if [stage.get("key") for stage in stages] != EXPECTED_STAGES or [stage.get("step") for stage in stages] != list(range(1, 8)):
        fail("canonical seven-stage order mismatch")
    if stage_map.get("skillIds") != ["MA-G1-GEO-004"]:
        fail("page 83 symmetry Skill scope mismatch")

    expected_stage_links = {
        "story": [], "hands_on": [],
        "visual_model": ["g1-world3-number-grid-mirror-001-a1"],
        "math_symbol": ["g1-world3-number-grid-mirror-001-a2"],
        "guided_practice": ["g1-world3-number-grid-mirror-001-a3"],
        "transfer": ["g1-world3-number-grid-mirror-001-a4"],
        "evidence": [],
    }
    for stage in stages:
        if stage.get("activityIds", []) != expected_stage_links[stage["key"]]:
            fail("StageMap Activity order mismatch at " + stage["key"])

    activities = {item.get("activityId"): item for item in candidates.get("activities", [])}
    if set(activities) != set(EXPECTED_ACTIVITIES) or len(activities) != 4:
        fail("expected four unique page 83 symmetry Activities")

    for activity_id, stage_id in EXPECTED_ACTIVITIES.items():
        activity = activities[activity_id]
        if activity.get("stageId") != stage_id or activity.get("skillIds") != ["MA-G1-GEO-004"]:
            fail(activity_id + ": Stage/Skill mapping mismatch")
        if activity.get("interaction", {}).get("type") != "symmetry_complete":
            fail(activity_id + ": expected symmetry_complete interaction")
        if activity["interaction"].get("responseMode") != "tap_select":
            fail(activity_id + ": response mode mismatch")
        source = activity.get("sourceTrace", {})
        if source.get("sectionNumbers") != [12] or source.get("printedPages") != [83]:
            fail(activity_id + ": page-level Source Trace mismatch")
        if "هنوز" not in source.get("note", ""):
            fail(activity_id + ": Source Trace must remain unverified")
        if [hint.get("level") for hint in activity.get("hints", [])] != [1, 2]:
            fail(activity_id + ": progressive two-level hints required")
        if activity.get("evidence", {}).get("masteryPolicyVersion") is not None:
            fail(activity_id + ": no mastery policy may be assigned")
        if activity.get("componentIds") != EXPECTED_COMPONENTS:
            fail(activity_id + ": Candidate component IDs differ from native symmetry board wiring")

        prompt = activity["interaction"]["promptData"]
        answer = activity["answerKey"]["expected"]
        if prompt.get("rows") != 7 or prompt.get("columns") != 7:
            fail(activity_id + ": expected 7x7 mirror grid")
        if prompt.get("axisOrientation") != "horizontal" or prompt.get("axisIndex") != 3:
            fail(activity_id + ": horizontal centre axis mismatch")
        given = prompt.get("givenCells", [])
        selectable = prompt.get("selectableCells", [])
        if not given or len(given) != len(set(given)) or len(selectable) != len(set(selectable)):
            fail(activity_id + ": duplicate or missing grid cell IDs")
        expected_reflection = set()
        for cell in given:
            match = re.fullmatch(r"r(\d+)c(\d+)", cell)
            if not match:
                fail(activity_id + ": invalid given cell " + str(cell))
            row, column = map(int, match.groups())
            if row not in range(3) or column not in range(7):
                fail(activity_id + ": given cell must be above the horizontal axis")
            expected_reflection.add(f"r{6 - row}c{column}")
        if not isinstance(answer, list) or set(answer) != expected_reflection or len(answer) != len(expected_reflection):
            fail(activity_id + ": answer is not the exact horizontal reflection")
        if not set(answer).issubset(set(selectable)):
            fail(activity_id + ": expected mirror cells are not selectable")
        if prompt.get("selectionLimit") != len(expected_reflection):
            fail(activity_id + ": selection limit differs from reflected cell count")

        # Assert the Compose SymmetryTask is copied exactly from Candidate.
        match = re.search(
            r'SymmetryTask\(\s*activityId = "' + re.escape(activity_id) + r'",(.*?)\n    \)',
            screen,
            re.DOTALL,
        )
        if not match:
            fail(activity_id + ": native screen task missing")
        block = match.group(1)
        if integer(block, "rows") != 7 or integer(block, "columns") != 7:
            fail(activity_id + ": Compose grid dimensions differ from Candidate")
        if integer(block, "axisIndex") != 3 or integer(block, "selectionLimit") != len(answer):
            fail(activity_id + ": Compose axis/selection limit differs from Candidate")
        axis_match = re.search(r'axisOrientation = "([^"]+)"', block)
        if not axis_match or axis_match.group(1) != "horizontal":
            fail(activity_id + ": Compose axis orientation differs from Candidate")
        for field in ("givenCells", "selectableCells", "expectedCells"):
            if string_list(block, field) != prompt["givenCells" if field == "givenCells" else "selectableCells" if field == "selectableCells" else ""] if False else []:
                pass
        if string_list(block, "givenCells") != prompt["givenCells"]:
            fail(activity_id + ": Compose given cells differ from Candidate")
        if string_list(block, "selectableCells") != prompt["selectableCells"]:
            fail(activity_id + ": Compose selectable cells differ from Candidate")
        if string_list(block, "expectedCells") != answer:
            fail(activity_id + ": Compose expected cells differ from Candidate")

    active_ids = {
        activity["activityId"]
        for lesson in pack.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    if set(activities) & active_ids:
        fail("Draft symmetry Activity leaked into active Pilot Pack")
    if len(pack.get("lessons", [])) != 7 or sum(len(item.get("activities", [])) for item in pack["lessons"]) != 41:
        fail("active Pilot Pack lesson/activity counts changed")

    for token in (
        "LessonStageScaffold(",
        "WORLD3_SYMMETRY_STAGE_COUNT = 7",
        "SymmetryBoard(",
        "evaluateUniqueTouchSet(",
        "selectedCellIds.dropLast(1)",
        "SymmetryEvidenceStage(",
    ):
        if token not in screen:
            fail("native page 83 symmetry screen missing " + token)
    if "internal fun SymmetryBoard(" not in renderer:
        fail("native SymmetryBoard renderer is missing")
    if any(token in screen for token in ("MathAdventureDatabase", "PilotProgressRepository", "androidx.room")):
        fail("QA preview must not write Room or Pilot Progress")

    route = 'const val WORLD3_NUMBER_GRID_MIRROR_VERTICAL_SLICE = "world3-number-grid-mirror-page83-preview"'
    if route not in nav or "composable(AppRoute.WORLD3_NUMBER_GRID_MIRROR_VERTICAL_SLICE)" not in nav:
        fail("QA-only page 83 symmetry navigation route missing")
    if "World3NumberGridMirrorVerticalSliceScreen(onExit" not in nav:
        fail("page 83 symmetry route does not open its screen")
    if "navController.navigate(AppRoute.WORLD3_NUMBER_GRID_MIRROR_VERTICAL_SLICE)" in nav:
        fail("page 83 symmetry preview must not be linked from Home")
    home = nav.split("composable(AppRoute.HOME)", 1)[1].split("composable(AppRoute.LESSON_INTRO)", 1)[0]
    if "WORLD3_NUMBER_GRID_MIRROR_VERTICAL_SLICE" in home:
        fail("page 83 symmetry preview leaked into Home")

    for token in (
        "offlinePaperFoldMustBeAcknowledgedBeforeDigitalReflection",
        "page83CompletesFourAuthoredHorizontalMirrorTasksAndReviewsEvidence",
        "anIncorrectMirrorCellCanBeUndoneAndReplaced",
        "progressiveHintsDoNotUnlockAnIncompleteMirror",
    ):
        if token not in test:
            fail("Compose test coverage missing " + token)
    if "validate_native_world3_symmetry_preview.py" not in workflow:
        fail("Contracts hook missing for page 83 symmetry")
    if "design_draft_not_for_production" not in doc or "Room v5" not in doc:
        fail("QA documentation must state Draft and Runtime isolation")

    print("NATIVE WORLD 3 PAGE 83 SYMMETRY QA PREVIEW: PASS")
    print("- Four page-traced Draft Activities remain outside the active Pilot Pack.")
    print("- Every answer is the exact horizontal reflection on the same column at equal distance from the axis.")
    print("- The four Compose tasks match the Candidate given, selectable and expected cell sets.")
    print("- No Room, Pilot Progress, Release or active Activity IDs are changed.")


if __name__ == "__main__":
    main()
