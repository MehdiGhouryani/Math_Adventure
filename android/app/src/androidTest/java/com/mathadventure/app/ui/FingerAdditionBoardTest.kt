package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
class FingerAdditionBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun visualModelShowsTwoSeparateHandsBeforeIntroducingAdditionSymbols() {
        var selected: Int? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    FingerAdditionBoard(
                        firstCount = 2,
                        secondCount = 1,
                        questionFa = "دو دست چند انگشت را نشان می‌دهند؟",
                        answerOptions = listOf(2, 3, 4),
                        showEquation = false,
                        enabled = true,
                        onSubmitNumber = { selected = it },
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("دست اول، ۲ انگشت بالا").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("دست دوم، ۱ انگشت بالا").assertIsDisplayed()
        composeRule.onNodeWithText("هر دو دست را با هم بشمار.").assertIsDisplayed()
        composeRule.onNodeWithText("۳").performClick()
        composeRule.runOnIdle { assertEquals(3, selected) }
    }

    @Test
    fun equationModeDisplaysPlusAndEqualsAfterTheFingerModel() {
        var selected: Int? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    FingerAdditionBoard(
                        firstCount = 2,
                        secondCount = 3,
                        questionFa = "دو مقدار را با علامت + به هم وصل کن.",
                        answerOptions = listOf(4, 5, 6),
                        showEquation = true,
                        enabled = true,
                        onSubmitNumber = { selected = it },
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("دست اول، ۲ انگشت بالا").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("دست دوم، ۳ انگشت بالا").assertIsDisplayed()
        composeRule.onNodeWithText("۲ + ۳ = ؟").assertIsDisplayed()
        composeRule.onNodeWithText("۵").performClick()
        composeRule.runOnIdle { assertEquals(5, selected) }
    }
}
