#!/usr/bin/env python3
"""Static guard for the isolated Section 5 page 30 combined-tally QA preview."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CANDIDATES = ROOT / "docs/curriculum/vertical_slices/world-1-section-05/g1-combine-remove-sub-001/TALLY_SUM_CANDIDATES_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/CombinedTallyVerticalSliceScreen.kt"
BOARD_RENDERER = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/activities/CountingActivityRenderers.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/CombinedTallyVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"


def main() -> None:
    candidates = json.loads(CANDIDATES.read_text(encoding="utf-8"))
    pack = json.loads(PACK.read_text(encoding="utf-8"))
    screen = SCREEN.read_text(encoding="utf-8")
    board_renderer = BOARD_RENDERER.read_text(encoding="utf-8")
    nav = NAV.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")
    workflow = WORKFLOW.read_text(encoding="utf-8")

    assert candidates["status"] == "design_draft_not_for_production"
    activity = next(
        item for item in candidates["activities"]
        if item["activityId"] == "g1-combine-remove-tally-sum-a1"
    )
    assert activity["skillIds"] == ["MA-G1-ADD-001"]
    assert activity["sourceTrace"]["printedPages"] == [30]
    prompt = activity["interaction"]["promptData"]
    assert activity["interaction"]["type"] == "data_grid"
    assert prompt["visualMode"] == "combined_tally"
    assert prompt["targetCategoryId"] == "combined"
    assert [item["count"] for item in prompt["categories"]] == [2, 3]
    assert activity["answerKey"]["expected"] == 5

    active_ids = {
        item["activityId"]
        for lesson in pack["lessons"]
        for item in lesson["activities"]
    }
    assert activity["activityId"] not in active_ids
    assert len(pack["lessons"]) == 7
    assert sum(len(lesson["activities"]) for lesson in pack["lessons"]) == 41

    for symbol in (
        "LessonStageScaffold(",
        "DataGridBoard(",
        'visualMode = "combined_tally"',
        'DataCategory("left_group", "سمت چپ", 2)',
        'DataCategory("right_group", "سمت راست", 3)',
        'targetCategoryId = "combined"',
    ):
        assert symbol in screen, f"Preview implementation missing {symbol}"
    assert "ثبت مجموع دو گروه" in board_renderer

    assert "MathAdventureDatabase" not in screen
    assert "PilotProgressRepository" not in screen
    assert "androidx.room" not in screen
    assert 'const val COMBINED_TALLY_VERTICAL_SLICE = "combined-tally-page30-preview"' in nav
    assert "composable(AppRoute.COMBINED_TALLY_VERTICAL_SLICE)" in nav
    assert "CombinedTallyVerticalSliceScreen(onExit" in nav
    assert "navController.navigate(AppRoute.COMBINED_TALLY_VERTICAL_SLICE)" not in nav

    assert "page30CombinedTallyBuildsOneSharedTallyForBothGroups" in test
    assert "افزودن یک نشانه به ردیف سمت چپ" in test
    assert "افزودن یک نشانه به ردیف سمت راست" in test
    assert "validate_native_combined_tally_preview.py" in workflow

    print("NATIVE PAGE 30 COMBINED-TALLY QA PREVIEW VALIDATION: PASS")
    print("- Two separate object groups feed one shared tally for the combined count.")
    print("- The 2-and-3 candidate sums to five and stays faithful to the page-30 prompt.")
    print("- QA-only route; no Pilot Pack activity, progress or Room schema is changed.")
    print("- ADD-001 placement remains subject to educator review.")


if __name__ == "__main__":
    main()
