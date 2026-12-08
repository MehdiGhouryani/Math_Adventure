#!/usr/bin/env python3
"""Validate the page-94 three-frame subtraction story and Runtime isolation."""
from __future__ import annotations

import csv
import json
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
LESSON_ID = "g1-world3-were-went-remained-001"
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-14" / LESSON_ID
SKILLS = {"MA-G1-SUB-002", "MA-G1-PRO-001", "MA-G1-PRO-003"}
EXPECTED = {
    LESSON_ID + "-a1": ("leaf.token", "برگ", 8, 3, 5, "visual_representation"),
    LESSON_ID + "-a2": ("bead.teal", "مهره", 7, 2, 5, "language_symbol"),
    LESSON_ID + "-a3": ("token.default", "نشان", 9, 4, 5, "guided_practice"),
    LESSON_ID + "-a4": ("grid.point", "نقطه", 6, 2, 4, "learning_transfer"),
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

    section = next((x for x in curriculum["sections"] if x["sectionNumber"] == 14), None)
    if section is None or not SKILLS.issubset(set(section.get("skillIds", []))):
        fail("Curriculum Map Section 14 must include SUB-002, PRO-001 and PRO-003")
    graph_skills = {x["skillId"]: x for x in graph["skills"]}
    section_skill = next((x for x in graph.get("sectionSkillMap", []) if x["sectionNumber"] == 14), None)
    if section_skill is None or not SKILLS.issubset(set(section_skill.get("skillIds", []))):
        fail("Skill Graph Section 14 mapping must include all three story subtraction skills")
    for skill in SKILLS:
        if skill not in graph_skills or 14 not in graph_skills[skill].get("relatedSections", []):
            fail("Skill Graph must relate " + skill + " to Section 14")

    stage_map = load(BASE / "STAGE_MAP_V0.1.json")
    candidate = load(BASE / "ACTIVITY_CANDIDATES_V0.1.json")
    if stage_map.get("status") != "design_draft_not_for_production" or candidate.get("status") != "design_draft_not_for_production":
        fail("StageMap and candidate must remain Draft-only")
    if stage_map.get("lessonId") != LESSON_ID or candidate.get("lessonId") != LESSON_ID:
        fail("Lesson ID mismatch")
    if stage_map.get("source", {}).get("sectionNumbers") != [14] or stage_map.get("source", {}).get("printedPages") != [93, 94]:
        fail("StageMap source must preserve p93 symbol prerequisite and p94 story")
    if set(stage_map.get("skillIds", [])) != SKILLS:
        fail("StageMap skill trace mismatch")
    errors = list(stage_schema.iter_errors(stage_map))
    if errors:
        fail("StageMap schema: " + errors[0].message)
    stages = stage_map.get("stages", [])
    if [x.get("key") for x in stages] != CANONICAL or [x.get("step") for x in stages] != list(range(1, 8)):
        fail("Canonical seven-stage order mismatch")
    if stage_map.get("constraints", {}).get("maxSetSize") != 10 or stage_map["constraints"].get("tapOrderMatters") is not True:
        fail("Three-frame StageMap must cap numbers at ten and preserve semantic slot order")
    if stages[0].get("activityIds") or stages[1].get("activityIds") or stages[-1].get("activityIds"):
        fail("Story, physical Hands-on and Evidence must not create scored Activities")
    if stages[1].get("interaction", {}).get("mode") != "offline_manipulative":
        fail("Hands-on must remain a physical counters exercise")
    if "بودند" not in stages[2].get("experienceFa", "") or "رفتند" not in stages[2].get("experienceFa", "") or "ماندند" not in stages[2].get("experienceFa", ""):
        fail("Visual Model must preserve all three frame labels")
    if "بعد از −" not in stages[3].get("experienceFa", "") or "بعد از =" not in stages[3].get("experienceFa", ""):
        fail("Math Symbol Stage must teach the exact positional mapping of all three values")

    activities = candidate.get("activities", [])
    by_id = {x.get("activityId"): x for x in activities}
    if set(by_id) != set(EXPECTED) or len(activities) != 4:
        fail("Exactly four page-94 three-frame Activities are required")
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
        for activity_id in ids:
            if activity_id not in by_id:
                fail("StageMap references unknown Activity " + str(activity_id))
            item = by_id[activity_id]
            if item.get("stageId") != RUNTIME_STAGE.get(stage["key"]):
                fail("Stage mapping mismatch for " + activity_id)
            if set(item.get("skillIds", [])) != SKILLS or roles[activity_id] != SKILLS:
                fail("Activity and Stage skill trace mismatch for " + activity_id)
            mapped.append(activity_id)
    if sorted(mapped) != sorted(by_id) or len(mapped) != len(set(mapped)):
        fail("Every three-frame Activity must map to exactly one Stage")
    if set(stages[-1].get("skillIds", [])) != SKILLS:
        fail("Evidence Stage must cover all three skills")

    for activity_id, (asset, object_name, total, went, remained, stage_id) in EXPECTED.items():
        item = by_id[activity_id]
        errors = list(activity_schema.iter_errors(item))
        if errors:
            fail(activity_id + " Activity schema: " + errors[0].message)
        interaction = item.get("interaction", {})
        prompt = interaction.get("promptData", {})
        if interaction.get("type") != "were_went_remained" or interaction.get("responseMode") != "tap_sequence":
            fail(activity_id + " must use were_went_remained / tap_sequence")
        if prompt.get("objectAssetId") != asset or prompt.get("objectNameFa") != object_name:
            fail(activity_id + " object visual/name mismatch")
        if (prompt.get("totalCount"), prompt.get("wentCount"), prompt.get("remainedCount")) != (total, went, remained):
            fail(activity_id + " three frame counts mismatch")
        if went + remained != total:
            fail(activity_id + " must conserve the initial count")
        if prompt.get("numberOptions") != list(range(11)):
            fail(activity_id + " number options must be exactly zero through ten")
        expected = f"{total}|{went}|{remained}"
        answer = item.get("answerKey", {})
        if answer.get("evaluationType") != "exact_choice" or answer.get("expected") != expected:
            fail(activity_id + " answer order must be were|went|remained")
        if item.get("stageId") != stage_id:
            fail(activity_id + " stageId mismatch")
        if [x.get("level") for x in item.get("hints", [])] != [1, 2]:
            fail(activity_id + " requires two progressive hints")
        trace = item.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [14] or trace.get("printedPages") != [94]:
            fail(activity_id + " Source Trace must point only to page 94")
        if "چاپ ۱۴۰۵" not in trace.get("note", "") or "هنوز" not in trace.get("note", ""):
            fail(activity_id + " must disclose unresolved official PDF/educator review")
        if activity_id in runtime_ids:
            fail("Draft Activity leaked into Pilot Pack / Runtime: " + activity_id)

    trace_path = ROOT / "docs/curriculum/production/data/GRADE1_WORLD3_SECTION14_PAGE94_WERE_WENT_REMAINED_SOURCE_TRACE_CANDIDATES_V0.1.csv"
    with trace_path.open(encoding="utf-8-sig", newline="") as handle:
        rows = list(csv.DictReader(handle))
    if len(rows) != 4 or {x["activity_id"] for x in rows} != set(EXPECTED):
        fail("Page 94 Source Trace must contain exactly four matching Activity rows")
    if any(x["trace_review_status"] != "page_trace_candidate_unverified" or x["decision_state"] != "review_required_not_approved" for x in rows):
        fail("Page 94 Source Trace must remain unverified and not approved")

    print("PASS: World 3 Section 14 page 94 | 4 Draft Activities | three-frame semantic order | SUB-002/PRO-001/PRO-003 | p92/p93 boundaries retained.")


if __name__ == "__main__":
    main()
