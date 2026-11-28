package com.mathadventure.app.core.learning

/**
 * A short, optional warm-up cue derived from repeated evidence in separate activities.
 * This is not a mastery label, a diagnosis, or a progression gate.
 */
data class AdaptiveSupportTip(
    val skillId: String,
    val skillGoalFa: String,
    val isPrerequisite: Boolean,
    val titleFa: String,
    val messageFa: String,
    val observedAttemptCount: Int,
    val observedIncorrectCount: Int,
    val distinctActivitiesWithIncorrectResponses: Int,
)

object AdaptiveLearningEngine {
    const val MIN_ATTEMPTS = 3
    const val MIN_INCORRECT_ATTEMPTS = 2
    const val MIN_DISTINCT_INCORRECT_ACTIVITIES = 2

    /**
     * Builds at most one optional cue for the active activity.
     *
     * Conservative rules:
     * - a single incorrect answer is never enough;
     * - at least 3 attempts and 2 incorrect attempts across 2 activity IDs are required;
     * - a later correct answer without hints suppresses the cue;
     * - draft prerequisite relationships are not used for adaptive decisions;
     * - cycles/missing graph data never block ordinary learning.
     */
    fun supportForActivity(
        currentTask: ActivityTask,
        graph: SkillGraph,
        evidence: Map<String, SkillEvidenceRecord>,
    ): AdaptiveSupportTip? {
        val definitions = graph.skills.associateBy { it.skillId }
        val candidates = mutableListOf<Pair<String, Boolean>>() // skillId to isPrerequisite

        // Only approved prerequisite relations may influence a learner-facing adaptive cue.
        if (graph.status.equals("approved", ignoreCase = true) ||
            graph.status.equals("published", ignoreCase = true)
        ) {
            currentTask.skillIds.distinct().forEach { targetSkillId ->
                val plan = runCatching {
                    LearningGraphAnalyzer.planForTarget(graph, targetSkillId)
                }.getOrNull()
                if (plan != null && plan.isUsable) {
                    plan.recommendedSkillIds.dropLast(1).forEach { prerequisiteId ->
                        candidates += prerequisiteId to true
                    }
                }
            }
        }
        currentTask.skillIds.distinct().forEach { candidates += it to false }

        val uniqueCandidates = candidates.distinctBy { it.first }
        val selected = uniqueCandidates.firstNotNullOfOrNull { (skillId, isPrerequisite) ->
            val record = evidence[skillId] ?: return@firstNotNullOfOrNull null
            if (!hasRepeatedIndependentSignal(record)) return@firstNotNullOfOrNull null
            val definition = definitions[skillId] ?: return@firstNotNullOfOrNull null
            Triple(skillId, isPrerequisite, record to definition)
        } ?: return null

        val (skillId, isPrerequisite, details) = selected
        val (record, definition) = details
        val message = if (isPrerequisite) {
            "پیش از این فعالیت، یک مرور کوتاه از «${definition.observableGoalFa}» می‌تواند کمک کند. " +
                "با چند شیء یا مهره یک نمونه بساز و بعد مسیرت را ادامه بده."
        } else {
            "در چند فعالیت جداگانه با این موضوع تمرین کرده‌ای. یک بار دیگر آرام و قدم‌به‌قدم " +
                "با اشیا یا شکل‌ها تمرین کن؛ لازم نیست عجله کنی."
        }
        return AdaptiveSupportTip(
            skillId = skillId,
            skillGoalFa = definition.observableGoalFa,
            isPrerequisite = isPrerequisite,
            titleFa = if (isPrerequisite) "یک یادآوری پیش از ادامه" else "یک مرور کوچک",
            messageFa = message,
            observedAttemptCount = record.attemptCount,
            observedIncorrectCount = record.incorrectAttemptCount,
            distinctActivitiesWithIncorrectResponses = record.incorrectActivityIds.size,
        )
    }

    private fun hasRepeatedIndependentSignal(record: SkillEvidenceRecord): Boolean {
        if (record.attemptCount < MIN_ATTEMPTS) return false
        if (record.incorrectAttemptCount < MIN_INCORRECT_ATTEMPTS) return false
        if (record.incorrectActivityIds.size < MIN_DISTINCT_INCORRECT_ACTIVITIES) return false
        // A later unassisted correct response is a good reason to stay on the normal path.
        if (record.lastAttemptResult == EvaluationResult.CORRECT && record.lastAttemptHintsUsed == 0) {
            return false
        }
        return true
    }
}
