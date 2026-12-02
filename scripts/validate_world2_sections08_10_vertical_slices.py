#!/usr/bin/env python3
"""Schema and semantic QA for World 2 Sections 8-10 draft authoring slices."""
from pathlib import Path
import json
from jsonschema import Draft202012Validator
ROOT=Path(__file__).resolve().parents[1]
def load(p): return json.loads(p.read_text(encoding="utf-8"))
def fail(m): raise SystemExit("FAIL: "+m)
stage_schema=load(ROOT/"contracts/lesson-stage-map.schema.json")
activity_schema=load(ROOT/"contracts/activity.schema.json")
stage_validator=Draft202012Validator(stage_schema)
activity_validator=Draft202012Validator(activity_schema)
curr=load(ROOT/"android/app/src/main/assets/grade1_curriculum_map.v1.json")
graph=load(ROOT/"android/app/src/main/assets/grade1_skill_graph.v1.sample.json")
pack=load(ROOT/"android/app/src/main/assets/pilot_pack_01.sample.json")
if pack.get("contentReleaseId")!="world-1-0.37.0-draft-001":
    fail("World 2 Draft content must not replace or extend active Runtime release")
runtime_ids={a["activityId"] for l in pack["lessons"] for a in l["activities"]}
curr_sections={s["sectionNumber"]:set(s["skillIds"]) for s in curr["sections"]}
skill_graph={s["skillId"]:s for s in graph["skills"]}
LESSONS=[
("docs/curriculum/vertical_slices/world-2-section-08/g1-world2-number-symbols-3-4-001","g1-world2-number-symbols-3-4-001",8,[50,56],{"MA-G1-NUM-002","MA-G1-CNT-002"},5),
("docs/curriculum/vertical_slices/world-2-section-08/g1-world2-data-grid-001","g1-world2-data-grid-001",8,[50,56],{"MA-G1-DAT-002"},5),
("docs/curriculum/vertical_slices/world-2-section-09/g1-world2-number-five-001","g1-world2-number-five-001",9,[57,63],{"MA-G1-NUM-003","MA-G1-CNT-002","MA-G1-ADD-001"},5),
("docs/curriculum/vertical_slices/world-2-section-09/g1-world2-zero-001","g1-world2-zero-001",9,[57,63],{"MA-G1-NUM-004","MA-G1-CNT-002","MA-G1-SUB-001"},5),
("docs/curriculum/vertical_slices/world-2-section-10/g1-world2-number-six-seven-001","g1-world2-number-six-seven-001",10,[64,70],{"MA-G1-NUM-005","MA-G1-TOOL-001"},7),
("docs/curriculum/vertical_slices/world-2-section-10/g1-world2-compare-six-seven-001","g1-world2-compare-six-seven-001",10,[64,70],{"MA-G1-CMP-001","MA-G1-CNT-005"},7),
("docs/curriculum/vertical_slices/world-2-section-08/g1-world2-length-compare-001","g1-world2-length-compare-001",8,[50,56],{"MA-G1-MEA-001"},5),
]
KEYS=["story","hands_on","visual_model","math_symbol","guided_practice","transfer","evidence"]
STAGE_IDS={"story":"story_context","hands_on":"hands_on","visual_model":"visual_representation","math_symbol":"language_symbol","guided_practice":"guided_practice","transfer":"learning_transfer","evidence":"learning_evidence"}
SUPPORTED={"count_objects","data_grid","combine_groups","remove_objects","compare_sets","compare_lengths"}
seen=set()
for folder,lesson_id,section,pages,skills,max_set in LESSONS:
    path=ROOT/folder
    candidate=load(path/"ACTIVITY_CANDIDATES_V0.1.json")
    stage=load(path/"STAGE_MAP_V0.1.json")
    spec=(path/"LESSON_DESIGN_SPEC_V0.1_FA.md").read_text(encoding="utf-8")
    if candidate.get("status")!="design_draft_not_for_production" or stage.get("status")!="design_draft_not_for_production":
        fail(f"{lesson_id}: artifacts must remain Draft")
    if candidate.get("lessonId")!=lesson_id or stage.get("lessonId")!=lesson_id:
        fail(f"{lesson_id}: candidate/stage identity mismatch")
    if stage.get("grade")!=1 or stage.get("source",{}).get("sectionNumbers")!=[section] or stage.get("source",{}).get("printedPages")!=pages:
        fail(f"{lesson_id}: StageMap grade/source mismatch")
    if set(stage.get("skillIds",[]))!=skills:
        fail(f"{lesson_id}: lesson Skill IDs differ from expected scope")
    if stage.get("constraints",{}).get("maxSetSize")!=max_set:
        fail(f"{lesson_id}: maxSetSize mismatch")
    errors=sorted(stage_validator.iter_errors(stage),key=lambda e:list(e.path))
    if errors: fail(f"{lesson_id} StageMap schema: {errors[0].message}")
    if [s["key"] for s in stage["stages"]]!=KEYS or [s["step"] for s in stage["stages"]]!=list(range(1,8)):
        fail(f"{lesson_id}: seven-stage order changed")
    if not skills.issubset(curr_sections.get(section,set())):
        fail(f"{lesson_id}: a Skill is absent from Curriculum Map Section {section}")
    for sid in skills:
        if sid not in skill_graph or section not in skill_graph[sid].get("relatedSections",[]):
            fail(f"{lesson_id}: {sid} does not map to Section {section} in Skill Graph")
    acts=candidate.get("activities",[])
    if len(acts)!=5: fail(f"{lesson_id}: expected five Activity Candidates")
    if lesson_id=="g1-world2-number-six-seven-001":
        by_activity={activity.get("activityId"):activity for activity in acts}
        for suffix,total in (("a3",6),("a4",7)):
            activity=by_activity.get(f"{lesson_id}-{suffix}")
            prompt=activity.get("interaction",{}).get("promptData",{}) if activity else {}
            if prompt.get("layoutVariant")!="five-plus" or prompt.get("objectCount")!=total:
                fail(f"{lesson_id}-{suffix}: expected the five-plus board for total {total}")
    byid={a.get("activityId"):a for a in acts}
    if len(byid)!=len(acts): fail(f"{lesson_id}: duplicate Activity IDs")
    if set(byid)&runtime_ids: fail(f"{lesson_id}: Draft Activity leaked into Runtime")
    linked=[]
    for s in stage["stages"]:
        refs=s.get("activityIds",[])
        for aid in refs:
            if aid not in byid or byid[aid].get("stageId")!=STAGE_IDS[s["key"]]:
                fail(f"{lesson_id}: invalid Stage-to-Activity link {aid}")
            linked.append(aid)
        linked_skills={sid for aid in refs for sid in byid[aid].get("skillIds",[])}
        if refs and linked_skills!=set(s.get("skillIds",[])):
            fail(f"{lesson_id}: Stage {s['key']} skills do not match linked Activity evidence")
        if s["key"]=="hands_on" and (refs or s.get("interaction",{}).get("mode")!="offline_manipulative"):
            fail(f"{lesson_id}: hands_on must be physical and must not contain a digital Attempt")
    if len(linked)!=5 or len(set(linked))!=5 or set(linked)!=set(byid):
        fail(f"{lesson_id}: each Candidate Activity must be linked exactly once")
    for a in acts:
        aid=a["activityId"]
        if aid in seen: fail(f"{aid}: duplicate ID across World 2 Draft slices")
        seen.add(aid)
        errors=sorted(activity_validator.iter_errors(a),key=lambda e:list(e.path))
        if errors: fail(f"{aid} Activity schema: {errors[0].message}")
        if not set(a.get("skillIds",[])).issubset(skills): fail(f"{aid}: Skill outside lesson scope")
        src=a.get("sourceTrace",{})
        if src.get("sourceType")!="original_product_content" or src.get("sectionNumbers")!=[section] or src.get("printedPages")!=pages or "صفحه" not in src.get("note",""):
            fail(f"{aid}: source trace is not the declared section-level span")
        q=a.get("instruction",{}).get("textFa","")
        if not q or len(q)>140 or q.count("؟")!=1: fail(f"{aid}: expected one concise Persian question")
        hints=a.get("hints",[])
        if [x.get("level") for x in hints]!=[1,2] or len({x.get("textFa") for x in hints})!=2:
            fail(f"{aid}: two distinct progressive Hints required")
        fb=a.get("feedback",{})
        if not fb.get("correctTextFa") or not fb.get("incorrectTextFa") or fb["correctTextFa"]==fb["incorrectTextFa"]:
            fail(f"{aid}: distinct correct/corrective feedback required")
        ev=a.get("evidence",{})
        if not ev.get("captureCorrectness") or not ev.get("captureHintUse"): fail(f"{aid}: correctness and Hint evidence required")
        interaction=a["interaction"];p=interaction["promptData"];kind=interaction["type"]
        options=p.get("answerOptions",[]);expected=a["answerKey"]["expected"]
        if kind not in SUPPORTED: fail(f"{aid}: unsupported renderer {kind}")
        if len(options)!=len(set(options)) or expected not in options:
            fail(f"{aid}: answer options duplicate or omit the answer")
        if kind=="count_objects":
            if interaction.get("responseMode")!="tap_select" or p.get("questionMode")!="symbol_match" or expected!=p.get("objectCount"):
                fail(f"{aid}: CountTotal answer must match objectCount")
            if p.get("objectCount")==0 and options!=[0,1,2]: fail(f"{aid}: zero distractors must be 0, 1 and 2")
            if p.get("layoutVariant")=="five-plus":
                if p.get("objectCount") not in {6,7}:
                    fail(f"{aid}: five-plus layout supports six or seven only")
                if "FivePlusBoard" not in a.get("componentIds",[]):
                    fail(f"{aid}: five-plus visual layout must declare FivePlusBoard")
        elif kind=="data_grid":
            target=next((x for x in p.get("categories",[]) if x.get("categoryId")==p.get("targetCategoryId")),None)
            if target is None or expected!=target["count"] or p.get("visualMode") not in {"grid","tally"}:
                fail(f"{aid}: DataGrid target/value/visualMode invalid")
        elif kind=="combine_groups":
            if expected!=p.get("firstCount",-1)+p.get("secondCount",-2):
                fail(f"{aid}: CombineGroups answer is not the sum of the two groups")
            if max(p["firstCount"],p["secondCount"])>5: fail(f"{aid}: each component group must stay within five")
        elif kind=="remove_objects":
            if expected!=p.get("totalCount",-1)-p.get("removedCount",-2):
                fail(f"{aid}: RemoveObjects answer is not the remaining count")
        elif kind=="compare_sets":
            left,right=p.get("leftCount",-1),p.get("rightCount",-1)
            relation="left_more" if left>right else "right_more" if right>left else "equal"
            if expected!=relation or max(left,right)>max_set: fail(f"{aid}: CompareSets relation or set size invalid")
        elif kind=="compare_lengths":
            left,right=p.get("leftLengthUnits",-1),p.get("rightLengthUnits",-1)
            relation="left_longer" if left>right else "right_longer" if right>left else "equal"
            if expected!=relation or min(left,right)<1 or max(left,right)>5: fail(f"{aid}: CompareLengths relation or unit bounds invalid")
            if p.get("visualMode")!="equal_unit_bars": fail(f"{aid}: CompareLengths must use equal-sized aligned units")
            if set(options)!={"left_longer","right_longer","equal"}: fail(f"{aid}: CompareLengths options must include both directions and equality")
        if a["stageId"]=="learning_transfer":
            if ev.get("transferType")!="near" or not ev.get("transferDimensions"):
                fail(f"{aid}: near-transfer metadata required")
        elif ev.get("transferType")=="near":
            fail(f"{aid}: near-transfer metadata belongs only to transfer stage")
    if "Source Coverage" not in spec or "Draft" not in spec: fail(f"{lesson_id}: Source/Draft caveats missing from lesson design")
    print(f"PASS: {lesson_id} — 5 Activities; 7 Stages; skill/source/answer validation")
if stage_schema["properties"]["constraints"]["properties"]["maxSetSize"]["maximum"]<7:
    fail("StageMap schema must allow maxSetSize=7")
print(f"PASS: six slices / {len(seen)} Activity Candidates; Runtime {pack['contentReleaseId']} unchanged")
