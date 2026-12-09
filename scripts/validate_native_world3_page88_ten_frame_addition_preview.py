#!/usr/bin/env python3
"""Validate the isolated native QA preview for World 3 printed page 88."""
from __future__ import annotations

import csv
import json
import re
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
LESSON_ID = "g1-world3-ten-frame-addition-001"
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-13" / LESSON_ID
CANDIDATES = BASE / "ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = BASE / "STAGE_MAP_V0.1.json"
TRACE = ROOT / "docs/curriculum/production/data/GRADE1_WORLD3_SECTION13_PAGE88_ACTIVITY_SOURCE_TRACE_CANDIDATES_V0.1.csv"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3TenFrameAdditionVerticalSliceScreen.kt"
BOARD = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/TenFrameAdditionBoard.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3TenFrameAdditionVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
DOC = BASE / "PAGE_88_NATIVE_QA_PREVIEW_V0.1_FA.md"

CANONICAL = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
EXPECTED = {
    LESSON_ID + "-a1": (1, 7, 8, "ten_frame_model", "visual_representation"),
    LESSON_ID + "-a2": (2, 3, 5, "ten_frame_equation", "language_symbol"),
    LESSON_ID + "-a3": (5, 5, 10, "ten_frame_equation", "guided_practice"),
    LESSON_ID + "-a4": (4, 2, 6, "ten_frame_equation", "learning_transfer"),
}
SKILLS = {
    LESSON_ID + "-a1": {"MA-G1-ADD-002"},
    LESSON_ID + "-a2": {"MA-G1-ADD-002", "MA-G1-EQ-001"},
    LESSON_ID + "-a3": {"MA-G1-ADD-002", "MA-G1-EQ-001", "MA-G1-NUM-006"},
    LESSON_ID + "-a4": {"MA-G1-ADD-002", "MA-G1-EQ-001"},
}
COMPONENTS = ["TenFrameAdditionBoard", "OutlinedButton", "FeedbackNotice"]


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def native_task_block(screen: str, activity_id: str) -> str:
    pattern = re.compile(
        r'TenFrameAdditionTask\(\s*activityId = "' + re.escape(activity_id) +
        r'",(?P<body>.*?)\n    \),',
        re.DOTALL,
    )
    match = pattern.search(screen)
    if not match:
        fail(activity_id + ": native Compose ten-frame task is missing")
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


