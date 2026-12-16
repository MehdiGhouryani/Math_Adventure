#!/usr/bin/env python3
"""Validate Math Adventure repository contracts, pilot content and backlog links."""
from pathlib import Path
import csv, hashlib, json, re, sys
from jsonschema import Draft202012Validator, FormatChecker
from docx import Document

ROOT = Path(__file__).resolve().parents[1]
CONTRACTS = ROOT / "contracts"
SCHEMA = json.loads((CONTRACTS / "activity.schema.json").read_text(encoding="utf-8"))
AUDIO_SCHEMA_PATH = CONTRACTS / "audio-asset-manifest.schema.json"
AUDIO_EXAMPLE_PATH = CONTRACTS / "examples" / "audio-asset-manifest.example.json"
AUDIO_RUNTIME_PATH = ROOT / "android" / "app" / "src" / "main" / "assets" / "audio-manifest.v1.json"
AUDIO_SCHEMA = json.loads(AUDIO_SCHEMA_PATH.read_text(encoding="utf-8")) if AUDIO_SCHEMA_PATH.is_file() else {}
AUDIO_EXAMPLE = json.loads(AUDIO_EXAMPLE_PATH.read_text(encoding="utf-8")) if AUDIO_EXAMPLE_PATH.is_file() else {}
SAMPLE_PATH = ROOT / "android" / "app" / "src" / "main" / "assets" / "pilot_pack_01.sample.json"
SAMPLE = json.loads(SAMPLE_PATH.read_text(encoding="utf-8"))
MA02 = ROOT / "docs" / "product" / "MA-02-Grade1-Curriculum-Blueprint-FA-v0.4.docx"
BACKLOG = ROOT / "docs" / "architecture" / "implementation" / "backlog" / "IMPLEMENTATION_BACKLOG.csv"
EXPECTED_PILOT_SKILLS = {
    "MA-G1-CNT-001", "MA-G1-CNT-002", "MA-G1-CNT-003", "MA-G1-CNT-004", "MA-G1-CNT-005",
    "MA-G1-DAT-001", "MA-G1-DAT-002", "MA-G1-GEO-001", "MA-G1-GEO-002", "MA-G1-GEO-003",
    "MA-G1-NUM-003", "MA-G1-NUM-007", "MA-G1-PAT-001", "MA-G1-PRO-001",
    "MA-G1-ADD-001", "MA-G1-SUB-001", "MA-G1-TOOL-001", "MA-G1-TOOL-002",
}

errors=[]
validator=Draft202012Validator(SCHEMA, format_checker=FormatChecker())
if not AUDIO_SCHEMA_PATH.is_file():
    errors.append("Audio Asset Manifest schema is missing")
else:
    audio_schema_validator = Draft202012Validator(AUDIO_SCHEMA, format_checker=FormatChecker())
    if not AUDIO_EXAMPLE_PATH.is_file():
        errors.append("Audio Asset Manifest example is missing")
    else:
        for err in audio_schema_validator.iter_errors(AUDIO_EXAMPLE):
            errors.append(f"Audio manifest example: {err.message}")
all_activities=[]
activity_ids=[]
activity_types=set()
used_skills=set()
for lesson in SAMPLE.get("lessons",[]):
    used_skills.update(lesson.get("skillIds",[]))
    for act in lesson.get("activities",[]):
        all_activities.append(act)
        activity_ids.append(act.get("activityId"))
        activity_types.add((act.get("interaction") or {}).get("type"))
        used_skills.update(act.get("skillIds",[]))
        for err in validator.iter_errors(act):
            errors.append(f"Activity {act.get('activityId')}: {err.message}")
if len(activity_ids) != len(set(activity_ids)):
    errors.append("Duplicate activityId in Pilot Pack")
if used_skills != EXPECTED_PILOT_SKILLS:
    errors.append(f"Pilot skills mismatch: expected {sorted(EXPECTED_PILOT_SKILLS)}, found {sorted(used_skills)}")
if len(all_activities) != 41:
    errors.append(f"Expected 41 executable draft World 1 activities, found {len(all_activities)}")
if len(SAMPLE.get("lessons", [])) != 7:
    errors.append(f"Expected 7 draft World 1 lessons, found {len(SAMPLE.get('lessons', []))}")
if len(activity_types) != 10:
    errors.append(f"Expected 10 registered renderer types in World 1, found {sorted(activity_types)}")

