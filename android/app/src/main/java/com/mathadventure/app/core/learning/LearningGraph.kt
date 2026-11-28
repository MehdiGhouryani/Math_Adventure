package com.mathadventure.app.core.learning

/**
 * Draft, source-traceable skill graph. This model intentionally stores learning evidence
 * separately from mastery; it never converts a single score into a learner status.
 */
data class SkillDefinition(
    val skillId: String,
    val domainCode: String,
    val domainTitleFa: String,
    val observableGoalFa: String,
    val prerequisiteSkillIds: List<String>,
    val relatedSections: List<Int>,
)

data class SectionSkillMap(
    val sectionNumber: Int,
    val skillIds: List<String>,
)

data class SkillGraph(
    val graphId: String,
    val curriculumVersionId: String,
    val schemaVersion: String,
    val status: String,
    val skills: List<SkillDefinition>,
    val sectionSkillMap: List<SectionSkillMap>,
)

enum class SkillGraphIssueType {
    DUPLICATE_SKILL_ID,
    MISSING_PREREQUISITE,
    MISSING_SECTION_SKILL,
    PREREQUISITE_CYCLE,
}

data class SkillGraphIssue(
    val type: SkillGraphIssueType,
    val skillIds: List<String>,
    val message: String,
)

data class SkillGraphAnalysis(
    val issues: List<SkillGraphIssue>,
    val topologicalOrder: List<String>,
) {
    val hasStructuralErrors: Boolean
        get() = issues.any {
            it.type == SkillGraphIssueType.DUPLICATE_SKILL_ID ||
                it.type == SkillGraphIssueType.MISSING_PREREQUISITE ||
                it.type == SkillGraphIssueType.MISSING_SECTION_SKILL
        }

    val hasCycles: Boolean
        get() = issues.any { it.type == SkillGraphIssueType.PREREQUISITE_CYCLE }
}

data class PrerequisitePlan(
    val targetSkillId: String,
    val recommendedSkillIds: List<String>,
    val unresolvedCycle: List<String> = emptyList(),
) {
    val isUsable: Boolean get() = unresolvedCycle.isEmpty()
}

data class SkillEvidenceRecord(
    val skillId: String,
    val attemptCount: Int,
    val correctAttemptCount: Int,
    val activitiesSeen: Set<String>,
    val hintsUsed: Int,
    val incorrectAttemptCount: Int = attemptCount - correctAttemptCount,
    val incorrectActivityIds: Set<String> = emptySet(),
    val lastAttemptResult: EvaluationResult? = null,
    val lastAttemptHintsUsed: Int = 0,
) {
    init {
        require(skillId.isNotBlank())
        require(attemptCount >= 0)
        require(correctAttemptCount in 0..attemptCount)
        require(incorrectAttemptCount in 0..attemptCount)
        require(correctAttemptCount + incorrectAttemptCount == attemptCount)
        require(hintsUsed >= 0)
        require(lastAttemptHintsUsed >= 0)
        require(incorrectActivityIds.all(String::isNotBlank))
        require(activitiesSeen.containsAll(incorrectActivityIds))
    }
}

/**
 * Graph analysis preserves source relationships. Cycles are reported, never silently repaired.
 * A cycle only prevents planning paths that touch it; unrelated skills remain usable.
 */
