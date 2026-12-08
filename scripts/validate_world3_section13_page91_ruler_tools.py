#!/usr/bin/env python3
"""Validate the page-91 physical ruler lesson and ensure no fake digital activity is added."""
from __future__ import annotations

import json
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT=Path(__file__).resolve().parents[1]
LESSON_ID="g1-world3-ruler-connect-points-001"
BASE=ROOT/"docs/curriculum/vertical_slices/world-3-section-13"/LESSON_ID
SKILLS={"MA-G1-GEO-003","MA-G1-GEO-004"}
CANONICAL=["story","hands_on","visual_model","math_symbol","guided_practice","transfer","evidence"]


def load(path:Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message:str):
    raise SystemExit("FAIL: "+message)


def main():
    schema=Draft202012Validator(load(ROOT/"contracts/lesson-stage-map.schema.json"))
    curriculum=load(ROOT/"android/app/src/main/assets/grade1_curriculum_map.v1.json")
    graph=load(ROOT/"android/app/src/main/assets/grade1_skill_graph.v1.sample.json")
    pilot_pack=load(ROOT/"android/app/src/main/assets/pilot_pack_01.sample.json")

    section=next((x for x in curriculum["sections"] if x["sectionNumber"]==13),None)
    if section is None or not SKILLS.issubset(set(section["skillIds"])):
        fail("Section 13 must include GEO-003 tool construction and GEO-004 symmetry")
    graph_skills={x["skillId"]:x for x in graph["skills"]}
    for skill in SKILLS:
        if skill not in graph_skills or 13 not in graph_skills[skill].get("relatedSections",[]):
            fail("Skill Graph must relate "+skill+" to Section 13")

    stage_map=load(BASE/"STAGE_MAP_V0.1.json")
    if stage_map.get("status")!="design_draft_not_for_production":
        fail("Lesson must remain Draft-only")
    if stage_map.get("lessonId")!=LESSON_ID or stage_map.get("skillIds")!=sorted(SKILLS):
        fail("Lesson ID or skill trace mismatch")
    if stage_map.get("source",{}).get("sectionNumbers")!=[13] or stage_map.get("source",{}).get("printedPages")!=[90,91]:
        fail("StageMap source must preserve p90 context and p91 lesson")
    errors=list(schema.iter_errors(stage_map))
    if errors:
        fail("StageMap schema: "+errors[0].message)
    stages=stage_map.get("stages",[])
    if [x.get("key") for x in stages]!=CANONICAL or [x.get("step") for x in stages]!=list(range(1,8)):
        fail("Canonical seven-stage order mismatch")
    if any(x.get("activityIds") for x in stages) or any(x.get("activityRoles") for x in stages):
        fail("Physical-only ruler lesson must not create scored Activities or runtime mappings")

    hands=stages[1]
    if hands.get("interaction",{}).get("mode")!="offline_manipulative":
        fail("Hands-on must use physical ruler and paper")
    experience=hands.get("experienceFa","")
    for marker in ("خط‌کش واقعی","نقطه‌های هم‌عدد","Attempt دیجیتال ثبت نمی‌شود"):
        if marker not in experience:
            fail("Hands-on stage must explicitly retain: "+marker)
    if hands.get("interaction",{}).get("mode") != "offline_manipulative" or hands.get("activityIds"):
        fail("Physical ruler practice must remain offline with no scored Activity")
    if "بدون اتصال ضربدری" not in stage_map["objectiveFa"] and "ضربدری" not in experience:
        fail("Lesson must preserve the no-crossing connection rule")
    if "قرینه" not in stages[5].get("experienceFa",""):
        fail("Transfer stage must compare the completed shape's two symmetric halves")
    if set(stages[-1].get("skillIds",[]))!=SKILLS:
        fail("Evidence stage must cover both GEO-003 and GEO-004")

    for lesson in pilot_pack.get("lessons",[]):
        if lesson.get("lessonId")==LESSON_ID:
            fail("Physical-only page-91 lesson must not leak into Pilot Pack")
    print("PASS: World 3 Section 13 page 91 | 1 physical-only Draft lesson | 7 Stages | no digital Attempts | GEO-003/GEO-004.")


if __name__=="__main__":
    main()
