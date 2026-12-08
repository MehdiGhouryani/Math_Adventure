#!/usr/bin/env python3
"""Validate the page-90 three-row green grid pattern and Runtime isolation."""
from __future__ import annotations

import csv
import json
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
LESSON_ID = "g1-world3-green-grid-pattern-001"
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-13" / LESSON_ID
SKILLS = {"MA-G1-PAT-002"}
UNIT = [0, 1, 1, 2, 1, 1]
EXPECTED = {
    LESSON_ID + "-a1": (UNIT, 1, [0]),
    LESSON_ID + "-a2": (UNIT, 3, [0, 1, 1]),
    LESSON_ID + "-a3": (UNIT + [0, 1, 1], 3, [2, 1, 1]),
    LESSON_ID + "-a4": (UNIT + UNIT, 6, UNIT),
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


def main() -> None:
    activity_schema = Draft202012Validator(load(ROOT / "contracts/activity.schema.json"))
    stage_schema = Draft202012Validator(load(ROOT / "contracts/lesson-stage-map.schema.json"))
    curriculum = load(ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json")
    graph = load(ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json")
    pilot_pack = load(ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json")

    section = next((item for item in curriculum["sections"] if item["sectionNumber"] == 13), None)
    if section is None or not SKILLS.issubset(set(section["skillIds"])):
        fail("Curriculum Map Section 13 must include PAT-002")
    graph_skills = {item["skillId"]: item for item in graph["skills"]}
    if "MA-G1-PAT-002" not in graph_skills or 13 not in graph_skills["MA-G1-PAT-002"].get("relatedSections", []):
        fail("Skill Graph must relate PAT-002 to Section 13")

    stage_map = load(BASE / "STAGE_MAP_V0.1.json")
    candidate = load(BASE / "ACTIVITY_CANDIDATES_V0.1.json")
    if stage_map.get("status") != "design_draft_not_for_production" or candidate.get("status") != "design_draft_not_for_production":
        fail("StageMap and candidates must remain Draft-only")
    if stage_map.get("lessonId") != LESSON_ID or candidate.get("lessonId") != LESSON_ID:
        fail("Lesson ID mismatch")
    if stage_map.get("source", {}).get("sectionNumbers") != [13] or stage_map.get("source", {}).get("printedPages") != [89, 90]:
        fail("StageMap source must preserve p89 context and p90 lesson")
    if set(stage_map.get("skillIds", [])) != SKILLS:
        fail("StageMap skill scope mismatch")
    errors = list(stage_schema.iter_errors(stage_map))
    if errors:
        fail("StageMap schema: " + errors[0].message)
    stages = stage_map.get("stages", [])
    if [x.get("key") for x in stages] != CANONICAL or [x.get("step") for x in stages] != list(range(1, 8)):
        fail("Canonical seven-stage order mismatch")
    if stage_map.get("constraints", {}).get("tapOrderMatters") is not True:
        fail("Pattern grid selection order must be preserved")
    if "کاغذ شطرنجی" not in stages[1].get("experienceFa", ""):
        fail("The hands-on grid-paper construction must remain represented")

    activities = candidate.get("activities", [])
    by_id = {x.get("activityId"): x for x in activities}
    if set(by_id) != set(EXPECTED) or len(activities) != 4:
        fail("Exactly four page-90 grid-pattern Activities are required")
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
                fail("PAT-002 trace mismatch for " + activity_id)
            mapped.append(activity_id)
    if sorted(mapped) != sorted(by_id) or len(mapped) != len(set(mapped)):
        fail("Every pattern Activity must map to exactly one Stage")
    if set(stages[-1].get("skillIds", [])) != SKILLS:
        fail("Evidence Stage must cover PAT-002")

    for activity_id, (given, target_count, expected_rows) in EXPECTED.items():
        item = by_id[activity_id]
        errors = list(activity_schema.iter_errors(item))
        if errors:
            fail(activity_id + " Activity schema: " + errors[0].message)
        interaction = item.get("interaction", {})
        prompt = interaction.get("promptData", {})
        if interaction.get("type") != "grid_pattern_continue" or interaction.get("responseMode") != "tap_sequence":
            fail(activity_id + " must use grid_pattern_continue / tap_sequence")
        if prompt.get("repeatingUnit") != UNIT or prompt.get("givenRows") != given:
            fail(activity_id + " repeating unit or given columns mismatch")
        if prompt.get("targetColumnCount") != target_count:
            fail(activity_id + " number of missing columns mismatch")
        if len(given) not in range(6, 13) or given != [UNIT[i % 6] for i in range(len(given))]:
            fail(activity_id + " given columns must be an exact prefix of the six-column unit")
        if target_count not in range(1, 7):
            fail(activity_id + " target column count is outside 1..6")
        expected = ",".join(map(str, expected_rows))
        if item.get("answerKey", {}).get("evaluationType") != "exact_choice" or item["answerKey"].get("expected") != expected:
            fail(activity_id + " answer sequence mismatch")
        if expected_rows != [UNIT[(len(given)+i) % 6] for i in range(target_count)]:
            fail(activity_id + " answer must continue the repeating unit exactly")
        if [x.get("level") for x in item.get("hints", [])] != [1, 2]:
            fail(activity_id + " requires two progressive hints")
        trace = item.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [13] or trace.get("printedPages") != [90]:
            fail(activity_id + " Activity Source Trace must be exact page 90")
        if "چاپ ۱۴۰۵" not in trace.get("note", "") or "هنوز" not in trace.get("note", ""):
            fail(activity_id + " must disclose unresolved official PDF/educator review")
        if activity_id in runtime_ids:
            fail("Draft Activity leaked into Pilot Pack / Runtime: " + activity_id)

    trace_path = ROOT / "docs/curriculum/production/data/GRADE1_WORLD3_SECTION13_PAGE90_GREEN_GRID_PATTERN_SOURCE_TRACE_CANDIDATES_V0.1.csv"
    with trace_path.open(encoding="utf-8-sig", newline="") as handle:
        rows = list(csv.DictReader(handle))
    if len(rows) != 4 or {x["activity_id"] for x in rows} != set(EXPECTED):
        fail("Green-grid Source Trace must contain exactly four matching Activity rows")
    if any(x["trace_review_status"] != "page_trace_candidate_unverified" or x["decision_state"] != "review_required_not_approved" for x in rows):
        fail("Green-grid Source Trace must remain unverified and not approved")

    print("PASS: World 3 Section 13 page 90 green grid pattern | 1 Draft lesson | 4 Activities | 6-column cycle | exact sequence.")
    

if __name__ == "__main__":
    main()
