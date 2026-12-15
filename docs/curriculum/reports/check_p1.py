"""Compare P1 design evidence to the unchanged draft. No release approval."""
import csv
import re
import json
from pathlib import Path

reports = Path(__file__).resolve().parent
assets = reports.parents[2] / "android/app/src/main/assets"


def rows(path):
    with path.open(encoding="utf-8", newline="") as source:
        return list(csv.DictReader(source))


def require(condition, label):
    if not condition:
        raise ValueError(label)


pack = json.loads((assets / "pilot_pack_01.sample.json").read_text())
graph = json.loads((assets / "grade1_skill_graph.v1.sample.json").read_text())
steps = rows(reports / "P1_STAGE_AUDIT_V0.1.csv")
tasks = rows(reports / "P1_ACTIVITY_AUDIT_V0.1.csv")
links = rows(reports.parent / "production/data/P1_SOURCE_SEQUENCE_MAP_V0.1.csv")
require((len(pack["lessons"]), len(steps), len(tasks)) == (7, 49, 41), "snapshot size")
require(len({row["activity"] for row in tasks}) == len(tasks), "duplicate activity")
for lesson in pack["lessons"]:
    name = lesson["lessonId"]
    stages = [s for s in steps if s["lesson"] == name]
    actual = [t for t in tasks if t["lesson"] == name]
    expected = {a["activityId"]: a for a in lesson["activities"]}
    ordered = []
    for stage, row in zip(lesson["stageMap"], stages, strict=True):
        require(stage["stageId"] == row["stage"], name)
        require(",".join(stage["activityIds"]) == row["activities"], name)
        require(stage["childPromptFa"] == row["cue"] and row["risk_and_action"], name)
        ordered.extend(stage["activityIds"])
    require(ordered == [t["activity"] for t in actual] and set(ordered) == set(expected), name)
    for i, task in enumerate(actual, 1):
        aid = task["activity"]
        source = expected[aid]
        require(int(task["order"]) == i and task["stage"] == source["stageId"], aid)
        require(task["skills"].split(",") == source["skillIds"], aid)
        require(task["instruction"] == source["instruction"]["textFa"], aid)
        require(json.loads(task["promptData"]) == source["interaction"]["promptData"], aid)
        for field, key in [("key", "answerKey"), ("assets", "assets"), ("hints", "hints"),
                           ("feedback", "feedback"), ("evidence", "evidence")]:
            require(json.loads(task[field]) == source[key], aid + "/" + field)
        traced = {(r["skill_id"], r["printed_page"]) for r in links if r["activity_id"] == aid}
        require(traced == {(k, p) for k in source["skillIds"]
                           for p in task["candidate_pages"].split(";")}, aid)
pages = [row for row in links if row["scope"] == "page"]
require([int(r["printed_page"]) for r in pages] == list(range(1, 176)), "page gaps")
require(all(int(r["pdf_page"]) == int(r["printed_page"]) + 7 for r in links), "offset")
require({int(r["book_section"]) for r in pages} == set(range(1, 26)), "section gaps")
require({r["skill_id"] for r in links if r["scope"] == "section_skill"}
        == {s["skillId"] for s in graph["skills"]}, "skill coverage")
guide = reports.parents[1] / "product/references/C105_PAGE_GUIDE_FA.md"
index = re.findall(r"^\|(\d+)\|(\d+)\|([^|]+)\|$", guide.read_text(), re.M)
require(len(index) == len(pages), "guide length")
for row, (printed, physical, task) in zip(pages, index, strict=True):
    require(int(printed) == int(row["printed_page"]) and int(physical) == int(printed) + 7,
            "guide page " + printed)
    require(row["source_activity"] == task and row["trace_status"] == "VERIFIED", printed)
    require(task.startswith("لوحهٔ") == (int(printed) % 7 == 1), "context " + printed)
catalog = json.loads((assets / "grade1_curriculum_map.v1.json").read_text())
pairs = {(str(s["sectionNumber"]), k) for s in catalog["sections"] for k in s["skillIds"]}
mapped = [r for r in links if r["scope"] == "section_skill"]
require(len(mapped) == len(pairs) and {(r["book_section"], r["skill_id"]) for r in mapped}
        == pairs, "section skill pairs")
for row in links:
    n = int(row["printed_page"])
    require((n - 1) // 7 + 1 == int(row["book_section"]), "section mismatch")
    if row["scope"] != "page":
        require(row["trace_status"] != "VERIFIED", "page evidence is not approval")
    if row["trace_status"] != "UNVERIFIED":
        require(row["source_activity"] == pages[n - 1]["source_activity"], "task mismatch")
        require((row["scope"] == "page" or n % 7 != 1 or row["trace_status"] == "CONFLICT"), "context as evidence")
    if row["scope"] == "section_skill" and row["trace_status"] == "PARTIAL":
        refs = [int(v) for v in row["note"].split(": ")[-1].split(",")]
        require(refs[0] == n and all((j-1)//7 == (n-1)//7 and j % 7 != 1 for j in refs),
                "invalid supporting reference")
for symbol, start in [("۵", 59), ("=", 73), ("<", 80), (">", 82), ("+", 86), ("−", 93)]:
    require(all((symbol in row["allowed_symbols"].split()) == (i >= start)
                for i, row in enumerate(pages, 1)), "symbol " + symbol)
require(all(t["source_reason"] and t["source_review"] in {"PARTIAL", "CONFLICT"}
            for t in tasks), "activity review")
print(f"PASS stages={len(steps)} activities={len(tasks)} pages={len(pages)} "
      f"pairs={len(pairs)} unresolved={sum(r['trace_status']=='UNVERIFIED' for r in mapped)} "
      f"activity_conflicts={sum(t['source_review']=='CONFLICT' for t in tasks)} approval=pending")
