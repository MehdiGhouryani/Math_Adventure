#!/usr/bin/env python3
"""Validate MA lesson-stage authoring maps against the grade-1 catalog."""
from __future__ import annotations

import csv
import json
import sys
from pathlib import Path

try:
    from jsonschema import Draft202012Validator
except ImportError as exc:  # pragma: no cover - environment-specific
    raise SystemExit("jsonschema is required; install requirements-dev.txt") from exc

ROOT = Path(__file__).resolve().parents[1]
SCHEMA_PATH = ROOT / "contracts/lesson-stage-map.schema.json"
CURRICULUM_PATH = ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json"
PACK_PATH = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"


def fail(message: str) -> None:
    raise SystemExit(f"FAIL: {message}")


def build_activity_catalog(pack: dict) -> dict[str, dict]:
    catalog: dict[str, dict] = {}

    def add_activity(lesson_id: str, activity: dict, origin: str) -> None:
        activity_id = activity.get("activityId")
        if not activity_id:
            return
        if activity_id in catalog:
            fail(f"duplicate Activity ID across Pack/Candidates: {activity_id} ({origin})")
        catalog[activity_id] = {
            "lessonId": lesson_id,
            "stageId": activity.get("stageId"),
            "skillIds": set(activity.get("skillIds", [])),
            "origin": origin,
        }

    for lesson in pack.get("lessons", []):
        for activity in lesson.get("activities", []):
            add_activity(lesson.get("lessonId"), activity, "pilot_pack")

    candidate_root = ROOT / "docs/curriculum/vertical_slices"
    candidate_names = ("ACTIVITY_CANDIDATES_V0.1.json", "STORY_MANIPULATION_CANDIDATE_V0.1.json")
    for candidate_name in candidate_names:
        for path in sorted(candidate_root.rglob(candidate_name)):
            document = json.loads(path.read_text(encoding="utf-8"))
            for activity in document.get("activities", []):
                add_activity(document.get("lessonId"), activity, str(path.relative_to(ROOT)))

    return catalog


