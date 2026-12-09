#!/usr/bin/env python3
"""Native QA validator for World 3 Section 14 pages 93 and 94."""
from __future__ import annotations

import argparse
import json
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
CURRICULUM = ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json"
GRAPH = ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3Section14SubtractionVerticalSlices.kt"
BOARD = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/WereWentRemainedBoard.kt"
RENDERER = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3Section14SubtractionVerticalSlicesTest.kt"
STAGE_KEYS = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def common(lesson: str, pages: list[int], skills: set[str]):
    base = ROOT / "docs/curriculum/vertical_slices/world-3-section-14" / lesson
    candidate = load(base / "ACTIVITY_CANDIDATES_V0.1.json")
    stages = load(base / "STAGE_MAP_V0.1.json")
    if candidate.get("status") != "design_draft_not_for_production" or stages.get("status") != "design_draft_not_for_production":
        fail(lesson + ": Candidate/StageMap must remain Draft")
    if candidate.get("lessonId") != lesson or stages.get("lessonId") != lesson:
        fail(lesson + ": lessonId mismatch")
    if stages.get("source", {}).get("sectionNumbers") != [14] or stages.get("source", {}).get("printedPages") != pages:
        fail(lesson + ": source trace mismatch")
    if set(stages.get("skillIds", [])) != skills:
        fail(lesson + ": Skill Trace mismatch")
    errors = list(Draft202012Validator(load(ROOT / "contracts/lesson-stage-map.schema.json")).iter_errors(stages))
    if errors:
        fail(lesson + " StageMap schema: " + errors[0].message)
    activity_schema = Draft202012Validator(load(ROOT / "contracts/activity.schema.json"))
    for item in candidate.get("activities", []):
        errors = list(activity_schema.iter_errors(item))
        if errors:
            fail(item.get("activityId", lesson) + " schema: " + errors[0].message)
        if set(item.get("skillIds", [])) != skills:
            fail(item["activityId"] + " Skill Trace mismatch")
    rows = stages.get("stages", [])
    if [x.get("key") for x in rows] != STAGE_KEYS or [x.get("step") for x in rows] != list(range(1,8)):
        fail(lesson + ": seven-stage order mismatch")
    mapped = [aid for row in rows for aid in row.get("activityIds", [])]
    ids = {x["activityId"] for x in candidate.get("activities", [])}
    if len(mapped) != len(set(mapped)) or set(mapped) != ids or len(ids) != 4:
        fail(lesson + ": Activity-to-Stage mapping mismatch")
    if rows[0].get("activityIds") or rows[1].get("activityIds") or rows[-1].get("activityIds"):
        fail(lesson + ": Story/Hands-on/Evidence cannot contain Activities")
    if rows[1].get("interaction", {}).get("mode") != "offline_manipulative":
        fail(lesson + ": Hands-on must remain offline")
    return candidate, rows


def guards(skills: set[str]):
    pack = load(PACK)
    count = sum(len(x.get("activities", [])) for x in pack.get("lessons", []))
    if len(pack.get("lessons", [])) != 7 or count != 41:
        fail("Active Pilot Pack changed")
    cm = load(CURRICULUM)
    graph = load(GRAPH)
    section = next((x for x in cm.get("sections", []) if x.get("sectionNumber") == 14), None)
    if section is None or not skills.issubset(set(section.get("skillIds", []))):
        fail("Curriculum Map Section 14 Skill Trace mismatch")
    graph_skills = {x["skillId"]: x for x in graph.get("skills", [])}
    section_map = next((x for x in graph.get("sectionSkillMap", []) if x.get("sectionNumber") == 14), None)
    if section_map is None or not skills.issubset(set(section_map.get("skillIds", []))):
        fail("Skill Graph Section 14 mapping mismatch")
    for skill in skills:
        if skill not in graph_skills or 14 not in graph_skills[skill].get("relatedSections", []):
            fail("Skill Graph relation missing: " + skill)


