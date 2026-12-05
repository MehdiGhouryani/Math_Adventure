#!/usr/bin/env python3
"""Audit the currently packaged Grade 1 release without treating drafts as completed curriculum."""
from __future__ import annotations

import json
from collections import Counter, defaultdict
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "android/app/src/main/assets"
MANIFEST_PATH = ASSETS / "grade1_content_manifest.v1.json"
CATALOG_PATH = ASSETS / "grade_catalog.v1.json"

CANONICAL_STAGES = (
    "story_context",
    "hands_on",
    "visual_representation",
    "language_symbol",
    "guided_practice",
    "learning_transfer",
    "learning_evidence",
)


def load_json(path: Path) -> dict[str, Any]:
    with path.open(encoding="utf-8") as handle:
        return json.load(handle)


def fail(message: str) -> None:
    raise SystemExit(f"FAIL: {message}")


def main() -> int:
    manifest = load_json(MANIFEST_PATH)
    if manifest.get("gradeId") != "grade-1" or manifest.get("gradeLevel") != 1:
        fail("Grade 1 manifest identity is inconsistent")

    catalog = load_json(CATALOG_PATH)
    grade_entry = next(
        (item for item in catalog.get("grades", []) if item.get("gradeId") == "grade-1"),
        None,
    )
    if grade_entry is None or grade_entry.get("contentManifestAssetName") != MANIFEST_PATH.name:
        fail("Grade catalog does not point to the active Grade 1 manifest")

    curriculum_meta = manifest.get("curriculum", {})
    curriculum_path = ASSETS / curriculum_meta.get("assetName", "")
    if not curriculum_path.is_file():
        fail("Grade 1 curriculum map asset is missing")
    curriculum = load_json(curriculum_path)
    if curriculum.get("gradeId") != "grade-1" or curriculum.get("gradeLevel") != 1:
        fail("Curriculum map does not declare Grade 1 identity")
    curriculum_version = curriculum_meta.get("curriculumVersionId")
    if not curriculum_version:
        fail("Grade 1 manifest has no curriculum version identity")

    worlds = curriculum.get("worlds", [])
    sections = curriculum.get("sections", [])
    world_ids = {world.get("worldId") for world in worlds}
    section_by_number = {int(section["sectionNumber"]): section for section in sections}
    if not worlds or not sections or len(section_by_number) != len(sections):
        fail("Curriculum map must have non-empty worlds and unique sections")
    if any(section.get("worldId") not in world_ids for section in sections):
        fail("A curriculum section references an unknown world")

    if len(manifest.get("subjects", [])) != 1:
        fail("This readiness audit currently expects one Grade 1 subject (mathematics)")
    subject = manifest["subjects"][0]
    asset_paths = {
        "pack": ASSETS / subject.get("contentPackAssetName", ""),
        "graph": ASSETS / subject.get("skillGraphAssetName", ""),
    }
    for label, path in asset_paths.items():
        if not path.is_file():
            fail(f"Grade 1 {label} asset is missing: {path.name}")

    pack = load_json(asset_paths["pack"])
    graph = load_json(asset_paths["graph"])
    expected = {
        "grade": 1,
        "packId": subject.get("expectedPackId"),
        "contentReleaseId": subject.get("expectedContentReleaseId"),
        "schemaVersion": subject.get("expectedContentSchemaVersion"),
        "curriculumVersionId": curriculum_version,
    }
    actual = {
        "grade": pack.get("grade"),
        "packId": pack.get("pack", {}).get("packId"),
        "contentReleaseId": pack.get("contentReleaseId"),
        "schemaVersion": pack.get("schemaVersion"),
        "curriculumVersionId": pack.get("curriculumVersion", {}).get("id"),
    }
    if actual != expected:
        fail(f"Active Grade 1 Pack identity does not match manifest: {actual!r}")
    graph_expected = {
        "graphId": subject.get("expectedSkillGraphId"),
        "schemaVersion": subject.get("expectedSkillGraphSchemaVersion"),
        "curriculumVersionId": curriculum_version,
        "grade": 1,
    }
    graph_actual = {
        "graphId": graph.get("graphId"),
        "schemaVersion": graph.get("schemaVersion"),
        "curriculumVersionId": graph.get("curriculumVersionId"),
        "grade": graph.get("grade"),
    }
    if graph_actual != graph_expected:
        fail(f"Active Grade 1 Skill Graph identity does not match manifest: {graph_actual!r}")

    graph_skill_ids = {
        str(skill.get("skillId"))
        for skill in graph.get("skills", [])
        if skill.get("skillId")
    }
    if not graph_skill_ids:
        fail("Skill Graph contains no Skill IDs")

    lessons = pack.get("lessons", [])
    activity_ids: set[str] = set()
    activity_skill_ids: set[str] = set()
    traced_sections: set[int] = set()
    section_activity_ids: dict[int, set[str]] = defaultdict(set)
    stage_references: Counter[str] = Counter()
    activity_stage_ids: dict[str, str] = {}
    world_activity_ids: dict[str, set[str]] = defaultdict(set)
    world_lesson_ids: dict[str, set[str]] = defaultdict(set)
    activity_count = 0

    for lesson in lessons:
        lesson_id = str(lesson.get("lessonId", "<missing-lesson-id>"))
        stages = lesson.get("stageMap", [])
        stage_ids = tuple(stage.get("stageId") for stage in stages)
        if stage_ids != CANONICAL_STAGES:
            fail(
                f"{lesson_id}: stage map must contain canonical seven-stage order; "
                f"received {stage_ids!r}"
            )
        lesson_activity_ids: set[str] = set()
        lesson_trace_sections: set[int] = set()

        for activity in lesson.get("activities", []):
            activity_count += 1
            activity_id = str(activity.get("activityId", ""))
            if not activity_id or activity_id in activity_ids:
                fail(f"{lesson_id}: Activity ID is blank or duplicated: {activity_id!r}")
            activity_ids.add(activity_id)
            lesson_activity_ids.add(activity_id)

            skills = set(activity.get("skillIds", []))
            if not skills:
                fail(f"{lesson_id}/{activity_id}: every Activity must declare at least one Skill ID")
            unknown_skills = skills - graph_skill_ids
            if unknown_skills:
                fail(f"{lesson_id}/{activity_id}: unknown Skill IDs {sorted(unknown_skills)}")
            activity_skill_ids.update(skills)

            trace = activity.get("sourceTrace") or {}
            source_sections = trace.get("sectionNumbers", [])
            if not source_sections:
                fail(f"{lesson_id}/{activity_id}: sourceTrace.sectionNumbers is required")
            for raw_section in source_sections:
                section_number = int(raw_section)
                if section_number not in section_by_number:
                    fail(f"{lesson_id}/{activity_id}: unknown source section {section_number}")
                traced_sections.add(section_number)
                lesson_trace_sections.add(section_number)
                section_activity_ids[section_number].add(activity_id)

                world_id = section_by_number[section_number]["worldId"]
                world_activity_ids[world_id].add(activity_id)

        related = [int(section) for section in lesson.get("relatedSections", [])]
        if lesson.get("activities") and not related:
            fail(f"{lesson_id}: executable lessons must declare relatedSections for world routing")
        if not lesson_trace_sections.issubset(set(related)):
            fail(
                f"{lesson_id}: Activity sourceTrace sections must be included in the lesson's relatedSections"
            )
        for section_number in related:
            if section_number not in section_by_number:
                fail(f"{lesson_id}: relatedSections references unknown section {section_number}")
        for world_id in {
            section_by_number[number]["worldId"]
            for number in related
        }:
            world_lesson_ids[world_id].add(lesson_id)

        for stage in stages:
            stage_id = str(stage["stageId"])
            for activity_id in stage.get("activityIds", []):
                if activity_id not in lesson_activity_ids:
                    fail(f"{lesson_id}/{stage_id}: stage references an unknown Activity {activity_id}")
                activity_stage_ids[activity_id] = stage_id
                stage_references[activity_id] += 1
        for activity in lesson.get("activities", []):
            activity_id = activity["activityId"]
            if activity.get("stageId") != activity_stage_ids.get(activity_id):
                fail(
                    f"{lesson_id}/{activity_id}: Activity stageId does not match "
                    "the Stage Map that owns the Activity"
                )

    missing_stage_references = activity_ids - set(stage_references)
    duplicated_stage_references = {
        activity_id: count for activity_id, count in stage_references.items() if count != 1
    }
    if missing_stage_references:
        fail(f"Activities missing from stage maps: {sorted(missing_stage_references)}")
    if duplicated_stage_references:
        fail(f"Activities must be referenced by exactly one stage: {duplicated_stage_references}")

    active_pack_status = str(pack.get("status", "draft"))
    educational_status = str(subject.get("contentStatus", "unknown"))
    section_total = len(sections)
    skill_total = len(graph_skill_ids)
    traced_skill_count = len(activity_skill_ids)
    traced_section_count = len(traced_sections)
    world_by_id = {world["worldId"]: world for world in worlds}

    print("Grade 1 active-pack readiness audit")
    print(
        f"Pack={actual['packId']} | release={actual['contentReleaseId']} | "
        f"schema={actual['schemaVersion']} | runtimeStatus={active_pack_status}"
    )
    print(
        f"Worlds={len(worlds)} | sections={section_total} | graphSkills={skill_total} | "
        f"activeLessons={len(lessons)} | activeActivities={activity_count}"
    )
    print(
        f"Sections with active source traces={traced_section_count}/{section_total} | "
        f"skills with Activity trace={traced_skill_count}/{skill_total}"
    )
    print(f"Educational review status={educational_status}")
    print("Section readiness (active Pack only):")
    for section in sorted(sections, key=lambda item: int(item["sectionNumber"])):
        number = int(section["sectionNumber"])
        world_name = world_by_id[section["worldId"]]["titleFa"]
        count = len(section_activity_ids[number])
        state = "دارای فعالیت در Pack فعال" if count else "خارج از Pack فعال / نیازمند تولید"
        print(
            f"  {number:02d} | {world_name} | "
            f"{section['printedPages'][0]}-{section['printedPages'][1]} | "
            f"activities={count} | {state}"
        )
    print("World readiness (active Pack only):")
    for world in sorted(worlds, key=lambda item: int(item["order"])):
        world_id = world["worldId"]
        print(
            f"  {world['order']} | {world['titleFa']} | "
            f"lessons={len(world_lesson_ids[world_id])} | activities={len(world_activity_ids[world_id])}"
        )

    print(
        "GATE: This audit proves identity and trace consistency only. "
        "It does not approve content, prove learner mastery, or mark the grade Released."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
