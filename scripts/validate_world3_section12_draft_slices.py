#!/usr/bin/env python3
"""Validate the ordered World 3 Section 12 draft slices and Runtime isolation."""
from __future__ import annotations
import csv
import json
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT=Path(__file__).resolve().parents[1]
CANONICAL=["story","hands_on","visual_model","math_symbol","guided_practice","transfer","evidence"]
RUNTIME_STAGE={"visual_model":"visual_representation","math_symbol":"language_symbol","guided_practice":"guided_practice","transfer":"learning_transfer"}
CMP,CNT,EQ="MA-G1-CMP-001","MA-G1-CNT-005","MA-G1-EQ-001"
NUM,NUM7="MA-G1-NUM-006","MA-G1-NUM-007"
SPECS=[
 ("g1-world3-compare-language-001",[79]*5,{CMP,CNT},"compare_language"),
 ("g1-world3-greater-than-001",[80]*5,{CMP,CNT,EQ},"greater_than"),
 ("g1-world3-number-nine-001",[81]*4,{NUM,NUM7},"number_nine"),
 ("g1-world3-less-than-001",[82]*4,{CMP,CNT},"less_than"),
]
def load(p): return json.loads(p.read_text(encoding="utf-8"))
def fail(m): raise SystemExit("FAIL: "+m)
def relation(left,right):
 if left==right:return "equal"
 return "left_more" if left>right else "right_more"

