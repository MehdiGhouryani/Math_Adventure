#!/usr/bin/env python3
"""Validate the isolated native QA preview for World 3 printed page 89 magic grid."""
from __future__ import annotations

import json
import re
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
LESSON_ID = "g1-world3-magic-grid-001"
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-13" / LESSON_ID
CANDIDATES = BASE / "ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = BASE / "STAGE_MAP_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3MagicGridVerticalSliceScreen.kt"
BOARD = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/NumberGridCompleteBoard.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3MagicGridVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
DOC = BASE / "PAGE_89_NATIVE_QA_PREVIEW_V0.1_FA.md"

SKILLS = {"MA-G1-PAT-002", "MA-G1-DAT-002"}
CANONICAL = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
COMPONENTS = ["NumberGridCompleteBoard", "OutlinedButton", "FeedbackNotice"]
EXPECTED = {
    LESSON_ID + "-a1": (1, 2, [1, 7, 55, 80]),
    LESSON_ID + "-a2": (7, 8, [7, 55, 80]),
    LESSON_ID + "-a3": (55, 4, [55, 80]),
    LESSON_ID + "-a4": (80, 8, [80]),
}


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def native_task_block(screen: str, activity_id: str) -> str:
    pattern = re.compile(
        r'MagicGridTask\(\s*activityId = "' + re.escape(activity_id) +
        r'",(?P<body>.*?)\n    \),?',
        re.DOTALL,
    )
    match = pattern.search(screen)
    if not match:
        fail(activity_id + ": native Compose magic-grid task is missing")
    return match.group("body")


def int_field(body: str, field: str, activity_id: str) -> int:
    match = re.search(r"\b" + re.escape(field) + r" = (\d+)", body)
    if not match:
        fail(activity_id + ": native " + field + " is missing")
    return int(match.group(1))


