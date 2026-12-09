#!/usr/bin/env python3
"""Static guard for the isolated World 3 Section 12 page 81 number-nine QA preview."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LESSON = ROOT / "docs/curriculum/vertical_slices/world-3-section-12/g1-world3-number-nine-001"
CANDIDATES = LESSON / "ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = LESSON / "STAGE_MAP_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3NumberNineVerticalSliceScreen.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3NumberNineVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
DOC = LESSON / "PAGE_81_NUMBER_NINE_QA_PREVIEW_V0.1_FA.md"

EXPECTED = {
    "g1-world3-number-nine-001-a1": ("visual_representation", "combine_groups", 9),
    "g1-world3-number-nine-001-a2": ("language_symbol", "count_objects", 9),
    "g1-world3-number-nine-001-a3": ("guided_practice", "count_objects", 9),
    "g1-world3-number-nine-001-a4": ("learning_transfer", "combine_groups", 9),
}
CANONICAL = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def main() -> None:
    candidates = load(CANDIDATES)
    stage_map = load(STAGE_MAP)
    pack = load(PACK)
    screen = SCREEN.read_text(encoding="utf-8")
    nav = NAV.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")
    workflow = WORKFLOW.read_text(encoding="utf-8")
    doc = DOC.read_text(encoding="utf-8")

    assert candidates["status"] == stage_map["status"] == "design_draft_not_for_production"
    assert candidates["lessonId"] == stage_map["lessonId"] == "g1-world3-number-nine-001"
    assert [stage["key"] for stage in stage_map["stages"]] == CANONICAL
    assert [stage["step"] for stage in stage_map["stages"]] == list(range(1, 8))
    assert stage_map["source"]["sectionNumbers"] == [12]
    assert stage_map["skillIds"] == ["MA-G1-NUM-006", "MA-G1-NUM-007"]
    assert stage_map["stages"][2]["activityIds"] == ["g1-world3-number-nine-001-a1"]
    assert stage_map["stages"][3]["activityIds"] == ["g1-world3-number-nine-001-a2"]
    assert stage_map["stages"][4]["activityIds"] == ["g1-world3-number-nine-001-a3"]
    assert stage_map["stages"][5]["activityIds"] == ["g1-world3-number-nine-001-a4"]

    activities = {item["activityId"]: item for item in candidates["activities"]}
    assert set(activities) == set(EXPECTED) and len(activities) == 4
    for activity_id, (stage_id, interaction_type, answer) in EXPECTED.items():
        activity = activities[activity_id]
        prompt = activity["interaction"]["promptData"]
        assert activity["stageId"] == stage_id, activity_id
        assert activity["interaction"]["type"] == interaction_type, activity_id
        assert activity["interaction"]["responseMode"] == "tap_select", activity_id
        if activity_id == "g1-world3-number-nine-001-a3":
            assert activity["answerKey"]["evaluationType"] == "unique_selection", activity_id
            assert len(activity["answerKey"]["expected"]) == 9, activity_id
        else:
            assert activity["answerKey"]["expected"] == answer, activity_id
        assert activity["sourceTrace"]["sectionNumbers"] == [12], activity_id
        assert activity["sourceTrace"]["printedPages"] == [81], activity_id
        assert "هنوز" in activity["sourceTrace"]["note"], activity_id
        assert [hint["level"] for hint in activity["hints"]] == [1, 2], activity_id
        assert activity["evidence"]["masteryPolicyVersion"] is None, activity_id

        if activity_id in {"g1-world3-number-nine-001-a1", "g1-world3-number-nine-001-a4"}:
            assert prompt["firstCount"] + prompt["secondCount"] == 9, activity_id
            assert prompt["answerOptions"] == [8, 9, 10], activity_id
            assert prompt["assetId"] == "bead.teal", activity_id
        elif activity_id == "g1-world3-number-nine-001-a2":
            assert prompt["objectCount"] == 9, activity_id
            assert prompt["assetId"] == "leaf.token", activity_id
            assert prompt["layoutVariant"] == "grid", activity_id
            assert prompt["questionMode"] == "symbol_match", activity_id
            assert prompt["answerOptions"] == [8, 9, 10], activity_id
        else:
            objects = prompt["objects"]
            object_ids = [item["id"] for item in objects]
            assert len(object_ids) == 9 and len(set(object_ids)) == 9, activity_id
            assert set(object_ids) == set(activity["answerKey"]["expected"]), activity_id
            assert all(item["assetId"] == "leaf.token" for item in objects), activity_id
            assert prompt["layoutVariant"] == "grid", activity_id

    active_ids = {
        activity["activityId"]
        for lesson in pack["lessons"]
        for activity in lesson["activities"]
    }
    assert not (set(activities) & active_ids)
    assert len(pack["lessons"]) == 7
    assert sum(len(lesson["activities"]) for lesson in pack["lessons"]) == 41

    for token in (
        "LessonStageScaffold(",
        "WORLD3_NUMBER_NINE_STAGE_COUNT = 7",
        "ActivityPrompt.CombineGroups(",
        "ActivityPrompt.CountTotal(",
        "ActivityPrompt.CountSequence(",
        "ActivityPromptRenderer(",
        "evaluateUniqueTouchSet(numberNineLeafIds, guidedCountedIds)",
        "NumberNineEvidenceStage(",
        "handsOnAcknowledged",
        "Room v5",
    ):
        assert token in screen, f"Page 81 preview implementation missing {token}"
    assert "MathAdventureDatabase" not in screen
    assert "PilotProgressRepository" not in screen
    assert "androidx.room" not in screen

    route = 'const val WORLD3_NUMBER_NINE_VERTICAL_SLICE = "world3-number-nine-page81-preview"'
    assert route in nav
    assert "composable(AppRoute.WORLD3_NUMBER_NINE_VERTICAL_SLICE)" in nav
    assert "World3NumberNineVerticalSliceScreen(onExit" in nav
    assert "navController.navigate(AppRoute.WORLD3_NUMBER_NINE_VERTICAL_SLICE)" not in nav
    home = nav.split("composable(AppRoute.HOME)", 1)[1].split("composable(AppRoute.LESSON_INTRO)", 1)[0]
    assert "WORLD3_NUMBER_NINE_VERTICAL_SLICE" not in home

    for token in (
        "offlineHandsOnMustBeAcknowledgedBeforeDigitalNumberConstruction",
        "page81BuildsFivePlusFourLinksNineLeavesAndTransfersToFourPlusFive",
        "guidedNineLeafCountingSupportsUndoAndResetBeforeCompletion",
        "progressiveHintsDoNotUnlockNumberNineActivities",
    ):
        assert token in test, f"Page 81 Compose QA test missing {token}"
    assert "validate_native_world3_number_nine_preview.py" in workflow
    assert "design_draft_not_for_production" in doc
    assert "Room v5" in doc

    print("NATIVE WORLD 3 PAGE 81 NUMBER-NINE QA PREVIEW: PASS")
    print("- Four page-traced Draft Activities remain outside the active Pilot Pack.")
    print("- Seven stages use native 5+4/4+5 manipulation, nine-object count-total and unique count-sequence boards.")
    print("- The 9-item set is unique, and undo/reset remain available before completion.")
    print("- No Room, Pilot Progress, Release or active Activity IDs are changed.")


if __name__ == "__main__":
    main()
