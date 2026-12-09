#!/usr/bin/env python3
"""Validate the isolated native QA preview for World 3 printed page 86."""
from __future__ import annotations

import json
import re
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
LESSON_ID = "g1-world3-finger-addition-001"
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-13" / LESSON_ID
CANDIDATES = BASE / "ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = BASE / "STAGE_MAP_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3FingerAdditionVerticalSliceScreen.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3FingerAdditionVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
DOC = BASE / "PAGE_86_NATIVE_QA_PREVIEW_V0.1_FA.md"

CANONICAL = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
EXPECTED = {
    LESSON_ID + "-a1": (2, 1, 3, "finger_model", "visual_representation"),
    LESSON_ID + "-a2": (2, 3, 5, "finger_equation", "language_symbol"),
    LESSON_ID + "-a3": (4, 2, 6, "finger_equation", "guided_practice"),
    LESSON_ID + "-a4": (5, 3, 8, "finger_equation", "learning_transfer"),
}
SKILLS = {
    LESSON_ID + "-a1": {"MA-G1-NUM-007"},
    LESSON_ID + "-a2": {"MA-G1-ADD-002", "MA-G1-EQ-001"},
    LESSON_ID + "-a3": {"MA-G1-ADD-002", "MA-G1-EQ-001"},
    LESSON_ID + "-a4": {"MA-G1-ADD-002", "MA-G1-EQ-001", "MA-G1-NUM-006"},
}
COMPONENTS = ["FingerAdditionBoard", "FingerAdditionHand", "OutlinedButton"]


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def native_task_block(screen: str, activity_id: str) -> str:
    pattern = re.compile(
        r'FingerAdditionTask\(\s*activityId = "' + re.escape(activity_id) +
        r'",(?P<body>.*?)\n    \),',
        re.DOTALL,
    )
    match = pattern.search(screen)
    if not match:
        fail(activity_id + ": Compose QA task is missing")
    return match.group("body")


def int_field(body: str, field: str, activity_id: str) -> int:
    match = re.search(r"\b" + re.escape(field) + r" = (\d+)", body)
    if not match:
        fail(activity_id + ": native " + field + " is missing")
    return int(match.group(1))


