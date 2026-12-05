#!/usr/bin/env python3
"""Static source/contract check for the native Compose counting lesson preview.

This does not compile Kotlin or execute Compose. Android Build and device QA remain separate gates.
"""
from __future__ import annotations

import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
STAGE_MAP = ROOT / "docs/curriculum/vertical_slices/g1-counting-001/STAGE_MAP_V0.1.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/CountingVerticalSliceScreen.kt"
STAGES = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/CountingVerticalSliceStages.kt"
BOARDS = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/CountingVerticalSliceBoards.kt"
APP_DIR = ROOT / "android/app/src/main/java/com/mathadventure/app/ui"
NAVIGATION = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
PILOT_PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"


def normalize(value: str) -> str:
    return re.sub(r"[\u064b-\u065f\u0670\u200c\u200f\s]", "", value)


def main() -> None:
    stage_map = json.loads(STAGE_MAP.read_text(encoding="utf-8"))
    screen = SCREEN.read_text(encoding="utf-8")
    stage_components = STAGES.read_text(encoding="utf-8")
    board_components = BOARDS.read_text(encoding="utf-8")
    implementation = "\\n".join((screen, stage_components, board_components))
    app = "\\n".join(path.read_text(encoding="utf-8") for path in APP_DIR.rglob("*.kt"))
    navigation = NAVIGATION.read_text(encoding="utf-8")
    pilot_pack = json.loads(PILOT_PACK.read_text(encoding="utf-8"))

    stages = stage_map.get("stages", [])
    assert {"MA-G1-CNT-001", "MA-G1-CNT-002", "MA-G1-CNT-003"}.issubset(set(stage_map.get("skillIds", [])))
    assert stages[4]["interaction"]["type"] == "visual_quantity_choice"
    assert stages[4]["interaction"]["requiresObjectTouch"] is False
    assert "objectIds" not in stages[4]["interaction"]
    assert stages[5]["interaction"]["type"] == "tap_unique_set"
    assert "expectedTotal" not in stages[5]["interaction"]
    assert len(stages) == 7, f"Expected 7 stage records, got {len(stages)}"
    assert stages[2]["interaction"]["type"] == "visual_quantity_choice"
    assert stages[2]["interaction"]["expectedTotal"] == 5
    assert stages[2]["interaction"]["requiresObjectTouch"] is False
    assert stages[3]["interaction"]["type"] == "quantity_symbol_match"
    assert stages[3]["interaction"]["expectedValue"] == 5
    assert stages[3]["interaction"]["responseMode"] == "tap_select"
    stage_title_block = screen.split("val stageTitle = when (stageIndex)", 1)[1].split("val beadResult", 1)[0]
    for stage in stages:
        title = stage["titleFa"]
        assert normalize(title) in normalize(stage_title_block), f"Stage title missing in Compose mapping: {title}"

    for symbol in (
        "LessonStageScaffold(",
        "CountingBoard(",
        "CountableToken(",
        "CountedTray(",
        "FiveFrame(",
        "FingerModel(",
        "PersianNumeralCard(",
        "NumberChoiceRow(",
        "GuidedPracticeStageContent(",
        "TransferStageContent(",
        "EvidenceStageContent(",
        "ActivityAnswerEvaluator.evaluate(",
        "ActivityPromptVisualContract.objectAssetIds",
        "ActivityPromptVisualContract.countSequenceLayouts",
    ):
        assert symbol in implementation, f"Required native preview implementation missing: {symbol}"

    for variable, expected_size in (
        ("countingBeadIds", 4),
        ("transferLeafIds", 5),
    ):
        match = re.search(rf"(?:private|internal) val {variable} = listOf\(([^)]*)\)", screen)
        assert match, f"Expected stable ID list missing: {variable}"
        identifiers = re.findall(r'"([^"]+)"', match.group(1))
        assert len(identifiers) == expected_size, f"Unexpected size for {variable}: {identifiers}"
        assert len(set(identifiers)) == expected_size, f"Duplicate IDs in {variable}: {identifiers}"

    assert "ExpectedAnswer.UniqueIds" in implementation
    assert "CountingBoardMode.COUNT_SEQUENCE" in implementation
    assert "internal enum class CountingBoardMode" in board_components
    assert "internal fun CountingBoard(" in board_components
    assert "clickAction?.let" in board_components  # nullable callback is narrowed before clickable()
    assert "import androidx.compose.ui.graphics.Color" in implementation
    assert "2 -> beadResult == EvaluationResult.CORRECT" in screen
    assert "5 -> guidedComplete" in screen
    assert "6 -> transferComplete" in screen

    # The native preview must follow the canonical seven-stage learning map.
    visual_stage = stage_components.split("internal fun VisualModelStageContent(", 1)[1].split("@Composable", 1)[0]
    symbol_stage = stage_components.split("internal fun SymbolStageContent(", 1)[1].split("@Composable", 1)[0]
    guided_stage = stage_components.split("internal fun GuidedPracticeStageContent(", 1)[1].split("@Composable", 1)[0]
    transfer_stage = stage_components.split("internal fun TransferStageContent(", 1)[1].split("@Composable", 1)[0]
    assert "هر خانه یک برگ را نشان می‌دهد" in visual_stage and 'FiveFrame(filledCount = 5, assetId = "leaf.token")' in visual_stage
    assert "FingerModel(raisedFingers = 5)" in visual_stage
    assert "NumberChoiceRow(values = listOf(4, 5, 6)" in visual_stage
    assert "NumberChoiceRow(values = listOf(4, 5, 6)" in symbol_stage
    assert "answer == 5" in visual_stage and "answer > 0" in visual_stage
    assert "answer == 5" in symbol_stage and "answer > 0" in symbol_stage
    assert "PersianNumeralCard(value = 5" in symbol_stage
    assert "لازم نیست مهره‌ها را لمس کنی" in guided_stage
    assert "repeat(3) { index ->" in guided_stage and "onTap = null" in guided_stage
    assert "CountingBoard(" not in guided_stage and "onTapObject" not in guided_stage
    assert "NumberChoiceRow" not in transfer_stage and "answer:" not in transfer_stage
    assert "CountingBoardMode.COUNT_SEQUENCE" in transfer_stage
    assert "3 -> visualTotalComplete" in screen and "4 -> symbolMatchComplete" in screen
    assert "visualModelComplete = visualTotalComplete" in screen
    assert "symbolMatchComplete = symbolMatchComplete" in screen
    assert "guidedRecognitionResult" in screen and "transferNumberResult" not in screen
    assert "tapOrderMatters" not in implementation  # order is intentionally not an acceptance rule
    assert "import androidx.room" not in implementation and "MathAdventureDatabase" not in implementation
    assert "internal fun CountingVerticalSliceScreen(" in screen
    assert "COUNTING_VERTICAL_SLICE" in app  # Retained internal QA route.
    assert "onOpenVerticalSlice" not in app  # No student-facing Home entry.
    assert "پیش‌نمایش هفت‌مرحله‌ای درس شمارش" not in app
    assert "composable(AppRoute.COUNTING_VERTICAL_SLICE)" in navigation
    assert "CountingVerticalSliceScreen(onExit" in navigation
    assert "onOpenVerticalSlice" not in navigation
    assert "navController.navigate(AppRoute.COUNTING_VERTICAL_SLICE)" not in navigation

    # Transfer activity asset metadata must match promptData objects.
    counting_lesson = next(
        lesson for lesson in pilot_pack["lessons"]
        if lesson["lessonId"] == "g1-counting-001"
    )
    transfer = next(
        activity for activity in counting_lesson["activities"]
        if activity["activityId"] == "g1-counting-001-a5"
    )
    guided = next(
        activity for activity in counting_lesson["activities"]
        if activity["activityId"] == "g1-counting-001-a3"
    )
    assert guided["interaction"]["promptData"]["layoutVariant"] == "subitizing-dots"
    assert guided["answerKey"]["evaluationType"] == "numeric_value"
    assert guided["answerKey"]["expected"] == 3
    assert transfer["answerKey"]["evaluationType"] == "unique_selection"
    assert set(transfer["answerKey"]["expected"]) == {
        item["id"] for item in transfer["interaction"]["promptData"]["objects"]
    }
    prompt_asset_ids = {item["assetId"] for item in transfer["interaction"]["promptData"]["objects"]}
    manifest_asset_ids = {item["assetId"] for item in transfer["assets"]}
    assert prompt_asset_ids == {"leaf.token"}
    assert manifest_asset_ids == prompt_asset_ids
    assert transfer["assets"][0]["altTextFa"] == "برگ کوچک سبز"

    for drawable in ("world_counting_garden", "mascot_point"):
        assert (ROOT / f"android/app/src/main/res/drawable-nodpi/{drawable}.webp").is_file(), drawable

    print("NATIVE COUNTING PREVIEW STATIC VALIDATION: PASS")
    print("- Seven stage titles mapped from STAGE_MAP")
    print("- Internal preview route is retained for QA and is not exposed from the student Home")
    print("- Transfer asset manifest matches the leaf.token prompt objects")
    print("- CountingBoard, CountableToken, CountedTray, FiveFrame, FingerModel, numeral and evidence components present")
    print("- Domain evaluator used; no Room persistence in the draft preview")
    print("NOTE: this is static validation only; it does not compile or run Compose.")


if __name__ == "__main__":
    main()
