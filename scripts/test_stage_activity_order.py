#!/usr/bin/env python3
"""Validate the authored StageMap as the single source of learner activity order."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
RUNTIME_REPOSITORY = ROOT / "android/app/src/main/java/com/mathadventure/app/data/content/PilotContentRepository.kt"
ORDERING = ROOT / "android/app/src/main/java/com/mathadventure/app/data/content/LessonActivityOrdering.kt"
APP = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/MathAdventureApp.kt"

EXPECTED_STAGES = [
    "story_context",
    "hands_on",
    "visual_representation",
    "language_symbol",
    "guided_practice",
    "learning_transfer",
    "learning_evidence",
]


def main() -> None:
    pack = json.loads(PACK.read_text(encoding="utf-8"))
    errors: list[str] = []
    total_activities = 0
    reordered_lessons: list[str] = []

    for lesson in pack["lessons"]:
        lesson_id = lesson["lessonId"]
        activities = lesson.get("activities", [])
        activity_by_id = {activity["activityId"]: activity for activity in activities}
        stage_map = lesson.get("stageMap", [])
        stage_ids = [stage["stageId"] for stage in stage_map]
        if stage_ids != EXPECTED_STAGES:
            errors.append(f"{lesson_id}: seven-stage order differs from canonical MA-02 order")

        staged_ids = [activity_id for stage in stage_map for activity_id in stage.get("activityIds", [])]
        if len(staged_ids) != len(set(staged_ids)):
            errors.append(f"{lesson_id}: duplicate activity ID in stageMap")
        if set(staged_ids) != set(activity_by_id):
            errors.append(f"{lesson_id}: stageMap must cover every activity exactly once")

        for stage in stage_map:
            for activity_id in stage.get("activityIds", []):
                activity = activity_by_id.get(activity_id)
                if activity is None:
                    continue
                if activity.get("stageId") != stage["stageId"]:
                    errors.append(
                        f"{lesson_id}/{activity_id}: activity stageId {activity.get('stageId')} "
                        f"does not match stageMap {stage['stageId']}"
                    )

        raw_ids = [activity["activityId"] for activity in activities]
        if raw_ids != staged_ids:
            reordered_lessons.append(lesson_id)
        total_activities += len(activities)

    repository_source = RUNTIME_REPOSITORY.read_text(encoding="utf-8")
    ordering_source = ORDERING.read_text(encoding="utf-8")
    app_source = APP.read_text(encoding="utf-8")
    if "LessonActivityOrdering.order(lessonContent, sourceLessonActivities)" not in repository_source:
        errors.append("PilotContentRepository does not apply canonical stage ordering")
    if "stageOrderedActivityIds" not in repository_source:
        errors.append("PilotContentRepository does not derive lesson activity IDs from stageMap")
    if "stage map is the canonical curriculum order" not in ordering_source:
        errors.append("LessonActivityOrdering lacks the canonical-order contract")
    if "EarlyStageScene(" in app_source:
        errors.append("Full lesson scene is still injected into the activity surface")

    if errors:
        for error in errors:
            print(f"FAIL: {error}")
        raise SystemExit(1)

    print(
        f"PASS: {len(pack['lessons'])} lessons / {total_activities} activities; "
        f"stageMap covers every activity once and controls runtime order. "
        f"{len(reordered_lessons)} source lesson arrays required correction: "
        f"{', '.join(reordered_lessons)}"
    )


if __name__ == "__main__":
    main()
