#!/usr/bin/env python3
"""Validate the ordered World 3 Section 12 draft slices and Runtime isolation."""
from __future__ import annotations

import csv
import json
import re
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
CANONICAL = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
RUNTIME_STAGE = {
    "visual_model": "visual_representation",
    "math_symbol": "language_symbol",
    "guided_practice": "guided_practice",
    "transfer": "learning_transfer",
}
CMP = "MA-G1-CMP-001"
CNT = "MA-G1-CNT-005"
EQ = "MA-G1-EQ-001"
NUM = "MA-G1-NUM-006"
NUM7 = "MA-G1-NUM-007"
PAT = "MA-G1-PAT-002"
GEO = "MA-G1-GEO-004"
MEA = "MA-G1-MEA-002"

SPECS = [
    ("g1-world3-compare-language-001", [79] * 5, {CMP, CNT}, "compare_language"),
    ("g1-world3-greater-than-001", [80] * 5, {CMP, CNT, EQ}, "greater_than"),
    ("g1-world3-number-nine-001", [81] * 4, {NUM, NUM7}, "number_nine"),
    ("g1-world3-less-than-001", [82] * 4, {CMP, CNT}, "less_than"),
    ("g1-world3-number-grid-nine-001", [83] * 4, {PAT}, "number_grid"),
    ("g1-world3-number-grid-mirror-001", [83] * 4, {GEO}, "symmetry"),
    ("g1-world3-number-columns-001", [84] * 4, {CMP}, "number_columns"),
    ("g1-world3-measure-length-units-001", [84] * 4, {MEA}, "measure_length"),
]


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def relation(left: int, right: int) -> str:
    if left == right:
        return "equal"
    return "left_more" if left > right else "right_more"


