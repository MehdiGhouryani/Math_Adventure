#!/usr/bin/env python3
"""Validate the page-86 finger-addition draft and strict Runtime isolation."""
from __future__ import annotations

import csv
import json
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
LESSON_ID = "g1-world3-finger-addition-001"
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-13" / LESSON_ID
ACTIVITY_SKILLS = {
    LESSON_ID + "-a1": {"MA-G1-NUM-007"},
    LESSON_ID + "-a2": {"MA-G1-ADD-002", "MA-G1-EQ-001"},
    LESSON_ID + "-a3": {"MA-G1-ADD-002", "MA-G1-EQ-001"},
    LESSON_ID + "-a4": {"MA-G1-ADD-002", "MA-G1-EQ-001", "MA-G1-NUM-006"},
}
RUNTIME_STAGE = {
    "visual_model": "visual_representation",
    "math_symbol": "language_symbol",
    "guided_practice": "guided_practice",
    "transfer": "learning_transfer",
}
EXPECTED = {
    LESSON_ID + "-a1": (2, 1, 3, "finger_model"),
    LESSON_ID + "-a2": (2, 3, 5, "finger_equation"),
    LESSON_ID + "-a3": (4, 2, 6, "finger_equation"),
    LESSON_ID + "-a4": (5, 3, 8, "finger_equation"),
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

    section = next((item for item in curriculum["sections"] if item["sectionNumber"] == 13), None)
    if section is None:
        fail("Section 13 missing from Curriculum Map")
    section_skills = set(section["skillIds"])
    required_skills = {"MA-G1-ADD-002", "MA-G1-EQ-001", "MA-G1-NUM-006", "MA-G1-NUM-007"}
    if not required_skills.issubset(section_skills):
        fail("Section 13 does not map every required page-86 skill")

    graph_skills = {item["skillId"]: item for item in graph["skills"]}
    for skill_id in required_skills:
        if skill_id not in graph_skills or 13 not in graph_skills[skill_id].get("relatedSections", []):
            fail("Skill Graph is missing Section 13 relation for " + skill_id)

    stage_map = load(BASE / "STAGE_MAP_V0.1.json")
    candidate = load(BASE / "ACTIVITY_CANDIDATES_V0.1.json")
    if stage_map.get("status") != "design_draft_not_for_production":
        fail("StageMap must remain Draft-only")
    if candidate.get("status") != "design_draft_not_for_production":
        fail("Activity candidates must remain Draft-only")
    if stage_map.get("lessonId") != LESSON_ID or candidate.get("lessonId") != LESSON_ID:
        fail("Lesson ID mismatch")
    if stage_map.get("source", {}).get("sectionNumbers") != [13] or stage_map.get("source", {}).get("printedPages") != [85, 86]:
        fail("StageMap source trace must be exactly Section 13 / printed page 86")
    if set(stage_map.get("skillIds", [])) != required_skills:
        fail("StageMap lesson skill scope differs from expected Section 13 skills")

    stage_errors = list(stage_schema.iter_errors(stage_map))
    if stage_errors:
        fail("StageMap schema: " + stage_errors[0].message)
    stages = stage_map.get("stages", [])
    if [item.get("key") for item in stages] != CANONICAL or [item.get("step") for item in stages] != list(range(1, 8)):
        fail("Canonical seven-stage order mismatch")

    activities = candidate.get("activities", [])
    by_id = {item.get("activityId"): item for item in activities}
    if set(by_id) != set(EXPECTED) or len(activities) != 4:
        fail("Exactly four page-86 candidate activities are required")
    runtime_ids = {
        item["activityId"]
        for lesson in pilot_pack.get("lessons", [])
        for item in lesson.get("activities", [])
    }

    mapped = []
    for stage in stages:
        ids = stage.get("activityIds", [])
        roles = stage.get("activityRoles", [])
        role_map = {role.get("activityId"): set(role.get("skillIds", [])) for role in roles}
        if set(role_map) != set(ids):
            fail("StageMap activityRoles mismatch at " + stage["key"])
        if stage["key"] in {"story", "hands_on", "evidence"} and ids:
            fail("Non-scored Stage contains an Activity: " + stage["key"])
        for activity_id in ids:
            if activity_id not in by_id:
                fail("StageMap references an unknown Activity " + str(activity_id))
            item = by_id[activity_id]
            if item.get("stageId") != RUNTIME_STAGE[stage["key"]]:
                fail("Runtime stage mapping mismatch for " + activity_id)
            if role_map[activity_id] != set(item.get("skillIds", [])):
                fail("Activity role Skill IDs mismatch for " + activity_id)
            mapped.append(activity_id)
    if sorted(mapped) != sorted(by_id) or len(mapped) != len(set(mapped)):
        fail("Each Activity must map to exactly one Stage")
    if set(stages[-1].get("skillIds", [])) != required_skills:
        fail("Evidence Stage must cover all four Section 13 skill IDs")

    for activity_id, (first, second, total, visual_mode) in EXPECTED.items():
        item = by_id[activity_id]
        errors = list(activity_schema.iter_errors(item))
        if errors:
            fail(activity_id + " Activity schema: " + errors[0].message)
        if item.get("skillIds") is None or set(item["skillIds"]) != ACTIVITY_SKILLS[activity_id]:
            fail(activity_id + " skill trace mismatch")
        if set(item.get("skillIds", [])) - required_skills:
            fail(activity_id + " includes a skill outside Section 13 scope")
        if item.get("interaction", {}).get("type") != "combine_groups":
            fail(activity_id + " must use the existing combine_groups contract")
        prompt = item["interaction"]["promptData"]
        if (prompt.get("firstCount"), prompt.get("secondCount")) != (first, second):
            fail(activity_id + " addends mismatch")
        if prompt.get("visualMode") != visual_mode:
            fail(activity_id + " visual mode mismatch")
        if prompt.get("questionFa", "").strip() == "":
            fail(activity_id + " missing a child-facing question")
        if first not in range(1, 6) or second not in range(1, 6) or total > 10:
            fail(activity_id + " exceeds the two-hand / addition-to-ten boundary")
        if item.get("answerKey", {}).get("evaluationType") != "numeric_value" or item["answerKey"].get("expected") != total:
            fail(activity_id + " answer key must equal the sum of the two hands")
        if total not in prompt.get("answerOptions", []):
            fail(activity_id + " correct total is missing from answer options")
        if visual_mode == "finger_model" and ("+" in prompt.get("questionFa", "") or "=" in prompt.get("questionFa", "")):
            fail(activity_id + " visual-model stage must precede the written addition symbols")
        if item.get("sourceTrace", {}).get("sectionNumbers") != [13] or item.get("sourceTrace", {}).get("printedPages") != [86]:
            fail(activity_id + " exact printed-page Source Trace mismatch")
        trace_note = item.get("sourceTrace", {}).get("note", "")
        if "هنوز" not in trace_note or "چاپ ۱۴۰۵" not in trace_note:
            fail(activity_id + " Source Trace must disclose the unresolved 1405 visual review")
        if [hint.get("level") for hint in item.get("hints", [])] != [1, 2]:
            fail(activity_id + " requires two progressive hints")
        feedback = item.get("feedback", {})
        if not all(feedback.get(key) for key in ("correctTextFa", "incorrectTextFa", "explanationFa")):
            fail(activity_id + " feedback incomplete")
        evidence = item.get("evidence", {})
        if not all(evidence.get(key) for key in ("captureCorrectness", "captureHintUse", "captureResponseMode")):
            fail(activity_id + " evidence capture incomplete")
        if activity_id in runtime_ids:
            fail("Draft Activity leaked into Pilot Pack / Runtime: " + activity_id)

    trace_path = ROOT / "docs/curriculum/production/data/GRADE1_WORLD3_SECTION13_ACTIVITY_SOURCE_TRACE_CANDIDATES_V0.1.csv"
    with trace_path.open(encoding="utf-8-sig", newline="") as handle:
        trace_rows = list(csv.DictReader(handle))
    if len(trace_rows) != 4 or {row["activity_id"] for row in trace_rows} != set(EXPECTED):
        fail("Section 13 candidate Source Trace must contain exactly four matching Activity rows")
    if any(row["trace_review_status"] != "page_trace_candidate_unverified" or row["decision_state"] != "review_required_not_approved" for row in trace_rows):
        fail("Section 13 Source Trace rows must remain unverified and not approved")

    print("PASS: World 3 Section 13 page 86 | 1 Draft lesson | 4 Activities | 7 Stages | finger model then +/= | no Runtime leakage.")


if __name__ == "__main__":
    main()
