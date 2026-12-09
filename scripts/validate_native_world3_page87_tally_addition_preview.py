#!/usr/bin/env python3
"""Validate the isolated native QA preview for World 3 printed page 87."""
from __future__ import annotations

import json
import re
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
LESSON_ID = "g1-world3-tally-addition-001"
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-13" / LESSON_ID
CANDIDATES = BASE / "ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = BASE / "STAGE_MAP_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3TallyAdditionVerticalSliceScreen.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3TallyAdditionVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
DOC = BASE / "PAGE_87_NATIVE_QA_PREVIEW_V0.1_FA.md"

CANONICAL = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
EXPECTED = {
    LESSON_ID + "-a1": (4, 5, 9, "combined_tally_model", "visual_representation"),
    LESSON_ID + "-a2": (3, 4, 7, "combined_tally_equation", "language_symbol"),
    LESSON_ID + "-a3": (5, 2, 7, "combined_tally_equation", "guided_practice"),
    LESSON_ID + "-a4": (3, 5, 8, "combined_tally_equation", "learning_transfer"),
}
SKILLS = {
    LESSON_ID + "-a1": {"MA-G1-ADD-002"},
    LESSON_ID + "-a2": {"MA-G1-ADD-002", "MA-G1-EQ-001"},
    LESSON_ID + "-a3": {"MA-G1-ADD-002", "MA-G1-EQ-001"},
    LESSON_ID + "-a4": {"MA-G1-ADD-002", "MA-G1-EQ-001"},
}
COMPONENTS = [
    "DataGridBoard",
    "TallyGroup",
    "TallyInput",
    "TallyResult",
    "OutlinedButton",
    "FeedbackNotice",
]


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def native_task_block(screen: str, activity_id: str) -> str:
    pattern = re.compile(
        r'TallyAdditionTask\(\s*activityId = "' + re.escape(activity_id) +
        r'",(?P<body>.*?)\n    \),',
        re.DOTALL,
    )
    match = pattern.search(screen)
    if not match:
        fail(activity_id + ": native Compose tally task is missing")
    return match.group("body")


def string_field(body: str, field: str, activity_id: str) -> str:
    match = re.search(r'\b' + re.escape(field) + r' = "([^"]+)"', body)
    if not match:
        fail(activity_id + ": native " + field + " is missing")
    return match.group(1)


def int_field(body: str, field: str, activity_id: str) -> int:
    match = re.search(r'\b' + re.escape(field) + r" = (\d+)", body)
    if not match:
        fail(activity_id + ": native " + field + " is missing")
    return int(match.group(1))


def stage_components(stage_map: dict, key: str) -> set[str]:
    stage = next((item for item in stage_map["stages"] if item.get("key") == key), None)
    if stage is None:
        fail("Missing StageMap stage " + key)
    return set(stage.get("components", []))


