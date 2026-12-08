#!/usr/bin/env python3
"""Validate the page-89 vertical symmetry draft and keep it outside Runtime."""
from __future__ import annotations

import csv
import json
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
LESSON_ID = "g1-world3-axis-symmetry-001"
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-13" / LESSON_ID
SKILL = "MA-G1-GEO-004"
EXPECTED_GIVEN = {
    LESSON_ID + "-a1": ["r0c2", "r1c1", "r2c2", "r3c0", "r4c1"],
    LESSON_ID + "-a2": ["r0c0", "r0c2", "r1c1", "r2c0", "r3c2", "r4c0"],
    LESSON_ID + "-a3": ["r0c1", "r1c0", "r1c2", "r2c1", "r3c0", "r3c2", "r4c1"],
    LESSON_ID + "-a4": ["r0c0", "r0c2", "r1c1", "r2c0", "r2c2", "r3c1", "r4c0", "r4c2"],
}
CANONICAL = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
RUNTIME_STAGE = {
    "visual_model": "visual_representation",
    "math_symbol": "language_symbol",
    "guided_practice": "guided_practice",
    "transfer": "learning_transfer",
}


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def mirror(cell_id: str) -> str:
    row, col = cell_id.split("c")
    row = row.replace("r", "")
    return f"r{row}c{6 - int(col)}"


