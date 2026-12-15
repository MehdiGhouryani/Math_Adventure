"""Compare P1 design evidence to the unchanged draft. No release approval."""
import csv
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
print(f"PASS stages={len(steps)} activities={len(tasks)} pages={len(pages)} "
      f"conflicts={sum(r['trace_status']=='CONFLICT' for r in links)} source_approval=pending")
