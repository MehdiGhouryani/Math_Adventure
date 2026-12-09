#!/usr/bin/env python3
"""Validate the isolated native QA preview for World 3 printed page 89 vertical symmetry."""
from __future__ import annotations

import json
import re
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
LESSON_ID = "g1-world3-axis-symmetry-001"
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-13" / LESSON_ID
CANDIDATES = BASE / "ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = BASE / "STAGE_MAP_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
CURRICULUM = ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json"
GRAPH = ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3VerticalSymmetryVerticalSliceScreen.kt"
BOARD = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/activities/GeometryActivityRenderers.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3VerticalSymmetryVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
DOC = BASE / "PAGE_89_NATIVE_QA_PREVIEW_V0.1_FA.md"

SKILL = "MA-G1-GEO-004"
CANONICAL = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
COMPONENTS = ["SymmetryBoard", "OutlinedButton", "FeedbackNotice"]
GIVEN = {
    LESSON_ID + "-a1": ["r0c2", "r1c1", "r2c2", "r3c0", "r4c1"],
    LESSON_ID + "-a2": ["r0c0", "r0c2", "r1c1", "r2c0", "r3c2", "r4c0"],
    LESSON_ID + "-a3": ["r0c1", "r1c0", "r1c2", "r2c1", "r3c0", "r3c2", "r4c1"],
    LESSON_ID + "-a4": ["r0c0", "r0c2", "r1c1", "r2c0", "r2c2", "r3c1", "r4c0", "r4c2"],
}


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def mirror(cell_id: str) -> str:
    row, col = cell_id.split("c")
    return f"{row}c{6 - int(col)}"


def task_block(screen: str, activity_id: str) -> str:
    pattern = re.compile(
        r'VerticalSymmetryTask\(\s*activityId = "' + re.escape(activity_id) +
        r'",(?P<body>.*?)\n    \),',
        re.DOTALL,
    )
    match = pattern.search(screen)
    if not match:
        fail(activity_id + ": native Compose symmetry task is missing")
    return match.group("body")


def string_list(body: str, field: str, activity_id: str) -> list[str]:
    match = re.search(
        r"\b" + re.escape(field) + r" = listOf\((?P<items>.*?)\)",
        body,
        re.DOTALL,
    )
    if not match:
        fail(activity_id + ": native " + field + " is missing")
    return re.findall(r'"([^"]+)"', match.group("items"))


def string_field(body: str, field: str, activity_id: str) -> str:
    match = re.search(r'\b' + re.escape(field) + r' = "([^"]+)"', body)
    if not match:
        fail(activity_id + ": native " + field + " is missing")
    return match.group(1)


