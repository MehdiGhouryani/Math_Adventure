#!/usr/bin/env python3
"""Validate the page-88 ten-frame addition draft and physical numeral-writing boundary."""
from __future__ import annotations

import csv
import json
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
LESSON_ID = "g1-world3-ten-frame-addition-001"
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-13" / LESSON_ID
SKILLS = {"MA-G1-ADD-002", "MA-G1-EQ-001", "MA-G1-NUM-006"}
EXPECTED = {
    LESSON_ID + "-a1": (1, 7, 8, "ten_frame_model"),
    LESSON_ID + "-a2": (2, 3, 5, "ten_frame_equation"),
    LESSON_ID + "-a3": (5, 5, 10, "ten_frame_equation"),
    LESSON_ID + "-a4": (4, 2, 6, "ten_frame_equation"),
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
        fail("Curriculum Map Section 13 is missing an activity skill")
    graph_skills = {item["skillId"]: item for item in graph["skills"]}
    for skill_id in SKILLS:
        if skill_id not in graph_skills or 13 not in graph_skills[skill_id].get("relatedSections", []):
            fail("Skill Graph is missing Section 13 relation for " + skill_id)

    stage_map = load(BASE / "STAGE_MAP_V0.1.json")
    candidate = load(BASE / "ACTIVITY_CANDIDATES_V0.1.json")
    if stage_map.get("status") != "design_draft_not_for_production" or candidate.get("status") != "design_draft_not_for_production":
        fail("StageMap and candidates must remain Draft-only")
    if stage_map.get("lessonId") != LESSON_ID or candidate.get("lessonId") != LESSON_ID:
        fail("Lesson ID mismatch")
    if stage_map.get("source", {}).get("sectionNumbers") != [13] or stage_map.get("source", {}).get("printedPages") != [87, 88]:
        fail("StageMap source must preserve page 87 context and page 88 lesson")
    if set(stage_map.get("skillIds", [])) != SKILLS:
        fail("StageMap skill scope mismatch")
    errors = list(stage_schema.iter_errors(stage_map))
    if errors:
        fail("StageMap schema: " + errors[0].message)
    stages = stage_map.get("stages", [])
    if [x.get("key") for x in stages] != CANONICAL or [x.get("step") for x in stages] != list(range(1, 8)):
        fail("Canonical seven-stage order mismatch")
    hands_on = stages[1]
    experience = hands_on.get("experienceFa", "")
    if "ابتدا ۱" not in experience or "بعد ۰" not in experience or "سمت راست" not in experience:
        fail("Physical numeral-writing sequence must remain first 1, then 0 on its right")
    if "MA-G1-NUM-006" not in hands_on.get("skillIds", []) or "offline_manipulative" not in str(hands_on.get("interaction", {})):
        fail("Numeral 10 writing must remain a hands-on skill, not a digital trace attempt")

    activities = candidate.get("activities", [])
    by_id = {x.get("activityId"): x for x in activities}
    if set(by_id) != set(EXPECTED) or len(activities) != 4:
        fail("Exactly four page-88 candidate Activities are required")
    runtime_ids = {
        a["activityId"]
        for lesson in pilot_pack.get("lessons", [])
        for a in lesson.get("activities", [])
    }
    mapped = []
    for stage in stages:
        ids = stage.get("activityIds", [])
        role_map = {r.get("activityId"): set(r.get("skillIds", [])) for r in stage.get("activityRoles", [])}
        if set(role_map) != set(ids):
            fail("Activity role mapping mismatch in " + stage["key"])
        if stage["key"] in {"story", "hands_on", "evidence"} and ids:
            fail("Non-scored Stage contains a digital Activity")
        for activity_id in ids:
            if activity_id not in by_id:
                fail("StageMap references unknown Activity " + str(activity_id))
            item = by_id[activity_id]
            if item.get("stageId") != RUNTIME_STAGE[stage["key"]]:
                fail("Runtime Stage mapping mismatch for " + activity_id)
            if role_map[activity_id] != set(item.get("skillIds", [])):
                fail("Stage role skill trace mismatch for " + activity_id)
            mapped.append(activity_id)
    if sorted(mapped) != sorted(by_id) or len(mapped) != len(set(mapped)):
        fail("Every Activity must map to exactly one Stage")
    if set(stages[-1].get("skillIds", [])) != SKILLS:
        fail("Evidence Stage must cover all three lesson skills")

    for activity_id, (left, right, total, visual_mode) in EXPECTED.items():
        item = by_id[activity_id]
        errors = list(activity_schema.iter_errors(item))
        if errors:
            fail(activity_id + " Activity schema: " + errors[0].message)
        prompt = item.get("interaction", {}).get("promptData", {})
        if item.get("interaction", {}).get("type") != "combine_groups":
            fail(activity_id + " must use the typed combine_groups interaction")
        if (prompt.get("firstCount"), prompt.get("secondCount")) != (left, right):
            fail(activity_id + " addends mismatch")
        if prompt.get("visualMode") != visual_mode or prompt.get("questionFa", "").strip() == "":
            fail(activity_id + " ten-frame visual mode or question missing")
        if left not in range(1, 10) or right not in range(1, 10) or total > 10 or left + right != total:
            fail(activity_id + " must add two positive values to a total at most ten")
        if item.get("answerKey", {}).get("evaluationType") != "numeric_value" or item["answerKey"].get("expected") != total:
            fail(activity_id + " answer key must equal the ten-frame total")
        if total not in prompt.get("answerOptions", []):
            fail(activity_id + " correct total missing from prompt options")
        if [x.get("level") for x in item.get("hints", [])] != [1, 2]:
            fail(activity_id + " requires two progressive hints")
        if item.get("sourceTrace", {}).get("sectionNumbers") != [13] or item.get("sourceTrace", {}).get("printedPages") != [88]:
            fail(activity_id + " Activity Source Trace must be exact page 88")
        note = item.get("sourceTrace", {}).get("note", "")
        if "چاپ ۱۴۰۵" not in note or "هنوز" not in note:
            fail(activity_id + " must disclose unresolved official PDF/educator review")
        if activity_id in runtime_ids:
            fail("Draft Activity leaked into Pilot Pack / Runtime: " + activity_id)

    trace_path = ROOT / "docs/curriculum/production/data/GRADE1_WORLD3_SECTION13_PAGE88_ACTIVITY_SOURCE_TRACE_CANDIDATES_V0.1.csv"
    with trace_path.open(encoding="utf-8-sig", newline="") as handle:
        rows = list(csv.DictReader(handle))
    if len(rows) != 4 or {x["activity_id"] for x in rows} != set(EXPECTED):
        fail("Source Trace must contain exactly four matching page-88 Activity rows")
    if any(x["trace_review_status"] != "page_trace_candidate_unverified" or x["decision_state"] != "review_required_not_approved" for x in rows):
        fail("Source Trace must remain unverified and not approved")

    print("PASS: World 3 Section 13 page 88 | 1 Draft lesson | 4 Activities | 7 Stages | two 5-frames | no place-value leakage.")


if __name__ == "__main__":
    main()
