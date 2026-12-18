#!/usr/bin/env python3
"""Verify World 1 design inventory against canonical legacy data."""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "android/app/src/main/assets"
DESIGN = ROOT / "docs/design"


def require(condition, message):
    if not condition:
        raise SystemExit(f"FAIL: [world1-design] {message}")


def main():
    pack = json.loads((ASSETS / "pilot_pack_01.sample.json").read_text(encoding="utf-8"))
    curriculum = json.loads((ASSETS / "grade1_curriculum_map.v1.json").read_text(encoding="utf-8"))
    inventory = (DESIGN / "WORLD1_ACTIVITY_BASELINE_FA.md").read_text(encoding="utf-8")
    standard = (DESIGN / "WORLD1_DESIGN_STANDARD_FA.md").read_text(encoding="utf-8")
    sections = [s for s in curriculum["sections"] if s["worldId"] == "world-1"]
    require([s["sectionNumber"] for s in sections] == [1, 2, 3, 4, 5], "book-section scope")
    lessons = pack["lessons"]
    require(len(lessons) == 7, "lesson count")
    blocks = re.split(r"^## (g1-[^ ]+) — .+$", inventory, flags=re.M)
    require(blocks[1::2] == [l["lessonId"] for l in lessons], "lesson IDs/order")
    total_stages = 0
    all_ids = []
    for lesson, block in zip(lessons, blocks[2::2]):
        stages = lesson["stageMap"]
        require(len(stages) == 7, f"{lesson['lessonId']} stage count")
        total_stages += len(stages)
        stage_rows = re.findall(r"^\| ([a-z_]+) \| .*? \| (.*?) \|$", block, re.M)
        require([key for key, _ in stage_rows] == [s["stageId"] for s in stages], f"{lesson['lessonId']} stage order")
        mapped = []
        for stage, (_, ids) in zip(stages, stage_rows):
            actual = re.findall(r"`([^`]+)`", ids)
            require(actual == stage["activityIds"], f"{lesson['lessonId']}/{stage['stageId']} activity order")
            mapped.extend(actual)
        rows = re.findall(r"^\| `([^`]+)` \| ([^|]+?) \|", block, re.M)
        require([i for i, _ in rows] == mapped, f"{lesson['lessonId']} inventory IDs")
        source = {a["activityId"]: a for a in lesson["activities"]}
        require(len(source) == len(lesson["activities"]) == len(mapped) and set(source) == set(mapped), f"{lesson['lessonId']} coverage")
        require(all(source[i]["interaction"]["type"] == kind.strip() for i, kind in rows), f"{lesson['lessonId']} renderer type")
        all_ids.extend(mapped)
    require(total_stages == 49 and len(all_ids) == len(set(all_ids)) == 41, "stage/activity totals")
    require(re.findall(r"^\| (\d{2}) \|", standard, re.M) == [f"{i:02}" for i in range(1, 21)], "20-part spec")
    require(re.findall(r"^\| (D\d{2}) \|", standard, re.M) == [f"D{i:02}" for i in range(1, 16)], "D01-D15 gates")
    print("PASS: [world1-design] 5 sections, 7 lessons, 49 stages, 41 unique activities, 20 spec groups, 15 gates")


if __name__ == "__main__":
    main()
