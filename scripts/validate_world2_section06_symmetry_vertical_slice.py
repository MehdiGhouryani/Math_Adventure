#!/usr/bin/env python3
"""Validate the design-only Grade 1 GEO-004 symmetry slice against source and contracts."""
from __future__ import annotations
import json
import sys
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
SLICE = ROOT / "docs/curriculum/vertical_slices/world-2-section-06/g1-world2-symmetry-001"
ACTIVITY_SCHEMA = ROOT / "contracts/activity.schema.json"
STAGE_SCHEMA = ROOT / "contracts/lesson-stage-map.schema.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
LESSON_ID = "g1-world2-symmetry-001"
SKILL_ID = "MA-G1-GEO-004"
EXPECTED_IDS = {"g1-world2-symmetry-001-a1", "g1-world2-symmetry-001-a2", "g1-world2-symmetry-001-a3", "g1-world2-symmetry-001-a4"}
STAGE_ACTIVITY_MAP = {
    "visual_model": {"g1-world2-symmetry-001-a1"},
    "math_symbol": {"g1-world2-symmetry-001-a2"},
    "guided_practice": {"g1-world2-symmetry-001-a3"},
    "transfer": {"g1-world2-symmetry-001-a4"},
}

def fail(message: str) -> None:
    raise SystemExit(f"FAIL: {message}")

def load(path: Path) -> dict:
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        fail(f"{path}: cannot read JSON: {exc}")

