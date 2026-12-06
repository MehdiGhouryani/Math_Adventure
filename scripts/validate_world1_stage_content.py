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
  activity_by_id={a['activityId']:a for a in acts}
  for st in stages:
   linked=[activity_by_id[x] for x in st.get('activityIds',[]) if x in activity_by_id]
   if st['stageId'] not in ('story_context','learning_evidence'):
    actual_skills={skill for activity in linked for skill in activity.get('skillIds',[])}
    if actual_skills!=set(st.get('skillIds',[])):
     fail(f"{lesson['lessonId']}/{st['stageId']}: stage skill trace differs from linked activities")
    actual_components={component for activity in linked for component in activity.get('componentIds',[])}
    if actual_components!=set(st.get('componentIds',[])):
     fail(f"{lesson['lessonId']}/{st['stageId']}: stage components differ from linked activities")
    if any(activity.get('stageId')!=st['stageId'] for activity in linked):
     fail(f"{lesson['lessonId']}/{st['stageId']}: linked activity declares a different stage")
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
 compare_lesson=next(x for x in lessons if x['lessonId']=='g1-compare-sets-001')
 compare_stage=next(x for x in compare_lesson['stageMap'] if x['stageId']=='visual_representation')
 compare_activity=next(x for x in compare_lesson['activities'] if x['activityId']=='g1-data-grid-002-a1')
 grid=compare_activity['interaction']['promptData']
 if compare_activity.get('stageId')!='visual_representation' or grid.get('targetCategoryId')!='leaves' or next((item.get('count') for item in grid.get('categories',[]) if item.get('categoryId')=='leaves'),None)!=3:
  fail('compare visual activity must remain the three-leaf DataGrid task')
 if 'ردیف برگ‌ها' not in compare_stage['childPromptFa'] or 'سه خانه' not in compare_stage['narrativeFa'] or 'ردیف پرنده‌ها' not in compare_stage['misconceptionFa']:
  fail('compare visual stage must describe the linked DataGrid rows, not one-to-one pairing')
 if 'جفت' in compare_stage['childPromptFa'] or 'جفت' in compare_stage['narrativeFa']:
  fail('compare visual stage still describes pairing instead of reading the linked DataGrid')
 compare_pairing_stage=next(x for x in compare_lesson['stageMap'] if x['stageId']=='hands_on')
 pairing_activity=next(x for x in compare_lesson['activities'] if x['activityId']=='g1-compare-sets-001-a1')
 pairing_prompt=pairing_activity['interaction']['promptData']
 if pairing_activity.get('stageId')!='hands_on' or pairing_activity['interaction'].get('type')!='compare_sets' or pairing_prompt.get('leftCount')!=3 or pairing_prompt.get('rightCount')!=3 or pairing_activity['answerKey'].get('expected')!='equal':
  fail('compare hands-on activity must remain the three-versus-three equality PairingBoard task')
 if not all(token in pairing_activity['instruction']['textFa'] for token in ('گروه اول','گروه دوم','ثبت مقایسه')) or 'پاسخ مناسب را انتخاب کن' in pairing_activity['instruction']['textFa']:
  fail('compare hands-on instruction must explain the real first-side/paired-second-side tap flow and submission')
 if not all(token in compare_pairing_stage['experienceFa'] for token in ('گروه اول','گروه دوم','جفت')) or 'ثبت مقایسه' not in compare_pairing_stage['experienceFa']:
  fail('compare hands-on stage must explain how to build and submit one-to-one pairs')
 if 'تمرین مکمل' not in compare_lesson['objectiveFa'] or 'جدول ساده' not in compare_lesson['objectiveFa']:
  fail('compare lesson objective must distinguish the primary comparison goal from the complementary data-table task')
 compare_stages={item['stageId']:item for item in compare_lesson['stageMap']}
 compare_activities={item['activityId']:item for item in compare_lesson['activities']}
 guided_compare=compare_activities['g1-compare-sets-001-a3']
 guided_prompt=guided_compare['interaction']['promptData']
 if guided_prompt.get('leftCount')!=4 or guided_prompt.get('rightCount')!=3 or guided_compare['answerKey'].get('expected')!='left_more':
  fail('compare guided activity must remain the four-versus-three one-to-one comparison')
 if 'برگِ بدون جفت' not in compare_stages['guided_practice']['childPromptFa'] or 'چهار برگ' not in compare_stages['guided_practice']['narrativeFa']:
  fail('compare guided stage must describe its four-versus-three pairing activity')
 if guided_compare['interaction']['promptData'].get('assetId')!='leaf.token' or guided_compare.get('assets',[{}])[0].get('assetId')!='leaf.token':
  fail('compare guided pairing visuals and declared activity asset must both use leaf tokens')
 if 'برگ‌ها را جفت کن' not in guided_compare['instruction']['textFa'] or 'یک برگ بدون جفت' not in guided_compare['feedback']['correctTextFa']:
  fail('compare guided activity instruction and feedback must match the rendered leaf tokens')
 symbol_compare=compare_activities['g1-compare-sets-001-a2']
 if 'کدام نشانه' not in compare_stages['language_symbol']['childPromptFa'] or symbol_compare['answerKey'].get('expected')!='equal':
  fail('compare language-symbol stage must ask for the equality sign')
 transfer_compare=compare_activities['g1-compare-sets-001-a4']
 transfer_prompt=transfer_compare['interaction']['promptData']
 if transfer_prompt.get('leftCount')!=2 or transfer_prompt.get('rightCount')!=4 or transfer_compare['answerKey'].get('expected')!='right_more':
  fail('compare transfer activity must remain the two-versus-four new-context comparison')
 if 'کدام سبد مهرهٔ بیشتری دارد؟' not in compare_stages['learning_transfer']['childPromptFa'] or 'دو مهره' not in compare_stages['learning_transfer']['narrativeFa']:
  fail('compare transfer stage must describe the linked two-versus-four seed comparison')
 pattern_lesson=next(x for x in lessons if x['lessonId']=='g1-pattern-001')
 pattern_transfer=next(x for x in pattern_lesson['activities'] if x['activityId']=='g1-pattern-001-a1')
 pattern_prompt=pattern_transfer['interaction']['promptData']
 if pattern_prompt.get('sequence')!=['star','heart','star','heart','star'] or pattern_prompt.get('repeatingUnit')!=['star','heart'] or pattern_transfer['answerKey'].get('expected')!='heart':
  fail('pattern transfer must use the new star-heart unit and its correct next item')
 pattern_stage=next(x for x in pattern_lesson['stageMap'] if x['stageId']=='learning_transfer')
 if 'ستاره و قلب' not in pattern_stage['experienceFa'] or 'نشانه‌های تازه' not in pattern_stage['objectiveFa']:
  fail('pattern transfer stage copy must describe the changed symbols in its linked activity')
 # Derive every supported activity's expected answer from its prompt data.
 for lesson in lessons:
  lesson_skill_union={skill for activity in lesson.get('activities',[]) for skill in activity.get('skillIds',[])}
  if lesson_skill_union!=set(lesson.get('skillIds',[])):
   fail(f"{lesson['lessonId']}: lesson skills must exactly match the skills evidenced by its activities")
  for activity in lesson.get('activities',[]):
   interaction=activity.get('interaction',{})
   builtin_assets={'bead.teal','token.default'}
   referenced_assets=set()
   def collect_asset_ids(value):
    if isinstance(value,dict):
     for key,item in value.items():
      if key in ('assetId','itemAssetId') and isinstance(item,str): referenced_assets.add(item)
      else: collect_asset_ids(item)
    elif isinstance(value,list):
     for item in value: collect_asset_ids(item)
   collect_asset_ids(interaction.get('promptData',{}))
   declared_assets={item.get('assetId') for item in activity.get('assets',[])}
   undeclared_assets=referenced_assets-builtin_assets-declared_assets
   if undeclared_assets:
    fail(f"{activity.get('activityId')}: prompt references assets absent from its activity manifest: {sorted(undeclared_assets)}")
   kind=interaction.get('type')
   data=interaction.get('promptData',{})
   expected=activity.get('answerKey',{}).get('expected')
   aid=activity.get('activityId')
   options=data.get('answerOptions')
   if isinstance(options,list) and expected not in options:
    fail(f'{aid}: expected answer is not present in the learner-facing answer options')
   if kind=='compare_sets':
    left,right=data.get('leftCount'),data.get('rightCount')
    derived='left_more' if left>right else 'right_more' if right>left else 'equal'
    if expected!=derived: fail(f'{aid}: compare_sets answer does not match the two group counts')
   elif kind=='number_neighbor':
    shown=data.get('shownNumber')
    relation=data.get('relation')
    derived=shown-1 if relation=='before' else shown+1 if relation=='after' else None
    if derived is None or expected!=derived: fail(f'{aid}: number_neighbor answer does not match BEFORE/AFTER prompt data')
   elif kind=='combine_groups':
    if expected!=data.get('firstCount',0)+data.get('secondCount',0):
     fail(f'{aid}: combine_groups answer does not equal the sum of both groups')
   elif kind=='remove_objects':
    if expected!=data.get('totalCount',0)-data.get('removedCount',0):
     fail(f'{aid}: remove_objects answer does not equal the remaining quantity')
   elif kind=='data_grid':
    target=data.get('targetCategoryId')
    if data.get('visualMode')=='combined_tally':
     count=sum(item.get('count',0) for item in data.get('categories',[]))
     if len(data.get('categories',[]))!=2 or target!='combined':
      fail(f'{aid}: combined_tally must have exactly two source groups and target combined')
    else:
     count=next((item.get('count') for item in data.get('categories',[]) if item.get('categoryId')==target),None)
    if count is None or expected!=count:
     fail(f'{aid}: DataGrid answer does not match its target row or combined sum')
   elif kind=='continue_pattern':
    sequence=data.get('sequence',[])
    unit=data.get('repeatingUnit',[])
    if not sequence or not unit or any(value!=unit[index%len(unit)] for index,value in enumerate(sequence)):
     fail(f'{aid}: pattern sequence does not follow its declared repeating unit')
    answer_labels=data.get('answerLabels')
    if answer_labels:
     label=answer_labels.get(expected,'')
     symbol_names={'leaf':'برگ','star':'ستاره','heart':'قلب'}
     count_words={1:'یک',2:'دو',3:'سه',4:'چهار'}
     if not label or any(f"{count_words.get(unit.count(symbol),unit.count(symbol))} {symbol_names.get(symbol,symbol)}" not in label for symbol in set(unit)):
      fail(f'{aid}: selected pattern-unit label does not describe the declared repeating unit')
    else:
     derived=unit[len(sequence)%len(unit)]
     if expected!=derived: fail(f'{aid}: pattern answer does not match the next item in its repeating unit')
   elif kind=='shape_question':
    shape=data.get('shapeId')
    mode=data.get('questionMode')
    expected_feature_count = {'triangle': 3, 'square': 4, 'rectangle': 4}.get(shape)
    if mode in ('sides','corners','rods','edges') and expected_feature_count is not None and expected not in (expected_feature_count, str(expected_feature_count)):
     fail(f'{aid}: shape feature count does not match the authored geometry')
   elif kind=='count_objects':
    if 'objectCount' in data and expected!=data['objectCount']:
     fail(f'{aid}: count_objects numeric answer does not match objectCount')
    if 'objects' in data and expected!=[item.get('id') for item in data['objects']]:
     fail(f'{aid}: count_objects selection answer does not match the authored object IDs')
   elif kind=='story_choice':
    option_ids={item.get('optionId') for item in data.get('options',[])}
    if expected not in option_ids: fail(f'{aid}: story_choice answer is not one of its authored options')
   elif kind=='category_sort':
    categories={item.get('categoryId') for item in data.get('categories',[])}
    derived={item.get('itemId'):item.get('categoryId') for item in data.get('items',[])}
    if not derived or expected!=derived or any(value not in categories for value in derived.values()):
     fail(f'{aid}: category_sort answer does not match the authored item categories')
 generic_transfer='برای انتقال، شیء یا چیدمان را عوض کن اما هدف ریاضی را ثابت نگه دار.'
 for lesson in lessons:
  for stage in lesson['stageMap']:
   if stage['transferCueFa']==generic_transfer:
    fail(f"{lesson['lessonId']}/{stage['stageId']}: generic transfer placeholder must be replaced with stage-accurate guidance")
 number_build_transfer=next(x for x in next(x for x in lessons if x['lessonId']=='g1-number-build-001')['stageMap'] if x['stageId']=='learning_transfer')
 if 'یک مهره و چهار مهره' not in number_build_transfer['transferCueFa'] or 'NUM-007' not in number_build_transfer['pedagogyNoteFa']:
  fail('number-build transfer must describe the linked 1+4 composition task and its skill')
 number_build_transfer_stage=next(x for x in next(x for x in lessons if x['lessonId']=='g1-number-build-001')['stageMap'] if x['stageId']=='learning_transfer')
 if '۱ و ۴' not in number_build_transfer_stage['childPromptFa']:
  fail('number-build transfer learner prompt must ask for the linked 1+4 composition task')
 number_build_transfer_activity=next(x for x in next(x for x in lessons if x['lessonId']=='g1-number-build-001')['activities'] if x['activityId']=='g1-number-build-001-a7')
 if number_build_transfer_activity['interaction']['promptData'].get('assetId')!='bead.teal' or [item.get('assetId') for item in number_build_transfer_activity.get('assets',[])]!=['bead.teal']:
  fail('number-build transfer must declare the same bead asset that its renderer displays')
 number_build_combine_activity=next(x for x in next(x for x in lessons if x['lessonId']=='g1-number-build-001')['activities'] if x['activityId']=='g1-number-build-001-a2')
 if number_build_combine_activity['interaction']['promptData'].get('assetId')!='bead.teal' or [item.get('assetId') for item in number_build_combine_activity.get('assets',[])]!=['bead.teal']:
  fail('number-build hands-on combine task must display and declare beads, matching its learner copy')
 if 'یک مهره داشتیم' not in number_build_transfer_activity['instruction']['textFa'] or 'یک مهره' not in number_build_transfer_stage['narrativeFa']:
  fail('number-build transfer learner copy must match its rendered bead objects')
 compare_transfer_activity=next(x for x in compare_lesson['activities'] if x['activityId']=='g1-compare-sets-001-a4')
 if 'مهرهٔ بیشتری' not in compare_transfer_activity['instruction']['textFa'] or 'مهرهٔ بیشتری' not in compare_stages['learning_transfer']['childPromptFa']:
  fail('compare transfer copy must identify the rendered bead tokens consistently')
 pattern=next(x for x in lessons if x['lessonId']=='g1-pattern-001')
 pattern_hands=next(x for x in pattern['stageMap'] if x['stageId']=='hands_on')
 if 'دست‌ورزی فیزیکی را اجرا نمی‌کند' not in pattern_hands['pedagogyNoteFa'] or 'a2' not in pattern_hands['evidencePlanFa']:
  fail('pattern hands-on stage must not claim physical manipulation from a tap-only pattern choice')
 combine_hands=next(x for x in next(x for x in lessons if x['lessonId']=='g1-combine-remove-001')['stageMap'] if x['stageId']=='hands_on')
 if 'دست‌ورزی واقعی نیست' not in combine_hands['pedagogyNoteFa'] or 'a3' not in combine_hands['evidencePlanFa']:
  fail('combine-remove hands-on stage must disclose that its story-choice activity is not physical manipulation')
 number_neighbor=next(x for x in lessons if x['lessonId']=='g1-number-neighbor-001')
 neighbor_stages={x['stageId']:x for x in number_neighbor['stageMap']}
 neighbor_activities={x['activityId']:x for x in number_neighbor['activities']}
 expected_relations={
  'hands_on':('g1-number-neighbor-001-a3',5,'after','از پنج یک خانه جلو برو؛ کجا می‌رسی؟'),
  'visual_representation':('g1-number-neighbor-001-a4',7,'before','یک عدد پیش از هفت کدام است؟'),
  'language_symbol':('g1-number-neighbor-001-a1',4,'before','یک عدد پیش از چهار کدام است؟'),
  'guided_practice':('g1-number-neighbor-001-a5',4,'after','از چهار یک خانه جلو برو؛ به کدام عدد می‌رسی؟'),
  'learning_transfer':('g1-number-neighbor-001-a2',3,'after','با عدد شروع تازه، همسایه را پیدا می‌کنی؟')
 }
 for stage_id,(activity_id,shown,relation,prompt) in expected_relations.items():
  activity=neighbor_activities[activity_id]
  prompt_data=activity['interaction']['promptData']
  if prompt_data.get('shownNumber')!=shown or prompt_data.get('relation')!=relation:
   fail(f'number-neighbor {stage_id}: linked prompt relation changed unexpectedly')
  if neighbor_stages[stage_id]['childPromptFa']!=prompt:
   fail(f'number-neighbor {stage_id}: learner prompt must match the exact BEFORE/AFTER task')
 shapes_data=next(x for x in lessons if x['lessonId']=='g1-shapes-data-001')
 shapes_stages={x['stageId']:x for x in shapes_data['stageMap']}
 shapes_activities={x['activityId']:x for x in shapes_data['activities']}
 if shapes_activities['g1-shapes-data-001-a1']['interaction']['promptData'].get('questionMode')!='identify' or 'نام این شکل چیست؟' not in shapes_stages['visual_representation']['childPromptFa']:
  fail('shapes-data visual stage must ask for shape identification, not feature counting')
 if shapes_activities['g1-shapes-data-001-a2']['interaction']['promptData'].get('questionMode')!='corners' or 'چند گوشه' not in shapes_stages['language_symbol']['childPromptFa']:
  fail('shapes-data language stage must ask for the linked corner-count task')
 shapes_guided=shapes_stages['guided_practice']
 tally_activity=shapes_activities['g1-shapes-data-001-a4']
 tally_prompt=tally_activity['interaction']['promptData']
 tally_counts={item['categoryId']:item['count'] for item in tally_prompt['categories']}
 if tally_prompt.get('visualMode')!='tally' or tally_prompt.get('targetCategoryId')!='birds' or tally_counts!={'birds':3,'cats':2} or tally_activity['answerKey'].get('expected')!=3:
  fail('shapes-data tally activity must retain the authored birds/cats rows and the bird-count answer')
 if 'هر ردیف' not in tally_activity['instruction']['textFa'] or 'اشیای همان ردیف' not in tally_activity['instruction']['textFa']:
  fail('shapes-data tally instruction must explain that every row is matched to its objects before submission')
 if not all(token in shapes_guided['childPromptFa'] for token in ('همهٔ ردیف‌ها','چوب‌خط','دسته‌بندی')) or 'سه شیء' not in shapes_guided['experienceFa']:
  fail('shapes-data guided stage must sequence full-row tally completion before independent object sorting')
 if 'تعداد اشیایش' not in shapes_guided['hintFa'] or 'سه شیء' not in shapes_guided['successFeedbackFa'] or 'هر شیء' not in shapes_guided['gentleCorrectionFa']:
  fail('shapes-data guided guidance and feedback must support both distinct activities')
 sort_activity=shapes_activities['g1-shapes-data-001-a6']
 sort_prompt=sort_activity['interaction']['promptData']
 if sort_activity['interaction'].get('type')!='category_sort' or len(sort_prompt.get('items',[]))!=3 or set(item['categoryId'] for item in sort_prompt['items'])!={'leaves','animals','tools'}:
  fail('shapes-data second guided activity must remain the three-item leaf/bird/tool category sort')
 if 'a4' not in shapes_guided['evidencePlanFa'] or 'a6' not in shapes_guided['evidencePlanFa']:
  fail('shapes-data guided stage must retain separate evidence for tally and sorting')
 counting=next(x for x in lessons if x['lessonId']=='g1-counting-001')
 counting_visual=next(x for x in counting['stageMap'] if x['stageId']=='visual_representation')
 counting_visual_activity=next(x for x in counting['activities'] if x['activityId']=='g1-counting-001-a2')
 if counting_visual_activity['interaction']['promptData'].get('layoutVariant')!='new-layout' or 'چیدمان باغی' not in counting_visual['pedagogyNoteFa'] or 'قاب پنج‌خانه‌ای' in counting_visual['narrativeFa']:
  fail('counting visual stage must describe the GardenCountTotalBoard layout, not a five-frame')
 if set(counting_visual_activity.get('componentIds',[]))!=set(counting_visual.get('componentIds',[])) or 'GardenCountTotalBoard' not in counting_visual.get('componentIds',[]):
  fail('counting visual stage components must match the actual GardenCountTotalBoard renderer')
 number_build=next(x for x in lessons if x['lessonId']=='g1-number-build-001')
 number_build_stages={x['stageId']:x for x in number_build['stageMap']}
 number_build_activities={x['activityId']:x for x in number_build['activities']}
 if 'هدف اصلی' not in number_build['objectiveFa'] or 'تمرین مکمل' not in number_build['objectiveFa'] or 'ساخت مثلث' not in number_build['objectiveFa'] or 'خواندن جدول' not in number_build['objectiveFa']:
  fail('number-build lesson objective must distinguish the core number-five goal from complementary geometry/data practice')
 if 'هدف اصلی' not in number_build_stages['hands_on']['objectiveFa'] or 'تمرین مکمل' not in number_build_stages['hands_on']['objectiveFa']:
  fail('number-build hands-on stage must distinguish combining five from supplementary shape construction')
 if 'هدف اصلی' not in number_build_stages['guided_practice']['objectiveFa'] or 'تمرین مکمل' not in number_build_stages['guided_practice']['objectiveFa']:
  fail('number-build guided stage must distinguish finger quantity representation from complementary data reading')
 geometry_stage=number_build_stages['visual_representation']
 geometry_activity=number_build_activities['g1-number-build-001-a5']
 if geometry_activity['interaction']['promptData'].get('shapeId')!='triangle' or geometry_activity['answerKey'].get('expected')!='3':
  fail('number-build visual activity must remain the triangle side-count task')
 if 'مثلث چند ضلع دارد؟' not in geometry_stage['childPromptFa'] or 'مثلث' not in geometry_stage['narrativeFa']:
  fail('number-build visual stage copy must describe the linked triangle side-count task')
 hands_on_stage=number_build_stages['hands_on']
 if 'نقطه‌های شکل' not in hands_on_stage['childPromptFa'] or 'شکل' not in hands_on_stage['successFeedbackFa']:
  fail('number-build hands-on stage must acknowledge both combining groups and building a shape')
 guided_number_stage=number_build_stages['guided_practice']
 if 'ردیف دانه‌ها' not in guided_number_stage['childPromptFa'] or 'فقط ردیف' not in guided_number_stage['hintFa']:
  fail('number-build guided stage must explicitly distinguish finger and DataGrid tasks')
 combine_remove=next(x for x in lessons if x['lessonId']=='g1-combine-remove-001')
 pattern_transfer_instruction=next(x for x in pattern_lesson['activities'] if x['activityId']=='g1-pattern-001-a1')['instruction']['textFa']
 if 'ستاره، قلب، ستاره، قلب، ستاره' not in pattern_transfer_instruction:
  fail('pattern transfer activity instruction must match its star-heart prompt data')
 combine_remove_visual=next(x for x in combine_remove['stageMap'] if x['stageId']=='visual_representation')
 if 'چهار انگشت باز' not in combine_remove_visual['childPromptFa'] or 'مقایسهٔ تصویر قبل و بعد' not in combine_remove_visual['pedagogyNoteFa']:
  fail('combine-remove visual stage must describe its finger-quantity activity and limit its evidence claim')
 combine_remove_symbol=next(x for x in combine_remove['stageMap'] if x['stageId']=='language_symbol')
 if 'کدام نشانه با پیوستن دانه‌ها جور است؟' not in combine_remove_symbol['childPromptFa']:
  fail('combine-remove language stage must ask for the operation symbol used by its linked activity')
 combine_stages={x['stageId']:x for x in combine_remove['stageMap']}
 if set(combine_stages['learning_evidence']['skillIds'])!=set(combine_remove['skillIds']):
  fail('combine-remove evidence stage must enumerate every lesson skill')
 transfer_stage=combine_stages['learning_transfer']
 if 'شاهد انتقال مهارت SUB-001' not in transfer_stage['transferCueFa'] or 'سه تمرین تکمیلی' not in transfer_stage['pedagogyNoteFa']:
  fail('combine-remove transfer stage must distinguish subtraction transfer from independent pattern/geometry/data tasks')
 if 'a1 برای SUB-001' not in transfer_stage['evidencePlanFa'] or 'a4 برای PAT-001' not in transfer_stage['evidencePlanFa'] or 'a5 برای GEO-003' not in transfer_stage['evidencePlanFa'] or 'a7 برای DAT-001' not in transfer_stage['evidencePlanFa']:
  fail('combine-remove transfer evidence must keep the four activity skill traces independent')
 pattern_review=next(x for x in combine_remove['activities'] if x['activityId']=='g1-combine-remove-001-a4')
 pattern_review_data=pattern_review['interaction']['promptData']
 if pattern_review_data.get('sequence')!=['leaf','leaf','star','leaf','leaf'] or pattern_review['answerKey'].get('expected')!='star':
  fail('combine-remove pattern review must preserve the authored leaf-leaf-star sequence and next-item answer')
 if 'چه شکلی پس از این ردیف می‌آید؟' not in pattern_review['instruction']['textFa']:
  fail('combine-remove pattern review instruction must ask for the next shape, not the repeating unit')
 if 'چهار کارت مستقل' not in transfer_stage['experienceFa'] or 'پاسخ، بازخورد و پیشرفت هر کارت جدا ثبت می‌شود' not in transfer_stage['interactionPlanFa']:
  fail('combine-remove transfer stage must explain its four independent review cards')
 counting=next(x for x in lessons if x['lessonId']=='g1-counting-001')
 counting_activities={x['activityId']:x for x in counting['activities']}
 counting_stages={x['stageId']:x for x in counting['stageMap']}
 # Every activity-backed stage in the reference counting lesson must describe
 # the same interaction and use the same component family as its linked activity.
 for stage_id in ('visual_representation','language_symbol','guided_practice','learning_transfer'):
  stage=counting_stages[stage_id]
  if len(stage.get('activityIds',[]))!=1: fail(f'counting {stage_id}: expected one linked activity')
  activity=counting_activities[stage['activityIds'][0]]
  if set(stage.get('componentIds',[]))!=set(activity.get('componentIds',[])):
   fail(f'counting {stage_id}: stage components differ from linked activity')
 visual=counting_stages['visual_representation']
 if 'پنج برگ' not in visual['childPromptFa'] or 'برگ' not in visual['narrativeFa']:
  fail('counting visual stage must describe the five-leaf activity')
 if 'مهره' in visual['childPromptFa']:
  fail('counting visual prompt refers to beads instead of leaves')
 symbol=counting_stages['language_symbol']
 if 'پنج برگ' not in symbol['childPromptFa'] or 'نماد' not in symbol['experienceFa']:
  fail('counting symbol stage must link five leaves to the numeral')
 guided=counting_stages['guided_practice']
 guided_activity=counting_activities['g1-counting-001-a3']
 guided_prompt=guided_activity['interaction']['promptData']
 if guided_prompt.get('layoutVariant')!='subitizing-dots' or guided_activity['answerKey'].get('evaluationType')!='numeric_value' or guided_activity['answerKey'].get('expected')!=3:
  fail('counting guided activity must remain a three-object visual quantity choice')
 if 'بدون لمس تک‌تک' not in guided['childPromptFa'] or 'لمس مهره‌ها برای ثبت پاسخ لازم نیست' not in guided['interactionPlanFa']:
  fail('counting guided stage must not require one-by-one touching')
 transfer=counting_stages['learning_transfer']
 transfer_activity=counting_activities['g1-counting-001-a5']
 if transfer_activity['answerKey'].get('evaluationType')!='unique_selection' or len(transfer_activity['interaction']['promptData'].get('objects',[]))!=5:
  fail('counting transfer must retain five uniquely selectable leaves')
 if 'پنج برگ' not in transfer['experienceFa'] or 'فقط یک‌بار' not in transfer['childPromptFa']:
  fail('counting transfer stage must describe one-to-one counting of five leaves')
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
