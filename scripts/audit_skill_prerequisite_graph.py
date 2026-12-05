#!/usr/bin/env python3
"""Audit prerequisite references and cycles in the Grade 1 Skill Graph.

Cycles are reported as educator-review warnings by default. Use --require-dag
only after the curriculum owner has approved an acyclic prerequisite model.
This tool never edits the source graph.
"""
from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_GRAPH = ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json"


def audit_skill_graph(graph: dict[str, Any]) -> dict[str, Any]:
    """Return a deterministic prerequisite audit without mutating graph data."""
    skills = graph.get("skills", [])
    ids = [str(item.get("skillId", "")).strip() for item in skills]
    missing_skill_ids = sorted({value for value in ids if not value})
    nonempty_ids = [value for value in ids if value]
    duplicate_skill_ids = sorted(
        value for value in set(nonempty_ids) if nonempty_ids.count(value) > 1
    )
    by_id = {
        str(item.get("skillId", "")).strip(): item
        for item in skills
        if str(item.get("skillId", "")).strip()
    }

    unknown_prerequisites: list[dict[str, str]] = []
    edge_count = 0
    for item in skills:
        skill_id = str(item.get("skillId", "")).strip()
        prerequisites = item.get("prerequisiteSkillIds", []) or []
        if not isinstance(prerequisites, list):
            unknown_prerequisites.append({
                "skillId": skill_id,
                "prerequisiteSkillId": "<prerequisiteSkillIds-not-a-list>",
            })
            continue
        for prerequisite in prerequisites:
            edge_count += 1
            prerequisite_id = str(prerequisite).strip()
            if prerequisite_id not in by_id:
                unknown_prerequisites.append({
                    "skillId": skill_id,
                    "prerequisiteSkillId": prerequisite_id,
                })

    state: dict[str, int] = {}
    stack: list[str] = []
    cycle_by_fingerprint: dict[tuple[str, ...], list[str]] = {}

    def visit(skill_id: str) -> None:
        current_state = state.get(skill_id, 0)
        if current_state == 2:
            return
        if current_state == 1:
            start = stack.index(skill_id)
            body = stack[start:]
            rotations = [
                tuple(body[index:] + body[:index])
                for index in range(len(body))
            ]
            fingerprint = min(rotations)
            cycle_by_fingerprint[fingerprint] = list(fingerprint) + [fingerprint[0]]
            return

        state[skill_id] = 1
        stack.append(skill_id)
        prerequisites = by_id[skill_id].get("prerequisiteSkillIds", []) or []
        if isinstance(prerequisites, list):
            for prerequisite in sorted(str(value).strip() for value in prerequisites):
                if prerequisite in by_id:
                    visit(prerequisite)
        stack.pop()
        state[skill_id] = 2

    for skill_id in sorted(by_id):
        visit(skill_id)

    cycles = []
    for path in sorted(cycle_by_fingerprint.values()):
        requires = [
            {"skillId": path[index], "prerequisiteSkillId": path[index + 1]}
            for index in range(len(path) - 1)
        ]
        cycles.append({"skillPath": path, "requires": requires})

    structural_error = bool(missing_skill_ids or duplicate_skill_ids or unknown_prerequisites)
    return {
        "schemaVersion": "1.0",
        "graphId": graph.get("graphId"),
        "skillCount": len(skills),
        "prerequisiteEdgeCount": edge_count,
        "missingSkillIds": missing_skill_ids,
        "duplicateSkillIds": duplicate_skill_ids,
        "unknownPrerequisites": sorted(
            unknown_prerequisites,
            key=lambda item: (item["skillId"], item["prerequisiteSkillId"]),
        ),
        "cycles": cycles,
        "isAcyclic": not cycles,
        "status": (
            "invalid_references"
            if structural_error
            else "review_required"
            if cycles
            else "valid_dag"
        ),
    }


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--graph", type=Path, default=DEFAULT_GRAPH)
    parser.add_argument(
        "--require-dag",
        action="store_true",
        help="Fail when cycles exist; enable only after educator approval.",
    )
    args = parser.parse_args()

    try:
        graph = json.loads(args.graph.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        print(f"ERROR: cannot load Skill Graph: {exc}", file=sys.stderr)
        return 2

    report = audit_skill_graph(graph)
    print(json.dumps(report, ensure_ascii=False, indent=2))

    if report["status"] == "invalid_references":
        print("ERROR: Skill Graph contains duplicate/missing IDs or unknown prerequisites.", file=sys.stderr)
        return 2
    if report["cycles"]:
        print(
            "WARNING: prerequisite cycle(s) remain open for educator review; source graph was not changed.",
            file=sys.stderr,
        )
        return 1 if args.require_dag else 0
    print("PASS: Skill Graph prerequisite relations form a directed acyclic graph.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
