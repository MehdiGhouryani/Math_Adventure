#!/usr/bin/env python3
"""Guard the canonical World 1 activity prefix when the Grade 1 pack expands."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PACK_PATH = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"

EXPECTED_WORLD1_ACTIVITY_IDS = [
    "g1-counting-001-a1",
    "g1-counting-001-a2",
    "g1-counting-001-a4",
    "g1-counting-001-a3",
    "g1-counting-001-a5",
    "g1-pattern-001-a2",
    "g1-pattern-001-a3",
    "g1-pattern-001-a4",
    "g1-pattern-001-a5",
    "g1-pattern-001-a1",
    "g1-compare-sets-001-a1",
    "g1-data-grid-002-a1",
    "g1-compare-sets-001-a2",
    "g1-compare-sets-001-a3",
    "g1-compare-sets-001-a4",
    "g1-number-neighbor-001-a3",
    "g1-number-neighbor-001-a4",
    "g1-number-neighbor-001-a1",
    "g1-number-neighbor-001-a5",
    "g1-number-neighbor-001-a2",
    "g1-number-build-001-a2",
    "g1-number-build-001-a4",
    "g1-number-build-001-a5",
    "g1-number-build-001-a1",
    "g1-number-build-001-a3",
    "g1-number-build-001-a6",
    "g1-number-build-001-a7",
    "g1-shapes-data-001-a3",
    "g1-shapes-data-001-a1",
    "g1-shapes-data-001-a2",
    "g1-shapes-data-001-a4",
    "g1-shapes-data-001-a6",
    "g1-shapes-data-001-a5",
    "g1-combine-remove-001-a3",
    "g1-combine-remove-001-a6",
    "g1-combine-remove-001-a8",
    "g1-combine-groups-001-a1",
    "g1-remove-objects-001-a1",
    "g1-combine-remove-001-a4",
    "g1-combine-remove-001-a5",
    "g1-combine-remove-001-a7",
]

EXPECTED_STAGE_IDS = [
    "story_context",
    "hands_on",
    "visual_representation",
    "language_symbol",
    "guided_practice",
    "learning_transfer",
    "learning_evidence",
]


def canonical_activity_ids(lesson: dict) -> list[str]:
    return [
        activity_id
        for stage in lesson.get("stageMap", [])
        for activity_id in stage.get("activityIds", [])
    ]


def main() -> None:
    pack = json.loads(PACK_PATH.read_text(encoding="utf-8"))
    lessons = pack.get("lessons", [])

    world1_lessons = []
    for lesson in lessons:
        sections = lesson.get("sectionNumbers", lesson.get("relatedSections", []))
        if sections and all(1 <= section <= 5 for section in sections):
            world1_lessons.append(lesson)

    if len(world1_lessons) != 7:
        raise SystemExit(
            f"FAIL: World 1 must retain seven lessons; found {len(world1_lessons)}"
        )

    world1_stage_count = 0
    world1_ids: list[str] = []
    all_ids: list[str] = []

    for lesson in lessons:
        stages = lesson.get("stageMap", [])
        stage_ids = [stage.get("stageId") for stage in stages]
        if stage_ids != EXPECTED_STAGE_IDS:
            raise SystemExit(
                f"FAIL: {lesson.get('lessonId')} has non-canonical seven-stage order"
            )
        all_ids.extend(canonical_activity_ids(lesson))

    for lesson in world1_lessons:
        world1_stage_count += len(lesson.get("stageMap", []))
        world1_ids.extend(canonical_activity_ids(lesson))

    if world1_stage_count != 49:
        raise SystemExit(
            f"FAIL: World 1 must retain 49 Stage positions; found {world1_stage_count}"
        )
    if world1_ids != EXPECTED_WORLD1_ACTIVITY_IDS:
        raise SystemExit(
            "FAIL: World 1 canonical Activity IDs/order changed from v0.37 baseline"
        )
    if all_ids[: len(EXPECTED_WORLD1_ACTIVITY_IDS)] != EXPECTED_WORLD1_ACTIVITY_IDS:
        raise SystemExit(
            "FAIL: the aggregate Grade 1 pack must keep all 41 World 1 activities as its prefix"
        )
    if len(all_ids) != len(set(all_ids)):
        raise SystemExit("FAIL: Activity IDs must remain globally unique across all worlds")

    print(
        "PASS: World 1 remains 7 lessons / 49 Stage positions / 41 canonical Activities; "
        f"aggregate pack contains {len(all_ids)} unique Activity IDs with the v0.37 sequence unchanged as prefix."
    )


if __name__ == "__main__":
    main()
