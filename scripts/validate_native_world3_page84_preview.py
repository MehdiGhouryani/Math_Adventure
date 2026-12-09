#!/usr/bin/env python3
"""Validate the isolated native QA previews for World 3, printed page 84."""
from __future__ import annotations

import json
import re
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-12"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3Page84VerticalSliceScreens.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3Page84VerticalSliceScreensTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
DOC = BASE / "PAGE_84_NATIVE_QA_PREVIEW_V0.1_FA.md"
ACTIVITY_SCHEMA = ROOT / "contracts/activity.schema.json"
STAGE_SCHEMA = ROOT / "contracts/lesson-stage-map.schema.json"

STAGES = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
EXPECTED = {
    "g1-world3-number-columns-001": {
        "skill": "MA-G1-CMP-001",
        "interaction": "number_columns",
        "component_ids": ["NumberColumnsBoard", "NumberOptions", "ProgressiveHintPanel", "FeedbackPanel"],
        "expected": [8, 7, 6, 9],
        "screen_function": "World3NumberColumnsVerticalSliceScreen",
    },
    "g1-world3-measure-length-units-001": {
        "skill": "MA-G1-MEA-002",
        "interaction": "measure_length",
        "component_ids": ["MeasureLengthBoard", "NumberOptions", "ProgressiveHintPanel", "FeedbackPanel"],
        "expected": [4, 8, 3, 6],
        "screen_function": "World3MeasureLengthVerticalSliceScreen",
    },
}


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def expected_links(lesson_id: str) -> dict[str, list[str]]:
    return {
        "story": [],
        "hands_on": [],
        "visual_model": [lesson_id + "-a1"],
        "math_symbol": [lesson_id + "-a2"],
        "guided_practice": [lesson_id + "-a3"],
        "transfer": [lesson_id + "-a4"],
        "evidence": [],
    }


def task_block(screen: str, activity_id: str) -> tuple[str, int]:
    pattern = re.compile(
        r'Page84NumericTask\(\s*activityId = "' + re.escape(activity_id) +
        r'",(?P<body>.*?)\n\s*expected = (?P<answer>\d+),',
        re.DOTALL,
    )
    match = pattern.search(screen)
    if not match:
        fail(activity_id + ": native Compose task is missing")
    return match.group("body"), int(match.group("answer"))


def kotlin_options(body: str, activity_id: str) -> list[int]:
    match = re.search(r"answerOptions = listOf\(([\d,\s]+)\)", body)
    if not match:
        fail(activity_id + ": Compose answer options are missing")
    return [int(value) for value in re.findall(r"\d+", match.group(1))]


def validate_number_columns(activity: dict, body: str, activity_id: str) -> None:
    prompt = activity["interaction"]["promptData"]
    columns = prompt.get("columns", [])
    values = [item.get("value") for item in columns]
    ids = [item.get("columnId") for item in columns]
    if len(columns) != 3 or len(set(ids)) != 3 or len(set(values)) != 3:
        fail(activity_id + ": three distinct number columns with unique IDs are required")
    if any(not isinstance(value, int) or value not in range(10) for value in values):
        fail(activity_id + ": column values must be digits 0 through 9")
    if activity["answerKey"]["expected"] != max(values):
        fail(activity_id + ": tallest-column answer must be the maximum value")
    if set(prompt.get("answerOptions", [])) != set(values):
        fail(activity_id + ": answer options must represent the displayed columns")
    if prompt.get("visualMode") != "bottom_up_equal_cells":
        fail(activity_id + ": columns must share an equal-cell baseline")

    compose_columns = [
        (match.group(1), match.group(2), int(match.group(3)))
        for match in re.finditer(
            r'ActivityPrompt\.NumberColumnItem\("([^"]+)",\s*"([^"]+)",\s*(\d+)\)',
            body,
        )
    ]
    expected_columns = [
        (item["columnId"], item["labelFa"], item["value"])
        for item in columns
    ]
    if compose_columns != expected_columns:
        fail(activity_id + ": Compose column IDs, labels or values differ from Candidate")
    if kotlin_options(body, activity_id) != prompt["answerOptions"]:
        fail(activity_id + ": Compose number options differ from Candidate")


