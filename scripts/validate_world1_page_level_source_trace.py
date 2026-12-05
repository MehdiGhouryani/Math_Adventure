#!/usr/bin/env python3
"""Validate the World 1 page locator and Section 5 source/sequence boundaries."""
from __future__ import annotations

import csv
import json
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
TRACE = ROOT / "docs/curriculum/production/data/WORLD_1_PRINTED_PAGE_SKILL_TRACE_V0.1.csv"
ACTIVITY_TRACE = ROOT / "docs/curriculum/production/data/GRADE1_ACTIVITY_SOURCE_TRACE_REVIEW_V0.1.csv"
ACTIVITY_SCHEMA = ROOT / "contracts/activity.schema.json"
STAGE_SCHEMA = ROOT / "contracts/lesson-stage-map.schema.json"
SUB_CANDIDATES = ROOT / "docs/curriculum/vertical_slices/world-1-section-05/g1-combine-remove-sub-001/ACTIVITY_CANDIDATES_V0.1.json"
STAGE_MAP = ROOT / "docs/curriculum/vertical_slices/world-1-section-05/g1-combine-remove-sub-001/STAGE_MAP_PROPOSAL_V0.1.json"
COMPARE_CANDIDATES = ROOT / "docs/curriculum/vertical_slices/world-1-section-02/g1-compare-sets-001/ACTIVITY_CANDIDATES_V0.1.json"
COMPARE_STAGE_MAP = ROOT / "docs/curriculum/vertical_slices/world-1-section-02/g1-compare-sets-001/STAGE_MAP_PROPOSAL_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def fail(message: str) -> None:
    raise SystemExit(f"FAIL: {message}")


