"""Offline consistency check for the D13 design snapshot. Does not authorize release."""
import csv
import hashlib
import json
import re
import sys
from pathlib import Path
from collections import defaultdict

HERE = Path(__file__).resolve().parent


def check(ok, message):
    if not ok:
        raise ValueError(message)


def unique(pairs):
    out = {}
    for key, value in pairs:
        check(key not in out, f"duplicate key {key}")
        out[key] = value
    return out


def read(name):
    return json.loads((HERE / name).read_text(encoding="utf-8"), object_pairs_hook=unique)


def verify():
    reg = read("registry.json")
    items, frames, aliases = reg["assets"], reg["frames"], reg["alias"]
    meta = reg["meta"]
    targets = read("../world1-d12/targets.json")["frames"]
    check(set(frames) == set(targets) and len(frames) == 109, "D12 coverage")
    check(len({f["unit"] for f in frames.values()}) == 80, "unit coverage")
    check(not set(aliases).intersection(items), "alias collision")
    check(all(k in items for k in aliases.values()), "broken alias")
    uses, paths, kinds, referenced_alias = defaultdict(list), set(), defaultdict(list), set()
    units = {}
    for path in (HERE.parent / "world1-d11").glob("M??.md"):
        for section in path.read_text(encoding="utf-8").split("\n### ")[1:]:
            key = section.split(" · ")[0]
            rows = dict(re.findall(r"^\| (\d\d) [^|]+ \| ([^|]+) \|$", section, re.M))
            check(key not in units and len(rows) == 20, key)
            units[key] = (path.stem, rows)
    check(len(units) == 80, "D11 cards")
    for key, f in frames.items():
        t = targets[key]
        mission, b = units[t["unit"]]
        i = t["phase"] - 1
        check(f["unit"] == b["01"].split(" · ")[0] and f["mission"] == mission, key)
        check(f["phase"] == i + 1 and f["mechanic"] == t["mechanic"], key)
        check(b["07"].startswith(f["role"]) and b["08"].startswith(f["scene"]), key)
        ids = set()
        for group in meta["groups"]:
            listed = f[group]
            check(len(set(listed)) == len(listed), f"{key}/{group}")
            ids.update(listed)
        for name in ids:
            check(name in items, f"{key} unknown {name}")
            uses[name].append(key)
        q, line = re.findall(r"q(\d+) «([^»]+)»", b["05"])[i]
        prefix, voice = b["16"].split(" · ")[:2]
        raw = f"{prefix}.q{q}.v1"
        if raw in aliases:
            referenced_alias.add(raw)
        cmd = aliases.get(raw, raw)
        check(cmd == f["command"] and cmd in f["primary"], key + " command")
        check(items[cmd]["description"] == line and items[cmd]["speaker"] == voice, key)
        check(f["silent"] in f["primary"] and items[f["silent"]]["kind"] == "prompt", key)
        for slot in ("hint", "incomplete"):
            if slot in f:
                h = f[slot]
                check(h in f["assist"] and items[h]["description"] in b["14"], key + slot)
        if t["mechanic"] == "O":
            check(sum(items[x]["kind"] == "film" for x in f["optional"]) == 1, key)
            check(sum(items[x]["kind"] == "still" for x in f["fallback"]) == 3, key)
        if t["mechanic"] in "CPO":
            check(all(items[x]["kind"] != "ambient" for x in ids), key + " ambience")
        check(("board.V00.n1.v1" in ids) == (t["unit"] == "T02b"), key + " count")
    check(referenced_alias == set(aliases), "unused aliases")
    check(set(uses) == set(items), "orphan assets")
    for key, a in items.items():
        p = a["path"].casefold()
        check(p.startswith("w1/") and ".." not in p and p not in paths, key + " path")
        paths.add(p)
        check(a["description"] and a["budgetBytes"] > 0 and a["format"], key)
        check(a["source"] and a["rightsProfile"] in meta["profiles"], key)
        check(a["status"] == "blocked" and a["productionAllowed"] is False, key + " rights")
        check(a["fallback"] in meta["fallbacks"], key + " fallback")
        if "forAsset" in a:
            check(a["forAsset"] in items, key)
        refs = a.get("fallbackIds", []) + a.get("subtitleIds", [])
        if "fallbackId" in a:
            refs.append(a["fallbackId"])
        for dep in refs:
            check(dep in items and set(uses[key]) <= set(uses[dep]), key + " missing " + dep)
        if a["kind"] == "voice":
            check(items[a["fallbackId"]]["description"] == a["description"], key)
        if a["kind"] == "film":
            spans = [(items[x]["startMs"], items[x]["endMs"]) for x in a["subtitleIds"]]
            check(spans == [(0, 6000), (6000, 14000), (14000, 20000)], key)
        missions = sorted({frames[f]["mission"] for f in uses[key]})
        check(a["missions"] == missions and len(uses[key]) == a["consumers"], key + " uses")
        check(a["scope"] == (missions[0] if len(missions) == 1 else "shared"), key)
        kinds[a["kind"]].append(a["budgetBytes"])
    s = reg["stats"]
    check(s["unique"] == len(items), "count")
    check(s["budget"] == {k: dict(bytes=sum(v), count=len(v)) for k, v in kinds.items()}, "kinds")
    check(s["total"] == sum(a["budgetBytes"] for a in items.values()), "total")
    check(s["total"] == sum(m["newBytes"] for m in s["missions"]), "incremental")
    check(s["total"] == s["sharedBytes"] + sum(m["local"] for m in s["missions"]), "scope")
    seen = set()
    for m in s["missions"]:
        pool = {k for k, a in items.items() if m["m"] in a["missions"]}
        for name, ids in (("all", pool), ("newBytes", pool - seen),
                          ("local", {x for x in pool if items[x]["scope"] == m["m"]})):
            check(m[name] == sum(items[x]["budgetBytes"] for x in ids), m["m"] + name)
        seen.update(pool)
    for file, expected in (
        ("assets.csv", set(items)),
        ("voice.csv", {k for k, a in items.items() if "speaker" in a}),
    ):
        with (HERE / file).open(encoding="utf-8", newline="") as fp:
            rows = list(csv.DictReader(fp))
        check(len(rows) == len(expected) and {a["id"] for a in rows} == expected, file)
        for row in rows:
            a = items[row["id"]]
            check(row["status"] == a["status"], file)
            if file == "assets.csv":
                check(int(row["cap_bytes"]) == a["budgetBytes"] and row["path"] == a["path"], file)
            else:
                check(row["speaker"] == a["speaker"] and row["line_fa"] == a["description"], file)
                check(set(row["frames"].split()) == set(uses[row["id"]]), file)
    legacy = read("legacy.json")
    check(len(legacy["files"]) == 25 and len(legacy["tokens"]) == 4, "legacy count")
    for f in legacy["files"]:
        check(f["old"] == f["blob"] and f["release"] == "blocked", f["path"])
        if "--check-p3" in sys.argv:
            data = (HERE.parents[2] / f["path"]).read_bytes()
            check(len(data) == f["bytes"] and hashlib.sha256(data).hexdigest() == f["sha256"], f["path"])
    print(f"{len(frames)} frames, {len(items)} planned assets, {s['total']} bytes cap, 0 cleared")


if __name__ == "__main__":
    verify()