def validate_measurement(activity: dict, body: str, activity_id: str) -> None:
    prompt = activity["interaction"]["promptData"]
    units = prompt.get("measuredUnits")
    if not isinstance(units, int) or units not in range(1, 10):
        fail(activity_id + ": measured unit count must be 1 through 9")
    if activity["answerKey"]["expected"] != units:
        fail(activity_id + ": answer must equal the repeated unit count")
    if prompt.get("unitKind") not in {"paper_clip", "linking_cube"}:
        fail(activity_id + ": unsupported non-standard measurement unit")
    if prompt.get("visualMode") != "repeated_equal_units":
        fail(activity_id + ": repeated equal unit visual mode is required")

    checks = {
        "measuredUnits": (r"measuredUnits = (\d+)", str(units)),
        "objectLabelFa": (r'objectLabelFa = "([^"]+)"', prompt["objectLabelFa"]),
        "unitKind": (r'unitKind = "([^"]+)"', prompt["unitKind"]),
        "unitLabelFa": (r'unitLabelFa = "([^"]+)"', prompt["unitLabelFa"]),
    }
    for field, (pattern, expected) in checks.items():
        match = re.search(pattern, body)
        if not match or match.group(1) != expected:
            fail(activity_id + ": Compose " + field + " differs from Candidate")
    if kotlin_options(body, activity_id) != prompt["answerOptions"]:
        fail(activity_id + ": Compose measurement choices differ from Candidate")