def validate_skill_grouping(document: dict, path: Path, valid_skill_ids: set[str], activity_catalog: dict[str, dict]) -> None:
    grouping = document.get("skillGrouping")
    if grouping is None:
        return

    primary = set(grouping.get("primarySkillIds", []))
    supporting = set(grouping.get("supportingSkillIds", []))
    independent = set(grouping.get("independentReviewSkillIds", []))
    if not primary:
        fail(f"{path.name}: primarySkillIds must not be empty")
    categories = [primary, supporting, independent]
    if any(categories[i] & categories[j] for i in range(3) for j in range(i + 1, 3)):
        fail(f"{path.name}: skillGrouping categories must be disjoint")
    grouped = primary | supporting | independent
    declared = set(document["skillIds"])
    if grouped != declared:
        fail(f"{path.name}: skillGrouping union differs from lesson skillIds")
    if grouped - valid_skill_ids:
        fail(f"{path.name}: skillGrouping references unknown Skill IDs {sorted(grouped - valid_skill_ids)}")

    core = primary | supporting
    mapped_core: set[str] = set()
    core_activity_ids: set[str] = set()
    for stage in document["stages"]:
        key = stage["key"]
        activity_ids = stage.get("activityIds", [])
        roles = stage.get("activityRoles", [])
        role_ids = [role.get("activityId") for role in roles]
        if len(role_ids) != len(set(role_ids)) or set(role_ids) != set(activity_ids):
            fail(f"{path.name}: activityRoles must map every Activity exactly once at stage {key}")

        role_skill_union: set[str] = set()
        for role in roles:
            activity_id = role["activityId"]
            role_skills = set(role.get("skillIds", []))
            if not role_skills or role_skills - valid_skill_ids:
                fail(f"{path.name}: empty or unknown role Skill IDs for {activity_id}")
            activity = activity_catalog.get(activity_id)
            if activity is None:
                fail(f"{path.name}: missing Pilot Pack Activity {activity_id}")
            if activity["lessonId"] != document["lessonId"]:
                fail(f"{path.name}: Activity {activity_id} belongs to another lesson")
            expected_runtime_stage = {
                "visual_model": "visual_representation",
                "math_symbol": "language_symbol",
                "transfer": "learning_transfer",
            }.get(key, key)
            if activity["stageId"] != expected_runtime_stage:
                fail(
                    f"{path.name}: Activity {activity_id} stage mismatch; "
                    f"map={stage_key}/{expected_runtime_stage}, activity={activity['stageId']}"
                )
            if role_skills != activity["skillIds"]:
                fail(f"{path.name}: activityRoles Skill IDs differ from Pilot Pack for {activity_id}")
            role_skill_union.update(role_skills)
            core_activity_ids.add(activity_id)

        if activity_ids and not roles:
            fail(f"{path.name}: stage {key} has Activities but no activityRoles")
        if activity_ids and role_skill_union != set(stage.get("skillIds", [])):
            fail(f"{path.name}: stage {key} skillIds must equal the union of activityRoles")
        if not activity_ids and key != "evidence" and stage.get("skillIds", []):
            fail(f"{path.name}: non-evidence stage {key} has skills but no Activity evidence")
        if key == "evidence" and set(stage.get("skillIds", [])) != core:
            fail(f"{path.name}: evidence stage must summarize only primary/supporting core skills")
        mapped_core.update(role_skill_union)

    if mapped_core != core:
        fail(f"{path.name}: core Activity Skill IDs differ from primary/supporting grouping")

    deck = document.get("independentReviewDeck")
    if independent and deck is None:
        fail(f"{path.name}: independentReviewSkillIds require an independentReviewDeck")
    if deck is None:
        return

    review_activity_ids: set[str] = set()
    review_skill_union: set[str] = set()
    for card in deck.get("cards", []):
        card_ids = set(card.get("activityIds", []))
        if not card_ids:
            fail(f"{path.name}: review card {card.get('cardId')} has no Activity IDs")
        if review_activity_ids & card_ids or core_activity_ids & card_ids:
            fail(f"{path.name}: an Activity is duplicated or both core and review")
        review_activity_ids.update(card_ids)

        actual_skills: set[str] = set()
        for activity_id in card_ids:
            activity = activity_catalog.get(activity_id)
            if activity is None:
                fail(f"{path.name}: review card references missing Activity {activity_id}")
            if activity["lessonId"] != document["lessonId"]:
                fail(f"{path.name}: review Activity {activity_id} belongs to another lesson")
            if activity["stageId"] != card["sourceRuntimeStageId"]:
                fail(f"{path.name}: review Activity {activity_id} source stage mismatch")
            actual_skills.update(activity["skillIds"])

        card_skills = set(card.get("skillIds", []))
        if card_skills != actual_skills:
            fail(f"{path.name}: review card {card['cardId']} Skill IDs differ from source Activity data")
        excluded = set(card.get("notEvidenceForSkillIds", []))
        counts_as_skill_evidence = card.get("countsAsSkillEvidence", True)
        if counts_as_skill_evidence:
            if card_skills - independent:
                fail(f"{path.name}: evidence review card {card['cardId']} must use independentReviewSkillIds")
            if excluded & card_skills or not core.issubset(excluded):
                fail(f"{path.name}: evidence review card {card['cardId']} must exclude all core skills")
            review_skill_union.update(card_skills)
        else:
            if not card.get("isOptional"):
                fail(f"{path.name}: practice-only review card {card['cardId']} must be optional")
            if card.get("evidencePolicy") != "practice_only_no_skill_evidence":
                fail(f"{path.name}: practice-only review card {card['cardId']} requires an explicit evidence policy")
            if not card_skills.issubset(excluded) or not core.issubset(excluded):
                fail(f"{path.name}: practice-only review card {card['cardId']} must exclude its source and all core Skills from evidence")

    if review_skill_union != independent:
        fail(f"{path.name}: review card Skill IDs differ from independentReviewSkillIds")