def list_field(body: str, field: str, activity_id: str) -> list[int]:
    match = re.search(r"\b" + re.escape(field) + r" = listOf\(([\d,\s]+)\)", body)
    if not match:
        fail(activity_id + ": native " + field + " is missing")
    return [int(value) for value in re.findall(r"\d+", match.group(1))]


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
    if stage_map.get("source", {}).get("printedPages") != [85, 86]:
        fail("StageMap must preserve the story/setup page and the activity page")
    if stage_map.get("skillIds") != [
        "MA-G1-ADD-002", "MA-G1-EQ-001", "MA-G1-NUM-006", "MA-G1-NUM-007"
    ]:
        fail("Lesson Skill scope changed unexpectedly")

    stage_errors = list(stage_schema.iter_errors(stage_map))
    if stage_errors:
        fail("StageMap schema: " + stage_errors[0].message)
    stages = stage_map.get("stages", [])
    if [item.get("key") for item in stages] != CANONICAL:
        fail("Canonical seven-stage sequence mismatch")
    if [item.get("step") for item in stages] != list(range(1, 8)):
        fail("Stage step order mismatch")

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
            fail("Unscored Stage must not contain Activities")
        mapped.extend(ids)

    activities = candidate.get("activities", [])
    by_id = {item.get("activityId"): item for item in activities}
    if set(by_id) != set(EXPECTED) or len(activities) != 4:
        fail("Exactly four page-86 Candidate Activities are required")
    if sorted(mapped) != sorted(by_id) or len(mapped) != len(set(mapped)):
        fail("Each Candidate Activity must map to exactly one Stage")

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
            fail(activity_id + " skill trace mismatch")
        if set(activity.get("skillIds", [])) - set(stage_map["skillIds"]):
            fail(activity_id + " contains an unsupported lesson Skill")
        if activity.get("componentIds") != COMPONENTS:
            fail(activity_id + " component trace differs from the native board")
        interaction = activity.get("interaction", {})
        if interaction.get("type") != "combine_groups" or interaction.get("responseMode") != "tap_select":
            fail(activity_id + " must use the existing tap-select combine_groups interaction")
        prompt = interaction.get("promptData", {})
        if (prompt.get("firstCount"), prompt.get("secondCount")) != (first, second):
            fail(activity_id + " addends mismatch")
        if prompt.get("visualMode") != visual_mode:
            fail(activity_id + " visual mode mismatch")
        if activity.get("answerKey", {}).get("evaluationType") != "numeric_value":
            fail(activity_id + " must use numeric_value evaluation")
        if activity["answerKey"].get("expected") != total or total != first + second:
            fail(activity_id + " numeric answer must equal the sum of both hands")
        if total not in prompt.get("answerOptions", []):
            fail(activity_id + " correct answer missing from options")
        if activity.get("sourceTrace", {}).get("sectionNumbers") != [13] or activity["sourceTrace"].get("printedPages") != [86]:
            fail(activity_id + " exact printed-page Source Trace mismatch")
        note = activity.get("sourceTrace", {}).get("note", "")
        if "هنوز" not in note or "چاپ ۱۴۰۵" not in note:
            fail(activity_id + " Source Trace must disclose unresolved official 1405 visual review")
        if [hint.get("level") for hint in activity.get("hints", [])] != [1, 2]:
            fail(activity_id + " requires two progressive hints")
        if not all(activity.get("feedback", {}).get(key) for key in ("correctTextFa", "incorrectTextFa", "explanationFa")):
            fail(activity_id + " feedback incomplete")
        if not all(activity.get("evidence", {}).get(key) for key in ("captureCorrectness", "captureHintUse", "captureResponseMode")):
            fail(activity_id + " formative evidence flags incomplete")
        if activity.get("evidence", {}).get("masteryPolicyVersion") is not None:
            fail(activity_id + " must not introduce an unapproved mastery policy")
        if activity_id in active_ids:
            fail(activity_id + " Draft Activity leaked into active Pilot Pack")

        body = native_task_block(screen, activity_id)
        if int_field(body, "firstCount", activity_id) != first:
            fail(activity_id + " Compose first hand differs from Candidate")
        if int_field(body, "secondCount", activity_id) != second:
            fail(activity_id + " Compose second hand differs from Candidate")
        if int_field(body, "expected", activity_id) != total:
            fail(activity_id + " Compose expected answer differs from Candidate")
        if list_field(body, "answerOptions", activity_id) != prompt["answerOptions"]:
            fail(activity_id + " Compose answer options differ from Candidate")
        if prompt["questionFa"] not in body:
            fail(activity_id + " Candidate question is missing from native QA task")

    for token in (
        "LessonStageScaffold(",
        "WORLD3_FINGER_ADDITION_STAGE_COUNT = 7",
        "FingerAdditionBoard(",
        "showEquation = stageIndex >= 4",
        "FingerAdditionHandsOnStage(",
        "FingerAdditionEvidenceStage(",
        "FeedbackNotice(",
    ):
        if token not in screen:
            fail("Native page 86 preview missing " + token)
    if any(token in screen for token in ("MathAdventureDatabase", "PilotProgressRepository", "androidx.room")):
        fail("Page 86 preview must not write Room or Pilot Progress")
    if "showEquation = stageIndex >= 4" not in screen:
        fail("Addition symbols must appear only after the visual finger-model stage")

    route = 'const val WORLD3_FINGER_ADDITION_VERTICAL_SLICE = "world3-finger-addition-page86-preview"'
    if route not in nav or "composable(AppRoute.WORLD3_FINGER_ADDITION_VERTICAL_SLICE)" not in nav:
        fail("Page 86 QA navigation route missing")
    if "World3FingerAdditionVerticalSliceScreen(onExit" not in nav:
        fail("Page 86 QA route does not open its screen")
    if "navController.navigate(AppRoute.WORLD3_FINGER_ADDITION_VERTICAL_SLICE)" in nav:
        fail("Page 86 preview must not be launched from Home")
    home = nav.split("composable(AppRoute.HOME)", 1)[1].split("composable(AppRoute.LESSON_INTRO)", 1)[0]
    if "WORLD3_FINGER_ADDITION_VERTICAL_SLICE" in home:
        fail("Page 86 QA route leaked into Home")

    for token in (
        "page86RequiresOfflineHandsOnAndIntroducesSymbolsOnlyAfterFingerModel",
        "page86CompletesGuidedPracticeAndTransferWithFreshAddends",
        "progressiveHintsDoNotUnlockAnUnansweredAddition",
        "۲ + ۳ = ؟",
        "۴ + ۲ = ؟",
        "۵ + ۳ = ؟",
    ):
        if token not in tests:
            fail("Page 86 Compose regression coverage missing " + token)
    if "validate_native_world3_page86_finger_addition_preview.py" not in workflow:
        fail("Contracts workflow is missing page 86 native preview validation")
    for token in (
        "design_draft_not_for_production",
        "PDF رسمی چاپ ۱۴۰۵",
        "تأیید آموزگار",
        "Room v5",
    ):
        if token not in doc:
            fail("Page 86 QA documentation is missing " + token)

    print("NATIVE WORLD 3 PAGE 86 FINGER ADDITION QA PREVIEW: PASS")
    print("- Four Compose tasks match the page-86 Candidates and existing FingerAdditionBoard.")
    print("- The first model is visual-only; + and = appear only in the following stage.")
    print("- Seven stages, offline manipulation acknowledgement, progressive hints and local Evidence review are wired.")
    print("- Draft status, 41 active Activities, Room v5, Progress and Release remain unchanged.")


if __name__ == "__main__":
    main()