def main() -> None:
    activity_validator = Draft202012Validator(load(ACTIVITY_SCHEMA))
    stage_validator = Draft202012Validator(load(STAGE_SCHEMA))
    screen = SCREEN.read_text(encoding="utf-8")
    nav = NAV.read_text(encoding="utf-8")
    tests = TEST.read_text(encoding="utf-8")
    workflow = WORKFLOW.read_text(encoding="utf-8")
    doc = DOC.read_text(encoding="utf-8")
    pack = load(PACK)

    runtime_ids = {
        activity["activityId"]
        for lesson in pack.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    if len(pack.get("lessons", [])) != 7:
        fail("active Pilot Pack lesson count changed")
    if sum(len(lesson.get("activities", [])) for lesson in pack["lessons"]) != 41:
        fail("active Pilot Pack Activity count changed")

    for lesson_id, spec in EXPECTED.items():
        folder = BASE / lesson_id
        candidate = load(folder / "ACTIVITY_CANDIDATES_V0.1.json")
        stage_map = load(folder / "STAGE_MAP_V0.1.json")
        if candidate.get("status") != "design_draft_not_for_production":
            fail(lesson_id + ": Candidate must remain Draft-only")
        if stage_map.get("status") != "design_draft_not_for_production":
            fail(lesson_id + ": StageMap must remain Draft-only")
        if candidate.get("lessonId") != lesson_id or stage_map.get("lessonId") != lesson_id:
            fail(lesson_id + ": lesson ID mismatch")
        if stage_map.get("source", {}).get("sectionNumbers") != [12]:
            fail(lesson_id + ": source Section mismatch")
        if stage_map.get("source", {}).get("printedPages") != [78, 84]:
            fail(lesson_id + ": StageMap source range mismatch")
        if stage_map.get("skillIds") != [spec["skill"]]:
            fail(lesson_id + ": Skill scope mismatch")

        stage_errors = list(stage_validator.iter_errors(stage_map))
        if stage_errors:
            fail(lesson_id + ": StageMap schema: " + stage_errors[0].message)
        stages = stage_map.get("stages", [])
        if [stage.get("key") for stage in stages] != STAGES:
            fail(lesson_id + ": canonical seven-stage sequence mismatch")
        if [stage.get("step") for stage in stages] != list(range(1, 8)):
            fail(lesson_id + ": Stage step order mismatch")
        links = expected_links(lesson_id)
        for stage in stages:
            if stage.get("activityIds", []) != links[stage["key"]]:
                fail(lesson_id + ": Activity mapping differs at " + stage["key"])

        activities = candidate.get("activities", [])
        if len(activities) != 4:
            fail(lesson_id + ": exactly four Draft Activities are required")
        expected_ids = [lesson_id + "-a" + str(index) for index in range(1, 5)]
        if [item.get("activityId") for item in activities] != expected_ids:
            fail(lesson_id + ": Activity IDs/order mismatch")
        for index, activity in enumerate(activities):
            activity_id = expected_ids[index]
            errors = list(activity_validator.iter_errors(activity))
            if errors:
                fail(activity_id + ": Activity schema: " + errors[0].message)
            if activity.get("skillIds") != [spec["skill"]]:
                fail(activity_id + ": unsupported Skill scope")
            interaction = activity.get("interaction", {})
            if interaction.get("type") != spec["interaction"] or interaction.get("responseMode") != "tap_select":
                fail(activity_id + ": native interaction/response mode mismatch")
            if activity.get("answerKey", {}).get("evaluationType") != "numeric_value":
                fail(activity_id + ": answer must use the numeric_value contract")
            if activity.get("answerKey", {}).get("expected") != spec["expected"][index]:
                fail(activity_id + ": Candidate answer changed unexpectedly")
            source = activity.get("sourceTrace", {})
            if source.get("sectionNumbers") != [12] or source.get("printedPages") != [84]:
                fail(activity_id + ": page-level source trace mismatch")
            if source.get("sourceType") != "original_product_content" or "هنوز" not in source.get("note", ""):
                fail(activity_id + ": source must remain explicitly unverified")
            if [hint.get("level") for hint in activity.get("hints", [])] != [1, 2]:
                fail(activity_id + ": two progressive hints are required")
            feedback = activity.get("feedback", {})
            if not all(feedback.get(key) for key in ("correctTextFa", "incorrectTextFa", "explanationFa")):
                fail(activity_id + ": feedback is incomplete")
            evidence = activity.get("evidence", {})
            if not all(evidence.get(key) for key in ("captureCorrectness", "captureHintUse", "captureResponseMode")):
                fail(activity_id + ": formative evidence flags are incomplete")
            if evidence.get("masteryPolicyVersion") is not None:
                fail(activity_id + ": no Mastery policy may be assigned")
            if activity.get("componentIds") != spec["component_ids"]:
                fail(activity_id + ": Candidate component trace differs from native board")
            if activity_id in runtime_ids:
                fail(activity_id + ": Draft Activity leaked into active Pilot Pack")

            body, expected_answer = task_block(screen, activity_id)
            if expected_answer != activity["answerKey"]["expected"]:
                fail(activity_id + ": Compose expected answer differs from Candidate")
            if spec["interaction"] == "number_columns":
                if "ActivityPrompt.NumberColumns(" not in body:
                    fail(activity_id + ": Compose NumberColumns model missing")
                validate_number_columns(activity, body, activity_id)
            else:
                if "ActivityPrompt.MeasureLength(" not in body:
                    fail(activity_id + ": Compose MeasureLength model missing")
                validate_measurement(activity, body, activity_id)
            for hint in activity["hints"]:
                if hint["textFa"] not in screen:
                    fail(activity_id + ": Candidate hint is missing from native QA screen")

        if spec["screen_function"] not in screen:
            fail(lesson_id + ": native screen function is missing")

    for token in (
        "NumberColumnsBoard(",
        "MeasureLengthBoard(",
        "WORLD3_PAGE84_STAGE_COUNT = 7",
        "Page84EvidenceStage(",
        "Page84HandsOnStage(",
    ):
        if token not in screen:
            fail("page 84 native screen missing " + token)
    if any(token in screen for token in ("MathAdventureDatabase", "PilotProgressRepository", "androidx.room")):
        fail("page 84 preview must not write Room or Pilot Progress")

    routes = {
        "WORLD3_NUMBER_COLUMNS_VERTICAL_SLICE": "world3-number-columns-page84-preview",
        "WORLD3_MEASURE_LENGTH_VERTICAL_SLICE": "world3-measure-length-page84-preview",
    }
    for route, destination in routes.items():
        if f'const val {route} = "{destination}"' not in nav:
            fail("page 84 Navigation route is missing: " + route)
        if f"composable(AppRoute.{route})" not in nav:
            fail("page 84 Navigation destination is missing: " + route)
    if "World3NumberColumnsVerticalSliceScreen(onExit" not in nav:
        fail("number-columns screen is not routed")
    if "World3MeasureLengthVerticalSliceScreen(onExit" not in nav:
        fail("measurement screen is not routed")
    if "navController.navigate(AppRoute.WORLD3_NUMBER_COLUMNS_VERTICAL_SLICE)" in nav:
        fail("number-columns QA route must not be linked from Home")
    if "navController.navigate(AppRoute.WORLD3_MEASURE_LENGTH_VERTICAL_SLICE)" in nav:
        fail("measurement QA route must not be linked from Home")
    home = nav.split("composable(AppRoute.HOME)", 1)[1].split("composable(AppRoute.LESSON_INTRO)", 1)[0]
    if any(route in home for route in routes):
        fail("page 84 QA preview leaked into Home")

    for token in (
        "numberColumnsRequiresPhysicalManipulationAndCompletesFourTasks",
        "numberColumnsHintsDoNotUnlockAnUnansweredTask",
        "measurementKeepsOneObjectAndChangesOnlyTheUnitSize",
        "measurementHintsDoNotUnlockAnUnansweredTask",
    ):
        if token not in tests:
            fail("page 84 Compose regression test is missing: " + token)
    if "validate_native_world3_page84_preview.py" not in workflow:
        fail("Contracts workflow is missing page 84 QA validation")
    for token in (
        "design_draft_not_for_production",
        "PDF رسمی کتاب هنوز برای این صفحه بازبینی تصویری مستقیم نشده",
        "Pilot Pack",
        "Room v5",
    ):
        if token not in doc:
            fail("page 84 QA documentation is missing " + token)

    print("NATIVE WORLD 3 PAGE 84 QA PREVIEWS: PASS")
    print("- Four number-column Activities and four non-standard measurement Activities match their Candidate data.")
    print("- Each lesson has seven stages, progressive hints, feedback and a local-only Evidence review.")
    print("- Both routes remain outside Home, Pilot Pack, Room v5, Progress and Release.")
    print("- Source trace remains Draft/unverified pending official PDF review and educator approval.")


if __name__ == "__main__":
    main()
