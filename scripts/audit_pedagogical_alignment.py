#!/usr/bin/env python3
"""Diagnostic alignment audit for the Grade 1 World 1 pilot pack.

This is a review aid, not an automatic pedagogical approval. It reports
cross-domain lessons and mixed transfer stages while enforcing only trace
integrity when --strict-trace is requested.
"""
from __future__ import annotations

import argparse
import json
import re
from collections import Counter
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
SKILL_RE = re.compile(r"^MA-G1-([A-Z]+)-\d{3}$")
NON_CONTENT_DOMAINS = {"TOOL"}


def skill_domain(skill_id: str) -> str | None:
    match = SKILL_RE.fullmatch(skill_id)
    return match.group(1) if match else None


def activity_objective(activity: dict[str, Any]) -> str:
    objective = activity.get("objective")
    if isinstance(objective, dict):
        return str(objective.get("textFa") or objective.get("descriptionFa") or "")
    if isinstance(objective, str):
        return objective
    return str(activity.get("objectiveFa") or "")


def audit_pack(pack: dict[str, Any]) -> dict[str, Any]:
    issues: list[dict[str, str]] = []
    lessons = pack.get("lessons", [])
    total_stages = sum(len(lesson.get("stageMap", [])) for lesson in lessons)
    total_activities = sum(len(lesson.get("activities", [])) for lesson in lessons)
    global_activity_ids: set[str] = set()
    trace_errors = 0

    def add(code: str, severity: str, lesson_id: str, location: str, detail: str, trace: bool = False) -> None:
        nonlocal trace_errors
        issues.append({
            "code": code,
            "severity": severity,
            "lessonId": lesson_id,
            "location": location,
            "detail": detail,
        })
        if trace:
            trace_errors += 1

    # StageMap order, not the raw activities array, defines the canonical learning path.
    # Skills seen before a transfer activity are prior evidence; transfer must not be the
    # first appearance of a skill in the active pack.
    previously_seen_skills: set[str] = set()

    for lesson in lessons:
        lesson_id = str(lesson.get("lessonId", "<missing-lesson-id>"))
        lesson_skill_ids = set(lesson.get("skillIds", []))
        activities = lesson.get("activities", [])
        by_id: dict[str, dict[str, Any]] = {}

        for activity in activities:
            activity_id = str(activity.get("activityId", "<missing-activity-id>"))
            if activity_id in by_id or activity_id in global_activity_ids:
                add("DUPLICATE_ACTIVITY_ID", "error", lesson_id, activity_id,
                    "Activity ID must be globally unique.", trace=True)
            by_id[activity_id] = activity
            global_activity_ids.add(activity_id)

            unknown = set(activity.get("skillIds", [])) - lesson_skill_ids
            if unknown:
                add("ACTIVITY_SKILL_NOT_DECLARED_BY_LESSON", "error", lesson_id, activity_id,
                    "Undeclared skill(s): " + ", ".join(sorted(unknown)), trace=True)

        activity_skill_union = {
            skill for activity in activities for skill in activity.get("skillIds", [])
        }
        unsupported_lesson_skills = lesson_skill_ids - activity_skill_union
        if unsupported_lesson_skills:
            add(
                "LESSON_SKILL_WITHOUT_ACTIVITY_EVIDENCE",
                "review",
                lesson_id,
                "lesson",
                "Declared lesson skill(s) have no linked Activity evidence: "
                + ", ".join(sorted(unsupported_lesson_skills)),
            )

        stage_refs: Counter[str] = Counter()
        for stage in lesson.get("stageMap", []):
            stage_id = str(stage.get("stageId", "<missing-stage-id>"))
            ids = list(stage.get("activityIds", []))
            stage_activities: list[dict[str, Any]] = []

            for activity_id in ids:
                stage_refs[activity_id] += 1
                activity = by_id.get(activity_id)
                if activity is None:
                    add("STAGE_REFERENCES_UNKNOWN_ACTIVITY", "error", lesson_id, stage_id,
                        f"Unknown activity ID: {activity_id}", trace=True)
                    continue
                stage_activities.append(activity)

                declared = set(stage.get("skillIds", []))
                activity_skills = set(activity.get("skillIds", []))
                missing = activity_skills - declared
                if missing:
                    add("STAGE_SKILL_TRACE_MISMATCH", "error", lesson_id, f"{stage_id}/{activity_id}",
                        "Stage omits activity skill(s): " + ", ".join(sorted(missing)), trace=True)

                activity_stage = activity.get("stageId")
                if activity_stage and activity_stage != stage_id:
                    add("ACTIVITY_STAGE_ID_MISMATCH", "error", lesson_id, activity_id,
                        f"Activity says {activity_stage}, but Stage Map places it in {stage_id}.", trace=True)

            if stage_id != "learning_evidence":
                stage_skill_ids = set(stage.get("skillIds", []))
                activity_skill_ids = {
                    skill for activity in stage_activities
                    for skill in activity.get("skillIds", [])
                }
                unsupported_stage_skills = stage_skill_ids - activity_skill_ids
                if unsupported_stage_skills:
                    add(
                        "STAGE_SKILL_NOT_EVIDENCED_BY_ACTIVITIES",
                        "review",
                        lesson_id,
                        stage_id,
                        "Stage declares skill(s) not measured by its linked activities: "
                        + ", ".join(sorted(unsupported_stage_skills)),
                    )

            if stage_id == "learning_transfer" and stage_activities:
                transfer_skills = {
                    skill for activity in stage_activities
                    for skill in activity.get("skillIds", [])
                }
                unprepared_skills = transfer_skills - previously_seen_skills
                if unprepared_skills:
                    add(
                        "TRANSFER_SKILL_NOT_INTRODUCED_BEFORE_TRANSFER",
                        "high_review",
                        lesson_id,
                        stage_id,
                        "Skill(s) first appear in the canonical learning path at the transfer stage: "
                        + ", ".join(sorted(unprepared_skills))
                        + ". Add explicit instruction/guided practice earlier, or classify the task "
                        "as review/diagnostic rather than transfer.",
                    )

            if not stage_activities:
                continue

            interaction_types = {
                str((a.get("interaction") or {}).get("type", "unknown"))
                for a in stage_activities
            }
            objectives = {activity_objective(a).strip() for a in stage_activities}
            objectives.discard("")
            activity_skills = {
                skill for activity in stage_activities for skill in activity.get("skillIds", [])
            }
            academic_domains = {
                domain for skill in activity_skills
                if (domain := skill_domain(skill)) and domain not in NON_CONTENT_DOMAINS
            }

            if stage_id == "hands_on" and interaction_types.intersection({"story_choice", "continue_pattern"}):
                add(
                    "HANDS_ON_STAGE_USES_SELECTION_ONLY",
                    "high_review",
                    lesson_id,
                    stage_id,
                    f"interaction types={','.join(sorted(interaction_types))}. The linked renderer presents choices rather than moving, grouping, building, or arranging manipulatives; confirm a real manipulative experience exists before calling this hands-on.",
                )

            if stage_id == "learning_transfer" and (len(interaction_types) > 1 or len(academic_domains) > 1):
                add(
                    "TRANSFER_STAGE_MIXES_UNRELATED_TASK_FAMILIES",
                    "high_review",
                    lesson_id,
                    stage_id,
                    f"{len(stage_activities)} activities; interaction types={','.join(sorted(interaction_types))}; "
                    f"content domains={','.join(sorted(academic_domains))}. Confirm every task transfers "
                    "the lesson's declared target skill rather than introducing a separate skill.",
                )
            elif len(objectives) > 1:
                add(
                    "STAGE_HAS_MULTIPLE_ACTIVITY_OBJECTIVES",
                    "review",
                    lesson_id,
                    stage_id,
                    f"{len(objectives)} distinct activity objectives across "
                    f"{len(interaction_types)} interaction type(s). Confirm the Stage objective explains "
                    "the shared instructional purpose.",
                )

            # Count this stage as prior evidence only after checking its own transfer tasks.
            previously_seen_skills.update(
                skill for activity in stage_activities for skill in activity.get("skillIds", [])
            )

        for activity_id in by_id:
            count = stage_refs[activity_id]
            if count != 1:
                add("ACTIVITY_STAGE_REFERENCE_COUNT", "error", lesson_id, activity_id,
                    f"Expected exactly one Stage Map reference; found {count}.", trace=True)

        evidence_stage = next(
            (stage for stage in lesson.get("stageMap", []) if stage.get("stageId") == "learning_evidence"),
            None,
        )
        if evidence_stage is not None:
            evidence_skills = set(evidence_stage.get("skillIds", []))
            if evidence_skills != lesson_skill_ids:
                add(
                    "EVIDENCE_STAGE_SKILL_METADATA_MISMATCH",
                    "review",
                    lesson_id,
                    "learning_evidence",
                    f"Evidence Stage lists {len(evidence_skills)} skill(s), while the lesson declares "
                    f"{len(lesson_skill_ids)}. Confirm metadata stays aligned; current Android summary "
                    "renders evidence from lesson.skillIds, not this Stage field.",
                )

        domains = {
            domain for skill in lesson_skill_ids
            if (domain := skill_domain(skill)) and domain not in NON_CONTENT_DOMAINS
        }
        if len(lesson_skill_ids) >= 6 or len(domains) >= 3:
            add(
                "LESSON_SKILL_SPREAD_REQUIRES_REVIEW",
                "high_review",
                lesson_id,
                "lesson",
                f"{len(lesson_skill_ids)} skill IDs across {len(domains)} mathematical domains "
                f"({', '.join(sorted(domains))}). Confirm one clear primary objective and an explicit "
                "instructional relationship for every secondary skill.",
            )
        elif len(domains) >= 2:
            add(
                "LESSON_CROSS_DOMAIN_SKILLS_REQUIRE_REVIEW",
                "high_review",
                lesson_id,
                "lesson",
                f"{len(lesson_skill_ids)} skill IDs span {len(domains)} mathematical domains "
                f"({', '.join(sorted(domains))}). Confirm the primary objective explains why every "
                "secondary-domain activity belongs in this lesson and is not mistaken for evidence "
                "of the primary skill.",
            )

    counts = Counter(issue["severity"] for issue in issues)
    return {
        "contentReleaseId": pack.get("contentReleaseId", ""),
        "lessonCount": len(lessons),
        "stageCount": total_stages,
        "activityCount": total_activities,
        "issueCount": len(issues),
        "traceErrorCount": trace_errors,
        "severityCounts": dict(counts),
        "issues": issues,
    }


