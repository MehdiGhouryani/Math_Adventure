package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mathadventure.app.core.learning.ActivityPrompt
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NumberBondsBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun movesOneCounterAtATimeAndIncludesBothZeroRows() {
        var answer: String? = null
        var activityId by mutableStateOf("number-bonds-activity-a")
        var latestDraft by mutableStateOf<String?>(null)
        val prompt = ActivityPrompt.NumberBonds(7, "همهٔ جفت‌عددهایی را بساز که با هم هفت می‌شوند.")
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    ActivityPromptStateScope(activityId) {
                        ActivityPromptRenderer(
                            prompt = prompt,
                            currentTappedIds = emptyList(),
                            isCurrentCorrect = false,
                            onTapObject = {},
                            onSubmitNumber = {},
                            onSubmitChoice = { answer = it },
                            onResetCount = {},
                            onUndoCount = {},
                            interactionDraft = latestDraft,
                            onInteractionDraftChanged = { latestDraft = it },
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("۰ + ۷ = ۷").assertIsDisplayed()
        composeRule.onNodeWithText("جفت‌های پیدا‌شده: ۱ از ۸").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("انتقال یک مهره به سمت چپ").assertIsEnabled()
        repeat(7) {
            composeRule.onNodeWithContentDescription("انتقال یک مهره به سمت چپ").performClick()
        }
        composeRule.onNodeWithText("۷ + ۰ = ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ثبت همهٔ جفت‌ها").performClick()
        composeRule.runOnIdle {
            assertEquals("0:7|1:6|2:5|3:4|4:3|5:2|6:1|7:0", answer)
            assertEquals("7", latestDraft)
            activityId = "number-bonds-activity-b"
            latestDraft = null
        }
        composeRule.onNodeWithText("جفت‌های پیدا‌شده: ۱ از ۸").assertIsDisplayed()
    }
}
