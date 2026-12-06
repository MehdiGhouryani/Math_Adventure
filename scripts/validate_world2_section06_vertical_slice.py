#!/usr/bin/env python3
"""Validate the separated Section 6 composition and removal authoring slices."""
import json
from pathlib import Path
from jsonschema import Draft202012Validator
ROOT=Path(__file__).resolve().parents[1]
BASE=ROOT/"docs/curriculum/vertical_slices/world-2-section-06"
def load(p): return json.loads(p.read_text(encoding="utf-8"))
def fail(m): raise SystemExit("FAIL: "+m)
def main():
 schema=load(ROOT/"contracts/activity.schema.json");stage_schema=load(ROOT/"contracts/lesson-stage-map.schema.json")
 curr=load(ROOT/"android/app/src/main/assets/grade1_curriculum_map.v1.json")
 graph=load(ROOT/"android/app/src/main/assets/grade1_skill_graph.v1.sample.json")
 pack=load(ROOT/"android/app/src/main/assets/pilot_pack_01.sample.json")
 section=next(s for s in curr["sections"] if s["sectionNumber"]==6)
 graph_skills={s["skillId"]:s for s in graph["skills"]}
 runtime={a["activityId"] for l in pack["lessons"] for a in l["activities"]}
 mapping={"story":"story_context","hands_on":"hands_on","visual_model":"visual_representation","math_symbol":"language_symbol","guided_practice":"guided_practice","transfer":"learning_transfer","evidence":"learning_evidence"}
 expected=[
  ("g1-world2-combine-001",{"MA-G1-ADD-001","MA-G1-PRO-001"},{"combine_groups","story_choice"},4,{
   "g1-world2-combine-001-a1":[37],"g1-world2-combine-001-a2":[41],
   "g1-world2-combine-001-a3":[37],"g1-world2-combine-001-a4":[37]
  }),
  ("g1-world2-remove-001",{"MA-G1-SUB-001"},{"remove_objects"},4,{
   "g1-world2-remove-001-a1":[38,40],"g1-world2-remove-001-a2":[38,40],
   "g1-world2-remove-001-a3":[38,40],"g1-world2-remove-001-a4":[38,40]
  })
 ]
 for lid,skills,renderers,count,expected_pages in expected:
  folder=BASE/lid;c=load(folder/"ACTIVITY_CANDIDATES_V0.1.json");m=load(folder/"STAGE_MAP_V0.1.json");spec=(folder/"LESSON_DESIGN_SPEC_V0.1_FA.md").read_text(encoding="utf-8")
  if c.get("lessonId")!=lid or m.get("lessonId")!=lid: fail(lid+": lesson identity mismatch")
  if c.get("status")!="design_draft_not_for_production" or m.get("status")!="design_draft_not_for_production": fail(lid+": must remain Draft")
  errs=sorted(Draft202012Validator(stage_schema).iter_errors(m),key=lambda e:list(e.path))
  if errs: fail(lid+" StageMap schema: "+errs[0].message)
  if m.get("source",{}).get("sectionNumbers")!=[6] or m.get("source",{}).get("printedPages")!=[36,42]: fail(lid+": source span mismatch")
  if set(m.get("skillIds",[]))!=skills or not skills.issubset(set(section.get("skillIds",[]))): fail(lid+": Curriculum Map Skill mismatch")
  for sid in skills:
   if sid not in graph_skills or 6 not in graph_skills[sid].get("relatedSections",[]): fail(lid+": Skill Graph mapping mismatch for "+sid)
  acts=c.get("activities",[])
  if len(acts)!=count: fail(lid+": expected four Activities")
  byid={a["activityId"]:a for a in acts}
  if len(byid)!=count or set(byid)&runtime: fail(lid+": duplicate IDs or Runtime leak")
  linked=[]
  for st in m["stages"]:
   refs=st.get("activityIds",[])
   for aid in refs:
    if aid not in byid or byid[aid].get("stageId")!=mapping[st["key"]]: fail(lid+": invalid stage link "+aid)
    linked.append(aid)
   stage_skills={sid for aid in refs for sid in byid[aid].get("skillIds",[])}
   if refs and stage_skills!=set(st.get("skillIds",[])): fail(lid+": Stage skill mismatch at "+st["key"])
   if st["key"]=="hands_on" and (refs or st.get("interaction",{}).get("mode")!="offline_manipulative"): fail(lid+": hands_on must be real physical manipulation without Attempt")
   if st["key"]=="transfer" and not refs and st.get("interaction",{}).get("mode")!="offline_manipulative": fail(lid+": unscored transfer must be explicit")
  if len(linked)!=count or len(set(linked))!=count or set(linked)!=set(byid): fail(lid+": each Activity must be linked exactly once")
  source_note=m.get("source",{}).get("noteFa","")
  if "صفحهٔ ۳۷" not in source_note or "صفحهٔ ۳۸" not in source_note or "صفحهٔ ۳۹" not in source_note or "صفحهٔ ۴۰" not in source_note or "صفحهٔ ۴۱" not in source_note or "صفحهٔ ۴۲" not in source_note:
   fail(lid+": page-level source note must describe printed pages 36..42")
  for a in acts:
   errs=sorted(Draft202012Validator(schema).iter_errors(a),key=lambda e:list(e.path))
   if errs: fail(a["activityId"]+": "+errs[0].message)
   if a["interaction"]["type"] not in renderers or not set(a["skillIds"]).issubset(skills): fail(a["activityId"]+": renderer/Skill outside lesson goal")
   src=a.get("sourceTrace",{})
   if src.get("sourceType")!="original_product_content" or src.get("sectionNumbers")!=[6] or src.get("printedPages")!=expected_pages[a["activityId"]]: fail(a["activityId"]+": Activity-level Source Trace page mismatch")
   source_note=src.get("note","")
   if not ("صفحهٔ چاپی" in source_note or "صفحات چاپی" in source_note) or "محتوای اصیل محصول" not in source_note or "هم‌راستاسازی مفهومی" not in source_note and "هم‌راستا" not in source_note: fail(a["activityId"]+": Source Trace must distinguish authoring from conceptual alignment")
   if a["activityId"]=="g1-world2-remove-001-a4" and ("بسط محصولی" not in src["note"] or "درس مستقل صفر" not in src["note"]): fail("zero outcome must be labelled as a product extension, not direct source instruction")
   q=a.get("instruction",{}).get("textFa","")
   if not q or len(q)>140 or q.count("؟")!=1: fail(a["activityId"]+": must contain one clear Persian question")
   p=a["interaction"]["promptData"];ans=a["answerKey"]["expected"];opts=p.get("answerOptions",[])
   if opts and (len(opts)!=len(set(opts)) or ans not in opts): fail(a["activityId"]+": invalid answer options")
   if a["interaction"]["type"]=="combine_groups" and ans!=p.get("firstCount",-1)+p.get("secondCount",-2): fail(a["activityId"]+": combination total mismatch")
   if a["interaction"]["type"]=="remove_objects" and ans!=p.get("totalCount",-1)-p.get("removedCount",-2): fail(a["activityId"]+": remaining count mismatch")
   if a["interaction"]["type"]=="story_choice" and ans not in [o["optionId"] for o in p.get("options",[])]: fail(a["activityId"]+": story choice answer missing")
  if "PDF رسمی C105" not in spec or "Draft" not in spec or "راهنمای تدریس معلم هنوز ثبت نشده" not in spec: fail(lid+": missing official-source review/Draft caveat")
 legacy=load(BASE/"g1-world2-combine-remove-001/ACTIVITY_CANDIDATES_V0.1.json")
 if legacy.get("status")!="superseded" or "SUPERSEDED" not in legacy.get("noteFa",""): fail("legacy mixed lesson must be marked superseded")
 if pack.get("contentReleaseId")!="world-1-0.37.0-draft-001": fail("Runtime release changed")
 print("PASS: Section 6 Add/Sub lessons are separated, schema-valid, source-traced and Draft-only; Runtime unchanged")
if __name__=="__main__": main()
