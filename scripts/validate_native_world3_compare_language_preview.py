#!/usr/bin/env python3
"""Static guard for the isolated World 3 Section 12 page 79 comparison preview."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
LESSON = ROOT / "docs/curriculum/vertical_slices/world-3-section-12/g1-world3-compare-language-001"
CANDIDATES = LESSON / "ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = LESSON / "STAGE_MAP_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3CompareLanguageVerticalSliceScreen.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3CompareLanguageVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"

EXPECTED = {
    "g1-world3-compare-language-001-a1": ("visual_representation", 3, 4, "right_more"),
    "g1-world3-compare-language-001-a2": ("visual_representation", 5, 3, "left_more"),
    "g1-world3-compare-language-001-a3": ("language_symbol", 4, 4, "equal"),
    "g1-world3-compare-language-001-a4": ("guided_practice", 2, 5, "right_more"),
    "g1-world3-compare-language-001-a5": ("learning_transfer", 5, 4, "left_more"),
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

    assert candidates["status"] == stage_map["status"] == "design_draft_not_for_production"
    assert candidates["lessonId"] == stage_map["lessonId"] == "g1-world3-compare-language-001"
    assert [stage["key"] for stage in stage_map["stages"]] == CANONICAL
    assert [stage["step"] for stage in stage_map["stages"]] == list(range(1, 8))
    assert stage_map["source"]["sectionNumbers"] == [12]
    assert stage_map["skillIds"] == ["MA-G1-CMP-001", "MA-G1-CNT-005"]
    assert stage_map["stages"][3]["titleFa"] == "زبان و واژهٔ ریاضی"

    activities = {item["activityId"]: item for item in candidates["activities"]}
    assert set(activities) == set(EXPECTED) and len(activities) == 5
    for activity_id, (stage_id, left_count, right_count, expected) in EXPECTED.items():
        activity = activities[activity_id]
        prompt = activity["interaction"]["promptData"]
        assert activity["stageId"] == stage_id, activity_id
        assert activity["interaction"]["type"] == "compare_sets", activity_id
        assert activity["interaction"]["responseMode"] == "tap_select", activity_id
        assert (prompt["leftCount"], prompt["rightCount"]) == (left_count, right_count), activity_id
        assert activity["answerKey"]["expected"] == expected, activity_id
        assert prompt["assetId"] == "bead.teal", activity_id
        assert activity["sourceTrace"]["sectionNumbers"] == [12], activity_id
        assert activity["sourceTrace"]["printedPages"] == [79], activity_id
        assert "هنوز" in activity["sourceTrace"]["note"], activity_id
        assert [hint["level"] for hint in activity["hints"]] == [1, 2], activity_id
        assert activity["evidence"]["masteryPolicyVersion"] is None, activity_id
        authored_copy = json.dumps(
            {"instruction": activity["instruction"], "prompt": prompt, "feedback": activity["feedback"]},
            ensure_ascii=False,
        )
        assert ">" not in authored_copy and "<" not in authored_copy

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
        "WORLD3_COMPARE_STAGE_COUNT = 7",
        "PairingBoard(",
        "world3CompareRelations",
        "گروه چپ بیشتر و گروه راست کمتر است",
        "گروه راست بیشتر و گروه چپ کمتر است",
        "دو گروه برابرند",
        "handsOnAcknowledged",
        "totalHintCount",
        "World3CompareEvidenceStage(",
        '"right_more"',
        '"left_more"',
        '"equal"',
    ):
        assert token in screen, f"Preview implementation missing {token}"
    assert 'Text(">")' not in screen and 'Text("<")' not in screen
    assert "MathAdventureDatabase" not in screen
    assert "PilotProgressRepository" not in screen
    assert "androidx.room" not in screen

    route = 'const val WORLD3_COMPARE_LANGUAGE_VERTICAL_SLICE = "world3-compare-language-page79-preview"'
    assert route in nav
    assert "composable(AppRoute.WORLD3_COMPARE_LANGUAGE_VERTICAL_SLICE)" in nav
    assert "World3CompareLanguageVerticalSliceScreen(onExit" in nav
    assert "navController.navigate(AppRoute.WORLD3_COMPARE_LANGUAGE_VERTICAL_SLICE)" not in nav
    home = nav.split("composable(AppRoute.HOME)", 1)[1].split("composable(AppRoute.LESSON_INTRO)", 1)[0]
    assert "WORLD3_COMPARE_LANGUAGE_VERTICAL_SLICE" not in home

    for token in (
        "offlineHandsOnStageMustBeAcknowledgedBeforeDigitalComparison",
        "page79ComparesBothDirectionsAndEqualityWithVerbalChoicesOnly",
        "incompletePairingCannotBeSubmittedAndAnUndonePairCanBeRebuilt",
        "progressiveHintsAppearOnRequestAndDoNotUnlockAnUnfinishedComparison",
    ):
        assert token in test, f"Compose QA test missing {token}"
    assert "validate_native_world3_compare_language_preview.py" in workflow

    print("NATIVE WORLD 3 PAGE 79 VERBAL-COMPARISON QA PREVIEW: PASS")
    print("- Five page-traced Draft Activities remain outside the active Pilot Pack.")
    print("- Seven stages preserve offline hands-on, pairing, language, guided practice, transfer and evidence review.")
    print("- Page 79 practices verbal relations only; formal comparison signs remain reserved for later page slices.")
    print("- No Room, Pilot Progress, Release or active Activity IDs are changed.")


if __name__ == "__main__":
    main()
