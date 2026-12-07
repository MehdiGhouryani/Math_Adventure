#!/usr/bin/env python3
"""Page-level semantic checks for World 2 MEA-002 and Section 10 GEO-004 Drafts."""
from pathlib import Path
import json
from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
def load(path):
    return json.loads(path.read_text(encoding="utf-8"))
def fail(message):
    raise SystemExit("FAIL: " + message)

def normalize_digits(value: str) -> str:
    translation = str.maketrans("۰۱۲۳۴۵۶۷۸۹٠١٢٣٤٥٦٧٨٩", "01234567890123456789")
    return value.translate(translation)

stage_validator = Draft202012Validator(load(ROOT / "contracts/lesson-stage-map.schema.json"))
activity_validator = Draft202012Validator(load(ROOT / "contracts/activity.schema.json"))
curriculum = load(ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json")
graph = load(ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json")
pack = load(ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json")
if pack.get("contentReleaseId") != "world-1-0.37.0-draft-001":
    fail("new World 2 drafts must not change the active Runtime release")
runtime_ids = {a["activityId"] for lesson in pack.get("lessons", []) for a in lesson.get("activities", [])}
sections = {s["sectionNumber"]: set(s.get("skillIds", [])) for s in curriculum.get("sections", [])}
skills = {s["skillId"]: s for s in graph.get("skills", [])}
stage_keys = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]
stage_ids = {"visual_model":"visual_representation","math_symbol":"language_symbol","guided_practice":"guided_practice","transfer":"learning_transfer"}
LESSONS = [
    {"id":"g1-world2-measure-clips-001","section":8,"pages":[50,56],"activity_page":55,"skills":{"MA-G1-MEA-002"},"count":5,"renderer":"measure_length","unit":"paper_clip","unit_label":"گیرهٔ هم‌اندازه"},
    {"id":"g1-world2-measure-cubes-001","section":10,"pages":[64,70],"activity_page":66,"skills":{"MA-G1-MEA-002"},"count":5,"renderer":"measure_length","unit":"linking_cube","unit_label":"چینهٔ هم‌اندازه"},
    {"id":"g1-world2-symmetry-line-001","section":10,"pages":[64,70],"activity_page":68,"skills":{"MA-G1-GEO-004"},"count":4,"renderer":"symmetry_complete"},
]
seen=set()
for spec in LESSONS:
    lesson_id=spec["id"]
    root=ROOT/"docs/curriculum/vertical_slices"/f"world-2-section-{spec['section']:02d}"/lesson_id
    stage=load(root/"STAGE_MAP_V0.1.json")
    candidate=load(root/"ACTIVITY_CANDIDATES_V0.1.json")
    design=(root/"LESSON_DESIGN_SPEC_V0.1_FA.md").read_text(encoding="utf-8")
    if stage.get("status")!="design_draft_not_for_production" or candidate.get("status")!="design_draft_not_for_production":
        fail(f"{lesson_id}: content must remain Draft")
    if stage.get("lessonId")!=lesson_id or candidate.get("lessonId")!=lesson_id:
        fail(f"{lesson_id}: StageMap/Candidate identity mismatch")
    if stage.get("source",{}).get("sectionNumbers")!=[spec["section"]] or stage.get("source",{}).get("printedPages")!=spec["pages"]:
        fail(f"{lesson_id}: StageMap section/page span mismatch")
    if set(stage.get("skillIds",[]))!=spec["skills"] or not spec["skills"].issubset(sections.get(spec["section"],set())):
        fail(f"{lesson_id}: Skill scope is absent from Curriculum Map")
    for sid in spec["skills"]:
        if spec["section"] not in skills.get(sid,{}).get("relatedSections",[]):
            fail(f"{lesson_id}: {sid} is absent from Skill Graph Section membership")
    errors=sorted(stage_validator.iter_errors(stage),key=lambda e:list(e.path))
    if errors: fail(f"{lesson_id} StageMap schema: {errors[0].message}")
    stages=stage.get("stages",[])
    if [s.get("key") for s in stages]!=stage_keys or [s.get("step") for s in stages]!=list(range(1,8)):
        fail(f"{lesson_id}: canonical seven-stage order changed")
    activities=candidate.get("activities",[])
    if len(activities)!=spec["count"]: fail(f"{lesson_id}: expected {spec['count']} Activities")
    byid={a.get("activityId"):a for a in activities}
    if len(byid)!=spec["count"]: fail(f"{lesson_id}: duplicate Activity IDs")
    if set(byid)&runtime_ids: fail(f"{lesson_id}: Draft Activity leaked into Runtime")
    linked=[]
    for st in stages:
        refs=st.get("activityIds",[])
        roles=st.get("activityRoles",[])
        role_ids=[r.get("activityId") for r in roles]
        if len(role_ids)!=len(set(role_ids)) or set(role_ids)!=set(refs):
            fail(f"{lesson_id}/{st.get('key')}: activityRoles must map every Activity exactly once")
        for role in roles:
            if set(role.get("skillIds",[]))!=spec["skills"]:
                fail(f"{lesson_id}/{st.get('key')}: role Skill differs from lesson scope")
        for aid in refs:
            a=byid.get(aid)
            if a is None or a.get("stageId")!=stage_ids.get(st.get("key")):
                fail(f"{lesson_id}: invalid Stage-to-Activity link {aid}")
            linked.append(aid)
        if st.get("key") in {"story","hands_on","evidence"} and refs:
            fail(f"{lesson_id}: non-scored Stage {st.get('key')} must not contain Activities")
        if st.get("key")=="hands_on" and st.get("interaction",{}).get("mode")!="offline_manipulative":
            fail(f"{lesson_id}: hands_on must remain an offline physical experience")
    if len(linked)!=spec["count"] or len(set(linked))!=spec["count"] or set(linked)!=set(byid):
        fail(f"{lesson_id}: each Candidate must be linked to exactly one Stage")
    instructions=set()
    objectives=set()
    for a in activities:
        aid=a.get("activityId")
        if aid in seen: fail(f"{aid}: duplicate Activity ID across new slices")
        seen.add(aid)
        errors=sorted(activity_validator.iter_errors(a),key=lambda e:list(e.path))
        if errors: fail(f"{aid} Activity schema: {errors[0].message}")
        if set(a.get("skillIds",[]))!=spec["skills"]: fail(f"{aid}: Candidate Skill scope mismatch")
        if a.get("sourceTrace",{}).get("sectionNumbers")!=[spec["section"]] or a.get("sourceTrace",{}).get("printedPages")!=[spec["activity_page"]]:
            fail(f"{aid}: Activity needs an exact page-level Source Trace")
        if a.get("sourceTrace",{}).get("sourceType")!="original_product_content" or f"صفحهٔ چاپی {spec['activity_page']}" not in normalize_digits(a.get("sourceTrace",{}).get("note","")):
            fail(f"{aid}: Source Trace must distinguish original product content from the source activity")
        instruction=a.get("instruction",{}).get("textFa","")
        prompt=a.get("interaction",{}).get("promptData",{})
        if not instruction or len(instruction)>140 or prompt.get("questionFa")!=instruction:
            fail(f"{aid}: child instruction and Renderer question must match and remain concise")
        if instruction in instructions: fail(f"{lesson_id}: repeated child instruction")
        instructions.add(instruction)
        objective=a.get("objective","")
        if objective in objectives: fail(f"{lesson_id}: repeated learning objective")
        objectives.add(objective)
        if [h.get("level") for h in a.get("hints",[])] != [1,2] or len({h.get("textFa") for h in a.get("hints",[])})!=2:
            fail(f"{aid}: two distinct progressive Hints required")
        feedback=a.get("feedback",{})
        if not all(feedback.get(k) for k in ("correctTextFa","incorrectTextFa","explanationFa")):
            fail(f"{aid}: specific correct, corrective and explanatory feedback required")
        ev=a.get("evidence",{})
        if not ev.get("captureCorrectness") or not ev.get("captureHintUse"):
            fail(f"{aid}: correctness and Hint-use evidence required")
        interaction=a.get("interaction",{})
        if interaction.get("type")!=spec["renderer"]: fail(f"{aid}: renderer mismatch")
        if spec["renderer"]=="measure_length":
            if prompt.get("unitKind")!=spec["unit"] or prompt.get("unitLabelFa")!=spec["unit_label"]:
                fail(f"{aid}: measurement unit kind/label changed")
            units=prompt.get("measuredUnits")
            if not isinstance(units,int) or units not in range(1,6): fail(f"{aid}: measuredUnits must be 1..5")
            if a.get("answerKey",{}).get("evaluationType")!="numeric_value" or a.get("answerKey",{}).get("expected")!=units:
                fail(f"{aid}: numeric answer must equal the repeated unit count")
            if units not in prompt.get("answerOptions",[]): fail(f"{aid}: answer options omit the measured unit count")
            if prompt.get("visualMode")!="repeated_equal_units": fail(f"{aid}: repeated equal-unit visualization required")
        else:
            p=prompt
            if p.get("rows")!=5 or p.get("columns")!=5 or p.get("axisOrientation") not in {"vertical","horizontal"} or p.get("axisIndex")!=2:
                fail(f"{aid}: expected a centered 5x5 symmetry board")
            def mirror(cell):
                row_text,col_text=cell[1:].split("c")
                row,col=int(row_text),int(col_text)
                return f"r{row}c{2*p['axisIndex']-col}" if p["axisOrientation"]=="vertical" else f"r{2*p['axisIndex']-row}c{col}"
            expected={mirror(cell) for cell in p.get("givenCells",[])}
            actual=set(a.get("answerKey",{}).get("expected",[]))
            if actual!=expected or len(actual)!=p.get("selectionLimit"):
                fail(f"{aid}: expected answer is not the exact mirror of given cells")
            if not actual.issubset(set(p.get("selectableCells",[]))):
                fail(f"{aid}: one or more mirror cells are not selectable")
            if a.get("answerKey",{}).get("evaluationType")!="unique_selection":
                fail(f"{aid}: symmetry must use unique_selection")
        if a.get("stageId")=="learning_transfer":
            if ev.get("transferType")!="near" or not ev.get("transferDimensions"):
                fail(f"{aid}: near-transfer evidence is required")
        elif ev.get("transferType")=="near":
            fail(f"{aid}: transfer metadata belongs only to the transfer Activity")
    if "Source Coverage" not in design or "Draft" not in design:
        fail(f"{lesson_id}: Source/Draft caveats missing from design spec")
    print(f"PASS: {lesson_id} — {spec['count']} Draft Activities, 7 Stages, page-level Trace and answer checks")
print(f"PASS: Section 8/10 new slices — {len(LESSONS)} lessons / {len(seen)} Draft Activities; active World 1 Runtime unchanged")
