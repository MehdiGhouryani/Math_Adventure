package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mathadventure.app.data.content.CurriculumSection
import com.mathadventure.app.data.content.CurriculumWorld
import com.mathadventure.app.data.content.GradeCurriculumMap
import com.mathadventure.app.data.content.LessonContent
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CurriculumMapScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun executableLessonInSecondWorldIsVisibleAndOpensItsOwnLesson() {
        val curriculum = GradeCurriculumMap(
            sourceVersion = "test",
            status = "draft",
            importantNoteFa = "",
            sectionCount = 2,
            skillCount = 1,
            pilotLessonCount = 1,
            pilotActivityCount = 1,
            skillsWithDraftActivities = 1,
            skillsWithoutActivities = 0,
            worlds = listOf(
                CurriculumWorld(
                    worldId = "world-1",
                    order = 1,
                    titleFa = "باغ شمارش",
                    sectionStart = 1,
                    sectionEnd = 1,
                    descriptionFa = "جهان اول",
                    statusLabelFa = "در صف تولید",
                ),
                CurriculumWorld(
                    worldId = "world-2",
                    order = 2,
                    titleFa = "شهر عددها",
                    sectionStart = 12,
                    sectionEnd = 12,
                    descriptionFa = "جهان دوم",
                    statusLabelFa = "دارای محتوا",
                ),
            ),
            sections = listOf(
                CurriculumSection(
                    sectionNumber = 1,
                    printedPageStart = 1,
                    printedPageEnd = 7,
                    workingTitleFa = "بخش شمارش",
                    focusSummaryFa = "هدف اول",
                    worldId = "world-1",
                    skillIds = emptyList(),
                    pilotActivityIds = emptyList(),
                    pilotSkillIds = emptyList(),
                    statusLabelFa = "در صف تولید",
                ),
                CurriculumSection(
                    sectionNumber = 12,
                    printedPageStart = 78,
                    printedPageEnd = 84,
                    workingTitleFa = "بخش مقایسه",
                    focusSummaryFa = "هدف دوم",
                    worldId = "world-2",
                    skillIds = emptyList(),
                    pilotActivityIds = emptyList(),
                    pilotSkillIds = emptyList(),
                    statusLabelFa = "دارای محتوا",
                ),
            ),
            gradeId = "grade-1",
            gradeLevel = 1,
        )
        val lessons = listOf(
            LessonContent(
                lessonId = "g1-world-2-lesson",
                titleFa = "درس شهر عددها",
                objectiveFa = "مقایسهٔ مقدار",
                skillIds = emptyList(),
                relatedSections = listOf(12),
                activityIds = listOf("g1-world-2-a1"),
            ),
        )
        var openedLessonId: String? = null

        composeRule.setContent {
            MaterialTheme {
                CurriculumMapScreen(
                    curriculum = curriculum,
                    lessons = lessons,
                    completedActivityIds = emptySet(),
                    gradeTitleFa = "پایهٔ اول",
                    onOpenLesson = { openedLessonId = it },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("نقشهٔ پایهٔ اول").assertIsDisplayed()
        composeRule.onNodeWithText("شهر عددها").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("درس شهر عددها").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("درس درس شهر عددها").performScrollTo().performClick()

        composeRule.runOnIdle {
            assertEquals("g1-world-2-lesson", openedLessonId)
        }
    }
}
