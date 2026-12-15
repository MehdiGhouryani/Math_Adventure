#!/usr/bin/env python3
"""Ensure saveable prompt-board state is scoped to a stable activity identity."""
from __future__ import annotations

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RENDERER = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt"
PILOT = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/screens/PilotActivityScreen.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/DomainActivityBoardsTest.kt"
NUMBER_BONDS = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/NumberBondsBoard.kt"
GRID_PATTERN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/GridPatternContinueBoard.kt"
STORY_BOARD = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/WereWentRemainedBoard.kt"
PAIRING_BOARD = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/activities/PairingActivityRenderer.kt"
NUMBER_BONDS_TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/NumberBondsBoardTest.kt"
GRID_PATTERN_TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/GridPatternContinueBoardTest.kt"
STORY_TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/WereWentRemainedBoardTest.kt"
RUNNER = ROOT / "android/scripts/run-instrumentation-on-emulator.sh"


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def main() -> None:
    renderer = RENDERER.read_text(encoding="utf-8")
    pilot = PILOT.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")
    runner = RUNNER.read_text(encoding="utf-8")
    number_bonds = NUMBER_BONDS.read_text(encoding="utf-8")
    grid_pattern = GRID_PATTERN.read_text(encoding="utf-8")
    story_board = STORY_BOARD.read_text(encoding="utf-8")
    pairing_board = PAIRING_BOARD.read_text(encoding="utf-8")
    number_bonds_test = NUMBER_BONDS_TEST.read_text(encoding="utf-8")
    grid_pattern_test = GRID_PATTERN_TEST.read_text(encoding="utf-8")
    story_test = STORY_TEST.read_text(encoding="utf-8")

    if "import androidx.compose.runtime.key" not in renderer:
        fail("ActivityPromptRenderer must use Compose key for saveable subtree identity")
    if 'stateKey: Any = "preview"' not in renderer or "key(stateKey)" not in renderer:
        fail("ActivityPromptRenderer must scope the complete prompt subtree to stateKey")
    if "stateKey = draftTarget" not in pilot:
        fail("production PilotActivityScreen must key prompt state by the complete activity/session owner")
    if "rememberSaveable(draftTarget.activityId, draftTarget.isReviewMode, draftTarget.sessionId, draftTarget.packId, draftTarget.contentReleaseId)" not in pilot:
        fail("pause state must reset when the activity, review mode, session or content release changes")
    for token in (
        "activityPromptRendererScopesRememberedBoardStateToFullActivityOwner",
        "stateKey = activeOwner",
        'activityId = "activity-a"',
        'isReviewMode = true',
        'sessionId = "session-b"',
        "همان بازی در مرور",
        "جلسهٔ جدید",
        "فعالیت بعدی",
        "جفت‌های پیدا‌شده: ۲ از ۸",
        "جفت‌های پیدا‌شده: ۱ از ۸",
    ):
        if token not in test:
            fail("missing same-prompt/different-activity state-isolation regression: " + token)
    late_draft_contracts = (
        (number_bonds, "rememberSaveable(prompt.targetNumber, prompt.questionFa, initialDraft)"),
        (grid_pattern, "rememberSaveable(prompt.questionFa, prompt.targetColumnCount, initialDraft)"),
        (story_board, "rememberSaveable(prompt.storyTitleFa, prompt.totalCount, prompt.wentCount, initialDraft)"),
        (pairing_board, "rememberSaveable(key, initialDraft)"),
    )
    for source, token in late_draft_contracts:
        if token not in source:
            fail("interactive board must rehydrate state when its persisted draft arrives after composition")
    late_draft_tests = (
        (number_bonds_test, "restoresDraftThatArrivesAfterBoardComposition"),
        (grid_pattern_test, "restoresDraftThatArrivesAfterBoardComposition"),
        (story_test, "restoresLateLoadedStoryDraftAndSelectsTheFirstMissingFrame"),
        (test, "pairingBoardRestoresDraftThatArrivesAfterFirstComposition"),
    )
    for source, token in late_draft_tests:
        if token not in source:
            fail("missing late-loaded Room draft restoration regression: " + token)
    if "restoredSelections.indexOfFirst { it == null }" not in story_board:
        fail("story board must resume at the first unfilled frame")
    if 'python3 "$SCRIPT_DIR/check_instrumentation.py" "$REPORT_FILE"' not in runner or "EXPECTED_TEST_COUNT" in runner:
        fail("validate the full suite against runner events and summary without a fixed count")
    if 'shell am instrument -w -r -e clearPackageData true "$TEST_COMPONENT" 2>&1' not in runner:
        fail("run all instrumentation regressions without class or method filters")


    print("PASS: renderer and pause state are scoped to the complete activity/session owner")


if __name__ == "__main__":
    main()