def main() -> None:
    activity_schema = Draft202012Validator(load(ROOT / "contracts/activity.schema.json"))
    stage_schema = Draft202012Validator(load(ROOT / "contracts/lesson-stage-map.schema.json"))
    candidate = load(CANDIDATES)
    stage_map = load(STAGE_MAP)
    pack = load(PACK)
    curriculum = load(CURRICULUM)
    graph = load(GRAPH)
    screen = SCREEN.read_text(encoding="utf-8")
    board = BOARD.read_text(encoding="utf-8")
    nav = NAV.read_text(encoding="utf-8")
    tests = TEST.read_text(encoding="utf-8")
    workflow = WORKFLOW.read_text(encoding="utf-8")
    doc = DOC.read_text(encoding="utf-8")

    if candidate.get("status") != "design_draft_not_for_production":
        fail("Candidate must remain Draft-only")
    if stage_map.get("status") != "design_draft_not_for_production":
        fail("StageMap must remain Draft-only")
    if candidate.get("lessonId") != LESSON_ID or stage_map.get("lessonId") != LESSON_ID:
        fail("Lesson ID mismatch")
    if stage_map.get("source", {}).get("sectionNumbers") != [13] or stage_map.get("source", {}).get("printedPages") != [88, 89]:
        fail("StageMap source must preserve page 88 context and page 89 lesson")
    if set(stage_map.get("skillIds", [])) != {SKILL}:
        fail("StageMap must contain only GEO-004")

    section = next((item for item in curriculum["sections"] if item.get("sectionNumber") == 13), None)
    if section is None or SKILL not in section.get("skillIds", []):
        fail("Curriculum Map Section 13 must include GEO-004")
    graph_skills = {item["skillId"]: item for item in graph["skills"]}
    if SKILL not in graph_skills or 13 not in graph_skills[SKILL].get("relatedSections", []):
        fail("Skill Graph GEO-004 must relate to Section 13")

    stage_errors = list(stage_schema.iter_errors(stage_map))
    if stage_errors:
        fail("StageMap schema: " + stage_errors[0].message)
    stages = stage_map.get("stages", [])
    if [item.get("key") for item in stages] != CANONICAL or [item.get("step") for item in stages] != list(range(1, 8)):
        fail("Canonical seven-stage order mismatch")

    expected_roles = {
        "story": [],
        "hands_on": [],
        "visual_model": [LESSON_ID + "-a1"],
        "math_symbol": [LESSON_ID + "-a2"],
        "guided_practice": [LESSON_ID + "-a3"],
        "transfer": [LESSON_ID + "-a4"],
        "evidence": [],
    }
    mapped = []
    for stage in stages:
        ids = stage.get("activityIds", [])
        if ids != expected_roles[stage["key"]]:
            fail("Stage-to-Activity mapping mismatch at " + stage["key"])
        roles = {role.get("activityId"): set(role.get("skillIds", [])) for role in stage.get("activityRoles", [])}
        if set(roles) != set(ids):
            fail("Activity roles incomplete at " + stage["key"])
        if stage["key"] in {"story", "hands_on", "evidence"} and ids:
            fail("Non-scored Stage contains a digital Activity")
        if ids and any(skill_ids != {SKILL} for skill_ids in roles.values()):
            fail("Only GEO-004 can be mapped to page 89 symmetry Activities")
        mapped.extend(ids)
    if sorted(mapped) != sorted(GIVEN) or len(mapped) != 4:
        fail("Each page-89 Activity must map to exactly one Stage")

    hands_on = stages[1]
    if "عمودی" not in hands_on.get("experienceFa", ""):
        fail("Hands-on stage must fold the paper on a vertical axis")
    if "offline_manipulative" not in str(hands_on.get("interaction", {})):
        fail("Paper folding must remain offline and must not create a digital Attempt")
    for key in ("visual_model", "math_symbol", "guided_practice", "transfer"):
        components = set(next(stage for stage in stages if stage["key"] == key).get("components", []))
        if not {"SymmetryBoard", "OutlinedButton", "FeedbackNotice"}.issubset(components):
            fail("StageMap component trace differs from native QA screen at " + key)

    activities = candidate.get("activities", [])
    by_id = {item.get("activityId"): item for item in activities}
    if set(by_id) != set(GIVEN) or len(activities) != 4:
        fail("Exactly four page-89 vertical symmetry Activities are required")

    runtime_ids = {
        activity["activityId"]
        for lesson in pack.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    if len(pack.get("lessons", [])) != 7:
        fail("Active Pilot Pack lesson count changed")
    if sum(len(lesson.get("activities", [])) for lesson in pack["lessons"]) != 41:
        fail("Active Pilot Pack Activity count changed")

    for activity_id, given in GIVEN.items():
        activity = by_id[activity_id]
        errors = list(activity_schema.iter_errors(activity))
        if errors:
            fail(activity_id + " Activity schema: " + errors[0].message)
        if set(activity.get("skillIds", [])) != {SKILL}:
            fail(activity_id + " Skill scope mismatch")
        if activity.get("componentIds") != COMPONENTS:
            fail(activity_id + " component trace differs from native SymmetryBoard screen")
        interaction = activity.get("interaction", {})
        if interaction.get("type") != "symmetry_complete" or interaction.get("responseMode") != "tap_select":
            fail(activity_id + " must use the existing tap-select symmetry interaction")
        prompt = interaction.get("promptData", {})
        if (prompt.get("rows"), prompt.get("columns"), prompt.get("axisOrientation"), prompt.get("axisIndex")) != (7, 7, "vertical", 3):
            fail(activity_id + " must use a centered vertical axis on a 7x7 grid")
        if prompt.get("givenCells") != given:
            fail(activity_id + " givenCells differ from the authored task")
        expected = [mirror(cell) for cell in given]
        if activity.get("answerKey", {}).get("evaluationType") != "unique_selection" or activity["answerKey"].get("expected") != expected:
            fail(activity_id + " answer must be the exact same-row reflection across the vertical axis")
        selectable = prompt.get("selectableCells", [])
        if len(selectable) != len(set(selectable)) or not set(expected).issubset(set(selectable)):
            fail(activity_id + " selectableCells must include every unique reflected cell")
        if any(int(cell.split("c")[1]) < 4 for cell in selectable):
            fail(activity_id + " selectable cells must remain right of the vertical axis")
        if any(int(cell.split("c")[1]) > 2 for cell in given):
            fail(activity_id + " given cells must remain left of the vertical axis")
        if prompt.get("selectionLimit") != len(expected):
            fail(activity_id + " selectionLimit mismatch")
        if [hint.get("level") for hint in activity.get("hints", [])] != [1, 2]:
            fail(activity_id + " requires two progressive hints")
        trace = activity.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [13] or trace.get("printedPages") != [89]:
            fail(activity_id + " Source Trace must be exact page 89")
        note = trace.get("note", "")
        if "چاپ ۱۴۰۵" not in note or "هنوز" not in note:
            fail(activity_id + " Source Trace must disclose unresolved official source review")
        if activity_id in runtime_ids:
            fail(activity_id + " Draft Activity leaked into active Pilot Pack")

        body = task_block(screen, activity_id)
        if string_list(body, "givenCells", activity_id) != given:
            fail(activity_id + " native given cells differ from Candidate")
        if string_list(body, "expectedCells", activity_id) != expected:
            fail(activity_id + " native expected cells differ from the exact reflection")
        if string_list(body, "selectableCells", activity_id) != selectable:
            fail(activity_id + " native selectable cells differ from Candidate")
        if string_field(body, "questionFa", activity_id) != prompt["questionFa"]:
            fail(activity_id + " native question differs from Candidate")

    for token in (
        "LessonStageScaffold(",
        "WORLD3_VERTICAL_SYMMETRY_STAGE_COUNT = 7",
        "SymmetryBoard(",
        'axisOrientation = "vertical"',
        "axisIndex = 3",
        "onUndo = onUndo",
        "onReset = onReset",
        "evaluateUniqueTouchSet(",
        "VerticalSymmetryEvidenceStage(",
    ):
        if token not in screen:
            fail("Native page 89 symmetry preview missing " + token)
    if "axisOrientation == \"vertical\"" not in board:
        fail("Native SymmetryBoard must support the vertical axis")
    if any(token in screen for token in ("MathAdventureDatabase", "PilotProgressRepository", "androidx.room")):
        fail("Page 89 QA preview must not write Room or Pilot Progress")
    if "currentTaskComplete" not in screen or "handsOnAcknowledged" not in screen:
        fail("Page 89 preview must gate completion on exact reflection and physical folding")

    route = 'const val WORLD3_VERTICAL_SYMMETRY_VERTICAL_SLICE = "world3-vertical-symmetry-page89-preview"'
    if route not in nav or "composable(AppRoute.WORLD3_VERTICAL_SYMMETRY_VERTICAL_SLICE)" not in nav:
        fail("Page 89 vertical symmetry Navigation route missing")
    if "World3VerticalSymmetryVerticalSliceScreen(onExit" not in nav:
        fail("Page 89 symmetry route does not open its screen")
    if "navController.navigate(AppRoute.WORLD3_VERTICAL_SYMMETRY_VERTICAL_SLICE)" in nav:
        fail("Page 89 QA route must not be launched from Home")
    home = nav.split("composable(AppRoute.HOME)", 1)[1].split("composable(AppRoute.LESSON_INTRO)", 1)[0]
    if "WORLD3_VERTICAL_SYMMETRY_VERTICAL_SLICE" in home:
        fail("Page 89 QA route leaked into Home")

    for token in (
        "page89UsesVerticalCenterAxisAndRequiresOfflinePaperFold",
        "page89CompletesFourAuthoredVerticalMirrorTasks",
        "anIncorrectVerticalMirrorCellCanBeUndoneAndReplaced",
        "progressiveHintsDoNotUnlockAnIncompleteVerticalMirror",
    ):
        if token not in tests:
            fail("Page 89 Compose regression coverage missing " + token)
    if "validate_native_world3_page89_vertical_symmetry_preview.py" not in workflow:
        fail("Contracts workflow is missing page 89 native symmetry validation")
    for token in (
        "design_draft_not_for_production",
        "PDF رسمی چاپ ۱۴۰۵",
        "تأیید آموزگار",
        "Room v5",
    ):
        if token not in doc:
            fail("Page 89 symmetry documentation is missing " + token)

    print("NATIVE WORLD 3 PAGE 89 VERTICAL SYMMETRY QA PREVIEW: PASS")
    print("- Four Compose tasks match the page-89 Candidates and exact same-row vertical reflections.")
    print("- Vertical paper folding remains physical; SymmetryBoard handles accessible tap, undo and reset.")
    print("- Draft status, 41 active Activities, Room v5, Progress and Release remain unchanged.")


if __name__ == "__main__":
    main()
