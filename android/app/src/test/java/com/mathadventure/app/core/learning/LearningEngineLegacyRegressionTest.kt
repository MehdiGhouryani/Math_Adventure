package com.mathadventure.app.core.learning

import org.junit.Test

/** Dependency-free checks for graph planning and renderer contracts. */
fun learningEngineChecks() {
    val graph = SkillGraph(
        graphId = "test-graph",
        curriculumVersionId = "test-curriculum",
        schemaVersion = "1",
        status = "draft",
        skills = listOf(
            SkillDefinition("A", "CNT", "شمارش", "هدف A", emptyList(), listOf(1)),
            SkillDefinition("B", "CNT", "شمارش", "هدف B", listOf("A"), listOf(1, 2)),
            SkillDefinition("C", "PAT", "الگو", "هدف C", listOf("B"), listOf(2)),
        ),
        sectionSkillMap = listOf(SectionSkillMap(1, listOf("A", "B")), SectionSkillMap(2, listOf("B", "C"))),
    )
    val analysis = LearningGraphAnalyzer.analyze(graph)
    check(!analysis.hasStructuralErrors)
    check(!analysis.hasCycles)
    val plan = LearningGraphAnalyzer.planForTarget(graph, "C")
    check(plan.isUsable)
    check(plan.recommendedSkillIds == listOf("A", "B", "C"))

    val evidence = mapOf(
        "A" to SkillEvidenceRecord("A", 2, 2, setOf("activity-a"), 0),
        "B" to SkillEvidenceRecord("B", 1, 0, setOf("activity-b"), 1),
    )
    val suggestions = LearningGraphAnalyzer.prerequisiteReviewSuggestions(graph, "C", evidence)
    check(suggestions.recommendedSkillIds == listOf("B", "C")) {
        "Only prerequisites without correct evidence should be suggested for review"
    }

    val cyclicGraph = SkillGraph(
        graphId = "cycle",
        curriculumVersionId = "curriculum",
        schemaVersion = "1",
        status = "draft",
        skills = listOf(
            SkillDefinition("CNT-006", "CNT", "شمارش", "هدف", listOf("NUM-008"), listOf(15, 16)),
            SkillDefinition("NUM-008", "NUM", "عدد", "هدف", listOf("CNT-006"), listOf(15, 16)),
            SkillDefinition("PAT-004", "PAT", "الگو", "هدف", listOf("CNT-006"), listOf(22, 23)),
            SkillDefinition("CNT-001", "CNT", "شمارش", "هدف پایه", emptyList(), listOf(1)),
        ),
        sectionSkillMap = listOf(SectionSkillMap(1, listOf("CNT-001"))),
    )
    val cycleAnalysis = LearningGraphAnalyzer.analyze(cyclicGraph)
    check(cycleAnalysis.hasCycles) { "Source prerequisite cycles must be detected" }
    check(LearningGraphAnalyzer.planForTarget(cyclicGraph, "PAT-004").unresolvedCycle.isNotEmpty())
    check(LearningGraphAnalyzer.planForTarget(cyclicGraph, "CNT-001").isUsable) {
        "An unrelated skill must remain available when another graph branch has a cycle"
    }

    val missingPrerequisiteGraph = cyclicGraph.copy(
        skills = listOf(SkillDefinition("D", "DAT", "داده", "هدف", listOf("MISSING"), listOf(1))),
    )
    check(LearningGraphAnalyzer.analyze(missingPrerequisiteGraph).hasStructuralErrors)


    val aggregated = SkillEvidenceAggregator.aggregate(
        listOf(
            ActivityAttemptEvidence("activity-a", listOf("A", "B", "A"), EvaluationResult.CORRECT, 1),
            ActivityAttemptEvidence("activity-b", listOf("A"), EvaluationResult.INCORRECT, 2),
        ),
    )
    check(aggregated.getValue("A").attemptCount == 2)
    check(aggregated.getValue("A").correctAttemptCount == 1)
    check(aggregated.getValue("A").activitiesSeen == setOf("activity-a", "activity-b"))
    check(aggregated.getValue("A").hintsUsed == 3)
    check(aggregated.getValue("A").incorrectAttemptCount == 1)
    check(aggregated.getValue("A").incorrectActivityIds == setOf("activity-b"))
    check(aggregated.getValue("A").lastAttemptResult == EvaluationResult.INCORRECT)
    check(aggregated.getValue("A").lastAttemptHintsUsed == 2)
    check(aggregated.getValue("B").attemptCount == 1) { "Duplicate skill IDs in one attempt must count once" }
    check(aggregated.getValue("B").correctAttemptCount == 1)

    val repeatedActivityEvidence = SkillEvidenceAggregator.aggregate(
        listOf(
            ActivityAttemptEvidence("same-activity", listOf("A"), EvaluationResult.INCORRECT, 1),
            ActivityAttemptEvidence("same-activity", listOf("A"), EvaluationResult.CORRECT, 2),
        ),
    )
    check(repeatedActivityEvidence.getValue("A").attemptCount == 2)
    check(repeatedActivityEvidence.getValue("A").hintsUsed == 2) {
        "Session hint snapshots must not be summed repeatedly for the same activity"
    }

    val expectedRendererIds = setOf(
        "count_objects", "trace_number", "make_quantity", "match_one_to_one", "shape_classify",
        "continue_pattern", "compare_sets", "number_neighbor", "combine_groups",
        "were_went_remained", "remove_objects", "data_grid", "number_grid_complete", "number_columns", "number_bonds", "grid_pattern_continue", "shape_question", "symmetry_complete", "story_choice", "category_sort", "compare_lengths", "sort_lengths", "measure_length", "equality_symbol",
    )
    val actualRendererIds = ActivityRendererRegistry.all().map { it.rendererId }.toSet()
    check(actualRendererIds == expectedRendererIds) {
        "Renderer registry drift: expected $expectedRendererIds, got $actualRendererIds"
    }
    check(ActivityRendererRegistry.all().size == expectedRendererIds.size)
    check(ActivityRendererRegistry.require("compare_sets").expectedAnswerTypes == setOf("exact_choice"))
    check(ActivityRendererRegistry.require("equality_symbol").supportedResponseModes == setOf("tap_select"))
    check(ActivityRendererRegistry.require("equality_symbol").expectedAnswerTypes == setOf("exact_choice"))
    check(ActivityRendererRegistry.require("compare_lengths").supportedResponseModes == setOf("tap_select"))
    check(ActivityRendererRegistry.require("compare_lengths").expectedAnswerTypes == setOf("exact_choice"))
    check(ActivityRendererRegistry.require("sort_lengths").supportedResponseModes == setOf("tap_sequence"))
    check(ActivityRendererRegistry.require("sort_lengths").expectedAnswerTypes == setOf("ordered_sequence"))
    check(ActivityRendererRegistry.require("measure_length").supportedResponseModes == setOf("tap_select"))
    check(ActivityRendererRegistry.require("measure_length").expectedAnswerTypes == setOf("numeric_value"))
    check(ActivityRendererRegistry.require("data_grid").expectedAnswerTypes == setOf("numeric_value"))
    check(ActivityRendererRegistry.require("number_grid_complete").expectedAnswerTypes == setOf("numeric_value"))
    check(ActivityRendererRegistry.require("number_columns").expectedAnswerTypes == setOf("numeric_value"))
    check(ActivityRendererRegistry.require("number_bonds").supportedResponseModes == setOf("tap_sequence"))
    check(ActivityRendererRegistry.require("number_bonds").expectedAnswerTypes == setOf("exact_choice"))
    check(ActivityRendererRegistry.require("grid_pattern_continue").supportedResponseModes == setOf("tap_sequence"))
    check(ActivityRendererRegistry.require("grid_pattern_continue").expectedAnswerTypes == setOf("exact_choice"))
    check(ActivityRendererRegistry.require("shape_question").expectedAnswerTypes == setOf("exact_choice"))
    check(ActivityRendererRegistry.require("symmetry_complete").supportedResponseModes == setOf("tap_select"))
    check(ActivityRendererRegistry.require("symmetry_complete").expectedAnswerTypes == setOf("unique_selection"))
    check(ActivityRendererRegistry.require("story_choice").expectedAnswerTypes == setOf("exact_choice"))
    check(ActivityRendererRegistry.require("category_sort").expectedAnswerTypes == setOf("exact_choice", "category_assignments"))
    check(ActivityRendererRegistry.require("trace_number").supportedResponseModes == setOf("draw_trace"))
    check(ActivityRendererRegistry.require("trace_number").expectedAnswerTypes == setOf("number_trace"))
    check(ActivityRendererRegistry.find("unknown_renderer") == null)
}

class LearningEngineLegacyRegressionTest {
    @Test
    fun legacyGraphEvidenceAndRendererContractsRemainCovered() {
        learningEngineChecks()
    }
}
