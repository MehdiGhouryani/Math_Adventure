#!/usr/bin/env python3
"""Validate the isolated native QA preview for World 2 Section 6 removal."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SLICE = ROOT / "docs/curriculum/vertical_slices/world-2-section-06/g1-world2-remove-001"
STAGE = SLICE / "STAGE_MAP_V0.1.json"
CANDIDATES = SLICE / "ACTIVITY_CANDIDATES_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World2RemoveVerticalSliceScreen.kt"
BOARD = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/activities/ArithmeticActivityRenderers.kt"
NAVIGATION = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World2RemoveVerticalSliceScreenTest.kt"


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def main() -> None:
    stage = load(STAGE)
    candidates = load(CANDIDATES)
    pack = load(PACK)
    screen = SCREEN.read_text(encoding="utf-8")
    board = BOARD.read_text(encoding="utf-8")
    navigation = NAVIGATION.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")

    lesson_id = "g1-world2-remove-001"
    if stage.get("lessonId") != lesson_id or candidates.get("lessonId") != lesson_id:
        fail("native preview must match the Section 6 removal/remained lesson")
    if stage.get("status") != "design_draft_not_for_production":
        fail("Stage Map must remain Draft")
    if candidates.get("status") != "design_draft_not_for_production":
        fail("Candidate Activities must remain Draft")
    if stage.get("source", {}).get("sectionNumbers") != [6]:
        fail("Stage Map must remain attached to Section 6")
    if stage.get("skillIds") != ["MA-G1-SUB-001"]:
        fail("Stage Map must retain only the source-aligned SUB-001 skill")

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
    hands_on = by_key["hands_on"]
    if hands_on.get("activityIds") or hands_on.get("interaction", {}).get("mode") != "offline_manipulative":
        fail("hands-on must remain a real-world physical activity without a digital Attempt")
    if by_key["visual_model"].get("activityIds") != ["g1-world2-remove-001-a1"]:
        fail("visual stage must preserve A1")
    if by_key["math_symbol"].get("activityIds") != ["g1-world2-remove-001-a2"]:
        fail("language/result stage must preserve A2")
    if by_key["guided_practice"].get("activityIds") != ["g1-world2-remove-001-a3"]:
        fail("guided practice must preserve A3")
    if by_key["transfer"].get("activityIds") != ["g1-world2-remove-001-a4"]:
        fail("transfer stage must preserve A4")
    if by_key["evidence"].get("activityIds") != []:
        fail("evidence stage must review existing observations without creating a new Activity")
    if by_key["evidence"].get("interaction", {}).get("masteryPromotion") is not False:
        fail("evidence review must not promote mastery")

    activity_items = candidates.get("activities", [])
    if len(activity_items) != 4:
        fail("removal lesson must retain exactly four Candidate Activities")
    activity_by_id = {item.get("activityId"): item for item in activity_items}
    if len(activity_by_id) != 4:
        fail("removal lesson has duplicate Candidate Activity IDs")

    expected = {
        "g1-world2-remove-001-a1": ("visual_representation", 5, 2, 3),
        "g1-world2-remove-001-a2": ("language_symbol", 4, 1, 3),
        "g1-world2-remove-001-a3": ("guided_practice", 3, 2, 1),
        "g1-world2-remove-001-a4": ("learning_transfer", 2, 2, 0),
    }
    for activity_id, (stage_id, total, removed, remaining) in expected.items():
        activity = activity_by_id.get(activity_id)
        if activity is None or activity.get("stageId") != stage_id:
            fail(f"{activity_id}: native preview/Stage Map link mismatch")
        if "MA-G1-SUB-001" not in activity.get("skillIds", []):
            fail(f"{activity_id}: SUB-001 evidence link is missing")
        prompt = activity.get("interaction", {}).get("promptData", {})
        if prompt.get("totalCount") != total or prompt.get("removedCount") != removed:
            fail(f"{activity_id}: removal counts do not match the authored lesson")
        if total - removed != remaining:
            fail(f"{activity_id}: authored arithmetic invariant is invalid")
        if activity.get("answerKey", {}).get("expected") != remaining:
            fail(f"{activity_id}: answer key does not match remaining-object count")
        trace = activity.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [6] or trace.get("printedPages") != [38, 40]:
            fail(f"{activity_id}: Source Trace must remain concept-aligned to Section 6 pp. 38 and 40")
        if trace.get("sourceType") != "original_product_content":
            fail(f"{activity_id}: product-authored content must not be presented as textbook transcription")

    # The complete-empty-set example is a product extension, not a claim about
    # direct textbook instruction of zero on pages 38 or 40.
    zero_note = activity_by_id["g1-world2-remove-001-a4"].get("sourceTrace", {}).get("note", "")
    if "بسط محصولی" not in zero_note or "نه ادعای تدریس مستقیم صفر" not in zero_note:
        fail("A4 must explicitly distinguish the empty-set/zero extension from direct textbook instruction")

    runtime_ids = {
        activity.get("activityId")
        for lesson in pack.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    if pack.get("contentReleaseId") != "world-1-0.37.0-draft-001":
        fail("active World 1 Runtime Release must remain unchanged")
    if set(activity_by_id) & runtime_ids:
        fail("World 2 removal Candidate Activities must not leak into the active Pilot Pack")

    for required in (
        "internal fun World2RemoveVerticalSliceScreen(",
        "LessonStageScaffold(",
        "StageSceneIllustration(",
        "MascotGuide(",
        "RemoveObjectsBoard(",
        "RemovePhysicalHandsOnStage(",
        "RemoveEvidenceStage(",
        "objectNameFa = objectNameFa",
        "objectUnitPluralFa = objectNameFa",
        "expected = 0",
        "بسط محصول",
        "بیرون از اپ",
    ):
        if required not in screen:
            fail(f"native removal preview is missing required behavior: {required}")
    for forbidden in (
        "import androidx.room",
        "PilotSessionViewModel",
        "PilotProgressRepository",
        "MathAdventureDatabase",
    ):
        if forbidden in screen:
            fail(f"QA preview must not access production persistence/session code: {forbidden}")

    if "objectNameFa: String = \"مهره\"" not in board:
        fail("RemoveObjectsBoard must preserve the prior default object label for existing lessons")
    if "objectUnitPluralFa: String = \"مهره\"" not in board or "stateDescription = \"$objectNameFa برداشته شده\"" not in board:
        fail("RemoveObjectsBoard must expose localized object names in its visible and accessibility labels")

    route = "WORLD2_REMOVE_VERTICAL_SLICE"
    if f"const val {route}" not in navigation:
        fail("QA navigation route constant is missing")
    if (
        f"composable(AppRoute.{route})" not in navigation
        or "World2RemoveVerticalSliceScreen(onExit" not in navigation
    ):
        fail("QA route is not connected to the native removal preview")
    if f"navigate(AppRoute.{route})" in navigation:
        fail("QA-only preview must not be added as a student-facing Home action")

    if "@Test" not in test or "section6RemovalLessonCompletesItsSevenStages" not in test:
        fail("end-to-end Compose instrumentation test is missing")
    for phrase in ("مرحلهٔ ۱ از ۷", "مرحلهٔ ۷ از ۷", "راهنمایی بیشتر", "بسط محصول", "صفر", "برگ‌های باقی‌مانده", "نشانگر‌های باقی‌مانده"):
        if phrase not in test:
            fail(f"Compose instrumentation test does not exercise: {phrase}")

    print(
        "PASS: World 2 Section 6 removal QA preview — seven stages, four Candidate Activities, "
        "offline physical work, empty-set caveat, source trace and active Runtime isolation."
    )


if __name__ == "__main__":
    main()
