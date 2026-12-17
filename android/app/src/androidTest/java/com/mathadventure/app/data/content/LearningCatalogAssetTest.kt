package com.mathadventure.app.data.content

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mathadventure.app.core.learning.LearningGraphAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LearningCatalogAssetTest {
    @Test
    fun draftPackLoadsWorldOneActivitiesAndValidatesAgainstSourceSkillGraph() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val pack = PilotContentRepository(context).loadPack()

        assertEquals(5, pack.sectionNumbers.size)
        assertEquals(7, pack.lessons.size)
        assertEquals(41, pack.activities.size)
        val counting = pack.lessons.single { it.lessonId == "g1-counting-001" }
        val quickLook = pack.activities.single { it.activityId == "g1-counting-001-a3" }
        assertEquals(2, quickLook.hintsFa.size)
        assertTrue(quickLook.hintsFa.none { "سه" in it || "۳" in it })
        val beforeAnswer = counting.stageMap.filter { it.stageId in setOf(
            "visual_representation", "language_symbol", "guided_practice", "learning_transfer",
        ) }
        assertEquals(4, beforeAnswer.size)
        beforeAnswer.forEach { stage ->
            assertEquals(stage.narrativeFa, stage.audioScriptFa)
            val copy = listOf(stage.narrativeFa, stage.childPromptFa, stage.hintFa).joinToString(" ")
            assertFalse("Answer leak in ${stage.stageId}", listOf("پنج برگ", "سه مهره", "۳", "۵").any { it in copy })
        }
        pack.lessons.forEach { lesson ->
            val runtimeActivities = pack.activities.filter { it.lessonId == lesson.lessonId }
            assertEquals("Lesson activity IDs must match the stage-map sequence for ${lesson.lessonId}", lesson.activityIds, runtimeActivities.map { it.activityId })
            val stageRank = lesson.stageMap.mapIndexed { index, stage -> stage.stageId to index }.toMap()
            val ranks = runtimeActivities.map { stageRank.getValue(it.stageId) }
            assertEquals("Activities must never move backward across stages for ${lesson.lessonId}", ranks.sorted(), ranks)
        }
        assertEquals(18, pack.activities.flatMap { it.skillIds }.toSet().size)
        assertEquals(52, pack.skillGraph.skills.size)
        assertEquals(25, pack.skillGraph.sectionSkillMap.size)
        assertTrue(ActivityContentValidator.validate(pack, pack.skillGraph).isEmpty())
        assertTrue(pack.status.contains("draft"))
    }

    @Test
    fun sourcePrerequisiteCycleIsReportedButUnrelatedPilotSkillsRemainPlanable() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val pack = PilotContentRepository(context).loadPack()
        val analysis = LearningGraphAnalyzer.analyze(pack.skillGraph)

        assertTrue(analysis.hasCycles)
        assertFalse(analysis.hasStructuralErrors)
        assertTrue(
            analysis.issues.any { issue ->
                issue.skillIds.contains("MA-G1-CNT-006") && issue.skillIds.contains("MA-G1-NUM-008")
            },
        )
        assertTrue(LearningGraphAnalyzer.planForTarget(pack.skillGraph, "MA-G1-PAT-001").isUsable)
        assertFalse(LearningGraphAnalyzer.planForTarget(pack.skillGraph, "MA-G1-PAT-004").isUsable)
    }
}
