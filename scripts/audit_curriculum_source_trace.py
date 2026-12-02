#!/usr/bin/env python3
"""Audit activity skill traces against MA-02 source sections and the curriculum map."""
from __future__ import annotations
import argparse, json, re
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
DEFAULT_MAP = ROOT / "android/app/src/main/assets/grade1_curriculum_map.v1.json"
DEFAULT_GRAPH = ROOT / "android/app/src/main/assets/grade1_skill_graph.v1.sample.json"
DEFAULT_SOURCE = ROOT / "docs/product/MA-02-Source-Coverage-Register-FA-v0.4.md"
SKILL_CODE = re.compile(r"\b([A-Z]{2,6}-\d{3})\b")
PERSIAN = "۰۱۲۳۴۵۶۷۸۹"
ARABIC = "٠١٢٣٤٥٦٧٨٩"

def ascii_digits(value: str) -> str:
    return value.translate(str.maketrans(PERSIAN + ARABIC, "0123456789" * 2))

def parse_source_register(markdown: str) -> dict[int, set[str]]:
    result = {}
    for line in markdown.splitlines():
        if not line.lstrip().startswith("|"):
            continue
        cells = [cell.strip() for cell in line.strip().strip("|").split("|")]
        if len(cells) < 5:
            continue
        number = ascii_digits(cells[0])
        if not number.isdigit():
            continue
        section = int(number)
        if 1 <= section <= 25:
            result[section] = {f"MA-G1-{m.group(1)}" for m in SKILL_CODE.finditer(cells[-1])}
    return result

def audit_curriculum_trace(pack: dict[str, Any], curriculum: dict[str, Any],
                           skill_graph: dict[str, Any], source_text: str) -> list[dict[str, str]]:
    source = parse_source_register(source_text)
    section_map = {int(s["sectionNumber"]): set(s.get("skillIds", []))
                   for s in curriculum.get("sections", [])}
    related = {str(s["skillId"]): set(s.get("relatedSections", []))
               for s in skill_graph.get("skills", [])}
    issues = []
    def add(code, section, lesson, activity, skills, detail):
        issues.append({"code":code,"severity":"high_review","section":str(section),
                       "lessonId":lesson,"activityId":activity,
                       "skills":", ".join(sorted(skills)),"detail":detail})
    for lesson in pack.get("lessons", []):
        lesson_id = str(lesson.get("lessonId","<missing-lesson>"))
        for activity in lesson.get("activities", []):
            activity_id = str(activity.get("activityId","<missing-activity>"))
            skills = set(activity.get("skillIds", []))
            for section in (activity.get("sourceTrace") or {}).get("sectionNumbers", []):
                section = int(section)
                missing_map = skills - section_map.get(section, set())
                if missing_map:
                    add("ACTIVITY_SKILL_NOT_IN_CURRICULUM_SECTION",section,lesson_id,activity_id,
                        missing_map,"Activity claims this source section, but these skills are absent from the section-level Curriculum Map.")
                missing_source = skills - source.get(section, set())
                if missing_source:
                    add("ACTIVITY_SKILL_NOT_IN_SOURCE_REGISTER_SECTION",section,lesson_id,activity_id,
                        missing_source,"Activity claims this source section, but these skills are absent from the MA-02 Source Coverage Register row.")
                missing_graph = {s for s in skills if s in related and section not in related[s]}
                if missing_graph:
                    add("ACTIVITY_SKILL_SECTION_NOT_IN_GRAPH_RELATED_SECTIONS",section,lesson_id,activity_id,
                        missing_graph,"The Skill Graph does not list this section in relatedSections.")
    return issues

def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--pack",type=Path,default=DEFAULT_PACK)
    parser.add_argument("--curriculum-map",type=Path,default=DEFAULT_MAP)
    parser.add_argument("--skill-graph",type=Path,default=DEFAULT_GRAPH)
    parser.add_argument("--source-register",type=Path,default=DEFAULT_SOURCE)
    args = parser.parse_args()
    try:
        pack=json.loads(args.pack.read_text(encoding="utf-8"))
        curriculum=json.loads(args.curriculum_map.read_text(encoding="utf-8"))
        graph=json.loads(args.skill_graph.read_text(encoding="utf-8"))
        source=args.source_register.read_text(encoding="utf-8-sig")
    except (OSError,json.JSONDecodeError) as exc:
        print(f"ERROR: cannot load trace audit inputs: {exc}")
        return 2
    issues=audit_curriculum_trace(pack,curriculum,graph,source)
    print(f"Source-section skill trace audit | sections={len(curriculum.get('sections',[]))} | issues={len(issues)}")
    for item in issues:
        print(f"[{item['severity'].upper()}] {item['code']} | section={item['section']} | "
              f"{item['lessonId']}/{item['activityId']} | {item['skills']} | {item['detail']}")
    print("NOTE: A trace discrepancy is not automatic proof that an activity is pedagogically wrong.")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
