#!/usr/bin/env python3
"""Validate the source-traceable Grade 1 curriculum map and its pilot references."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MAP_PATH = ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json"
GRAPH_PATH = ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json"
PILOT_PATH = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
CURRICULUM_UI_PATH = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/screens/CurriculumMapScreen.kt"
PRESENTATION_UI_PATH = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/screens/CurriculumPresentation.kt"


def load(path: Path):
    with path.open(encoding="utf-8") as handle:
        return json.load(handle)


def main() -> None:
    curriculum = load(MAP_PATH)
    graph = load(GRAPH_PATH)
    pilot = load(PILOT_PATH)

    assert curriculum["status"] == "draft_requires_educator_review"
    assert len(curriculum["worlds"]) == 5
    assert len(curriculum["sections"]) == 25
    assert len(curriculum["skills"]) == 52

    skills = {item["skillId"]: item for item in curriculum["skills"]}
    graph_skills = {item["skillId"] for item in graph["skills"]}
    assert set(skills) == graph_skills, "Curriculum map skill registry must match the source graph"
    assert len(skills) == len(curriculum["skills"]), "Duplicate skill IDs"

    worlds = {item["worldId"] for item in curriculum["worlds"]}
    assert len(worlds) == 5
    seen_sections = set()
    for section in curriculum["sections"]:
        number = section["sectionNumber"]
        assert number not in seen_sections, f"Duplicate section {number}"
        seen_sections.add(number)
        assert section["worldId"] in worlds
        assert section["printedPages"][0] <= section["printedPages"][1]
        assert set(section["skillIds"]).issubset(skills)

    pilot_activity_by_id = {}
    pilot_skill_to_activities: dict[str, set[str]] = {}
    traced_section_to_activities: dict[int, set[str]] = {}
    traced_section_to_skills: dict[int, set[str]] = {}
    for lesson in pilot["lessons"]:
        for activity in lesson["activities"]:
            activity_id = activity["activityId"]
            pilot_activity_by_id[activity_id] = activity
            for skill_id in activity["skillIds"]:
                pilot_skill_to_activities.setdefault(skill_id, set()).add(activity_id)
            for section_number in activity["sourceTrace"]["sectionNumbers"]:
                traced_section_to_activities.setdefault(section_number, set()).add(activity_id)
                traced_section_to_skills.setdefault(section_number, set()).update(activity["skillIds"])

    for skill_id, skill in skills.items():
        assert set(skill["pilotActivityIds"]) == pilot_skill_to_activities.get(skill_id, set()), skill_id
        assert set(skill["prerequisiteSkillIds"]).issubset(skills), f"Unknown prerequisite for {skill_id}"

    for section in curriculum["sections"]:
        number = section["sectionNumber"]
        assert set(section["pilotActivityIds"]) == traced_section_to_activities.get(number, set()), number
        assert set(section["pilotSkillIds"]) == traced_section_to_skills.get(number, set()), number

    # Future-world sections must not be hidden by a World 1-only section-number guard.
    curriculum_ui = CURRICULUM_UI_PATH.read_text(encoding="utf-8")
    presentation_ui = PRESENTATION_UI_PATH.read_text(encoding="utf-8")
    section_row_start = curriculum_ui.index("internal fun CurriculumSectionRow(")
    section_row_end = curriculum_ui.index("internal fun AdventureLessonPath(", section_row_start)
    section_row = curriculum_ui[section_row_start:section_row_end]
    assert "orderedWorlds.forEach { world ->" in curriculum_ui, "Every curriculum world must receive a roadmap card"
    assert "lessonsByWorld" in curriculum_ui, "Executable lessons must be grouped by their owning world"
    assert "lessonsForWorld(curriculum, world, lessons)" in curriculum_ui, "A lesson must be assigned to one primary world"
    assert "worldForLesson(curriculum, lesson)?.worldId == world.worldId" in presentation_ui, "World ownership must be derived from section mapping, not arithmetic"
    assert "UpcomingWorldsPreviewCard(worlds = upcomingWorlds)" not in curriculum_ui, "The roadmap must not hide future worlds in a separate preview"
    assert "بازی‌های این بخش هنوز آماده نیستند." in section_row, "Sections without Pack lessons need an explicit non-playable state"
    assert "در راه؛ هنوز بازی‌ای برای این بخش آماده نیست" in section_row, "Empty sections need accessible not-ready state"
    assert "section.sectionNumber in 1..5" not in section_row, "World 2+ sections are still hard-coded out of the lesson path"
    assert "lessons.filter { it.activityIds.isNotEmpty() }" in section_row, "Section lesson visibility must be data-driven"




    assert "section.sectionNumber in 1..5" not in section_row, "World 2+ sections are still hard-coded out of the lesson path"
    assert "lessons.filter { it.activityIds.isNotEmpty() }" in section_row, "Section lesson visibility must be data-driven"

    # Student-facing map must not expose curriculum-authoring metadata or repeated explanations.
    world_card_start = curriculum_ui.index("internal fun WorldRoadmapCard(")
    section_row_start = curriculum_ui.index("internal fun CurriculumSectionRow(")
    path_start = curriculum_ui.index("internal fun AdventureLessonPath(")
    world_card = curriculum_ui[world_card_start:section_row_start]
    lesson_path = curriculum_ui[path_start:]
    for internal_copy in (
        "curriculum.skillCount",
        "curriculum.pilotLessonCount",
        "curriculum.pilotActivityCount",
        "یادداشت منبع:",
        "نیازمند بازبینی آموزگار",
        "وجود یک بخش در نقشه به معنی آماده‌بودن درس",
    ):
        assert internal_copy not in curriculum_ui, f"Authoring metadata leaked into child map: {internal_copy}"
    for internal_copy in (
        "world.descriptionFa",
        "world.statusLabelFa",
        "section.printedPageStart",
        "section.printedPageEnd",
        "section.skillIds.size",
        "محتوای پیش‌نویس",
    ):
        assert internal_copy not in world_card + section_row, f"Non-child metadata leaked into map rows: {internal_copy}"
    for repeated_copy in (
        "گام بعدی ماجراجویی تو",
        "می‌توانی این بخش را هم باز کنی",
        "این بخش را با موفقیت تمام کردی",
    ):
        assert repeated_copy not in lesson_path, f"Repeated lesson helper copy returned: {repeated_copy}"
    assert ".clickable(" in lesson_path and "enabled = false" not in lesson_path, "Lesson exploration must remain non-blocking and tappable"
    assert "stateDescription" in lesson_path, "Map node status must remain accessible to TalkBack"

    summary = curriculum["coverageSummary"]
    assert summary["sectionCount"] == 25
    assert summary["skillCount"] == 52
    assert summary["pilotLessonCount"] == len(pilot["lessons"])
    assert summary["pilotActivityCount"] == sum(len(lesson["activities"]) for lesson in pilot["lessons"])
    assert summary["skillsWithDraftActivities"] == len(pilot_skill_to_activities)
    assert summary["skillsWithoutActivities"] == 52 - len(pilot_skill_to_activities)
    assert summary["sectionsWithDraftActivities"] == len(traced_section_to_activities)

    print("PASS: 5 worlds, 25 sections, 52 skills and all pilot traces are consistent.")


if __name__ == "__main__":
    main()
