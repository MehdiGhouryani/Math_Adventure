#!/usr/bin/env python3
"""Validate World 1 printed-page traces and source/sequence boundaries."""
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
SECTION5_GEOMETRY_CANDIDATES = ROOT / "docs/curriculum/vertical_slices/world-1-section-05/g1-combine-remove-sub-001/GEOMETRY_FEATURE_CANDIDATES_V0.1.json"
SECTION5_PATTERN_UNIT_CANDIDATES = ROOT / "docs/curriculum/vertical_slices/world-1-section-05/g1-combine-remove-sub-001/PATTERN_REPEAT_UNIT_CANDIDATES_V0.1.json"
SECTION5_TALLY_SUM_CANDIDATES = ROOT / "docs/curriculum/vertical_slices/world-1-section-05/g1-combine-remove-sub-001/TALLY_SUM_CANDIDATES_V0.1.json"
STORY_CANDIDATE = ROOT / "docs/curriculum/vertical_slices/world-1-section-05/g1-combine-remove-sub-001/STORY_MANIPULATION_CANDIDATE_V0.1.json"
STAGE_MAP = ROOT / "docs/curriculum/vertical_slices/world-1-section-05/g1-combine-remove-sub-001/STAGE_MAP_PROPOSAL_V0.1.json"
SECTION3_STAGE_MAP = ROOT / "docs/curriculum/vertical_slices/world-1-section-03/g1-number-build-001/STAGE_MAP_PROPOSAL_V0.1.json"
SECTION3_README = ROOT / "docs/curriculum/vertical_slices/world-1-section-03/g1-number-build-001/README.md"
SECTION3_CANDIDATES = ROOT / "docs/curriculum/vertical_slices/world-1-section-03/g1-number-build-001/ACTIVITY_CANDIDATES_V0.1.json"
SECTION4_CANDIDATES = ROOT / "docs/curriculum/vertical_slices/world-1-section-04/g1-shapes-data-001/ACTIVITY_CANDIDATES_V0.1.json"
SECTION4_STAGE_MAP = ROOT / "docs/curriculum/vertical_slices/world-1-section-04/g1-shapes-data-001/STAGE_MAP_PROPOSAL_V0.1.json"
COMPARE_CANDIDATES = ROOT / "docs/curriculum/vertical_slices/world-1-section-02/g1-compare-sets-001/ACTIVITY_CANDIDATES_V0.1.json"
COMPARE_STAGE_MAP = ROOT / "docs/curriculum/vertical_slices/world-1-section-02/g1-compare-sets-001/STAGE_MAP_PROPOSAL_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
PATTERN_CANDIDATES = ROOT / "docs/curriculum/vertical_slices/world-1-section-01/g1-pattern-build-001/ACTIVITY_CANDIDATES_V0.1.json"
PATTERN_STAGE_MAP = ROOT / "docs/curriculum/vertical_slices/world-1-section-01/g1-pattern-build-001/STAGE_MAP_PROPOSAL_V0.1.json"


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
    # Section 3: preserve the old Pack while isolating symbol review and using child-friendly rods in the next Release.
    section3_map = load(SECTION3_STAGE_MAP)
    if section3_map.get("status") != "design_draft_not_for_production" or section3_map.get("lessonId") != "g1-number-build-001":
        fail("Section 3 number-build StageMap must remain Draft-only for the correct lesson")
    errors = sorted(Draft202012Validator(stage_schema).iter_errors(section3_map), key=lambda e: list(e.path))
    if errors:
        e = errors[0]
        fail(f"Section 3 number-build StageMap schema: {'/'.join(map(str,e.path))}: {e.message}")
    if section3_map.get("source", {}).get("sectionNumbers") != [3, 4] or section3_map.get("source", {}).get("printedPages") != [15, 23]:
        fail("Section 3 StageMap must retain Section 3 core pages and the Section 4 page-23 optional cross-reference")
    if section3_map.get("source", {}).get("bookCode") != "105" or section3_map.get("source", {}).get("printEdition") != 16:
        fail("Section 3 number-build StageMap must retain C105 print edition 16")
    grouping = section3_map.get("skillGrouping", {})
    if grouping.get("primarySkillIds") != ["MA-G1-NUM-007"]:
        fail("Section 3 core path must focus on NUM-007; NUM-003 is optional review")
    if grouping.get("supportingSkillIds") != ["MA-G1-TOOL-001"]:
        fail("Section 3 finger/tool representation must remain supporting evidence")
    expected_independent = ["MA-G1-NUM-003", "MA-G1-GEO-002", "MA-G1-GEO-003", "MA-G1-TOOL-002", "MA-G1-DAT-002"]
    if grouping.get("independentReviewSkillIds") != expected_independent:
        fail("Section 3 independent review Skills must include NUM-003, geometry and DAT-002 without widening the core path")

    section3_candidates = load(SECTION3_CANDIDATES)
    if section3_candidates.get("status") != "design_draft_not_for_production" or section3_candidates.get("lessonId") != "g1-number-build-001":
        fail("Section 3 rods Candidate must remain Draft-only for number-build")
    if len(section3_candidates.get("activities", [])) != 1:
        fail("Section 3 must contain exactly one independent rods Candidate")
    rods_candidate = section3_candidates["activities"][0]
    errors = sorted(Draft202012Validator(activity_schema).iter_errors(rods_candidate), key=lambda e: list(e.path))
    if errors:
        e = errors[0]
        fail(f"Section 3 rods Candidate schema: {'/'.join(map(str,e.path))}: {e.message}")
    if rods_candidate.get("activityId") != "g1-number-build-001-a5-rods-review-a1":
        fail("Section 3 rods Candidate Activity ID changed")
    if rods_candidate.get("stageId") != "visual_representation" or rods_candidate.get("skillIds") != ["MA-G1-GEO-002"]:
        fail("Section 3 rods Candidate must measure GEO-002 only in visual_representation")
    rods_prompt = rods_candidate.get("interaction", {}).get("promptData", {})
    if rods_candidate.get("interaction", {}).get("type") != "shape_question" or rods_prompt.get("shapeId") != "triangle" or rods_prompt.get("questionMode") != "rods":
        fail("Section 3 rods Candidate must use the dedicated child-friendly rods interaction")
    if rods_candidate.get("answerKey", {}).get("expected") != "3" or "3" not in rods_prompt.get("answerOptions", []):
        fail("Section 3 rods Candidate must count the three straight rods of its triangle")
    rods_trace = rods_candidate.get("sourceTrace", {})
    if rods_trace.get("sectionNumbers") != [3, 4] or rods_trace.get("printedPages") != [18, 23] or rods_trace.get("bookCode") != "105" or rods_trace.get("printEdition") != 16:
        fail("Section 3 rods Candidate must reference C105 pages 18 and 23 as a cross-section concept trace")
    if rods_trace.get("sourceType") != "original_product_content" or "هم‌راستاسازی مفهومی" not in rods_trace.get("note", ""):
        fail("Section 3 rods Candidate must remain identified as original product content and conceptual alignment")
    child_copy = " ".join([
        rods_candidate.get("objective", ""),
        rods_candidate.get("instruction", {}).get("textFa", ""),
        " ".join(h.get("textFa", "") for h in rods_candidate.get("hints", [])),
        " ".join(rods_candidate.get("feedback", {}).values()),
    ])
    if "ضلع" in child_copy or "رأس" in child_copy:
        fail("Section 3 rods Candidate child-facing copy must avoid the formal terms deferred by the page-23 teacher note")
    if rods_candidate.get("activityId") in active_ids:
        fail("Section 3 new rods Candidate must remain outside the active Pilot Pack")

    section3_deck = section3_map.get("independentReviewDeck", {})
    if section3_deck.get("requiredForLessonCompletion") is not False or section3_deck.get("countsAsTransferEvidence") is not False:
        fail("Section 3 review deck must remain optional and excluded from NUM-007 transfer evidence")
    expected_section3_review = {
        "g1-number-build-001-a1": ["MA-G1-NUM-003"],
        "g1-number-build-001-a4": ["MA-G1-GEO-003", "MA-G1-TOOL-002"],
        rods_candidate["activityId"]: ["MA-G1-GEO-002"],
        "g1-number-build-001-a6": ["MA-G1-DAT-002"],
    }
    found_section3_review = {}
    for card in section3_deck.get("cards", []):
        ids = card.get("activityIds", [])
        if len(ids) == 1:
            found_section3_review[ids[0]] = (
                card.get("skillIds", []),
                card.get("isOptional"),
                card.get("countsAsSkillEvidence"),
            )
    for activity_id, skills in expected_section3_review.items():
        if found_section3_review.get(activity_id) != (skills, True, True):
            fail(f"Section 3 optional review card {activity_id} must retain its independent Skill and evidence status")

    expected_section3_stages = {
        "hands_on": ["g1-number-build-001-a2"],
        "math_symbol": [],
        "guided_practice": ["g1-number-build-001-a3"],
        "transfer": ["g1-number-build-001-a7"],
    }
    for key, expected_ids in expected_section3_stages.items():
        current_stage = next((item for item in section3_map["stages"] if item.get("key") == key), None)
        if current_stage is None or current_stage.get("activityIds", []) != expected_ids:
            fail(f"Section 3 number-build StageMap Activity order changed at {key}")
        role_ids = [role.get("activityId") for role in current_stage.get("activityRoles", [])]
        if role_ids != expected_ids:
            fail(f"Section 3 number-build Activity roles changed at {key}")
    math_symbol_stage = next(item for item in section3_map["stages"] if item.get("key") == "math_symbol")
    if math_symbol_stage.get("skillIds") != [] or math_symbol_stage.get("interaction", {}).get("mode") != "visual_demonstration_no_attempt":
        fail("Section 3 symbol stage must be a non-assessed introduction while NUM-003 remains optional review")
    evidence_stage = next(item for item in section3_map["stages"] if item.get("key") == "evidence")
    if set(evidence_stage.get("skillIds", [])) != {"MA-G1-NUM-007", "MA-G1-TOOL-001"}:
        fail("Section 3 core evidence summary must include only NUM-007 and its TOOL-001 support")

    number_lesson = next((lesson for lesson in lessons if lesson.get("lessonId") == "g1-number-build-001"), None)
    if number_lesson is None:
        fail("active Pack must retain the Section 3 number-build lesson")
    legacy_a1 = next((activity for activity in number_lesson.get("activities", []) if activity.get("activityId") == "g1-number-build-001-a1"), None)
    legacy_a5 = next((activity for activity in number_lesson.get("activities", []) if activity.get("activityId") == "g1-number-build-001-a5"), None)
    if legacy_a1 is None or legacy_a1.get("skillIds") != ["MA-G1-NUM-003"] or legacy_a1.get("interaction", {}).get("promptData", {}).get("questionMode") != "symbol_match":
        fail("legacy active a1 must remain unchanged in v0.37 while its next-Release role becomes optional")
    if legacy_a5 is None or legacy_a5.get("skillIds") != ["MA-G1-GEO-002"] or legacy_a5.get("interaction", {}).get("promptData", {}).get("questionMode") != "sides" or legacy_a5.get("sourceTrace", {}).get("printedPages") != [18, 20]:
        fail("legacy active a5 must remain unchanged in v0.37 while a new rods Candidate is authored")
    data_grid_a6 = next((activity for activity in number_lesson.get("activities", []) if activity.get("activityId") == "g1-number-build-001-a6"), None)
    if data_grid_a6 is None:
        fail("active Pack must retain Section 3 DataGrid Activity a6")
    if data_grid_a6.get("interaction", {}).get("type") != "data_grid" or data_grid_a6.get("skillIds") != ["MA-G1-DAT-002"]:
        fail("Section 3 a6 must remain the DAT-002 DataGrid activity, not category sorting")
    if data_grid_a6.get("instruction", {}).get("textFa") != "در ردیف دانه‌ها چند خانه رنگی است؟":
        fail("Section 3 a6 instruction must match its actual seeds-row DataGrid interaction")
    if data_grid_a6.get("answerKey", {}).get("expected") != 3:
        fail("Section 3 a6 DataGrid answer must remain three colored cells")
    if data_grid_a6.get("sourceTrace", {}).get("sectionNumbers") != [3] or data_grid_a6.get("sourceTrace", {}).get("printedPages") != [19, 21]:
        fail("Section 3 a6 must retain its current original-product source trace to pages 19 and 21")
    section3_readme = SECTION3_README.read_text(encoding="utf-8")
    if "a6 دسته‌بندی برگ/پرنده/ابزار" in section3_readme:
        fail("Section 3 README must not describe a6 as category sorting / DAT-001")

    # Section 4: keep finger representation as optional, separate TOOL-001 evidence.
    section4_candidates = load(SECTION4_CANDIDATES)
    section4_map = load(SECTION4_STAGE_MAP)
    if section4_candidates.get("status") != "design_draft_not_for_production" or section4_candidates.get("lessonId") != "g1-shapes-data-001":
        fail("Section 4 finger-representation Candidate must remain Draft-only for the shapes/data lesson")
    if len(section4_candidates.get("activities", [])) != 1:
        fail("Section 4 must contain one independent finger-representation Candidate")
    finger_candidate = section4_candidates["activities"][0]
    errors = sorted(Draft202012Validator(activity_schema).iter_errors(finger_candidate), key=lambda e: list(e.path))
    if errors:
        e = errors[0]
        fail(f"Section 4 finger Candidate schema: {'/'.join(map(str,e.path))}: {e.message}")
    if finger_candidate.get("activityId") != "g1-shapes-data-001-tool-finger-a1":
        fail("Section 4 finger Candidate Activity ID changed")
    if finger_candidate.get("stageId") != "visual_representation" or finger_candidate.get("skillIds") != ["MA-G1-TOOL-001"]:
        fail("Section 4 finger Candidate must measure TOOL-001 only and originate in visual_representation")
    finger_prompt = finger_candidate.get("interaction", {}).get("promptData", {})
    if finger_candidate.get("interaction", {}).get("type") != "count_objects" or finger_prompt.get("layoutVariant") != "finger-model" or finger_prompt.get("objectCount") != 3:
        fail("Section 4 finger Candidate must use the existing three-finger model interaction")
    if finger_candidate.get("answerKey", {}).get("expected") != 3 or 3 not in finger_prompt.get("answerOptions", []):
        fail("Section 4 finger Candidate must correctly identify three open fingers")
    finger_trace = finger_candidate.get("sourceTrace", {})
    if finger_trace.get("sectionNumbers") != [4] or finger_trace.get("printedPages") != [25] or finger_trace.get("bookCode") != "105" or finger_trace.get("printEdition") != 16:
        fail("Section 4 finger Candidate must trace conceptually to C105 printed page 25")
    if finger_trace.get("sourceType") != "original_product_content" or "تألیف مستقل" not in finger_trace.get("note", ""):
        fail("Section 4 finger Candidate must remain identified as original product content")
    if finger_candidate.get("activityId") in active_ids:
        fail("Section 4 finger Candidate must remain outside the active Pilot Pack")

    errors = sorted(Draft202012Validator(stage_schema).iter_errors(section4_map), key=lambda e: list(e.path))
    if errors:
        e = errors[0]
        fail(f"Section 4 shapes/data StageMap schema: {'/'.join(map(str,e.path))}: {e.message}")
    if section4_map.get("status") != "design_draft_not_for_production" or section4_map.get("lessonId") != "g1-shapes-data-001":
        fail("Section 4 shapes/data StageMap must remain Draft-only for the correct lesson")
    grouping = section4_map.get("skillGrouping", {})
    if grouping.get("independentReviewSkillIds") != ["MA-G1-TOOL-001"]:
        fail("Section 4 must keep TOOL-001 as an independent optional-review Skill")
    if set(section4_map.get("skillIds", [])) != {
        "MA-G1-GEO-001","MA-G1-GEO-002","MA-G1-GEO-003",
        "MA-G1-DAT-001","MA-G1-DAT-002","MA-G1-TOOL-001","MA-G1-TOOL-002"
    }:
        fail("Section 4 StageMap must preserve the official seven-skill scope including TOOL-001")
    deck = section4_map.get("independentReviewDeck", {})
    if deck.get("requiredForLessonCompletion") is not False or deck.get("countsAsTransferEvidence") is not False:
        fail("Section 4 review deck must remain optional and excluded from transfer evidence")
    cards = deck.get("cards", [])
    finger_cards = [card for card in cards if card.get("activityIds") == [finger_candidate["activityId"]]]
    category_cards = [card for card in cards if card.get("activityIds") == ["g1-shapes-data-001-a6"]]
    if len(finger_cards) != 1 or len(category_cards) != 1:
        fail("Section 4 review deck must contain separate finger and category-sort cards")
    finger_card = finger_cards[0]
    if finger_card.get("skillIds") != ["MA-G1-TOOL-001"] or finger_card.get("countsAsSkillEvidence") is not True or finger_card.get("isOptional") is not True:
        fail("Section 4 finger review card must optionally produce only TOOL-001 evidence")
    if finger_card.get("sourceRuntimeStageId") != "visual_representation":
        fail("Section 4 finger review card must retain its visual-representation origin")
    core_skills = {"MA-G1-GEO-001","MA-G1-GEO-002","MA-G1-GEO-003","MA-G1-DAT-001","MA-G1-DAT-002","MA-G1-TOOL-002"}
    if not core_skills.issubset(set(finger_card.get("notEvidenceForSkillIds", []))) or "MA-G1-TOOL-001" in finger_card.get("notEvidenceForSkillIds", []):
        fail("Section 4 finger card must isolate TOOL-001 from all core geometry/data evidence")
    if category_cards[0].get("countsAsSkillEvidence") is not False or category_cards[0].get("evidencePolicy") != "practice_only_no_skill_evidence" or "MA-G1-DAT-001" not in category_cards[0].get("notEvidenceForSkillIds", []):
        fail("Section 4 category-sort a6 must remain optional practice-only, not DAT-001 evidence")
    section4_release = section4_map.get("releaseIntegration", {})
    if section4_release.get("target") != "post-0.38-release-proposal" or section4_release.get("preserveEarlierReleases") is not True or section4_release.get("migrateAttemptsOrDrafts") is not False or section4_release.get("roomSchemaChange") is not False:
        fail("Section 4 StageMap must preserve earlier Releases and Room v5 without Progress migration")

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

    pattern_candidates = load(PATTERN_CANDIDATES)
    pattern_map = load(PATTERN_STAGE_MAP)
    if pattern_candidates.get("status") != "design_draft_not_for_production":
        fail("Section 1 pattern-construction Candidate must remain Draft-only")
    if pattern_candidates.get("lessonId") != "g1-pattern-001":
        fail("Section 1 pattern-construction Candidate lesson identity mismatch")
    if len(pattern_candidates.get("activities", [])) != 1:
        fail("expected one independent Section 1 pattern-construction Candidate")
    pattern_candidate = pattern_candidates["activities"][0]
    errors = sorted(Draft202012Validator(activity_schema).iter_errors(pattern_candidate), key=lambda e: list(e.path))
    if errors:
        e = errors[0]
        fail(f"Section 1 pattern Candidate schema: {'/'.join(map(str,e.path))}: {e.message}")
    if pattern_candidate.get("activityId") != "g1-pattern-build-foundation-a1":
        fail("Section 1 pattern-construction Activity ID changed")
    if pattern_candidate.get("skillIds") != ["MA-G1-PAT-001"] or pattern_candidate.get("stageId") != "hands_on":
        fail("Section 1 pattern-construction Candidate must only measure PAT-001 in hands_on")
    pattern_trace = pattern_candidate.get("sourceTrace", {})
    if pattern_trace.get("sectionNumbers") != [1] or pattern_trace.get("printedPages") != [4, 5]:
        fail("Section 1 pattern-construction Candidate must trace to printed pages 4 and 5")
    if pattern_trace.get("bookCode") != "105" or pattern_trace.get("printEdition") != 16 or pattern_trace.get("sourceType") != "original_product_content":
        fail("Section 1 pattern Candidate must retain C105 edition 16 and original-product authorship")
    pattern_prompt = pattern_candidate.get("interaction", {}).get("promptData", {})
    if pattern_candidate.get("interaction", {}).get("type") != "continue_pattern":
        fail("Section 1 pattern Candidate must use continue_pattern")
    if pattern_prompt.get("repeatingUnit") != ["leaf", "star"] or pattern_prompt.get("constructionLength") != 4:
        fail("Section 1 pattern Candidate must build two cycles of the authored two-shape unit")
    if pattern_prompt.get("answerOptions") is None or pattern_candidate.get("answerKey", {}).get("expected") != "leaf|star|leaf|star" or pattern_candidate["answerKey"]["expected"] not in pattern_prompt.get("answerOptions", []):
        fail("Section 1 pattern Candidate answer must match the complete ordered construction")
    tiles = pattern_prompt.get("constructionTiles", [])
    if tiles.count("leaf") < 2 or tiles.count("star") < 2 or "heart" not in tiles:
        fail("Section 1 pattern Candidate requires two copies of each unit member and one distinct distractor")
    if pattern_candidate["interaction"].get("responseMode") != "tap_select":
        fail("Section 1 ordered construction must keep the accessible tap response mode")
    if pattern_candidate.get("activityId") in active_ids:
        fail("Section 1 new pattern Candidate must remain outside the active Pilot Pack")

    errors = sorted(Draft202012Validator(stage_schema).iter_errors(pattern_map), key=lambda e: list(e.path))
    if errors:
        e = errors[0]
        fail(f"Section 1 pattern StageMap schema: {'/'.join(map(str,e.path))}: {e.message}")
    if pattern_map.get("status") != "design_draft_not_for_production" or pattern_map.get("lessonId") != "g1-pattern-001":
        fail("Section 1 pattern StageMap must remain a Draft for g1-pattern-001")
    if pattern_map.get("source", {}).get("printedPages") != [4, 5] or pattern_map.get("source", {}).get("sectionNumbers") != [1]:
        fail("Section 1 pattern StageMap must trace the reviewed pattern pages 4 and 5")
    pattern_stage_order = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
    if [s.get("key") for s in pattern_map.get("stages", [])] != pattern_stage_order:
        fail("Section 1 pattern StageMap must preserve the seven canonical stages")
    expected_pattern_stage_ids = {
        "story": [],
        "hands_on": ["g1-pattern-build-foundation-a1"],
        "visual_model": ["g1-pattern-001-a3"],
        "math_symbol": ["g1-pattern-001-a4"],
        "guided_practice": ["g1-pattern-001-a5"],
        "transfer": ["g1-pattern-001-a1"],
        "evidence": [],
    }
    for stage_item in pattern_map["stages"]:
        key = stage_item["key"]
        if stage_item.get("activityIds", []) != expected_pattern_stage_ids[key]:
            fail(f"Section 1 pattern StageMap Activity sequence changed at {key}")
        role_ids = [r.get("activityId") for r in stage_item.get("activityRoles", [])]
        if role_ids != expected_pattern_stage_ids[key]:
            fail(f"Section 1 pattern StageMap Activity roles changed at {key}")
        if stage_item.get("activityIds") and any(r.get("skillIds") != ["MA-G1-PAT-001"] for r in stage_item.get("activityRoles", [])):
            fail(f"Section 1 pattern StageMap roles must only measure PAT-001 at {key}")
    integration = pattern_map.get("releaseIntegration", {})
    if integration.get("target") != "post-0.38-release-proposal" or integration.get("nextReleaseReplacesActivityId") != "g1-pattern-001-a2":
        fail("Section 1 pattern StageMap must preserve the legacy a2 until a later Release")
    if integration.get("preserveEarlierReleases") is not True or integration.get("migrateAttemptsOrDrafts") is not False or integration.get("roomSchemaChange") is not False:
        fail("Section 1 pattern StageMap must preserve old Release history without Progress migration or Room changes")
    if "g1-pattern-001-a2" not in active_ids:
        fail("legacy pattern Activity a2 must remain in the active Pack")

    story_candidate_set = load(STORY_CANDIDATE)
    if story_candidate_set.get("status") != "design_draft_not_for_production" or story_candidate_set.get("lessonId") != "g1-combine-remove-001":
        fail("Section 5 story-manipulation Candidate must remain Draft-only for the target lesson")
    if len(story_candidate_set.get("activities", [])) != 1:
        fail("expected one independent Section 5 story-manipulation Candidate")
    story_activity = story_candidate_set["activities"][0]
    errors = sorted(Draft202012Validator(activity_schema).iter_errors(story_activity), key=lambda e: list(e.path))
    if errors:
        e = errors[0]
        fail(f"Section 5 story-manipulation Candidate schema: {'/'.join(map(str,e.path))}: {e.message}")
    if story_activity.get("activityId") != "g1-combine-remove-story-manipulation-a1":
        fail("Section 5 story-manipulation Activity ID changed")
    if story_activity.get("stageId") != "hands_on" or story_activity.get("skillIds") != ["MA-G1-PRO-001"]:
        fail("Section 5 story-manipulation Candidate must only measure PRO-001 in hands_on")
    story_trace = story_activity.get("sourceTrace", {})
    if story_trace.get("sectionNumbers") != [5] or story_trace.get("printedPages") != [30] or story_trace.get("bookCode") != "105" or story_trace.get("printEdition") != 16:
        fail("Section 5 story-manipulation Candidate must trace to printed page 30 of C105 edition 16")
    if story_activity.get("interaction", {}).get("type") != "story_choice" or story_activity.get("answerKey", {}).get("expected") != "combine":
        fail("Section 5 story-manipulation Candidate must identify the combine story after its authored object movement")
    if story_activity.get("activityId") in active_ids:
        fail("Section 5 story-manipulation Candidate must remain outside the active Pilot Pack")

    candidate_ids = {a["activityId"] for a in candidate_set["activities"]}
    expected_sub_ids = {
        "g1-combine-remove-sub-foundation-a1",
        "g1-combine-remove-sub-guided-a2",
        "g1-combine-remove-sub-transfer-a3",
    }
    if candidate_ids != expected_sub_ids:
        fail("SUB-001 Candidate IDs must remain foundation / guided / near-transfer")
    for activity in candidate_set["activities"]:
        prompt = activity.get("interaction", {}).get("promptData", {})
        total = prompt.get("totalCount")
        removed = prompt.get("removedCount")
        expected_remaining = total - removed if isinstance(total, int) and isinstance(removed, int) else None
        answer = activity.get("answerKey", {}).get("expected")
        if expected_remaining is None or total < 1 or total > 5 or removed < 1 or removed > total or answer != expected_remaining:
            fail(f"{activity.get('activityId')}: answer must equal the remaining objects and stay within the source range up to five")
        if answer not in prompt.get("answerOptions", []):
            fail(f"{activity.get('activityId')}: correct remaining count must be an available answer option")
        if activity.get("interaction", {}).get("type") != "remove_objects" or activity.get("stageId") not in {"hands_on", "guided_practice", "learning_transfer"}:
            fail(f"{activity.get('activityId')}: expected remove_objects in foundation, guided practice or transfer")
        trace_note = activity.get("sourceTrace", {}).get("note", "")
        if "از نماد تفریق استفاده نمی‌شود" not in trace_note and "بدون نماد تفریق" not in trace_note:
            fail(f"{activity.get('activityId')}: page-31 source note must defer formal subtraction notation")

    expected_sub_stage = {
        "hands_on": ["g1-combine-remove-001-a3", "g1-combine-remove-story-manipulation-a1", "g1-combine-remove-sub-foundation-a1"],
        "visual_model": ["g1-combine-remove-001-a6"],
        "guided_practice": ["g1-combine-groups-001-a1", "g1-combine-remove-sub-guided-a2"],
        "transfer": ["g1-combine-remove-sub-transfer-a3"],
    }
    for key, expected_ids in expected_sub_stage.items():
        current_stage = next((item for item in stage_map["stages"] if item.get("key") == key), None)
        if current_stage is None or current_stage.get("activityIds", []) != expected_ids:
            fail(f"Section 5 StageMap has an unexpected Activity order at {key}")
        role_ids = [role.get("activityId") for role in current_stage.get("activityRoles", [])]
        if role_ids != expected_ids:
            fail(f"Section 5 StageMap activityRoles must map each Activity exactly once at {key}")
        role_skills = {skill for role in current_stage.get("activityRoles", []) for skill in role.get("skillIds", [])}
        if role_skills != set(current_stage.get("skillIds", [])):
            fail(f"Section 5 StageMap Skill IDs must equal Activity-role evidence at {key}")

    hands_on = next(item for item in stage_map["stages"] if item.get("key") == "hands_on")
    hands_interaction = hands_on.get("interaction", {})
    if hands_interaction.get("sequence") != expected_sub_stage["hands_on"] or hands_interaction.get("eachRequiresSeparateAttempt") is not True:
        fail("Section 5 hands_on sequence must preserve three ordered, independently attempted tasks")
    if set(hands_interaction.get("activityModes", {})) != set(expected_sub_stage["hands_on"]):
        fail("Section 5 hands_on activityModes must cover all three activities")
    guided = next(item for item in stage_map["stages"] if item.get("key") == "guided_practice")
    guided_interaction = guided.get("interaction", {})
    if guided_interaction.get("sequence") != expected_sub_stage["guided_practice"] or guided_interaction.get("eachRequiresSeparateAttempt") is not True:
        fail("Section 5 guided_practice must keep addition and subtraction as separate Attempts")
    if set(guided_interaction.get("activityModes", {})) != set(expected_sub_stage["guided_practice"]):
        fail("Section 5 guided_practice activityModes must cover both activities")
    if guided.get("skillIds") != ["MA-G1-ADD-001", "MA-G1-SUB-001"]:
        fail("Section 5 guided practice must keep ADD-001 and SUB-001 evidence separate")

    transfer = next(item for item in stage_map["stages"] if item.get("key") == "transfer")
    if transfer.get("skillIds") != ["MA-G1-SUB-001"] or transfer.get("interaction", {}).get("mode") != "single_skill_near_transfer":
        fail("Section 5 transfer must be a near-transfer task for SUB-001 only")
    if not any(role.get("activityId") == "g1-combine-remove-sub-transfer-a3" and role.get("skillIds") == ["MA-G1-SUB-001"] for role in transfer.get("interaction", {}).get("activityRoles", [])):
        fail("Section 5 transfer activity role must explicitly identify SUB-001")
    deck = stage_map.get("independentReviewDeck", {})
    if deck.get("requiredForLessonCompletion") is not False or deck.get("countsAsTransferEvidence") is not False:
        fail("Section 5 independent review cards must not be required or count as transfer")
    core_skills = {"MA-G1-PRO-001", "MA-G1-ADD-001", "MA-G1-SUB-001", "MA-G1-TOOL-001"}
    for card in deck.get("cards", []):
        if card.get("isOptional") is not True or not core_skills.issubset(set(card.get("notEvidenceForSkillIds", []))):
            fail(f"Section 5 review card {card.get('cardId')} must remain optional and excluded from core evidence")

    release = stage_map.get("releaseIntegration", {})
    if release.get("target") != "post-0.38-release-proposal" or release.get("preserveEarlierReleases") is not True or release.get("migrateAttemptsOrDrafts") is not False or release.get("roomSchemaChange") is not False:
        fail("Section 5 StageMap must preserve prior Release history, Progress and Room v5")
    if "g1-remove-objects-001-a1" not in active_ids:
        fail("legacy SUB-001 Activity must remain preserved in the active Pack")

    # Section 5 page 35: keep the original drawing/cutting task distinct from digital geometry-feature review.
    section5_geometry_candidates = load(SECTION5_GEOMETRY_CANDIDATES)
    if section5_geometry_candidates.get("status") != "design_draft_not_for_production" or section5_geometry_candidates.get("lessonId") != "g1-combine-remove-001":
        fail("Section 5 geometry feature Candidates must remain Draft-only for the correct lesson")
    if section5_geometry_candidates.get("scopeDecision") != "pending_curriculum_skill_scope_review" or section5_geometry_candidates.get("evidencePolicy") != "practice_only_no_skill_evidence_until_GEO-002_is_approved_for_section_5":
        fail("Section 5 GEO-002 Candidate scope/evidence must remain pending and practice-only")
    geometry_candidates = section5_geometry_candidates.get("activities", [])
    if len(geometry_candidates) != 2:
        fail("Section 5 page-35 geometry Candidate set must contain one edge and one corner task")
    expected_geometry = {
        "g1-combine-remove-geo-edges-review-a1": ("rectangle", "edges", "4"),
        "g1-combine-remove-geo-corners-review-a1": ("triangle", "corners", "3"),
    }
    for activity in geometry_candidates:
        errors = sorted(Draft202012Validator(activity_schema).iter_errors(activity), key=lambda e: list(e.path))
        if errors:
            e = errors[0]
            fail(f"{activity.get('activityId')} Section 5 geometry Activity schema: {'/'.join(map(str,e.path))}: {e.message}")
        activity_id = activity.get("activityId")
        expected = expected_geometry.get(activity_id)
        if expected is None:
            fail(f"unexpected Section 5 geometry Candidate ID: {activity_id}")
        prompt = activity.get("interaction", {}).get("promptData", {})
        if activity.get("skillIds") != ["MA-G1-GEO-002"]:
            fail(f"{activity_id} must retain GEO-002 as its proposed but unapproved Skill")
        if activity.get("interaction", {}).get("type") != "shape_question" or (prompt.get("shapeId"), prompt.get("questionMode"), activity.get("answerKey", {}).get("expected")) != expected:
            fail(f"{activity_id} shape/feature/answer must match the page-35 Candidate definition")
        trace = activity.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [5] or trace.get("printedPages") != [35] or trace.get("bookCode") != "105" or trace.get("printEdition") != 16:
            fail(f"{activity_id} must point to the visually reviewed C105 page 35")
        if trace.get("sourceType") != "original_product_content" or "جایگزین" not in trace.get("note", ""):
            fail(f"{activity_id} must disclose original digital adaptation rather than claim equivalence with scissors work")
        child_copy = " ".join([
            activity.get("objective", ""),
            activity.get("instruction", {}).get("textFa", ""),
            " ".join(h.get("textFa", "") for h in activity.get("hints", [])),
            " ".join(activity.get("feedback", {}).values()),
        ])
        if any(name in child_copy for name in ("مثلث", "مستطیل", "مربع", "دایره")):
            fail(f"{activity_id} must not ask the learner to identify/name a geometric shape")
        if activity_id in active_ids:
            fail(f"{activity_id} must remain outside the active Pilot Pack")

    geo2 = next((skill for skill in load(ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json").get("skills", []) if skill.get("skillId") == "MA-G1-GEO-002"), None)
    section5_curriculum = next((section for section in load(ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json").get("sections", []) if section.get("sectionNumber") == 5), None)
    if geo2 is None or 5 not in geo2.get("relatedSections", []):
        fail("GEO-002 must remain present in the Skill Graph and related to Section 5")
    if section5_curriculum is None or "MA-G1-GEO-002" in section5_curriculum.get("skillIds", []):
        fail("Section 5 GEO-002 remains a formal Curriculum Map scope decision, not an automatic Candidate insertion")
    section5_map = load(STAGE_MAP)
    geometry_ids = set(expected_geometry)
    section5_runtime_ids = {aid for stage in section5_map.get("stages", []) for aid in stage.get("activityIds", [])}
    review_ids = {aid for card in section5_map.get("independentReviewDeck", {}).get("cards", []) for aid in card.get("activityIds", [])}
    if geometry_ids & (section5_runtime_ids | review_ids):
        fail("Section 5 geometry feature Candidates must remain unlinked until Skill scope approval")
    if "g1-combine-remove-001-a5" not in active_ids:
        fail("legacy Section 5 point-grid triangle construction must remain preserved in the active Pack")

    # Section 5 page 30: two source groups are represented by one combined tally.
    section5_tally_sum_candidates = load(SECTION5_TALLY_SUM_CANDIDATES)
    if section5_tally_sum_candidates.get("status") != "design_draft_not_for_production" or section5_tally_sum_candidates.get("lessonId") != "g1-combine-remove-001":
        fail("Section 5 page-30 combined-tally Candidates must remain Draft-only for the correct lesson")
    if section5_tally_sum_candidates.get("scopeDecision") != "aligned_candidate_for_official_ADD-001_section_skill_needs_educator_review":
        fail("Section 5 page-30 Candidates require educator placement review")
    if len(section5_tally_sum_candidates.get("activities", [])) != 5:
        fail("Section 5 page-30 Candidate set must contain five two-group examples")
    expected_sums = {
        "g1-combine-remove-tally-sum-a1": (2, 3, 5),
        "g1-combine-remove-tally-sum-a2": (3, 2, 5),
        "g1-combine-remove-tally-sum-a3": (1, 2, 3),
        "g1-combine-remove-tally-sum-a4": (3, 2, 5),
        "g1-combine-remove-tally-sum-a5": (2, 2, 4),
    }
    for activity in section5_tally_sum_candidates["activities"]:
        errors = sorted(Draft202012Validator(activity_schema).iter_errors(activity), key=lambda e: list(e.path))
        if errors:
            e = errors[0]
            fail(f"{activity.get('activityId')} page-30 Candidate schema: {'/'.join(map(str,e.path))}: {e.message}")
        activity_id = activity.get("activityId")
        expected = expected_sums.get(activity_id)
        if expected is None:
            fail(f"unexpected page-30 Candidate ID: {activity_id}")
        prompt = activity.get("interaction", {}).get("promptData", {})
        counts = [item.get("count") for item in prompt.get("categories", [])]
        if activity.get("interaction", {}).get("type") != "data_grid" or prompt.get("visualMode") != "combined_tally":
            fail(f"{activity_id} must use the one-tally-for-two-groups interaction")
        if counts != [expected[0], expected[1]] or prompt.get("targetCategoryId") != "combined":
            fail(f"{activity_id} source group counts/combined target changed")
        if activity.get("skillIds") != ["MA-G1-ADD-001"] or activity.get("answerKey", {}).get("expected") != expected[2]:
            fail(f"{activity_id} must trace ADD-001 and the sum of both source groups")
        trace = activity.get("sourceTrace", {})
        if trace.get("sectionNumbers") != [5] or trace.get("printedPages") != [30] or trace.get("bookCode") != "105" or trace.get("printEdition") != 16:
            fail(f"{activity_id} must point to the visually reviewed C105 page 30")
        if trace.get("sourceType") != "original_product_content" or "تألیف مستقل" not in trace.get("note", ""):
            fail(f"{activity_id} must identify the Candidate as original product content")
        if activity_id in active_ids:
            fail(f"{activity_id} must remain outside the active Pilot Pack")
    p30_ids = set(expected_sums)
    if p30_ids & {aid for stage in load(STAGE_MAP).get("stages", []) for aid in stage.get("activityIds", [])}:
        fail("Section 5 page-30 Candidates must not be linked to the proposed StageMap before educator review")
    if p30_ids & {aid for card in load(STAGE_MAP).get("independentReviewDeck", {}).get("cards", []) for aid in card.get("activityIds", [])}:
        fail("Section 5 page-30 Candidates must remain unlinked until educator review")

    # Section 5 page 34: draft-only interactive construction of the repeating unit, with the answer guide hidden.
    section5_pattern_candidates = load(SECTION5_PATTERN_UNIT_CANDIDATES)
    if section5_pattern_candidates.get("status") != "design_draft_not_for_production" or section5_pattern_candidates.get("lessonId") != "g1-combine-remove-001":
        fail("Section 5 repeating-unit Candidate must remain Draft-only for the correct lesson")
    if len(section5_pattern_candidates.get("activities", [])) != 1:
        fail("Section 5 repeating-unit Candidate set must contain one interactive construction task")
    pattern_candidate = section5_pattern_candidates["activities"][0]
    errors = sorted(Draft202012Validator(activity_schema).iter_errors(pattern_candidate), key=lambda e: list(e.path))
    if errors:
        e = errors[0]
        fail(f"{pattern_candidate.get('activityId')} repeating-unit Candidate schema: {'/'.join(map(str,e.path))}: {e.message}")
    if pattern_candidate.get("activityId") != "g1-combine-remove-pattern-unit-review-a1" or pattern_candidate.get("skillIds") != ["MA-G1-PAT-001"]:
        fail("Section 5 repeating-unit Candidate must keep its stable ID and PAT-001 trace")
    prompt = pattern_candidate.get("interaction", {}).get("promptData", {})
    expected_unit = ["leaf", "leaf", "star"]
    expected_sequence = ["leaf", "leaf", "star", "leaf", "leaf", "star"]
    expected_answer = "|".join(expected_unit)
    if pattern_candidate.get("interaction", {}).get("type") != "continue_pattern":
        fail("Section 5 repeating-unit Candidate must reuse the continue_pattern interaction")
    if prompt.get("sequence") != expected_sequence or prompt.get("repeatingUnit") != expected_unit:
        fail("Section 5 repeating-unit Candidate sequence and declared unit must match")
    if prompt.get("revealRepeatingUnit") is not False:
        fail("Section 5 repeating-unit Candidate must hide its authored answer guide")
    if prompt.get("constructionLength") != 3 or prompt.get("answerOptions", [None])[0] != expected_answer:
        fail("Section 5 repeating-unit Candidate must construct the three-piece expected unit")
    if pattern_candidate.get("answerKey", {}).get("expected") != expected_answer:
        fail("Section 5 repeating-unit Candidate answer must match the repeated unit")
    if prompt.get("constructionTiles", []).count("leaf") < 2 or prompt.get("constructionTiles", []).count("star") < 1:
        fail("Section 5 repeating-unit Candidate tile bank must contain the needed pieces")
    trace = pattern_candidate.get("sourceTrace", {})
    if trace.get("sectionNumbers") != [5] or trace.get("printedPages") != [34] or trace.get("bookCode") != "105" or trace.get("printEdition") != 16:
        fail("Section 5 repeating-unit Candidate must point to C105 printed page 34")
    if trace.get("sourceType") != "original_product_content" or "جایگزین رسم" not in trace.get("note", ""):
        fail("Section 5 repeating-unit Candidate must state its independent digital adaptation boundary")
    if pattern_candidate.get("activityId") in active_ids:
        fail("Section 5 repeating-unit Candidate must remain outside the active Pilot Pack")
    pattern_map = load(STAGE_MAP)
    pattern_ids = {aid for stage in pattern_map.get("stages", []) for aid in stage.get("activityIds", [])}
    pattern_ids.update(aid for card in pattern_map.get("independentReviewDeck", {}).get("cards", []) for aid in card.get("activityIds", []))
    if pattern_candidate.get("activityId") in pattern_ids:
        fail("Section 5 repeating-unit Candidate must remain unlinked until educator review")

    print("PASS: World 1 page/source contracts — PAT-001 pages 4–5, Section 3 number-build / DAT-002 DataGrid, CNT-005 equality without early symbol, SUB-001 page-31 answers and stage sequence, active Pack unchanged (7/41).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