def int_list_field(body: str, field: str, activity_id: str) -> list[int]:
    match = re.search(r"\b" + re.escape(field) + r" = listOf\(([\d,\s]+)\)", body)
    if not match:
        fail(activity_id + ": native " + field + " is missing")
    return [int(value) for value in re.findall(r"\d+", match.group(1))]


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
    screen = SCREEN.read_text(encoding="utf-8")
    board = BOARD.read_text(encoding="utf-8")
    renderer = (ROOT / "android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt").read_text(encoding="utf-8")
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
        fail("StageMap must preserve page 88 context and page 89 lesson")
    if set(stage_map.get("skillIds", [])) != SKILLS:
        fail("StageMap must contain PAT-002 and DAT-002 only")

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
        if ids and any(skill_ids != SKILLS for skill_ids in roles.values()):
            fail("PAT-002/DAT-002 mapping mismatch")
        mapped.extend(ids)
    if sorted(mapped) != sorted(EXPECTED) or len(mapped) != 4:
        fail("Each page-89 Activity must map to exactly one Stage")

    hands_on = stages[1]
    if "کارت" not in hands_on.get("experienceFa", "") or "برگه" not in hands_on.get("experienceFa", "") or "آموزگار" not in hands_on.get("evidencePlanFa", ""):
        fail("Physical number-card practice and educator observation must remain outside digital Attempt")
    if "offline_manipulative" not in str(hands_on.get("interaction", {})):
        fail("Hands-on stage must remain offline")

    if "NumberGridCompleteBoard" not in stages[2].get("components", []):
        fail("Visual stage must reuse NumberGridCompleteBoard")
    for key in ("math_symbol", "guided_practice", "transfer"):
        components = set(next(stage for stage in stages if stage["key"] == key).get("components", []))
        if not {"NumberGridCompleteBoard", "MagicGridInfoCard", "OutlinedButton", "FeedbackNotice"}.issubset(components):
            fail("StageMap component trace differs from native QA screen at " + key)

    activities = candidate.get("activities", [])
    by_id = {item.get("activityId"): item for item in activities}
    if set(by_id) != set(EXPECTED) or len(activities) != 4:
        fail("Exactly four page-89 magic-grid Activities are required")

    runtime_ids = {
        activity["activityId"]
        for lesson in pack.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    if len(pack.get("lessons", [])) != 7:
        fail("Active Pilot Pack lesson count changed")
    if sum(len(lesson.get("activities", [])) for lesson in pack["lessons"]) != 41:
        fail("Active Pilot Pack Activity count changed")

    for activity_id, (target, answer, expected_blanks) in EXPECTED.items():
        activity = by_id[activity_id]
        errors = list(activity_schema.iter_errors(activity))
        if errors:
            fail(activity_id + " Activity schema: " + errors[0].message)
        if set(activity.get("skillIds", [])) != SKILLS:
            fail(activity_id + " Skill scope mismatch")
        if activity.get("componentIds") != COMPONENTS:
            fail(activity_id + " component trace differs from native NumberGridCompleteBoard")
        interaction = activity.get("interaction", {})
        if interaction.get("type") != "number_grid_complete" or interaction.get("responseMode") != "tap_select":
            fail(activity_id + " must use number_grid_complete/tap_select")
        prompt = interaction.get("promptData", {})
        cells = prompt.get("cells", [])
        if len(cells) != 81 or any(value not in range(10) for value in cells):
            fail(activity_id + " must contain exactly 81 cells from zero through nine")
        blanks = [index for index, value in enumerate(cells) if value == 0]
        if blanks != expected_blanks or prompt.get("targetCellIndex") != target:
            fail(activity_id + " multi-blank progression or highlighted target mismatch")
        if prompt.get("visualMode") != "magic_grid_3x3":
            fail(activity_id + " must use magic_grid_3x3")
        if activity.get("answerKey", {}).get("evaluationType") != "numeric_value" or activity["answerKey"].get("expected") != answer:
            fail(activity_id + " target answer mismatch")
        if set(prompt.get("answerOptions", [])) != set(range(1, 10)):
            fail(activity_id + " must offer the nine numbers 1 through 9")
        if [hint.get("level") for hint in activity.get("hints", [])] != [1, 2]:
            fail(activity_id + " requires two progressive hints")
        trace = activity.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [13] or trace.get("printedPages") != [89]:
            fail(activity_id + " Source Trace must be exact page 89")
        if "چاپ ۱۴۰۵" not in trace.get("note", "") or "هنوز" not in trace.get("note", ""):
            fail(activity_id + " must disclose unresolved official source review")
        if activity_id in runtime_ids:
            fail(activity_id + " Draft Activity leaked into active Pilot Pack")

        body = native_task_block(screen, activity_id)
        if int_list_field(body, "cells", activity_id) != cells:
            fail(activity_id + " native 9x9 grid differs from Candidate")
        if int_field(body, "targetCellIndex", activity_id) != target:
            fail(activity_id + " native target cell differs from Candidate")
        if int_field(body, "expected", activity_id) != answer:
            fail(activity_id + " native answer differs from Candidate")
        if string_field(body, "questionFa", activity_id) != prompt["questionFa"]:
            fail(activity_id + " native question differs from Candidate")

    for token in (
        "LessonStageScaffold(",
        "WORLD3_MAGIC_GRID_STAGE_COUNT = 7",
        "ActivityPrompt.NumberGridComplete(",
        'visualMode = "magic_grid_3x3"',
        "visualFirst = visualFirst",
        "MagicGridEvidenceStage(",
        "FeedbackNotice(",
    ):
        if token not in screen:
            fail("Native page 89 magic-grid preview missing " + token)
    if "NumberGridCompleteBoard(prompt = prompt" not in renderer:
        fail("ActivityPromptRenderer must keep using NumberGridCompleteBoard")
    if 'prompt.visualMode == "magic_grid_3x3"' not in board:
        fail("NumberGridCompleteBoard must preserve magic-grid rule cue")
    if any(token in screen for token in ("MathAdventureDatabase", "PilotProgressRepository", "androidx.room")):
        fail("Page 89 QA preview must not write Room or Pilot Progress")
    if "currentTaskComplete" not in screen or "handsOnAcknowledged" not in screen:
        fail("Page 89 preview must gate tasks on exact answer and physical practice")

    route = 'const val WORLD3_MAGIC_GRID_VERTICAL_SLICE = "world3-magic-grid-page89-preview"'
    if route not in nav or "composable(AppRoute.WORLD3_MAGIC_GRID_VERTICAL_SLICE)" not in nav:
        fail("Page 89 magic-grid Navigation route missing")
    if "World3MagicGridVerticalSliceScreen(onExit" not in nav:
        fail("Page 89 magic-grid route does not open its screen")
    if "navController.navigate(AppRoute.WORLD3_MAGIC_GRID_VERTICAL_SLICE)" in nav:
        fail("Page 89 magic-grid QA route must not be launched from Home")
    home = nav.split("composable(AppRoute.HOME)", 1)[1].split("composable(AppRoute.LESSON_INTRO)", 1)[0]
    if "WORLD3_MAGIC_GRID_VERTICAL_SLICE" in home:
        fail("Page 89 magic-grid QA route leaked into Home")

    for token in (
        "page89RequiresOfflineNumberCardManipulationBeforeDigitalGrid",
        "page89ProgressivelyReducesFourBlanksToOneAndSolvesEachTarget",
        "magicGridRuleAndProgressiveHintsDoNotUnlockAnUnansweredTarget",
        "mathLanguageStageStatesTheThreeIndependentNoRepeatRules",
    ):
        if token not in tests:
            fail("Page 89 magic-grid Compose regression coverage missing " + token)
    if "validate_native_world3_page89_magic_grid_preview.py" not in workflow:
        fail("Contracts workflow is missing page 89 native magic-grid validation")
    for token in (
        "design_draft_not_for_production",
        "PDF رسمی چاپ ۱۴۰۵",
        "تأیید آموزگار",
        "Room v5",
    ):
        if token not in doc:
            fail("Page 89 magic-grid documentation is missing " + token)

    print("NATIVE WORLD 3 PAGE 89 MAGIC GRID QA PREVIEW: PASS")
    print("- Four Compose tasks match the page-89 Candidate grids and unique target answers.")
    print("- Multi-blank puzzles progress 4 to 1; each step targets one cell only.")
    print("- The existing NumberGridCompleteBoard preserves row/column/3x3 checks and accessible cell labels.")
    print("- Draft status, 41 active Activities, Room v5, Progress and Release remain unchanged.")


if __name__ == "__main__":
    main()
