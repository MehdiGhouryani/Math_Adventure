#!/usr/bin/env python3
"""Contract guard for native QA-only Section 14 previews on pages 95, 96 and 98."""
from __future__ import annotations
import json
import re
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-14"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3Section14RemainingVerticalSlices.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3Section14RemainingVerticalSlicesTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
DOC = BASE / "PAGE_95_98_NATIVE_QA_PREVIEW_V0.1_FA.md"
STAGES = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
SPECS = {
    "g1-world3-page95-addition-001": (95, "MA-G1-ADD-002", "combine_groups", [5, 6, 7, 7], "CombineGroups", "WORLD3_PAGE95_ADDITION_VERTICAL_SLICE", "World3Page95AdditionVerticalSliceScreen"),
    "g1-world3-page96-subtraction-001": (96, "MA-G1-SUB-002", "remove_objects", [4, 5, 5, 5], "RemoveObjects", "WORLD3_PAGE96_SUBTRACTION_VERTICAL_SLICE", "World3Page96SubtractionVerticalSliceScreen"),
    "g1-world3-page96-measure-small-units-001": (96, "MA-G1-MEA-002", "measure_length", [2, 4, 3, 5], "MeasureLength", "WORLD3_PAGE96_MEASUREMENT_VERTICAL_SLICE", "World3Page96MeasurementVerticalSliceScreen"),
    "g1-world3-page98-stencil-symmetry-001": (98, "MA-G1-GEO-004", "symmetry_complete", None, "SymmetryBoard", "WORLD3_PAGE98_STENCIL_SYMMETRY_VERTICAL_SLICE", "World3Page98StencilSymmetryVerticalSliceScreen"),
}


