#!/usr/bin/env python3
"""Validate the isolated native QA preview for World 2 Section 6 composition."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SLICE = ROOT / "docs/curriculum/vertical_slices/world-2-section-06/g1-world2-combine-001"
STAGE = SLICE / "STAGE_MAP_V0.1.json"
CANDIDATES = SLICE / "ACTIVITY_CANDIDATES_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World2CombineVerticalSliceScreen.kt"
NAVIGATION = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World2CombineVerticalSliceScreenTest.kt"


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

    lesson_id = "g1-world2-combine-001"
    if stage.get("lessonId") != lesson_id or candidates.get("lessonId") != lesson_id:
        fail("native preview must match the authored Section 6 composition lesson")
    if stage.get("status") != "design_draft_not_for_production":
        fail("Stage Map must remain Draft")
    if candidates.get("status") != "design_draft_not_for_production":
        fail("Candidate Activities must remain Draft")
    if stage.get("source", {}).get("sectionNumbers") != [6]:
        fail("Stage Map must remain attached to Section 6")
    if stage.get("source", {}).get("printedPages") != [36, 42]:
        fail("Stage Map printed-page span must remain 36-42")

    expected_keys = [
        "story", "hands_on", "visual_model", "math_symbol",
        "guided_practice", "transfer", "evidence",
    ]
    stages = stage.get("stages", [])
    if [item.get("key") for item in stages] != expected_keys:
        fail("native preview must preserve all seven canonical stages in order")

    by_key = {item["key"]: item for item in stages}
    if by_key["story"].get("activityIds") != []:
        fail("story must remain unscored")
    for key in ("hands_on", "transfer"):
        item = by_key[key]
        if item.get("activityIds") or item.get("interaction", {}).get("mode") != "offline_manipulative":
            fail(f"{key} must remain a real-world physical activity without a digital Attempt")
    if by_key["visual_model"].get("activityIds") != [
        "g1-world2-combine-001-a1", "g1-world2-combine-001-a2"
    ]:
        fail("visual stage must preserve A1 composition and A2 story-choice evidence")
    if by_key["math_symbol"].get("activityIds") != ["g1-world2-combine-001-a3"]:
        fail("language/symbol stage must preserve A3")
    if by_key["guided_practice"].get("activityIds") != ["g1-world2-combine-001-a4"]:
        fail("guided practice must preserve A4")
    if by_key["evidence"].get("activityIds") != []:
        fail("evidence stage must review existing observations without creating a new Activity")

    activity_items = candidates.get("activities", [])
    if len(activity_items) != 4:
        fail("composition lesson must retain exactly four Candidate Activities")
    activity_by_id = {item.get("activityId"): item for item in activity_items}
    if len(activity_by_id) != 4:
        fail("composition lesson has duplicate Candidate Activity IDs")

    expected_stage_links = {
        "g1-world2-combine-001-a1": "visual_representation",
        "g1-world2-combine-001-a2": "visual_representation",
        "g1-world2-combine-001-a3": "language_symbol",
        "g1-world2-combine-001-a4": "guided_practice",
    }
    for activity_id, stage_id in expected_stage_links.items():
        activity = activity_by_id.get(activity_id)
        if activity is None or activity.get("stageId") != stage_id:
            fail(f"{activity_id}: native preview/Stage Map link mismatch")
    for activity_id, expected_pages in {
        "g1-world2-combine-001-a1": [37],
        "g1-world2-combine-001-a2": [41],
        "g1-world2-combine-001-a3": [37],
        "g1-world2-combine-001-a4": [37],
    }.items():
        if activity_by_id[activity_id].get("sourceTrace", {}).get("printedPages") != expected_pages:
            fail(f"{activity_id}: page-level Source Trace changed")
    for activity_id, expected_total in (
        ("g1-world2-combine-001-a1", 3),
        ("g1-world2-combine-001-a3", 3),
        ("g1-world2-combine-001-a4", 4),
    ):
        prompt = activity_by_id[activity_id].get("interaction", {}).get("promptData", {})
        if prompt.get("firstCount", -1) + prompt.get("secondCount", -1) != expected_total:
            fail(f"{activity_id}: combination total is invalid")
        if activity_by_id[activity_id].get("answerKey", {}).get("expected") != expected_total:
            fail(f"{activity_id}: answer key does not match the two groups")
    story = activity_by_id["g1-world2-combine-001-a2"]
    story_prompt = story.get("interaction", {}).get("promptData", {})
    if story.get("answerKey", {}).get("expected") != "combine":
        fail("A2 must identify joining/composition rather than removal")
    if {option.get("optionId") for option in story_prompt.get("options", [])} != {"combine", "remove"}:
        fail("A2 must keep the join/remove distinction visible")

    runtime_ids = {
        activity.get("activityId")
        for lesson in pack.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    if pack.get("contentReleaseId") != "world-1-0.37.0-draft-001":
        fail("World 1 Runtime Release must remain unchanged")
    if set(activity_by_id) & runtime_ids:
        fail("World 2 Candidate Activities must not leak into the active Pilot Pack")

    for required in (
        "internal fun World2CombineVerticalSliceScreen(",
        "LessonStageScaffold(",
        "StageSceneIllustration(",
        "MascotGuide(",
        "CombineGroupsBoard(",
        "StoryChoiceBoard(",
        "CombinePhysicalHandsOnStage(",
        "CombinePhysicalTransferStage(",
        "CombineEvidenceStage(",
        "offline_manipulative",
        "بدون Attempt",
        "برچسب تسلط",
    ):
        if required not in screen:
            fail(f"native screen is missing required seven-stage / physical / evidence behavior: {required}")
    for forbidden in (
        "import androidx.room",
        "PilotSessionViewModel",
        "PilotProgressRepository",
        "MathAdventureDatabase",
    ):
        if forbidden in screen:
            fail(f"QA preview must not access production persistence/session code: {forbidden}")

    route = "WORLD2_COMBINE_VERTICAL_SLICE"
    if f"const val {route}" not in navigation:
        fail("QA navigation route constant is missing")
    if f"composable(AppRoute.{route})" not in navigation or "World2CombineVerticalSliceScreen(onExit" not in navigation:
        fail("QA navigation route is not connected to the native preview")
    if f"navigate(AppRoute.{route})" in navigation:
        fail("QA-only preview must not be added as a student-facing Home action")

    if "@Test" not in test or "section6CombineLessonCompletesItsSevenStages" not in test:
        fail("end-to-end Compose instrumentation test is missing")
    for phrase in ("مرحلهٔ ۱ از ۷", "مرحلهٔ ۷ از ۷", "ترکیب همه", "راهنمایی بیشتر", "اشیای واقعی"):
        if phrase not in test:
            fail(f"Compose instrumentation test does not exercise: {phrase}")

    print("PASS: World 2 Section 6 native QA preview — seven stages, four authored Activities, physical work kept offline, evidence separated, active Runtime unchanged.")


if __name__ == "__main__":
    main()
