package com.mathadventure.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ActivityPromptRendererCopyTest {
    @Test
    fun pageThirtyFiveGeometryQuestionUsesEdgeVocabulary() {
        assertEquals("این شکل چند لبه دارد؟", shapeQuestionTextFa("edges"))
    }

    @Test
    fun matchstickQuestionUsesChildFriendlyRodVocabulary() {
        assertEquals("این شکل با چند میله ساخته شده است؟", shapeQuestionTextFa("rods"))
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