def validate_interaction_sequences(document: dict, path: Path) -> None:
    """Keep ordered multi-Activity stages explicit and independently assessed."""
    for stage in document["stages"]:
        interaction = stage.get("interaction", {})
        if interaction.get("mode") not in {
            "sequential_independent_data_tasks",
            "sequenced_activities",
            "sequenced_guided_practice",
        }:
            continue
        sequence = interaction.get("sequence")
        if sequence is None:
            fail(f"{path.name}: sequential independent Activity stage {stage['key']} requires a sequence")
        activity_ids = stage.get("activityIds", [])
        activity_modes = interaction.get("activityModes")
        if interaction.get("mode") in {"sequenced_activities", "sequenced_guided_practice"}:
            if not isinstance(activity_modes, dict) or set(activity_modes) != set(activity_ids):
                fail(f"{path.name}: activityModes must map every Activity exactly once at stage {stage['key']}")
        if sequence != activity_ids:
            fail(
                f"{path.name}: interaction sequence must exactly match Activity order "
                f"at stage {stage['key']}"
            )
        if interaction.get("eachRequiresSeparateAttempt") is not True:
            fail(
                f"{path.name}: every Activity in ordered sequence {stage['key']} "
                "must have an independent Attempt"
            )


def main() -> int:
    schema = json.loads(SCHEMA_PATH.read_text(encoding="utf-8"))
    curriculum = json.loads(CURRICULUM_PATH.read_text(encoding="utf-8"))
    pack = json.loads(PACK_PATH.read_text(encoding="utf-8"))
    skill_ids = {item["skillId"] for item in curriculum["skills"]}
    activity_catalog = build_activity_catalog(pack)
    validator = Draft202012Validator(schema)
    files = sorted((ROOT / "docs/curriculum/vertical_slices").rglob("STAGE_MAP_*.json"))
    if not files:
        fail("no STAGE_MAP_*.json files found")

    for path in files:
        document = json.loads(path.read_text(encoding="utf-8"))
        errors = sorted(validator.iter_errors(document), key=lambda e: list(e.path))
        if errors:
            first = errors[0]
            fail(f"{path.relative_to(ROOT)}: {'/'.join(map(str, first.path))}: {first.message}")

        declared = set(document["skillIds"])
        unknown = declared - skill_ids
        if unknown:
            fail(f"{path.name}: unknown Skill IDs {sorted(unknown)}")

        stages = document["stages"]
        if [stage["step"] for stage in stages] != list(range(1, 8)):
            fail(f"{path.name}: steps must be ordered 1..7")
        if len({stage["key"] for stage in stages}) != 7:
            fail(f"{path.name}: stage keys must be unique")

        for stage in stages:
            for skill_id in stage.get("skillIds", []):
                if skill_id not in skill_ids:
                    fail(f"{path.name}: stage {stage['step']} references unknown Skill ID {skill_id}")
            interaction = stage.get("interaction", {})
            object_ids = interaction.get("objectIds")
            if object_ids is not None:
                if len(object_ids) != len(set(object_ids)):
                    fail(f"{path.name}: duplicate object IDs at stage {stage['step']}")
                if len(object_ids) > document["constraints"]["maxSetSize"]:
                    fail(f"{path.name}: stage {stage['step']} exceeds maxSetSize")
                if interaction.get("tapOrderMatters") is not False:
                    fail(f"{path.name}: count interaction at stage {stage['step']} must be order-independent")
                expected_total = interaction.get("expectedTotal")
                if expected_total is not None and expected_total != len(object_ids):
                    fail(f"{path.name}: expectedTotal differs from objectIds length at stage {stage['step']}")

        validate_skill_grouping(document, path, skill_ids, activity_catalog)
        validate_interaction_sequences(document, path)

        manifest = path.parent / "ASSET_MANIFEST_V0.1.csv"
        if manifest.exists():
            with manifest.open(encoding="utf-8-sig", newline="") as handle:
                rows = list(csv.DictReader(handle))
            required = {"asset_id", "stage", "purpose", "status", "source_or_path", "alt_text_fa", "rights_status", "action"}
            if rows and not required.issubset(rows[0].keys()):
                fail(f"{manifest.name}: missing columns {sorted(required - set(rows[0].keys()))}")
            ids = [row["asset_id"] for row in rows]
            if len(ids) != len(set(ids)):
                fail(f"{manifest.name}: duplicated asset_id")

        print(f"PASS: {path.relative_to(ROOT)} ({len(stages)} stages, {len(declared)} skills)")

    return 0


if __name__ == "__main__":
    sys.exit(main())
