#!/usr/bin/env python3
"""Validate the design-only CNT-002 transfer candidate and its stage-map link."""
from __future__ import annotations

import json
import sys
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
SCHEMA = ROOT / "contracts/activity.schema.json"
CANDIDATE = ROOT / "docs/curriculum/vertical_slices/g1-counting-001-cnt002-transfer-001/ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = ROOT / "docs/curriculum/vertical_slices/g1-counting-001/STAGE_MAP_V0.3.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SKILL = "MA-G1-CNT-002"
ACTIVITY_ID = "g1-counting-001-cnt002-transfer-a1"
EXISTING_TRANSFER_ID = "g1-counting-001-a5"


def fail(message: str) -> None:
    raise SystemExit(f"FAIL: {message}")


def main() -> int:
    schema = json.loads(SCHEMA.read_text(encoding="utf-8"))
    candidate = json.loads(CANDIDATE.read_text(encoding="utf-8"))
    stage_map = json.loads(STAGE_MAP.read_text(encoding="utf-8"))
    pack = json.loads(PACK.read_text(encoding="utf-8"))

    if candidate.get("status") != "design_draft_not_for_production":
        fail("candidate must remain design_draft_not_for_production")
    if candidate.get("lessonId") != "g1-counting-001":
        fail("candidate lessonId mismatch")
    activities = candidate.get("activities", [])
    if len(activities) != 1:
        fail("expected exactly one CNT-002 transfer Activity")

    activity = activities[0]
    errors = sorted(Draft202012Validator(schema).iter_errors(activity), key=lambda e: list(e.path))
    if errors:
        first = errors[0]
        fail(f"Activity schema: {'/'.join(map(str, first.path))}: {first.message}")

    if activity.get("activityId") != ACTIVITY_ID:
        fail("candidate Activity ID mismatch")
    if activity.get("skillIds") != [SKILL]:
        fail("candidate must provide independent evidence only for CNT-002")
    if activity.get("stageId") != "learning_transfer":
        fail("candidate must be assigned to learning_transfer")
    interaction = activity.get("interaction", {})
    prompt = interaction.get("promptData", {})
    if interaction.get("type") != "count_objects" or interaction.get("responseMode") != "tap_select":
        fail("candidate must use count_objects with numeric tap_select response")
    if prompt.get("questionMode") != "count_total" or prompt.get("objectCount") != 4:
        fail("candidate must ask for the total of a fresh four-object set")
    if prompt.get("answerOptions") != [3, 4, 5]:
        fail("candidate answer options must be the grounded near-count choices 3, 4, 5")
    if activity.get("answerKey") != {
        "evaluationType": "numeric_value",
        "expected": 4,
        "acceptedAlternatives": [],
    }:
        fail("candidate must store numeric total 4, not object-touch IDs")

    active_ids = {
        item.get("activityId")
        for lesson in pack.get("lessons", [])
        for item in lesson.get("activities", [])
    }
    if ACTIVITY_ID in active_ids:
        fail("design-only candidate must not be added to the active Pilot Pack")

    stages = {stage.get("key"): stage for stage in stage_map.get("stages", [])}
    transfer = stages.get("transfer", {})
    expected_ids = [EXISTING_TRANSFER_ID, ACTIVITY_ID]
    if transfer.get("activityIds") != expected_ids:
        fail("Stage 6 order must keep CNT-001 activity and CNT-002 candidate distinct")
    plan = transfer.get("interaction", {})
    if (
        plan.get("mode") != "sequential_independent_data_tasks"
        or plan.get("sequence") != expected_ids
        or plan.get("eachRequiresSeparateAttempt") is not True
    ):
        fail("Stage 6 must create two independent Attempts in explicit Activity order")
    roles = {role.get("activityId"): role.get("skillIds") for role in transfer.get("activityRoles", [])}
    if roles.get(EXISTING_TRANSFER_ID) != ["MA-G1-CNT-001"] or roles.get(ACTIVITY_ID) != [SKILL]:
        fail("Stage 6 Activity roles must separate CNT-001 and CNT-002")
    evidence = stages.get("evidence", {})
    plan_rows = evidence.get("independentEvidencePlan", [])
    if not any(
        row.get("sourceStage") == 6
        and row.get("skillId") == SKILL
        and row.get("type") == "select_total_after_count"
        and row.get("context") == "four_token_default_grid_layout"
        for row in plan_rows
    ):
        fail("Stage 7 evidence plan is missing the new CNT-002 transfer record")

    print("PASS: CNT-002 transfer candidate matches the Activity schema, remains outside the active Pack, and is linked to Stage 6 as a separate Attempt.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