# Compare the authored schema with the actual Kotlin registry, including inactive types.
learning = ROOT / "android/app/src/main/java/com/mathadventure/app/core/learning"
registry = (learning / "ActivityRendererRegistry.kt").read_text(encoding="utf-8")
definitions = re.findall(r'ActivityRendererDefinition\("([^"]+)", setOf\(([^)]+)\), setOf\(([^)]+)\)', registry)
renderers = {name: (set(re.findall(r'"(.*?)"', modes)), set(re.findall(r'"(.*?)"', answers)))
             for name, modes, answers in definitions}
schema_types = SCHEMA["properties"]["interaction"]["properties"]["type"]["enum"]
if len(definitions) != len(renderers) or set(schema_types) != set(renderers):
    errors.append(f"Renderer registry duplicate or schema drift: {set(schema_types) ^ set(renderers)}")
for act in all_activities:
    interaction = act["interaction"]
    modes, answers = renderers.get(interaction["type"], (set(), set()))
    if interaction["responseMode"] not in modes or act["answerKey"]["evaluationType"] not in answers:
        errors.append(f"Unsupported renderer contract: {act['activityId']}")

# v0.31 explicit 7-stage traceability: report gaps; never infer a missing task.
EXPECTED_STAGE_IDS = [
    "story_context", "hands_on", "visual_representation", "language_symbol",
    "guided_practice", "learning_transfer", "learning_evidence",
]
activity_index = {activity.get("activityId"): activity for activity in all_activities}
stage_count = 0
activity_backed_stages = 0
for lesson in SAMPLE.get("lessons", []):
    stages = lesson.get("stageMap", [])
    stage_count += len(stages)
    if [stage.get("stageId") for stage in stages] != EXPECTED_STAGE_IDS:
        errors.append(f"Lesson {lesson.get('lessonId')} must declare all seven Stage IDs in canonical order")
    for stage in stages:
        if not stage.get("objectiveFa") or not stage.get("experienceFa") or not stage.get("evidenceMethodFa"):
            errors.append(f"Stage {stage.get('stageId')} of {lesson.get('lessonId')} is missing objective, experience or evidence notes")
        linked_ids = stage.get("activityIds", [])
        if len(linked_ids) != len(set(linked_ids)):
            errors.append(f"Stage {stage.get('stageId')} of {lesson.get('lessonId')} has duplicate Activity IDs")
        linked = [activity_index.get(activity_id) for activity_id in linked_ids]
        if any(activity is None for activity in linked):
            errors.append(f"Stage {stage.get('stageId')} of {lesson.get('lessonId')} references an unknown Activity ID")
        elif any(activity.get("stageId") != stage.get("stageId") or activity.get("lessonId", lesson.get('lessonId')) != lesson.get("lessonId") for activity in linked):
            errors.append(f"Stage {stage.get('stageId')} of {lesson.get('lessonId')} references a task owned by another stage/lesson")
        if linked_ids:
            activity_backed_stages += 1
            actual_skills = {skill for activity in linked for skill in activity.get("skillIds", [])}
            if set(stage.get("skillIds", [])) != actual_skills:
                errors.append(f"Stage {stage.get('stageId')} Skill IDs do not match its linked Activities")
        else:
            if stage.get("stageId") in {"story_context", "learning_evidence"}:
                if stage.get("completionMode") == "activity_attempt":
                    errors.append(f"Non-activity milestone {stage.get('stageId')} must not declare activity_attempt")
            else:
                errors.append(f"Required learning stage {stage.get('stageId')} of {lesson.get('lessonId')} has no Activity ID")
if stage_count != 49:
    errors.append(f"Expected 49 World 1 Stage slots (7 lessons × 7 stages), found {stage_count}")
if activity_backed_stages != 35:
    errors.append(f"Expected all 35 non-story/non-evidence stages to link executable Activities, found {activity_backed_stages}")

