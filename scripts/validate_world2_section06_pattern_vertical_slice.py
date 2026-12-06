#!/usr/bin/env python3
"""Validate the World 2 Section 6 repeating-pattern authoring slice."""
from __future__ import annotations

import json
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
SLICE = ROOT / "docs/curriculum/vertical_slices/world-2-section-06/g1-world2-repeat-pattern-001"
STAGE_PATH = SLICE / "STAGE_MAP_V0.1.json"
ACTIVITY_PATH = SLICE / "ACTIVITY_CANDIDATES_V0.1.json"
LESSON_PATH = SLICE / "LESSON_DESIGN_SPEC_V0.1_FA.md"
STAGE_SCHEMA_PATH = ROOT / "contracts/lesson-stage-map.schema.json"
ACTIVITY_SCHEMA_PATH = ROOT / "contracts/activity.schema.json"
PACK_PATH = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
GRAPH_PATH = ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json"
CURRICULUM_PATH = ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json"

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
EXPECTED_SKILL = "MA-G1-PAT-001"
PATTERN_SYMBOLS = {"leaf", "star", "heart"}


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
    expected_trace_pages = {
        f"g1-world2-repeat-pattern-001-a{index}": [39]
        for index in range(1, EXPECTED_ACTIVITY_COUNT + 1)
    }
    for activity in activities:
        trace = activity.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [6] or trace.get("printedPages") != expected_trace_pages.get(activity.get("activityId")):
            fail(f"{activity.get('activityId')}: Activity-level Source Trace must point to printed page 39")
        source_note = trace.get("note", "")
        if "صفحهٔ چاپی ۳۹" not in source_note or "محتوای اصیل محصول" not in source_note or "هم‌راستایی" not in source_note:
            fail(f"{activity.get('activityId')}: Source Trace must separate page alignment from product authorship")
        if trace.get("sourceType") != "original_product_content":
            fail(f"{activity.get('activityId')}: content must be identified as original app-authored content")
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
        fail("the slice must trace only to Section 6")
    if stage_doc.get("source", {}).get("printedPages") != [36, 42]:
        fail("the source span must remain the Section 6 printed-page range 36..42")
    if stage_doc.get("skillIds") != [EXPECTED_SKILL]:
        fail("the lesson must focus only on MA-G1-PAT-001")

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

    hands_on = next(stage for stage in stages if stage["key"] == "hands_on")
    if hands_on.get("activityIds") != [] or hands_on.get("interaction", {}).get("mode") != "offline_manipulative":
        fail("hands_on must be physical and must not contain a digital Attempt")
    first_activity = next((activity for activity in activities if activity["activityId"].endswith("-a1")), None)
    if first_activity is None or first_activity.get("stageId") != "visual_representation":
        fail("digital tap-to-select pattern Activity a1 must be in visual_model, not hands_on")
    if set(linked_ids) != set(ids) or len(linked_ids) != len(ids):
        fail("every candidate Activity must be linked exactly once in the seven-stage map")
    if any(activity.get("skillIds") != [EXPECTED_SKILL] for activity in activities):
        fail("every candidate Activity must evidence only MA-G1-PAT-001")
    guided_activity = next(activity for activity in activities if activity["activityId"].endswith("-a4"))
    guided_prompt = guided_activity.get("interaction", {}).get("promptData", {})
    guided_stage = next(stage for stage in stages if stage["key"] == "guided_practice")
    if guided_prompt.get("constructionLength") != 6 or guided_stage.get("components", []).count("PatternConstructionBoard") != 1:
        fail("guided practice must use the supported hands-on PatternConstructionBoard path")
    if guided_prompt.get("repeatingUnit") != ["leaf", "heart", "heart"] or guided_activity.get("answerKey", {}).get("expected") != "leaf|heart|heart|leaf|heart|heart":
        fail("guided construction must build two complete cycles of the authored three-piece unit")

    graph_skill = next(
        (skill for skill in skill_graph.get("skills", []) if skill.get("skillId") == EXPECTED_SKILL),
        None,
    )
    if graph_skill is None or 6 not in graph_skill.get("relatedSections", []):
        fail("PAT-001 must exist in the Skill Graph and be mapped to Section 6")
    map_section = next(
        (section for section in curriculum.get("sections", []) if section.get("sectionNumber") == 6),
        None,
    )
    if map_section is None or EXPECTED_SKILL not in map_section.get("skillIds", []):
        fail("PAT-001 must also be declared in Curriculum Map Section 6")

    runtime_ids = {
        activity["activityId"]
        for lesson in runtime_pack.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    if not set(ids).isdisjoint(runtime_ids):
        fail("candidate Activity IDs collide with the active World 1 Runtime Pack")

    for activity in activities:
        prompt = activity["interaction"]["promptData"]
        sequence = prompt.get("sequence", [])
        unit = prompt.get("repeatingUnit", [])
        options = prompt.get("answerOptions", [])
        expected = activity["answerKey"]["expected"]

        if len(unit) < 2 or len(unit) > 3:
            fail(f"{activity['activityId']}: the authored unit must contain two or three elements")
        if not sequence or len(sequence) <= len(unit):
            fail(f"{activity['activityId']}: sequence must show more than one repeating unit")
        if any(symbol not in PATTERN_SYMBOLS for symbol in sequence + unit):
            fail(f"{activity['activityId']}: unsupported pattern symbol")
        if any(symbol != unit[index % len(unit)] for index, symbol in enumerate(sequence)):
            fail(f"{activity['activityId']}: sequence does not follow its declared repeating unit")
        if expected not in options:
            fail(f"{activity['activityId']}: expected answer is not one of the answer options")

        labels = prompt.get("answerLabels", {})
        if labels and set(options) != set(labels.keys()):
            fail(f"{activity['activityId']}: every verbal option must have exactly one authored label")

        # Construction tasks submit the complete ordered sequence; choice tasks
        # submit only the next symbol or the verbal description of the unit.
        construction_length = prompt.get("constructionLength")
        if construction_length is not None:
            if construction_length not in range(2, 9):
                fail(f"{activity['activityId']}: construction length must be 2..8")
            expected_sequence = [unit[index % len(unit)] for index in range(construction_length)]
            expected_encoded = "|".join(expected_sequence)
            if expected != expected_encoded:
                fail(f"{activity['activityId']}: constructed answer must contain the full repeated sequence")
            tiles = prompt.get("constructionTiles", [])
            if len(tiles) < construction_length or any(tile not in PATTERN_SYMBOLS for tile in tiles):
                fail(f"{activity['activityId']}: construction needs enough supported source tiles")
            for symbol in set(expected_sequence):
                if tiles.count(symbol) < expected_sequence.count(symbol):
                    fail(f"{activity['activityId']}: source tiles do not contain enough {symbol} pieces")
        elif not labels:
            expected_next = unit[len(sequence) % len(unit)]
            if expected != expected_next:
                fail(
                    f"{activity['activityId']}: expected next symbol {expected_next}, "
                    f"but the answer key says {expected}"
                )

    if runtime_pack.get("contentReleaseId") != "world-1-0.37.0-draft-001":
        fail("the active Runtime Release changed unexpectedly while authoring World 2")
    if any(lesson.get("lessonId") == stage_doc["lessonId"] for lesson in runtime_pack.get("lessons", [])):
        fail("the World 2 pattern lesson must not be activated in the v0.37 Runtime Pack")

    lesson_markdown = LESSON_PATH.read_text(encoding="utf-8")
    if (
        "پنج Candidate به صفحهٔ چاپی ۳۹" not in lesson_markdown
        or "محتوای اصیل اپ‌اند" not in lesson_markdown
        or "راهنمای تدریس معلم هنوز در مخزن ثبت نشده" not in lesson_markdown
    ):
        fail("lesson spec must preserve the page-39 alignment and original-product-content caveat")
    if "صفحهٔ چاپی ۳۹" not in stage_doc.get("source", {}).get("noteFa", ""):
        fail("StageMap source note must include the page-level Section 6 review")
    if "MA-G1-PAT-001" not in lesson_markdown:
        fail("lesson spec must declare PAT-001")

    print(
        "PASS: Section 6 pattern lesson draft has a schema-valid seven-stage map and "
        f"{len(activities)} schema-valid Candidate Activities; "
        "pattern cycles, answer keys, Skill Trace and inactive World 1 Runtime are consistent."
    )


if __name__ == "__main__":
    main()