def check_page93():
    lesson = "g1-world3-finger-subtraction-001"
    skills = {"MA-G1-SUB-002"}
    candidate, rows = common(lesson, [92, 93], skills)
    expected = {
        lesson+"-a1": (5,2,3,False,"visual_representation"),
        lesson+"-a2": (5,1,4,True,"language_symbol"),
        lesson+"-a3": (7,3,4,True,"guided_practice"),
        lesson+"-a4": (8,4,4,True,"learning_transfer"),
    }
    items = {a["activityId"]:a for a in candidate["activities"]}
    if set(items) != set(expected):
        fail("Page 93 requires four Candidate activities")
    for aid,(total,removed,answer,show,stage) in expected.items():
        p = items[aid]["interaction"]["promptData"]
        if (p.get("totalCount"),p.get("removedCount"),p.get("showEquation"),items[aid].get("stageId")) != (total,removed,show,stage):
            fail(aid + " Candidate/Stage mismatch")
        if items[aid]["answerKey"].get("expected") != answer or answer != total-removed:
            fail(aid + " remainder mismatch")
        if items[aid].get("sourceTrace",{}).get("printedPages") != [93]:
            fail(aid + " Source Trace mismatch")
        if [x.get("level") for x in items[aid].get("hints",[])] != [1,2]:
            fail(aid + " Hint ladder mismatch")
    if rows[2].get("components") != items[lesson+"-a1"].get("componentIds"):
        fail("Page 93 visual StageMap/Candidate component trace mismatch")
    if "بدون نماد" not in rows[2].get("experienceFa","") or "−" not in rows[3].get("experienceFa","") or "=" not in rows[3].get("experienceFa",""):
        fail("Page 93 symbols must follow the visual finger model")
    screen = SCREEN.read_text(encoding="utf-8")
    if "World3FingerSubtractionVerticalSliceScreen(" not in screen or "ActivityPrompt.RemoveObjects(" not in screen or "showEquation = current.showEquation" not in screen:
        fail("Page 93 native screen does not use the existing finger board / Candidate symbol timing")
    if any(x in screen for x in ("MathAdventureDatabase","PilotProgressRepository","ActivityAttempt","androidx.room","SkillEvidence")):
        fail("Page 93 QA preview must not persist progress/evidence")
    tests = TEST.read_text(encoding="utf-8")
    for token in ("page93IntroducesMinusOnlyAfterTheVisualFingerModel","wrongFingerCountAndHintsDoNotUnlockContinue"):
        if token not in tests: fail("Page 93 Compose test missing " + token)
    doc = (ROOT / "docs/curriculum/vertical_slices/world-3-section-14" / lesson / "PAGE_93_NATIVE_QA_PREVIEW_V0.1_FA.md").read_text(encoding="utf-8")
    for token in ("design_draft_not_for_production","PDF رسمی چاپ ۱۴۰۵","تأیید آموزگار","Room v5"):
        if token not in doc: fail("Page 93 documentation missing " + token)


