#!/usr/bin/env python3
"""Validate page-90 systematic number bonds for totals 7-10 and Runtime isolation."""
from __future__ import annotations

import csv
import json
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
LESSON_ID = "g1-world3-number-bonds-7-10-001"
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-13" / LESSON_ID
SKILLS = {"MA-G1-ADD-002", "MA-G1-NUM-007", "MA-G1-EQ-001"}
TARGETS = {
    LESSON_ID + "-a1": 7,
    LESSON_ID + "-a2": 8,
    LESSON_ID + "-a3": 9,
    LESSON_ID + "-a4": 10,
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


def expected_pairs(total: int) -> str:
    return "|".join(f"{left}:{total-left}" for left in range(total + 1))


def main() -> None:
    activity_schema = Draft202012Validator(load(ROOT / "contracts/activity.schema.json"))
    stage_schema = Draft202012Validator(load(ROOT / "contracts/lesson-stage-map.schema.json"))
    curriculum = load(ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json")
    graph = load(ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json")
    pilot_pack = load(ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json")

    section = next((item for item in curriculum["sections"] if item["sectionNumber"] == 13), None)
    if section is None or not SKILLS.issubset(set(section["skillIds"])):
        fail("Curriculum Map Section 13 is missing an addition/number/equality skill")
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
    if stage_map.get("source", {}).get("sectionNumbers") != [13] or stage_map.get("source", {}).get("printedPages") != [87, 90]:
        fail("StageMap source must preserve p87 context and p90 lesson")
    if set(stage_map.get("skillIds", [])) != SKILLS:
        fail("StageMap skill scope mismatch")
    errors = list(stage_schema.iter_errors(stage_map))
    if errors:
        fail("StageMap schema: " + errors[0].message)
    stages = stage_map.get("stages", [])
    if [x.get("key") for x in stages] != CANONICAL or [x.get("step") for x in stages] != list(range(1, 8)):
        fail("Canonical seven-stage order mismatch")
    if stage_map.get("constraints", {}).get("maxSetSize") != 10 or stage_map["constraints"].get("tapOrderMatters") is not True:
        fail("Number-bond StageMap must cap totals at ten and preserve sequence order")
    if "(۰، عدد هدف)" not in stages[2].get("experienceFa", "") or "(عدد هدف، ۰)" not in stages[2].get("experienceFa", ""):
        fail("Visual Model must explicitly retain both zero-start and zero-end rows")
    hands_on = stages[1]
    if "صفر" not in hands_on.get("experienceFa", "") or "Attempt دیجیتال ثبت نمی‌شود" not in hands_on.get("experienceFa", ""):
        fail("Hands-on bead manipulation must stay separate from digital attempts")
    if hands_on.get("interaction", {}).get("mode") != "offline_manipulative" or hands_on.get("activityIds"):
        fail("Hands-on must remain offline and must not map to a scored Activity")

    activities = candidate.get("activities", [])
    by_id = {x.get("activityId"): x for x in activities}
    if set(by_id) != set(TARGETS) or len(activities) != 4:
        fail("Exactly four number-bond Activities are required")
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
                fail("Activity skill trace mismatch for " + activity_id)
            mapped.append(activity_id)
    if sorted(mapped) != sorted(by_id) or len(mapped) != len(set(mapped)):
        fail("Every Activity must map to exactly one Stage")
    if set(stages[-1].get("skillIds", [])) != SKILLS:
        fail("Evidence Stage must cover all number-bond skills")

    for activity_id, target in TARGETS.items():
        item = by_id[activity_id]
        errors = list(activity_schema.iter_errors(item))
        if errors:
            fail(activity_id + " Activity schema: " + errors[0].message)
        interaction = item.get("interaction", {})
        prompt = interaction.get("promptData", {})
        if interaction.get("type") != "number_bonds" or interaction.get("responseMode") != "tap_sequence":
            fail(activity_id + " must use number_bonds / tap_sequence")
        if prompt.get("targetNumber") != target:
            fail(activity_id + " target number mismatch")
        if not prompt.get("leftLabelFa") or not prompt.get("rightLabelFa") or not prompt.get("questionFa"):
            fail(activity_id + " labels/question missing")
        expected = expected_pairs(target)
        answer = item.get("answerKey", {})
        if answer.get("evaluationType") != "exact_choice" or answer.get("expected") != expected:
            fail(activity_id + " must include every ordered pair from zero to target")
        pairs = [tuple(map(int, pair.split(":"))) for pair in expected.split("|")]
        if len(pairs) != target + 1 or pairs[0] != (0, target) or pairs[-1] != (target, 0):
            fail(activity_id + " zero-start and zero-end rows are required")
        if any(left + right != target for left, right in pairs):
            fail(activity_id + " a pair does not preserve the target total")
        if any(pairs[index+1] != (pairs[index][0]+1, pairs[index][1]-1) for index in range(len(pairs)-1)):
            fail(activity_id + " every row must move exactly one counter left")
        if [x.get("level") for x in item.get("hints", [])] != [1, 2]:
            fail(activity_id + " requires two progressive hints")
        trace = item.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [13] or trace.get("printedPages") != [90]:
            fail(activity_id + " Activity Source Trace must be exact page 90")
        if "چاپ ۱۴۰۵" not in trace.get("note", "") or "هنوز" not in trace.get("note", ""):
            fail(activity_id + " must disclose unresolved official PDF/educator review")
        if activity_id in runtime_ids:
            fail("Draft Activity leaked into Pilot Pack / Runtime: " + activity_id)

    trace_path = ROOT / "docs/curriculum/production/data/GRADE1_WORLD3_SECTION13_PAGE90_NUMBER_BONDS_SOURCE_TRACE_CANDIDATES_V0.1.csv"
    with trace_path.open(encoding="utf-8-sig", newline="") as handle:
        rows = list(csv.DictReader(handle))
    if len(rows) != 4 or {x["activity_id"] for x in rows} != set(TARGETS):
        fail("Number-bond Source Trace must contain exactly four matching Activity rows")
    if any(x["trace_review_status"] != "page_trace_candidate_unverified" or x["decision_state"] != "review_required_not_approved" for x in rows):
        fail("Number-bond Source Trace must remain unverified and not approved")

    print("PASS: World 3 Section 13 page 90 number bonds | totals 7-10 | 4 Draft Activities | zero rows retained | ordered sequence.")
    

if __name__ == "__main__":
    main()
