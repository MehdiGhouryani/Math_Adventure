package com.mathadventure.app.ui

import com.mathadventure.app.ui.components.MascotMood
import org.junit.Assert.assertEquals
import org.junit.Test

class PilotMascotReactionPolicyTest {
    @Test
    fun correctAnswerUsesSuccessAndMilestoneUsesCelebration() {
        assertEquals(
            MascotMood.SUCCESS,
            PilotMascotReactionPolicy.forActivity(
                isCorrect = true,
                isCelebrationMoment = false,
                hasVisibleHint = false,
                isIncorrect = false,
                hasFeedback = true,
                hasTappedObjects = false,
                hasAdaptiveSupport = false,
            ),
        )
        assertEquals(
            MascotMood.CELEBRATE,
            PilotMascotReactionPolicy.forActivity(
                isCorrect = true,
                isCelebrationMoment = true,
                hasVisibleHint = false,
                isIncorrect = false,
                hasFeedback = true,
                hasTappedObjects = false,
                hasAdaptiveSupport = false,
            ),
        )
    }

    @Test
    fun incorrectAnswerUsesGentleHintPoseInsteadOfShock() {
        assertEquals(
            MascotMood.HINT,
            PilotMascotReactionPolicy.forActivity(
                isCorrect = false,
                isCelebrationMoment = false,
                hasVisibleHint = false,
                isIncorrect = true,
                hasFeedback = true,
                hasTappedObjects = false,
                hasAdaptiveSupport = false,
            ),
        )
    }

    @Test
    fun guidePointsDuringAnUnsubmittedInteractionAndStaysIdleBeforeIt() {
        assertEquals(
            MascotMood.POINT,
            PilotMascotReactionPolicy.forActivity(
                isCorrect = false,
                isCelebrationMoment = false,
                hasVisibleHint = false,
                isIncorrect = false,
                hasFeedback = false,
                hasTappedObjects = true,
                hasAdaptiveSupport = false,
            ),
        )
        assertEquals(
            MascotMood.IDLE,
            PilotMascotReactionPolicy.forActivity(
                isCorrect = false,
                isCelebrationMoment = false,
                hasVisibleHint = false,
                isIncorrect = false,
                hasFeedback = false,
                hasTappedObjects = false,
                hasAdaptiveSupport = false,
            ),
        )
    }

    @Test
    fun homeMascotReflectsEarnedProgressWithoutChangingLearningAccess() {
        assertEquals(MascotMood.IDLE, PilotMascotReactionPolicy.forHome(0, false))
        assertEquals(MascotMood.SUCCESS, PilotMascotReactionPolicy.forHome(1, false))
        assertEquals(MascotMood.CELEBRATE, PilotMascotReactionPolicy.forHome(3, true))
    }
}
