from __future__ import annotations

import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "scripts"))

from audit_pedagogical_alignment import audit_pack  # noqa: E402


class PedagogicalAlignmentAuditTests(unittest.TestCase):
    def test_flags_mixed_transfer_stage(self):
        pack = {
            "contentReleaseId": "test",
            "lessons": [{
                "lessonId": "lesson-a",
                "skillIds": ["MA-G1-ADD-001", "MA-G1-PAT-001"],
                "activities": [
                    {"activityId": "a1", "stageId": "learning_transfer",
                     "skillIds": ["MA-G1-ADD-001"], "interaction": {"type": "combine_groups"},
                     "objective": {"textFa": "دو گروه را ترکیب کن."}},
                    {"activityId": "a2", "stageId": "learning_transfer",
                     "skillIds": ["MA-G1-PAT-001"], "interaction": {"type": "continue_pattern"},
                     "objective": {"textFa": "الگو را ادامه بده."}},
                ],
                "stageMap": [{
                    "stageId": "learning_transfer",
                    "activityIds": ["a1", "a2"],
                    "skillIds": ["MA-G1-ADD-001", "MA-G1-PAT-001"],
                }],
            }],
        }
        result = audit_pack(pack)
        codes = {issue["code"] for issue in result["issues"]}
        self.assertIn("TRANSFER_STAGE_MIXES_UNRELATED_TASK_FAMILIES", codes)
        self.assertEqual(result["traceErrorCount"], 0)

    def test_flags_hands_on_stage_that_only_offers_choices(self):
        pack = {
            "lessons": [{
                "lessonId": "lesson-pattern",
                "skillIds": ["MA-G1-PAT-001"],
                "activities": [{
                    "activityId": "a1", "stageId": "hands_on",
                    "skillIds": ["MA-G1-PAT-001"],
                    "interaction": {"type": "continue_pattern"},
                    "objective": {"textFa": "الگو را ادامه بده."},
                }],
                "stageMap": [{
                    "stageId": "hands_on", "activityIds": ["a1"],
                    "skillIds": ["MA-G1-PAT-001"],
                }],
            }],
        }
        result = audit_pack(pack)
        self.assertIn(
            "HANDS_ON_STAGE_USES_SELECTION_ONLY",
            {issue["code"] for issue in result["issues"]},
        )
        self.assertEqual(result["traceErrorCount"], 0)

    def test_detects_broken_stage_skill_trace(self):
        pack = {
            "lessons": [{
                "lessonId": "lesson-b",
                "skillIds": ["MA-G1-CNT-001"],
                "activities": [{
                    "activityId": "a1", "stageId": "hands_on",
                    "skillIds": ["MA-G1-CNT-001"],
                    "interaction": {"type": "count_objects"},
                    "objective": {"textFa": "بشمار."},
                }],
                "stageMap": [{
                    "stageId": "hands_on", "activityIds": ["a1"], "skillIds": [],
                }],
            }],
        }
        result = audit_pack(pack)
        self.assertEqual(result["traceErrorCount"], 1)
        self.assertIn("STAGE_SKILL_TRACE_MISMATCH", {i["code"] for i in result["issues"]})

    def test_flags_prerequisite_cycle_without_rewriting_graph(self):
        from audit_pedagogical_alignment import audit_skill_graph

        graph = {"skills": [
            {"skillId": "MA-G1-CNT-006", "prerequisiteSkillIds": ["MA-G1-NUM-008"]},
            {"skillId": "MA-G1-NUM-008", "prerequisiteSkillIds": ["MA-G1-CNT-006"]},
        ]}
        issues = audit_skill_graph(graph)
        self.assertEqual(len(issues), 1)
        self.assertEqual(issues[0]["code"], "SKILL_PREREQUISITE_CYCLE")
        self.assertEqual(issues[0]["severity"], "high_review")


    def test_flags_evidence_stage_skill_metadata_mismatch(self):
        pack = {
            "lessons": [{
                "lessonId": "lesson-evidence",
                "skillIds": ["MA-G1-CNT-001", "MA-G1-GEO-001"],
                "activities": [{
                    "activityId": "a1", "stageId": "hands_on",
                    "skillIds": ["MA-G1-CNT-001"],
                    "interaction": {"type": "count_objects"},
                    "objective": {"textFa": "بشمار."},
                }],
                "stageMap": [
                    {"stageId": "hands_on", "activityIds": ["a1"],
                     "skillIds": ["MA-G1-CNT-001"]},
                    {"stageId": "learning_evidence", "activityIds": [],
                     "skillIds": ["MA-G1-CNT-001"]},
                ],
            }],
        }
        result = audit_pack(pack)
        mismatch = [i for i in result["issues"]
                    if i["code"] == "EVIDENCE_STAGE_SKILL_METADATA_MISMATCH"]
        self.assertEqual(len(mismatch), 1)
        self.assertEqual(mismatch[0]["severity"], "review")
        self.assertEqual(result["traceErrorCount"], 0)

    def test_clean_single_skill_transfer_has_no_alignment_flags(self):
        pack = {
            "lessons": [{
                "lessonId": "lesson-c",
                "skillIds": ["MA-G1-CNT-001"],
                "activities": [{
                    "activityId": "a1", "stageId": "learning_transfer",
                    "skillIds": ["MA-G1-CNT-001"],
                    "interaction": {"type": "count_objects"},
                    "objective": {"textFa": "پنج برگ را در چیدمان تازه بشمار."},
                }],
                "stageMap": [{
                    "stageId": "learning_transfer", "activityIds": ["a1"],
                    "skillIds": ["MA-G1-CNT-001"],
                }],
            }],
        }
        result = audit_pack(pack)
        self.assertEqual(result["issues"], [])
        self.assertEqual(result["traceErrorCount"], 0)


if __name__ == "__main__":
    unittest.main()
