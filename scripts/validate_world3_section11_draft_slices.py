#!/usr/bin/env python3
"""Schema, page-trace, skill and active-runtime isolation checks for World 3 Section 11."""
from pathlib import Path
import json
from jsonschema import Draft202012Validator
R=Path(__file__).resolve().parents[1]
def load(p): return json.loads(p.read_text(encoding="utf-8"))
def fail(m): raise SystemExit("FAIL: "+m)
def normalize_digits(value): return value.translate(str.maketrans("۰۱۲۳۴۵۶۷۸۹٠١٢٣٤٥٦٧٨٩","01234567890123456789"))
stage_schema=Draft202012Validator(load(R/"contracts/lesson-stage-map.schema.json"))
activity_schema=Draft202012Validator(load(R/"contracts/activity.schema.json"))
cm=load(R/"android/app/src/main/assets/grade1_curriculum_map.v1.json")
sg=load(R/"android/app/src/main/assets/grade1_skill_graph.v1.sample.json")
pack=load(R/"android/app/src/main/assets/pilot_pack_01.sample.json")
if pack.get("contentReleaseId")!="world-1-0.37.0-draft-001": fail("active World 1 release changed")
runtime={a["activityId"] for l in pack.get("lessons",[]) for a in l.get("activities",[])}
sections={s["sectionNumber"]:set(s.get("skillIds",[])) for s in cm.get("sections",[])}
skills={s["skillId"]:s for s in sg.get("skills",[])}
specs=[
 ("g1-world3-equality-symbol-001",{"MA-G1-EQ-001","MA-G1-CNT-005"},[72,73,73,75,75],["compare_sets","equality_symbol","equality_symbol","equality_symbol","equality_symbol"]),
 ("g1-world3-number-eight-001",{"MA-G1-NUM-006","MA-G1-NUM-007"},[74,74,74,74],["combine_groups","count_objects","count_objects","combine_groups"]),
 ("g1-world3-data-tally-001",{"MA-G1-DAT-001","MA-G1-DAT-002"},[76,76,76,76],["data_grid","data_grid","data_grid","data_grid"]),
 ("g1-world3-stencil-pattern-001",{"MA-G1-PAT-001"},[75,75,75,75],["continue_pattern","continue_pattern","continue_pattern","continue_pattern"])
]
canonical=["story","hands_on","visual_model","math_symbol","guided_practice","transfer","evidence"]
stage_ids={"visual_model":"visual_representation","math_symbol":"language_symbol","guided_practice":"guided_practice","transfer":"learning_transfer"}
seen=set()
for lesson,allowed,pages,types in specs:
 d=R/"docs/curriculum/vertical_slices/world-3-section-11"/lesson
 stage=load(d/"STAGE_MAP_V0.1.json"); cand=load(d/"ACTIVITY_CANDIDATES_V0.1.json")
 if stage.get("status")!="design_draft_not_for_production" or cand.get("status")!="design_draft_not_for_production": fail(lesson+": must remain Draft")
 if set(stage.get("skillIds",[]))!=allowed or not allowed.issubset(sections.get(11,set())): fail(lesson+": Skill scope mismatch")
 for sid in allowed:
  if 11 not in skills.get(sid,{}).get("relatedSections",[]): fail(lesson+": missing Skill Graph section membership "+sid)
 errs=list(stage_schema.iter_errors(stage))
 if errs: fail(lesson+": StageMap schema "+errs[0].message)
 ss=stage.get("stages",[])
 if [s.get("key") for s in ss]!=canonical: fail(lesson+": canonical seven-stage order mismatch")
 evidence_stage=next((s for s in ss if s.get("key")=="evidence"),None)
 if evidence_stage is None or set(evidence_stage.get("skillIds",[]))!=allowed: fail(lesson+": evidence stage must summarize primary/supporting core skills")
 acts=cand.get("activities",[]); byid={a.get("activityId"):a for a in acts}
 if len(acts)!=len(pages) or len(byid)!=len(acts): fail(lesson+": activity count or IDs invalid")
 if set(byid)&runtime: fail(lesson+": candidate leaked into Pilot Pack")
 linked=[]
 for st in ss:
  ids=st.get("activityIds",[]); roles=st.get("activityRoles",[])
  if {x.get("activityId") for x in roles}!=set(ids): fail(lesson+": activityRoles mapping incomplete")
  for role in roles:
   act=byid.get(role.get("activityId"))
   if not act or set(role.get("skillIds",[]))!=set(act.get("skillIds",[])): fail(lesson+": stage role skill mismatch")
  for aid in ids:
   a=byid.get(aid)
   if not a or a.get("stageId")!=stage_ids.get(st.get("key")): fail(lesson+": Stage activity link mismatch "+str(aid))
   linked.append(aid)
  if st.get("key") in {"story","hands_on","evidence"} and ids: fail(lesson+": non-scored stages cannot contain activities")
 if len(linked)!=len(acts) or len(set(linked))!=len(acts): fail(lesson+": each activity must map once")
 instructions=set()
 for i,a in enumerate(acts):
  aid=a["activityId"]
  if aid in seen: fail("duplicate Activity ID "+aid)
  seen.add(aid)
  errs=list(activity_schema.iter_errors(a))
  if errs: fail(aid+": Activity schema "+errs[0].message)
  tr=a.get("sourceTrace",{})
  if tr.get("sectionNumbers")!=[11] or tr.get("printedPages")!=[pages[i]] or tr.get("sourceType")!="original_product_content": fail(aid+": exact page-level original-content Source Trace required")
  if str(pages[i]) not in normalize_digits(tr.get("note","")): fail(aid+": Source Trace note missing printed page")
  ins=a.get("instruction",{}).get("textFa","")
  if not ins or len(ins)>140 or ins in instructions: fail(aid+": concise unique child instruction required")
  instructions.add(ins)
  if [h.get("level") for h in a.get("hints",[])]!=[1,2]: fail(aid+": two progressive hints required")
  fb=a.get("feedback",{})
  if not all(fb.get(k) for k in ("correctTextFa","incorrectTextFa","explanationFa")): fail(aid+": feedback incomplete")
  ev=a.get("evidence",{})
  if not ev.get("captureCorrectness") or not ev.get("captureHintUse"): fail(aid+": evidence flags incomplete")
  p=a["interaction"]["promptData"]; t=a["interaction"]["type"]
  if t=="compare_sets":
   expected="equal" if p["leftCount"]==p["rightCount"] else ("left_more" if p["leftCount"]>p["rightCount"] else "right_more")
   if a["answerKey"]["expected"]!=expected: fail(aid+": compare_sets answer mismatch")
  elif t=="equality_symbol":
   if set(p["answerOptions"])!={"equal","different"}: fail(aid+": equality options invalid")
   expected="equal" if p["leftCount"]==p["rightCount"] else "different"
   if a["answerKey"]["expected"]!=expected or "≠" in json.dumps(a,ensure_ascii=False): fail(aid+": equality semantics/glyph invalid")
  elif t=="combine_groups":
   if p["firstCount"]+p["secondCount"]!=8 or a["answerKey"]["expected"]!=8 or 8 not in p["answerOptions"]: fail(aid+": number 8 must be 5+3")
  elif t=="continue_pattern":
   seq=p.get("sequence",[]); unit=p.get("repeatingUnit",[]); opts=p.get("answerOptions",[])
   if not seq or not unit or not set(seq).issubset({"leaf","star","heart"}) or not set(unit).issubset({"leaf","star","heart"}): fail(aid+": unsupported or empty visual pattern")
   if any(token!=unit[i%len(unit)] for i,token in enumerate(seq)): fail(aid+": pattern sequence does not follow its declared repeating unit")
   if a["answerKey"].get("expected") not in opts: fail(aid+": pattern answer must be an available option")
   if p.get("answerLabels") and a["answerKey"].get("expected") not in p["answerLabels"]: fail(aid+": pattern language answer has no label")
   if p.get("constructionLength"):
    if p.get("constructionLength")!=6 or len(p.get("constructionTiles",[]))<2: fail(aid+": construction pattern needs six slots and source tiles")
    expected="|".join(unit[i%len(unit)] for i in range(6))
    if a["answerKey"].get("expected")!=expected: fail(aid+": constructed pattern answer does not repeat the declared unit")
   elif not p.get("answerLabels"):
    expected=unit[len(seq)%len(unit)]
    if a["answerKey"].get("expected")!=expected: fail(aid+": next pattern token does not match the repeating unit")
  elif t=="data_grid":
   categories=p.get("categories",[]); target=next((x for x in categories if x.get("categoryId")==p.get("targetCategoryId")),None)
   if p.get("visualMode")!="tally" or len(categories)!=4 or target is None: fail(aid+": tally chart needs four categories and a valid target")
   if any(x.get("count") not in range(1,6) for x in categories) or len({x.get("categoryId") for x in categories})!=4: fail(aid+": tally categories must be unique and have counts 1 to 5")
   if a["answerKey"].get("expected")!=target["count"] or target["count"] not in p.get("answerOptions",[]): fail(aid+": tally answer differs from requested row")
   if "چوب‌خط" not in a["instruction"]["textFa"]: fail(aid+": tally instruction missing")
  elif t=="count_objects":
   if "objectCount" in p:
    if p["objectCount"]!=8 or a["answerKey"]["expected"]!=8 or 8 not in p["answerOptions"]: fail(aid+": number 8 count/number link invalid")
   else:
    ids=[o["id"] for o in p["objects"]]
    if len(ids)!=8 or len(set(ids))!=8 or set(ids)!=set(a["answerKey"]["expected"]): fail(aid+": eight countable unique objects required")
print("World 3 Section 11 validated: 4 Draft lessons, 17 Activities, 28 canonical Stages; no Runtime leakage.")
