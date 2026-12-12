#!/usr/bin/env python3
"""Guard owner-bound interaction draft callbacks from stale activity/session writes."""
from __future__ import annotations

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
UI_STATE = ROOT / "android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotAppUiState.kt"
VIEW_MODEL = ROOT / "android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotSessionViewModel.kt"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/screens/PilotActivityScreen.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/data/progress/PilotProgressPersistenceTest.kt"
RENDERER = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt"
RUNNER = ROOT / "android/scripts/run-instrumentation-on-emulator.sh"


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def main() -> None:
    ui_state = UI_STATE.read_text(encoding="utf-8")
    view_model = VIEW_MODEL.read_text(encoding="utf-8")
    screen = SCREEN.read_text(encoding="utf-8")
    renderer = RENDERER.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")
    runner = RUNNER.read_text(encoding="utf-8")

    for token in (
        "data class InteractionDraftTarget(",
        "val activityId: String",
        "val isReviewMode: Boolean",
        "val sessionId: String?",
        "val packId: String?",
        "val contentReleaseId: String?",
        "val interactionDraftTarget: InteractionDraftTarget?",
    ):
        if token not in ui_state:
            fail("draft owner must include stable activity and persistence-scope identity: " + token)
    if 'stateKey: Any = "preview"' not in renderer:
        fail("renderer subtree key must accept the immutable owner token")
    if "stateKey = draftTarget" not in screen:
        fail("renderer subtree must be keyed by the complete activity/session owner")
    if "rememberSaveable(draftTarget.activityId, draftTarget.isReviewMode, draftTarget.sessionId, draftTarget.packId, draftTarget.contentReleaseId)" not in screen:
        fail("pause state must use the complete activity/session owner")
    if "onSaveInteractionDraft: (InteractionDraftTarget, String) -> Unit" not in screen:
        fail("PilotActivityScreen must pass the captured draft owner to the ViewModel")
    if "onSaveInteractionDraft(draftTarget, compactState)" not in screen:
        fail("renderer draft callback must close over the owner from its composing activity")
    if "current.interactionDraftTarget != target" not in view_model:
        fail("ViewModel must reject draft writes whose owner no longer matches the active screen")
    if "latest.interactionDraftTarget == target" not in view_model:
        fail("ViewModel must not apply late persistence results to a different screen")
    if "staleInteractionDraftOwnerCannotWriteIntoTheCurrentReviewActivity" not in test:
        fail("missing stale renderer callback persistence regression")
    if "EXPECTED_TEST_COUNT=212" not in runner:
        fail("emulator runner must include the stale interaction-draft owner regression")

    print("PASS: interaction draft writes are scoped to the originating activity and session")


if __name__ == "__main__":
    main()
