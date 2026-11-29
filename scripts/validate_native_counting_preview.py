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
APP = "\\n".join(path.read_text(encoding="utf-8") for path in (ROOT / "android/app/src/main/java/com/mathadventure/app/ui").rglob("*.kt"))


def normalize(value: str) -> str:
    return re.sub(r"[\u064b-\u065f\u0670\u200c\u200f\s]", "", value)


def main() -> None:
    stage_map = json.loads(STAGE_MAP.read_text(encoding="utf-8"))
    screen = SCREEN.read_text(encoding="utf-8")
    stage_components = STAGES.read_text(encoding="utf-8")
    board_components = BOARDS.read_text(encoding="utf-8")
    implementation = "\\n".join((screen, stage_components, board_components))
    app = APP.read_text(encoding="utf-8")

    stages = stage_map.get("stages", [])
    assert len(stages) == 7, f"Expected 7 stage records, got {len(stages)}"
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
        "GuidedPracticeStageContent(",
        "TransferStageContent(",
        "EvidenceStageContent(",
        "ActivityAnswerEvaluator.evaluate(",
        "ActivityPromptVisualContract.objectAssetIds",
        "ActivityPromptVisualContract.countSequenceLayouts",
        "ActivityPromptVisualContract.countTotalLayouts",
    ):
        assert symbol in implementation, f"Required native preview implementation missing: {symbol}"

    for variable, expected_size in (
        ("countingBeadIds", 4),
        ("guidedBeadIds", 3),
        ("transferLeafIds", 5),
    ):
        match = re.search(rf"(?:private|internal) val {variable} = listOf\(([^)]*)\)", screen)
        assert match, f"Expected stable ID list missing: {variable}"
        identifiers = re.findall(r'"([^"]+)"', match.group(1))
        assert len(identifiers) == expected_size, f"Unexpected size for {variable}: {identifiers}"
        assert len(set(identifiers)) == expected_size, f"Duplicate IDs in {variable}: {identifiers}"

    assert "ExpectedAnswer.UniqueIds" in implementation
    assert "CountingBoardMode.COUNT_SEQUENCE" in implementation
    assert "CountingBoardMode.COUNT_TOTAL" in implementation
    assert "internal enum class CountingBoardMode" in board_components
    assert "internal fun CountingBoard(" in board_components
    assert "clickAction?.let" in board_components  # nullable callback is narrowed before clickable()
    assert "import androidx.compose.ui.graphics.Color" in implementation
    assert "2 -> beadResult == EvaluationResult.CORRECT" in screen
    assert "5 -> guidedComplete" in screen
    assert "6 -> transferComplete" in screen
    assert "tapOrderMatters" not in implementation  # order is intentionally not an acceptance rule
    assert "import androidx.room" not in implementation and "MathAdventureDatabase" not in implementation
    assert "COUNTING_VERTICAL_SLICE" in app
    assert "onOpenVerticalSlice" in app
    assert "پیش‌نمایش هفت‌مرحله‌ای درس شمارش" in app
    assert "CountingVerticalSliceScreen(onExit" in app

    for drawable in ("world_counting_garden", "mascot_point"):
        assert (ROOT / f"android/app/src/main/res/drawable-nodpi/{drawable}.webp").is_file(), drawable

    print("NATIVE COUNTING PREVIEW STATIC VALIDATION: PASS")
    print("- Seven stage titles mapped from STAGE_MAP")
    print("- Compose route reachable from Home")
    print("- CountingBoard, CountableToken, CountedTray, FiveFrame, FingerModel, numeral and evidence components present")
    print("- Domain evaluator used; no Room persistence in the draft preview")
    print("NOTE: this is static validation only; it does not compile or run Compose.")


if __name__ == "__main__":
    main()
