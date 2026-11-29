package com.mathadventure.app.core.learning

import org.junit.Test

/** Dependency-free checks for conservative, evidence-based adaptive support. */
fun adaptiveLearningEngineLegacyChecks() {
    val graph = SkillGraph(
        graphId = "adaptive-test-graph",
        curriculumVersionId = "test-curriculum",
        schemaVersion = "1",
        status = "approved",
        skills = listOf(
            SkillDefinition("A", "CNT", "شمارش", "هر شیء را یک بار می‌شمارد.", emptyList(), listOf(1)),
            SkillDefinition("B", "PAT", "الگو", "واحد تکرار را پیدا می‌کند.", listOf("A"), listOf(2)),
        ),
        sectionSkillMap = listOf(SectionSkillMap(1, listOf("A")), SectionSkillMap(2, listOf("B"))),
    )
    val current = ActivityTask(
        activityId = "activity-current",
        lessonTitleFa = "الگوها",
        skillIds = listOf("B"),
        instructionFa = "الگو را ادامه بده.",
        prompt = ActivityPrompt.ContinuePattern(listOf("leaf", "star"), listOf("leaf", "star")),
        expectedAnswer = ExpectedAnswer.ExactChoice(setOf("leaf")),
        hintsFa = listOf("به ترتیب نگاه کن."),
        correctFeedbackFa = "درست است.",
        incorrectFeedbackFa = "دوباره تلاش کن.",
        explanationFa = null,
    )

    fun record(
        skillId: String,
        activityId: String,
        result: EvaluationResult,
        hints: Int = 0,
        attempts: Int = 3,
        correct: Int = if (result == EvaluationResult.CORRECT) 1 else 0,
        incorrectActivityIds: Set<String> = if (result == EvaluationResult.INCORRECT) setOf(activityId) else emptySet(),
        lastResult: EvaluationResult = result,
        lastHints: Int = hints,
    ) = SkillEvidenceRecord(
        skillId = skillId,
        attemptCount = attempts,
        correctAttemptCount = correct,
        activitiesSeen = setOf(activityId, "activity-other") + incorrectActivityIds,
        hintsUsed = hints,
        incorrectAttemptCount = attempts - correct,
        incorrectActivityIds = incorrectActivityIds,
        lastAttemptResult = lastResult,
        lastAttemptHintsUsed = lastHints,
    )

    // A prerequisite with repeated issues across separate activities creates an optional warm-up.
    val prerequisiteSignal = record(
        skillId = "A",
        activityId = "activity-a2",
        result = EvaluationResult.INCORRECT,
        attempts = 3,
        correct = 1,
        incorrectActivityIds = setOf("activity-a1", "activity-a2"),
    )
    val prerequisiteTip = AdaptiveLearningEngine.supportForActivity(
        current, graph, mapOf("A" to prerequisiteSignal),
    )
    check(prerequisiteTip != null)
    check(prerequisiteTip.isPrerequisite)
    check(prerequisiteTip.skillId == "A")
    check(prerequisiteTip.titleFa.contains("پیش از ادامه"))
    check(prerequisiteTip.observedIncorrectCount == 2)

    // A single incorrect answer is never treated as a learning problem.
    val singleError = record(
        skillId = "A", activityId = "activity-a1", result = EvaluationResult.INCORRECT,
        attempts = 1, correct = 0, incorrectActivityIds = setOf("activity-a1"),
    )
    check(AdaptiveLearningEngine.supportForActivity(current, graph, mapOf("A" to singleError)) == null)

    // Several retries in only one activity do not count as independent contexts.
    val oneContext = record(
        skillId = "A", activityId = "activity-a1", result = EvaluationResult.INCORRECT,
        attempts = 4, correct = 1, incorrectActivityIds = setOf("activity-a1"),
    )
    check(AdaptiveLearningEngine.supportForActivity(current, graph, mapOf("A" to oneContext)) == null)

    // Two total attempts across two activities are still below the evidence floor.
    val tooFew = record(
        skillId = "A", activityId = "activity-a2", result = EvaluationResult.INCORRECT,
        attempts = 2, correct = 0, incorrectActivityIds = setOf("activity-a1", "activity-a2"),
    )
    check(AdaptiveLearningEngine.supportForActivity(current, graph, mapOf("A" to tooFew)) == null)

    // An unassisted correct response after earlier difficulty suppresses the cue.
    val resolved = record(
        skillId = "A", activityId = "activity-a2", result = EvaluationResult.CORRECT,
        attempts = 4, correct = 2, incorrectActivityIds = setOf("activity-a1", "activity-a2"),
        lastResult = EvaluationResult.CORRECT, lastHints = 0,
    )
    check(AdaptiveLearningEngine.supportForActivity(current, graph, mapOf("A" to resolved)) == null)

    // A correct answer that required a hint keeps the optional warm-up available.
    val hintAssisted = record(
        skillId = "A", activityId = "activity-a2", result = EvaluationResult.CORRECT,
        attempts = 4, correct = 2, incorrectActivityIds = setOf("activity-a1", "activity-a2"),
        lastResult = EvaluationResult.CORRECT, lastHints = 1,
    )
    check(AdaptiveLearningEngine.supportForActivity(current, graph, mapOf("A" to hintAssisted)) != null)

    // A draft graph must not drive prerequisite-based adaptation.
    val draftTip = AdaptiveLearningEngine.supportForActivity(
        current,
        graph.copy(status = "draft_requires_educator_review"),
        mapOf("A" to prerequisiteSignal),
    )
    check(draftTip == null) { "Draft prerequisite links must not drive adaptive decisions" }

    // The active skill itself can still be considered when prerequisite links contain a cycle.
    val cyclicGraph = graph.copy(
        skills = listOf(
            SkillDefinition("A", "CNT", "شمارش", "هدف A", listOf("B"), listOf(1)),
            SkillDefinition("B", "PAT", "الگو", "هدف B", listOf("A"), listOf(2)),
        ),
    )
    val ownSignal = record(
        skillId = "B", activityId = "activity-current", result = EvaluationResult.INCORRECT,
        attempts = 3, correct = 1, incorrectActivityIds = setOf("activity-b1", "activity-b2"),
    )
    val directTip = AdaptiveLearningEngine.supportForActivity(current, cyclicGraph, mapOf("B" to ownSignal))
    check(directTip != null && !directTip.isPrerequisite && directTip.skillId == "B")

    // Unrelated skill evidence is ignored.
    check(AdaptiveLearningEngine.supportForActivity(current, graph, mapOf("X" to prerequisiteSignal.copy(skillId = "X"))) == null)

    println("ADAPTIVE LEARNING: PASS (evidence floor, independent contexts, recovery, draft graph and cycle safety)")
}

class AdaptiveLearningEngineLegacyRegressionTest {
    @Test
    fun legacyAdaptationEvidenceCasesRemainCovered() {
        adaptiveLearningEngineLegacyChecks()
    }
}
