package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FingerSubtractionBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun foldsTwoFingersAndShowsMinusOnlyInEquationMode() {
        var selected: Int? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    FingerSubtractionBoard(
                        totalCount = 5,
                        removedCount = 2,
                        answerOptions = listOf(2, 3, 4),
                        showEquation = true,
                        enabled = true,
                        onSubmitNumber = { selected = it },
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("دست اول، ۳ انگشت باز و ۲ انگشت خم‌شده").assertIsDisplayed()
        composeRule.onNodeWithText("۵ − ۲ = ؟").assertIsDisplayed()
        composeRule.onNodeWithText("۳").performClick()
        composeRule.runOnIdle { assertEquals(3, selected) }
    }

    @Test
    fun spreadsSubtractionAcrossBothHandsUpToTen() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    FingerSubtractionBoard(
                        totalCount = 8,
                        removedCount = 3,
                        answerOptions = listOf(4, 5, 6),
                        showEquation = false,
                        enabled = true,
                        onSubmitNumber = {},
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("دست اول، ۵ انگشت بالا").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("دست دوم، ۰ انگشت باز و ۳ انگشت خم‌شده").assertIsDisplayed()
        composeRule.onNodeWithText("۸ − ۳ = ؟").assertDoesNotExist()
    }
}
