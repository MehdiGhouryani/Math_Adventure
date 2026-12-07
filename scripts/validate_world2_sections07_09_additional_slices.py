#!/usr/bin/env python3
"""Schema, page-level source and response checks for the new World 2 Section 7/9 Drafts."""
from pathlib import Path
import json
from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
def load(path):
    return json.loads(path.read_text(encoding="utf-8"))
def fail(message):
    raise SystemExit("FAIL: " + message)

stage_validator = Draft202012Validator(load(ROOT / "contracts/lesson-stage-map.schema.json"))
activity_validator = Draft202012Validator(load(ROOT / "contracts/activity.schema.json"))
curriculum = load(ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json")
graph = load(ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json")
pack = load(ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json")
if pack.get("contentReleaseId") != "world-1-0.37.0-draft-001":
    fail("World 2 additions must not change the active Runtime release")
runtime_ids = {a["activityId"] for lesson in pack.get("lessons", []) for a in lesson.get("activities", [])}
sections = {s["sectionNumber"]: set(s.get("skillIds", [])) for s in curriculum.get("sections", [])}
skills = {s["skillId"]: s for s in graph.get("skills", [])}
stage_keys = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
stage_ids = {"visual_model":"visual_representation","math_symbol":"language_symbol","guided_practice":"guided_practice","transfer":"learning_transfer"}
lessons = [
    {"id":"g1-world2-repeat-pattern-1-2-001","section":7,"pages":[43,49],"activity_pages":{46,48},"skills":{"MA-G1-PAT-001"},"count":5,"renderer":"continue_pattern"},
    {"id":"g1-world2-symmetry-five-001","section":9,"pages":[57,63],"activity_pages":{60},"skills":{"MA-G1-GEO-004"},"count":4,"renderer":"symmetry_complete"},
]
seen = set()
for spec in lessons:
    lesson_id = spec["id"]
    root = ROOT / "docs/curriculum/vertical_slices" / f"world-2-section-{spec['section']:02d}" / lesson_id
    stage = load(root / "STAGE_MAP_V0.1.json")
    candidate = load(root / "ACTIVITY_CANDIDATES_V0.1.json")
    if stage.get("status") != "design_draft_not_for_production" or candidate.get("status") != "design_draft_not_for_production":
        fail(f"{lesson_id}: all authoring artifacts must remain Draft")
    if stage.get("lessonId") != lesson_id or candidate.get("lessonId") != lesson_id:
        fail(f"{lesson_id}: stage/candidate identity mismatch")
    if stage.get("source",{}).get("sectionNumbers") != [spec["section"]] or stage.get("source",{}).get("printedPages") != spec["pages"]:
        fail(f"{lesson_id}: Stage Map section/range mismatch")
    if set(stage.get("skillIds",[])) != spec["skills"] or not spec["skills"].issubset(sections.get(spec["section"],set())):
        fail(f"{lesson_id}: lesson Skill scope differs from Curriculum Map")
    for skill_id in spec["skills"]:
        if spec["section"] not in skills.get(skill_id,{}).get("relatedSections",[]):
            fail(f"{lesson_id}: {skill_id} is not mapped to Section {spec['section']} in Skill Graph")
    errors = sorted(stage_validator.iter_errors(stage),key=lambda e:list(e.path))
    if errors: fail(f"{lesson_id} Stage Map schema: {errors[0].message}")
    stages = stage.get("stages",[])
    if [s.get("key") for s in stages] != stage_keys or [s.get("step") for s in stages] != list(range(1,8)):
        fail(f"{lesson_id}: canonical seven-stage order changed")
    activities = candidate.get("activities",[])
    if len(activities) != spec["count"]: fail(f"{lesson_id}: expected {spec['count']} Candidate Activities")
    by_id = {a.get("activityId"):a for a in activities}
    if len(by_id) != spec["count"]: fail(f"{lesson_id}: duplicate Candidate Activity IDs")
    if set(by_id) & runtime_ids: fail(f"{lesson_id}: Draft Activity leaked into Runtime")
    linked=[]
    for st in stages:
        refs=st.get("activityIds",[])
        roles=st.get("activityRoles",[])
        role_ids=[role.get("activityId") for role in roles]
        if len(role_ids)!=len(set(role_ids)) or set(role_ids)!=set(refs):
            fail(f"{lesson_id}/{st.get('key')}: activityRoles must map every Activity exactly once")
        for role in roles:
            if set(role.get("skillIds",[])) != spec["skills"]:
                fail(f"{lesson_id}/{st.get('key')}: activityRole Skill IDs differ from lesson Skill scope")
        for aid in refs:
            activity=by_id.get(aid)
            if activity is None or activity.get("stageId") != stage_ids.get(st.get("key")):
                fail(f"{lesson_id}: invalid Stage-to-Activity link {aid}")
            linked.append(aid)
        if st.get("key") in {"story","hands_on","evidence"} and refs:
            fail(f"{lesson_id}: non-scored Stage {st['key']} must not contain a digital Activity")
        if st.get("key") == "hands_on" and st.get("interaction",{}).get("mode") != "offline_manipulative":
            fail(f"{lesson_id}: hands_on must remain an offline physical experience")
    if len(linked) != spec["count"] or len(set(linked)) != spec["count"] or set(linked) != set(by_id):
        fail(f"{lesson_id}: every Candidate must link to exactly one Stage")
    for activity in activities:
        aid=activity.get("activityId")
        if aid in seen: fail(f"{aid}: duplicate Activity ID across new slices")
        seen.add(aid)
        errors=sorted(activity_validator.iter_errors(activity),key=lambda e:list(e.path))
        if errors: fail(f"{aid} Activity schema: {errors[0].message}")
        if set(activity.get("skillIds",[])) != spec["skills"]:
            fail(f"{aid}: Candidate must measure only the lesson Skill")
        trace=activity.get("sourceTrace",{})
        if trace.get("sectionNumbers") != [spec["section"]] or trace.get("printedPages") is None or len(trace.get("printedPages",[])) != 1 or trace["printedPages"][0] not in spec["activity_pages"]:
            fail(f"{aid}: Activity needs an individually reviewed printed-page Source Trace")
        if trace.get("sourceType") != "original_product_content":
            fail(f"{aid}: original product content must not be presented as textbook reproduction")
        interaction=activity.get("interaction",{})
        if interaction.get("type") != spec["renderer"]:
            fail(f"{aid}: unexpected renderer")
        prompt=interaction.get("promptData",{})
        question=activity.get("instruction",{}).get("textFa","")
        if not question or len(question)>140 or prompt.get("questionFa") != question:
            fail(f"{aid}: child instruction and Renderer question must be one concise matching Persian question")
        hints=activity.get("hints",[])
        if [h.get("level") for h in hints] != [1,2] or len({h.get("textFa") for h in hints}) != 2:
            fail(f"{aid}: two distinct progressive Hints required")
        feedback=activity.get("feedback",{})
        if not all(feedback.get(k) for k in ("correctTextFa","incorrectTextFa","explanationFa")):
            fail(f"{aid}: correct, corrective and explanatory feedback are required")
        ev=activity.get("evidence",{})
        if not ev.get("captureCorrectness") or not ev.get("captureHintUse"):
            fail(f"{aid}: correctness and Hint-use evidence must be captured")
        if spec["renderer"] == "continue_pattern":
            unit=prompt.get("repeatingUnit",[]); sequence=prompt.get("sequence",[])
            if not unit or not sequence or any(v != unit[i % len(unit)] for i,v in enumerate(sequence)):
                fail(f"{aid}: sequence does not follow its declared repeating unit")
            expected=activity.get("answerKey",{}).get("expected")
            options=prompt.get("answerOptions",[])
            if expected not in options: fail(f"{aid}: expected pattern answer is not offered")
            if "constructionLength" in prompt:
                constructed="|".join(unit[i % len(unit)] for i in range(prompt["constructionLength"]))
                if expected != constructed: fail(f"{aid}: construction answer differs from the repeating unit")
            elif "answerLabels" in prompt:
                if expected not in prompt.get("answerLabels",{}): fail(f"{aid}: selected verbal answer has no label")
            elif expected != unit[len(sequence) % len(unit)]:
                fail(f"{aid}: next shape does not follow the repeating unit")
        else:
            if prompt.get("axisOrientation") != "vertical" or prompt.get("axisIndex") != 2:
                fail(f"{aid}: symmetry Board must use the authored central vertical axis")
            cols=prompt.get("columns",0)
            expected_cells=set()
            for cell in prompt.get("givenCells",[]):
                row=int(cell.split("c")[0][1:])
                col=int(cell.split("c")[1])
                mirror=2*prompt["axisIndex"]-col
                if not 0 <= mirror < cols: fail(f"{aid}: mirror cell falls outside the Board")
                expected_cells.add(f"r{row}c{mirror}")
            actual=set(activity.get("answerKey",{}).get("expected",[]))
            if actual != expected_cells or len(actual) != prompt.get("selectionLimit"):
                fail(f"{aid}: answer must be the exact mirror of all given cells")
            if not actual.issubset(set(prompt.get("selectableCells",[]))):
                fail(f"{aid}: expected mirror cell is not selectable")
    print(f"PASS: {lesson_id} — {spec['count']} Candidate Activities, 7 Stages, page-level Source Trace and Skill/answer checks")
print(f"PASS: new World 2 additions — {len(lessons)} lessons / {len(seen)} Draft Activities; active World 1 Runtime unchanged")
