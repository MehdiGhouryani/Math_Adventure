#!/usr/bin/env python3
"""Guard the page-30 story-manipulation QA preview and its Draft-only boundary."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CANDIDATE = ROOT / "docs/curriculum/vertical_slices/world-1-section-05/g1-combine-remove-sub-001/STORY_MANIPULATION_CANDIDATE_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/StoryManipulationVerticalSliceScreen.kt"
STORY_BOARD = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/activities/StoryChoiceActivityRenderer.kt"
COMBINE_BOARD = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/activities/ArithmeticActivityRenderers.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/StoryManipulationVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def main() -> None:
    candidate = json.loads(CANDIDATE.read_text(encoding="utf-8"))
    pack = json.loads(PACK.read_text(encoding="utf-8"))
    screen = SCREEN.read_text(encoding="utf-8")
    story_board = STORY_BOARD.read_text(encoding="utf-8")
    combine_board = COMBINE_BOARD.read_text(encoding="utf-8")
    nav = NAV.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")
    workflow = WORKFLOW.read_text(encoding="utf-8")

    activities = candidate.get("activities", [])
    if candidate.get("status") != "design_draft_not_for_production" or len(activities) != 1:
        fail("page-30 story-manipulation Candidate must remain a single Draft-only activity")
    activity = activities[0]
    if activity.get("activityId") != "g1-combine-remove-story-manipulation-a1":
        fail("page-30 Candidate Activity ID changed")
    if activity.get("stageId") != "hands_on" or activity.get("skillIds") != ["MA-G1-PRO-001"]:
        fail("Candidate must remain in hands_on and measure only PRO-001")
    if activity.get("sourceTrace", {}).get("printedPages") != [30]:
        fail("Candidate must retain its printed page-30 source trace")
    prompt = activity.get("interaction", {}).get("promptData", {})
    manipulation = prompt.get("combineManipulation", {})
    if (
        prompt.get("storyFa") != "دو پرنده روی شاخه بودند و یک پرندهٔ دیگر به آن‌ها پیوست."
        or prompt.get("questionFa") != "کدام مدل این پیوستن را نشان می‌دهد؟"
        or manipulation != {
            "firstCount": 2,
            "secondCount": 1,
            "assetId": "bead.teal",
            "completionOptionId": "combine",
        }
        or activity.get("answerKey", {}).get("expected") != "combine"
    ):
        fail("preview data no longer matches the authored page-30 Candidate")

    active_ids = {
        item.get("activityId")
        for lesson in pack.get("lessons", [])
        for item in lesson.get("activities", [])
    }
    if activity["activityId"] in active_ids:
        fail("page-30 Candidate must not leak into the active Pilot Pack")

    for token in (
        "internal fun StoryManipulationVerticalSliceScreen(",
        "LessonStageScaffold(",
        "StageSceneIllustration(",
        "ActivityPrompt.StoryChoice(",
        "StoryCombineManipulation(",
        "rememberSaveable",
        "interactionDraft",
        "hintLevel",
        "ActivityPromptRenderer(",
        'isCurrentCorrect = selectedStoryOption == "combine"',
    ):
        if token not in screen:
            fail(f"QA preview is missing required child-facing behavior: {token}")
    for forbidden in ("PilotSessionViewModel", "PilotProgressRepository", "RoomDatabase", "ActivityAttempt"):
        if forbidden in screen:
            fail(f"QA preview must not access production persistence/session state: {forbidden}")

    if "allowMoveBetweenGroups = false" not in story_board or "allowCombineAll = false" not in story_board:
        fail("story manipulation must require individual moves into the shared tray")
    if "manipulationComplete = false" not in story_board or 'selectedOption = ""' not in story_board:
        fail("changing the manipulation draft must close the story gate and clear stale choice feedback")
    if "allowMoveBetweenGroups: Boolean = true" not in combine_board or "allowCombineAll: Boolean = true" not in combine_board:
        fail("shared CombineGroupsBoard behavior must remain backward-compatible by default")
    if "if (allowMoveBetweenGroups)" not in combine_board or "if (allowCombineAll)" not in combine_board:
        fail("CombineGroupsBoard must conditionally render optional movement shortcuts")

    route = 'const val STORY_MANIPULATION_VERTICAL_SLICE = "story-manipulation-page30-preview"'
    if route not in nav or "composable(AppRoute.STORY_MANIPULATION_VERTICAL_SLICE)" not in nav:
        fail("page-30 preview route is not registered")
    if "navController.navigate(AppRoute.STORY_MANIPULATION_VERTICAL_SLICE)" in nav:
        fail("page-30 preview must not be linked from learner-facing navigation")

    for token in (
        "page30RequiresIndividualMovesAndRechecksTheStoryGateAfterUndoAndReset",
        "LayoutDirection.Rtl",
        "fontScale = 1.25f",
        "width(320.dp)",
        "assertCountEquals(0)",
        "moveToSharedTray(",
        "بازگردانی",
        "بازنشانی",
        "داستان را دوباره ببین",
        "آفرین؛ دو گروه را به یک گروه مشترک تبدیل کردی",
    ):
        if token not in test:
            fail(f"page-30 Compose test is missing required regression coverage: {token}")

    if "validate_native_story_manipulation_preview.py" not in workflow:
        fail("Contracts workflow must run the page-30 story-manipulation preview validator")

    print("PASS: page-30 story manipulation QA preview | Draft-only | individual moves | reversible completion gate | RTL 320dp")


if __name__ == "__main__":
    main()
