#!/usr/bin/env python3
"""Validate the separate app-authored guided numeral-tracing draft."""
import json
from pathlib import Path
from jsonschema import Draft202012Validator
ROOT=Path(__file__).resolve().parents[1]
SLICE=ROOT/"docs/curriculum/vertical_slices/world-2-section-07/g1-world2-number-trace-1-2-001"
def load(p): return json.loads(p.read_text(encoding="utf-8"))
def fail(m): raise SystemExit("FAIL: "+m)
def main():
 c=load(SLICE/"ACTIVITY_CANDIDATES_V0.1.json"); m=load(SLICE/"STAGE_MAP_V0.1.json")
 lesson=(SLICE/"LESSON_DESIGN_SPEC_V0.1_FA.md").read_text(encoding="utf-8")
 pack=load(ROOT/"android/app/src/main/assets/pilot_pack_01.sample.json")
 if c.get("lessonId")!="g1-world2-number-trace-1-2-001" or m.get("lessonId")!=c["lessonId"]: fail("lesson identity mismatch")
 if c.get("status")!="design_draft_not_for_production" or m.get("status")!="design_draft_not_for_production": fail("lesson must remain Draft")
 acts=c.get("activities",[])
 if len(acts)!=2: fail("separate trace lesson must contain exactly two Activities")
 schemas=[
  (ROOT/"contracts/activity.schema.json",acts),
  (ROOT/"contracts/lesson-stage-map.schema.json",[m])
 ]
 for schema_path,docs in schemas:
  validator=Draft202012Validator(load(schema_path))
  for doc in docs:
   errors=sorted(validator.iter_errors(doc),key=lambda e:list(e.path))
   if errors: fail(f"{doc.get('activityId',doc.get('lessonId'))}: {errors[0].message}")
 expected={"g1-world2-number-trace-1-2-001-a1":(1,"guided_practice"),"g1-world2-number-trace-1-2-001-a2":(2,"learning_transfer")}
 byid={a["activityId"]:a for a in acts}
 if set(byid)!=set(expected): fail("trace Activity IDs do not match the dedicated slice")
 for aid,(n,stage_id) in expected.items():
  a=byid[aid]; i=a["interaction"]; p=i["promptData"]; ans=a["answerKey"]
  if a.get("stageId")!=stage_id or i.get("type")!="trace_number" or i.get("responseMode")!="draw_trace": fail(aid+": incorrect trace interaction/stage")
  expected_persian_digit = "۱" if n == 1 else "۲"
  instruction = a.get("instruction", {}).get("textFa", "")
  if f"عدد {expected_persian_digit}" not in instruction or not instruction.endswith("."):
   fail(aid+": learner-facing tracing instruction must use the correct Persian digit and full stop")
  if p.get("number")!=n or p.get("templateVersion")!="fa-grade1-v1": fail(aid+": incorrect numeral/template")
  if ans.get("evaluationType")!="number_trace" or ans.get("expected")!=n: fail(aid+": incorrect answer contract")
  if a.get("skillIds")!=["MA-G1-NUM-001"]: fail(aid+": unexpected Skill attribution")
  if "نوشتن آزاد" not in a.get("feedback",{}).get("explanationFa",""): fail(aid+": missing handwriting limitation")
  src=a.get("sourceTrace",{})
  if src.get("sectionNumbers")!=[7] or src.get("printedPages")!=[43,49] or src.get("sourceType")!="original_product_content": fail(aid+": invalid Source Trace")
  if n==2 and a.get("evidence",{}).get("transferType")!="near": fail(aid+": near transfer not declared")
 keys=["story","hands_on","visual_model","math_symbol","guided_practice","transfer","evidence"]
 stages=m.get("stages",[])
 if [s.get("key") for s in stages]!=keys or [s.get("step") for s in stages]!=list(range(1,8)): fail("canonical seven-stage sequence changed")
 mapping={"story":"story_context","hands_on":"hands_on","visual_model":"visual_representation","math_symbol":"language_symbol","guided_practice":"guided_practice","transfer":"learning_transfer","evidence":"learning_evidence"}
 linked=[]
 for s in stages:
  for aid in s.get("activityIds",[]):
   if aid not in byid or byid[aid].get("stageId")!=mapping[s["key"]]: fail(s["key"]+": invalid Activity link")
   linked.append(aid)
  skills={x for aid in s.get("activityIds",[]) for x in byid[aid].get("skillIds",[])}
  if s.get("activityIds") and skills!=set(s.get("skillIds",[])): fail(s["key"]+": linked Skill IDs mismatch")
 if len(linked)!=2 or len(set(linked))!=2 or set(linked)!=set(byid): fail("both trace Activities must be linked exactly once")
 b={s["key"]:s for s in stages}
 if b["hands_on"].get("activityIds")!=[] or b["hands_on"].get("interaction",{}).get("mode")!="offline_manipulative": fail("hands_on must be physical, with no digital Attempt")
 if b["visual_model"].get("interaction",{}).get("mode")!="trace_path_preview": fail("visual stage must describe trace preview")
 if b["math_symbol"].get("interaction",{}).get("mode")!="numeral_identity_prompt": fail("symbol stage must describe numeral identity")
 if b["guided_practice"].get("interaction",{}).get("type")!="trace_number" or b["transfer"].get("interaction",{}).get("type")!="trace_number": fail("practice/transfer must use trace renderer")
 for key in ("story","hands_on","visual_model","math_symbol","evidence"):
  if b[key].get("activityIds")!=[]: fail(key+": must not invent a scored Activity")
 if m.get("source",{}).get("sectionNumbers")!=[7] or m.get("source",{}).get("printedPages")!=[43,49]: fail("Stage Map source span mismatch")
 runtime={a["activityId"] for l in pack.get("lessons",[]) for a in l.get("activities",[])}
 if set(byid)&runtime or pack.get("contentReleaseId")!="world-1-0.37.0-draft-001": fail("World 2 draft leaked into Runtime")
 sources={
 "ActivityModels":("android/app/src/main/java/com/mathadventure/app/core/learning/ActivityModels.kt",("data class TraceNumber","data class NumberTrace","NumberTraceEvaluator.evaluate")),
 "ActivityRendererRegistry":("android/app/src/main/java/com/mathadventure/app/core/learning/ActivityRendererRegistry.kt",('ActivityRendererDefinition("trace_number", setOf("draw_trace"), setOf("number_trace"))',)),
 "ActivityPromptRenderer":("android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt",("ActivityPrompt.TraceNumber","NumberWritingBoard")),
 "ActivityPromptStructureValidator":("android/app/src/main/java/com/mathadventure/app/data/content/ActivityPromptStructureValidator.kt",("ActivityPrompt.TraceNumber","fa-grade1-v1")),
 "ActivityAnswerOptionsValidator":("android/app/src/main/java/com/mathadventure/app/data/content/ActivityAnswerOptionsValidator.kt",("ActivityPrompt.TraceNumber","ExpectedAnswer.NumberTrace")),
 "ActivityContentValidator":("android/app/src/main/java/com/mathadventure/app/data/content/ActivityContentValidator.kt",('"trace_number"','"number_trace"')),
 "NumberTraceEvaluator":("android/app/src/main/java/com/mathadventure/app/core/learning/NumberTraceEvaluator.kt",("MAX_STROKES","MIN_COVERAGE","NumberTraceDraftCodec")),
 "NumberWritingBoard":("android/app/src/main/java/com/mathadventure/app/ui/NumberWritingBoard.kt",("detectDragGestures","بازگردانی","پاک‌کردن","بررسی مسیر")),
 "PilotContentRepository":("android/app/src/main/java/com/mathadventure/app/data/content/PilotContentRepository.kt",('"trace_number"','"number_trace"')),
 "PilotSessionViewModel":("android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotSessionViewModel.kt",("submitNumberTrace","sessionObserver.observe(pack)")),
 "PilotSessionObserver":("android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotSessionObserver.kt",("DRAFT_TYPE_NUMBER_TRACE","fun observe(pack: PilotContentPack)")),
 "ProgressPersistenceMappers":("android/app/src/main/java/com/mathadventure/app/data/progress/ProgressPersistenceMappers.kt",('"number_trace"',"ActivityResponse.NumberTrace")),
 "ProgressDraftContract":("android/app/src/main/java/com/mathadventure/app/data/progress/ProgressDraftModels.kt",('NUMBER_TRACE = "number_trace_state"',"MAX_JSON_LENGTH = 4_096")),
 "PilotProgressRepository":("android/app/src/main/java/com/mathadventure/app/data/progress/PilotProgressRepository.kt",("DRAFT_TYPE_NUMBER_TRACE = ProgressDraftContract.NUMBER_TRACE","INTERACTION_DRAFT_TYPES")),
 }
 for name,(path,tokens) in sources.items():
  content=(ROOT/path).read_text(encoding="utf-8")
  for token in tokens:
   if token not in content: fail(name+": missing implementation token "+token)
 db=(ROOT/"android/app/src/main/java/com/mathadventure/app/data/local/MathAdventureDatabase.kt").read_text(encoding="utf-8")
 if not any(x in db for x in ("version = 5","version=5")): fail("Room schema version changed unexpectedly")
 if "این قابلیت OCR یا تشخیص دست‌خط آزاد نیست" not in lesson or "تأیید آموزگار" not in lesson: fail("lesson must retain OCR/handwriting limitation and educator approval")
 print("PASS: dedicated two-Activity trace lesson, seven-stage map, typed persistence, Draft-only and Runtime v0.37 isolation")
if __name__=="__main__": main()