# Targeted regression contract checks for the v0.28 JSON/Kotlin/Compose parity defects.
by_activity_id = {a.get("activityId"): a for a in all_activities}
count_sequence = by_activity_id.get("g1-counting-001-a1", {})
if count_sequence:
    interaction = count_sequence.get("interaction", {})
    prompt = interaction.get("promptData", {})
    answer = count_sequence.get("answerKey", {})
    expected_ids = [obj.get("id") for obj in prompt.get("objects", [])]
    if prompt.get("layoutVariant") != "scattered-not-overlapping":
        errors.append("CountSequence must declare its intended scattered-not-overlapping layout")
    if answer.get("evaluationType") != "unique_selection":
        errors.append("CountSequence must evaluate unique object selection, not tap order")
    expected_answer_ids = answer.get("expected", [])
    if (
        len(expected_ids) != len(set(expected_ids))
        or len(expected_answer_ids) != len(set(expected_answer_ids))
        or set(expected_answer_ids) != set(expected_ids)
    ):
        errors.append("CountSequence expected IDs must match every prompt object exactly once")
    duplicate_answer_fixture = json.loads(json.dumps(count_sequence))
    duplicate_answer_fixture["answerKey"]["expected"] = expected_answer_ids + expected_answer_ids[:1]
    if not list(validator.iter_errors(duplicate_answer_fixture)):
        errors.append("CountSequence schema must reject duplicate expected object IDs")

count_total = by_activity_id.get("g1-counting-001-a2", {})
if count_total:
    prompt = count_total.get("interaction", {}).get("promptData", {})
    if prompt.get("assetId") != "leaf.token" or prompt.get("layoutVariant") != "new-layout":
        errors.append("CountTotal leaf activity must preserve its authored asset and new-layout variant")
    if "برگ" not in count_total.get("instruction", {}).get("textFa", ""):
        errors.append("CountTotal instruction must name the leaf objects shown by its asset")

# ContinuePattern language/symbol variants must expose a complete Persian label for each stable choice ID.
for activity in all_activities:
    interaction = activity.get("interaction", {})
    prompt = interaction.get("promptData", {})
    if interaction.get("type") == "continue_pattern" and prompt.get("answerLabels"):
        options = prompt.get("answerOptions", [])
        labels = prompt.get("answerLabels", {})
        if set(labels) != set(options):
            errors.append(f"{activity.get('activityId')} answerLabels keys must exactly match answerOptions")
        if any(not isinstance(label, str) or not label.strip() for label in labels.values()):
            errors.append(f"{activity.get('activityId')} contains an empty/non-text answer label")

# Audio manifest integrity: references, targets, pack identity and local file hashes.
audio_references = {}
duplicate_audio_references = set()
for lesson in SAMPLE.get("lessons", []):
    for stage in lesson.get("stageMap", []):
        asset_id = stage.get("audioAssetId")
        if asset_id:
            if asset_id in audio_references:
                duplicate_audio_references.add(asset_id)
            audio_references[asset_id] = {
                "type": "stage",
                "lessonId": lesson.get("lessonId"),
                "stageId": stage.get("stageId"),
            }
    for activity in lesson.get("activities", []):
        asset_id = (activity.get("instruction") or {}).get("audioAssetId")
        if asset_id:
            if asset_id in audio_references:
                duplicate_audio_references.add(asset_id)
            audio_references[asset_id] = {
                "type": "activity",
                "lessonId": lesson.get("lessonId"),
                "activityId": activity.get("activityId"),
            }

if (AUDIO_RUNTIME_PATH.parent / "audio" / AUDIO_RUNTIME_PATH.name).exists():
    errors.append("Runtime audio manifest belongs at the assets root")
