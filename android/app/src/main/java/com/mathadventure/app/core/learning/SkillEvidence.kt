package com.mathadventure.app.core.learning

data class ActivityAttemptEvidence(
    val activityId: String,
    val skillIds: List<String>,
    val evaluationResult: EvaluationResult,
    val hintsUsed: Int,
) {
    init {
        require(activityId.isNotBlank())
        require(skillIds.isNotEmpty() && skillIds.all(String::isNotBlank))
        require(hintsUsed >= 0)
        require(evaluationResult == EvaluationResult.CORRECT || evaluationResult == EvaluationResult.INCORRECT) {
            "Only evaluated responses form learning evidence"
        }
    }
}

/**
 * Aggregates observable response evidence only. No threshold, mastery level, percentage,
 * or irreversible progression decision is produced here.
 */
object SkillEvidenceAggregator {
    fun aggregate(attempts: List<ActivityAttemptEvidence>): Map<String, SkillEvidenceRecord> {
        data class MutableEvidence(
            var attempts: Int = 0,
            var correct: Int = 0,
            var incorrect: Int = 0,
            var lastAttemptResult: EvaluationResult? = null,
            var lastAttemptHintsUsed: Int = 0,
            val incorrectActivities: MutableSet<String> = linkedSetOf(),
            val maxHintsByActivity: MutableMap<String, Int> = linkedMapOf(),
            val activities: MutableSet<String> = linkedSetOf(),
        )

        val bySkill = linkedMapOf<String, MutableEvidence>()
        attempts.forEach { attempt ->
            attempt.skillIds.distinct().forEach { skillId ->
                val bucket = bySkill.getOrPut(skillId) { MutableEvidence() }
                bucket.attempts += 1
                if (attempt.evaluationResult == EvaluationResult.CORRECT) {
                    bucket.correct += 1
                } else {
                    bucket.incorrect += 1
                    bucket.incorrectActivities += attempt.activityId
                }
                // DAO supplies attempts in submitted-time order; later rows replace this snapshot.
                bucket.lastAttemptResult = attempt.evaluationResult
                bucket.lastAttemptHintsUsed = attempt.hintsUsed
                bucket.maxHintsByActivity[attempt.activityId] = maxOf(
                    bucket.maxHintsByActivity[attempt.activityId] ?: 0,
                    attempt.hintsUsed,
                )
                bucket.activities += attempt.activityId
            }
        }
        return bySkill.mapValues { (skillId, value) ->
            SkillEvidenceRecord(
                skillId = skillId,
                attemptCount = value.attempts,
                correctAttemptCount = value.correct,
                activitiesSeen = value.activities,
                hintsUsed = value.maxHintsByActivity.values.sum(),
                incorrectAttemptCount = value.incorrect,
                incorrectActivityIds = value.incorrectActivities,
                lastAttemptResult = value.lastAttemptResult,
                lastAttemptHintsUsed = value.lastAttemptHintsUsed,
            )
        }
    }
}
