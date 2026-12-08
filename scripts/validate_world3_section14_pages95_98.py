#!/usr/bin/env python3
"""Validate World 3 Section 14 pages 95-98 Draft slices and Runtime isolation."""
import csv
import json
import re
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT=Path(__file__).resolve().parents[1]
BASE=ROOT/"docs/curriculum/vertical_slices/world-3-section-14"
DATA=ROOT/"docs/curriculum/production/data"
CANON=["story","hands_on","visual_model","math_symbol","guided_practice","transfer","evidence"]
RUNTIME={"visual_model":"visual_representation","math_symbol":"language_symbol","guided_practice":"guided_practice","transfer":"learning_transfer"}
SLICES=[
 ("g1-world3-page95-addition-001",95,"combine_groups",{"MA-G1-ADD-002"},"GRADE1_WORLD3_SECTION14_PAGE95_COMBINE_GROUPS_SOURCE_TRACE_CANDIDATES_V0.1.csv"),
 ("g1-world3-page96-subtraction-001",96,"remove_objects",{"MA-G1-SUB-002"},"GRADE1_WORLD3_SECTION14_PAGE96_REMOVE_OBJECTS_SOURCE_TRACE_CANDIDATES_V0.1.csv"),
 ("g1-world3-page96-measure-small-units-001",96,"measure_length",{"MA-G1-MEA-002"},"GRADE1_WORLD3_SECTION14_PAGE96_MEASURE_LENGTH_SOURCE_TRACE_CANDIDATES_V0.1.csv"),
 ("g1-world3-page98-stencil-symmetry-001",98,"symmetry_complete",{"MA-G1-GEO-004"},"GRADE1_WORLD3_SECTION14_PAGE98_SYMMETRY_COMPLETE_SOURCE_TRACE_CANDIDATES_V0.1.csv"),
]
PHYSICAL="g1-world3-page97-three-addends-physical-001"

def fail(message):
    raise SystemExit("FAIL: "+message)

def load(path):
    return json.loads(path.read_text(encoding="utf-8"))

def mirror(cell, activity_id):
    match=re.fullmatch(r"r([0-6])c([0-6])",cell)
    if not match:
        fail(activity_id+" invalid symmetry cell "+str(cell))
    return "r"+match.group(1)+"c"+str(6-int(match.group(2)))

