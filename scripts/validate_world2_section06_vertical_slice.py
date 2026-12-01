#!/usr/bin/env python3
"""Validate the first World 2 Section 6 authoring slice without activating it in Runtime."""
from __future__ import annotations

import json
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
SLICE = ROOT / "docs/curriculum/vertical_slices/world-2-section-06/g1-world2-combine-remove-001"
STAGE_PATH = SLICE / "STAGE_MAP_V0.1.json"
ACTIVITY_PATH = SLICE / "ACTIVITY_CANDIDATES_V0.1.json"
LESSON_PATH = SLICE / "LESSON_DESIGN_SPEC_V0.1_FA.md"
STAGE_SCHEMA_PATH = ROOT / "contracts/lesson-stage-map.schema.json"
ACTIVITY_SCHEMA_PATH = ROOT / "contracts/activity.schema.json"
PACK_PATH = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
GRAPH_PATH = ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json"

EXPECTED_KEYS = [
    "story",
    "hands_on",
    "visual_model",
    "math_symbol",
    "guided_practice",
    "transfer",
    "evidence",
]
RUNTIME_STAGE_IDS = {
    "story": "story_context",
    "hands_on": "hands_on",
    "visual_model": "visual_representation",
    "math_symbol": "language_symbol",
    "guided_practice": "guided_practice",
    "transfer": "learning_transfer",
    "evidence": "learning_evidence",
}
EXPECTED_ACTIVITY_COUNT = 5
EXPECTED_SKILLS = {
    "MA-G1-ADD-001",
    "MA-G1-SUB-001",
    "MA-G1-PRO-001",
}


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit(f"FAIL: {message}")


