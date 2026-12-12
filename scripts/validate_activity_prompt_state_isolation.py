#!/usr/bin/env python3
"""Ensure saveable prompt-board state is scoped to a stable activity identity."""
from __future__ import annotations

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RENDERER = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt"
PILOT = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/screens/PilotActivityScreen.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/DomainActivityBoardsTest.kt"
RUNNER = ROOT / "android/scripts/run-instrumentation-on-emulator.sh"


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def main() -> None:
    renderer = RENDERER.read_text(encoding="utf-8")
    pilot = PILOT.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")
    runner = RUNNER.read_text(encoding="utf-8")

    if "import androidx.compose.runtime.key" not in renderer:
        fail("ActivityPromptRenderer must use Compose key for saveable subtree identity")
    if 'stateKey: String = "preview"' not in renderer or "key(stateKey)" not in renderer:
        fail("ActivityPromptRenderer must scope the complete prompt subtree to stateKey")
    if "stateKey = task.activityId" not in pilot:
        fail("production PilotActivityScreen must key prompt state by ActivityTask.activityId")
    for token in (
        "activityPromptRendererScopesRememberedBoardStateToActivityIdentity",
        "stateKey = activeActivityId",
        'activeActivityId = "activity-b"',
        "جفت‌های پیدا‌شده: ۲ از ۸",
        "جفت‌های پیدا‌شده: ۱ از ۸",
    ):
        if token not in test:
            fail("missing same-prompt/different-activity state-isolation regression: " + token)
    if "EXPECTED_TEST_COUNT=207" not in runner:
        fail("emulator runner must expect the additional state-isolation instrumentation test")

    print("PASS: ActivityPromptRenderer state is scoped to ActivityTask identity")


if __name__ == "__main__":
    main()
