package com.mathadventure.app.ui

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
                Surface(Modifier.width(320.dp)) {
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

        composeRule.onNodeWithContentDescription("خانهٔ سبز ردیف بالا، ستون ۱")
            .assertIsDisplayed().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithContentDescription("خانهٔ خالی ردیف بالا، ستون ۷")
            .assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("خانهٔ خالی ردیف وسط، ستون ۸").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("خانهٔ خالی ردیف وسط، ستون ۹").performScrollTo().performClick()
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
                Surface(Modifier.width(320.dp)) {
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

        composeRule.onNodeWithContentDescription("خانهٔ خالی ردیف وسط، ستون ۷").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("خانهٔ خالی ردیف بالا، ستون ۷").performScrollTo().performClick()
        composeRule.onNodeWithText("ثبت ادامهٔ الگو").performClick()
        composeRule.runOnIdle { assertEquals("0", answer) }
    }

    @Test
    fun restoresDraftThatArrivesAfterBoardComposition() {
        composeRule.setContent {
            var initialDraft by remember { mutableStateOf<String?>(null) }
            MaterialTheme {
                Surface(Modifier.width(320.dp)) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        Button(onClick = { initialDraft = "0,1,x" }) { Text("بازیابی وضعیت") }
                        GridPatternContinueBoard(
                            prompt = ActivityPrompt.GridPatternContinue(
                                repeatingUnit = listOf(0, 1, 1, 2, 1, 1),
                                givenRows = listOf(0, 1, 1, 2, 1, 1),
                                targetColumnCount = 3,
                                questionFa = "سه ستون بعدی نوار را کامل کن.",
                            ),
                            enabled = true,
                            initialDraft = initialDraft,
                            onDraftChanged = {},
                            onSubmitChoice = {},
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("بازیابی وضعیت").performClick()
        composeRule.onNodeWithContentDescription("خانهٔ انتخاب‌شده ردیف بالا، ستون ۷").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("خانهٔ انتخاب‌شده ردیف وسط، ستون ۸").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("خانهٔ خالی ردیف وسط، ستون ۹").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ستون‌های کامل‌شده: ۲ از ۳").performScrollTo().assertIsDisplayed()
    }

}