object LearningGraphAnalyzer {
    fun analyze(graph: SkillGraph): SkillGraphAnalysis {
        val issues = mutableListOf<SkillGraphIssue>()
        val grouped = graph.skills.groupBy { it.skillId }
        grouped.filterValues { it.size > 1 }.keys.forEach { duplicate ->
            issues += SkillGraphIssue(
                SkillGraphIssueType.DUPLICATE_SKILL_ID,
                listOf(duplicate),
                "شناسه مهارت تکراری است: $duplicate",
            )
        }
        val skillIds = grouped.keys
        graph.skills.forEach { skill ->
            skill.prerequisiteSkillIds.filterNot(skillIds::contains).forEach { missing ->
                issues += SkillGraphIssue(
                    SkillGraphIssueType.MISSING_PREREQUISITE,
                    listOf(skill.skillId, missing),
                    "پیش‌نیاز $missing برای ${skill.skillId} در گراف وجود ندارد.",
                )
            }
        }
        graph.sectionSkillMap.forEach { section ->
            section.skillIds.filterNot(skillIds::contains).forEach { missing ->
                issues += SkillGraphIssue(
                    SkillGraphIssueType.MISSING_SECTION_SKILL,
                    listOf("section:${section.sectionNumber}", missing),
                    "مهارت $missing در نگاشت بخش ${section.sectionNumber} وجود ندارد.",
                )
            }
        }

        val state = mutableMapOf<String, Int>() // 0=unvisited, 1=visiting, 2=visited
        val stack = mutableListOf<String>()
        val order = mutableListOf<String>()
        val cycleFingerprints = mutableSetOf<String>()

        fun visit(skillId: String) {
            when (state[skillId] ?: 0) {
                2 -> return
                1 -> {
                    val start = stack.indexOf(skillId).coerceAtLeast(0)
                    val cycle = stack.subList(start, stack.size).toList() + skillId
                    val fingerprint = cycle.dropLast(1).sorted().joinToString("|")
                    if (cycleFingerprints.add(fingerprint)) {
                        issues += SkillGraphIssue(
                            SkillGraphIssueType.PREREQUISITE_CYCLE,
                            cycle,
                            "چرخه پیش‌نیاز شناسایی شد: ${cycle.joinToString(" ← ")}",
                        )
                    }
                    return
                }
            }
            state[skillId] = 1
            stack += skillId
            val skill = grouped[skillId]?.firstOrNull()
            skill?.prerequisiteSkillIds
                ?.filter(skillIds::contains)
                ?.forEach(::visit)
            stack.removeAt(stack.lastIndex)
            state[skillId] = 2
            order += skillId
        }

        graph.skills.map { it.skillId }.distinct().forEach(::visit)
        return SkillGraphAnalysis(issues = issues, topologicalOrder = order.distinct())
    }

    /**
     * Returns an optional recommended review chain. It does not lock the target lesson.
     * Any cycle in the target's prerequisite closure is surfaced to the caller.
     */
    fun planForTarget(graph: SkillGraph, targetSkillId: String): PrerequisitePlan {
        val byId = graph.skills.associateBy { it.skillId }
        require(targetSkillId in byId) { "Unknown skill: $targetSkillId" }
        val ordered = mutableListOf<String>()
        val visiting = mutableListOf<String>()
        val visited = mutableSetOf<String>()
        var cycle: List<String> = emptyList()

        fun visit(skillId: String) {
            if (cycle.isNotEmpty() || skillId in visited) return
            val cycleAt = visiting.indexOf(skillId)
            if (cycleAt >= 0) {
                cycle = visiting.subList(cycleAt, visiting.size).toList() + skillId
                return
            }
            visiting += skillId
            byId.getValue(skillId).prerequisiteSkillIds.forEach { prerequisite ->
                if (prerequisite in byId) visit(prerequisite)
            }
            visiting.removeAt(visiting.lastIndex)
            if (cycle.isEmpty()) {
                visited += skillId
                ordered += skillId
            }
        }

        visit(targetSkillId)
        return if (cycle.isNotEmpty()) {
            PrerequisitePlan(targetSkillId, emptyList(), cycle)
        } else {
            PrerequisitePlan(targetSkillId, ordered)
        }
    }

    fun skillsForSection(graph: SkillGraph, sectionNumber: Int): List<SkillDefinition> {
        val ids = graph.sectionSkillMap.firstOrNull { it.sectionNumber == sectionNumber }?.skillIds.orEmpty()
        val byId = graph.skills.associateBy { it.skillId }
        return ids.mapNotNull(byId::get)
    }

    /** Returns prerequisite skills with no recorded correct evidence; this is a review cue only. */
    fun prerequisiteReviewSuggestions(
        graph: SkillGraph,
        targetSkillId: String,
        evidence: Map<String, SkillEvidenceRecord>,
    ): PrerequisitePlan {
        val plan = planForTarget(graph, targetSkillId)
        if (!plan.isUsable) return plan
        val review = plan.recommendedSkillIds.dropLast(1).filter { id ->
            (evidence[id]?.correctAttemptCount ?: 0) == 0
        }
        return plan.copy(recommendedSkillIds = review + targetSkillId)
    }
}