def main() -> None:
    activity_schema = Draft202012Validator(load(ROOT / "contracts/activity.schema.json"))
    stage_schema = Draft202012Validator(load(ROOT / "contracts/lesson-stage-map.schema.json"))
    candidate = load(CANDIDATES)
    stage_map = load(STAGE_MAP)
    pack = load(PACK)
    screen = SCREEN.read_text(encoding="utf-8")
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
    if stage_map.get("source", {}).get("sectionNumbers") != [13]:
        fail("StageMap Section must remain 13")
    if stage_map.get("source", {}).get("printedPages") != [86, 87]:
        fail("StageMap must preserve page 86 context and page 87 activity source")
    if set(stage_map.get("skillIds", [])) != {"MA-G1-ADD-002", "MA-G1-EQ-001", "MA-G1-NUM-007"}:
        fail("Lesson Skill scope changed unexpectedly")

    stage_errors = list(stage_schema.iter_errors(stage_map))
    if stage_errors:
        fail("StageMap schema: " + stage_errors[0].message)
    stages = stage_map.get("stages", [])
    if [item.get("key") for item in stages] != CANONICAL:
        fail("Canonical seven-stage sequence mismatch")
    if [item.get("step") for item in stages] != list(range(1, 8)):
        fail("Canonical Stage step order mismatch")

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
        role_map = {r.get("activityId"): set(r.get("skillIds", [])) for r in stage.get("activityRoles", [])}
        if set(role_map) != set(ids):
            fail("Activity roles incomplete at " + stage["key"])
        if stage["key"] in {"story", "hands_on", "evidence"} and ids:
            fail("Unscored Stage must not contain Candidate Activities")
        mapped.extend(ids)
    if sorted(mapped) != sorted(
        [LESSON_ID + "-a" + str(index) for index in range(1, 5)]
    ) or len(mapped) != 4:
        fail("Each Candidate Activity must map to exactly one Stage")

    if "MA-G1-NUM-007" not in stages[1].get("skillIds", []):
        fail("Hands-on stage must preserve teacher-observed NUM-007")
    if "MA-G1-NUM-007" not in stages[5].get("skillIds", []):
        fail("Transfer stage must preserve physical number-bond NUM-007 evidence")
    if "مهره" not in stages[1].get("experienceFa", ""):
        fail("Hands-on two-colour counter activity disappeared")
    if "مهره" not in stages[5].get("experienceFa", ""):
        fail("Transfer two-colour counter observation disappeared")
    if "MA-G1-NUM-007" in set().union(*(SKILLS[item] for item in EXPECTED)):
        fail("NUM-007 must not be assigned to a digital tally Activity")
    if "DataGridBoard" not in stage_components(stage_map, "visual_model"):
        fail("Visual model Stage must reuse DataGridBoard")
    if "OutlinedButton" not in stage_components(stage_map, "guided_practice"):
        fail("Guided Stage must reference the native progressive hint control")
    if "FeedbackNotice" not in stage_components(stage_map, "guided_practice"):
        fail("Guided Stage must reference the native feedback surface")

    activities = candidate.get("activities", [])
    by_id = {item.get("activityId"): item for item in activities}
    if set(by_id) != set(EXPECTED) or len(activities) != 4:
        fail("Exactly four page-87 Candidate Activities are required")

    active_ids = {
        activity["activityId"]
        for lesson in pack.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    if len(pack.get("lessons", [])) != 7:
        fail("Active Pilot Pack lesson count changed")
    if sum(len(lesson.get("activities", [])) for lesson in pack["lessons"]) != 41:
        fail("Active Pilot Pack Activity count changed")

    for activity_id, (first, second, total, visual_mode, stage_id) in EXPECTED.items():
        activity = by_id[activity_id]
        errors = list(activity_schema.iter_errors(activity))
        if errors:
            fail(activity_id + " Activity schema: " + errors[0].message)
        if activity.get("stageId") != stage_id:
            fail(activity_id + " Candidate stage mismatch")
        if set(activity.get("skillIds", [])) != SKILLS[activity_id]:
            fail(activity_id + " digital Skill scope mismatch")
        if activity.get("componentIds") != COMPONENTS:
            fail(activity_id + " component trace differs from native DataGridBoard screen")
        interaction = activity.get("interaction", {})
        if interaction.get("type") != "data_grid" or interaction.get("responseMode") != "stepper":
            fail(activity_id + " must use the existing combined data_grid stepper")
        prompt = interaction.get("promptData", {})
        categories = prompt.get("categories", [])
        if len(categories) != 2 or [item.get("count") for item in categories] != [first, second]:
            fail(activity_id + " authored group counts differ from the expected pair")
        if prompt.get("targetCategoryId") != "combined" or prompt.get("visualMode") != visual_mode:
            fail(activity_id + " combined tally visual mode mismatch")
        if activity.get("answerKey", {}).get("evaluationType") != "numeric_value":
            fail(activity_id + " must use numeric_value evaluation")
        if activity["answerKey"].get("expected") != total or total != first + second:
            fail(activity_id + " expected answer must equal the sum of both groups")
        if total not in prompt.get("answerOptions", []):
            fail(activity_id + " correct total missing from prompt options")
        if [hint.get("level") for hint in activity.get("hints", [])] != [1, 2]:
            fail(activity_id + " requires two progressive hints")
        if not all(activity.get("feedback", {}).get(key) for key in ("correctTextFa", "incorrectTextFa", "explanationFa")):
            fail(activity_id + " feedback incomplete")
        if not all(activity.get("evidence", {}).get(key) for key in ("captureCorrectness", "captureHintUse", "captureResponseMode")):
            fail(activity_id + " digital formative evidence flags incomplete")
        if activity.get("evidence", {}).get("masteryPolicyVersion") is not None:
            fail(activity_id + " must not introduce an unapproved mastery policy")
        if activity.get("sourceTrace", {}).get("sectionNumbers") != [13] or activity["sourceTrace"].get("printedPages") != [87]:
            fail(activity_id + " exact printed-page Source Trace mismatch")
        note = activity["sourceTrace"].get("note", "")
        if "چاپ ۱۴۰۵" not in note or "هنوز" not in note:
            fail(activity_id + " Source Trace must disclose unresolved official PDF/educator review")
        if activity_id in active_ids:
            fail(activity_id + " Draft Activity leaked into active Pilot Pack")

        body = native_task_block(screen, activity_id)
        if int_field(body, "firstCount", activity_id) != first:
            fail(activity_id + " Compose first group differs from Candidate")
        if int_field(body, "secondCount", activity_id) != second:
            fail(activity_id + " Compose second group differs from Candidate")
        if int_field(body, "expected", activity_id) != total:
            fail(activity_id + " Compose expected sum differs from Candidate")
        if string_field(body, "visualMode", activity_id) != visual_mode:
            fail(activity_id + " Compose visual mode differs from Candidate")
        if string_field(body, "questionFa", activity_id) != prompt["questionFa"]:
            fail(activity_id + " Compose question differs from Candidate")
        if prompt["questionFa"] not in screen:
            fail(activity_id + " Candidate question is missing from native QA screen")

    for token in (
        "LessonStageScaffold(",
        "WORLD3_TALLY_ADDITION_STAGE_COUNT = 7",
        "DataGridBoard(",
        "combined_tally_model",
        "combined_tally_equation",
        "handsOnAcknowledged",
        "physicalTransferAcknowledged",
        "TallyAdditionEvidenceStage(",
        "FeedbackNotice(",
    ):
        if token not in screen:
            fail("Native page 87 preview missing " + token)
    if any(token in screen for token in ("MathAdventureDatabase", "PilotProgressRepository", "androidx.room")):
        fail("Page 87 preview must not write Room or Pilot Progress")
    if "enabled = answer != task.expected" not in screen:
        fail("Correct tally must lock after valid submission")
    if "currentTaskComplete && physicalTransferAcknowledged" not in screen:
        fail("Transfer stage must require both digital tally and separate physical observation")

    route = 'const val WORLD3_TALLY_ADDITION_VERTICAL_SLICE = "world3-tally-addition-page87-preview"'
    if route not in nav or "composable(AppRoute.WORLD3_TALLY_ADDITION_VERTICAL_SLICE)" not in nav:
        fail("Page 87 QA navigation route missing")
    if "World3TallyAdditionVerticalSliceScreen(onExit" not in nav:
        fail("Page 87 QA route does not open its screen")
    if "navController.navigate(AppRoute.WORLD3_TALLY_ADDITION_VERTICAL_SLICE)" in nav:
        fail("Page 87 preview must not be launched from Home")
    home = nav.split("composable(AppRoute.HOME)", 1)[1].split("composable(AppRoute.LESSON_INTRO)", 1)[0]
    if "WORLD3_TALLY_ADDITION_VERTICAL_SLICE" in home:
        fail("Page 87 QA route leaked into Home")

    for token in (
        "page87RequiresOfflineHandsOnAndOneSharedTallyPerTwoGroups",
        "page87CompletesFourDigitalTalliesThenRequiresPhysicalNumberBondObservation",
        "progressiveHintsDoNotUnlockAnIncorrectOrIncompleteTally",
        "۴ + ۵ = ؟",
        "۳ + ۴ = ؟",
        "۵ + ۲ = ؟",
        "۳ + ۵ = ؟",
    ):
        if token not in tests:
            fail("Page 87 Compose regression coverage missing " + token)
    if "validate_native_world3_page87_tally_addition_preview.py" not in workflow:
        fail("Contracts workflow is missing page 87 native preview validation")
    for token in (
        "design_draft_not_for_production",
        "PDF رسمی چاپ ۱۴۰۵",
        "تأیید آموزگار",
        "Room v5",
    ):
        if token not in doc:
            fail("Page 87 QA documentation is missing " + token)

    print("NATIVE WORLD 3 PAGE 87 TALLY ADDITION QA PREVIEW: PASS")
    print("- Four Compose tasks match the page-87 Candidates and existing combined_tally boards.")
    print("- Each task uses one shared tally for both groups; +/= appears only after the visual model.")
    print("- Physical NUM-007 number-bond manipulation remains separate from digital ADD/EQ scoring.")
    print("- Draft status, 41 active Activities, Room v5, Progress and Release remain unchanged.")


if __name__ == "__main__":
    main()
