#!/usr/bin/env python3
"""Static guard for the isolated World 3 Section 12 page 80 greater-than QA preview."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LESSON = ROOT / "docs/curriculum/vertical_slices/world-3-section-12/g1-world3-greater-than-001"
CANDIDATES = LESSON / "ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = LESSON / "STAGE_MAP_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3GreaterThanVerticalSliceScreen.kt"
SCAFFOLD = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/CountingVerticalSliceStages.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
ART = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/KidFriendlyIllustrations.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3GreaterThanVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
DOC = ROOT / "docs/curriculum/vertical_slices/world-3-section-12/g1-world3-greater-than-001/PAGE_80_GREATER_THAN_QA_PREVIEW_V0.1_FA.md"

EXPECTED = {
    "g1-world3-greater-than-001-a1": ("visual_representation", "compare_sets", "right_more"),
    "g1-world3-greater-than-001-a2": ("language_symbol", "equality_symbol", "equal"),
    "g1-world3-greater-than-001-a3": ("language_symbol", "story_choice", "greater_than"),
    "g1-world3-greater-than-001-a4": ("guided_practice", "story_choice", "greater_than"),
    "g1-world3-greater-than-001-a5": ("learning_transfer", "story_choice", "greater_than"),
}
CANONICAL = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def main() -> None:
    candidates = load(CANDIDATES)
    stage_map = load(STAGE_MAP)
    pack = load(PACK)
    screen = SCREEN.read_text(encoding="utf-8")
    scaffold = SCAFFOLD.read_text(encoding="utf-8")
    nav = NAV.read_text(encoding="utf-8")
    art = ART.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")
    workflow = WORKFLOW.read_text(encoding="utf-8")
    doc = DOC.read_text(encoding="utf-8")

    assert candidates["status"] == stage_map["status"] == "design_draft_not_for_production"
    assert candidates["lessonId"] == stage_map["lessonId"] == "g1-world3-greater-than-001"
    assert [stage["key"] for stage in stage_map["stages"]] == CANONICAL
    assert [stage["step"] for stage in stage_map["stages"]] == list(range(1, 8))
    assert stage_map["source"]["sectionNumbers"] == [12]
    assert stage_map["source"]["printedPages"] == [78, 84]
    assert "MA-G1-CMP-001" in stage_map["skillIds"]
    assert "MA-G1-EQ-001" in stage_map["skillIds"]

    stage_ids = {stage["key"]: stage["activityIds"] for stage in stage_map["stages"]}
    assert stage_ids["visual_model"] == ["g1-world3-greater-than-001-a1"]
    assert stage_ids["math_symbol"] == [
        "g1-world3-greater-than-001-a2",
        "g1-world3-greater-than-001-a3",
    ]
    assert stage_ids["guided_practice"] == ["g1-world3-greater-than-001-a4"]
    assert stage_ids["transfer"] == ["g1-world3-greater-than-001-a5"]

    activities = {item["activityId"]: item for item in candidates["activities"]}
    assert set(activities) == set(EXPECTED) and len(activities) == 5
    for activity_id, (stage_id, interaction_type, answer) in EXPECTED.items():
        activity = activities[activity_id]
        assert activity["stageId"] == stage_id, activity_id
        assert activity["interaction"]["type"] == interaction_type, activity_id
        assert activity["answerKey"]["expected"] == answer, activity_id
        assert activity["interaction"]["responseMode"] == "tap_select", activity_id
        assert activity["sourceTrace"]["sectionNumbers"] == [12], activity_id
        assert activity["sourceTrace"]["printedPages"] == [80], activity_id
        assert "هنوز" in activity["sourceTrace"]["note"], activity_id
        assert [hint["level"] for hint in activity["hints"]] == [1, 2], activity_id
        assert activity["evidence"]["masteryPolicyVersion"] is None, activity_id

        prompt = activity["interaction"]["promptData"]
        if interaction_type == "story_choice":
            option_types = {option["visualType"] for option in prompt["options"]}
            assert option_types == {"greater_than", "equal"}, activity_id
        elif interaction_type == "equality_symbol":
            assert prompt["answerOptions"] == ["equal", "different"], activity_id
            assert "≠" not in json.dumps(activity, ensure_ascii=False), activity_id
        elif interaction_type == "compare_sets":
            assert prompt["leftCount"] == 3 and prompt["rightCount"] == 5, activity_id
            assert answer == "right_more", activity_id

    # Page 80 introduces > and reviews = only; neither < nor ≠ may enter this Draft lesson.
    serialized = json.dumps(candidates, ensure_ascii=False)
    assert "less_than" not in serialized
    assert "≠" not in serialized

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
        "WORLD3_GREATER_THAN_STAGE_COUNT = 7",
        "PairingBoard(",
        "EqualitySymbolBoard(",
        "StoryChoiceBoard(",
        '"greater_than"',
        '"equal"',
        "handsOnAcknowledged",
        "GreaterThanEvidenceStage(",
        "scrollResetKey = stageIndex * 10 + languageSubStep",
        "دهانهٔ باز نشانهٔ >",
    ):
        assert token in screen, f"Preview implementation missing {token}"
    assert "less_than" not in screen
    assert "scrollResetKey: Int = stageIndex" in scaffold
    assert "LaunchedEffect(stageIndex, scrollResetKey)" in scaffold
    assert 'Text("<")' not in screen
    assert "≠" not in screen
    assert "MathAdventureDatabase" not in screen
    assert "PilotProgressRepository" not in screen
    assert "androidx.room" not in screen

    route = 'const val WORLD3_GREATER_THAN_VERTICAL_SLICE = "world3-greater-than-page80-preview"'
    assert route in nav
    assert "composable(AppRoute.WORLD3_GREATER_THAN_VERTICAL_SLICE)" in nav
    assert "World3GreaterThanVerticalSliceScreen(onExit" in nav
    assert "navController.navigate(AppRoute.WORLD3_GREATER_THAN_VERTICAL_SLICE)" not in nav
    home = nav.split("composable(AppRoute.HOME)", 1)[1].split("composable(AppRoute.LESSON_INTRO)", 1)[0]
    assert "WORLD3_GREATER_THAN_VERTICAL_SLICE" not in home
    assert '"g1-compare-sets-001" -> LessonSceneArtwork' in art

    for token in (
        "offlineHandsOnMustBeAcknowledgedBeforeTheVisualModel",
        "page80ReviewsEqualityBeforeIntroducingGreaterThanAndCompletesTransfer",
        "pairingCannotBeSubmittedUntilEveryMemberOfTheSmallerGroupHasAPair",
        "twoProgressiveHintsDoNotUnlockAnUnansweredSymbolChoice",
        "changingFromEqualityReviewToGreaterThanResetsTheStageContentScroll",
    ):
        assert token in test, f"Compose QA test missing {token}"
    assert "validate_native_world3_greater_than_preview.py" in workflow
    assert "design_draft_not_for_production" in doc and "Room v5" in doc

    print("NATIVE WORLD 3 PAGE 80 GREATER-THAN QA PREVIEW: PASS")
    print("- Five page-traced Draft Activities remain outside the active Pilot Pack.")
    print("- Seven stages preserve offline hands-on, visual comparison, review of =, introduction of >, practice, transfer and evidence.")
    print("- Only greater_than and equal option types are present; < and ≠ are excluded.")
    print("- No Room, Pilot Progress, Release or active Activity IDs are changed.")


if __name__ == "__main__":
    main()
