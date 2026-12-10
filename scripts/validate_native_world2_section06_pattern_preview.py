#!/usr/bin/env python3
"""Validate the isolated native QA preview for World 2 Section 6 repeating patterns."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SLICE = ROOT / "docs/curriculum/vertical_slices/world-2-section-06/g1-world2-repeat-pattern-001"
STAGE = SLICE / "STAGE_MAP_V0.1.json"
CANDIDATES = SLICE / "ACTIVITY_CANDIDATES_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World2RepeatPatternVerticalSliceScreen.kt"
NAVIGATION = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World2RepeatPatternVerticalSliceScreenTest.kt"


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def main() -> None:
    stage = load(STAGE)
    candidates = load(CANDIDATES)
    pack = load(PACK)
    screen = SCREEN.read_text(encoding="utf-8")
    navigation = NAVIGATION.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")

    lesson_id = "g1-world2-repeat-pattern-001"
    if stage.get("lessonId") != lesson_id or candidates.get("lessonId") != lesson_id:
        fail("native preview must match the Section 6 repeating-pattern lesson")
    if stage.get("status") != "design_draft_not_for_production":
        fail("Stage Map must remain Draft")
    if candidates.get("status") != "design_draft_not_for_production":
        fail("Candidate Activities must remain Draft")
    if stage.get("skillIds") != ["MA-G1-PAT-001"]:
        fail("Stage Map must retain only PAT-001")
    if stage.get("source", {}).get("sectionNumbers") != [6]:
        fail("Stage Map must remain attached to Section 6")

    expected_keys = [
        "story", "hands_on", "visual_model", "math_symbol",
        "guided_practice", "transfer", "evidence",
    ]
    stages = stage.get("stages", [])
    if [item.get("key") for item in stages] != expected_keys:
        fail("native preview must preserve all seven canonical stages in order")
    if any(item.get("status") != "draft" for item in stages):
        fail("all seven stages must remain Draft")

    by_key = {item["key"]: item for item in stages}
    if by_key["story"].get("activityIds") != []:
        fail("story must remain unscored")
    if by_key["hands_on"].get("activityIds") or by_key["hands_on"].get("interaction", {}).get("mode") != "offline_manipulative":
        fail("physical pattern-card stage must remain offline with no digital Attempt")
    if by_key["visual_model"].get("activityIds") != [
        "g1-world2-repeat-pattern-001-a1", "g1-world2-repeat-pattern-001-a2"
    ]:
        fail("visual stage must preserve A1 and A2")
    if by_key["math_symbol"].get("activityIds") != ["g1-world2-repeat-pattern-001-a3"]:
        fail("language stage must preserve A3")
    if by_key["guided_practice"].get("activityIds") != ["g1-world2-repeat-pattern-001-a4"]:
        fail("guided construction must preserve A4")
    if by_key["transfer"].get("activityIds") != ["g1-world2-repeat-pattern-001-a5"]:
        fail("transfer stage must preserve A5")
    if by_key["evidence"].get("activityIds") or by_key["evidence"].get("interaction", {}).get("masteryPromotion") is not False:
        fail("evidence review must remain unscored and must not promote mastery")

    items = candidates.get("activities", [])
    if len(items) != 5:
        fail("repeating-pattern lesson must retain exactly five Candidate Activities")
    activity_by_id = {item.get("activityId"): item for item in items}
    if len(activity_by_id) != 5:
        fail("repeating-pattern lesson has duplicate Candidate Activity IDs")

    expected = {
        "g1-world2-repeat-pattern-001-a1": (
            "visual_representation",
            ["heart", "leaf", "heart", "leaf", "heart"],
            ["heart", "leaf"],
            ["leaf", "star", "heart"],
            "leaf",
        ),
        "g1-world2-repeat-pattern-001-a2": (
            "visual_representation",
            ["leaf", "star", "star", "leaf", "star", "star"],
            ["leaf", "star", "star"],
            ["leaf", "star", "heart"],
            "leaf",
        ),
        "g1-world2-repeat-pattern-001-a3": (
            "language_symbol",
            ["star", "heart", "leaf", "star", "heart", "leaf"],
            ["star", "heart", "leaf"],
            ["unit_star_heart_leaf", "unit_star_leaf_heart", "unit_heart_star_leaf"],
            "unit_star_heart_leaf",
        ),
        "g1-world2-repeat-pattern-001-a4": (
            "guided_practice",
            ["leaf", "heart", "heart", "leaf", "heart"],
            ["leaf", "heart", "heart"],
            [
                "leaf|heart|heart|leaf|heart|heart",
                "leaf|heart|leaf|heart|heart|heart",
                "heart|leaf|heart|leaf|heart|heart",
            ],
            "leaf|heart|heart|leaf|heart|heart",
        ),
        "g1-world2-repeat-pattern-001-a5": (
            "learning_transfer",
            ["heart", "star", "heart", "star", "heart", "star", "heart"],
            ["heart", "star"],
            ["leaf", "star", "heart"],
            "star",
        ),
    }
    for activity_id, (stage_id, sequence, unit, options, answer) in expected.items():
        activity = activity_by_id.get(activity_id)
        if activity is None or activity.get("stageId") != stage_id:
            fail(f"{activity_id}: native preview/Stage Map link mismatch")
        if activity.get("skillIds") != ["MA-G1-PAT-001"]:
            fail(f"{activity_id}: PAT-001 evidence link is missing or altered")
        prompt = activity.get("interaction", {}).get("promptData", {})
        if prompt.get("sequence") != sequence or prompt.get("repeatingUnit") != unit:
            fail(f"{activity_id}: authored sequence/repeating unit changed")
        if prompt.get("answerOptions") != options:
            fail(f"{activity_id}: authored response options changed")
        if activity.get("answerKey", {}).get("expected") != answer:
            fail(f"{activity_id}: answer key does not match the repeating pattern")
        trace = activity.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [6] or trace.get("printedPages") != [39]:
            fail(f"{activity_id}: page-level Source Trace must remain Section 6, printed page 39")
        if trace.get("sourceType") != "original_product_content" or "محتوای اصیل محصول" not in trace.get("note", ""):
            fail(f"{activity_id}: authored app content must not be presented as textbook transcription")

    runtime_ids = {
        activity.get("activityId")
        for lesson in pack.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    if pack.get("contentReleaseId") != "world-1-0.37.0-draft-001":
        fail("active World 1 Runtime Release must remain unchanged")
    if set(activity_by_id) & runtime_ids:
        fail("World 2 repeating-pattern Candidate Activities must not leak into the active Pilot Pack")

    for token in (
        "internal fun World2RepeatPatternVerticalSliceScreen(",
        "LessonStageScaffold(",
        "StageSceneIllustration(",
        "MascotGuide(",
        "PatternStrip(",
        "PatternChoiceBoard(",
        "PatternConstructionBoard(",
        "RepeatPatternPhysicalStage(",
        "RepeatPatternEvidenceStage(",
        "WORLD2_PATTERN_A4_ANSWER",
    ):
        if token not in screen:
            fail(f"native repeating-pattern preview is missing required behavior: {token}")
    for forbidden in (
        "import androidx.room",
        "PilotSessionViewModel",
        "PilotProgressRepository",
        "MathAdventureDatabase",
        "recordSkillEvidence",
        "recordAttempt",
    ):
        if forbidden in screen:
            fail(f"QA preview must not access production session/evidence code: {forbidden}")

    route = "WORLD2_REPEAT_PATTERN_VERTICAL_SLICE"
    if f"const val {route}" not in navigation:
        fail("QA navigation route constant is missing")
    if f"composable(AppRoute.{route})" not in navigation or "World2RepeatPatternVerticalSliceScreen(onExit" not in navigation:
        fail("QA route is not connected to the native repeating-pattern preview")
    if f"navigate(AppRoute.{route})" in navigation:
        fail("QA-only preview must not be added as a student-facing Home action")

    if "@Test" not in test or "section6RepeatPatternLessonCompletesItsSevenStages" not in test:
        fail("end-to-end Compose instrumentation test is missing")
    for phrase in (
        "مرحلهٔ ۱ از ۷",
        "مرحلهٔ ۷ از ۷",
        "قطعهٔ برگ شمارهٔ ۱",
        "قطعهٔ قلب شمارهٔ ۴",
        "راهنمایی بیشتر",
        "دو چرخهٔ برگ، قلب، قلب",
    ):
        if phrase not in test:
            fail(f"Compose instrumentation test does not exercise: {phrase}")

    print(
        "PASS: World 2 Section 6 repeating-pattern QA preview — seven stages, five Candidate Activities, "
        "offline physical cards, two/three-shape units, active Runtime isolation."
    )


if __name__ == "__main__":
    main()
