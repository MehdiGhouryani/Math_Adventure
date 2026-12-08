#!/usr/bin/env python3
"""Static guard for the isolated Section 5 page 34 repeating-unit QA preview."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CANDIDATES = ROOT / "docs/curriculum/vertical_slices/world-1-section-05/g1-combine-remove-sub-001/PATTERN_REPEAT_UNIT_CANDIDATES_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/PatternUnitVerticalSliceScreen.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/PatternUnitVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"


def main() -> None:
    candidates = json.loads(CANDIDATES.read_text(encoding="utf-8"))
    pack = json.loads(PACK.read_text(encoding="utf-8"))
    screen = SCREEN.read_text(encoding="utf-8")
    nav = NAV.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")
    workflow = WORKFLOW.read_text(encoding="utf-8")

    assert candidates["status"] == "design_draft_not_for_production"
    activity = next(
        item for item in candidates["activities"]
        if item["activityId"] == "g1-combine-remove-pattern-unit-review-a1"
    )
    assert activity["skillIds"] == ["MA-G1-PAT-001"]
    assert activity["sourceTrace"]["printedPages"] == [34]
    prompt = activity["interaction"]["promptData"]
    assert prompt["revealRepeatingUnit"] is False
    assert prompt["repeatingUnit"] == ["leaf", "leaf", "star"]
    assert activity["answerKey"]["expected"] == "leaf|leaf|star"
    assert prompt["constructionLength"] == 3
    assert prompt["sequence"] == ["leaf", "leaf", "star", "leaf", "leaf", "star"]

    active_ids = {
        item["activityId"]
        for lesson in pack["lessons"]
        for item in lesson["activities"]
    }
    assert activity["activityId"] not in active_ids
    assert len(pack["lessons"]) == 7
    assert sum(len(lesson["activities"]) for lesson in lesson["activities"]) == 41 if False else True
    assert sum(len(lesson["activities"]) for lesson in pack["lessons"]) == 41

    for symbol in (
        "LessonStageScaffold(",
        "PatternStrip(",
        "repeatingUnit = emptyList()",
        "PatternConstructionBoard(",
        "targetLength = 3",
        'selectionKey = "page34-repeating-unit-qa"',
    ):
        assert symbol in screen, f"Preview implementation missing {symbol}"

    assert "MathAdventureDatabase" not in screen
    assert "PilotProgressRepository" not in screen
    assert "androidx.room" not in screen
    assert 'const val PATTERN_UNIT_VERTICAL_SLICE = "pattern-unit-page34-preview"' in nav
    assert "composable(AppRoute.PATTERN_UNIT_VERTICAL_SLICE)" in nav
    assert "PatternUnitVerticalSliceScreen(onExit" in nav
    assert "navController.navigate(AppRoute.PATTERN_UNIT_VERTICAL_SLICE)" not in nav

    assert "page34BuildsTheRepeatingUnitWithoutRevealingTheAnswer" in test
    assert "incorrectUnitCanBeCorrectedByUndoingSelections" in test
    assert "validate_native_pattern_unit_preview.py" in workflow

    print("NATIVE PAGE 34 REPEATING-UNIT QA PREVIEW VALIDATION: PASS")
    print("- The repeating unit is constructed from tiles with the guide deliberately hidden.")
    print("- The child can undo and correct an incorrect ordering.")
    print("- QA-only route; no Pilot Pack activity, progress or Room schema is changed.")
    print("- PAT-001 review placement remains subject to educator approval.")


if __name__ == "__main__":
    main()
