#!/usr/bin/env python3
"""Validate the World 2 Section 7 numeral 1/2 authoring slice."""
from __future__ import annotations

import json
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
SLICE = ROOT / "docs/curriculum/vertical_slices/world-2-section-07/g1-world2-number-symbols-1-2-001"
STAGE_PATH = SLICE / "STAGE_MAP_V0.1.json"
ACTIVITY_PATH = SLICE / "ACTIVITY_CANDIDATES_V0.1.json"
LESSON_PATH = SLICE / "LESSON_DESIGN_SPEC_V0.1_FA.md"
STAGE_SCHEMA_PATH = ROOT / "contracts/lesson-stage-map.schema.json"
ACTIVITY_SCHEMA_PATH = ROOT / "contracts/activity.schema.json"
PACK_PATH = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
GRAPH_PATH = ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json"
CURRICULUM_PATH = ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json"
PROMPT_RENDERER_PATH = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt"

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
EXPECTED_ACTIVITY_COUNT = 7
EXPECTED_SKILLS = {"MA-G1-NUM-001", "MA-G1-TOOL-001"}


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
    curriculum = load(CURRICULUM_PATH)

    errors = sorted(
        Draft202012Validator(stage_schema).iter_errors(stage_doc),
        key=lambda error: list(error.path),
    )
    if errors:
        fail("Stage Map schema: " + "; ".join(error.message for error in errors))

    if candidate_doc.get("lessonId") != stage_doc.get("lessonId"):
        fail("Stage Map and Activity Candidate lesson IDs must match")
    if candidate_doc.get("status") != "design_draft_not_for_production":
        fail("Activity Candidate set must remain design_draft_not_for_production")

    activities = candidate_doc.get("activities", [])
    if len(activities) != EXPECTED_ACTIVITY_COUNT:
        fail(f"expected {EXPECTED_ACTIVITY_COUNT} candidate Activities, got {len(activities)}")

    activity_validator = Draft202012Validator(activity_schema)
    for activity in activities:
        trace = activity.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [7] or trace.get("printedPages") != [43, 49]:
            fail(f"{activity.get('activityId')}: Source Trace must remain section 7 / pages 43..49")
        if trace.get("sourceType") != "original_product_content":
            fail(f"{activity.get('activityId')}: candidate content must be identified as original app-authored content")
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
        fail("stage step numbers must be ordered 1..7")
    if stage_doc.get("source", {}).get("sectionNumbers") != [7]:
        fail("the slice must trace only to Section 7")
    if stage_doc.get("source", {}).get("printedPages") != [43, 49]:
        fail("the source span must remain the Section 7 printed-page range 43..49")
    if set(stage_doc.get("skillIds", [])) != EXPECTED_SKILLS:
        fail("the lesson must preserve the reviewed NUM-001 / TOOL-001 skill scope")

    map_section = next(
        (section for section in curriculum.get("sections", []) if section.get("sectionNumber") == 7),
        None,
    )
    if map_section is None or not EXPECTED_SKILLS.issubset(set(map_section.get("skillIds", []))):
        fail("NUM-001 and TOOL-001 must be present in Curriculum Map Section 7")

    graph_skills = {skill.get("skillId"): skill for skill in skill_graph.get("skills", [])}
    for skill_id in EXPECTED_SKILLS:
        skill = graph_skills.get(skill_id)
        if skill is None or 7 not in skill.get("relatedSections", []):
            fail(f"{skill_id} must exist in Skill Graph and be mapped to Section 7")

    ids = [activity.get("activityId") for activity in activities]
    if len(ids) != len(set(ids)):
        fail("duplicate Activity IDs inside the candidate set")

    activities_by_id = {activity["activityId"]: activity for activity in activities}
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
        linked_skills = {
            skill_id
            for activity_id in stage.get("activityIds", [])
            for skill_id in activities_by_id[activity_id].get("skillIds", [])
        }
        if stage["key"] not in ("story", "evidence") and linked_skills != set(stage.get("skillIds", [])):
            fail(f"{stage['key']} Stage skill IDs do not match its linked Activities")

    if set(linked_ids) != set(ids) or len(linked_ids) != len(ids):
        fail("every candidate Activity must be linked exactly once in the seven-stage map")
    for activity in activities:
        if not set(activity.get("skillIds", [])).issubset(EXPECTED_SKILLS):
            fail(f"{activity['activityId']}: candidate references a Skill outside the lesson scope")

    runtime_ids = {
        activity["activityId"]
        for lesson in runtime_pack.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    if not set(ids).isdisjoint(runtime_ids):
        fail("candidate Activity IDs collide with the active World 1 Runtime Pack")

    for activity in activities:
        interaction = activity["interaction"]
        prompt = interaction["promptData"]
        answer_key = activity["answerKey"]
        expected = answer_key["expected"]
        options = prompt.get("answerOptions", [])

        if interaction["type"] == "trace_number":
            if interaction["responseMode"] != "draw_trace" or answer_key["evaluationType"] != "number_trace":
                fail(f"{activity['activityId']}: tracing requires draw_trace / number_trace")
            if prompt.get("number") not in (1, 2) or expected != prompt.get("number"):
                fail(f"{activity['activityId']}: trace target and expected answer must match numeral 1 or 2")
            if prompt.get("templateVersion") != "fa-grade1-v1":
                fail(f"{activity['activityId']}: unsupported prototype trace template")
        elif interaction["type"] in ("count_objects", "data_grid") and expected not in options:
            fail(f"{activity['activityId']}: expected answer is not one of its answer options")

        if interaction["type"] == "count_objects":
            if prompt.get("questionMode") != "symbol_match":
                fail(f"{activity['activityId']}: numeral candidate must use symbol_match")
            if expected != prompt.get("objectCount"):
                fail(f"{activity['activityId']}: numeral answer must equal the displayed quantity")
            if prompt["objectCount"] not in (1, 2):
                fail(f"{activity['activityId']}: the authored numeral range must remain 1 or 2")
        elif interaction["type"] == "data_grid":
            categories = {item["categoryId"]: item["count"] for item in prompt.get("categories", [])}
            target_id = prompt.get("targetCategoryId")
            if target_id not in categories:
                fail(f"{activity['activityId']}: DataGrid target category does not exist")
            if expected != categories[target_id]:
                fail(f"{activity['activityId']}: tally answer must equal the target category count")
            if prompt.get("visualMode") != "tally":
                fail(f"{activity['activityId']}: transfer activity must keep the authored tally mode")
            if expected not in (1, 2):
                fail(f"{activity['activityId']}: tally candidate must remain within numeral range 1..2")
        elif interaction["type"] == "trace_number":
            if activity["stageId"] not in ("guided_practice", "learning_transfer"):
                fail(f"{activity['activityId']}: trace candidates must remain in guided/transfer stages")
            if activity.get("skillIds") != ["MA-G1-NUM-001"]:
                fail(f"{activity['activityId']}: trace candidates must only claim NUM-001")
            if "نوشتن آزاد" not in activity["feedback"]["explanationFa"]:
                fail(f"{activity['activityId']}: guided trace disclaimer is missing")
        else:
            fail(f"{activity['activityId']}: unsupported interaction type for this vertical slice")

    prompt_renderer = PROMPT_RENDERER_PATH.read_text(encoding="utf-8")
    if '"کدام عدد نشان می‌دهد که ${prompt.objectCount.toPersianDigits()}' not in prompt_renderer:
        fail("CountTotal symbol_match prompt must interpolate the actual quantity using Persian digits")
    if '"کدام عدد نشان می‌دهد که پنج ${objectNameFa} داریم؟"' in prompt_renderer:
        fail("the legacy hard-coded numeral-five prompt has regressed")

    lesson_markdown = LESSON_PATH.read_text(encoding="utf-8")
    if (
        "شاهدی برای توانایی نوشتن دست‌خطی رقم ۱ و ۲ نیست" not in lesson_markdown
        or "تکمیل بخش «تمرین نوشتن»" not in lesson_markdown
    ):
        fail("lesson spec must explicitly distinguish numeral selection from handwriting")
    if "PDF در این گام به‌صورت صفحه‌به‌صفحه" not in lesson_markdown:
        fail("lesson spec must preserve its source review limitation")
    if "این قابلیت OCR یا تشخیص دست‌خط آزاد نیست" not in lesson_markdown:
        fail("lesson spec must disclose the guided-trace recognition limitation")
    if "تأیید آموزگار" not in lesson_markdown:
        fail("lesson spec must keep the trace template under educator review")

    if runtime_pack.get("contentReleaseId") != "world-1-0.37.0-draft-001":
        fail("the active Runtime Release changed unexpectedly while authoring Section 7")
    if any(lesson.get("lessonId") == stage_doc["lessonId"] for lesson in runtime_pack.get("lessons", [])):
        fail("the World 2 Section 7 draft lesson must not be activated in the v0.37 Runtime Pack")

    print(
        "PASS: Section 7 numeral lesson draft has a schema-valid seven-stage map and "
        f"{len(activities)} schema-valid Candidate Activities; "
        "Section 7 Skill Trace, quantity-to-symbol answers and inactive World 1 Runtime are consistent."
    )


if __name__ == "__main__":
    main()