if AUDIO_RUNTIME_PATH.is_file():
    try:
        audio_manifest = json.loads(AUDIO_RUNTIME_PATH.read_text(encoding="utf-8"))
        audio_schema_validator = Draft202012Validator(AUDIO_SCHEMA, format_checker=FormatChecker())
        for err in audio_schema_validator.iter_errors(audio_manifest):
            errors.append(f"Runtime audio manifest: {err.message}")
        if audio_manifest.get("packId") != SAMPLE.get("pack", {}).get("packId"):
            errors.append("Audio manifest packId does not match the canonical Pilot Pack")
        if audio_manifest.get("contentReleaseId") != SAMPLE.get("contentReleaseId"):
            errors.append("Audio manifest contentReleaseId does not match the canonical Pilot Pack")
        assets = audio_manifest.get("assets", [])
        asset_ids = [asset.get("assetId") for asset in assets]
        if len(asset_ids) != len(set(asset_ids)):
            errors.append("Audio manifest contains duplicate assetId values")
        if len({a["filePath"] for a in assets}) != len(assets):
            errors.append("Duplicate audio paths")
        assets_by_id = {asset.get("assetId"): asset for asset in assets}
        if duplicate_audio_references:
            errors.append(f"Audio asset IDs must be unique per content target: {sorted(duplicate_audio_references)}")
        from validate_audio_bundle import _get_targets
        targets = _get_targets(SAMPLE)
        for asset_id, reference in audio_references.items():
            asset = assets_by_id.get(asset_id)
            if asset is None:
                errors.append(f"Pilot Pack references missing audio asset: {asset_id}")
                continue
            if asset.get("textFa") != targets[asset_id]["textFa"]:
                errors.append(f"Audio text differs from target: {asset_id}")
            if asset.get("target") != reference:
                errors.append(f"Audio asset {asset_id} target does not match the Pilot Pack reference")
            expected_role = "stage_narration" if reference["type"] == "stage" else "activity_instruction"
            if asset.get("role") != expected_role:
                errors.append(f"Audio asset {asset_id} role does not match its Stage/Activity target")
        for asset in assets:
            asset_id = asset.get("assetId")
            if asset_id not in audio_references:
                errors.append(f"Orphan audio asset is not referenced by the Pilot Pack: {asset_id}")
            relative_path = asset.get("filePath", "")
            candidate = (AUDIO_RUNTIME_PATH.parent / relative_path).resolve()
            audio_root = (AUDIO_RUNTIME_PATH.parent / "audio").resolve()
            if audio_root not in candidate.parents:
                errors.append(f"Audio asset path escapes the audio directory: {asset_id}")
                continue
            if not candidate.is_file():
                errors.append(f"Audio asset file is missing: {relative_path}")
                continue
            payload = candidate.read_bytes()
            from validate_audio_bundle import _verify_audio_signature, MIME_BY_FORMAT
            _verify_audio_signature(asset, payload)
            if candidate.suffix != "." + asset["format"] or asset["mimeType"] != MIME_BY_FORMAT[asset["format"]]:
                errors.append(f"Audio format mismatch: {asset_id}")
            if len(payload) != asset.get("sizeBytes"):
                errors.append(f"Audio asset size mismatch: {asset_id}")
            if hashlib.sha256(payload).hexdigest() != asset.get("sha256"):
                errors.append(f"Audio asset SHA-256 mismatch: {asset_id}")
            if SAMPLE.get("pack", {}).get("status") in {"released", "published"} and asset.get("reviewStatus") not in {"approved", "published"}:
                errors.append(f"Released Pilot Pack contains unapproved audio asset: {asset_id}")
    except Exception as exc:
        errors.append(f"Runtime Audio Asset Manifest cannot be loaded/validated: {exc}")
elif audio_references:
    errors.append("Pilot Pack references audioAssetId values but the runtime audio manifest is missing")

compare = by_activity_id.get("g1-compare-sets-001-a1", {})
if compare:
    prompt = compare.get("interaction", {}).get("promptData", {})
    answer = compare.get("answerKey", {})
    instruction = compare.get("instruction", {}).get("textFa", "")
    if prompt.get("leftCount") == prompt.get("rightCount") and answer.get("expected") == "equal":
        if "بیشتر" in instruction or "کمتر" in instruction:
            errors.append("Equal CompareSets instruction must not presuppose a greater/lesser group")

# Validate the source-derived Skill Graph without rewriting its prerequisites.
GRAPH = ROOT / "android" / "app" / "src" / "main" / "assets" / "grade1_skill_graph.v1.sample.json"
try:
    graph = json.loads(GRAPH.read_text(encoding="utf-8"))
    graph_skills = graph.get("skills", [])
    graph_ids = {x.get("skillId") for x in graph_skills}
    if len(graph_skills) != 52 or len(graph_ids) != 52:
        errors.append(f"Skill Graph must contain 52 unique skills, found {len(graph_skills)} / {len(graph_ids)}")
    sections = graph.get("sectionSkillMap", [])
    if len(sections) != 25 or {x.get("sectionNumber") for x in sections} != set(range(1, 26)):
        errors.append("Skill Graph must map all 25 textbook sections exactly once")
    missing_prerequisites = sorted({p for x in graph_skills for p in x.get("prerequisiteSkillIds", []) if p not in graph_ids})
    if missing_prerequisites:
        errors.append(f"Skill Graph has missing prerequisite references: {missing_prerequisites}")
    missing_section_skills = sorted({sid for x in sections for sid in x.get("skillIds", []) if sid not in graph_ids})
    if missing_section_skills:
        errors.append(f"Section map has unknown skills: {missing_section_skills}")
    missing_pilot_graph_skills = sorted(used_skills - graph_ids)
    if missing_pilot_graph_skills:
        errors.append(f"Pilot references skills missing from Skill Graph: {missing_pilot_graph_skills}")
    # Detect, report and preserve cycles; never auto-correct curriculum prerequisites in CI.
    graph_by_id = {x["skillId"]: x for x in graph_skills}
    graph_state, graph_stack, graph_cycles = {}, [], []
    def visit_skill(skill_id):
        state = graph_state.get(skill_id, 0)
        if state == 2:
            return
        if state == 1:
            start = graph_stack.index(skill_id)
            cycle = graph_stack[start:] + [skill_id]
            fingerprint = tuple(sorted(set(cycle[:-1])))
            if fingerprint not in {tuple(sorted(set(c[:-1]))) for c in graph_cycles}:
                graph_cycles.append(cycle)
            return
        graph_state[skill_id] = 1
        graph_stack.append(skill_id)
        for prerequisite in graph_by_id.get(skill_id, {}).get("prerequisiteSkillIds", []):
            if prerequisite in graph_by_id:
                visit_skill(prerequisite)
        graph_stack.pop()
        graph_state[skill_id] = 2
    for skill_id in graph_by_id:
        visit_skill(skill_id)
    if not graph_cycles:
        errors.append("Expected the current MA-02 v0.4 CNT-006 / NUM-008 prerequisite cycle to remain visible for review")
    else:
        print("Skill graph warnings (preserved, not auto-fixed):")
        for cycle in graph_cycles:
            print("- " + " -> ".join(cycle))