def main() -> None:
    activity_schema = Draft202012Validator(load(ROOT / "contracts/activity.schema.json"))
    stage_schema = Draft202012Validator(load(ROOT / "contracts/lesson-stage-map.schema.json"))
    curriculum = load(ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json")
    graph = load(ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json")
    pilot_pack = load(ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json")

    section = next((item for item in curriculum["sections"] if item["sectionNumber"] == 13), None)
    if section is None or SKILL not in section["skillIds"]:
        fail("Curriculum Map Section 13 must include GEO-004")
    graph_skills = {item["skillId"]: item for item in graph["skills"]}
    if SKILL not in graph_skills or 13 not in graph_skills[SKILL].get("relatedSections", []):
        fail("Skill Graph GEO-004 must relate to Section 13")

    stage_map = load(BASE / "STAGE_MAP_V0.1.json")
    candidate = load(BASE / "ACTIVITY_CANDIDATES_V0.1.json")
    if stage_map.get("status") != "design_draft_not_for_production" or candidate.get("status") != "design_draft_not_for_production":
        fail("StageMap and candidates must remain Draft-only")
    if stage_map.get("lessonId") != LESSON_ID or candidate.get("lessonId") != LESSON_ID:
        fail("Lesson ID mismatch")
    if stage_map.get("source", {}).get("sectionNumbers") != [13] or stage_map.get("source", {}).get("printedPages") != [88, 89]:
        fail("StageMap source must preserve p88 context and p89 lesson")
    if set(stage_map.get("skillIds", [])) != {SKILL}:
        fail("StageMap skill scope mismatch")
    errors = list(stage_schema.iter_errors(stage_map))
    if errors:
        fail("StageMap schema: " + errors[0].message)
    stages = stage_map.get("stages", [])
    if [x.get("key") for x in stages] != CANONICAL or [x.get("step") for x in stages] != list(range(1, 8)):
        fail("Canonical seven-stage order mismatch")

    activities = candidate.get("activities", [])
    by_id = {x.get("activityId"): x for x in activities}
    if set(by_id) != set(EXPECTED_GIVEN) or len(activities) != 4:
        fail("Exactly four page-89 vertical symmetry Activities are required")
    runtime_ids = {
        a["activityId"]
        for lesson in pilot_pack.get("lessons", [])
        for a in lesson.get("activities", [])
    }

    mapped = []
    for stage in stages:
        ids = stage.get("activityIds", [])
        roles = {r.get("activityId"): set(r.get("skillIds", [])) for r in stage.get("activityRoles", [])}
        if set(roles) != set(ids):
            fail("Activity role mapping mismatch in " + stage["key"])
        if stage["key"] in {"story", "hands_on", "evidence"} and ids:
            fail("Non-scored Stage contains a digital Activity")
        for activity_id in ids:
            if activity_id not in by_id:
                fail("StageMap references unknown Activity " + str(activity_id))
            item = by_id[activity_id]
            if item.get("stageId") != RUNTIME_STAGE[stage["key"]]:
                fail("Stage mapping mismatch for " + activity_id)
            if roles[activity_id] != {SKILL} or set(item.get("skillIds", [])) != {SKILL}:
                fail("Activity GEO-004 trace mismatch for " + activity_id)
            mapped.append(activity_id)
    if sorted(mapped) != sorted(by_id) or len(mapped) != len(set(mapped)):
        fail("Each mirror Activity must map to exactly one Stage")
    if set(stages[-1].get("skillIds", [])) != {SKILL}:
        fail("Evidence Stage must cover GEO-004")

    for activity_id, given in EXPECTED_GIVEN.items():
        item = by_id[activity_id]
        errors = list(activity_schema.iter_errors(item))
        if errors:
            fail(activity_id + " schema: " + errors[0].message)
        prompt = item.get("interaction", {}).get("promptData", {})
        if item.get("interaction", {}).get("type") != "symmetry_complete":
            fail(activity_id + " must use symmetry_complete")
        if (prompt.get("rows"), prompt.get("columns"), prompt.get("axisOrientation"), prompt.get("axisIndex")) != (7, 7, "vertical", 3):
            fail(activity_id + " must use a centered vertical axis on a 7x7 grid")
        if prompt.get("givenCells") != given:
            fail(activity_id + " givenCells mismatch")
        expected = [mirror(cell) for cell in given]
        if item.get("answerKey", {}).get("evaluationType") != "unique_selection" or item["answerKey"].get("expected") != expected:
            fail(activity_id + " must mirror each given cell in the same row at equal distance")
        selectable = prompt.get("selectableCells", [])
        if len(selectable) != len(set(selectable)) or not set(expected).issubset(set(selectable)):
            fail(activity_id + " selectableCells must contain each unique mirrored cell")
        if any(int(cell.split("c")[1]) < 4 for cell in selectable):
            fail(activity_id + " selectable cells must stay on the right of the axis")
        if any(int(cell.split("c")[1]) > 2 for cell in given):
            fail(activity_id + " given cells must stay on the left of the axis")
        if prompt.get("selectionLimit") != len(expected):
            fail(activity_id + " selectionLimit mismatch")
        if [x.get("level") for x in item.get("hints", [])] != [1, 2]:
            fail(activity_id + " requires two progressive hints")
        trace = item.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [13] or trace.get("printedPages") != [89]:
            fail(activity_id + " Activity Source Trace must be exact page 89")
        if "چاپ ۱۴۰۵" not in trace.get("note", "") or "هنوز" not in trace.get("note", ""):
            fail(activity_id + " must disclose unresolved source review")
        if activity_id in runtime_ids:
            fail("Draft Activity leaked into Pilot Pack / Runtime: " + activity_id)

    trace_path = ROOT / "docs/curriculum/production/data/GRADE1_WORLD3_SECTION13_PAGE89_SYMMETRY_SOURCE_TRACE_CANDIDATES_V0.1.csv"
    with trace_path.open(encoding="utf-8-sig", newline="") as handle:
        rows = list(csv.DictReader(handle))
    if len(rows) != 4 or {x["activity_id"] for x in rows} != set(EXPECTED_GIVEN):
        fail("Symmetry Source Trace must contain exactly four matching Activity rows")
    if any(x["trace_review_status"] != "page_trace_candidate_unverified" or x["decision_state"] != "review_required_not_approved" for x in rows):
        fail("Symmetry Source Trace must remain unverified and not approved")

    print("PASS: World 3 Section 13 page 89 vertical symmetry | 1 Draft lesson | 4 Activities | 7 Stages | no Runtime leakage.")


if __name__ == "__main__":
    main()
