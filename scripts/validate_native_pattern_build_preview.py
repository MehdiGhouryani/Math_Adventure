#!/usr/bin/env python3
"""Guard the Section 1 pages 4-5 four-slot pattern-build QA preview."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CANDIDATE = ROOT / "docs/curriculum/vertical_slices/world-1-section-01/g1-pattern-build-001/ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = ROOT / "docs/curriculum/vertical_slices/world-1-section-01/g1-pattern-build-001/STAGE_MAP_PROPOSAL_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/PatternBuildVerticalSliceScreen.kt"
RENDERER = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/PatternBuildVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def main() -> None:
    candidate = json.loads(CANDIDATE.read_text(encoding="utf-8"))
    stage_map = json.loads(STAGE_MAP.read_text(encoding="utf-8"))
    pack = json.loads(PACK.read_text(encoding="utf-8"))
    screen = SCREEN.read_text(encoding="utf-8")
    renderer = RENDERER.read_text(encoding="utf-8")
    nav = NAV.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")
    workflow = WORKFLOW.read_text(encoding="utf-8")

    if candidate.get("status") != "design_draft_not_for_production":
        fail("pattern-build Candidate must remain Draft-only")
    activity = next(
        (item for item in candidate.get("activities", [])
         if item.get("activityId") == "g1-pattern-build-foundation-a1"),
        None,
    )
    if activity is None:
        fail("four-slot pattern-build Candidate is missing")
    if activity.get("stageId") != "hands_on" or activity.get("skillIds") != ["MA-G1-PAT-001"]:
        fail("Candidate must remain hands_on and measure only PAT-001")
    if activity.get("sourceTrace", {}).get("printedPages") != [4, 5]:
        fail("Candidate must retain its printed pages 4-5 source trace")

    prompt = activity.get("interaction", {}).get("promptData", {})
    if (
        prompt.get("sequence") != ["leaf", "star"]
        or prompt.get("repeatingUnit") != ["leaf", "star"]
        or prompt.get("constructionLength") != 4
        or prompt.get("constructionTiles") != ["leaf", "star", "leaf", "star", "heart"]
        or prompt.get("answerOptions") != [
            "leaf|star|leaf|star",
            "leaf|leaf|star|star",
            "star|leaf|star|leaf",
        ]
        or activity.get("answerKey", {}).get("expected") != "leaf|star|leaf|star"
    ):
        fail("preview no longer matches the authored four-slot Candidate")

    hands_on = next((stage for stage in stage_map.get("stages", []) if stage.get("key") == "hands_on"), None)
    if hands_on is None or "g1-pattern-build-foundation-a1" not in hands_on.get("activityIds", []):
        fail("four-slot Candidate is not in the proposed hands_on stage map")

    active_ids = {
        item.get("activityId")
        for lesson in pack.get("lessons", [])
        for item in lesson.get("activities", [])
    }
    if activity["activityId"] in active_ids:
        fail("pattern-build Candidate must not leak into the active Pilot Pack")

    for token in (
        "internal fun PatternBuildVerticalSliceScreen(",
        "LessonStageScaffold(",
        'lessonId = "g1-pattern-001"',
        "MascotGuide(",
        "ActivityPrompt.ContinuePattern(",
        "constructionLength = 4",
        'constructionTiles = listOf("leaf", "star", "leaf", "star", "heart")',
        "revealRepeatingUnit = true",
        "ActivityPromptRenderer(",
        "rememberSaveable",
        "hintLevel",
    ):
        if token not in screen:
            fail(f"pattern-build preview is missing required behavior: {token}")
    if "is ActivityPrompt.ContinuePattern ->" not in renderer or "PatternConstructionBoard(" not in renderer:
        fail("preview must use the production ContinuePattern/PatternConstructionBoard renderer path")
    for forbidden in ("PilotSessionViewModel", "PilotProgressRepository", "RoomDatabase", "ActivityAttempt"):
        if forbidden in screen:
            fail(f"QA preview must not access production persistence/session state: {forbidden}")

    route = 'const val PATTERN_BUILD_VERTICAL_SLICE = "pattern-build-section01-pages04-05-preview"'
    if route not in nav or "composable(AppRoute.PATTERN_BUILD_VERTICAL_SLICE)" not in nav:
        fail("pattern-build QA route is not registered")
    if "navController.navigate(AppRoute.PATTERN_BUILD_VERTICAL_SLICE)" in nav:
        fail("pattern-build preview must not be linked from learner-facing navigation")

    for token in (
        "section01PatternBuildRequiresFourOrderedSlotsAndSupportsUndoReset",
        "LayoutDirection.Rtl",
        "fontScale = 1.25f",
        "width(320.dp)",
        "قطعهٔ قلب شمارهٔ ۱",
        "جایگاه‌های الگو: ۴ از ۴",
        "بازگرداندن آخرین قطعهٔ الگو",
        "شروع دوبارهٔ چیدن الگو",
        "آفرین؛ واحد برگ و ستاره را دو بار به ترتیب ساختی.",
    ):
        if token not in test:
            fail(f"pattern-build Compose test is missing required coverage: {token}")

    if "validate_native_pattern_build_preview.py" not in workflow:
        fail("Contracts workflow must run the pattern-build preview validator")

    print("PASS: Section 1 pages 4-5 pattern-build QA preview | 4 ordered slots | distractor | undo/reset | RTL 320dp")


if __name__ == "__main__":
    main()