except Exception as exc:
    errors.append(f"Skill Graph cannot be loaded/validated: {exc}")


# The Android runtime asset is the single canonical Pilot Pack source.
if not SAMPLE_PATH.is_file():
    errors.append("Canonical Android Pilot Pack asset is missing")
if (CONTRACTS / "pilot_pack_01.sample.json").exists():
    errors.append("Duplicate Pilot Pack found under contracts; keep the Android runtime asset as the single source of truth")

# When running from the full project, cross-check skill IDs against MA-02.
# The standalone Android source bundle intentionally omits product DOCX files.
source_skills=set()
if MA02.is_file():
    doc=Document(MA02)
    source_text='\n'.join([p.text for p in doc.paragraphs] + [c.text for t in doc.tables for row in t.rows for c in row.cells])
    source_skills=set(re.findall(r"MA-G1-[A-Z]+-[0-9]{3}", source_text))
    missing=sorted(used_skills-source_skills)
    if missing: errors.append(f"Pilot references unknown MA-02 skill IDs: {missing}")
    if len(source_skills) != 52: errors.append(f"Expected 52 unique MA-02 skills in this draft, found {len(source_skills)}")
else:
    print("NOTE: MA-02 DOCX source cross-check skipped (standalone Android source bundle)")

# The active MVP is local-first. OpenAPI is not part of the active local-first contract set.
if (CONTRACTS / "openapi.yaml").exists():
    errors.append("Active contracts must not expose the deferred remote API; keep OpenAPI in the archive")

# Backlog integrity is checked when the full project plan is present.
rows=[]
if BACKLOG.is_file():
    rows=list(csv.DictReader(BACKLOG.open(encoding='utf-8-sig',newline='')))
    ids=[r['Task_ID'] for r in rows]
    idset=set(ids)
    if len(ids)!=len(idset): errors.append('Duplicate backlog Task_ID found')
    for r in rows:
        deps=[x.strip() for x in r['Dependencies'].split(';') if x.strip() and x.strip().lower() not in {'none','n/a'}]
        unresolved=[d for d in deps if d not in idset]
        if unresolved: errors.append(f"{r['Task_ID']} has unresolved dependencies: {unresolved}")
else:
    print("NOTE: implementation backlog check skipped (standalone Android source bundle)")

if errors:
    print('CONTRACT VALIDATION: FAIL')
    for e in errors: print('-',e)
    sys.exit(1)
print('CONTRACT VALIDATION: PASS')
print(f'- Activities validated: {len(all_activities)}')
print(f'- Stage slots: {stage_count}; all {activity_backed_stages} required learning stages link activities; only story/evidence milestones remain unscored')
print(f'- Renderer types in Pilot: {sorted(activity_types)}')
print(f'- Pilot skill IDs: {sorted(used_skills)}')
print('- Skill graph: 52 skills / 25 sections; source cycle intentionally preserved for educator review')
if source_skills: print(f'- Unique MA-02 skill IDs: {len(source_skills)}')
print('- Active API contract: deferred; OpenAPI snapshot retained in archive')
if rows: print(f'- Backlog tasks and dependencies: {len(rows)} / resolved')
