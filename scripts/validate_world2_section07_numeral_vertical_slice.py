#!/usr/bin/env python3
"""Validate numeral recognition lesson after splitting guided path tracing."""
import json
from pathlib import Path
from jsonschema import Draft202012Validator
ROOT=Path(__file__).resolve().parents[1]
def load(p): return json.loads(p.read_text(encoding="utf-8"))
def fail(m): raise SystemExit("FAIL: "+m)
folder=ROOT/"docs/curriculum/vertical_slices/world-2-section-07/g1-world2-number-symbols-1-2-001"
candidate=load(folder/"ACTIVITY_CANDIDATES_V0.1.json")
stage=load(folder/"STAGE_MAP_V0.1.json")
activity_schema=load(ROOT/"contracts/activity.schema.json")
stage_schema=load(ROOT/"contracts/lesson-stage-map.schema.json")
activity_check=Draft202012Validator(activity_schema);stage_check=Draft202012Validator(stage_schema)
curr=load(ROOT/"android/app/src/main/assets/grade1_curriculum_map.v1.json")
graph=load(ROOT/"android/app/src/main/assets/grade1_skill_graph.v1.sample.json")
pack=load(ROOT/"android/app/src/main/assets/pilot_pack_01.sample.json")
if candidate.get("lessonId")!="g1-world2-number-symbols-1-2-001" or stage.get("lessonId")!=candidate["lessonId"]: fail("lesson identity mismatch")
if candidate.get("status")!="design_draft_not_for_production" or stage.get("status")!="design_draft_not_for_production": fail("numeral slice must remain Draft")
if len(candidate.get("activities",[]))!=5: fail("numeral recognition slice must contain exactly five activities")
if any(a["interaction"]["type"]=="trace_number" for a in candidate["activities"]): fail("trace_number belongs in the separate path-tracing lesson")
if stage.get("source",{}).get("sectionNumbers")!=[7] or stage.get("source",{}).get("printedPages")!=[43,49]: fail("section 7 source span mismatch")
if [s["key"] for s in stage["stages"]]!=["story","hands_on","visual_model","math_symbol","guided_practice","transfer","evidence"]: fail("canonical stages changed")
hand=next(s for s in stage["stages"] if s["key"]=="hands_on")
if hand.get("activityIds")!=[] or hand.get("interaction",{}).get("mode")!="offline_manipulative": fail("hands_on must be a real physical stage and contain no digital Attempt")
ids={a["activityId"]:a for a in candidate["activities"]}
linked=[]
mapping={"story":"story_context","hands_on":"hands_on","visual_model":"visual_representation","math_symbol":"language_symbol","guided_practice":"guided_practice","transfer":"learning_transfer","evidence":"learning_evidence"}
for s in stage["stages"]:
 refs=s.get("activityIds",[])
 for aid in refs:
  if aid not in ids or ids[aid].get("stageId")!=mapping[s["key"]]: fail(f"invalid link {aid}")
  linked.append(aid)
 linked_skills={sid for aid in refs for sid in ids[aid].get("skillIds",[])}
 if refs and linked_skills!=set(s.get("skillIds",[])): fail(f"{s['key']} Stage Skills differ from linked Activities")
if len(linked)!=5 or len(set(linked))!=5 or set(linked)!=set(ids): fail("each recognition Activity must be linked exactly once")
if "شاهدی برای توانایی نوشتن دست‌خطی رقم ۱ و ۲ نیست" not in (ROOT/"docs/curriculum/vertical_slices/world-2-section-07/g1-world2-number-symbols-1-2-001/LESSON_DESIGN_SPEC_V0.1_FA.md").read_text(encoding="utf-8"): fail("handwriting limitation must remain explicit")
for a in candidate["activities"]:
 err=sorted(activity_check.iter_errors(a),key=lambda e:list(e.path))
 if err: fail(f"{a['activityId']} schema: {err[0].message}")
 if a["interaction"]["type"] not in {"count_objects","data_grid"}: fail(f"{a['activityId']}: only numeral selection tasks belong here")
 p=a["interaction"]["promptData"]
 if a["answerKey"]["expected"] not in p.get("answerOptions",[]): fail(f"{a['activityId']}: expected number missing from options")
 if p.get("objectCount",a["answerKey"]["expected"])>5: fail(f"{a['activityId']}: number exceeds section 7 cap")
if pack.get("contentReleaseId")!="world-1-0.37.0-draft-001": fail("active Runtime Pack changed")
print("PASS: Section 7 numeral recognition has five Draft Activities; guided tracing is separate; Runtime unchanged")
