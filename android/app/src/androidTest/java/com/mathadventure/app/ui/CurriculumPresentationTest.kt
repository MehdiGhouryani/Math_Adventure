package com.mathadventure.app.ui

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mathadventure.app.data.content.CurriculumSection
import com.mathadventure.app.data.content.CurriculumWorld
import com.mathadventure.app.data.content.GradeCurriculumMap
import com.mathadventure.app.data.content.LessonContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CurriculumPresentationTest {
    private val firstWorld = CurriculumWorld(
        worldId = "world-1",
        order = 1,
        titleFa = "باغ شمارش",
        sectionStart = 1,
        sectionEnd = 1,
        descriptionFa = "جهان آغازین",
        statusLabelFa = "دارای محتوا",
    )
    private val secondWorld = CurriculumWorld(
        worldId = "world-2",
        order = 2,
        titleFa = "شهر عددها",
        sectionStart = 12,
        sectionEnd = 12,
        descriptionFa = "جهان بعدی",
        statusLabelFa = "دارای محتوا",
    )
    private val curriculum = GradeCurriculumMap(
        sourceVersion = "test",
        status = "draft",
        importantNoteFa = "",
        sectionCount = 2,
        skillCount = 1,
        pilotLessonCount = 1,
        pilotActivityCount = 1,
        skillsWithDraftActivities = 1,
        skillsWithoutActivities = 0,
        worlds = listOf(firstWorld, secondWorld),
        sections = listOf(
            CurriculumSection(
                sectionNumber = 1,
                printedPageStart = 1,
                printedPageEnd = 7,
                workingTitleFa = "شمارش",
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
                workingTitleFa = "مقایسه",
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
    private val secondWorldLesson = LessonContent(
        lessonId = "g1-world-2-lesson",
        titleFa = "درس شهر عددها",
        objectiveFa = "مقایسهٔ مقدار",
        skillIds = emptyList(),
        relatedSections = listOf(12),
        activityIds = listOf("g1-world-2-a1"),
    )

    @Test
    fun sectionAndLessonResolveTheirDeclaredWorldInsteadOfSectionNumberArithmetic() {
        assertEquals(secondWorld, worldForSection(curriculum, 12))
        assertEquals(secondWorld, worldForSections(curriculum, listOf(12)))
        assertEquals(secondWorld, worldForLesson(curriculum, secondWorldLesson))
    }

    @Test
    fun featuredWorldComesFromTheFirstWorldWithExecutableLessons() {
        val featured = featuredWorldForContent(curriculum, listOf(secondWorldLesson))

        assertNotNull(featured)
        assertEquals("world-2", featured?.worldId)
    }

    @Test
    fun aLessonSpanningWorldBoundariesIsListedOnlyUnderItsPrimaryWorld() {
        val crossWorldLesson = secondWorldLesson.copy(relatedSections = listOf(1, 12))

        assertEquals(firstWorld, worldForLesson(curriculum, crossWorldLesson))
        assertEquals(listOf(crossWorldLesson), lessonsForWorld(curriculum, firstWorld, listOf(crossWorldLesson)))
        assertEquals(emptyList<LessonContent>(), lessonsForWorld(curriculum, secondWorld, listOf(crossWorldLesson)))
    }
}
