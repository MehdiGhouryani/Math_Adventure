package com.mathadventure.app.ui

import com.mathadventure.app.ui.components.MascotMood

/**
 * Keeps guide reactions supportive and predictable.
 * An incorrect answer asks for another strategy; it never uses a shocked/scolding pose.
 */
internal object PilotMascotReactionPolicy {
    fun forActivity(
        isCorrect: Boolean,
        isCelebrationMoment: Boolean,
        hasVisibleHint: Boolean,
        isIncorrect: Boolean,
        hasFeedback: Boolean,
        hasTappedObjects: Boolean,
        hasAdaptiveSupport: Boolean,
    ): MascotMood = when {
        isCorrect && isCelebrationMoment -> MascotMood.CELEBRATE
        isCorrect -> MascotMood.SUCCESS
        hasVisibleHint || isIncorrect || hasFeedback -> MascotMood.HINT
        hasTappedObjects || hasAdaptiveSupport -> MascotMood.POINT
        else -> MascotMood.IDLE
    }

    fun forHome(earnedStars: Int, firstMissionCompleted: Boolean): MascotMood = when {
        firstMissionCompleted -> MascotMood.CELEBRATE
        earnedStars > 0 -> MascotMood.SUCCESS
        else -> MascotMood.IDLE
    }
}
