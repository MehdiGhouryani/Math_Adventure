#!/usr/bin/env python3
"""Static guard for the isolated Section 5 page 33 finger/tally QA preview."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
TRACE = ROOT / "docs/curriculum/production/data/WORLD_1_PRINTED_PAGE_SKILL_TRACE_V0.1.csv"
DECISIONS = ROOT / "docs/curriculum/reports/WORLD_1_SKILL_SCOPE_DECISION_REGISTER_V0.1_FA.md"
ENGINE = ROOT / "android/app/src/main/java/com/mathadventure/app/core/learning/FingerTallyInteractionEngine.kt"
BOARD = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/FingerTallyRemainingBoard.kt"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/FingerTallyVerticalSliceScreen.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
UNIT_TEST = ROOT / "android/app/src/test/java/com/mathadventure/app/core/learning/FingerTallyInteractionEngineTest.kt"
UI_TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/FingerTallyRemainingBoardTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
DOC = ROOT / "docs/curriculum/vertical_slices/world-1-section-05/PAGE_33_FINGER_TALLY_QA_PREVIEW_V0.1_FA.md"


def main() -> None:
    pack = json.loads(PACK.read_text(encoding="utf-8"))
    trace = TRACE.read_text(encoding="utf-8-sig")
    decisions = DECISIONS.read_text(encoding="utf-8")
    engine = ENGINE.read_text(encoding="utf-8")
    board = BOARD.read_text(encoding="utf-8")
    screen = SCREEN.read_text(encoding="utf-8")
    nav = NAV.read_text(encoding="utf-8")
    unit_test = UNIT_TEST.read_text(encoding="utf-8")
    ui_test = UI_TEST.read_text(encoding="utf-8")
    workflow = WORKFLOW.read_text(encoding="utf-8")
    doc = DOC.read_text(encoding="utf-8")

    assert '"5","33","40","finger_tally_zero"' in trace
    assert "S5-A6-P33" in decisions
    assert "تا پاسخ، Candidate اجرایی جدید تولید نمی‌شود" in decisions

    assert len(pack["lessons"]) == 7
    assert sum(len(lesson["activities"]) for lesson in pack["lessons"]) == 41
    active_ids = {
        activity["activityId"]
        for lesson in pack["lessons"]
        for activity in lesson["activities"]
    }
    assert "g1-combine-remove-001-a6" in active_ids

    for symbol in (
        "FingerTallyInteractionState",
        "toggleFinger(",
        "addTally(",
        "removeTally(",
        "reset(",
        "isCorrect(",
        "remainingFingerCount",
    ):
        assert symbol in engine, f"Engine contract missing: {symbol}"

    for symbol in (
        "FingerTallyInteractionEngine.toggleFinger(",
        "TallyEngine.groupsOfFive(",
        "targetClosedCount.toPersianDigits()",
        "state.fingerSelectionComplete",
        "جای چوب‌خط خالی است.",
        "شروع دوباره",
    ):
        assert symbol in board, f"Board behavior missing: {symbol}"

    assert "FingerTallyVerticalSliceScreen" in screen
    assert "Page33ShapePrompt()" in screen
    assert "ShapeGlyph(shapeId" in screen
    assert "بازبینی آموزگار" in screen
    assert "−" not in engine + board + screen
    assert "MathAdventureDatabase" not in board + screen
    assert "PilotProgressRepository" not in board + screen
    assert "androidx.room" not in board + screen

    assert 'const val FINGER_TALLY_VERTICAL_SLICE = "finger-tally-page33-preview"' in nav
    assert "composable(AppRoute.FINGER_TALLY_VERTICAL_SLICE)" in nav
    assert "FingerTallyVerticalSliceScreen(onExit" in nav
    assert "navController.navigate(AppRoute.FINGER_TALLY_VERTICAL_SLICE)" not in nav

    assert "anyFingerCanBeClosedAndTheRemainingCountIsDerivedFromTheWholeHand" in unit_test
    assert "allClosedFingersAreRepresentedByAnEmptyTallyWithoutAnAddedZeroMark" in unit_test
    assert "page33ShapePromptShowsThreeCountableShapes" in ui_test
    assert "learnerMayCloseAnyThreeFingersThenBuildTheMatchingTally" in ui_test
    assert "closingAllFingersUsesAnEmptyTallyRatherThanAZeroSymbol" in ui_test
    assert "validate_native_finger_tally_preview.py" in workflow

    assert "هیچ Candidate، Activity، StageMap یا Skill Evidence جدیدی" in doc
    assert "فقط در مسیر QA داخلی" in doc
    print("NATIVE PAGE 33 FINGER/TALLY QA PREVIEW VALIDATION: PASS")
    print("- Any finger can be closed; the remaining open fingers determine the expected tally.")
    print("- An all-closed hand is represented by an empty tally, with no printed zero symbol.")
    print("- The preview remains QA-only; the active 7-lesson / 41-activity Pilot Pack is unchanged.")
    print("- Page 33 skill mapping and educator review remain open; no Candidate or Skill Evidence is created.")


if __name__ == "__main__":
    main()