def main() -> int:
    candidate = load(SLICE / "ACTIVITY_CANDIDATES_V0.1.json")
    stage_map = load(SLICE / "STAGE_MAP_V0.1.json")
    av = Draft202012Validator(load(ACTIVITY_SCHEMA))
    sv = Draft202012Validator(load(STAGE_SCHEMA))
    pack_text = PACK.read_text(encoding="utf-8")
    if candidate.get("lessonId") != LESSON_ID or stage_map.get("lessonId") != LESSON_ID:
        fail("lesson identity mismatch")
    if candidate.get("status") != "design_draft_not_for_production" or stage_map.get("status") != "design_draft_not_for_production":
        fail("both artifacts must remain design_draft_not_for_production")
    errors = sorted(sv.iter_errors(stage_map), key=lambda e: list(e.path))
    if errors:
        e=errors[0]
        fail(f"Stage Map schema {'/'.join(map(str,e.path))}: {e.message}")
    activities=candidate.get("activities",[])
    by_id={a.get("activityId"):a for a in activities}
    if set(by_id)!=EXPECTED_IDS or len(activities)!=len(EXPECTED_IDS):
        fail("Candidate IDs must be exactly the four GEO-004 Activities")
    if stage_map.get("skillIds")!=[SKILL_ID]:
        fail("lesson must target GEO-004 only")
    src=stage_map.get("source",{})
    if src.get("sectionNumbers")!=[6] or src.get("printedPages")!=[36,42] or src.get("bookCode")!="105" or src.get("printEdition")!=16:
        fail("Stage Map Source Trace must identify Section 6 / printed page 42 / C105 edition 16")
    for aid,a in by_id.items():
        errors=sorted(av.iter_errors(a),key=lambda e:list(e.path))
        if errors:
            e=errors[0]
            fail(f"{aid} schema {'/'.join(map(str,e.path))}: {e.message}")
        if a.get("skillIds")!=[SKILL_ID]:
            fail(f"{aid}: GEO-004 must be the only measured Skill")
        tr=a.get("sourceTrace",{})
        if tr.get("sectionNumbers")!=[6] or tr.get("printedPages")!=[42] or tr.get("bookCode")!="105" or tr.get("printEdition")!=16 or tr.get("sourceType")!="original_product_content":
            fail(f"{aid}: Source Trace must identify page 42 and original product authorship")
        if aid in pack_text:
            fail(f"{aid}: design Candidate leaked into active Pilot Pack")
        it=a.get("interaction",{})
        p=it.get("promptData",{})
        if it.get("type")!="symmetry_complete" or it.get("responseMode")!="tap_select":
            fail(f"{aid}: expected symmetry_complete / tap_select")
        if p.get("rows")!=5 or p.get("columns")!=5 or p.get("axisOrientation")!="vertical" or p.get("axisIndex")!=2:
            fail(f"{aid}: expected 5x5 grid with a central vertical axis")
        if p.get("questionFa")!=a.get("instruction",{}).get("textFa"):
            fail(f"{aid}: child instruction differs from Renderer question")
        given=p.get("givenCells",[])
        selectable=p.get("selectableCells",[])
        exp=a.get("answerKey",{}).get("expected",[])
        if not given or len(given)!=len(set(given)) or not exp or len(exp)!=len(set(exp)) or len(selectable)!=len(set(selectable)):
            fail(f"{aid}: given, expected and selectable cells must be unique and non-empty")
        mirror=set()
        for cell in given:
            row,col=cell[1:].split("c",1)
            mirror.add(f"r{int(row)}c{2*p['axisIndex']-int(col)}")
        if mirror!=set(exp) or not mirror.issubset(set(selectable)):
            fail(f"{aid}: answer key does not match calculated mirror cells")
        if p.get("selectionLimit")!=len(exp) or a.get("answerKey",{}).get("evaluationType")!="unique_selection":
            fail(f"{aid}: selectionLimit / unique_selection mismatch")
        hints=a.get("hints",[])
        if len(hints)!=2 or [h.get("level") for h in hints]!=[1,2] or len({h.get("textFa") for h in hints})!=2:
            fail(f"{aid}: exactly two progressive and distinct hints are required")
    for field in ("objective","instruction.textFa"):
        values=[a["objective"] if field=="objective" else a["instruction"]["textFa"] for a in activities]
        if len(set(values))!=len(values):
            fail(f"Candidate {field} values must be distinct")
    for field in ("correctTextFa","incorrectTextFa","explanationFa"):
        values=[a.get("feedback",{}).get(field,"").strip() for a in activities]
        if any(not v for v in values) or len(set(values))!=len(activities):
            fail(f"feedback.{field} must be present and distinct")
    stages=stage_map.get("stages",[])
    keys=["story","hands_on","visual_model","math_symbol","guided_practice","transfer","evidence"]
    if [s.get("key") for s in stages]!=keys:
        fail("seven canonical stages must be in order")
    for st in stages:
        key=st["key"]
        refs=set(st.get("activityIds",[]))
        if refs!=STAGE_ACTIVITY_MAP.get(key,set()):
            fail(f"{key}: Activity-to-Stage mapping mismatch")
        for aid in refs:
            a=by_id.get(aid)
            actual={"visual_model":"visual_representation","math_symbol":"language_symbol","guided_practice":"guided_practice","transfer":"learning_transfer"}[key]
            if a is None or a.get("stageId")!=actual:
                fail(f"{key}: Activity stageId mismatch for {aid}")
        if refs:
            roles=st.get("activityRoles",[])
            if {r.get("activityId") for r in roles}!=refs or any(r.get("skillIds")!=[SKILL_ID] for r in roles):
                fail(f"{key}: activityRoles must map every Activity to GEO-004")
        elif st.get("skillIds",[]) and (key!="evidence" or st.get("skillIds")!=[SKILL_ID]):
            fail(f"{key}: unlinked stage cannot claim Activity Skill evidence")
    if stages[0].get("interaction",{}).get("mode")!="story_acknowledgement" or stages[1].get("interaction",{}).get("mode")!="offline_manipulative" or stages[6].get("interaction",{}).get("mode")!="evidence_review":
        fail("story, hands_on and evidence stages must remain unscored/review-only")
    print("PASS: GEO-004 symmetry — 4 schema-valid Draft Activities / 7 stages / printed page 42 / isolated from active Pack")
    return 0

if __name__=="__main__":
    sys.exit(main())
