package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LessonIntroScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun missingLessonCannotStartTheFirstLessonAsAnImplicitFallback() {
        var startWasRequested = false
        composeRule.setContent {
            MaterialTheme {
                LessonIntroScreen(
                lesson = null,
                onStart = { startWasRequested = true },
                onBack = {},
                )
            }
        }

        composeRule.onNodeWithText(
            "محتوای این درس در بستهٔ فعال پیدا نشد. برای جلوگیری از شروع درس اشتباه، بازی آغاز نمی‌شود.",
            substring = true,
        ).assertIsDisplayed()
        composeRule.onAllNodesWithText("شروع بازی!").assertCountEquals(0)
        composeRule.runOnIdle { assertFalse(startWasRequested) }
    }
}
