package com.mathadventure.app.ui

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
        var latestDraft: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    NumberBondsBoard(
                        prompt = ActivityPrompt.NumberBonds(7, "همهٔ جفت‌عددهایی را بساز که با هم هفت می‌شوند."),
                        enabled = true,
                        initialDraft = null,
                        onDraftChanged = { latestDraft = it },
                        onSubmitChoice = { answer = it },
                    )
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
        }
    }

    @Test
    fun restoresDraftThatArrivesAfterBoardComposition() {
        composeRule.setContent {
            var initialDraft by remember { mutableStateOf<String?>(null) }
            MaterialTheme {
                Surface {
                    Column {
                        Button(onClick = { initialDraft = "4" }) { Text("بازیابی وضعیت") }
                        NumberBondsBoard(
                            prompt = ActivityPrompt.NumberBonds(7, "همهٔ جفت‌عددهایی را بساز که با هم هفت می‌شوند."),
                            enabled = true,
                            initialDraft = initialDraft,
                            onDraftChanged = {},
                            onSubmitChoice = {},
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("۰ + ۷ = ۷").assertIsDisplayed()
        composeRule.onNodeWithText("بازیابی وضعیت").performClick()
        composeRule.onNodeWithText("۴ + ۳ = ۷").assertIsDisplayed()
        composeRule.onNodeWithText("جفت‌های پیدا‌شده: ۵ از ۸").assertIsDisplayed()
    }

}
