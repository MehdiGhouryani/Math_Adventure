#!/usr/bin/env python3
"""Native QA and Candidate/StageMap parity checks for World 3 printed page 90."""
from __future__ import annotations

import argparse
import json
import re
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
CANONICAL = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def number_bonds() -> None:
    lesson = "g1-world3-number-bonds-7-10-001"
    base = ROOT / "docs/curriculum/vertical_slices/world-3-section-13" / lesson
    candidate = load(base / "ACTIVITY_CANDIDATES_V0.1.json")
    stages = load(base / "STAGE_MAP_V0.1.json")
    pack = load(PACK)
    screen = (ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3Page90VerticalSlices.kt").read_text(encoding="utf-8")
    renderer = (ROOT / "android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt").read_text(encoding="utf-8")
    board = (ROOT / "android/app/src/main/java/com/mathadventure/app/ui/NumberBondsBoard.kt").read_text(encoding="utf-8")
    nav = (ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt").read_text(encoding="utf-8")
    tests = (ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3Page90VerticalSlicesTest.kt").read_text(encoding="utf-8")
    workflow = (ROOT / ".github/workflows/contracts.yml").read_text(encoding="utf-8")
    doc = (ROOT / "docs/curriculum/vertical_slices/world-3-section-13/PAGE_90_NATIVE_QA_PREVIEWS_V0.1_FA.md").read_text(encoding="utf-8")
    skills = {"MA-G1-ADD-002","MA-G1-NUM-007","MA-G1-EQ-001"}
    targets = {lesson+"-a1":7,lesson+"-a2":8,lesson+"-a3":9,lesson+"-a4":10}
    components = ["NumberBondsBoard","NumberBondPlate","OrderedBondRows","OutlinedButton","FeedbackNotice"]
    if candidate.get("status") != "design_draft_not_for_production" or stages.get("status") != "design_draft_not_for_production":
        fail("Number-bonds Candidate/StageMap must remain Draft")
    if stages.get("source",{}).get("sectionNumbers") != [13] or stages.get("source",{}).get("printedPages") != [87,90]:
        fail("Number-bonds StageMap source trace must retain pages 87 and 90")
    if set(stages.get("skillIds",[])) != skills:
        fail("Number-bonds StageMap skill scope mismatch")
    errors = list(Draft202012Validator(load(ROOT/"contracts/lesson-stage-map.schema.json")).iter_errors(stages))
    if errors: fail("Number-bonds StageMap schema: "+errors[0].message)
    ss = stages.get("stages",[])
    if [x.get("key") for x in ss] != CANONICAL or [x.get("step") for x in ss] != list(range(1,8)):
        fail("Number-bonds must use canonical seven stages")
    if ss[1].get("interaction",{}).get("mode") != "offline_manipulative" or ss[1].get("activityIds"):
        fail("Physical bead practice must remain outside scored Activities")
    ids = {x["activityId"] for l in pack["lessons"] for x in l["activities"]}
    if len(pack["lessons"]) != 7 or sum(len(l["activities"]) for l in pack["lessons"]) != 41:
        fail("Active Pilot Pack count changed")
    by_id = {a["activityId"]:a for a in candidate["activities"]}
    if set(by_id) != set(targets) or len(by_id) != 4: fail("Expected four number-bonds Activities")
    activity_validator = Draft202012Validator(load(ROOT/"contracts/activity.schema.json"))
    for aid,total in targets.items():
        a = by_id[aid]
        errors = list(activity_validator.iter_errors(a))
        if errors: fail(aid+" schema: "+errors[0].message)
        if set(a.get("skillIds",[])) != skills or a.get("componentIds") != components: fail(aid+" skill/component trace mismatch")
        if a["interaction"].get("type") != "number_bonds" or a["interaction"].get("responseMode") != "tap_sequence": fail(aid+" interaction mismatch")
        expected = "|".join(f"{n}:{total-n}" for n in range(total+1))
        if a["interaction"]["promptData"].get("targetNumber") != total or a["answerKey"].get("expected") != expected: fail(aid+" complete zero-inclusive pairs mismatch")
        if len(expected.split("|")) != total+1 or not expected.startswith(f"0:{total}|") or not expected.endswith(f"{total}:0"): fail(aid+" zero boundary pairs were dropped")
        if [h["level"] for h in a.get("hints",[])] != [1,2]: fail(aid+" needs two progressive hints")
        trace = a.get("sourceTrace",{})
        if trace.get("printedPages") != [90] or trace.get("sectionNumbers") != [13]: fail(aid+" Source Trace must target page 90")
        if "PDF رسمی چاپ ۱۴۰۵" not in trace.get("note","") or "هنوز" not in trace.get("note",""): fail(aid+" official source review gate missing")
        if aid in ids: fail(aid+" Draft content leaked into Pilot Pack")
        match = re.search(r'NumberBondsTask\("'+re.escape(aid)+r'",\s*(\d+),\s*"([^"]+)",\s*"([^"]+)"',screen)
        if not match or int(match.group(1)) != total or match.group(3) != expected: fail(aid+" native task differs from Candidate")
        if match.group(2) != a["interaction"]["promptData"]["questionFa"]: fail(aid+" native question differs")
    if "NumberBondsBoard(" not in renderer or "onSubmitChoice(encodedAnswer)" not in board: fail("Existing NumberBondsBoard integration changed")
    if "ActivityPrompt.NumberBonds(" not in screen or "NumberBondsEvidence(" not in screen: fail("Native number-bonds screen not connected")
    if any(x in screen for x in ("MathAdventureDatabase","PilotProgressRepository","androidx.room")): fail("QA screen writes to Room/Progress")
    route = 'WORLD3_NUMBER_BONDS_VERTICAL_SLICE = "world3-number-bonds-page90-preview"'
    if route not in nav or "World3NumberBondsVerticalSliceScreen(onExit" not in nav: fail("Number-bonds QA route missing")
    if "WORLD3_NUMBER_BONDS_VERTICAL_SLICE" in nav.split("composable(AppRoute.HOME)",1)[1].split("composable(AppRoute.LESSON_INTRO)",1)[0]: fail("QA route leaked into Home")
    if "validate_native_world3_page90_previews.py --lesson number-bonds" not in workflow: fail("Contracts CI native number-bonds step missing")
    for term in ("page90RequiresOfflineCountersAndCompletesTotalsSevenThroughTen","allZeroRowsArePresentAndContinueWaitsForSubmission","۰ + ۷ = ۷","۷ + ۰ = ۷"):
        if term not in tests: fail("Number-bonds Compose test missing "+term)
    for term in ("design_draft_not_for_production","PDF رسمی چاپ ۱۴۰۵","تأیید آموزگار","Room v5"):
        if term not in doc: fail("Number-bonds documentation missing "+term)
    print("PASS: native page 90 number bonds | totals 7-10 | ordered zero-inclusive rows | QA-only")


def green_grid() -> None:
    lesson = "g1-world3-green-grid-pattern-001"
    base = ROOT / "docs/curriculum/vertical_slices/world-3-section-13" / lesson
    candidate = load(base / "ACTIVITY_CANDIDATES_V0.1.json")
    stages = load(base / "STAGE_MAP_V0.1.json")
    pack = load(PACK)
    screen = (ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3Page90VerticalSlices.kt").read_text(encoding="utf-8")
    renderer = (ROOT / "android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt").read_text(encoding="utf-8")
    board = (ROOT / "android/app/src/main/java/com/mathadventure/app/ui/GridPatternContinueBoard.kt").read_text(encoding="utf-8")
    nav = (ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt").read_text(encoding="utf-8")
    tests = (ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3Page90VerticalSlicesTest.kt").read_text(encoding="utf-8")
    workflow = (ROOT / ".github/workflows/contracts.yml").read_text(encoding="utf-8")
    doc = (ROOT / "docs/curriculum/vertical_slices/world-3-section-13/PAGE_90_NATIVE_QA_PREVIEWS_V0.1_FA.md").read_text(encoding="utf-8")
    unit = [0,1,1,2,1,1]
    expected = {
        lesson+"-a1":(unit,1,[0]),
        lesson+"-a2":(unit,3,[0,1,1]),
        lesson+"-a3":(unit+[0,1,1],3,[2,1,1]),
        lesson+"-a4":(unit+unit,6,unit),
    }
    skill = {"MA-G1-PAT-002"}
    components = ["GridPatternContinueBoard","ThreeRowGridStrip","PatternCell","OutlinedButton","FeedbackNotice"]
    if candidate.get("status") != "design_draft_not_for_production" or stages.get("status") != "design_draft_not_for_production": fail("Green-grid Candidate/StageMap must remain Draft")
    if stages.get("source",{}).get("sectionNumbers") != [13] or stages.get("source",{}).get("printedPages") != [89,90]: fail("Green-grid StageMap source mismatch")
    if set(stages.get("skillIds",[])) != skill: fail("Green-grid skill trace mismatch")
    errors = list(Draft202012Validator(load(ROOT/"contracts/lesson-stage-map.schema.json")).iter_errors(stages))
    if errors: fail("Green-grid StageMap schema: "+errors[0].message)
    ss = stages.get("stages",[])
    if [x.get("key") for x in ss] != CANONICAL or [x.get("step") for x in ss] != list(range(1,8)): fail("Green-grid seven-stage order mismatch")
    if ss[1].get("interaction",{}).get("mode") != "offline_manipulative" or "کاغذ شطرنجی" not in ss[1].get("experienceFa",""): fail("Hands-on paper grid is missing")
    ids = {x["activityId"] for l in pack["lessons"] for x in l["activities"]}
    if len(pack["lessons"]) != 7 or sum(len(l["activities"]) for l in pack["lessons"]) != 41: fail("Active Pilot Pack count changed")
    by_id = {a["activityId"]:a for a in candidate["activities"]}
    if set(by_id) != set(expected) or len(by_id) != 4: fail("Expected four green-grid Activities")
    activity_validator = Draft202012Validator(load(ROOT/"contracts/activity.schema.json"))
    for aid,(given,target,rows) in expected.items():
        a = by_id[aid]
        errors = list(activity_validator.iter_errors(a))
        if errors: fail(aid+" schema: "+errors[0].message)
        if set(a.get("skillIds",[])) != skill or a.get("componentIds") != components: fail(aid+" skill/component trace mismatch")
        p = a["interaction"]["promptData"]
        if a["interaction"].get("type") != "grid_pattern_continue" or a["interaction"].get("responseMode") != "tap_sequence": fail(aid+" interaction mismatch")
        if p.get("repeatingUnit") != unit or p.get("givenRows") != given or p.get("targetColumnCount") != target: fail(aid+" prompt data mismatch")
        expected_answer = ",".join(map(str,rows))
        if a["answerKey"].get("evaluationType") != "exact_choice" or a["answerKey"].get("expected") != expected_answer: fail(aid+" answer order mismatch")
        if given != [unit[i%6] for i in range(len(given))] or rows != [unit[(len(given)+i)%6] for i in range(target)]: fail(aid+" must continue the six-column unit exactly")
        if [h["level"] for h in a.get("hints",[])] != [1,2]: fail(aid+" requires two progressive hints")
        trace = a.get("sourceTrace",{})
        if trace.get("printedPages") != [90] or trace.get("sectionNumbers") != [13]: fail(aid+" Source Trace must target page 90")
        if "PDF رسمی چاپ ۱۴۰۵" not in trace.get("note","") or "هنوز" not in trace.get("note",""): fail(aid+" official source review gate missing")
        if aid in ids: fail(aid+" Draft content leaked into Pilot Pack")
        pattern = re.compile(r'GreenGridTask\("'+re.escape(aid)+r'",\s*listOf\(([^)]*)\),\s*listOf\(([^)]*)\),\s*(\d+),\s*"([^"]+)",\s*"([^"]+)"')
        match = pattern.search(screen)
        if not match: fail(aid+" native green-grid task missing")
        native_unit = [int(x) for x in re.findall(r"\d+",match.group(1))]
        native_given = [int(x) for x in re.findall(r"\d+",match.group(2))]
        if native_unit != unit or native_given != given or int(match.group(3)) != target or match.group(5) != expected_answer: fail(aid+" native task data differs from Candidate")
        if match.group(4) != p["questionFa"]: fail(aid+" native question differs")
    if "GridPatternContinueBoard(" not in renderer or "onSubmitChoice(selectedRows.joinToString" not in board: fail("Existing GridPatternContinueBoard integration changed")
    if "LayoutDirection.Ltr" not in board or "tapOrderMatters" not in str(stages.get("constraints",{})): fail("Left-to-right order must remain enforced")
    if "Modifier.size(48.dp)" not in board: fail("Grid pattern cells must expose a 48dp minimum touch target")
    if "ActivityPrompt.GridPatternContinue(" not in screen or "GreenGridEvidence(" not in screen: fail("Native grid-pattern screen not connected")
    if any(x in screen for x in ("MathAdventureDatabase","PilotProgressRepository","androidx.room")): fail("QA screen writes to Room/Progress")
    route = 'WORLD3_GREEN_GRID_PATTERN_VERTICAL_SLICE = "world3-green-grid-pattern-page90-preview"'
    if route not in nav or "World3GreenGridPatternVerticalSliceScreen(onExit" not in nav: fail("Green-grid QA route missing")
    if "WORLD3_GREEN_GRID_PATTERN_VERTICAL_SLICE" in nav.split("composable(AppRoute.HOME)",1)[1].split("composable(AppRoute.LESSON_INTRO)",1)[0]: fail("QA route leaked into Home")
    if "validate_native_world3_page90_previews.py --lesson green-grid" not in workflow: fail("Contracts CI native green-grid step missing")
    for term in ("page90RequiresOfflineGridPaperPracticeAndCompletesTheSixColumnCycle","selectionsCanBeCorrectedBeforeSubmissionAndHintsDoNotUnlockContinue","enterRows(listOf(0,1,1,2,1,1),13)"):
        if term not in tests: fail("Green-grid Compose test missing "+term)
    for term in ("design_draft_not_for_production","PDF رسمی چاپ ۱۴۰۵","تأیید آموزگار","Room v5"):
        if term not in doc: fail("Green-grid documentation missing "+term)
    print("PASS: native page 90 green-grid pattern | six-column sequence | QA-only")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--lesson", choices=("number-bonds","green-grid"), required=True)
    choice = parser.parse_args().lesson
    number_bonds() if choice == "number-bonds" else green_grid()
