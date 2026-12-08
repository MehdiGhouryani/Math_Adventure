package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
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
class GridPatternContinueBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun completesTheNextThreeColumnsOfTheSixColumnRepeat() {
        var answer: String? = null
        var latestDraft: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    GridPatternContinueBoard(
                        prompt = ActivityPrompt.GridPatternContinue(
                            repeatingUnit = listOf(0, 1, 1, 2, 1, 1),
                            givenRows = listOf(0, 1, 1, 2, 1, 1),
                            targetColumnCount = 3,
                            questionFa = "سه ستون بعدی نوار را کامل کن.",
                        ),
                        enabled = true,
                        initialDraft = null,
                        onDraftChanged = { latestDraft = it },
                        onSubmitChoice = { answer = it },
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("خانهٔ سبز ردیف بالا، ستون ۱").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("خانهٔ خالی ردیف بالا، ستون ۷").performClick()
        composeRule.onNodeWithContentDescription("خانهٔ خالی ردیف وسط، ستون ۸").performClick()
        composeRule.onNodeWithContentDescription("خانهٔ خالی ردیف وسط، ستون ۹").performClick()
        composeRule.onNodeWithText("ستون‌های کامل‌شده: ۳ از ۳").assertIsDisplayed()
        composeRule.onNodeWithText("ثبت ادامهٔ الگو").performClick()
        composeRule.runOnIdle {
            assertEquals("0,1,1", answer)
            assertEquals("0,1,1", latestDraft)
        }
    }

    @Test
    fun choosingAnotherRowCanCorrectTheCurrentTargetColumnBeforeSubmission() {
        var answer: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    GridPatternContinueBoard(
                        prompt = ActivityPrompt.GridPatternContinue(
                            repeatingUnit = listOf(0, 1, 1, 2, 1, 1),
                            givenRows = listOf(0, 1, 1, 2, 1, 1),
                            targetColumnCount = 1,
                            questionFa = "ستون بعدی را انتخاب کن.",
                        ),
                        enabled = true,
                        initialDraft = null,
                        onDraftChanged = {},
                        onSubmitChoice = { answer = it },
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("خانهٔ خالی ردیف وسط، ستون ۷").performClick()
        composeRule.onNodeWithContentDescription("خانهٔ خالی ردیف بالا، ستون ۷").performClick()
        composeRule.onNodeWithText("ثبت ادامهٔ الگو").performClick()
        composeRule.runOnIdle { assertEquals("0", answer) }
    }
}
