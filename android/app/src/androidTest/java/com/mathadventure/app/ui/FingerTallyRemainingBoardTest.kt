package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FingerTallyRemainingBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun page33ShapePromptShowsThreeCountableShapes() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    Page33ShapePrompt()
                }
            }
        }

        composeRule.onNodeWithText("سه شکل را بشمار:").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("دایره").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("مثلث").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("مربع").assertIsDisplayed()
    }

    @Test
    fun learnerMayCloseAnyThreeFingersThenBuildTheMatchingTally() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    FingerTallyRemainingBoard(targetClosedCount = 3)
                }
            }
        }

        composeRule.onNodeWithContentDescription("انگشت شمارهٔ ۵").performClick()
        composeRule.onNodeWithContentDescription("انگشت شمارهٔ ۲").performClick()
        composeRule.onNodeWithContentDescription("انگشت شمارهٔ ۴").performClick()
        composeRule.onNodeWithText("انگشت‌های بسته‌شده: ۳ از ۳").assertIsDisplayed()
        composeRule.onNodeWithText("افزودن نشانه").assertIsEnabled()

        composeRule.onNodeWithText("افزودن نشانه").performClick()
        composeRule.onNodeWithText("افزودن نشانه").performClick()
        composeRule.onNodeWithContentDescription("چوب‌خط برای ۲ انگشت باز؛ ۲ نشانه ساخته شده").assertIsDisplayed()
        composeRule.onNodeWithText("ثبت چوب‌خط").performClick()
        composeRule.onNodeWithText("درست است؛ ۲ انگشت باز مانده و چوب‌خط را به همان تعداد ساختی.").assertIsDisplayed()

        // Reopening a finger invalidates the earlier tally and hides the tally controls.
        composeRule.onNodeWithContentDescription("انگشت شمارهٔ ۵").performClick()
        composeRule.onAllNodesWithText("افزودن نشانه").assertCountEquals(0)
        composeRule.onNodeWithText("شروع دوباره").assertIsEnabled()
    }

    @Test
    fun closingAllFingersUsesAnEmptyTallyRatherThanAZeroSymbol() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    FingerTallyRemainingBoard(targetClosedCount = 5)
                }
            }
        }

        listOf("۱", "۲", "۳", "۴", "۵").forEach { number ->
            composeRule.onNodeWithContentDescription("انگشت شمارهٔ " + number).performClick()
        }
        composeRule.onNodeWithText("انگشت‌های بسته‌شده: ۵ از ۵").assertIsDisplayed()
        composeRule.onNodeWithText("جای چوب‌خط خالی است.").assertIsDisplayed()
        composeRule.onNodeWithText("افزودن نشانه").assertIsNotEnabled()
        composeRule.onNodeWithText("ثبت چوب‌خط").performClick()
        composeRule.onNodeWithText("درست است؛ هیچ انگشت بازی نمانده و چوب‌خط خالی است.").assertIsDisplayed()
        composeRule.onAllNodesWithText("۰").assertCountEquals(0)
        composeRule.onAllNodesWithText("−").assertCountEquals(0)
    }
}
