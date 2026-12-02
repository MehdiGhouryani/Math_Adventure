#!/usr/bin/env python3
"""Cross-slice content and pedagogical quality gate for all twelve World 2 draft lessons."""
from __future__ import annotations

import json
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
    ("world-2-section-07/g1-world2-number-symbols-1-2-001", "g1-world2-number-symbols-1-2-001", 7, [43, 49], 5),
    ("world-2-section-07/g1-world2-number-trace-1-2-001", "g1-world2-number-trace-1-2-001", 7, [43, 49], 2),
    ("world-2-section-08/g1-world2-number-symbols-3-4-001", "g1-world2-number-symbols-3-4-001", 8, [50, 56], 5),
    ("world-2-section-08/g1-world2-data-grid-001", "g1-world2-data-grid-001", 8, [50, 56], 5),
    ("world-2-section-08/g1-world2-length-compare-001", "g1-world2-length-compare-001", 8, [50, 56], 5),
    ("world-2-section-09/g1-world2-number-five-001", "g1-world2-number-five-001", 9, [57, 63], 5),
    ("world-2-section-09/g1-world2-zero-001", "g1-world2-zero-001", 9, [57, 63], 5),
    ("world-2-section-10/g1-world2-number-six-seven-001", "g1-world2-number-six-seven-001", 10, [64, 70], 5),
    ("world-2-section-10/g1-world2-compare-six-seven-001", "g1-world2-compare-six-seven-001", 10, [64, 70], 5),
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

        # Each learning field must describe the stage, not repeat a generic template.
        for field in QUALITY_FIELDS:
            values = [str(stage.get(field, "")).strip() for stage in stages]
            if any(len(value) < 12 for value in values):
                fail(f"{lesson_id}: missing/short stage-specific field {field}")
            if len(set(values)) != 7:
                fail(f"{lesson_id}: {field} must be authored specifically for each of seven stages")
            if any(template in value for template in GENERIC_COPY for value in values):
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
            if stage["key"] in {"visual_model", "math_symbol", "guided_practice", "transfer"} and not refs:
                fail(f"{lesson_id}/{stage['key']}: required learning stage has no Activity")

        if len(linked) != expected_count or len(set(linked)) != expected_count or set(linked) != set(by_id):
            fail(f"{lesson_id}: every Candidate must link to exactly one Stage")

        for activity in candidates:
            check_schema(ACTIVITY_VALIDATOR, activity, activity["activityId"])
            if not set(activity.get("skillIds", [])).issubset(lesson_skills):
                fail(f"{activity['activityId']}: Candidate Skill outside lesson scope")
            all_activity_ids.add(activity["activityId"])

        total_stages += len(stages)
        total_activities += len(candidates)
        print(f"PASS: {lesson_id} — 7 stages / {expected_count} Draft Activities")

    if len(all_activity_ids) != total_activities:
        fail("duplicate Activity IDs across World 2 Draft lessons")
    if len(LESSONS) != 12 or total_stages != 84 or total_activities != 55:
        fail(f"expected 12 lessons / 84 stages / 55 activities, got {len(LESSONS)} / {total_stages} / {total_activities}")
    print("PASS: World 2 quality — 12 lessons, 84 stages, 55 Draft Activities; no repeated pedagogical copy; active World 1 Runtime unchanged.")


if __name__ == "__main__":
    main()
