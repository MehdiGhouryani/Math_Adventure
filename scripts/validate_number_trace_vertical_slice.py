#!/usr/bin/env python3
"""Validate the app-authored guided numeral-tracing draft without activating it."""
from __future__ import annotations

import json
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
SLICE = ROOT / "docs/curriculum/vertical_slices/world-2-section-07/g1-world2-number-symbols-1-2-001"
CANDIDATES = SLICE / "ACTIVITY_CANDIDATES_V0.1.json"
STAGES = SLICE / "STAGE_MAP_V0.1.json"
LESSON = SLICE / "LESSON_DESIGN_SPEC_V0.1_FA.md"
SCHEMA = ROOT / "contracts/activity.schema.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"

SOURCE_FILES = {
    "ActivityModels": ROOT / "android/app/src/main/java/com/mathadventure/app/core/learning/ActivityModels.kt",
    "ActivityRendererRegistry": ROOT / "android/app/src/main/java/com/mathadventure/app/core/learning/ActivityRendererRegistry.kt",
    "ActivityPromptRenderer": ROOT / "android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt",
    "ActivityPromptStructureValidator": ROOT / "android/app/src/main/java/com/mathadventure/app/data/content/ActivityPromptStructureValidator.kt",
    "ActivityAnswerOptionsValidator": ROOT / "android/app/src/main/java/com/mathadventure/app/data/content/ActivityAnswerOptionsValidator.kt",
    "ActivityContentValidator": ROOT / "android/app/src/main/java/com/mathadventure/app/data/content/ActivityContentValidator.kt",
    "NumberTraceEvaluator": ROOT / "android/app/src/main/java/com/mathadventure/app/core/learning/NumberTraceEvaluator.kt",
    "NumberWritingBoard": ROOT / "android/app/src/main/java/com/mathadventure/app/ui/NumberWritingBoard.kt",
    "PilotContentRepository": ROOT / "android/app/src/main/java/com/mathadventure/app/data/content/PilotContentRepository.kt",
    "PilotSessionViewModel": ROOT / "android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotSessionViewModel.kt",
    "ProgressPersistenceMappers": ROOT / "android/app/src/main/java/com/mathadventure/app/data/progress/ProgressPersistenceMappers.kt",
    "PilotProgressRepository": ROOT / "android/app/src/main/java/com/mathadventure/app/data/progress/PilotProgressRepository.kt",
    "MathAdventureDatabase": ROOT / "android/app/src/main/java/com/mathadventure/app/data/local/MathAdventureDatabase.kt",
}

