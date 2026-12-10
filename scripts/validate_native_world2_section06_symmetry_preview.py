#!/usr/bin/env python3
"""Validate the isolated native QA preview for World 2 Section 6 vertical symmetry."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SLICE = ROOT / "docs/curriculum/vertical_slices/world-2-section-06/g1-world2-symmetry-001"
STAGE = SLICE / "STAGE_MAP_V0.1.json"
CANDIDATES = SLICE / "ACTIVITY_CANDIDATES_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World2SymmetryVerticalSliceScreen.kt"
BOARD = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/activities/GeometryActivityRenderers.kt"
NAVIGATION = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World2SymmetryVerticalSliceScreenTest.kt"


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def parse_cell(cell_id: str) -> tuple[int, int]:
    if not (cell_id.startswith("r") and "c" in cell_id):
        fail(f"invalid cell id: {cell_id}")
    row, column = cell_id[1:].split("c", 1)
    return int(row), int(column)


def main() -> None:
    stage = load(STAGE)
    candidates = load(CANDIDATES)
    pack = load(PACK)
    screen = SCREEN.read_text(encoding="utf-8")
    board = BOARD.read_text(encoding="utf-8")
    navigation = NAVIGATION.read_text(encoding="utf-8")
    test = TEST.read_text(encoding="utf-8")

    lesson_id = "g1-world2-symmetry-001"
    if stage.get("lessonId") != lesson_id or candidates.get("lessonId") != lesson_id:
        fail("native preview must match the Section 6 vertical-symmetry lesson")
    if stage.get("status") != "design_draft_not_for_production":
        fail("Stage Map must remain Draft")
    if candidates.get("status") != "design_draft_not_for_production":
        fail("Candidate Activities must remain Draft")
    if stage.get("skillIds") != ["MA-G1-GEO-004"]:
        fail("Stage Map must retain only GEO-004")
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
        fail("physical stencil/paper stage must remain offline with no digital Attempt")
    expected_links = {
        "visual_model": ["g1-world2-symmetry-001-a1"],
        "math_symbol": ["g1-world2-symmetry-001-a2"],
        "guided_practice": ["g1-world2-symmetry-001-a3"],
        "transfer": ["g1-world2-symmetry-001-a4"],
    }
    for key, activity_ids in expected_links.items():
        if by_key[key].get("activityIds") != activity_ids:
            fail(f"{key} must preserve its authored Candidate Activity link")
    if by_key["evidence"].get("activityIds") or by_key["evidence"].get("interaction", {}).get("masteryPromotion") is not False:
        fail("evidence review must remain unscored and must not promote mastery")

    activities = candidates.get("activities", [])
    if len(activities) != 4:
        fail("symmetry lesson must retain exactly four Candidate Activities")
    activity_by_id = {item.get("activityId"): item for item in activities}
    if len(activity_by_id) != 4:
        fail("symmetry lesson has duplicate Candidate Activity IDs")

    for activity_id, activity in activity_by_id.items():
        prompt = activity.get("interaction", {}).get("promptData", {})
        if activity.get("skillIds") != ["MA-G1-GEO-004"]:
            fail(f"{activity_id}: GEO-004 trace is missing or altered")
        if prompt.get("rows") != 5 or prompt.get("columns") != 5:
            fail(f"{activity_id}: authored grid must remain 5 by 5")
        if prompt.get("axisOrientation") != "vertical" or prompt.get("axisIndex") != 2:
            fail(f"{activity_id}: all tasks must retain the vertical center axis")
        given = prompt.get("givenCells", [])
        expected = activity.get("answerKey", {}).get("expected", [])
        limit = prompt.get("selectionLimit")
        if not given or not expected or limit != len(expected):
            fail(f"{activity_id}: given cells, expected mirror set and selection limit must be consistent")
        mirrored = []
        for cell_id in given:
            row, column = parse_cell(cell_id)
            mirrored.append(f"r{row}c{2 * 2 - column}")
        if set(mirrored) != set(expected) or len(mirrored) != len(expected):
            fail(f"{activity_id}: expected cells are not exact vertical reflections across column 2")
        if not set(expected).issubset(set(prompt.get("selectableCells", []))):
            fail(f"{activity_id}: expected mirror cell is not selectable")
        trace = activity.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [6] or trace.get("printedPages") != [42]:
            fail(f"{activity_id}: page-level Source Trace must remain Section 6, printed page 42")
        if trace.get("sourceType") != "original_product_content" or "شبکهٔ ۵×۵" not in trace.get("note", ""):
            fail(f"{activity_id}: product-authored grid must remain distinct from textbook transcription")

    runtime_ids = {
        activity.get("activityId")
        for lesson in pack.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    if pack.get("contentReleaseId") != "world-1-0.37.0-draft-001":
        fail("active World 1 Runtime Release must remain unchanged")
    if set(activity_by_id) & runtime_ids:
        fail("World 2 symmetry Candidate Activities must not leak into the active Pilot Pack")

    for token in (
        "internal fun World2SymmetryVerticalSliceScreen(",
        "LessonStageScaffold(",
        "StageSceneIllustration(",
        "MascotGuide(",
        "SymmetryBoard(",
        "World2SymmetryHandsOnStage(",
        "World2SymmetryEvidenceStage(",
        "rows = 5",
        "columns = 5",
        'axisOrientation = "vertical"',
        "axisIndex = 2",
    ):
        if token not in screen:
            fail(f"native symmetry preview is missing required behavior: {token}")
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
    if "سطر ${(row + 1).toPersianDigits()} ستون ${(column + 1).toPersianDigits()}" not in board:
        fail("SymmetryBoard must keep coordinate-aware accessible cell labels")

    route = "WORLD2_SYMMETRY_VERTICAL_SLICE"
    if f"const val {route}" not in navigation:
        fail("QA navigation route constant is missing")
    if f"composable(AppRoute.{route})" not in navigation or "World2SymmetryVerticalSliceScreen(onExit" not in navigation:
        fail("QA route is not connected to the native symmetry preview")
    if f"navigate(AppRoute.{route})" in navigation:
        fail("QA-only preview must not be added as a student-facing Home action")

    if "@Test" not in test or "section6SymmetryLessonCompletesItsSevenStages" not in test:
        fail("end-to-end Compose instrumentation test is missing")
    for phrase in (
        "مرحلهٔ ۱ از ۷",
        "مرحلهٔ ۷ از ۷",
        "محور تقارن",
        "سطر ۱ ستون ۵",
        "سطر ۵ ستون ۴",
        "دست‌ورزی با کاغذ و شابلون",
    ):
        if phrase not in test:
            fail(f"Compose instrumentation test does not exercise: {phrase}")

    print(
        "PASS: World 2 Section 6 vertical-symmetry QA preview — seven stages, four Candidate Activities, "
        "exact mirrored cells, offline paper work, active Runtime isolation."
    )


if __name__ == "__main__":
    main()