def validate_number_grid(activity_id: str, prompt: dict, answer: object) -> None:
    cells = prompt.get("cells", [])
    if len(cells) != 81 or any(not isinstance(value, int) or value not in range(10) for value in cells):
        fail(activity_id + ": number grid must contain exactly 81 values from 0 to 9")

    rows = [cells[index * 9:(index + 1) * 9] for index in range(9)]
    columns = [[rows[row][column] for row in range(9)] for column in range(9)]

    if any(row.count(0) != 1 for row in rows) or any(column.count(0) != 1 for column in columns):
        fail(activity_id + ": every row and column must contain exactly one blank")

    def unique_nonzero(values: list[int]) -> bool:
        visible = [value for value in values if value != 0]
        return len(visible) == len(set(visible))

    if any(not unique_nonzero(row) for row in rows) or any(not unique_nonzero(column) for column in columns):
        fail(activity_id + ": repeated number in a row or column")

    for block_row in range(3):
        for block_column in range(3):
            block = [
                rows[block_row * 3 + row_offset][block_column * 3 + column_offset]
                for row_offset in range(3)
                for column_offset in range(3)
            ]
            if not unique_nonzero(block):
                fail(activity_id + ": repeated number in a 3x3 block")

    target = prompt.get("targetCellIndex", -1)
    if not isinstance(target, int) or target not in range(81) or cells[target] != 0:
        fail(activity_id + ": target cell must identify a blank cell")

    row_index, column_index = divmod(target, 9)
    target_row = set(rows[row_index])
    target_column = {rows[row][column_index] for row in range(9)}
    block = {
        rows[(row_index // 3) * 3 + row_offset][(column_index // 3) * 3 + column_offset]
        for row_offset in range(3)
        for column_offset in range(3)
    }
    possible = set(range(1, 10)) - target_row - target_column - block
    if len(possible) != 1 or possible != {answer}:
        fail(activity_id + ": target answer must be unique across row, column and 3x3 block")

    if prompt.get("answerOptions") != list(range(1, 10)):
        fail(activity_id + ": number grid answer options must be 1 through 9")


def validate_symmetry(activity_id: str, prompt: dict, answer: object) -> None:
    if (
        prompt.get("rows") != 7
        or prompt.get("columns") != 7
        or prompt.get("axisOrientation") != "horizontal"
        or prompt.get("axisIndex") != 3
    ):
        fail(activity_id + ": page 83 mirror grid must use a centred horizontal 7x7 axis")

    expected = set()
    for cell in prompt.get("givenCells", []):
        match = re.fullmatch(r"r(\d+)c(\d+)", cell)
        if not match:
            fail(activity_id + ": invalid source symmetry cell ID")
        row, column = map(int, match.groups())
        if row not in range(3) or column not in range(7):
            fail(activity_id + ": source symmetry cell must be above the axis")
        expected.add(f"r{6 - row}c{column}")

    selectable = set(prompt.get("selectableCells", []))
    if not isinstance(answer, list) or set(answer) != expected or not expected.issubset(selectable):
        fail(activity_id + ": symmetry answer must be the exact horizontal reflection")


def main() -> None:
    activity_schema = Draft202012Validator(load(ROOT / "contracts/activity.schema.json"))
    stage_schema = Draft202012Validator(load(ROOT / "contracts/lesson-stage-map.schema.json"))
    curriculum = load(ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json")
    graph = load(ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json")
    pack = load(ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json")

    section = next((item for item in curriculum["sections"] if item["sectionNumber"] == 12), None)
    if section is None:
        fail("Section 12 missing from Curriculum Map")

    section_skills = set(section["skillIds"])
    graph_skills = {item["skillId"]: item for item in graph["skills"]}
    expected_section_skills = {
        CMP, CNT, EQ, GEO, NUM, NUM7, PAT,
        "MA-G1-MEA-001", MEA, "MA-G1-PAT-002",
    }
    if not expected_section_skills.issubset(section_skills):
        fail("Curriculum Map Section 12 skill scope is incomplete")

    runtime_ids = {
        activity["activityId"]
        for lesson in pack.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    all_ids: set[str] = set()
    total_activities = 0

    for lesson_id, pages, lesson_skills, lesson_kind in SPECS:
        directory = ROOT / "docs/curriculum/vertical_slices/world-3-section-12" / lesson_id
        stage_map = load(directory / "STAGE_MAP_V0.1.json")
        candidate = load(directory / "ACTIVITY_CANDIDATES_V0.1.json")

        if stage_map.get("status") != "design_draft_not_for_production" or candidate.get("status") != "design_draft_not_for_production":
            fail(lesson_id + ": StageMap and Candidate must remain Draft-only")
        if stage_map.get("lessonId") != lesson_id or candidate.get("lessonId") != lesson_id:
            fail(lesson_id + ": lesson ID mismatch")
        if stage_map.get("source", {}).get("sectionNumbers") != [12] or stage_map.get("source", {}).get("printedPages") != [78, 84]:
            fail(lesson_id + ": StageMap source range mismatch")
        if set(stage_map.get("skillIds", [])) != lesson_skills or not lesson_skills.issubset(section_skills):
            fail(lesson_id + ": lesson skill scope mismatch")

        for skill_id in lesson_skills:
            if skill_id not in graph_skills or 12 not in graph_skills[skill_id].get("relatedSections", []):
                fail(lesson_id + ": Skill Graph relation missing " + skill_id)

        errors = list(stage_schema.iter_errors(stage_map))
        if errors:
            fail(lesson_id + ": StageMap schema: " + errors[0].message)

        stages = stage_map.get("stages", [])
        if [stage.get("key") for stage in stages] != CANONICAL or [stage.get("step") for stage in stages] != list(range(1, 8)):
            fail(lesson_id + ": canonical seven-stage order mismatch")

        activities = candidate.get("activities", [])
        by_id = {activity.get("activityId"): activity for activity in activities}
        if len(by_id) != len(activities) or len(activities) != len(pages):
            fail(lesson_id + ": Activity count or IDs mismatch")

        mapped_ids: list[str] = []
        for stage in stages:
            activity_ids = stage.get("activityIds", [])
            roles = stage.get("activityRoles", [])
            role_map = {role.get("activityId"): set(role.get("skillIds", [])) for role in roles}

            if set(role_map) != set(activity_ids):
                fail(lesson_id + ": incomplete activityRoles at " + stage["key"])
            if stage["key"] in {"story", "hands_on", "evidence"} and activity_ids:
                fail(lesson_id + ": non-scored stage contains Activities")

            for activity_id in activity_ids:
                activity = by_id.get(activity_id)
                if activity is None:
                    fail(lesson_id + ": StageMap references missing Activity " + str(activity_id))
                if activity.get("stageId") != RUNTIME_STAGE[stage["key"]]:
                    fail(activity_id + ": Runtime stage mapping mismatch")
                if role_map[activity_id] != set(activity.get("skillIds", [])):
                    fail(activity_id + ": activityRoles Skill IDs mismatch")
                mapped_ids.append(activity_id)

            role_skill_union = set().union(*role_map.values()) if role_map else set()
            if activity_ids and role_skill_union != set(stage.get("skillIds", [])):
                fail(lesson_id + ": Stage Skill IDs differ from Activity role union")

        if sorted(mapped_ids) != sorted(by_id) or len(mapped_ids) != len(set(mapped_ids)):
            fail(lesson_id + ": each Activity must map to exactly one Stage")
        if set(stages[-1].get("skillIds", [])) != lesson_skills:
            fail(lesson_id + ": Evidence stage skill scope mismatch")

        for index, activity in enumerate(activities):
            activity_id = activity["activityId"]
            total_activities += 1
            if activity_id in all_ids or activity_id in runtime_ids:
                fail("duplicate or Runtime-leaked Activity " + activity_id)
            all_ids.add(activity_id)

            errors = list(activity_schema.iter_errors(activity))
            if errors:
                fail(activity_id + ": Activity schema: " + errors[0].message)
            if set(activity.get("skillIds", [])) - lesson_skills:
                fail(activity_id + ": unsupported Skill on Activity")

            source_trace = activity.get("sourceTrace", {})
            if source_trace.get("sectionNumbers") != [12] or source_trace.get("printedPages") != [pages[index]]:
                fail(activity_id + ": exact page-level Source Trace mismatch")
            if source_trace.get("sourceType") != "original_product_content" or "هنوز" not in source_trace.get("note", ""):
                fail(activity_id + ": Source Trace must remain unverified")
            if [hint.get("level") for hint in activity.get("hints", [])] != [1, 2]:
                fail(activity_id + ": two progressive hints required")

            feedback_data = activity.get("feedback", {})
            if not all(feedback_data.get(key) for key in ("correctTextFa", "incorrectTextFa", "explanationFa")):
                fail(activity_id + ": feedback incomplete")
            evidence = activity.get("evidence", {})
            if not all(evidence.get(key) for key in ("captureCorrectness", "captureHintUse", "captureResponseMode")):
                fail(activity_id + ": evidence capture flags incomplete")

            prompt = activity["interaction"]["promptData"]
            interaction_type = activity["interaction"]["type"]
            answer = activity["answerKey"]["expected"]

            if interaction_type == "compare_sets":
                if activity["answerKey"]["evaluationType"] != "exact_choice" or answer != relation(prompt["leftCount"], prompt["rightCount"]):
                    fail(activity_id + ": compare_sets answer mismatch")
                if set(prompt.get("answerOptions", [])) != {"left_more", "right_more", "equal"}:
                    fail(activity_id + ": compare_sets option mismatch")
            elif interaction_type == "equality_symbol":
                if prompt.get("leftCount") != prompt.get("rightCount") or answer != "equal":
                    fail(activity_id + ": equality review mismatch")
                if "≠" in json.dumps(activity, ensure_ascii=False):
                    fail(activity_id + ": inequality symbol must not be introduced")
            elif interaction_type == "story_choice":
                option_kinds = {option["optionId"]: option["visualType"] for option in prompt.get("options", [])}
                visual_kinds = set(option_kinds.values())
                if answer not in option_kinds:
                    fail(activity_id + ": answer is not an available StoryChoice option")
                chosen = option_kinds[answer]
                if lesson_kind == "greater_than":
                    if visual_kinds - {"greater_than", "equal"} or chosen != "greater_than":
                        fail(activity_id + ": page 80 may show only > and the already-known =")
                    if "less_than" in json.dumps(activity, ensure_ascii=False):
                        fail(activity_id + ": < leaked into the page 80 lesson")
                elif lesson_kind == "less_than":
                    if visual_kinds != {"less_than", "greater_than"}:
                        fail(activity_id + ": page 82 must compare only < and >")
            elif interaction_type == "combine_groups":
                if prompt.get("firstCount", 0) + prompt.get("secondCount", 0) != 9 or answer != 9:
                    fail(activity_id + ": number 9 must be modelled as 5+4 / 4+5")
            elif interaction_type == "count_objects":
                if "objectCount" in prompt:
                    if prompt["objectCount"] != 9 or answer != 9 or 9 not in prompt.get("answerOptions", []):
                        fail(activity_id + ": number 9 quantity-symbol link invalid")
                else:
                    objects = prompt.get("objects", [])
                    object_ids = [item["id"] for item in objects]
                    if len(object_ids) != 9 or len(set(object_ids)) != 9 or set(object_ids) != set(answer):
                        fail(activity_id + ": exactly nine unique countable objects are required")
            elif interaction_type == "number_grid_complete" and lesson_kind == "number_grid":
                validate_number_grid(activity_id, prompt, answer)
            elif interaction_type == "symmetry_complete" and lesson_kind == "symmetry":
                validate_symmetry(activity_id, prompt, answer)
            elif interaction_type == "number_columns" and lesson_kind == "number_columns":
                values = [column.get("value") for column in prompt.get("columns", [])]
                column_ids = [column.get("columnId") for column in prompt.get("columns", [])]
                if len(values) not in range(3, 6) or len(set(column_ids)) != len(column_ids):
                    fail(activity_id + ": number columns count or IDs invalid")
                if any(value not in range(10) for value in values) or len(set(values)) != len(values):
                    fail(activity_id + ": number column values must be distinct digits 0 through 9")
                if answer != max(values) or set(prompt.get("answerOptions", [])) != set(values):
                    fail(activity_id + ": tallest column answer/options mismatch")
            elif interaction_type == "measure_length" and lesson_kind == "measure_length":
                if prompt.get("measuredUnits") not in range(1, 10) or answer != prompt.get("measuredUnits"):
                    fail(activity_id + ": different-unit measurement answer mismatch")
                if prompt.get("unitKind") not in {"paper_clip", "linking_cube"}:
                    fail(activity_id + ": unsupported measurement unit")
            else:
                fail(activity_id + ": unsupported interaction/lesson combination " + str(interaction_type))

    trace_path = ROOT / "docs/curriculum/production/data/GRADE1_WORLD3_SECTION12_ACTIVITY_SOURCE_TRACE_CANDIDATES_V0.1.csv"
    with trace_path.open(encoding="utf-8-sig", newline="") as handle:
        trace_rows = list(csv.DictReader(handle))
    if len(trace_rows) != 34:
        fail(f"expected 34 separate candidate Source Trace rows, got {len(trace_rows)}")
    if {row["activity_id"] for row in trace_rows} != all_ids:
        fail("candidate Source Trace Activity IDs differ from authored Candidate set")
    if any(row["trace_review_status"] != "page_trace_candidate_unverified" or row["decision_state"] != "review_required_not_approved" for row in trace_rows):
        fail("candidate Source Trace must remain unverified and not approved")
    if total_activities != 34:
        fail(f"expected 34 activities, got {total_activities}")

    print("PASS: World 3 Section 12 | 8 Draft lessons | 34 Activities | 56 Stages | separate unverified trace register | no Runtime leakage.")


if __name__ == "__main__":
    main()
