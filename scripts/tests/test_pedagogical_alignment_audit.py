from __future__ import annotations

import json
import sys
import unittest
from pathlib import Path

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "scripts"))

from audit_pedagogical_alignment import audit_pack  # noqa: E402
from validate_lesson_stage_maps import (  # noqa: E402
    build_activity_catalog,
    validate_interaction_sequences,
    validate_skill_grouping,
)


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

    def test_flags_lesson_skill_without_linked_activity_evidence(self):
        pack = {
            "lessons": [{
                "lessonId": "lesson-orphan",
                "skillIds": ["MA-G1-CNT-001", "MA-G1-CNT-002"],
                "activities": [{
                    "activityId": "a1", "stageId": "hands_on",
                    "skillIds": ["MA-G1-CNT-001"],
                    "interaction": {"type": "count_objects"},
                    "objective": {"textFa": "هر مهره را یک‌بار بشمار."},
                }],
                "stageMap": [
                    {"stageId": "hands_on", "activityIds": ["a1"],
                     "skillIds": ["MA-G1-CNT-001"]},
                    {"stageId": "learning_evidence", "activityIds": [],
                     "skillIds": ["MA-G1-CNT-001", "MA-G1-CNT-002"]},
                ],
            }],
        }
        result = audit_pack(pack)
        finding = next(
            issue for issue in result["issues"]
            if issue["code"] == "LESSON_SKILL_WITHOUT_ACTIVITY_EVIDENCE"
        )
        self.assertEqual(finding["severity"], "review")
        self.assertIn("MA-G1-CNT-002", finding["detail"])
        self.assertEqual(result["traceErrorCount"], 0)

    def test_flags_stage_skill_not_measured_by_linked_activities(self):
        pack = {
            "lessons": [{
                "lessonId": "lesson-stage-orphan",
                "skillIds": ["MA-G1-CNT-001"],
                "activities": [{
                    "activityId": "a1", "stageId": "hands_on",
                    "skillIds": ["MA-G1-CNT-001"],
                    "interaction": {"type": "count_objects"},
                    "objective": {"textFa": "هر مهره را یک‌بار بشمار."},
                }],
                "stageMap": [{
                    "stageId": "hands_on", "activityIds": ["a1"],
                    "skillIds": ["MA-G1-CNT-001", "MA-G1-CNT-002"],
                }],
            }],
        }
        result = audit_pack(pack)
        finding = next(
            issue for issue in result["issues"]
            if issue["code"] == "STAGE_SKILL_NOT_EVIDENCED_BY_ACTIVITIES"
        )
        self.assertEqual(finding["severity"], "review")
        self.assertIn("MA-G1-CNT-002", finding["detail"])
        self.assertEqual(result["traceErrorCount"], 0)

    def test_flags_two_domain_lesson_without_automatic_reclassification(self):
        pack = {
            "lessons": [{
                "lessonId": "lesson-cross-domain",
                "skillIds": ["MA-G1-CNT-001", "MA-G1-DAT-001"],
                "activities": [
                    {"activityId": "a1", "stageId": "guided_practice",
                     "skillIds": ["MA-G1-CNT-001"],
                     "interaction": {"type": "count_objects"},
                     "objective": {"textFa": "مهره‌ها را بشمار."}},
                    {"activityId": "a2", "stageId": "guided_practice",
                     "skillIds": ["MA-G1-DAT-001"],
                     "interaction": {"type": "data_grid"},
                     "objective": {"textFa": "تعداد ردیف را بخوان."}},
                ],
                "stageMap": [{
                    "stageId": "guided_practice", "activityIds": ["a1", "a2"],
                    "skillIds": ["MA-G1-CNT-001", "MA-G1-DAT-001"],
                }],
            }],
        }
        result = audit_pack(pack)
        finding = next(
            issue for issue in result["issues"]
            if issue["code"] == "LESSON_CROSS_DOMAIN_SKILLS_REQUIRE_REVIEW"
        )
        self.assertEqual(finding["severity"], "high_review")
        self.assertEqual(result["traceErrorCount"], 0)

    def test_clean_single_skill_transfer_has_prior_instruction(self):
        pack = {
            "lessons": [{
                "lessonId": "lesson-c",
                "skillIds": ["MA-G1-CNT-001"],
                # Raw array order is deliberately different from StageMap order.
                "activities": [
                    {"activityId": "a1", "stageId": "learning_transfer",
                     "skillIds": ["MA-G1-CNT-001"],
                     "interaction": {"type": "count_objects"},
                     "objective": {"textFa": "پنج برگ را در چیدمان تازه بشمار."}},
                    {"activityId": "a0", "stageId": "guided_practice",
                     "skillIds": ["MA-G1-CNT-001"],
                     "interaction": {"type": "count_objects"},
                     "objective": {"textFa": "پنج مهره را بشمار."}},
                ],
                "stageMap": [
                    {"stageId": "guided_practice", "activityIds": ["a0"],
                     "skillIds": ["MA-G1-CNT-001"]},
                    {"stageId": "learning_transfer", "activityIds": ["a1"],
                     "skillIds": ["MA-G1-CNT-001"]},
                ],
            }],
        }
        result = audit_pack(pack)
        self.assertEqual(result["issues"], [])
        self.assertEqual(result["traceErrorCount"], 0)

    def test_flags_skill_first_introduced_only_at_transfer(self):
        pack = {
            "lessons": [{
                "lessonId": "lesson-subtraction",
                "skillIds": ["MA-G1-CNT-001", "MA-G1-SUB-001"],
                "activities": [
                    {"activityId": "a1", "stageId": "learning_transfer",
                     "skillIds": ["MA-G1-SUB-001"],
                     "interaction": {"type": "remove_objects"},
                     "objective": {"textFa": "از چهار مهره یکی بردار."}},
                    {"activityId": "a0", "stageId": "guided_practice",
                     "skillIds": ["MA-G1-CNT-001"],
                     "interaction": {"type": "count_objects"},
                     "objective": {"textFa": "چهار مهره را بشمار."}},
                ],
                "stageMap": [
                    {"stageId": "guided_practice", "activityIds": ["a0"],
                     "skillIds": ["MA-G1-CNT-001"]},
                    {"stageId": "learning_transfer", "activityIds": ["a1"],
                     "skillIds": ["MA-G1-SUB-001"]},
                ],
            }],
        }
        result = audit_pack(pack)
        finding = next(
            issue for issue in result["issues"]
            if issue["code"] == "TRANSFER_SKILL_NOT_INTRODUCED_BEFORE_TRANSFER"
        )
        self.assertEqual(finding["severity"], "high_review")
        self.assertIn("MA-G1-SUB-001", finding["detail"])
        self.assertEqual(result["traceErrorCount"], 0)

    def test_transfer_skill_can_be_prepared_in_an_earlier_lesson(self):
        pack = {
            "lessons": [
                {
                    "lessonId": "lesson-instruction",
                    "skillIds": ["MA-G1-SUB-001"],
                    "activities": [{
                        "activityId": "instruction", "stageId": "guided_practice",
                        "skillIds": ["MA-G1-SUB-001"],
                        "interaction": {"type": "remove_objects"},
                        "objective": {"textFa": "از یک دسته مهره بردار."},
                    }],
                    "stageMap": [{
                        "stageId": "guided_practice", "activityIds": ["instruction"],
                        "skillIds": ["MA-G1-SUB-001"],
                    }],
                },
                {
                    "lessonId": "lesson-transfer",
                    "skillIds": ["MA-G1-SUB-001"],
                    "activities": [{
                        "activityId": "transfer", "stageId": "learning_transfer",
                        "skillIds": ["MA-G1-SUB-001"],
                        "interaction": {"type": "remove_objects"},
                        "objective": {"textFa": "در یک موقعیت تازه از مجموعه بردار."},
                    }],
                    "stageMap": [{
                        "stageId": "learning_transfer", "activityIds": ["transfer"],
                        "skillIds": ["MA-G1-SUB-001"],
                    }],
                },
            ],
        }
        result = audit_pack(pack)
        self.assertNotIn(
            "TRANSFER_SKILL_NOT_INTRODUCED_BEFORE_TRANSFER",
            {issue["code"] for issue in result["issues"]},
        )
        self.assertEqual(result["traceErrorCount"], 0)


    def test_world1_subtraction_candidates_follow_activity_contract(self):
        schema = json.loads(
            (ROOT / "contracts" / "activity.schema.json").read_text(encoding="utf-8")
        )
        candidate_path = (
            ROOT / "docs" / "curriculum" / "vertical_slices" / "world-1-section-05"
            / "g1-combine-remove-sub-001" / "ACTIVITY_CANDIDATES_V0.1.json"
        )
        candidate = json.loads(candidate_path.read_text(encoding="utf-8"))
        pilot = json.loads(
            (ROOT / "android" / "app" / "src" / "main" / "assets"
             / "pilot_pack_01.sample.json").read_text(encoding="utf-8")
        )
        validator = Draft202012Validator(schema)
        active_ids = {
            activity["activityId"]
            for lesson in pilot["lessons"]
            for activity in lesson["activities"]
        }

        self.assertEqual(candidate["status"], "design_draft_not_for_production")
        self.assertEqual(candidate["lessonId"], "g1-combine-remove-001")
        self.assertEqual(len(candidate["activities"]), 3)
        self.assertEqual(
            [activity["stageId"] for activity in candidate["activities"]],
            ["hands_on", "guided_practice", "learning_transfer"],
        )

        candidate_ids = [activity["activityId"] for activity in candidate["activities"]]
        self.assertEqual(len(candidate_ids), len(set(candidate_ids)))
        self.assertTrue(set(candidate_ids).isdisjoint(active_ids))

        for activity in candidate["activities"]:
            errors = sorted(
                validator.iter_errors(activity),
                key=lambda error: list(error.path),
            )
            self.assertEqual(
                errors,
                [],
                f"Candidate {activity['activityId']} violates activity.schema.json",
            )
            prompt = activity["interaction"]["promptData"]
            expected = prompt["totalCount"] - prompt["removedCount"]
            self.assertEqual(activity["answerKey"]["expected"], expected)
            self.assertIn(expected, prompt["answerOptions"])
            self.assertEqual(activity["skillIds"], ["MA-G1-SUB-001"])
            self.assertEqual(activity["sourceTrace"]["printedPages"], [31])
            self.assertIn("نماد تفریق استفاده نمی‌شود", activity["sourceTrace"]["note"])
            self.assertNotIn("−", activity["instruction"]["textFa"])

        stage_schema = json.loads(
            (ROOT / "contracts" / "lesson-stage-map.schema.json").read_text(encoding="utf-8")
        )
        stage_map_path = (
            ROOT / "docs" / "curriculum" / "vertical_slices" / "world-1-section-05"
            / "g1-combine-remove-sub-001" / "STAGE_MAP_PROPOSAL_V0.1.json"
        )
        stage_map = json.loads(stage_map_path.read_text(encoding="utf-8"))
        stage_validator = Draft202012Validator(stage_schema)
        stage_errors = sorted(
            stage_validator.iter_errors(stage_map),
            key=lambda error: list(error.path),
        )
        self.assertEqual(stage_errors, [], "Proposed seven-stage map violates lesson-stage-map.schema.json")
        self.assertEqual(stage_map["status"], "design_draft_not_for_production")
        self.assertEqual(stage_map["lessonId"], candidate["lessonId"])
        self.assertEqual(
            [stage["key"] for stage in stage_map["stages"]],
            ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"],
        )

        proposed_lesson = next(
            lesson for lesson in pilot["lessons"]
            if lesson["lessonId"] == candidate["lessonId"]
        )
        activity_lookup = {
            activity["activityId"]: activity
            for activity in proposed_lesson["activities"]
        }
        activity_lookup.update({
            activity["activityId"]: activity
            for activity in candidate["activities"]
        })
        story_candidate_path = (
            ROOT / "docs" / "curriculum" / "vertical_slices" / "world-1-section-05"
            / "g1-combine-remove-sub-001" / "STORY_MANIPULATION_CANDIDATE_V0.1.json"
        )
        story_candidate = json.loads(story_candidate_path.read_text(encoding="utf-8"))
        self.assertEqual(story_candidate["status"], "design_draft_not_for_production")
        self.assertEqual(story_candidate["lessonId"], candidate["lessonId"])
        self.assertEqual(len(story_candidate["activities"]), 1)
        story_activity = story_candidate["activities"][0]
        self.assertEqual(story_activity["stageId"], "hands_on")
        self.assertNotIn(story_activity["activityId"], active_ids)
        story_errors = sorted(
            validator.iter_errors(story_activity),
            key=lambda error: list(error.path),
        )
        self.assertEqual(story_errors, [], "Story manipulation candidate violates activity.schema.json")
        story_prompt = story_activity["interaction"]["promptData"]
        self.assertEqual(story_prompt["combineManipulation"]["completionOptionId"], "combine")
        self.assertEqual(story_activity["answerKey"]["expected"], "combine")
        self.assertEqual(story_activity["skillIds"], ["MA-G1-PRO-001"])
        self.assertEqual(story_activity["sourceTrace"]["printedPages"], [30])
        self.assertIn("صفحهٔ چاپی ۳۰", story_activity["sourceTrace"]["note"])
        self.assertEqual(story_prompt["combineManipulation"]["firstCount"], 2)
        self.assertEqual(story_prompt["combineManipulation"]["secondCount"], 1)

        activity_lookup.update({
            activity["activityId"]: activity
            for activity in story_candidate["activities"]
        })
        runtime_stage_by_key = {
            stage["key"]: stage["runtimeStageId"]
            for stage in stage_map["stages"]
        }
        stage_activity_ids = [
            activity_id
            for stage in stage_map["stages"]
            for activity_id in stage.get("activityIds", [])
        ]
        self.assertEqual(len(stage_activity_ids), len(set(stage_activity_ids)))

        review_deck = stage_map["independentReviewDeck"]
        self.assertEqual(review_deck["appearsAfterStageKey"], "transfer")
        self.assertEqual(review_deck["appearsBeforeStageKey"], "evidence")
        self.assertFalse(review_deck["requiredForLessonCompletion"])
        self.assertFalse(review_deck["countsAsTransferEvidence"])
        review_activity_ids = [
            activity_id
            for card in review_deck["cards"]
            for activity_id in card["activityIds"]
        ]
        self.assertEqual(len(review_activity_ids), len(set(review_activity_ids)))
        self.assertTrue(set(stage_activity_ids).isdisjoint(review_activity_ids))
        proposed_activity_ids = stage_activity_ids + review_activity_ids
        self.assertEqual(len(proposed_activity_ids), len(set(proposed_activity_ids)))

        all_candidate_ids = candidate_ids + [story_activity["activityId"]]
        candidate_references = [
            activity_id for activity_id in proposed_activity_ids
            if activity_id in set(all_candidate_ids)
        ]
        self.assertCountEqual(candidate_references, all_candidate_ids)

        transfer_stage = next(stage for stage in stage_map["stages"] if stage["key"] == "transfer")
        self.assertEqual(transfer_stage["activityIds"], ["g1-combine-remove-sub-transfer-a3"])
        self.assertEqual(transfer_stage["skillIds"], ["MA-G1-SUB-001"])

        expected_sequences = {
            "hands_on": [
                "g1-combine-remove-001-a3",
                "g1-combine-remove-story-manipulation-a1",
                "g1-combine-remove-sub-foundation-a1",
            ],
            "guided_practice": [
                "g1-combine-groups-001-a1",
                "g1-combine-remove-sub-guided-a2",
            ],
        }
        for stage_key, expected_ids in expected_sequences.items():
            sequenced_stage = next(stage for stage in stage_map["stages"] if stage["key"] == stage_key)
            self.assertEqual(sequenced_stage["activityIds"], expected_ids)
            self.assertEqual(sequenced_stage["interaction"]["sequence"], expected_ids)
            self.assertIs(sequenced_stage["interaction"]["eachRequiresSeparateAttempt"], True)
            self.assertEqual(set(sequenced_stage["interaction"]["activityModes"]), set(expected_ids))
        validate_interaction_sequences(stage_map, stage_map_path)

        reversed_map = json.loads(json.dumps(stage_map))
        reversed_hands_on = next(stage for stage in reversed_map["stages"] if stage["key"] == "hands_on")
        reversed_hands_on["interaction"]["sequence"] = list(reversed(expected_sequences["hands_on"]))
        with self.assertRaises(SystemExit):
            validate_interaction_sequences(reversed_map, stage_map_path)

        merged_map = json.loads(json.dumps(stage_map))
        merged_guided = next(stage for stage in merged_map["stages"] if stage["key"] == "guided_practice")
        merged_guided["interaction"]["eachRequiresSeparateAttempt"] = False
        with self.assertRaises(SystemExit):
            validate_interaction_sequences(merged_map, stage_map_path)

        for stage in stage_map["stages"]:
            linked_skills = set()
            expected_runtime_stage = runtime_stage_by_key[stage["key"]]
            for activity_id in stage.get("activityIds", []):
                self.assertIn(activity_id, activity_lookup)
                activity = activity_lookup[activity_id]
                self.assertEqual(activity["stageId"], expected_runtime_stage)
                linked_skills.update(activity["skillIds"])
            if stage.get("activityIds"):
                self.assertEqual(set(stage["skillIds"]), linked_skills)

        review_skills = set()
        for card in review_deck["cards"]:
            self.assertTrue(card["isOptional"])
            self.assertEqual(card["proposedPlacement"], "independent_review")
            self.assertEqual(card["sourceRuntimeStageId"], "learning_transfer")
            linked_card_skills = set()
            for activity_id in card["activityIds"]:
                self.assertIn(activity_id, activity_lookup)
                activity = activity_lookup[activity_id]
                self.assertEqual(activity["stageId"], card["sourceRuntimeStageId"])
                linked_card_skills.update(activity["skillIds"])
            self.assertEqual(set(card["skillIds"]), linked_card_skills)
            self.assertTrue({"MA-G1-PRO-001", "MA-G1-ADD-001", "MA-G1-SUB-001", "MA-G1-TOOL-001"}.issubset(set(card["notEvidenceForSkillIds"])))
            self.assertTrue(set(card["skillIds"]).isdisjoint(set(card["notEvidenceForSkillIds"])))
            review_skills.update(linked_card_skills)

        represented_skills = {
            skill_id
            for stage in stage_map["stages"]
            for activity_id in stage.get("activityIds", [])
            for skill_id in activity_lookup[activity_id]["skillIds"]
        } | review_skills
        self.assertEqual(represented_skills, set(stage_map["skillIds"]))

        grouping = stage_map["skillGrouping"]
        primary = set(grouping["primarySkillIds"])
        supporting = set(grouping["supportingSkillIds"])
        independent = set(grouping["independentReviewSkillIds"])
        self.assertEqual(primary, {"MA-G1-PRO-001", "MA-G1-ADD-001", "MA-G1-SUB-001"})
        self.assertEqual(supporting, {"MA-G1-TOOL-001"})
        self.assertEqual(independent, review_skills)
        self.assertFalse(primary & supporting)
        self.assertFalse(primary & independent)
        self.assertFalse(supporting & independent)
        self.assertEqual(primary | supporting | independent, represented_skills)

        evidence_stage = next(stage for stage in stage_map["stages"] if stage["key"] == "evidence")
        self.assertEqual(set(evidence_stage["skillIds"]), primary | supporting)
        self.assertTrue(independent.isdisjoint(set(evidence_stage["skillIds"])))

        integration = stage_map["releaseIntegration"]
        replaced_activity_id = integration["nextReleaseReplacesActivityId"]
        self.assertIn(replaced_activity_id, active_ids)
        self.assertNotIn(replaced_activity_id, proposed_activity_ids)
        self.assertTrue(integration["preserveEarlierReleases"])
        self.assertFalse(integration["migrateAttemptsOrDrafts"])



    def test_world1_pattern_construction_candidate_is_schema_valid_and_release_isolated(self):
        schema = json.loads(
            (ROOT / "contracts" / "activity.schema.json").read_text(encoding="utf-8")
        )
        candidate_path = (
            ROOT / "docs" / "curriculum" / "vertical_slices" / "world-1-section-01"
            / "g1-pattern-build-001" / "ACTIVITY_CANDIDATES_V0.1.json"
        )
        candidate = json.loads(candidate_path.read_text(encoding="utf-8"))
        pilot = json.loads(
            (ROOT / "android" / "app" / "src" / "main" / "assets"
             / "pilot_pack_01.sample.json").read_text(encoding="utf-8")
        )
        active_ids = {
            activity["activityId"]
            for lesson in pilot["lessons"]
            for activity in lesson["activities"]
        }
        self.assertEqual(candidate["status"], "design_draft_not_for_production")
        self.assertEqual(candidate["lessonId"], "g1-pattern-001")
        self.assertEqual(len(candidate["activities"]), 1)
        activity = candidate["activities"][0]
        self.assertEqual(activity["stageId"], "hands_on")
        self.assertNotIn(activity["activityId"], active_ids)
        errors = sorted(
            Draft202012Validator(schema).iter_errors(activity),
            key=lambda error: list(error.path),
        )
        self.assertEqual(errors, [], "Pattern construction candidate violates activity.schema.json")
        prompt = activity["interaction"]["promptData"]
        self.assertEqual(prompt["constructionLength"], 4)
        self.assertEqual(prompt["repeatingUnit"], ["leaf", "star"])
        expected = "|".join(prompt["repeatingUnit"][i % len(prompt["repeatingUnit"])] for i in range(prompt["constructionLength"]))
        self.assertEqual(activity["answerKey"]["expected"], expected)
        self.assertIn(expected, prompt["answerOptions"])
        for value in set(expected.split("|")):
            self.assertGreaterEqual(
                prompt["constructionTiles"].count(value),
                expected.split("|").count(value),
            )
        self.assertEqual(activity["skillIds"], ["MA-G1-PAT-001"])

        stage_map_path = (
            ROOT / "docs" / "curriculum" / "vertical_slices" / "world-1-section-01"
            / "g1-pattern-build-001" / "STAGE_MAP_PROPOSAL_V0.1.json"
        )
        stage_map = json.loads(stage_map_path.read_text(encoding="utf-8"))
        stage_schema = json.loads(
            (ROOT / "contracts" / "lesson-stage-map.schema.json").read_text(encoding="utf-8")
        )
        stage_errors = sorted(
            Draft202012Validator(stage_schema).iter_errors(stage_map),
            key=lambda error: list(error.path),
        )
        self.assertEqual(stage_errors, [], "Pattern StageMap violates lesson-stage-map.schema.json")
        self.assertEqual(stage_map["status"], "design_draft_not_for_production")
        self.assertEqual(stage_map["lessonId"], "g1-pattern-001")
        self.assertEqual(stage_map["skillIds"], ["MA-G1-PAT-001"])
        self.assertTrue(stage_map["constraints"]["tapOrderMatters"])
        self.assertEqual(
            [stage["key"] for stage in stage_map["stages"]],
            ["story", "hands_on", "visual_model", "math_symbol", "guided_practice", "transfer", "evidence"],
        )
        stage_activity_ids = [
            activity_id
            for stage in stage_map["stages"]
            for activity_id in stage.get("activityIds", [])
        ]
        self.assertEqual(len(stage_activity_ids), len(set(stage_activity_ids)))
        self.assertEqual(stage_activity_ids.count(activity["activityId"]), 1)
        self.assertNotIn("g1-pattern-001-a2", stage_activity_ids)
        self.assertNotIn(activity["activityId"], active_ids)
        active_pattern = next(x for x in pilot["lessons"] if x["lessonId"] == "g1-pattern-001")
        activity_lookup = {x["activityId"]: x for x in active_pattern["activities"]}
        activity_lookup[activity["activityId"]] = activity
        runtime_ids = {
            "story": "story_context",
            "hands_on": "hands_on",
            "visual_model": "visual_representation",
            "math_symbol": "language_symbol",
            "guided_practice": "guided_practice",
            "transfer": "learning_transfer",
            "evidence": "learning_evidence",
        }
        for stage in stage_map["stages"]:
            self.assertEqual(stage["runtimeStageId"], runtime_ids[stage["key"]])
            linked_skills = set()
            for activity_id in stage.get("activityIds", []):
                self.assertIn(activity_id, activity_lookup)
                linked = activity_lookup[activity_id]
                self.assertEqual(linked["stageId"], stage["runtimeStageId"])
                linked_skills.update(linked["skillIds"])
            if stage.get("activityIds"):
                self.assertEqual(set(stage["skillIds"]), linked_skills)
        represented_skills = {
            skill_id
            for stage in stage_map["stages"]
            for activity_id in stage.get("activityIds", [])
            for skill_id in activity_lookup[activity_id]["skillIds"]
        } | set(stage_map["stages"][-1]["skillIds"])
        self.assertEqual(represented_skills, set(stage_map["skillIds"]))
        integration = stage_map["releaseIntegration"]
        self.assertEqual(integration["target"], "post-0.38-release-proposal")
        self.assertEqual(integration["nextReleaseReplacesActivityId"], "g1-pattern-001-a2")
        self.assertTrue(integration["preserveEarlierReleases"])
        self.assertFalse(integration["migrateAttemptsOrDrafts"])
        self.assertFalse(integration["roomSchemaChange"])

    def test_section5_page30_combined_tally_candidates_sum_two_groups_once(self):
        activity_schema = json.loads(
            (ROOT / "contracts" / "activity.schema.json").read_text(encoding="utf-8")
        )
        path = (
            ROOT / "docs" / "curriculum" / "vertical_slices" / "world-1-section-05"
            / "g1-combine-remove-sub-001" / "TALLY_SUM_CANDIDATES_V0.1.json"
        )
        candidate_set = json.loads(path.read_text(encoding="utf-8"))
        self.assertEqual(candidate_set["status"], "design_draft_not_for_production")
        self.assertEqual(len(candidate_set["activities"]), 5)
        expected = [(2, 3, 5), (3, 2, 5), (1, 2, 3), (3, 2, 5), (2, 2, 4)]
        for activity, (left, right, total) in zip(candidate_set["activities"], expected):
            Draft202012Validator(activity_schema).validate(activity)
            self.assertEqual(activity["skillIds"], ["MA-G1-ADD-001"])
            prompt = activity["interaction"]["promptData"]
            self.assertEqual(prompt["visualMode"], "combined_tally")
            self.assertEqual(prompt["targetCategoryId"], "combined")
            self.assertEqual([x["count"] for x in prompt["categories"]], [left, right])
            self.assertEqual(activity["answerKey"]["expected"], total)
            self.assertEqual(activity["sourceTrace"]["printedPages"], [30])

        pack = json.loads(
            (ROOT / "android" / "app" / "src" / "main" / "assets"
             / "pilot_pack_01.sample.json").read_text(encoding="utf-8")
        )
        active_ids = {a["activityId"] for l in pack["lessons"] for a in l["activities"]}
        self.assertTrue(all(a["activityId"] not in active_ids for a in candidate_set["activities"]))

    def test_section5_page34_repeating_unit_candidate_hides_answer_and_stays_draft(self):
        activity_schema = json.loads(
            (ROOT / "contracts" / "activity.schema.json").read_text(encoding="utf-8")
        )
        candidate_path = (
            ROOT / "docs" / "curriculum" / "vertical_slices" / "world-1-section-05"
            / "g1-combine-remove-sub-001" / "PATTERN_REPEAT_UNIT_CANDIDATES_V0.1.json"
        )
        candidates = json.loads(candidate_path.read_text(encoding="utf-8"))
        self.assertEqual(candidates["status"], "design_draft_not_for_production")
        self.assertEqual(candidates["scopeDecision"], "draft_optional_review_candidate_for_existing_PAT-001_section_skill")
        self.assertEqual(len(candidates["activities"]), 1)
        activity = candidates["activities"][0]
        Draft202012Validator(activity_schema).validate(activity)
        prompt = activity["interaction"]["promptData"]
        self.assertEqual(activity["skillIds"], ["MA-G1-PAT-001"])
        self.assertEqual(prompt["repeatingUnit"], ["leaf", "leaf", "star"])
        self.assertEqual(prompt["constructionLength"], 3)
        self.assertFalse(prompt["revealRepeatingUnit"])
        self.assertEqual(activity["answerKey"]["expected"], "leaf|leaf|star")
        self.assertEqual(activity["sourceTrace"]["printedPages"], [34])

        pack = json.loads(
            (ROOT / "android" / "app" / "src" / "main" / "assets"
             / "pilot_pack_01.sample.json").read_text(encoding="utf-8")
        )
        self.assertNotIn(
            activity["activityId"],
            {a["activityId"] for lesson in pack["lessons"] for a in lesson["activities"]},
        )
        stage_map_path = (
            ROOT / "docs" / "curriculum" / "vertical_slices" / "world-1-section-05"
            / "g1-combine-remove-sub-001" / "STAGE_MAP_PROPOSAL_V0.1.json"
        )
        stage_map = json.loads(stage_map_path.read_text(encoding="utf-8"))
        linked = {aid for stage in stage_map["stages"] for aid in stage.get("activityIds", [])}
        linked.update(aid for card in stage_map["independentReviewDeck"]["cards"] for aid in card.get("activityIds", []))
        self.assertNotIn(activity["activityId"], linked)

    def test_section5_page35_geometry_candidates_remain_practice_only_until_skill_scope_approval(self):
        activity_schema = json.loads(
            (ROOT / "contracts" / "activity.schema.json").read_text(encoding="utf-8")
        )
        candidate_path = (
            ROOT / "docs" / "curriculum" / "vertical_slices" / "world-1-section-05"
            / "g1-combine-remove-sub-001" / "GEOMETRY_FEATURE_CANDIDATES_V0.1.json"
        )
        candidates = json.loads(candidate_path.read_text(encoding="utf-8"))
        self.assertEqual(candidates["status"], "design_draft_not_for_production")
        self.assertEqual(candidates["scopeDecision"], "pending_curriculum_skill_scope_review")
        self.assertEqual(candidates["evidencePolicy"], "practice_only_no_skill_evidence_until_GEO-002_is_approved_for_section_5")
        self.assertEqual(len(candidates["activities"]), 2)

        expected = {
            "g1-combine-remove-geo-edges-review-a1": ("rectangle", "edges", "4"),
            "g1-combine-remove-geo-corners-review-a1": ("triangle", "corners", "3"),
        }
        for activity in candidates["activities"]:
            Draft202012Validator(activity_schema).validate(activity)
            self.assertEqual(activity["skillIds"], ["MA-G1-GEO-002"])
            prompt = activity["interaction"]["promptData"]
            self.assertEqual(
                (prompt["shapeId"], prompt["questionMode"], activity["answerKey"]["expected"]),
                expected[activity["activityId"]],
            )
            self.assertEqual(activity["sourceTrace"]["printedPages"], [35])
            child_copy = " ".join([
                activity["objective"],
                activity["instruction"]["textFa"],
                *[hint["textFa"] for hint in activity["hints"]],
                *activity["feedback"].values(),
            ])
            self.assertNotIn("مثلث", child_copy)
            self.assertNotIn("مستطیل", child_copy)

        curriculum = json.loads(
            (ROOT / "android" / "app" / "src" / "main" / "assets"
             / "grade1_curriculum_map.v1.json").read_text(encoding="utf-8")
        )
        section5 = next(s for s in curriculum["sections"] if s["sectionNumber"] == 5)
        self.assertNotIn("MA-G1-GEO-002", section5["skillIds"])

        graph = json.loads(
            (ROOT / "android" / "app" / "src" / "main" / "assets"
             / "grade1_skill_graph.v1.sample.json").read_text(encoding="utf-8")
        )
        geo2 = next(s for s in graph["skills"] if s["skillId"] == "MA-G1-GEO-002")
        self.assertIn(5, geo2["relatedSections"])

        stage_map_path = (
            ROOT / "docs" / "curriculum" / "vertical_slices" / "world-1-section-05"
            / "g1-combine-remove-sub-001" / "STAGE_MAP_PROPOSAL_V0.1.json"
        )
        stage_map = json.loads(stage_map_path.read_text(encoding="utf-8"))
        linked_ids = {
            aid
            for stage in stage_map["stages"]
            for aid in stage.get("activityIds", [])
        }
        linked_ids.update(
            aid
            for card in stage_map.get("independentReviewDeck", {}).get("cards", [])
            for aid in card.get("activityIds", [])
        )
        self.assertTrue(set(expected).isdisjoint(linked_ids))

    def test_world1_shapes_data_category_sort_is_optional_practice_only(self):
        schema = json.loads(
            (ROOT / "contracts" / "lesson-stage-map.schema.json").read_text(encoding="utf-8")
        )
        stage_map_path = (
            ROOT / "docs" / "curriculum" / "vertical_slices" / "world-1-section-04"
            / "g1-shapes-data-001" / "STAGE_MAP_PROPOSAL_V0.1.json"
        )
        stage_map = json.loads(stage_map_path.read_text(encoding="utf-8"))
        Draft202012Validator(schema).validate(stage_map)

        guided = next(stage for stage in stage_map["stages"] if stage["key"] == "guided_practice")
        self.assertEqual(guided["activityIds"], ["g1-shapes-data-001-a4"])
        self.assertEqual(guided["skillIds"], ["MA-G1-DAT-001"])
        self.assertEqual(
            [role["activityId"] for role in guided["activityRoles"]],
            ["g1-shapes-data-001-a4"],
        )
        validate_interaction_sequences(stage_map, stage_map_path)

        review_deck = stage_map["independentReviewDeck"]
        self.assertFalse(review_deck["requiredForLessonCompletion"])
        self.assertFalse(review_deck["countsAsTransferEvidence"])
        self.assertEqual(len(review_deck["cards"]), 2)
        category_card = next(
            card for card in review_deck["cards"]
            if card["activityIds"] == ["g1-shapes-data-001-a6"]
        )
        self.assertTrue(category_card["isOptional"])
        self.assertFalse(category_card["countsAsSkillEvidence"])
        self.assertEqual(category_card["evidencePolicy"], "practice_only_no_skill_evidence")
        self.assertEqual(category_card["skillIds"], ["MA-G1-DAT-001"])
        self.assertIn("MA-G1-DAT-001", category_card["notEvidenceForSkillIds"])
        self.assertNotIn("g1-shapes-data-001-a6", guided["activityIds"])

        finger_card = next(
            card for card in review_deck["cards"]
            if card["activityIds"] == ["g1-shapes-data-001-tool-finger-a1"]
        )
        self.assertTrue(finger_card["isOptional"])
        self.assertTrue(finger_card["countsAsSkillEvidence"])
        self.assertEqual(finger_card["skillIds"], ["MA-G1-TOOL-001"])
        self.assertNotIn("MA-G1-TOOL-001", finger_card["notEvidenceForSkillIds"])
        self.assertEqual(finger_card["sourceRuntimeStageId"], "visual_representation")

        pack = json.loads(
            (ROOT / "android" / "app" / "src" / "main" / "assets"
             / "pilot_pack_01.sample.json").read_text(encoding="utf-8")
        )
        curriculum = json.loads(
            (ROOT / "android" / "app" / "src" / "main" / "assets"
             / "grade1_curriculum_map.v1.json").read_text(encoding="utf-8")
        )
        valid_skill_ids = {item["skillId"] for item in curriculum["skills"]}
        activity_catalog = build_activity_catalog(pack)
        validate_skill_grouping(stage_map, stage_map_path, valid_skill_ids, activity_catalog)

        invalid_map = json.loads(json.dumps(stage_map))
        category_index = next(
            index for index, card in enumerate(invalid_map["independentReviewDeck"]["cards"])
            if card["activityIds"] == ["g1-shapes-data-001-a6"]
        )
        invalid_map["independentReviewDeck"]["cards"][category_index]["countsAsSkillEvidence"] = True
        with self.assertRaises(SystemExit):
            validate_skill_grouping(invalid_map, stage_map_path, valid_skill_ids, activity_catalog)

        invalid_finger_map = json.loads(json.dumps(stage_map))
        finger_index = next(
            index for index, card in enumerate(invalid_finger_map["independentReviewDeck"]["cards"])
            if card["activityIds"] == ["g1-shapes-data-001-tool-finger-a1"]
        )
        invalid_finger_map["independentReviewDeck"]["cards"][finger_index]["notEvidenceForSkillIds"].append("MA-G1-TOOL-001")
        with self.assertRaises(SystemExit):
            validate_skill_grouping(invalid_finger_map, stage_map_path, valid_skill_ids, activity_catalog)


if __name__ == "__main__":
    unittest.main()
