"""Compare P1 design evidence to the unchanged draft. No release approval."""
import csv
from graphlib import TopologicalSorter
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
gaps = [r for r in mapped if r["trace_status"] == "UNVERIFIED"]
require({(r["book_section"], r["skill_id"][6:]) for r in gaps} == {
    ("1", "CNT-003"), ("5", "NUM-003"), ("15", "NUM-007"), ("19", "ADD-004"),
    ("20", "CMP-002"), ("22", "MEA-004"), ("24", "PRO-006")}, "gap inventory")
for row in tasks + steps + [r for r in links if r["scope"] != "page"]:
    require(row["release_guard"] == "HUMAN_REVIEW_BEFORE_RELEASE", "unguarded draft")
for row in tasks + steps + gaps:
    require(row["acceptance"].strip() and row["final_severity"] and row["final_decision"],
            "missing verdict")
for row in tasks + gaps:
    require(row["ai_teacher"].strip() and row["ai_critic"].strip(), "missing review")
for row in gaps:
    require(row["final_decision"] == "DEFER" and row["final_severity"] == "Blocker"
            and all(1 <= int(p) <= len(pages) for p in row["review_pages"].split(",")),
            row["skill_id"])
conflicts = [t for t in tasks if t["source_review"] == "CONFLICT"]
require(len(conflicts) == 13 and all(t["final_severity"] == "Blocker" and
        t["final_decision"] in {"DEFER", "REDESIGN", "SPLIT"} for t in conflicts), "conflicts")
require(sum(r["trace_status"] == "CONFLICT" for r in links) == 19, "conflicting links")

deps = {s["skillId"]: set(s["prerequisiteSkillIds"]) for s in graph["skills"]}
require(len(deps) == 52 and all(v <= deps.keys() for v in deps.values()), "graph references")
first = {k: min(int(n) for n, skill in pairs if skill == k) for k in deps}
late = {(k, p) for k in deps for p in deps[k] if first[k] < first[p]}
count, teen = "MA-G1-CNT-006", "MA-G1-NUM-008"
require(teen in deps[count] and count in deps[teen], "revisit PA-07 baseline")
deps["grouping"] = {"MA-G1-CNT-004", "MA-G1-NUM-006"}
deps[teen] = (deps[teen] - {count}) | {"grouping"}
order = list(TopologicalSorter(deps).static_order())
require(len(order) == 53 and order.index("grouping") < order.index(teen) < order.index(count),
        "PA-07 projection")
print(f"PASS lessons=7 stages={len(steps)} activities={len(tasks)} pages={len(pages)} "
      f"pairs={len(pairs)} deferred_links={len(gaps)} activity_conflicts={len(conflicts)} "
      f"late_edges={len(late)} runtime_cycle=present projected_dag={len(order)} approval=pending")
