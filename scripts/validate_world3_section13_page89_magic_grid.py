#!/usr/bin/env python3
"""Validate page-89 multi-blank number grid, unique reasoning, and Runtime isolation."""
from __future__ import annotations

import csv
import json
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
LESSON_ID = "g1-world3-magic-grid-001"
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-13" / LESSON_ID
SKILLS = {"MA-G1-PAT-002", "MA-G1-DAT-002"}
BLANKS = {
    LESSON_ID + "-a1": ([1, 7, 55, 80], 1, 2),
    LESSON_ID + "-a2": ([7, 55, 80], 7, 8),
    LESSON_ID + "-a3": ([55, 80], 55, 4),
    LESSON_ID + "-a4": ([80], 80, 8),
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


def units(cells, index):
    row, col = divmod(index, 9)
    box_row, box_col = (row // 3) * 3, (col // 3) * 3
    return (
        [cells[row * 9 + c] for c in range(9)],
        [cells[r * 9 + col] for r in range(9)],
        [cells[(box_row + r) * 9 + box_col + c] for r in range(3) for c in range(3)],
    )


def unique_candidates(cells, index):
    row, col, box = units(cells, index)
    visible = set(row + col + box)
    return set(range(1, 10)) - visible


def main() -> None:
    activity_schema = Draft202012Validator(load(ROOT / "contracts/activity.schema.json"))
    stage_schema = Draft202012Validator(load(ROOT / "contracts/lesson-stage-map.schema.json"))
    curriculum = load(ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json")
    graph = load(ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json")
    pilot_pack = load(ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json")

    section = next((item for item in curriculum["sections"] if item["sectionNumber"] == 13), None)
    if section is None or not SKILLS.issubset(set(section["skillIds"])):
        fail("Curriculum Map Section 13 must include PAT-002 and DAT-002")
    graph_skills = {item["skillId"]: item for item in graph["skills"]}
    for skill_id in SKILLS:
        if skill_id not in graph_skills or 13 not in graph_skills[skill_id].get("relatedSections", []):
            fail("Skill Graph must relate " + skill_id + " to Section 13")

    stage_map = load(BASE / "STAGE_MAP_V0.1.json")
    candidate = load(BASE / "ACTIVITY_CANDIDATES_V0.1.json")
    if stage_map.get("status") != "design_draft_not_for_production" or candidate.get("status") != "design_draft_not_for_production":
        fail("StageMap and candidates must remain Draft-only")
    if stage_map.get("lessonId") != LESSON_ID or candidate.get("lessonId") != LESSON_ID:
        fail("Lesson ID mismatch")
    if stage_map.get("source", {}).get("sectionNumbers") != [13] or stage_map.get("source", {}).get("printedPages") != [88, 89]:
        fail("StageMap source must preserve p88 context and p89 lesson")
    if set(stage_map.get("skillIds", [])) != SKILLS:
        fail("StageMap skill scope mismatch")
    errors = list(stage_schema.iter_errors(stage_map))
    if errors:
        fail("StageMap schema: " + errors[0].message)
    stages = stage_map.get("stages", [])
    if [x.get("key") for x in stages] != CANONICAL or [x.get("step") for x in stages] != list(range(1, 8)):
        fail("Canonical seven-stage order mismatch")

    activities = candidate.get("activities", [])
    by_id = {x.get("activityId"): x for x in activities}
    if set(by_id) != set(BLANKS) or len(activities) != 4:
        fail("Exactly four page-89 magic-grid Activities are required")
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
            if set(item.get("skillIds", [])) != SKILLS or roles[activity_id] != SKILLS:
                fail("PAT-002 / DAT-002 trace mismatch for " + activity_id)
            mapped.append(activity_id)
    if sorted(mapped) != sorted(by_id) or len(mapped) != len(set(mapped)):
        fail("Every grid Activity must map to exactly one Stage")
    if set(stages[-1].get("skillIds", [])) != SKILLS:
        fail("Evidence Stage must cover PAT-002 and DAT-002")

    for activity_id, (expected_blanks, target, answer) in BLANKS.items():
        item = by_id[activity_id]
        errors = list(activity_schema.iter_errors(item))
        if errors:
            fail(activity_id + " Activity schema: " + errors[0].message)
        prompt = item.get("interaction", {}).get("promptData", {})
        if item.get("interaction", {}).get("type") != "number_grid_complete":
            fail(activity_id + " must use number_grid_complete")
        cells = prompt.get("cells", [])
        if len(cells) != 81 or any(value not in range(10) for value in cells):
            fail(activity_id + " must contain exactly 81 cells from zero through nine")
        blanks = [index for index, value in enumerate(cells) if value == 0]
        if blanks != expected_blanks or prompt.get("targetCellIndex") != target:
            fail(activity_id + " multi-blank progression or target mismatch")
        if prompt.get("visualMode") != "magic_grid_3x3":
            fail(activity_id + " must use magic_grid_3x3")
        rows = [cells[row * 9:(row + 1) * 9] for row in range(9)]
        cols = [[cells[row * 9 + col] for row in range(9)] for col in range(9)]
        boxes = [
            [cells[(br * 3 + r) * 9 + bc * 3 + c] for r in range(3) for c in range(3)]
            for br in range(3) for bc in range(3)
        ]
        for label, groups in (("row", rows), ("column", cols), ("box", boxes)):
            for group in groups:
                visible = [value for value in group if value]
                if len(visible) != len(set(visible)):
                    fail(activity_id + " repeats a non-zero number in a " + label)
                if group.count(0) > 2:
                    fail(activity_id + " has more than two blanks in a " + label)
        candidates = unique_candidates(cells, target)
        if candidates != {answer}:
            fail(activity_id + " target does not have exactly one row/column/box candidate")
        if cells[target] != 0:
            fail(activity_id + " target cell must be empty")
        if item.get("answerKey", {}).get("evaluationType") != "numeric_value" or item["answerKey"].get("expected") != answer:
            fail(activity_id + " answer key mismatch")
        if set(prompt.get("answerOptions", [])) != set(range(1, 10)):
            fail(activity_id + " must offer the nine numbers 1 through 9")
        if [hint.get("level") for hint in item.get("hints", [])] != [1, 2]:
            fail(activity_id + " requires two progressive hints")
        if item.get("sourceTrace", {}).get("sectionNumbers") != [13] or item["sourceTrace"].get("printedPages") != [89]:
            fail(activity_id + " Activity Source Trace must be exact page 89")
        note = item.get("sourceTrace", {}).get("note", "")
        if "چاپ ۱۴۰۵" not in note or "هنوز" not in note:
            fail(activity_id + " must disclose unresolved source review")
        if activity_id in runtime_ids:
            fail("Draft Activity leaked into Pilot Pack / Runtime: " + activity_id)

    trace_path = ROOT / "docs/curriculum/production/data/GRADE1_WORLD3_SECTION13_PAGE89_MAGIC_GRID_SOURCE_TRACE_CANDIDATES_V0.1.csv"
    with trace_path.open(encoding="utf-8-sig", newline="") as handle:
        rows = list(csv.DictReader(handle))
    if len(rows) != 4 or {x["activity_id"] for x in rows} != set(BLANKS):
        fail("Magic-grid Source Trace must contain exactly four matching Activity rows")
    if any(x["trace_review_status"] != "page_trace_candidate_unverified" or x["decision_state"] != "review_required_not_approved" for x in rows):
        fail("Magic-grid Source Trace must remain unverified and not approved")

    print("PASS: World 3 Section 13 page 89 magic grid | 1 Draft lesson | 4 Activities | 7 Stages | 4-to-1 blanks | unique target logic.")


if __name__ == "__main__":
    main()
