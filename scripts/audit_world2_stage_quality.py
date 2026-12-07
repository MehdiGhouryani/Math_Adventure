#!/usr/bin/env python3
"""Cross-slice quality gate for eighteen active World 2 Draft lessons plus superseded-artifact isolation."""
from __future__ import annotations

import json
import re
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
STAGE_VALIDATOR = Draft202012Validator(
    json.loads((ROOT / "contracts/lesson-stage-map.schema.json").read_text(encoding="utf-8"))
)
ACTIVITY_VALIDATOR = Draft202012Validator(
    json.loads((ROOT / "contracts/activity.schema.json").read_text(encoding="utf-8"))
)
CURRICULUM = json.loads(
    (ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json").read_text(encoding="utf-8")
)
PACK = json.loads(
    (ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json").read_text(encoding="utf-8")
)

LESSONS = [
    ("world-2-section-06/g1-world2-combine-001", "g1-world2-combine-001", 6, [36, 42], 4),
    ("world-2-section-06/g1-world2-remove-001", "g1-world2-remove-001", 6, [36, 42], 4),
    ("world-2-section-06/g1-world2-repeat-pattern-001", "g1-world2-repeat-pattern-001", 6, [36, 42], 5),
    ("world-2-section-06/g1-world2-symmetry-001", "g1-world2-symmetry-001", 6, [36, 42], 4),
    ("world-2-section-07/g1-world2-number-symbols-1-2-001", "g1-world2-number-symbols-1-2-001", 7, [43, 49], 5),
    ("world-2-section-07/g1-world2-number-trace-1-2-001", "g1-world2-number-trace-1-2-001", 7, [43, 49], 2),
    ("world-2-section-07/g1-world2-repeat-pattern-1-2-001", "g1-world2-repeat-pattern-1-2-001", 7, [43, 49], 5),
    ("world-2-section-08/g1-world2-number-symbols-3-4-001", "g1-world2-number-symbols-3-4-001", 8, [50, 56], 5),
    ("world-2-section-08/g1-world2-data-grid-001", "g1-world2-data-grid-001", 8, [50, 56], 5),
    ("world-2-section-08/g1-world2-length-compare-001", "g1-world2-length-compare-001", 8, [50, 56], 5),
    ("world-2-section-09/g1-world2-number-five-001", "g1-world2-number-five-001", 9, [57, 63], 5),
    ("world-2-section-09/g1-world2-zero-001", "g1-world2-zero-001", 9, [57, 63], 5),
    ("world-2-section-09/g1-world2-symmetry-five-001", "g1-world2-symmetry-five-001", 9, [57, 63], 4),
    ("world-2-section-10/g1-world2-number-six-seven-001", "g1-world2-number-six-seven-001", 10, [64, 70], 5),
    ("world-2-section-10/g1-world2-compare-six-seven-001", "g1-world2-compare-six-seven-001", 10, [64, 70], 5),
    ("world-2-section-08/g1-world2-measure-clips-001", "g1-world2-measure-clips-001", 8, [50, 56], 5),
    ("world-2-section-10/g1-world2-measure-cubes-001", "g1-world2-measure-cubes-001", 10, [64, 70], 5),
    ("world-2-section-10/g1-world2-symmetry-line-001", "g1-world2-symmetry-line-001", 10, [64, 70], 4),
]
STAGE_KEYS = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
RUNTIME_STAGE_IDS = {
    "story": "story_context",
    "hands_on": "hands_on",
    "visual_model": "visual_representation",
    "math_symbol": "language_symbol",
    "guided_practice": "guided_practice",
    "transfer": "learning_transfer",
    "evidence": "learning_evidence",
}
QUALITY_FIELDS = [
    "narrativeFa", "childPromptFa", "hintFa", "successFeedbackFa",
    "gentleCorrectionFa", "misconceptionFa", "pedagogyNoteFa",
    "evidencePlanFa", "interactionPlanFa", "audioScriptFa",
]
STAGE_SPECIFIC_FIELDS = ["objectiveFa", "experienceFa", *QUALITY_FIELDS]
GENERIC_COPY = [
    "به بازنمایی هدف نگاه کن و فقط همان بخش را بررسی کن",
    "به گروه یا بازنمایی هدف توجه کن",
    "یک بار دیگر اطلاعات همان بازنمایی را بررسی کن",
    "یک‌بار دیگر دادهٔ همان گروه را بررسی کن",
    "درست است؛ راهبرد را به‌کار بردی",
    "درست است؛ راهبرد را به‌درستی به کار بردی",
    "هدف این مرحله با هدف و Skill همین درس محدود می‌ماند",
    "مهارت و دامنهٔ عددی در این مرحله محدود نگه داشته می‌شود",
    "تمرین هدفمند با دو سطح راهنمایی و بازخورد اصلاحی",
    "خواندن و تفسیر بازنمایی دیداری با سؤال مستقل",
    "پیوند نام دسته، مقدار و نمایش ریاضی در سطح آموخته‌شده",
    "همان راهبرد در زمینه/بازنمایی تازه با Skill ثابت",
]


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def check_schema(validator, value, label: str) -> None:
    errors = sorted(validator.iter_errors(value), key=lambda error: list(error.path))
    if errors:
        fail(f"{label}: {errors[0].message}")


def main() -> None:
    if PACK.get("contentReleaseId") != "world-1-0.37.0-draft-001":
        fail("active World 1 release changed while World 2 is still Draft")
    runtime_ids = {
        activity["activityId"]
        for lesson in PACK.get("lessons", [])
        for activity in lesson.get("activities", [])
    }
    if len(runtime_ids) != 41:
        fail(f"expected the unchanged 41-Activity World 1 baseline, got {len(runtime_ids)}")

    known_skills = {skill["skillId"] for skill in CURRICULUM.get("skills", [])}
    section_skills = {
        section["sectionNumber"]: set(section.get("skillIds", []))
        for section in CURRICULUM.get("sections", [])
    }
    all_activity_ids: set[str] = set()
    total_stages = 0
    total_activities = 0

    for folder, lesson_id, section, pages, expected_count in LESSONS:
        lesson_root = ROOT / "docs/curriculum/vertical_slices" / folder
        stage_doc = load(lesson_root / "STAGE_MAP_V0.1.json")
        candidate_doc = load(lesson_root / "ACTIVITY_CANDIDATES_V0.1.json")
        check_schema(STAGE_VALIDATOR, stage_doc, f"{lesson_id} Stage Map")

        if stage_doc.get("lessonId") != lesson_id or candidate_doc.get("lessonId") != lesson_id:
            fail(f"{lesson_id}: Stage Map/Candidate identity mismatch")
        if stage_doc.get("status") != "design_draft_not_for_production" or candidate_doc.get("status") != "design_draft_not_for_production":
            fail(f"{lesson_id}: authoring artifacts must remain Draft")
        source = stage_doc.get("source", {})
        if source.get("sectionNumbers") != [section] or source.get("printedPages") != pages:
            fail(f"{lesson_id}: Source Trace section/page span mismatch")
        stages = stage_doc.get("stages", [])
        if len(stages) != 7 or [stage.get("key") for stage in stages] != STAGE_KEYS:
            fail(f"{lesson_id}: seven canonical stages/order mismatch")
        candidates = candidate_doc.get("activities", [])
        if len(candidates) != expected_count:
            fail(f"{lesson_id}: expected {expected_count} Candidate Activities")

        lesson_skills = set(stage_doc.get("skillIds", []))
        if not lesson_skills or not lesson_skills.issubset(known_skills):
            fail(f"{lesson_id}: unknown or empty lesson Skill IDs")
        if not lesson_skills.issubset(section_skills.get(section, set())):
            fail(f"{lesson_id}: lesson Skills are not declared in Curriculum Map Section {section}")

        by_id = {activity.get("activityId"): activity for activity in candidates}
        if len(by_id) != expected_count:
            fail(f"{lesson_id}: duplicate Candidate Activity IDs")
        if set(by_id) & runtime_ids:
            fail(f"{lesson_id}: Draft Activity leaked into active Runtime")

        authored_objectives = [str(a.get("objective", "")).strip() for a in candidates]
        authored_instructions = [str(a.get("instruction", {}).get("textFa", "")).strip() for a in candidates]
        if len(set(authored_objectives)) != expected_count:
            fail(f"{lesson_id}: each Candidate needs a distinct, stage-specific learning objective")
        if len(set(authored_instructions)) != expected_count:
            fail(f"{lesson_id}: repeated child-facing instructions hide the progression between Activities")
        for activity in candidates:
            prompt_question = activity.get("interaction", {}).get("promptData", {}).get("questionFa")
            instruction = activity.get("instruction", {}).get("textFa")
            if prompt_question is not None and prompt_question != instruction:
                fail(f"{activity['activityId']}: child instruction differs from the Renderer question")
            interaction = activity.get("interaction", {})
            prompt = interaction.get("promptData", {})
            expected = activity.get("answerKey", {}).get("expected")
            options = prompt.get("answerOptions")
            if isinstance(options, list) and expected not in options:
                fail(f"{activity['activityId']}: expected answer is not offered by the Renderer")
            interaction_type = interaction.get("type")
            calculated = None
            if interaction_type == "combine_groups":
                calculated = prompt.get("firstCount", 0) + prompt.get("secondCount", 0)
            elif interaction_type == "remove_objects":
                calculated = prompt.get("totalCount", 0) - prompt.get("removedCount", 0)
            elif interaction_type == "count_objects":
                calculated = prompt.get("objectCount")
            elif interaction_type == "data_grid":
                target = prompt.get("targetCategoryId")
                calculated = next((item.get("count") for item in prompt.get("categories", []) if item.get("categoryId") == target), None)
            elif interaction_type == "compare_lengths":
                left, right = prompt.get("leftLengthUnits"), prompt.get("rightLengthUnits")
                if left is not None and right is not None:
                    calculated = "equal" if left == right else "left_longer" if left > right else "right_longer"
            elif interaction_type == "measure_length":
                calculated = prompt.get("measuredUnits")
            elif interaction_type == "compare_sets":
                left, right = prompt.get("leftCount"), prompt.get("rightCount")
                if left is not None and right is not None:
                    calculated = "equal" if left == right else "left_more" if left > right else "right_more"
            elif interaction_type == "trace_number":
                calculated = prompt.get("number")
            elif interaction_type == "continue_pattern":
                unit = prompt.get("repeatingUnit", [])
                sequence = prompt.get("sequence", [])
                if not unit or not sequence:
                    fail(f"{activity['activityId']}: pattern needs a visible sequence and a non-empty repeating unit")
                if any(value != unit[index % len(unit)] for index, value in enumerate(sequence)):
                    fail(f"{activity['activityId']}: visible sequence does not follow its declared repeating unit")
                if "constructionLength" in prompt:
                    constructed = [unit[index % len(unit)] for index in range(prompt["constructionLength"])]
                    calculated = "|".join(constructed)
                elif "answerLabels" in prompt:
                    if expected not in prompt["answerLabels"]:
                        fail(f"{activity['activityId']}: repeating-unit answer has no matching child-facing label")
                else:
                    calculated = unit[len(sequence) % len(unit)]
            if calculated is not None and calculated != expected:
                fail(f"{activity['activityId']}: expected answer {expected!r} disagrees with authored interaction data ({calculated!r})")
        for field, label in (
            ("correctTextFa", "correct feedback"),
            ("incorrectTextFa", "incorrect feedback"),
            ("explanationFa", "explanation"),
        ):
            values = [str(a.get("feedback", {}).get(field, "")).strip() for a in candidates]
            if any(not value for value in values) or len(set(values)) != expected_count:
                fail(f"{lesson_id}: every Candidate needs distinct, task-specific {label}")
        for hint_index, label in ((0, "first hint"), (1, "second hint")):
            values = [str(a.get("hints", [])[hint_index].get("textFa", "")).strip() for a in candidates]
            if any(not value for value in values) or len(set(values)) != expected_count:
                fail(f"{lesson_id}: every Candidate needs a distinct, task-specific {label}")

        # Protect the authored Activity -> Stage contract for slices whose stages
        # were recently reconciled against their actual Candidate interactions.
        expected_stage_activities = {
            "g1-world2-combine-001": {
                "visual_model": {"g1-world2-combine-001-a1", "g1-world2-combine-001-a2"},
                "math_symbol": {"g1-world2-combine-001-a3"},
                "guided_practice": {"g1-world2-combine-001-a4"},
            },
            "g1-world2-remove-001": {
                "visual_model": {"g1-world2-remove-001-a1"},
                "math_symbol": {"g1-world2-remove-001-a2"},
                "guided_practice": {"g1-world2-remove-001-a3"},
                "transfer": {"g1-world2-remove-001-a4"},
            },
            "g1-world2-repeat-pattern-001": {
                "visual_model": {"g1-world2-repeat-pattern-001-a1", "g1-world2-repeat-pattern-001-a2"},
                "math_symbol": {"g1-world2-repeat-pattern-001-a3"},
                "guided_practice": {"g1-world2-repeat-pattern-001-a4"},
                "transfer": {"g1-world2-repeat-pattern-001-a5"},
            },
            "g1-world2-symmetry-001": {
                "visual_model": {"g1-world2-symmetry-001-a1"},
                "math_symbol": {"g1-world2-symmetry-001-a2"},
                "guided_practice": {"g1-world2-symmetry-001-a3"},
                "transfer": {"g1-world2-symmetry-001-a4"},
            },
            "g1-world2-number-symbols-1-2-001": {
                "visual_model": {"g1-world2-number-symbols-1-2-001-a1", "g1-world2-number-symbols-1-2-001-a2"},
                "math_symbol": {"g1-world2-number-symbols-1-2-001-a3"},
                "guided_practice": {"g1-world2-number-symbols-1-2-001-a4"},
                "transfer": {"g1-world2-number-symbols-1-2-001-a5"},
            },
            "g1-world2-number-trace-1-2-001": {
                "guided_practice": {"g1-world2-number-trace-1-2-001-a1"},
                "transfer": {"g1-world2-number-trace-1-2-001-a2"},
            },
            "g1-world2-repeat-pattern-1-2-001": {
                "visual_model": {"g1-world2-repeat-pattern-1-2-001-a1", "g1-world2-repeat-pattern-1-2-001-a2"},
                "math_symbol": {"g1-world2-repeat-pattern-1-2-001-a3"},
                "guided_practice": {"g1-world2-repeat-pattern-1-2-001-a4"},
                "transfer": {"g1-world2-repeat-pattern-1-2-001-a5"},
            },
            "g1-world2-symmetry-five-001": {
                "visual_model": {"g1-world2-symmetry-five-001-a1"},
                "math_symbol": {"g1-world2-symmetry-five-001-a2"},
                "guided_practice": {"g1-world2-symmetry-five-001-a3"},
                "transfer": {"g1-world2-symmetry-five-001-a4"},
            },
            "g1-world2-measure-clips-001": {
                "visual_model": {"g1-world2-measure-clips-001-a1", "g1-world2-measure-clips-001-a2"},
                "math_symbol": {"g1-world2-measure-clips-001-a3"},
                "guided_practice": {"g1-world2-measure-clips-001-a4"},
                "transfer": {"g1-world2-measure-clips-001-a5"},
            },
            "g1-world2-measure-cubes-001": {
                "visual_model": {"g1-world2-measure-cubes-001-a1", "g1-world2-measure-cubes-001-a2"},
                "math_symbol": {"g1-world2-measure-cubes-001-a3"},
                "guided_practice": {"g1-world2-measure-cubes-001-a4"},
                "transfer": {"g1-world2-measure-cubes-001-a5"},
            },
            "g1-world2-symmetry-line-001": {
                "visual_model": {"g1-world2-symmetry-line-001-a1"},
                "math_symbol": {"g1-world2-symmetry-line-001-a2"},
                "guided_practice": {"g1-world2-symmetry-line-001-a3"},
                "transfer": {"g1-world2-symmetry-line-001-a4"},
            },
        }
        for stage_key, expected_ids in expected_stage_activities.get(lesson_id, {}).items():
            actual_ids = {
                activity_id
                for stage in stages if stage.get("key") == stage_key
                for activity_id in stage.get("activityIds", [])
            }
            if actual_ids != expected_ids:
                fail(f"{lesson_id}/{stage_key}: Stage Activity mapping differs from its authored Candidate contract")


        # Each learning field must describe the stage, not repeat a generic template.
        for field in STAGE_SPECIFIC_FIELDS:
            values = [str(stage.get(field, "")).strip() for stage in stages]
            if any(len(value) < 12 for value in values):
                fail(f"{lesson_id}: missing/short stage-specific field {field}")
            if len(set(values)) != 7:
                fail(f"{lesson_id}: {field} must be authored specifically for each of seven stages")
            if field in QUALITY_FIELDS and any(template in value for template in GENERIC_COPY for value in values):
                fail(f"{lesson_id}: generic placeholder copy remains in {field}")

        linked: list[str] = []
        for stage in stages:
            refs = stage.get("activityIds", [])
            for activity_id in refs:
                activity = by_id.get(activity_id)
                if activity is None or activity.get("stageId") != RUNTIME_STAGE_IDS[stage["key"]]:
                    fail(f"{lesson_id}/{stage['key']}: invalid Activity reference {activity_id}")
                linked.append(activity_id)

            linked_skills = {
                skill_id
                for activity_id in refs
                for skill_id in by_id[activity_id].get("skillIds", [])
            }
            if refs and linked_skills != set(stage.get("skillIds", [])):
                fail(f"{lesson_id}/{stage['key']}: Stage Skill evidence differs from linked Activities")
            if not set(stage.get("skillIds", [])).issubset(lesson_skills):
                fail(f"{lesson_id}/{stage['key']}: Stage Skill outside the lesson scope")

            mode = stage.get("interaction", {}).get("mode")
            if stage["key"] == "story" and (refs or mode not in {"story_acknowledgement", "lesson_entry", "unscored_guidance"}):
                fail(f"{lesson_id}: story must remain unscored")
            if stage["key"] == "hands_on" and (refs or mode != "offline_manipulative"):
                fail(f"{lesson_id}: hands_on must use real physical manipulatives without an app Attempt")
            if stage["key"] == "evidence" and (refs or mode != "evidence_review"):
                fail(f"{lesson_id}: evidence must review observations without a scored Activity")
            if mode == "offline_manipulative":
                if refs:
                    fail(f"{lesson_id}/{stage['key']}: offline manipulative work cannot link to a digital Activity")
                interaction_copy = str(stage.get("interactionPlanFa", ""))
                forbidden_digital = ("Tap", "Drag", "Tap-to-", "PatternStrip", "PatternChoiceBoard")
                for token in forbidden_digital:
                    if token in interaction_copy and not any(
                        negation in interaction_copy
                        for negation in (
                            "جایگزین این مرحله نیست",
                            "جایگزین نمی‌شود",
                            "در این مرحله ... نیست",
                            "ورودی دیجیتال ندارد",
                            "استفاده نمی‌شود",
                            "در نظر گرفته نشده",
                            "به کار نمی‌رود",
                            "استفاده نمی‌کند",
                            "ثبت نمی‌کند",
                        )
                    ):
                        fail(f"{lesson_id}/{stage['key']}: offline interaction still prescribes digital input ({token})")
                evidence_copy = str(stage.get("evidencePlanFa", ""))
                if re.search(r"Attempt[^.؛]*ثبت می‌شود", evidence_copy) and not any(
                    negation in evidence_copy
                    for negation in ("بدون Attempt", "Attempt دیجیتال نداریم", "Attempt دیجیتال نیست", "Attempt یا امتیاز ندارد")
                ):
                    fail(f"{lesson_id}/{stage['key']}: offline manipulative work claims a digital Attempt")

            # A Stage may be intentionally unscored (for example, offline transfer or trace preview).
            # Its interaction mode is preserved in the Stage Map; do not invent an app Attempt.

        if len(linked) != expected_count or len(set(linked)) != expected_count or set(linked) != set(by_id):
            fail(f"{lesson_id}: every Candidate must link to exactly one Stage")

        evidence_stage = next(stage for stage in stages if stage["key"] == "evidence")
        cited_activity_numbers = {
            int(number)
            for number in re.findall(r"\bA(\d+)\b", str(evidence_stage.get("evidencePlanFa", "")))
        }
        authored_activity_numbers = {
            int(match.group(1))
            for activity_id in by_id
            if (match := re.search(r"-a(\d+)$", activity_id))
        }
        if not cited_activity_numbers.issubset(authored_activity_numbers):
            fail(f"{lesson_id}: evidence review cites a Candidate Activity that does not exist")

        lesson_evidence_copy = str(evidence_stage.get("evidencePlanFa", ""))
        if lesson_id == "g1-world2-combine-001":
            if any(token in lesson_evidence_copy for token in ("SUB-001", "A5")):
                fail("g1-world2-combine-001/evidence: composition lesson cites an un-authored removal Activity")
            transfer_stage = next(stage for stage in stages if stage["key"] == "transfer")
            transfer_copy = " ".join(str(transfer_stage.get(field, "")) for field in QUALITY_FIELDS)
            if any(token in transfer_copy for token in ("باقی‌مانده", "برداشته‌شده", "کم می‌شود")):
                fail("g1-world2-combine-001/transfer: composition transfer still describes removal")
        if lesson_id == "g1-world2-remove-001":
            if "MA-G1-SUB-001" not in lesson_evidence_copy or any(
                token in lesson_evidence_copy for token in ("MA-G1-ADD-001", "MA-G1-PRO-001")
            ):
                fail("g1-world2-remove-001/evidence: removal evidence must stay scoped to SUB-001 only")
        if lesson_id == "g1-world2-number-trace-1-2-001":
            trace_instructions = " ".join(activity.get("instruction", {}).get("textFa", "") for activity in candidates)
            if "عدد ۱" not in trace_instructions or "عدد ۲" not in trace_instructions:
                fail("g1-world2-number-trace-1-2-001: the two guided trace prompts must name Persian numerals ۱ and ۲")
            trace_copy = " ".join(
                str(stage.get(field, ""))
                for stage in stages
                for field in QUALITY_FIELDS
            )
            if not any(token in trace_copy for token in ("دست‌خط آزاد", "نوشتن آزاد")) or "OCR" not in trace_copy:
                fail("g1-world2-number-trace-1-2-001: the guided-tracing limitation must explicitly exclude freehand handwriting and OCR")

        # Comparison lessons must progress pedagogically; changing only the left/right
        # placement is useful for bias control, but is not sufficient as the full lesson.
        if lesson_id in {
            "g1-world2-compare-six-seven-001",
            "g1-world2-length-compare-001",
        }:
            instructions = [str(a.get("instruction", {}).get("textFa", "")).strip() for a in candidates]
            objectives = [str(a.get("objective", "")).strip() for a in candidates]
            hint_pairs = [
                tuple(str(h.get("textFa", "")).strip() for h in a.get("hints", []))
                for a in candidates
            ]
            if any(not value for value in instructions + objectives):
                fail(f"{lesson_id}: every Candidate needs a child-facing instruction and objective")
            if len(set(instructions)) != len(candidates):
                fail(f"{lesson_id}: comparison Candidate instructions must show a deliberate progression, not repeated copy")
            if len(set(objectives)) != len(candidates):
                fail(f"{lesson_id}: comparison Candidate objectives must identify distinct learning evidence")
            if len(set(hint_pairs)) != len(candidates):
                fail(f"{lesson_id}: comparison Candidate hints must respond to distinct task demands")
            print(f"PASS: {lesson_id} — distinct objectives, instructions and hint progressions")

        for activity in candidates:
            check_schema(ACTIVITY_VALIDATOR, activity, activity["activityId"])
            if not set(activity.get("skillIds", [])).issubset(lesson_skills):
                fail(f"{activity['activityId']}: Candidate Skill outside lesson scope")
            all_activity_ids.add(activity["activityId"])

        total_stages += len(stages)
        total_activities += len(candidates)
        print(f"PASS: {lesson_id} — 7 stages / {expected_count} Draft Activities")

    # Keep the older integrated combine/remove slice visible in the audit inventory,
    # but do not count it as active Draft: its Candidate file is explicitly superseded.
    superseded_root = ROOT / "docs/curriculum/vertical_slices/world-2-section-06/g1-world2-combine-remove-001"
    superseded_stage = load(superseded_root / "STAGE_MAP_V0.1.json")
    superseded_candidates = load(superseded_root / "ACTIVITY_CANDIDATES_V0.1.json")
    check_schema(STAGE_VALIDATOR, superseded_stage, "g1-world2-combine-remove-001 superseded Stage Map")
    if superseded_stage.get("lessonId") != "g1-world2-combine-remove-001" or superseded_candidates.get("lessonId") != "g1-world2-combine-remove-001":
        fail("superseded combine/remove artifact identity mismatch")
    if superseded_stage.get("status") != "design_draft_not_for_production" or superseded_candidates.get("status") != "superseded":
        fail("integrated combine/remove artifact must remain explicitly superseded and outside production")
    if superseded_stage.get("source", {}).get("sectionNumbers") != [6] or superseded_stage.get("source", {}).get("printedPages") != [36, 42]:
        fail("superseded combine/remove Source Trace mismatch")
    superseded_activities = superseded_candidates.get("activities", [])
    if len(superseded_activities) != 5:
        fail("superseded combine/remove artifact inventory must retain its five historical Candidates")
    superseded_ids = {activity.get("activityId") for activity in superseded_activities}
    if superseded_ids & runtime_ids or superseded_ids & all_activity_ids:
        fail("superseded combine/remove Activity IDs must not leak into Runtime or active Draft inventory")
    for activity in superseded_activities:
        check_schema(ACTIVITY_VALIDATOR, activity, activity.get("activityId", "superseded activity"))
    linked_superseded = {activity_id for stage in superseded_stage.get("stages", []) for activity_id in stage.get("activityIds", [])}
    if linked_superseded != superseded_ids:
        fail("superseded combine/remove Stage Map must retain links to all five historical Candidates")
    print("PASS: superseded integrated combine/remove slice — 5 historical Candidates schema-valid and isolated from active Draft/Runtime")

    if len(all_activity_ids) != total_activities:
        fail("duplicate Activity IDs across World 2 Draft lessons")
    if len(LESSONS) != 18 or total_stages != 126 or total_activities != 82:
        fail(f"expected 18 active Draft lessons / 126 stages / 82 activities, got {len(LESSONS)} / {total_stages} / {total_activities}")
    print("PASS: World 2 quality — 18 active Draft lessons, 126 stages, 82 Draft Activities; superseded slice isolated; active World 1 Runtime unchanged.")


if __name__ == "__main__":
    main()