RUNTIME_STAGE_KEYS = {
    "story": "story_context",
    "hands_on": "hands_on",
    "visual_model": "visual_representation",
    "math_symbol": "language_symbol",
    "guided_practice": "guided_practice",
    "transfer": "learning_transfer",
    "evidence": "learning_evidence",
}


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def main() -> None:
    candidates = load(CANDIDATES)
    stage_document = load(STAGES)
    activity_schema = load(SCHEMA)
    runtime_pack = load(PACK)
    lesson_text = LESSON.read_text(encoding="utf-8")
    activities = candidates.get("activities", [])

    if candidates.get("status") != "design_draft_not_for_production" or len(activities) != 7:
        fail("Section 7 must keep seven candidates in draft status")

    activity_validator = Draft202012Validator(activity_schema)
    for activity in activities:
        errors = sorted(activity_validator.iter_errors(activity), key=lambda error: list(error.path))
        if errors:
            fail(f"{activity.get('activityId')}: {errors[0].message}")

    trace_activities = [
        activity for activity in activities
        if activity.get("interaction", {}).get("type") == "trace_number"
    ]
    if len(trace_activities) != 2:
        fail("exactly two guided trace candidates are required")

    expected_candidates = {
        "g1-world2-number-symbols-1-2-001-a6": (1, "guided_practice"),
        "g1-world2-number-symbols-1-2-001-a7": (2, "learning_transfer"),
    }
    stage_map = {
        RUNTIME_STAGE_KEYS[stage["key"]]: stage
        for stage in stage_document.get("stages", [])
        if stage.get("key") in RUNTIME_STAGE_KEYS
    }

    for activity in trace_activities:
        activity_id = activity["activityId"]
        if activity_id not in expected_candidates:
            fail(f"unexpected tracing Activity: {activity_id}")
        numeral, expected_stage = expected_candidates[activity_id]
        interaction = activity["interaction"]
        prompt = interaction["promptData"]
        answer = activity["answerKey"]

        if activity.get("stageId") != expected_stage:
            fail(f"{activity_id}: incorrect canonical Stage")
        if interaction.get("responseMode") != "draw_trace":
            fail(f"{activity_id}: responseMode must be draw_trace")
        if prompt.get("number") != numeral or prompt.get("templateVersion") != "fa-grade1-v1":
            fail(f"{activity_id}: prompt must target the prototype template and numeral")
        if answer.get("evaluationType") != "number_trace" or answer.get("expected") != numeral:
            fail(f"{activity_id}: answer contract must be number_trace for the same numeral")
        if activity.get("skillIds") != ["MA-G1-NUM-001"]:
            fail(f"{activity_id}: guided tracing must only claim NUM-001")
        if "نوشتن آزاد" not in activity.get("feedback", {}).get("explanationFa", ""):
            fail(f"{activity_id}: evidence limitation disclaimer is missing")

        source_trace = activity.get("sourceTrace", {})
        if source_trace.get("sectionNumbers") != [7] or source_trace.get("printedPages") != [43, 49]:
            fail(f"{activity_id}: Source Trace must stay at Section 7 / pages 43..49")
        if source_trace.get("sourceType") != "original_product_content":
            fail(f"{activity_id}: guide path must be labelled app-authored original content")
        if activity_id not in stage_map.get(expected_stage, {}).get("activityIds", []):
            fail(f"{activity_id}: Stage Map link is missing")

    candidate_ids = [activity["activityId"] for activity in activities]
    stage_activity_ids = [
        activity_id
        for stage in stage_document.get("stages", [])
        for activity_id in stage.get("activityIds", [])
    ]
    if len(candidate_ids) != len(set(candidate_ids)):
        fail("Candidate Activity IDs must be unique")
    if len(stage_activity_ids) != len(set(stage_activity_ids)) or set(stage_activity_ids) != set(candidate_ids):
        fail("all seven candidates must be linked exactly once in the canonical Stage Map")

    runtime_ids = {
        activity["activityId"]
        for lesson in runtime_pack.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    if set(candidate_ids) & runtime_ids:
        fail("World 2 candidate activities must not be inserted into Runtime v0.37")
    if runtime_pack.get("contentReleaseId") != "world-1-0.37.0-draft-001":
        fail("the existing Runtime release ID changed")

    source_contents = {
        name: path.read_text(encoding="utf-8")
        for name, path in SOURCE_FILES.items()
    }
    required_tokens = {
        "ActivityModels": (
            "data class TraceNumber",
            "data class NumberTrace",
            "NumberTraceEvaluator.evaluate",
        ),
        "ActivityRendererRegistry": (
            'ActivityRendererDefinition("trace_number", setOf("draw_trace"), setOf("number_trace"))',
        ),
        "ActivityPromptRenderer": ("ActivityPrompt.TraceNumber", "NumberWritingBoard"),
        "ActivityPromptStructureValidator": ("ActivityPrompt.TraceNumber", "fa-grade1-v1"),
        "ActivityAnswerOptionsValidator": ("ActivityPrompt.TraceNumber", "ExpectedAnswer.NumberTrace"),
        "ActivityContentValidator": ('"trace_number"', '"number_trace"'),
        "NumberTraceEvaluator": ("MAX_STROKES", "MIN_COVERAGE", "NumberTraceDraftCodec"),
        "NumberWritingBoard": ("detectDragGestures", "بازگردانی", "پاک‌کردن", "بررسی مسیر"),
        "PilotContentRepository": ('"trace_number"', '"number_trace"'),
        "PilotSessionViewModel": ("submitNumberTrace", "DRAFT_TYPE_NUMBER_TRACE"),
        "ProgressPersistenceMappers": ('"number_trace"', "ActivityResponse.NumberTrace"),
        "PilotProgressRepository": ('"number_trace_state"', "INTERACTION_DRAFT_TYPES"),
    }
    for source_name, tokens in required_tokens.items():
        for token in tokens:
            if token not in source_contents[source_name]:
                fail(f"{source_name}: missing implementation token {token}")

    if not any(token in source_contents["MathAdventureDatabase"] for token in ("version = 5", "version=5")):
        fail("Room must remain v5; no database migration is expected")
    if "این قابلیت OCR یا تشخیص دست‌خط آزاد نیست" not in lesson_text:
        fail("lesson spec must explicitly reject a freehand handwriting-recognition claim")
    if "تأیید آموزگار" not in lesson_text:
        fail("educator review of the prototype paths must remain mandatory")

    print(
        "PASS: two typed guided-trace candidates are schema-valid, linked to Section 7, "
        "persisted through existing Room v5 paths, and isolated from Runtime v0.37."
    )


if __name__ == "__main__":
    main()
