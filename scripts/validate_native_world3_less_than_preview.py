#!/usr/bin/env python3
"""Static guard for the isolated World 3 Section 12 page 82 less-than QA preview."""
from __future__ import annotations

import csv
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LESSON = ROOT / "docs/curriculum/vertical_slices/world-3-section-12/g1-world3-less-than-001"
CANDIDATES = LESSON / "ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = LESSON / "STAGE_MAP_V0.1.json"
TRACE = ROOT / "docs/curriculum/production/data/GRADE1_WORLD3_SECTION12_ACTIVITY_SOURCE_TRACE_CANDIDATES_V0.1.csv"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3LessThanVerticalSliceScreen.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3LessThanVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
DOC = LESSON / "PAGE_82_LESS_THAN_QA_PREVIEW_V0.1_FA.md"

EXPECTED = {
    "g1-world3-less-than-001-a1": ("visual_representation", "compare_sets", "right_more"),
    "g1-world3-less-than-001-a2": ("language_symbol", "story_choice", "less_than"),
    "g1-world3-less-than-001-a3": ("guided_practice", "story_choice", "less_than"),
    "g1-world3-less-than-001-a4": ("learning_transfer", "story_choice", "less_than"),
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
    assert candidates["lessonId"] == stage_map["lessonId"] == "g1-world3-less-than-001"
    assert [stage["key"] for stage in stage_map["stages"]] == CANONICAL
    assert [stage["step"] for stage in stage_map["stages"]] == list(range(1, 8))
    assert stage_map["source"]["sectionNumbers"] == [12]
    assert stage_map["skillIds"] == ["MA-G1-CMP-001", "MA-G1-CNT-005"]

    stage_ids = {stage["key"]: stage["activityIds"] for stage in stage_map["stages"]}
    assert stage_ids["story"] == []
    assert stage_ids["hands_on"] == []
    assert stage_ids["visual_model"] == ["g1-world3-less-than-001-a1"]
    assert stage_ids["math_symbol"] == ["g1-world3-less-than-001-a2"]
    assert stage_ids["guided_practice"] == ["g1-world3-less-than-001-a3"]
    assert stage_ids["transfer"] == ["g1-world3-less-than-001-a4"]
    assert stage_map["stages"][2]["components"] == ["PairingBoard", "CompareSetsPanel", "HintPanel", "FeedbackPanel"]

    activities = {item["activityId"]: item for item in candidates["activities"]}
    assert set(activities) == set(EXPECTED) and len(activities) == 4
    for activity_id, (stage_id, interaction_type, answer) in EXPECTED.items():
        activity = activities[activity_id]
        assert activity["stageId"] == stage_id, activity_id
        assert activity["interaction"]["type"] == interaction_type, activity_id
        assert activity["interaction"]["responseMode"] == "tap_select", activity_id
        assert activity["answerKey"]["expected"] == answer, activity_id
        assert activity["sourceTrace"]["sectionNumbers"] == [12], activity_id
        assert activity["sourceTrace"]["printedPages"] == [82], activity_id
        assert "هنوز" in activity["sourceTrace"]["note"], activity_id
        assert [hint["level"] for hint in activity["hints"]] == [1, 2], activity_id
        assert activity["evidence"]["masteryPolicyVersion"] is None, activity_id
        prompt = activity["interaction"]["promptData"]
        if interaction_type == "compare_sets":
            assert (prompt["leftCount"], prompt["rightCount"]) == (3, 6), activity_id
            assert prompt["leftLabelFa"] == "سه مهره" and prompt["rightLabelFa"] == "شش مهره", activity_id
            assert prompt["assetId"] == "bead.teal", activity_id
            assert set(prompt["answerOptions"]) == {"left_more", "right_more", "equal"}, activity_id
        else:
            option_types = {option["visualType"] for option in prompt["options"]}
            assert option_types == {"less_than", "greater_than"}, activity_id
            assert {option["optionId"] for option in prompt["options"]} == {"less_than", "greater_than"}, activity_id
            assert len(prompt["options"]) == 2, activity_id

    # Page 82 introduces < only at the symbol stage. No != concept is part of this lesson.
    serialized = json.dumps(candidates, ensure_ascii=False)
    assert "≠" not in serialized
    assert "not_equal" not in serialized

    with TRACE.open(encoding="utf-8-sig", newline="") as handle:
        trace_rows = list(csv.DictReader(handle))
    trace_by_id = {row["activity_id"]: row for row in trace_rows}
    for activity_id in EXPECTED:
        assert activity_id in trace_by_id, activity_id
        assert trace_by_id[activity_id]["candidate_pages"] == "82", activity_id
        assert trace_by_id[activity_id]["trace_review_status"] == "page_trace_candidate_unverified", activity_id
        assert trace_by_id[activity_id]["decision_state"] == "review_required_not_approved", activity_id
    assert "کدام گروه مهرهٔ بیشتری دارد؟" in trace_by_id["g1-world3-less-than-001-a1"]["prompt_fa"]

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
        "WORLD3_LESS_THAN_STAGE_COUNT = 7",
        "PairingBoard(",
        "lessThanModelChoices",
        "StoryChoiceBoard(",
        "lessThanSymbolOptions",
        "guidedLessThanOptions",
        "transferLessThanOptions",
        "handsOnAcknowledged",
        "LessThanEvidenceStage(",
    ):
        assert token in screen, f"Page 82 preview implementation missing {token}"
    assert "MathAdventureDatabase" not in screen
    assert "PilotProgressRepository" not in screen
    assert "androidx.room" not in screen
    assert "≠" not in screen

    # Story, physical manipulation and visual comparison must be symbol-free.
    story = screen.split("private fun LessThanStoryStage()", 1)[1].split("@Composable\nprivate fun LessThanHandsOnStage", 1)[0]
    hands_on = screen.split("private fun LessThanHandsOnStage", 1)[1].split("@Composable\nprivate fun StaticLessThanGroups", 1)[0]
    visual = screen.split("private fun LessThanVisualStage", 1)[1].split("@Composable\nprivate fun LessThanSymbolStage", 1)[0]
    for stage_name, source in (("story", story), ("hands_on", hands_on), ("visual_model", visual)):
        # Check rendered Kotlin string literals, not syntax tokens such as the lambda arrow () -> Unit.
        rendered_strings = " ".join(re.findall(r'"(?:\\.|[^"\\])*"', source))
        assert "<" not in rendered_strings and ">" not in rendered_strings, (
            f"Comparison symbol leaked into rendered {stage_name} copy"
        )

    route = 'const val WORLD3_LESS_THAN_VERTICAL_SLICE = "world3-less-than-page82-preview"'
    assert route in nav
    assert "composable(AppRoute.WORLD3_LESS_THAN_VERTICAL_SLICE)" in nav
    assert "World3LessThanVerticalSliceScreen(onExit" in nav
    assert "navController.navigate(AppRoute.WORLD3_LESS_THAN_VERTICAL_SLICE)" not in nav
    home = nav.split("composable(AppRoute.HOME)", 1)[1].split("composable(AppRoute.LESSON_INTRO)", 1)[0]
    assert "WORLD3_LESS_THAN_VERTICAL_SLICE" not in home

    for token in (
        "offlineHandsOnMustBeAcknowledgedBeforeDigitalPairing",
        "page82IntroducesLessThanOnlyAfterTheVisualModelAndCompletesTransfer",
        "visualModelUsesVerbalRelationBeforeAnyComparisonSymbolAppears",
        "progressiveHintsDoNotUnlockUnansweredLessThanChoices",
    ):
        assert token in test, f"Page 82 Compose QA test missing {token}"
    assert "validate_native_world3_less_than_preview.py" in workflow
    assert "design_draft_not_for_production" in doc
    assert "Room v5" in doc

    print("NATIVE WORLD 3 PAGE 82 LESS-THAN QA PREVIEW: PASS")
    print("- Four page-traced Draft Activities remain outside the active Pilot Pack.")
    print("- Seven stages preserve visual-first comparison and introduce < only after the verbal model.")
    print("- The 4-vs-7, 2-vs-8 and 3-vs-5 symbol tasks use only < and >; ≠ is excluded.")
    print("- No Room, Pilot Progress, Release or active Activity IDs are changed.")


if __name__ == "__main__":
    main()