def audit_skill_graph(graph: dict[str, Any]) -> list[dict[str, str]]:
    """Return non-blocking review flags for prerequisite cycles in a draft skill graph."""
    skills = graph.get("skills", [])
    by_id = {str(skill.get("skillId", "")): skill for skill in skills}
    state: dict[str, int] = {}
    stack: list[str] = []
    seen_cycles: set[tuple[str, ...]] = set()
    issues: list[dict[str, str]] = []

    def visit(skill_id: str) -> None:
        current = state.get(skill_id, 0)
        if current == 2:
            return
        if current == 1:
            start = stack.index(skill_id) if skill_id in stack else 0
            cycle_path = stack[start:] + [skill_id]
            fingerprint = tuple(sorted(set(cycle_path[:-1])))
            if fingerprint not in seen_cycles:
                seen_cycles.add(fingerprint)
                issues.append({
                    "code": "SKILL_PREREQUISITE_CYCLE",
                    "severity": "high_review",
                    "lessonId": "<skill-graph>",
                    "location": " -> ".join(cycle_path),
                    "detail": (
                        "Prerequisite cycle makes the affected target plan unusable. "
                        "Do not auto-delete source relationships; resolve with a curriculum specialist."
                    ),
                })
            return

        state[skill_id] = 1
        stack.append(skill_id)
        for prerequisite in by_id.get(skill_id, {}).get("prerequisiteSkillIds", []):
            if prerequisite in by_id:
                visit(prerequisite)
        stack.pop()
        state[skill_id] = 2

    for skill_id in sorted(by_id):
        visit(skill_id)
    return issues


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--pack", type=Path, default=DEFAULT_PACK, help="Pilot Pack JSON path")
    parser.add_argument("--skill-graph", type=Path,
                        default=ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json",
                        help="Skill Graph JSON path")
    parser.add_argument("--strict-trace", action="store_true",
                        help="Exit non-zero for broken activity/skill/Stage references")
    args = parser.parse_args()

    try:
        pack = json.loads(args.pack.read_text(encoding="utf-8"))
        graph = json.loads(args.skill_graph.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        print(f"ERROR: cannot load Pilot Pack or Skill Graph: {exc}")
        return 2

    result = audit_pack(pack)
    graph_issues = audit_skill_graph(graph)
    result["issues"].extend(graph_issues)
    result["issueCount"] += len(graph_issues)
    result["severityCounts"]["high_review"] = result["severityCounts"].get("high_review", 0) + len(graph_issues)
    result["skillGraphCycleCount"] = len(graph_issues)
    print(
        "World 1 pedagogical alignment diagnostic | "
        f"release={result['contentReleaseId']} | lessons={result['lessonCount']} | "
        f"stages={result['stageCount']} | activities={result['activityCount']}"
    )
    print(
        f"Findings: {result['issueCount']} | "
        f"trace errors={result['traceErrorCount']} | "
        f"graph cycles={result['skillGraphCycleCount']} | "
        f"review={result['severityCounts'].get('review', 0)} | "
        f"high-review={result['severityCounts'].get('high_review', 0)}"
    )
    for issue in result["issues"]:
        print(
            f"[{issue['severity'].upper()}] {issue['code']} | "
            f"{issue['lessonId']} | {issue['location']} | {issue['detail']}"
        )
    print("NOTE: Findings are diagnostic flags; they do not automatically prove an educational defect.")
    return 1 if args.strict_trace and result["traceErrorCount"] else 0


if __name__ == "__main__":
    raise SystemExit(main())
