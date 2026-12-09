#!/usr/bin/env python3
"""Static guard for the isolated World 3 Section 12 page 83 number-grid QA preview."""
from __future__ import annotations

import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LESSON = ROOT / "docs/curriculum/vertical_slices/world-3-section-12/g1-world3-number-grid-nine-001"
CANDIDATES = LESSON / "ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = LESSON / "STAGE_MAP_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3NumberGridNineVerticalSliceScreen.kt"
RENDERER = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3NumberGridNineVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
DOC = LESSON / "PAGE_83_NUMBER_GRID_QA_PREVIEW_V0.1_FA.md"

EXPECTED_STAGES = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
EXPECTED_ACTIVITIES = {
    "g1-world3-number-grid-nine-001-a1": ("visual_representation", 1),
    "g1-world3-number-grid-nine-001-a2": ("language_symbol", 4),
    "g1-world3-number-grid-nine-001-a3": ("guided_practice", 4),
    "g1-world3-number-grid-nine-001-a4": ("learning_transfer", 4),
}


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def validate_grid(activity_id: str, prompt: dict, answer: object) -> None:
    cells = prompt.get("cells", [])
    if len(cells) != 81 or any(not isinstance(value, int) or value not in range(10) for value in cells):
        fail(activity_id + ": grid must contain exactly 81 values from 0 to 9")

    rows = [cells[index * 9:(index + 1) * 9] for index in range(9)]
    columns = [[rows[row][column] for row in range(9)] for column in range(9)]

    if any(row.count(0) != 1 for row in rows) or any(column.count(0) != 1 for column in columns):
        fail(activity_id + ": every row and column must contain exactly one blank")

    def unique_nonzero(values: list[int]) -> bool:
        visible = [value for value in values if value != 0]
        return len(visible) == len(set(visible))

    if any(not unique_nonzero(row) for row in rows) or any(not unique_nonzero(column) for column in columns):
        fail(activity_id + ": repeated number in a row or column")

    for block_row in range(3):
        for block_column in range(3):
            block = [
                rows[block_row * 3 + row_offset][block_column * 3 + column_offset]
                for row_offset in range(3)
                for column_offset in range(3)
            ]
            if not unique_nonzero(block):
                fail(activity_id + ": repeated number in a 3x3 block")

    target = prompt.get("targetCellIndex", -1)
    if not isinstance(target, int) or target not in range(81) or cells[target] != 0:
        fail(activity_id + ": target cell must identify a blank cell")

    row_index, column_index = divmod(target, 9)
    target_row = set(rows[row_index])
    target_column = {rows[row][column_index] for row in range(9)}
    block = {
        rows[(row_index // 3) * 3 + row_offset][(column_index // 3) * 3 + column_offset]
        for row_offset in range(3)
        for column_offset in range(3)
    }
    possible = set(range(1, 10)) - target_row - target_column - block
    if len(possible) != 1 or possible != {answer}:
        fail(activity_id + ": target answer must be unique across row, column and 3x3 block")

    if prompt.get("answerOptions") != list(range(1, 10)):
        fail(activity_id + ": answer options must be 1 through 9")


def main() -> None:
    candidates = load(CANDIDATES)
    stage_map = load(STAGE_MAP)
    pack = load(PACK)
    screen = SCREEN.read_text(encoding="utf-8")
    renderer = RENDERER.read_text(encoding="utf-8")
    nav = NAV.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")
    workflow = WORKFLOW.read_text(encoding="utf-8")
    doc = DOC.read_text(encoding="utf-8")

    if candidates.get("status") != "design_draft_not_for_production" or stage_map.get("status") != "design_draft_not_for_production":
        fail("Candidate and StageMap must remain Draft-only")
    if candidates.get("lessonId") != stage_map.get("lessonId") or candidates.get("lessonId") != "g1-world3-number-grid-nine-001":
        fail("lesson ID mismatch")
    stages = stage_map.get("stages", [])
    if [stage.get("key") for stage in stages] != EXPECTED_STAGES or [stage.get("step") for stage in stages] != list(range(1, 8)):
        fail("canonical seven-stage order mismatch")
    if stage_map.get("skillIds") != ["MA-G1-PAT-002"]:
        fail("page 83 number grid Skill scope mismatch")

    expected_stage_links = {
        "story": [],
        "hands_on": [],
        "visual_model": ["g1-world3-number-grid-nine-001-a1"],
        "math_symbol": ["g1-world3-number-grid-nine-001-a2"],
        "guided_practice": ["g1-world3-number-grid-nine-001-a3"],
        "transfer": ["g1-world3-number-grid-nine-001-a4"],
        "evidence": [],
    }
    for stage in stages:
        if stage.get("activityIds", []) != expected_stage_links[stage["key"]]:
            fail("StageMap Activity order mismatch at " + stage["key"])

    activities = {item.get("activityId"): item for item in candidates.get("activities", [])}
    if set(activities) != set(EXPECTED_ACTIVITIES) or len(activities) != 4:
        fail("expected four unique page 83 number-grid Activities")

    for activity_id, (stage_id, expected_answer) in EXPECTED_ACTIVITIES.items():
        activity = activities[activity_id]
        if activity.get("stageId") != stage_id or activity.get("skillIds") != ["MA-G1-PAT-002"]:
            fail(activity_id + ": Stage/Skill mapping mismatch")
        if activity.get("interaction", {}).get("type") != "number_grid_complete":
            fail(activity_id + ": expected number_grid_complete interaction")
        if activity.get("answerKey", {}).get("evaluationType") != "numeric_value" or activity["answerKey"].get("expected") != expected_answer:
            fail(activity_id + ": numeric_value answer key or expected value mismatch")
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
        expected_components = ["ActivityPromptRenderer", "NumberGridCompleteBoard", "NumberOptions", "ProgressiveHintPanel", "FeedbackPanel"]
        if activity.get("componentIds") != expected_components:
            fail(activity_id + ": Candidate component IDs differ from native renderer wiring")
        validate_grid(activity_id, activity["interaction"]["promptData"], activity["answerKey"]["expected"])

    # Assert the Compose task data is copied exactly from the authored Candidate puzzles.
    for activity_id, activity in activities.items():
        task_pattern = re.compile(
            r'NumberGridTask\(\s*activityId = "' + re.escape(activity_id) +
            r'",\s*cells = listOf\((.*?)\),\s*targetCellIndex = (\d+),\s*expectedNumber = (\d+),',
            re.DOTALL,
        )
        match = task_pattern.search(screen)
        if not match:
            fail(activity_id + ": native screen task missing")
        kotlin_cells = [int(value) for value in re.findall(r"\d+", match.group(1))]
        prompt = activity["interaction"]["promptData"]
        if kotlin_cells != prompt["cells"] or int(match.group(2)) != prompt["targetCellIndex"]:
            fail(activity_id + ": Compose board cells/target differ from Candidate")
        if int(match.group(3)) != activity["answerKey"]["expected"]:
            fail(activity_id + ": Compose board expected answer differs from Candidate")

    active_ids = {
        activity["activityId"]
        for lesson in pack.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    if set(activities) & active_ids:
        fail("Draft number-grid Activity leaked into active Pilot Pack")
    if len(pack.get("lessons", [])) != 7 or sum(len(item.get("activities", [])) for item in pack["lessons"]) != 41:
        fail("active Pilot Pack lesson/activity counts changed")

    for token in (
        "LessonStageScaffold(",
        "WORLD3_NUMBER_GRID_STAGE_COUNT = 7",
        "ActivityPrompt.NumberGridComplete(",
        "ActivityPromptRenderer(",
        "evaluateSelectedTotal",
        "NumberGridEvidenceStage(",
        "Room v5",
    ):
        if token not in screen:
            fail("native page 83 screen missing " + token)
    if "NumberGridCompleteBoard(" not in renderer:
        fail("native ActivityPromptRenderer is not wired to NumberGridCompleteBoard")
    if any(token in screen for token in ("MathAdventureDatabase", "PilotProgressRepository", "androidx.room")):
        fail("QA preview must not write Room or Pilot Progress")

    route = 'const val WORLD3_NUMBER_GRID_NINE_VERTICAL_SLICE = "world3-number-grid-nine-page83-preview"'
    if route not in nav or "composable(AppRoute.WORLD3_NUMBER_GRID_NINE_VERTICAL_SLICE)" not in nav:
        fail("QA-only page 83 navigation route missing")
    if "World3NumberGridNineVerticalSliceScreen(onExit" not in nav:
        fail("page 83 route does not open its screen")
    if "navController.navigate(AppRoute.WORLD3_NUMBER_GRID_NINE_VERTICAL_SLICE)" in nav:
        fail("page 83 preview must not be linked from Home")
    home = nav.split("composable(AppRoute.HOME)", 1)[1].split("composable(AppRoute.LESSON_INTRO)", 1)[0]
    if "WORLD3_NUMBER_GRID_NINE_VERTICAL_SLICE" in home:
        fail("page 83 preview leaked into Home")

    for token in (
        "offlineHandsOnMustBeAcknowledgedBeforeNumberGridActivity",
        "page83CompletesFourAuthoredNineByNinePuzzlesAndReviewsEvidence",
        "progressiveHintsDoNotUnlockAnUnansweredNumberGrid",
    ):
        if token not in test:
            fail("Compose test coverage missing " + token)
    if "validate_native_world3_number_grid_preview.py" not in workflow:
        fail("Contracts hook missing for page 83 number grid")
    if "design_draft_not_for_production" not in doc or "Room v5" not in doc:
        fail("QA documentation must state Draft and Runtime isolation")

    print("NATIVE WORLD 3 PAGE 83 NUMBER-GRID QA PREVIEW: PASS")
    print("- Four page-traced Draft Activities remain outside the active Pilot Pack.")
    print("- Each 9x9 grid has one blank per row/column and a unique answer across row, column and 3x3 block.")
    print("- The four Compose tasks match the Candidate cell arrays, targets and answers exactly.")
    print("- No Room, Pilot Progress, Release or active Activity IDs are changed.")


if __name__ == "__main__":
    main()
