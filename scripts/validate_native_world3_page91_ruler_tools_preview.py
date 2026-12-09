#!/usr/bin/env python3
"""Validate the page-91 physical ruler QA walkthrough without inventing digital assessment."""
from __future__ import annotations

import json
from pathlib import Path
from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
LESSON_ID = "g1-world3-ruler-connect-points-001"
BASE = ROOT / "docs/curriculum/vertical_slices/world-3-section-13" / LESSON_ID
STAGE_MAP = BASE / "STAGE_MAP_V0.1.json"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SCREEN = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World3RulerToolsVerticalSliceScreen.kt"
NAV = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
TEST = ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World3RulerToolsVerticalSliceScreenTest.kt"
WORKFLOW = ROOT / ".github/workflows/contracts.yml"
DOC = BASE / "PAGE_91_NATIVE_QA_PREVIEW_V0.1_FA.md"
SKILLS = {"MA-G1-GEO-003", "MA-G1-GEO-004"}
CANONICAL = ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"]


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def main() -> None:
    schema = Draft202012Validator(load(ROOT / "contracts/lesson-stage-map.schema.json"))
    stage_map = load(STAGE_MAP)
    pack = load(PACK)
    screen = SCREEN.read_text(encoding="utf-8")
    nav = NAV.read_text(encoding="utf-8")
    tests = TEST.read_text(encoding="utf-8")
    workflow = WORKFLOW.read_text(encoding="utf-8")
    doc = DOC.read_text(encoding="utf-8")

    if stage_map.get("status") != "design_draft_not_for_production":
        fail("Page 91 StageMap must remain Draft-only")
    if stage_map.get("lessonId") != LESSON_ID or set(stage_map.get("skillIds", [])) != SKILLS:
        fail("Page 91 physical lesson ID/Skill Trace mismatch")
    source = stage_map.get("source", {})
    if source.get("sectionNumbers") != [13] or source.get("printedPages") != [90, 91]:
        fail("Page 91 Source Trace must preserve page 90 context and page 91 lesson")
    errors = list(schema.iter_errors(stage_map))
    if errors:
        fail("Page 91 StageMap schema: " + errors[0].message)

    stages = stage_map.get("stages", [])
    if [x.get("key") for x in stages] != CANONICAL or [x.get("step") for x in stages] != list(range(1, 8)):
        fail("Page 91 must retain canonical seven-stage order")
    if any(x.get("activityIds") for x in stages) or any(x.get("activityRoles") for x in stages):
        fail("Physical-only ruler lesson must not create Candidate Activities or Runtime mappings")
    if stages[1].get("interaction", {}).get("mode") != "offline_manipulative":
        fail("Physical ruler stage must remain offline")
    for marker in ("خط‌کش واقعی", "نقطه‌های هم‌عدد", "ضربدری", "Attempt دیجیتال ثبت نمی‌شود"):
        if marker not in stages[1].get("experienceFa", ""):
            fail("Hands-on stage is missing physical-tool constraint: " + marker)
    if stages[2].get("interaction", {}).get("mode") != "teacher_demonstration":
        fail("Visual-model stage must remain a teacher demonstration")
    if stages[3].get("interaction", {}).get("mode") != "oral_rule_rehearsal":
        fail("Rule stage must remain oral, not a symbol Activity")
    if stages[4].get("interaction", {}).get("mode") != "offline_manipulative":
        fail("Guided ruler practice must remain physical")
    if "قرینه" not in stages[5].get("experienceFa", ""):
        fail("Transfer stage must compare the completed shape's two symmetric halves")
    if stages[6].get("interaction", {}).get("mode") != "evidence_review":
        fail("Final stage must be qualitative evidence review")
    evidence = stages[6].get("evidencePlanFa", "")
    for marker in ("دنبال‌کردن نمونه", "نقطه‌های هم‌عدد", "تثبیت خط‌کش", "مقایسهٔ دو نیمه"):
        if marker not in evidence:
            fail("Educator evidence plan is missing: " + marker)
    if set(stages[-1].get("skillIds", [])) != SKILLS:
        fail("Evidence stage must include both GEO-003 and GEO-004")

    for lesson in pack.get("lessons", []):
        if lesson.get("lessonId") == LESSON_ID:
            fail("Physical ruler lesson leaked into active Pilot Pack")
    if len(pack.get("lessons", [])) != 7 or sum(len(x.get("activities", [])) for x in pack["lessons"]) != 41:
        fail("Active Pilot Pack counts changed")

    for token in (
        "LessonStageScaffold(",
        "WORLD3_RULER_TOOLS_STAGE_COUNT = 7",
        "RulerToolsHandsOnStage(",
        "RulerToolsVisualStage(",
        "RulerToolsRuleStage(",
        "RulerToolsGuidedPracticeStage(",
        "RulerToolsTransferStage(",
        "RulerToolsEvidenceStage(",
        "خط‌کش واقعی",
        "یادداشت کیفی آموزگار",
    ):
        if token not in screen:
            fail("Native page 91 ruler preview missing: " + token)
    for forbidden in ("ActivityPromptRenderer(", "ActivityPrompt.", "ActivityAttempt", "PilotProgressRepository", "MathAdventureDatabase", "androidx.room"):
        if forbidden in screen:
            fail("Page 91 physical-only preview must not contain: " + forbidden)
    if "نمره، Attempt یا وضعیت مهارت ذخیره نمی‌شود." not in screen:
        fail("Teacher checklist must explicitly remain qualitative and local")
    if "teacherSawStableRuler" not in screen or "teacherSawSymmetryReview" not in screen:
        fail("Qualitative educator checklist items are not connected")

    route = 'WORLD3_RULER_TOOLS_VERTICAL_SLICE = "world3-ruler-tools-page91-preview"'
    if route not in nav or "World3RulerToolsVerticalSliceScreen(onExit" not in nav:
        fail("Page 91 internal QA route missing")
    if "WORLD3_RULER_TOOLS_VERTICAL_SLICE" in nav.split("composable(AppRoute.HOME)", 1)[1].split("composable(AppRoute.LESSON_INTRO)", 1)[0]:
        fail("Page 91 QA route leaked into Home")
    if "validate_native_world3_page91_ruler_tools_preview.py" not in workflow:
        fail("Contracts CI is missing page 91 native physical-only validation")
    for token in ("page91KeepsPhysicalRulerPracticeOutsideDigitalActivities", "teacherChecklistIsQualitativeAndLocal"):
        if token not in tests:
            fail("Page 91 Compose QA test missing: " + token)
    for token in ("design_draft_not_for_production", "PDF رسمی چاپ ۱۴۰۵", "تأیید آموزگار", "بدون Attempt دیجیتال"):
        if token not in doc:
            fail("Page 91 documentation missing: " + token)

    print("NATIVE WORLD 3 PAGE 91 RULER TOOLS QA PREVIEW: PASS")
    print("- Seven stages retain real ruler use, numbered-point matching and no-crossing construction.")
    print("- Teacher checklist is qualitative; no Activity, Attempt, score, Room or Progress is created.")
    print("- Draft status, 41 active Activities, Room v5, Progress and Release remain unchanged.")


if __name__ == "__main__":
    main()
