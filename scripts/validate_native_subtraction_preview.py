#!/usr/bin/env python3
"""Static contract check for the native Section 5 SUB-001 learning preview."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CANDIDATES = ROOT / "docs/curriculum/vertical_slices/world-1-section-05/g1-combine-remove-sub-001/ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = ROOT / "docs/curriculum/vertical_slices/world-1-section-05/g1-combine-remove-sub-001/STAGE_MAP_PROPOSAL_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/SubtractionVerticalSliceScreen.kt"
STAGES = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/SubtractionVerticalSliceStages.kt"
NAVIGATION = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/SubtractionVerticalSliceScreenTest.kt"


def main() -> None:
    candidates = json.loads(CANDIDATES.read_text(encoding="utf-8"))
    stage_map = json.loads(STAGE_MAP.read_text(encoding="utf-8"))
    pack = json.loads(PACK.read_text(encoding="utf-8"))
    screen = SCREEN.read_text(encoding="utf-8")
    stages = STAGES.read_text(encoding="utf-8")
    navigation = NAVIGATION.read_text(encoding="utf-8")
    workflow = WORKFLOW.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")

    assert candidates["status"] == "design_draft_not_for_production"
    activities = candidates["activities"]
    assert len(activities) == 3
    expected = [
        ("g1-combine-remove-sub-foundation-a1", "hands_on", 3, 1, 2),
        ("g1-combine-remove-sub-guided-a2", "guided_practice", 5, 2, 3),
        ("g1-combine-remove-sub-transfer-a3", "learning_transfer", 4, 2, 2),
    ]
    for activity, row in zip(activities, expected, strict=True):
        activity_id, stage_id, total, removed, remaining = row
        assert activity["activityId"] == activity_id
        assert activity["stageId"] == stage_id
        assert activity["skillIds"] == ["MA-G1-SUB-001"]
        prompt = activity["interaction"]["promptData"]
        assert prompt["totalCount"] == total
        assert prompt["removedCount"] == removed
        assert activity["answerKey"]["expected"] == remaining == total - removed
        assert activity["interaction"]["type"] == "remove_objects"
        assert activity["sourceTrace"]["printedPages"] == [31]
        instruction = activity["instruction"]["textFa"]
        assert "−" not in instruction and "-" not in instruction

    design_stages = stage_map["stages"]
    assert [item["key"] for item in design_stages] == [
        "story", "hands_on", "visual_model", "math_symbol",
        "guided_practice", "transfer", "evidence",
    ]
    language_stage = next(item for item in design_stages if item["key"] == "math_symbol")
    assert language_stage["activityIds"] == []
    assert "بدون نماد رسمی" in language_stage["titleFa"]

    active_ids = {
        activity["activityId"]
        for lesson in pack["lessons"]
        for activity in lesson["activities"]
    }
    assert not {row[0] for row in expected} & active_ids
    assert len(pack["lessons"]) == 7
    assert sum(len(lesson["activities"]) for lesson in pack["lessons"]) == 41

    for symbol in (
        "LessonStageScaffold(",
        "RemoveObjectsBoard(",
        "evaluateSelectedTotal(",
        "SubtractionStoryStageContent()",
        "SubtractionHandsOnStageContent(",
        "SubtractionVisualModelStageContent(",
        "SubtractionLanguageStageContent()",
        "SubtractionGuidedPracticeStageContent(",
        "SubtractionTransferStageContent(",
        "SubtractionEvidenceStageContent(",
    ):
        assert symbol in screen + stages, f"Native implementation missing {symbol}"

    for title in (
        "داستان و موقعیت", "تجربهٔ عینی", "بازنمایی دیداری",
        "زبان ریاضی؛ بدون نماد رسمی", "تمرین هدایت‌شده",
        "انتقال یادگیری", "شاهد یادگیری",
    ):
        assert title in screen, f"Stage title missing: {title}"

    assert "−" not in screen + stages
    assert "MathAdventureDatabase" not in screen + stages
    assert "androidx.room" not in screen + stages
    assert "SUBTRACTION_VERTICAL_SLICE" in navigation
    assert "composable(AppRoute.SUBTRACTION_VERTICAL_SLICE)" in navigation
    assert "SubtractionVerticalSliceScreen(onExit" in navigation
    assert "navController.navigate(AppRoute.SUBTRACTION_VERTICAL_SLICE)" not in navigation
    assert "validate_native_subtraction_preview.py" in workflow
    assert "SubtractionVerticalSliceScreenTest" in test
    assert "foundationStageRequiresConcreteRemovalBeforeContinuing" in test
    assert "visualModelAllowsRetryAndGatesProgressUntilRemainingCountIsCorrect" in test
    assert "guidedPracticeAndTransferRequireTheirOwnIndependentAttempts" in test

    print("NATIVE SUBTRACTION PREVIEW STATIC VALIDATION: PASS")
    print("- Seven stages are implemented in a Compose-only QA preview.")
    print("- SUB-001 concrete, guided and transfer activities match the authored candidates.")
    print("- The Section 5 language stage stays free of the formal subtraction symbol.")
    print("- Candidate activities remain outside the active 41-activity Pilot Pack.")
    print("- The preview does not persist to Room and is not exposed as a student Home action.")
    print("NOTE: Android compilation and Emulator tests are separate gates.")


if __name__ == "__main__":
    main()
