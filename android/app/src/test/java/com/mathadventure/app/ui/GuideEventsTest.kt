package com.mathadventure.app.ui

import com.mathadventure.app.ui.components.MascotMood
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GuideEventsTest {
    @Test fun requiresBothCompletionAndEvaluationInEitherOrder() {
        for (roomFirst in listOf(true, false)) {
            val events = GuideEvents(false, 0)
            val first = if (roomFirst) MascotMood.IDLE else MascotMood.SUCCESS
            assertNull(events.update(roomFirst, 0, first, false))
            assertEquals(MascotMood.CELEBRATE, events.update(true, 0, MascotMood.CELEBRATE, false))
            assertNull(events.update(true, 0, MascotMood.CELEBRATE, false))
        }
    }

    @Test fun noRewardOnRestoreReviewOrResume() {
        assertNull(GuideEvents(true, 1).update(true, 1, MascotMood.SUCCESS, false))
        val events = GuideEvents(false, 0)
        assertNull(events.update(true, 0, MascotMood.SUCCESS, true))
        assertNull(events.update(true, 0, MascotMood.SUCCESS, false))
    }

    @Test fun hintRequiresExplicitRequestAndRetryIsQuiet() {
        val events = GuideEvents(false, 0)
        assertNull(events.update(false, 0, MascotMood.HINT, false))
        assertEquals(MascotMood.HINT, events.update(false, 1, MascotMood.HINT, false))
        assertNull(events.update(false, 1, MascotMood.HINT, false))
        assertEquals(MascotMood.SUCCESS, events.update(true, 1, MascotMood.SUCCESS, false))
    }
}
