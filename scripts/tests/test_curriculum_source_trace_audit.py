from __future__ import annotations
import sys, unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(ROOT/"scripts"))
from audit_curriculum_source_trace import audit_curriculum_trace, parse_source_register

class CurriculumSourceTraceAuditTests(unittest.TestCase):
    def test_persian_section_numbers(self):
        parsed=parse_source_register("| ۰۳ | ۱۵ تا ۲۱ | عنوان | توضیح | CNT-001, GEO-002 |")
        self.assertEqual(parsed[3],{"MA-G1-CNT-001","MA-G1-GEO-002"})
    def test_detects_cross_file_trace_discrepancies(self):
        pack={"lessons":[{"lessonId":"l","activities":[{"activityId":"a",
            "skillIds":["MA-G1-GEO-003"],"sourceTrace":{"sectionNumbers":[3]}}]}]}
        curriculum={"sections":[{"sectionNumber":3,"skillIds":["MA-G1-CNT-001"]}]}
        graph={"skills":[{"skillId":"MA-G1-GEO-003","relatedSections":[4]}]}
        source="| ۰۳ | ۱۵ تا ۲۱ | عنوان | توضیح | CNT-001 |"
        codes={x["code"] for x in audit_curriculum_trace(pack,curriculum,graph,source)}
        self.assertIn("ACTIVITY_SKILL_NOT_IN_CURRICULUM_SECTION",codes)
        self.assertIn("ACTIVITY_SKILL_NOT_IN_SOURCE_REGISTER_SECTION",codes)
        self.assertIn("ACTIVITY_SKILL_SECTION_NOT_IN_GRAPH_RELATED_SECTIONS",codes)
    def test_consistent_trace_is_clean(self):
        pack={"lessons":[{"lessonId":"l","activities":[{"activityId":"a",
            "skillIds":["MA-G1-CNT-001"],"sourceTrace":{"sectionNumbers":[3]}}]}]}
        curriculum={"sections":[{"sectionNumber":3,"skillIds":["MA-G1-CNT-001"]}]}
        graph={"skills":[{"skillId":"MA-G1-CNT-001","relatedSections":[3]}]}
        source="| ۰۳ | ۱۵ تا ۲۱ | عنوان | توضیح | CNT-001 |"
        self.assertEqual(audit_curriculum_trace(pack,curriculum,graph,source),[])
if __name__=="__main__": unittest.main()