def read(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def stage_links(lesson: str):
    return {
        "story": [], "hands_on": [],
        "visual_model": [lesson + "-a1"],
        "math_symbol": [lesson + "-a2"],
        "guided_practice": [lesson + "-a3"],
        "transfer": [lesson + "-a4"],
        "evidence": [],
    }


def numeric_block(screen: str, activity_id: str) -> str:
    match = re.search(r'Section14NumericTask\(\s*"' + re.escape(activity_id) + r'"(.*?)\n\s*\),', screen, re.DOTALL)
    if not match:
        fail(activity_id + ": native numeric task missing")
    return match.group(1)


def check_numeric(activity: dict, body: str, prompt_type: str, allowed_answers: list[int]) -> None:
    p = activity["interaction"]["promptData"]
    aid = activity["activityId"]
    answer = activity["answerKey"]["expected"]
    if f"ActivityPrompt.{prompt_type}(" not in body or answer not in allowed_answers:
        fail(aid + ": prompt type or expected value differs from Candidate")
    if not re.search(r"\n\s*" + str(answer) + r',\s*"', body):
        fail(aid + ": Compose expected answer differs from Candidate")
    if activity["instruction"]["textFa"] not in body:
        fail(aid + ": Compose instruction differs from Candidate")
    for hint in activity["hints"]:
        if hint["textFa"] not in body:
            fail(aid + ": Compose hint differs from Candidate")
    for field in ("correctTextFa", "incorrectTextFa", "explanationFa"):
        value = activity["feedback"].get(field)
        if value and value not in body:
            fail(aid + ": Compose feedback differs from Candidate: " + field)

    if prompt_type == "CombineGroups":
        expected = (
            f'ActivityPrompt.CombineGroups({p["firstCount"]}, {p["secondCount"]}, "{p["assetId"]}", '
            f'listOf({", ".join(str(x) for x in p["answerOptions"])})'
        )
        if expected not in body:
            fail(aid + ": combine counts, asset or options differ from Candidate")
    elif prompt_type == "RemoveObjects":
        expected = (
            f'ActivityPrompt.RemoveObjects({p["totalCount"]}, {p["removedCount"]}, "{p["assetId"]}", '
            f'listOf({", ".join(str(x) for x in p["answerOptions"])}), '
            f'visualMode = "{p["visualMode"]}", showEquation = {str(p["showEquation"]).lower()})'
        )
        if expected not in body:
            fail(aid + ": removal values/options/symbol timing differ from Candidate")
    elif prompt_type == "MeasureLength":
        expected = (
            f'ActivityPrompt.MeasureLength({p["measuredUnits"]}, "{p["objectLabelFa"]}", '
            f'"{p["unitKind"]}", "{p["unitLabelFa"]}"'
        )
        if expected not in body or p.get("unitKind") != "paper_clip" or p.get("visualMode") != "repeated_equal_units":
            fail(aid + ": measurement length/unit differs from Candidate")


def check_page98(candidate: dict, screen: str) -> None:
    for activity in candidate["activities"]:
        aid = activity["activityId"]
        match = re.search(r'Page98SymmetryTask\(\s*"' + re.escape(aid) + r'"(.*?)\n\s*\),', screen, re.DOTALL)
        if not match:
            fail(aid + ": native symmetry task missing")
        body = match.group(1)
        p = activity["interaction"]["promptData"]
        arrays = re.findall(r"listOf\(([^)]*)\)", body, re.DOTALL)[:3]
        parsed = [re.findall(r'"([^"]+)"', item) for item in arrays]
        if parsed != [p["givenCells"], p["selectableCells"], activity["answerKey"]["expected"]]:
            fail(aid + ": symmetry cells differ from Candidate")
        for value in (activity["instruction"]["textFa"], activity["hints"][0]["textFa"], activity["hints"][1]["textFa"]):
            if value not in body:
                fail(aid + ": symmetry question/hint differs from Candidate")
    for field in ("correctTextFa", "incorrectTextFa", "explanationFa"):
        if candidate["activities"][0]["feedback"][field] not in screen:
            fail("Page 98 feedback differs from Candidate: " + field)
    if 'axisOrientation = "vertical"' not in screen or "axisIndex = 3" not in screen:
        fail("Page 98 vertical axis is missing")
    if "فرض طراحی اولیه" not in screen or "PDF رسمی" not in screen:
        fail("Page 98 axis must remain visibly provisional")


def main() -> None:
    activity_validator = Draft202012Validator(read(ROOT / "contracts/activity.schema.json"))
    stage_validator = Draft202012Validator(read(ROOT / "contracts/lesson-stage-map.schema.json"))
    screen, nav, tests = SCREEN.read_text(encoding="utf-8"), NAV.read_text(encoding="utf-8"), TEST.read_text(encoding="utf-8")
    workflow, doc = WORKFLOW.read_text(encoding="utf-8"), DOC.read_text(encoding="utf-8")
    pack = read(PACK)
    runtime_ids = {a["activityId"] for lesson in pack.get("lessons", []) for a in lesson.get("activities", [])}
    if len(pack.get("lessons", [])) != 7 or sum(len(x.get("activities", [])) for x in pack["lessons"]) != 41:
        fail("active Pilot Pack baseline changed")

    for lesson, spec in SPECS.items():
        page, skill, interaction, answers, prompt_type, route, function = spec
        folder = BASE / lesson
        candidate = read(folder / "ACTIVITY_CANDIDATES_V0.1.json")
        stage_map = read(folder / "STAGE_MAP_V0.1.json")
        if candidate.get("status") != "design_draft_not_for_production" or stage_map.get("status") != "design_draft_not_for_production":
            fail(lesson + ": Candidate/StageMap must remain Draft-only")
        if candidate.get("lessonId") != lesson or stage_map.get("lessonId") != lesson or stage_map.get("skillIds") != [skill]:
            fail(lesson + ": lesson or Skill mapping mismatch")
        source = stage_map.get("source", {})
        if source.get("sectionNumbers") != [14] or source.get("printedPages") != [page, page] or source.get("bookCode") != "105" or source.get("printEdition") != 16:
            fail(lesson + ": StageMap source metadata mismatch")
        errors = list(stage_validator.iter_errors(stage_map))
        if errors:
            fail(lesson + ": StageMap schema: " + errors[0].message)
        stages = stage_map.get("stages", [])
        if [x.get("key") for x in stages] != STAGES or [x.get("step") for x in stages] != list(range(1, 8)):
            fail(lesson + ": seven-stage sequence mismatch")
        for stage in stages:
            if stage.get("activityIds", []) != stage_links(lesson)[stage["key"]]:
                fail(lesson + ": StageMap Activity link mismatch at " + stage["key"])

        activities = candidate.get("activities", [])
        ids = [lesson + "-a" + str(i) for i in range(1, 5)]
        if len(activities) != 4 or [a.get("activityId") for a in activities] != ids:
            fail(lesson + ": four ordered Candidate Activities required")
        for activity in activities:
            aid = activity["activityId"]
            errors = list(activity_validator.iter_errors(activity))
            if errors:
                fail(aid + ": Activity schema: " + errors[0].message)
            if activity.get("skillIds") != [skill] or activity["interaction"].get("type") != interaction:
                fail(aid + ": Skill/interaction mismatch")
            if activity["interaction"].get("responseMode") != "tap_select":
                fail(aid + ": Candidate must preserve tap-select response")
            evaluation = "unique_selection" if interaction == "symmetry_complete" else "numeric_value"
            if activity["answerKey"].get("evaluationType") != evaluation:
                fail(aid + ": answer evaluation contract mismatch")
            trace = activity.get("sourceTrace", {})
            if trace.get("sectionNumbers") != [14] or trace.get("printedPages") != [page]:
                fail(aid + ": Source Trace page mismatch")
            if "تطبیق تصویری PDF رسمی" not in trace.get("note", "") or "آموزگار هنوز" not in trace.get("note", ""):
                fail(aid + ": Source Trace must remain unverified")
            if aid in runtime_ids:
                fail(aid + ": Draft Activity leaked into active Pilot Pack")
            if interaction == "symmetry_complete":
                if activity["interaction"]["promptData"].get("axisOrientation") != "vertical":
                    fail(aid + ": Page 98 Candidate axis changed")
            else:
                check_numeric(activity, numeric_block(screen, aid), prompt_type, answers)
        if function not in screen:
            fail(lesson + ": native Compose screen function missing")

    check_page98(read(BASE / "g1-world3-page98-stencil-symmetry-001/ACTIVITY_CANDIDATES_V0.1.json"), screen)
    for token in ("LessonStageScaffold(", "ActivityPrompt.CombineGroups(", "ActivityPrompt.RemoveObjects(", "ActivityPrompt.MeasureLength(", "SymmetryBoard(", "SECTION14_STAGE_COUNT = 7"):
        if token not in screen:
            fail("Native screen missing: " + token)
    if any(token in screen for token in ("MathAdventureDatabase", "PilotProgressRepository", "ActivityAttempt", "SkillEvidence", "androidx.room")):
        fail("QA previews must not write Room or Pilot Progress")

    routes = {
        "WORLD3_PAGE95_ADDITION_VERTICAL_SLICE": "world3-page95-addition-preview",
        "WORLD3_PAGE96_SUBTRACTION_VERTICAL_SLICE": "world3-page96-subtraction-preview",
        "WORLD3_PAGE96_MEASUREMENT_VERTICAL_SLICE": "world3-page96-measurement-preview",
        "WORLD3_PAGE98_STENCIL_SYMMETRY_VERTICAL_SLICE": "world3-page98-stencil-symmetry-preview",
    }
    for route, value in routes.items():
        if f'const val {route} = "{value}"' not in nav or f"composable(AppRoute.{route})" not in nav:
            fail("QA route/destination missing: " + route)
        if f"navController.navigate(AppRoute.{route})" in nav:
            fail("QA route must not be linked from Home: " + route)
    home = nav.split("composable(AppRoute.HOME)", 1)[1].split("composable(AppRoute.LESSON_INTRO)", 1)[0]
    if any(route in home for route in routes):
        fail("QA preview leaked into Home")

    required_tests = (
        "page95RequiresHandsOnAndCompletesTheFirstTwoGroupAdditionTasks",
        "page95CompletesAllFourAdditionCandidatesInTheirOwnStages",
        "page96SubtractionIntroducesMinusAfterTheRemovalModel",
        "page96CompletesAllFourSubtractionCandidatesBeforeEvidenceReview",
        "page96MeasurementUsesEqualGapFreeUnitsAndIndependentTasks",
        "page98KeepsTheProvisionalAxisVisibleAndAllowsCorrection",
        "page98CompletesAllFourCandidateReflectionsAndReviewsEvidence",
    )
    if any(name not in tests for name in required_tests):
        fail("One or more Section 14 Compose regression tests are missing")
    if not all(token in doc for token in ("design_draft_not_for_production", "PDF رسمی", "تأیید آموزگار", "Pilot Pack", "Room v5", "Physical-only")):
        fail("Section 14 QA documentation is incomplete")
    if "validate_native_world3_section14_remaining_previews.py" not in workflow:
        fail("Contracts workflow is missing this validator")

    print("NATIVE WORLD 3 SECTION 14 PAGES 95/96/98 QA PREVIEWS: PASS")
    print("- Four Candidate/StageMap pairs match their native seven-stage Compose previews.")
    print("- Sixteen page-level activities remain Draft-only and outside the active 41-Activity Pilot Pack.")
    print("- Existing Compose boards are reused; p97 remains Physical-only; p95 magic grid remains pending source review.")
    print("- Page 98 vertical axis remains provisional; PDF imaging and educator approval remain open.")
    print("- QA routes are not linked to Home, Room v5, Progress, Resume or Skill Mastery.")


if __name__ == "__main__":
    main()
