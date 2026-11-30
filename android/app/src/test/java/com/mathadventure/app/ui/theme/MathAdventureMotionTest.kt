package com.mathadventure.app.ui.theme

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MathAdventureMotionTest {
    @Test
    fun zeroAnimatorDurationScaleEnablesReduceMotion() {
        assertTrue(isReduceMotionEnabled(0f))
    }

    @Test
    fun positiveAnimatorDurationScalesKeepMotionEnabled() {
        assertFalse(isReduceMotionEnabled(1f))
        assertFalse(isReduceMotionEnabled(0.5f))
        assertFalse(isReduceMotionEnabled(2f))
    }
}