def main():
    activity_schema=Draft202012Validator(load(ROOT/"contracts/activity.schema.json"))
    stage_schema=Draft202012Validator(load(ROOT/"contracts/lesson-stage-map.schema.json"))
    pack=load(ROOT/"android/app/src/main/assets/pilot_pack_01.sample.json")
    runtime_ids={a["activityId"] for lesson in pack.get("lessons",[]) for a in lesson.get("activities",[])}
    total=0

    for lesson,page,kind,skills,csv_name in SLICES:
        folder=BASE/lesson
        candidate=load(folder/"ACTIVITY_CANDIDATES_V0.1.json")
        stage_map=load(folder/"STAGE_MAP_V0.1.json")
        if candidate.get("status")!="design_draft_not_for_production" or stage_map.get("status")!="design_draft_not_for_production":
            fail(lesson+" must remain Draft-only")
        if candidate.get("lessonId")!=lesson or stage_map.get("lessonId")!=lesson:
            fail(lesson+" lesson ID mismatch")
        if stage_map.get("source",{}).get("sectionNumbers")!=[14] or stage_map.get("source",{}).get("printedPages")!=[page,page]:
            fail(lesson+" source page mismatch")
        if set(stage_map.get("skillIds",[]))!=skills:
            fail(lesson+" StageMap skill mismatch")
        errors=list(stage_schema.iter_errors(stage_map))
        if errors:
            fail(lesson+" StageMap schema: "+errors[0].message)

        stages=stage_map.get("stages",[])
        if [x.get("key") for x in stages]!=CANON or [x.get("step") for x in stages]!=list(range(1,8)):
            fail(lesson+" canonical seven-stage order mismatch")
        if any(stages[index].get("activityIds") for index in (0,1,6)):
            fail(lesson+" Story, Hands-on and Evidence must not create scored Activities")
        if stages[1].get("interaction",{}).get("mode")!="offline_manipulative":
            fail(lesson+" Hands-on must remain offline")

        activities=candidate.get("activities",[])
        if len(activities)!=4:
            fail(lesson+" must contain exactly four Activities")
        by_id={a.get("activityId"):a for a in activities}
        if len(by_id)!=4 or set(by_id)&runtime_ids:
            fail(lesson+" duplicate Activity IDs or Runtime leakage")

        mapped=[]
        for stage in stages:
            ids=stage.get("activityIds",[])
            roles={r.get("activityId"):set(r.get("skillIds",[])) for r in stage.get("activityRoles",[])}
            if set(ids)!=set(roles):
                fail(lesson+" ActivityRole mismatch at "+stage["key"])
            for activity_id in ids:
                if activity_id not in by_id:
                    fail(lesson+" unknown Activity "+activity_id)
                activity=by_id[activity_id]
                if activity.get("stageId")!=RUNTIME.get(stage["key"]):
                    fail(lesson+" Activity stage mismatch "+activity_id)
                if set(activity.get("skillIds",[]))!=skills or roles[activity_id]!=skills:
                    fail(lesson+" Activity/Stage skill trace mismatch "+activity_id)
                mapped.append(activity_id)
        if sorted(mapped)!=sorted(by_id) or len(mapped)!=len(set(mapped)):
            fail(lesson+" each Activity must map to exactly one Stage")
        if set(stages[-1].get("skillIds",[]))!=skills:
            fail(lesson+" Evidence skill summary mismatch")

        for activity in activities:
            errors=list(activity_schema.iter_errors(activity))
            if errors:
                fail(activity["activityId"]+" Activity schema: "+errors[0].message)
            interaction=activity.get("interaction",{})
            if interaction.get("type")!=kind or interaction.get("responseMode")!="tap_select":
                fail(activity["activityId"]+" interaction type/response mismatch")
            trace=activity.get("sourceTrace",{})
            if trace.get("sectionNumbers")!=[14] or trace.get("printedPages")!=[page]:
                fail(activity["activityId"]+" Source Trace page mismatch")
            note=trace.get("note","")
            if "چاپ ۱۴۰۵" not in note or "هنوز" not in note:
                fail(activity["activityId"]+" unresolved source review must be disclosed")
            prompt=interaction.get("promptData",{})
            expected=activity.get("answerKey",{}).get("expected")
            if kind=="combine_groups":
                if prompt["firstCount"]+prompt["secondCount"]!=expected or expected>10 or expected not in prompt["answerOptions"]:
                    fail(activity["activityId"]+" addition arithmetic/bounds mismatch")
            elif kind=="remove_objects":
                if prompt["totalCount"]-prompt["removedCount"]!=expected or prompt["totalCount"]>10 or expected not in prompt["answerOptions"]:
                    fail(activity["activityId"]+" subtraction arithmetic/bounds mismatch")
            elif kind=="measure_length":
                if prompt["measuredUnits"]!=expected or prompt["unitKind"] not in {"paper_clip","linking_cube"} or prompt["visualMode"]!="repeated_equal_units":
                    fail(activity["activityId"]+" measurement model mismatch")
            elif kind=="symmetry_complete":
                targets={mirror(cell,activity["activityId"]) for cell in prompt["givenCells"]}
                if prompt["axisOrientation"]!="vertical" or prompt["axisIndex"]!=3:
                    fail(activity["activityId"]+" vertical draft axis mismatch")
                if set(expected)!=targets or not targets.issubset(set(prompt["selectableCells"])) or len(targets)!=prompt["selectionLimit"]:
                    fail(activity["activityId"]+" symmetry geometry mismatch")

        with (DATA/csv_name).open(encoding="utf-8-sig",newline="") as handle:
            trace_rows=list(csv.DictReader(handle))
        if len(trace_rows)!=4 or {row["activity_id"] for row in trace_rows}!=set(by_id):
            fail(lesson+" Source Trace CSV does not map exactly four Activities")
        for row in trace_rows:
            if row["candidate_pages"]!=str(page) or row["candidate_physical_pdf_pages"]!=str(page+7):
                fail(lesson+" printed/PDF page conversion mismatch")
            if row["trace_review_status"]!="page_trace_candidate_unverified" or row["decision_state"]!="review_required_not_approved":
                fail(lesson+" Source Trace must remain unverified and unapproved")
        total+=len(activities)

    physical=load(BASE/PHYSICAL/"STAGE_MAP_V0.1.json")
    errors=list(stage_schema.iter_errors(physical))
    if errors:
        fail("Page 97 physical StageMap schema: "+errors[0].message)
    if physical.get("status")!="design_draft_not_for_production" or physical.get("source",{}).get("printedPages")!=[97,97]:
        fail("Page 97 physical-only source/status mismatch")
    if physical.get("skillIds")!=["MA-G1-PRO-002"] or len(physical.get("stages",[]))!=7:
        fail("Page 97 must preserve seven stages and PRO-002-only focus")
    if any(stage.get("activityIds") for stage in physical["stages"]):
        fail("Page 97 must not create digital Activities or Attempts")
    if physical["stages"][1].get("interaction",{}).get("mode")!="offline_manipulative":
        fail("Page 97 must remain physical-only")
    if "Mastery" not in physical["stages"][-1].get("experienceFa",""):
        fail("Page 97 must disclose no Mastery evidence")

    print(f"PASS: World 3 Section 14 pp95-98 | {total} Draft Activities | 5 seven-stage maps | traces unverified | no Runtime leakage.")

if __name__=="__main__":
    main()
