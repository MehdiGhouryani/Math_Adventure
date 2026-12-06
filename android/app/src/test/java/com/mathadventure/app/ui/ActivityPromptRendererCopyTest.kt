package com.mathadventure.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ActivityPromptRendererCopyTest {
    @Test
    fun combinedTallyDataGridUsesTheTwoGroupsCue() {
        val prompt = com.mathadventure.app.core.learning.ActivityPrompt.DataGrid(
            categories = listOf(
                com.mathadventure.app.core.learning.DataCategory("left", "سمت چپ", 2),
                com.mathadventure.app.core.learning.DataCategory("right", "سمت راست", 3),
            ),
            questionFa = "شکل‌های سمت چپ و راست با هم چندتا هستند؟",
            targetCategoryId = "combined",
            answerOptions = listOf(2, 4, 5),
            visualMode = "combined_tally",
        )
        assertEquals("دو گروه را یکی کن", dataGridPromptCueTitle(prompt))
    }

    @Test
    fun pageThirtyFiveGeometryQuestionUsesEdgeVocabulary() {
        assertEquals("این شکل چند لبه دارد؟", shapeQuestionTextFa("edges"))
    }

    @Test
    fun matchstickQuestionUsesChildFriendlyRodVocabulary() {
        assertEquals("این شکل با چند میله ساخته شده است؟", shapeQuestionTextFa("rods"))
    }

    @Test
    fun patternConstructionCanHideTheAnswerGuideWithoutChangingLegacyDefault() {
        val legacy = com.mathadventure.app.core.learning.ActivityPrompt.ContinuePattern(
            sequence = listOf("leaf", "leaf", "star", "leaf", "leaf", "star"),
            answerOptions = listOf("leaf|leaf|star", "leaf|star|leaf"),
            repeatingUnit = listOf("leaf", "leaf", "star"),
        )
        assertEquals(legacy.repeatingUnit, patternGuideUnit(legacy))
        assertEquals("بعدش چی می‌آید؟", patternPromptCueTitle(legacy))

        val discovery = legacy.copy(constructionLength = 3, revealRepeatingUnit = false)
        assertEquals(emptyList<String>(), patternGuideUnit(discovery))
        assertEquals("بخش تکرارشونده را بساز", patternPromptCueTitle(discovery))
        assertEquals(
            "الگو را با قطعه‌ها بساز",
            patternPromptCueTitle(discovery.copy(constructionLength = 6)),
        )
    }

    @Test
    fun equalSetsAskAboutEqualityInsteadOfWhichGroupIsMore() {
        val copy = compareSetsPromptCopy(leftCount = 3, rightCount = 3)
        assertEquals("آیا دو گروه برابرند؟", copy.titleFa)
        assertEquals("اشیا را یکی‌یکی جفت کن و ببین آیا عضوی بدون جفت می‌ماند.", copy.instructionFa)
    }

    @Test
    fun unequalSetsAskWhichGroupIsMore() {
        val copy = compareSetsPromptCopy(leftCount = 4, rightCount = 3)
        assertEquals("کدام گروه بیشتر است؟", copy.titleFa)
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeSetCountIsRejected() {
        compareSetsPromptCopy(leftCount = -1, rightCount = 2)
    }
}
