#!/usr/bin/env python3
"""Validate the page-93 finger subtraction draft and the page-92/94 source boundary."""
from __future__ import annotations

import csv
import json
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
LESSON_ID = "g1-world3-finger-subtraction-001"
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-14" / LESSON_ID
SKILL = "MA-G1-SUB-002"
EXPECTED = {
    LESSON_ID + "-a1": (5, 2, 3, False, "visual_representation"),
    LESSON_ID + "-a2": (5, 1, 4, True, "language_symbol"),
    LESSON_ID + "-a3": (7, 3, 4, True, "guided_practice"),
    LESSON_ID + "-a4": (8, 4, 4, True, "learning_transfer"),
}
CANONICAL = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]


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

    section = next((x for x in curriculum["sections"] if x["sectionNumber"] == 14), None)
    if section is None or SKILL not in section.get("skillIds", []):
        fail("Curriculum Map Section 14 must include SUB-002")
    skills = {x["skillId"]: x for x in graph["skills"]}
    if SKILL not in skills or 14 not in skills[SKILL].get("relatedSections", []):
        fail("Skill Graph must relate SUB-002 to Section 14")

    stage_map = load(BASE / "STAGE_MAP_V0.1.json")
    candidate = load(BASE / "ACTIVITY_CANDIDATES_V0.1.json")
    if stage_map.get("status") != "design_draft_not_for_production" or candidate.get("status") != "design_draft_not_for_production":
        fail("StageMap and candidates must remain Draft-only")
    if stage_map.get("lessonId") != LESSON_ID or candidate.get("lessonId") != LESSON_ID:
        fail("Lesson ID mismatch")
    if stage_map.get("source", {}).get("sectionNumbers") != [14] or stage_map.get("source", {}).get("printedPages") != [92, 93]:
        fail("StageMap source must preserve p92 opening and p93 finger subtraction")
    if stage_map.get("skillIds") != [SKILL]:
        fail("StageMap skill trace mismatch")
    errors = list(stage_schema.iter_errors(stage_map))
    if errors:
        fail("StageMap schema: " + errors[0].message)
    stages = stage_map.get("stages", [])
    if [x.get("key") for x in stages] != CANONICAL or [x.get("step") for x in stages] != list(range(1, 8)):
        fail("Canonical seven-stage order mismatch")
    if stage_map.get("constraints", {}).get("maxSetSize") != 10 or stage_map["constraints"].get("tapOrderMatters") is not False:
        fail("Finger subtraction StageMap must cap totals at ten and use numeric selection")
    if stages[0].get("activityIds") or stages[1].get("activityIds") or stages[-1].get("activityIds"):
        fail("Story, real-hand manipulation and Evidence must not create scored Activities")
    if stages[1].get("interaction", {}).get("mode") != "offline_manipulative":
        fail("Hands-on finger movement must remain a real physical manipulation")
    if "بدون نماد" not in stages[2].get("experienceFa", ""):
        fail("First visual model must not introduce the subtraction symbol")
    if "−" not in stages[3].get("experienceFa", "") or "=" not in stages[3].get("experienceFa", ""):
        fail("The subtraction and equality symbols must enter after the finger model")
    if "صفحهٔ ۹۴" not in stages[0].get("experienceFa", ""):
        fail("The separate 'was/went/remained' story must stay on page 94")

    activities = candidate.get("activities", [])
    by_id = {x.get("activityId"): x for x in activities}
    if set(by_id) != set(EXPECTED) or len(activities) != 4:
        fail("Exactly four page-93 finger subtraction Activities are required")
    runtime_ids = {
        a["activityId"]
        for lesson in pilot_pack.get("lessons", [])
        for a in lesson.get("activities", [])
    }

    runtime_stage = {
        "visual_model": "visual_representation",
        "math_symbol": "language_symbol",
        "guided_practice": "guided_practice",
        "transfer": "learning_transfer",
    }
    mapped = []
    for stage in stages:
        ids = stage.get("activityIds", [])
        roles = {r.get("activityId"): set(r.get("skillIds", [])) for r in stage.get("activityRoles", [])}
        if set(roles) != set(ids):
            fail("Activity role mapping mismatch in " + stage["key"])
        for activity_id in ids:
            if activity_id not in by_id:
                fail("StageMap references unknown Activity " + str(activity_id))
            item = by_id[activity_id]
            if item.get("stageId") != runtime_stage.get(stage["key"]):
                fail("Stage mapping mismatch for " + activity_id)
            if set(item.get("skillIds", [])) != {SKILL} or roles[activity_id] != {SKILL}:
                fail("SUB-002 Activity/role trace mismatch for " + activity_id)
            mapped.append(activity_id)
    if sorted(mapped) != sorted(by_id) or len(mapped) != len(set(mapped)):
        fail("Every finger subtraction Activity must map to exactly one Stage")

    for activity_id, (total, removed, answer, show_equation, stage_id) in EXPECTED.items():
        item = by_id[activity_id]
        errors = list(activity_schema.iter_errors(item))
        if errors:
            fail(activity_id + " Activity schema: " + errors[0].message)
        interaction = item.get("interaction", {})
        prompt = interaction.get("promptData", {})
        if interaction.get("type") != "remove_objects" or interaction.get("responseMode") != "tap_select":
            fail(activity_id + " must keep the backward-compatible remove_objects renderer and tap_select")
        if prompt.get("visualMode") != "finger_subtraction" or prompt.get("showEquation") is not show_equation:
            fail(activity_id + " finger visual mode or equation boundary mismatch")
        if prompt.get("totalCount") != total or prompt.get("removedCount") != removed:
            fail(activity_id + " total/removed counts mismatch")
        if total not in range(1, 11) or removed not in range(total + 1):
            fail(activity_id + " finger counts must remain within 1..10")
        if item.get("stageId") != stage_id:
            fail(activity_id + " stageId mismatch")
        answer_key = item.get("answerKey", {})
        if answer_key.get("evaluationType") != "numeric_value" or answer_key.get("expected") != answer:
            fail(activity_id + " expected remainder is incorrect")
        if answer != total - removed or answer not in prompt.get("answerOptions", []):
            fail(activity_id + " answer must be the exact remaining count and included in options")
        if [x.get("level") for x in item.get("hints", [])] != [1, 2]:
            fail(activity_id + " requires two progressive hints")
        trace = item.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [14] or trace.get("printedPages") != [93]:
            fail(activity_id + " Source Trace must point only to page 93")
        if "چاپ ۱۴۰۵" not in trace.get("note", "") or "هنوز" not in trace.get("note", ""):
            fail(activity_id + " must disclose unresolved official PDF/educator review")
        if activity_id in runtime_ids:
            fail("Draft Activity leaked into Pilot Pack / Runtime: " + activity_id)

    trace_path = ROOT / "docs/curriculum/production/data/GRADE1_WORLD3_SECTION14_PAGE93_FINGER_SUBTRACTION_SOURCE_TRACE_CANDIDATES_V0.1.csv"
    with trace_path.open(encoding="utf-8-sig", newline="") as handle:
        rows = list(csv.DictReader(handle))
    if len(rows) != 4 or {x["activity_id"] for x in rows} != set(EXPECTED):
        fail("Page 93 Source Trace must contain exactly four matching Activity rows")
    if any(x["trace_review_status"] != "page_trace_candidate_unverified" or x["decision_state"] != "review_required_not_approved" for x in rows):
        fail("Page 93 Source Trace must remain unverified and not approved")

    print("PASS: World 3 Section 14 page 93 | 4 Draft Activities | fingers before minus/equal symbols | max 10 | p92/p94 boundaries retained.")


if __name__ == "__main__":
    main()