def check_page94():
    lesson = "g1-world3-were-went-remained-001"
    skills = {"MA-G1-SUB-002","MA-G1-PRO-001","MA-G1-PRO-003"}
    candidate, rows = common(lesson, [93, 94], skills)
    expected = {
        lesson+"-a1": ("leaf.token","برگ",8,3,5,"visual_representation"),
        lesson+"-a2": ("bead.teal","مهره",7,2,5,"language_symbol"),
        lesson+"-a3": ("token.default","نشان",9,4,5,"guided_practice"),
        lesson+"-a4": ("grid.point","نقطه",6,2,4,"learning_transfer"),
    }
    items = {a["activityId"]:a for a in candidate["activities"]}
    if set(items) != set(expected):
        fail("Page 94 requires four Candidate activities")
    for aid,(asset,obj,total,went,remained,stage) in expected.items():
        a = items[aid]; p = a["interaction"]["promptData"]
        if (p.get("objectAssetId"),p.get("objectNameFa"),p.get("totalCount"),p.get("wentCount"),p.get("remainedCount"),a.get("stageId")) != (asset,obj,total,went,remained,stage):
            fail(aid + " Candidate mismatch")
        if went + remained != total or a["answerKey"].get("expected") != f"{total}|{went}|{remained}":
            fail(aid + " three-frame order/conservation mismatch")
        if p.get("numberOptions") != list(range(11)) or a.get("sourceTrace",{}).get("printedPages") != [94]:
            fail(aid + " options/source mismatch")
    if rows[2].get("components") != items[lesson+"-a1"].get("componentIds") or rows[3].get("components") != items[lesson+"-a2"].get("componentIds"):
        fail("Page 94 visual/symbol StageMap component trace mismatch")
    if not all(x in rows[2].get("experienceFa","") for x in ("بودند","رفتند","ماندند")):
        fail("Page 94 must preserve all three frames")
    if "بعد از −" not in rows[3].get("experienceFa","") or "بعد از =" not in rows[3].get("experienceFa",""):
        fail("Page 94 frame-to-equation teaching order mismatch")
    board = BOARD.read_text(encoding="utf-8"); renderer = RENDERER.read_text(encoding="utf-8")
    if "showEquation: Boolean = true" not in board or "if (showEquation)" not in board:
        fail("Three-frame board optional equation switch missing")
    if 'Text(if (showEquation) "ثبت عبارت تفریق" else "ثبت سه عدد")' not in board:
        fail("Visual-only stage submit label mismatch")
    if "showEquation = !visualFirst" not in renderer:
        fail("Renderer must delay equation until symbol stage")
    screen = SCREEN.read_text(encoding="utf-8")
    if "ActivityPrompt.WereWentRemained(" not in screen:
        fail("Page 94 screen must use existing three-frame prompt")
    if any(x in screen for x in ("MathAdventureDatabase","PilotProgressRepository","ActivityAttempt","androidx.room","SkillEvidence")):
        fail("Page 94 QA preview must not persist progress/evidence")
    tests = TEST.read_text(encoding="utf-8")
    for token in ("page94ShowsThreeFramesBeforeMinusEqualsEquation","page94CompletesFourStoriesAndPreservesThreeFrameOrder","reversedWentAndRemainedValuesAreRejectedAndCanBeCorrected"):
        if token not in tests: fail("Page 94 Compose test missing " + token)
    doc = (ROOT / "docs/curriculum/vertical_slices/world-3-section-14" / lesson / "PAGE_94_NATIVE_QA_PREVIEW_V0.1_FA.md").read_text(encoding="utf-8")
    for token in ("design_draft_not_for_production","PDF رسمی چاپ ۱۴۰۵","تأیید آموزگار","Room v5"):
        if token not in doc: fail("Page 94 documentation missing " + token)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--lesson", choices=("finger-subtraction","were-went-remained"), required=True)
    choice = parser.parse_args().lesson
    skills = {"MA-G1-SUB-002"} if choice == "finger-subtraction" else {"MA-G1-SUB-002","MA-G1-PRO-001","MA-G1-PRO-003"}
    guards(skills)
    nav = NAV.read_text(encoding="utf-8"); workflow = WORKFLOW.read_text(encoding="utf-8")
    if choice == "finger-subtraction":
        if 'WORLD3_FINGER_SUBTRACTION_VERTICAL_SLICE = "world3-finger-subtraction-page93-preview"' not in nav:
            fail("Page 93 internal route missing")
        if "validate_native_world3_section14_subtraction_previews.py --lesson finger-subtraction" not in workflow:
            fail("Page 93 native CI gate missing")
        check_page93()
        route = "WORLD3_FINGER_SUBTRACTION_VERTICAL_SLICE"
    else:
        if 'WORLD3_WERE_WENT_REMAINED_VERTICAL_SLICE = "world3-were-went-remained-page94-preview"' not in nav:
            fail("Page 94 internal route missing")
        if "validate_native_world3_section14_subtraction_previews.py --lesson were-went-remained" not in workflow:
            fail("Page 94 native CI gate missing")
        check_page94()
        route = "WORLD3_WERE_WENT_REMAINED_VERTICAL_SLICE"
    home = nav.split("composable(AppRoute.HOME)",1)[1].split("composable(AppRoute.LESSON_INTRO)",1)[0]
    if route in home: fail("QA route leaked into Home")
    print("PASS: native Section 14 " + choice + " preview | four Draft Activities | no Runtime/Room leakage")


if __name__ == "__main__":
    main()
