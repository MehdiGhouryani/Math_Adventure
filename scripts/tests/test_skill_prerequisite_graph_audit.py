from __future__ import annotations

import copy
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "scripts"))

from audit_skill_prerequisite_graph import audit_skill_graph


class SkillPrerequisiteGraphAuditTests(unittest.TestCase):
    def test_reports_cycle_and_preserves_input(self):
        graph = {
            "graphId": "fixture-cycle",
            "skills": [
                {"skillId": "A", "prerequisiteSkillIds": ["B"]},
                {"skillId": "B", "prerequisiteSkillIds": ["A"]},
            ],
        }
        original = copy.deepcopy(graph)

        report = audit_skill_graph(graph)

        self.assertEqual(graph, original)
        self.assertEqual(report["status"], "review_required")
        self.assertFalse(report["isAcyclic"])
        self.assertEqual(len(report["cycles"]), 1)
        self.assertEqual(set(report["cycles"][0]["skillPath"][:-1]), {"A", "B"})
        self.assertEqual(len(report["cycles"][0]["requires"]), 2)

    def test_accepts_acyclic_graph(self):
        graph = {
            "skills": [
                {"skillId": "A", "prerequisiteSkillIds": []},
                {"skillId": "B", "prerequisiteSkillIds": ["A"]},
                {"skillId": "C", "prerequisiteSkillIds": ["A", "B"]},
            ]
        }

        report = audit_skill_graph(graph)

        self.assertEqual(report["status"], "valid_dag")
        self.assertTrue(report["isAcyclic"])
        self.assertEqual(report["cycles"], [])

    def test_reports_unknown_prerequisite_as_structural_error(self):
        graph = {
            "skills": [
                {"skillId": "A", "prerequisiteSkillIds": ["MISSING"]},
            ]
        }

        report = audit_skill_graph(graph)

        self.assertEqual(report["status"], "invalid_references")
        self.assertEqual(
            report["unknownPrerequisites"],
            [{"skillId": "A", "prerequisiteSkillId": "MISSING"}],
        )

    def test_reports_duplicate_skill_ids(self):
        graph = {
            "skills": [
                {"skillId": "A", "prerequisiteSkillIds": []},
                {"skillId": "A", "prerequisiteSkillIds": []},
            ]
        }

        report = audit_skill_graph(graph)

        self.assertEqual(report["duplicateSkillIds"], ["A"])
        self.assertEqual(report["status"], "invalid_references")


if __name__ == "__main__":
    unittest.main()