def main():
 act_schema=Draft202012Validator(load(ROOT/"contracts/activity.schema.json"))
 stage_schema=Draft202012Validator(load(ROOT/"contracts/lesson-stage-map.schema.json"))
 curriculum=load(ROOT/"android/app/src/main/assets/grade1_curriculum_map.v1.json")
 graph=load(ROOT/"android/app/src/main/assets/grade1_skill_graph.v1.sample.json")
 pack=load(ROOT/"android/app/src/main/assets/pilot_pack_01.sample.json")
 section=next((x for x in curriculum["sections"] if x["sectionNumber"]==12),None)
 if section is None:fail("Section12 missing")
 section_skills=set(section["skillIds"])
 graph_skills={x["skillId"]:x for x in graph["skills"]}
 required={CMP,CNT,EQ,"MA-G1-GEO-004",NUM,NUM7,"MA-G1-PAT-002","MA-G1-MEA-001","MA-G1-MEA-002"}
 if not required.issubset(section_skills):fail("Curriculum Map Section12 skill scope incomplete")
 runtime={a["activityId"] for l in pack.get("lessons",[]) for a in l.get("activities",[])}
 all_ids=set(); total=0
 for lesson_id,pages,skills,kind in SPECS:
  d=ROOT/"docs/curriculum/vertical_slices/world-3-section-12"/lesson_id
  stage=load(d/"STAGE_MAP_V0.1.json"); cand=load(d/"ACTIVITY_CANDIDATES_V0.1.json")
  if stage.get("status")!="design_draft_not_for_production" or cand.get("status")!="design_draft_not_for_production":fail(lesson_id+": must remain Draft-only")
  if stage.get("lessonId")!=lesson_id or cand.get("lessonId")!=lesson_id:fail(lesson_id+": lesson ID mismatch")
  if stage.get("source",{}).get("sectionNumbers")!=[12] or stage.get("source",{}).get("printedPages")!=[78,84]:fail(lesson_id+": StageMap page trace mismatch")
  if set(stage.get("skillIds",[]))!=skills or not skills.issubset(section_skills):fail(lesson_id+": skill scope mismatch")
  for sid in skills:
   if sid not in graph_skills or 12 not in graph_skills[sid].get("relatedSections",[]):fail(lesson_id+": Skill Graph relation missing "+sid)
  errs=list(stage_schema.iter_errors(stage))
  if errs:fail(lesson_id+": StageMap schema: "+errs[0].message)
  stages=stage.get("stages",[])
  if [x.get("key") for x in stages]!=CANONICAL or [x.get("step") for x in stages]!=list(range(1,8)):fail(lesson_id+": seven-stage order mismatch")
  acts=cand.get("activities",[]); byid={a.get("activityId"):a for a in acts}
  if len(byid)!=len(acts) or len(acts)!=len(pages):fail(lesson_id+": activity count/IDs mismatch")
  mapped=[]
  for st in stages:
   ids=st.get("activityIds",[]); roles=st.get("activityRoles",[])
   rolemap={r.get("activityId"):set(r.get("skillIds",[])) for r in roles}
   if set(rolemap)!=set(ids):fail(lesson_id+": incomplete activityRoles "+st["key"])
   if st["key"] in {"story","hands_on","evidence"} and ids:fail(lesson_id+": non-scored stage contains activity")
   for aid in ids:
    a=byid.get(aid)
    if a is None:fail(lesson_id+": StageMap missing Activity "+str(aid))
    if a.get("stageId")!=RUNTIME_STAGE[st["key"]]:fail(aid+": runtime stage mismatch")
    if rolemap[aid]!=set(a.get("skillIds",[])):fail(aid+": activity role skill mismatch")
    mapped.append(aid)
   union=set().union(*rolemap.values()) if rolemap else set()
   if ids and union!=set(st.get("skillIds",[])):fail(lesson_id+": Stage skill union mismatch")
  if sorted(mapped)!=sorted(byid) or len(mapped)!=len(set(mapped)):fail(lesson_id+": Activity not mapped exactly once")
  if set(stages[-1].get("skillIds",[]))!=skills:fail(lesson_id+": Evidence skill scope mismatch")
  for index,a in enumerate(acts):
   aid=a["activityId"]; total+=1
   if aid in all_ids or aid in runtime:fail("duplicate or Runtime-leaked Activity "+aid)
   all_ids.add(aid)
   errs=list(act_schema.iter_errors(a))
   if errs:fail(aid+": Activity schema: "+errs[0].message)
   if set(a.get("skillIds",[]))-skills:fail(aid+": unsupported skill")
   tr=a.get("sourceTrace",{})
   if tr.get("sectionNumbers")!=[12] or tr.get("printedPages")!=[pages[index]]:fail(aid+": page Source Trace mismatch")
   if tr.get("sourceType")!="original_product_content" or "هنوز تأیید نشده" not in tr.get("note",""):fail(aid+": Source Trace must remain unverified")
   if [h.get("level") for h in a.get("hints",[])]!=[1,2]:fail(aid+": two progressive hints required")
   if not all(a.get("feedback",{}).get(k) for k in ("correctTextFa","incorrectTextFa","explanationFa")):fail(aid+": feedback incomplete")
   if not all(a.get("evidence",{}).get(k) for k in ("captureCorrectness","captureHintUse","captureResponseMode")):fail(aid+": evidence flags incomplete")
   prompt=a["interaction"]["promptData"]; typ=a["interaction"]["type"]; answer=a["answerKey"]["expected"]
   if typ=="compare_sets":
    if a["answerKey"]["evaluationType"]!="exact_choice" or answer!=relation(prompt["leftCount"],prompt["rightCount"]):fail(aid+": compare_sets answer mismatch")
    if set(prompt.get("answerOptions",[]))!={"left_more","right_more","equal"}:fail(aid+": compare_sets options mismatch")
   elif typ=="equality_symbol":
    if prompt.get("leftCount")!=prompt.get("rightCount") or answer!="equal":fail(aid+": equality review mismatch")
    if "≠" in json.dumps(a,ensure_ascii=False):fail(aid+": inequality glyph introduced")
   elif typ=="story_choice":
    kinds={o["optionId"]:o["visualType"] for o in prompt.get("options",[])}
    visuals=set(kinds.values())
    if answer not in kinds:fail(aid+": answer unavailable")
    if kind=="greater_than":
     if visuals-{"greater_than","equal"} or kinds[answer]!="greater_than":fail(aid+": page80 must show only > and =")
     if "less_than" in json.dumps(a,ensure_ascii=False):fail(aid+": < leaked into page80")
    elif kind=="less_than" and visuals!={"less_than","greater_than"}:fail(aid+": page82 must compare < and >")
   elif typ=="combine_groups":
    if prompt.get("firstCount",0)+prompt.get("secondCount",0)!=9 or answer!=9:fail(aid+": number9 must be 5+4 / 4+5")
   elif typ=="count_objects":
    if "objectCount" in prompt:
     if prompt["objectCount"]!=9 or answer!=9 or 9 not in prompt.get("answerOptions",[]):fail(aid+": number9 symbol link invalid")
    else:
     objects=prompt.get("objects",[]); ids=[x["id"] for x in objects]
     if len(ids)!=9 or len(set(ids))!=9 or set(ids)!=set(answer):fail(aid+": exactly nine unique objects required")
   else:fail(aid+": unsupported interaction "+str(typ))
 trace_path=ROOT/"docs/curriculum/production/data/GRADE1_WORLD3_SECTION12_ACTIVITY_SOURCE_TRACE_CANDIDATES_V0.1.csv"
 with trace_path.open(encoding="utf-8-sig",newline="") as handle:
  trace_rows=list(csv.DictReader(handle))
 if len(trace_rows)!=18:fail(f"expected 18 separate candidate Source Trace rows, got {len(trace_rows)}")
 if {r["activity_id"] for r in trace_rows}!=all_ids:fail("candidate Source Trace Activity IDs differ from authored Candidate set")
 if any(r["trace_review_status"]!="page_trace_candidate_unverified" or r["decision_state"]!="review_required_not_approved" for r in trace_rows):
  fail("candidate Source Trace must remain unverified and not approved")
 if total!=18:fail(f"expected 18 activities, got {total}")
 print("PASS: World3 Section12 | 4 Draft lessons | 18 Activities | 28 Stages | separate unverified trace register | no Runtime leakage.")
if __name__=="__main__":main()
