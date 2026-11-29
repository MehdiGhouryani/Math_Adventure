#!/usr/bin/env python3
"""Validate authored Persian learning experiences for all 49 World 1 lesson stages."""
import json, sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
PACK=ROOT/'android/app/src/main/assets/pilot_pack_01.sample.json'
CURR=ROOT/'android/app/src/main/assets/grade1_curriculum_map.v1.json'
MODEL=ROOT/'android/app/src/main/java/com/mathadventure/app/data/content/ContentModels.kt'
REPO=ROOT/'android/app/src/main/java/com/mathadventure/app/data/content/PilotContentRepository.kt'
UI=ROOT/'android/app/src/main/java/com/mathadventure/app/ui/screens/LessonScreens.kt'
PILOT_UI=ROOT/'android/app/src/main/java/com/mathadventure/app/ui/screens/PilotActivityScreen.kt'
COMP=ROOT/'android/app/src/main/java/com/mathadventure/app/ui/LessonExperienceComponents.kt'
REQUIRED=['hookTitleFa','narrativeFa','childPromptFa','hintFa','successFeedbackFa','gentleCorrectionFa','misconceptionFa','pedagogyNoteFa','evidencePlanFa','interactionPlanFa','audioScriptFa','accessibilityFa']
EXPECTED=['story_context','hands_on','visual_representation','language_symbol','guided_practice','learning_transfer','learning_evidence']
def fail(m): raise SystemExit('FAIL: '+m)
def main():
 d=json.loads(PACK.read_text(encoding='utf-8')); c=json.loads(CURR.read_text(encoding='utf-8'))
 skill_ids={x['skillId'] for x in c['skills']}
 lessons=d['lessons']
 if len(lessons)!=7: fail(f'expected 7 lessons, got {len(lessons)}')
 activity_ids=set(); stages_total=0
 for lesson in lessons:
  acts=lesson.get('activities',[])
  for a in acts:
   aid=a['activityId']
   if aid in activity_ids: fail(f'duplicate activity id {aid}')
   activity_ids.add(aid)
  stages=lesson.get('stageMap',[])
  if len(stages)!=7: fail(f"{lesson['lessonId']}: expected seven stages")
  if [s['stageId'] for s in stages]!=EXPECTED: fail(f"{lesson['lessonId']}: stage order/keys mismatch")
  if len({s.get('childPromptFa','') for s in stages}) != 7: fail(f"{lesson['lessonId']}: child prompts must be stage-specific")
  for st in stages:
   stages_total+=1
   missing=[k for k in REQUIRED if not str(st.get(k,'')).strip()]
   if missing: fail(f"{lesson['lessonId']}/{st['stageId']}: missing {missing}")
   if len(st['narrativeFa']) < 45 or len(st['childPromptFa']) < 15: fail(f"{lesson['lessonId']}/{st['stageId']}: content too short to establish a useful experience")
   if st.get('educationalReviewStatus')!='draft_requires_educator_review': fail('content review status must remain Draft')
   if st.get('contentReadiness') not in ('content_draft_ready_for_educator_review','activity_content_draft_requires_educator_review'): fail('unexpected content readiness')
   if st['stageId'] not in ('story_context','learning_evidence') and not st.get('activityIds'): fail(f"required learning stage has no Activity ID: {lesson['lessonId']}/{st['stageId']}")
   unknown=set(st.get('skillIds',[]))-skill_ids
   if unknown: fail(f"unknown skills in {lesson['lessonId']}/{st['stageId']}: {unknown}")
   refs=set(st.get('activityIds',[]))-set(a['activityId'] for a in acts)
   if refs: fail(f"unknown activity refs in {lesson['lessonId']}/{st['stageId']}: {refs}")
   if st['stageId']=='story_context' and st.get('completionMode') not in ('lesson_entry','story_acknowledgement','unscored_guidance'):
    fail('story stage must not imply scored math evidence')
   if st['stageId']=='learning_evidence' and 'Mastery' in st['evidencePlanFa']:
    fail('evidence stage must not invent mastery')
 if stages_total!=49: fail(f'expected 49 stage content records, got {stages_total}')
 if len(activity_ids)!=41: fail(f'expected 41 executable activities, got {len(activity_ids)}')
 model=MODEL.read_text(encoding='utf-8'); repo=REPO.read_text(encoding='utf-8'); ui=UI.read_text(encoding='utf-8'); pilot_ui=PILOT_UI.read_text(encoding='utf-8'); comp=COMP.read_text(encoding='utf-8')
 for field in REQUIRED:
  if f'val {field}: String' not in model: fail(f'model field not declared: {field}')
  if f'{field} = stage.optString' not in repo: fail(f'JSON field not mapped by repository: {field}')
 if 'StageStoryCard(' not in ui or 'lessonId = lesson.lessonId' not in ui or 'stage.narrativeFa' not in comp or 'stage.hintFa' not in comp: fail('stage story/hint UI is not wired')
 if 'stage?.successFeedbackFa' not in pilot_ui or 'stage?.gentleCorrectionFa' not in pilot_ui: fail('stage-specific feedback is not wired')
 print(f'PASS: {len(lessons)} lessons, {stages_total} authored stage records, {len(activity_ids)} unique activities; all 35 activity-backed stages linked; Kotlin model/repository/UI bindings present; Draft status preserved')
 return 0
if __name__=='__main__': sys.exit(main())