def main() -> None:
    stage_doc = load(STAGE_PATH)
    candidate_doc = load(ACTIVITY_PATH)
    stage_schema = load(STAGE_SCHEMA_PATH)
    activity_schema = load(ACTIVITY_SCHEMA_PATH)
    runtime_pack = load(PACK_PATH)
    skill_graph = load(GRAPH_PATH)

    errors = sorted(
        Draft202012Validator(stage_schema).iter_errors(stage_doc),
        key=lambda error: list(error.path),
    )
    if errors:
        fail("Stage Map schema: " + "; ".join(error.message for error in errors))

    if candidate_doc.get("lessonId") != stage_doc.get("lessonId"):
        fail("Stage Map and Activity Candidate lesson IDs must match")

    activities = candidate_doc.get("activities", [])
    if candidate_doc.get("status") != "design_draft_not_for_production":
        fail("Activity candidate set must remain design_draft_not_for_production")
    if len(activities) != EXPECTED_ACTIVITY_COUNT:
        fail(f"expected {EXPECTED_ACTIVITY_COUNT} candidate Activities, got {len(activities)}")

    activity_validator = Draft202012Validator(activity_schema)
    for activity in activities:
        trace = activity.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [6] or trace.get("printedPages") != [36, 42]:
            fail(f"{activity.get('activityId')}: Activity sourceTrace must remain section-level 6 / pages 36..42")
        if trace.get("sourceType") != "original_product_content":
            fail(f"{activity.get('activityId')}: candidate content must remain identified as original app-authored content")
        errors = sorted(
            activity_validator.iter_errors(activity),
            key=lambda error: list(error.path),
        )
        if errors:
            fail(
                f"{activity.get('activityId')}: "
                + "; ".join(error.message for error in errors)
            )

    stages = stage_doc.get("stages", [])
    if [stage.get("key") for stage in stages] != EXPECTED_KEYS:
        fail("the seven canonical authoring stage keys/order changed")
    if [stage.get("step") for stage in stages] != list(range(1, 8)):
        fail("stage step numbers must be 1..7")
    if stage_doc.get("source", {}).get("sectionNumbers") != [6]:
        fail("the first authoring slice must trace only to Section 6")
    if stage_doc.get("source", {}).get("printedPages") != [36, 42]:
        fail("the source span must remain the Section 6 printed-page range 36..42")

    ids = [activity.get("activityId") for activity in activities]
    if len(ids) != len(set(ids)):
        fail("duplicate Activity IDs inside the candidate set")

    activities_by_id = {activity["activityId"]: activity for activity in activities}
    stage_ids = []
    linked_ids = []
    for stage in stages:
        expected_runtime_stage = RUNTIME_STAGE_IDS[stage["key"]]
        for activity_id in stage.get("activityIds", []):
            activity = activities_by_id.get(activity_id)
            if activity is None:
                fail(f"unknown candidate Activity reference: {activity_id}")
            if activity.get("stageId") != expected_runtime_stage:
                fail(f"{activity_id} is linked to the wrong canonical Stage")
            linked_ids.append(activity_id)
            stage_ids.extend(activity.get("skillIds", []))
        linked_skills = {
            skill_id
            for activity_id in stage.get("activityIds", [])
            for skill_id in activities_by_id[activity_id].get("skillIds", [])
        }
        if stage["key"] not in ("story", "evidence") and linked_skills != set(stage.get("skillIds", [])):
            fail(f"{stage['key']} Stage skill IDs do not match its linked Activities")

    if set(linked_ids) != set(ids) or len(linked_ids) != len(ids):
        fail("every candidate Activity must be linked exactly once in the seven-stage map")
    if set(stage_doc.get("skillIds", [])) != EXPECTED_SKILLS:
        fail("the first lesson must preserve the reviewed ADD/SUB/PRO-001 skill scope")
    if not set(ids).isdisjoint(
        {
            activity["activityId"]
            for lesson in runtime_pack.get("lessons", [])
            for activity in lesson.get("activities", [])
        }
    ):
        fail("candidate Activity IDs collide with the active World 1 Runtime Pack")

    graph_ids = {skill.get("skillId") for skill in skill_graph.get("skills", [])}
    if not EXPECTED_SKILLS.issubset(graph_ids):
        fail("the lesson references an unknown Skill ID")
    if "MA-G1-PRO-002" in stage_doc.get("skillIds", []):
        fail("PRO-002 is held until its Section 6 graph mapping discrepancy is resolved")

    # Cross-check numeric answer semantics beyond JSON shape validation.
    for activity in activities:
        interaction = activity["interaction"]
        prompt = interaction["promptData"]
        expected = activity["answerKey"]["expected"]
        options = prompt.get("answerOptions", [])
        if interaction["type"] != "story_choice" and expected not in options:
            fail(f"{activity['activityId']}: expected answer is not present in the answer options")
        if interaction["type"] == "combine_groups":
            if expected != prompt["firstCount"] + prompt["secondCount"]:
                fail(f"{activity['activityId']}: combine answer does not equal both groups' total")
        elif interaction["type"] == "remove_objects":
            if expected != prompt["totalCount"] - prompt["removedCount"]:
                fail(f"{activity['activityId']}: remove answer does not equal the remaining count")
        elif interaction["type"] == "count_objects":
            if expected != prompt["objectCount"]:
                fail(f"{activity['activityId']}: count answer does not equal the displayed total")
        elif interaction["type"] == "story_choice":
            option_ids = {option["optionId"] for option in prompt["options"]}
            if expected not in option_ids:
                fail(f"{activity['activityId']}: story choice expected ID is not a valid option")

    # Ensure this authoring slice has not been merged into the active v0.37 Runtime Pack.
    if runtime_pack.get("contentReleaseId") != "world-1-0.37.0-draft-001":
        fail("the active Runtime Release changed unexpectedly while authoring World 2")
    if any(
        lesson.get("lessonId") == stage_doc["lessonId"]
        for lesson in runtime_pack.get("lessons", [])
    ):
        fail("the World 2 draft lesson must not be activated in the v0.37 Runtime Pack")

    lesson_markdown = LESSON_PATH.read_text(encoding="utf-8")
    if (
        "PDF منبع در این گام به‌صورت صفحه‌به‌صفحه بازبینی نشده است" not in lesson_markdown
        or "ادعای وجود همین تمرین‌ها در صفحه‌ای مشخص" not in lesson_markdown
    ):
        fail("lesson spec must preserve the section-level source-trace caveat")
    if "PRO-002" not in lesson_markdown:
        fail("lesson spec must record the unresolved PRO-002 section mapping discrepancy")

    print(
        "PASS: Section 6 first lesson draft has a schema-valid 7-stage map and "
        f"{len(activities)} schema-valid, stage-linked candidate Activities; "
        "source scope/skill IDs/numeric answers are consistent; active World 1 Runtime is unchanged."
    )


if __name__ == "__main__":
    main()