def main() -> int:
    with TRACE.open(encoding="utf-8-sig", newline="") as stream:
        rows = list(csv.DictReader(stream))
    if len(rows) != 35:
        fail(f"expected 35 page rows, got {len(rows)}")
    if [int(row["printed_page"]) for row in rows] != list(range(1, 36)):
        fail("printed pages must cover 1..35 in order")
    for row in rows:
        printed = int(row["printed_page"])
        if int(row["physical_pdf_page"]) != printed + 7:
            fail(f"physical-page locator mismatch at printed page {printed}")
        if int(row["section_no"]) != (printed - 1) // 7 + 1:
            fail(f"section membership mismatch at printed page {printed}")
        if row.get("review_state") != "visually_reviewed_source_observation_not_activity_approval":
            fail(f"printed page {printed} lacks the explicit non-approval review state")

    activity_schema = load(ACTIVITY_SCHEMA)
    stage_schema = load(STAGE_SCHEMA)
    candidate_set = load(SUB_CANDIDATES)
    stage_map = load(STAGE_MAP)
    pack = load(PACK)

    if candidate_set.get("status") != "design_draft_not_for_production":
        fail("SUB-001 candidate set must remain Draft-only")
    if len(candidate_set.get("activities", [])) != 3:
        fail("expected foundation, guided practice and transfer candidates")
    for activity in candidate_set["activities"]:
        errors = sorted(Draft202012Validator(activity_schema).iter_errors(activity), key=lambda e: list(e.path))
        if errors:
            e = errors[0]
            fail(f"{activity.get('activityId')} Activity schema: {'/'.join(map(str,e.path))}: {e.message}")
        if activity.get("skillIds") != ["MA-G1-SUB-001"]:
            fail(f"{activity.get('activityId')} must only trace SUB-001")
        trace = activity.get("sourceTrace", {})
        source_note = trace.get("note", "")
        if trace.get("printedPages") != [31] or not ("از نماد تفریق استفاده نمی‌شود" in source_note or "بدون نماد تفریق" in source_note):
            fail(f"{activity.get('activityId')} must use the page-31 no-minus-symbol source note")
        instruction = activity.get("instruction", {}).get("textFa", "")
        if any(symbol in instruction for symbol in ("−", "-")):
            fail(f"{activity.get('activityId')} instruction contains formal subtraction notation")

    errors = sorted(Draft202012Validator(stage_schema).iter_errors(stage_map), key=lambda e: list(e.path))
    if errors:
        e = errors[0]
        fail(f"Section 5 StageMap schema: {'/'.join(map(str,e.path))}: {e.message}")
    expected_runtime_ids = {"story":"story_context","hands_on":"hands_on","visual_model":"visual_representation","math_symbol":"language_symbol","guided_practice":"guided_practice","transfer":"learning_transfer","evidence":"learning_evidence"}
    expected_stage_order = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
    if [stage["key"] for stage in stage_map["stages"]] != expected_stage_order:
        fail("StageMap must retain the canonical seven-stage order")
    for stage in stage_map["stages"]:
        if stage.get("runtimeStageId") != expected_runtime_ids[stage["key"]]:
            fail(f"{stage['key']} lost its stable runtimeStageId")
    stage4 = next((s for s in stage_map["stages"] if s.get("key") == "math_symbol"), None)
    if stage4 is None or stage4.get("activityIds") != []:
        fail("Section 5 Stage 4 must defer formal operation-symbol assessment")
    if "بدون نماد رسمی" not in stage4.get("titleFa", ""):
        fail("Stage 4 title must declare the no-formal-symbol boundary")
    stage_ids = [a for s in stage_map["stages"] for a in s.get("activityIds", [])]
    if "g1-combine-remove-001-a8" in stage_ids:
        fail("legacy symbol-choice Activity a8 must not enter the proposed next-release StageMap")

    lessons = pack.get("lessons", [])
    count = sum(len(l.get("activities", [])) for l in lessons)
    if len(lessons) != 7 or count != 41:
        fail(f"active Pack changed: lessons={len(lessons)}, activities={count}")
    active_ids = {a.get("activityId") for l in lessons for a in l.get("activities", [])}
    with ACTIVITY_TRACE.open(encoding="utf-8-sig", newline="") as stream:
        activity_rows = list(csv.DictReader(stream))
    if len(activity_rows) != 41:
        fail(f"activity trace must contain 41 rows, got {len(activity_rows)}")
    trace_ids = [row["activity_id"] for row in activity_rows]
    if len(trace_ids) != len(set(trace_ids)) or set(trace_ids) != active_ids:
        fail("activity trace IDs must exactly match all 41 active Pack activities")
    if any(row["decision_state"] != "review_required_not_approved" for row in activity_rows):
        fail("activity source trace must remain a review snapshot, not an approval")
    for row in activity_rows:
        candidate_pages = [int(value) for value in row["candidate_pages"].split(";") if value]
        if not candidate_pages or any(page < 1 or page > 35 for page in candidate_pages):
            fail(f"{row['activity_id']} has a candidate page outside the visually reviewed range")
    if "g1-combine-remove-001-a8" not in active_ids:
        fail("legacy a8 must remain preserved in the active Pack")
    compare_candidates = load(COMPARE_CANDIDATES)
    compare_map = load(COMPARE_STAGE_MAP)
    if compare_candidates.get("status") != "design_draft_not_for_production" or compare_candidates.get("lessonId") != "g1-compare-sets-001":
        fail("Section 2 equality-pairing candidate must remain Draft-only for the compare lesson")
    if len(compare_candidates.get("activities", [])) != 1:
        fail("Section 2 equality candidate set must contain one candidate")
    compare_candidate = compare_candidates["activities"][0]
    errors = sorted(Draft202012Validator(activity_schema).iter_errors(compare_candidate), key=lambda e: list(e.path))
    if errors:
        e = errors[0]
        fail(f"Section 2 equality candidate schema: {'/'.join(map(str,e.path))}: {e.message}")
    if compare_candidate.get("skillIds") != ["MA-G1-CNT-005"]:
        fail("Section 2 candidate must measure CNT-005 only")
    if compare_candidate.get("interaction", {}).get("type") != "compare_sets":
        fail("Section 2 candidate must use compare_sets interaction")
    compare_prompt = compare_candidate["interaction"]["promptData"]
    if compare_prompt.get("leftCount") != compare_prompt.get("rightCount") or compare_candidate.get("answerKey", {}).get("expected") != "equal":
        fail("Section 2 candidate must ask for equality of equal-sized sets")
    if compare_candidate.get("sourceTrace", {}).get("printedPages") != [9]:
        fail("Section 2 candidate must trace to printed page 9")
    candidate_text = json.dumps(compare_candidate, ensure_ascii=False)
    if any(symbol in candidate_text for symbol in ("=", "≠")):
        fail("Section 2 candidate must not show or assess formal equality symbols")
    errors = sorted(Draft202012Validator(stage_schema).iter_errors(compare_map), key=lambda e: list(e.path))
    if errors:
        e = errors[0]
        fail(f"Section 2 comparison StageMap schema: {'/'.join(map(str,e.path))}: {e.message}")
    stage4_compare = next((s for s in compare_map.get("stages", []) if s.get("key") == "math_symbol"), None)
    if stage4_compare is None or stage4_compare.get("activityIds") != [compare_candidate.get("activityId")]:
        fail("Section 2 Stage 4 must link the pairing candidate, not the legacy symbol Activity")
    if "بدون نماد رسمی" not in stage4_compare.get("titleFa", ""):
        fail("Section 2 Stage 4 must explicitly defer formal symbol instruction")
    if stage4_compare.get("skillIds") != ["MA-G1-CNT-005"]:
        fail("Section 2 Stage 4 must link CNT-005 only")
    stage4_text = json.dumps(stage4_compare, ensure_ascii=False)
    if any(symbol in stage4_text for symbol in ("=", "≠")):
        fail("Section 2 Stage 4 must not display or assess formal equality symbols")
    compare_candidate_id = compare_candidate["activityId"]
    if compare_candidate_id in active_ids or "g1-compare-sets-001-a2" not in active_ids:
        fail("Section 2 replacement must remain outside the active Pack while legacy a2 is preserved")

    print("PASS: 35 page rows, 41 activity trace rows, stable seven-stage runtime IDs, SUB-001 page-31 boundary, Stage 4 defers formal symbols, active Pack unchanged (7/41).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