def list_field(body: str, field: str, activity_id: str) -> list[int]:
    match = re.search(r'\b' + re.escape(field) + r" = listOf\(([\d,\s]+)\)", body)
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
    if stage_map.get("source", {}).get("sectionNumbers") != [13]:
        fail("StageMap Section must remain 13")
    if stage_map.get("source", {}).get("printedPages") != [87, 88]:
        fail("StageMap must preserve page 87 context and page 88 lesson source")
    if set(stage_map.get("skillIds", [])) != {"MA-G1-ADD-002", "MA-G1-EQ-001", "MA-G1-NUM-006"}:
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
        fail("Every Candidate Activity must map to exactly one Stage")

    hands_on = stages[1]
    experience = hands_on.get("experienceFa", "")
    if not all(token in experience for token in ("ابتدا ۱", "بعد ۰", "سمت راست")):
        fail("Physical numeral writing must remain 1, then 0 on its right")
    if "MA-G1-NUM-006" not in hands_on.get("skillIds", []):
        fail("Hands-on stage must retain NUM-006")
    if "offline_manipulative" not in str(hands_on.get("interaction", {})):
        fail("Numeral writing must remain offline, not a digital trace attempt")
    transfer = stages[5]
    if not any(term in transfer.get("experienceFa", "") for term in ("نوشتن", "بنویسد", "می‌نویسد")) or "MA-G1-NUM-006" not in transfer.get("skillIds", []):
        fail("Transfer stage must preserve observed physical numeral-writing evidence")
    if "TenFrameAdditionBoard" not in stages[2].get("components", []):
        fail("Visual model Stage must reuse the native ten-frame board")
    if not all(item in stages[3].get("components", []) for item in ("TenFrameAdditionBoard", "OutlinedButton", "FeedbackNotice")):
        fail("Symbol Stage component trace differs from native QA screen")

    activities = candidate.get("activities", [])
    by_id = {item.get("activityId"): item for item in activities}
    if set(by_id) != set(EXPECTED) or len(activities) != 4:
        fail("Exactly four page-88 Candidate Activities are required")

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
            fail(activity_id + " Candidate Skill scope mismatch")
        if activity.get("componentIds") != COMPONENTS:
            fail(activity_id + " component trace differs from TenFrameAdditionBoard")
        interaction = activity.get("interaction", {})
        if interaction.get("type") != "combine_groups" or interaction.get("responseMode") != "tap_select":
            fail(activity_id + " must use the existing typed combine_groups interaction")
        prompt = interaction.get("promptData", {})
        if (prompt.get("firstCount"), prompt.get("secondCount")) != (first, second):
            fail(activity_id + " addends mismatch")
        if prompt.get("visualMode") != visual_mode:
            fail(activity_id + " ten-frame visual mode mismatch")
        if prompt.get("assetId") != "bead.teal":
            fail(activity_id + " visual token asset mismatch")
        if not isinstance(prompt.get("questionFa"), str) or not prompt["questionFa"].strip():
            fail(activity_id + " question is missing")
        if first not in range(1, 10) or second not in range(1, 10) or total > 10 or first + second != total:
            fail(activity_id + " must combine two positive counts up to a total of ten")
        if activity.get("answerKey", {}).get("evaluationType") != "numeric_value":
            fail(activity_id + " must use numeric_value evaluation")
        if activity["answerKey"].get("expected") != total:
            fail(activity_id + " answer must equal the two-frame total")
        if total not in prompt.get("answerOptions", []):
            fail(activity_id + " correct total missing from prompt options")
        if [hint.get("level") for hint in activity.get("hints", [])] != [1, 2]:
            fail(activity_id + " requires two progressive hints")
        if not all(activity.get("feedback", {}).get(key) for key in ("correctTextFa", "incorrectTextFa", "explanationFa")):
            fail(activity_id + " feedback incomplete")
        if not all(activity.get("evidence", {}).get(key) for key in ("captureCorrectness", "captureHintUse", "captureResponseMode")):
            fail(activity_id + " digital evidence flags incomplete")
        if activity.get("evidence", {}).get("masteryPolicyVersion") is not None:
            fail(activity_id + " must not set automatic mastery")
        if activity.get("sourceTrace", {}).get("sectionNumbers") != [13] or activity["sourceTrace"].get("printedPages") != [88]:
            fail(activity_id + " exact printed-page Source Trace mismatch")
        note = activity["sourceTrace"].get("note", "")
        if "چاپ ۱۴۰۵" not in note or "هنوز" not in note:
            fail(activity_id + " Source Trace must disclose unresolved official PDF/educator review")
        if activity_id in active_ids:
            fail(activity_id + " Draft Activity leaked into active Pilot Pack")

        body = native_task_block(screen, activity_id)
        if int_field(body, "firstCount", activity_id) != first:
            fail(activity_id + " Compose first addend differs from Candidate")
        if int_field(body, "secondCount", activity_id) != second:
            fail(activity_id + " Compose second addend differs from Candidate")
        if int_field(body, "expected", activity_id) != total:
            fail(activity_id + " Compose expected sum differs from Candidate")
        if string_field(body, "visualMode", activity_id) != visual_mode:
            fail(activity_id + " Compose visual mode differs from Candidate")
        if string_field(body, "questionFa", activity_id) != prompt["questionFa"]:
            fail(activity_id + " Compose question differs from Candidate")
        if list_field(body, "answerOptions", activity_id) != prompt["answerOptions"]:
            fail(activity_id + " Compose answer options differ from Candidate")

    for token in (
        "LessonStageScaffold(",
        "WORLD3_TEN_FRAME_STAGE_COUNT = 7",
        "TenFrameAdditionBoard(",
        "showEquation = stageIndex >= 4",
        "handsOnAcknowledged",
        "numeralWritingAcknowledged",
        "TenFrameNumeralTransferStage(",
        "TenFrameEvidenceStage(",
        "FeedbackNotice(",
    ):
        if token not in screen:
            fail("Native page 88 preview missing " + token)
    if "internal fun TenFrameAdditionBoard(" not in board or "repeat(2)" not in board or "repeat(5)" not in board or "globalIndex" not in board:
        fail("Native TenFrameAdditionBoard must preserve two five-cell frames with one continuous index")
    if "ده‌تایی و یکی" not in screen:
        fail("Page 88 preview must explicitly guard against premature place-value teaching")
    if any(token in screen for token in ("NumberWritingBoard(", "MathAdventureDatabase", "PilotProgressRepository", "androidx.room")):
        fail("Page 88 must not create invalid two-digit tracing or Room/Progress writes")
    if "currentTaskComplete && numeralWritingAcknowledged" not in screen:
        fail("Transfer must require both digital addition and separate physical numeral writing")

    route = 'const val WORLD3_TEN_FRAME_ADDITION_VERTICAL_SLICE = "world3-ten-frame-addition-page88-preview"'
    if route not in nav or "composable(AppRoute.WORLD3_TEN_FRAME_ADDITION_VERTICAL_SLICE)" not in nav:
        fail("Page 88 QA Navigation route missing")
    if "World3TenFrameAdditionVerticalSliceScreen(onExit" not in nav:
        fail("Page 88 QA route does not open its screen")
    if "navController.navigate(AppRoute.WORLD3_TEN_FRAME_ADDITION_VERTICAL_SLICE)" in nav:
        fail("Page 88 QA route must not be launched from Home")
    home = nav.split("composable(AppRoute.HOME)", 1)[1].split("composable(AppRoute.LESSON_INTRO)", 1)[0]
    if "WORLD3_TEN_FRAME_ADDITION_VERTICAL_SLICE" in home:
        fail("Page 88 QA route leaked into Home")

    for token in (
        "page88RequiresPhysicalTenFrameAndNumeralWritingBeforeContinuing",
        "page88VisualModelIsBlueThenGreenWithoutEquationAndLaterStageIntroducesSymbols",
        "progressiveHintsDoNotUnlockAnUnansweredTenFrameActivity",
        "twoFullFramesShowTenWithoutTensAndOnesLanguage",
        "۱ + ۷ = ؟",
        "۵ + ۵ = ؟",
    ):
        if token not in tests:
            fail("Page 88 Compose regression coverage missing " + token)
    if "validate_native_world3_page88_ten_frame_addition_preview.py" not in workflow:
        fail("Contracts workflow is missing page 88 native preview validation")
    for token in (
        "design_draft_not_for_production",
        "PDF رسمی چاپ ۱۴۰۵",
        "تأیید آموزگار",
        "Room v5",
    ):
        if token not in doc:
            fail("Page 88 QA documentation is missing " + token)

    print("NATIVE WORLD 3 PAGE 88 TEN-FRAME ADDITION QA PREVIEW: PASS")
    print("- Four Compose tasks match the page-88 Candidates and existing TenFrameAdditionBoard.")
    print("- Blue cells are followed directly by green cells; +/= appears only after the visual model.")
    print("- Handwriting 10 remains physical, separate from digital attempts, and no tens-and-ones concept is introduced.")
    print("- Draft status, 41 active Activities, Room v5, Progress and Release remain unchanged.")


if __name__ == "__main__":
    main()
