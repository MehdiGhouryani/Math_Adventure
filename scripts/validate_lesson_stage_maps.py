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
SCHEMA_PATH = ROOT / "09_Content_Production/schemas/lesson-stage-map.schema.json"
CURRICULUM_PATH = ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json"


def fail(message: str) -> None:
    raise SystemExit(f"FAIL: {message}")


def main() -> int:
    schema = json.loads(SCHEMA_PATH.read_text(encoding="utf-8"))
    curriculum = json.loads(CURRICULUM_PATH.read_text(encoding="utf-8"))
    skill_ids = {item["skillId"] for item in curriculum["skills"]}
    validator = Draft202012Validator(schema)
    files = sorted((ROOT / "09_Content_Production/vertical_slices").glob("*/STAGE_MAP_*.json"))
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
