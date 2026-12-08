package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PatternUnitVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun page34BuildsTheRepeatingUnitWithoutRevealingTheAnswer() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    PatternUnitVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("پیش‌نمایش تعاملی صفحهٔ ۳۴").assertIsDisplayed()
        composeRule.onAllNodesWithText("واحد تکرار:").assertCountEquals(0)

        composeRule.onNodeWithContentDescription("قطعهٔ برگ شمارهٔ ۱").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ برگ شمارهٔ ۲").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ ستاره شمارهٔ ۱").performClick()

        composeRule.onNodeWithContentDescription("جایگاه ۱: برگ").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("جایگاه ۲: برگ").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("جایگاه ۳: ستاره").assertIsDisplayed()
        composeRule.onNodeWithText("ثبت الگو").performClick()
        composeRule.onNodeWithText(
            "درست است؛ دو برگ و سپس یک ستاره با همان ترتیب تکرار می‌شود.",
        ).assertIsDisplayed()
    }

    @Test
    fun incorrectUnitCanBeCorrectedByUndoingSelections() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    PatternUnitVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithContentDescription("قطعهٔ برگ شمارهٔ ۱").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ ستاره شمارهٔ ۱").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ برگ شمارهٔ ۲").performClick()
        composeRule.onNodeWithText("ثبت الگو").performClick()
        composeRule.onNodeWithText(
            "هنوز همان بخش تکرارشونده ساخته نشده است؛ ترتیب قطعه‌ها را دوباره بررسی کن.",
        ).assertIsDisplayed()

        composeRule.onNodeWithContentDescription("بازگرداندن آخرین قطعهٔ الگو").performClick()
        composeRule.onNodeWithContentDescription("بازگرداندن آخرین قطعهٔ الگو").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ برگ شمارهٔ ۲").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ ستاره شمارهٔ ۱").performClick()
        composeRule.onNodeWithText("ثبت الگو").performClick()
        composeRule.onNodeWithText(
            "درست است؛ دو برگ و سپس یک ستاره با همان ترتیب تکرار می‌شود.",
        ).assertIsDisplayed()
    }
}
