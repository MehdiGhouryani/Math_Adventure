package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TenFrameAdditionBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun firstGroupIsBlueAndSecondContinuesInGreenAcrossBothFrames() {
        var answer: Int? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    TenFrameAdditionBoard(
                        firstCount = 1,
                        secondCount = 7,
                        questionFa = "یک خانهٔ آبی و هفت خانهٔ سبز روی هم چند خانه می‌شوند؟",
                        answerOptions = listOf(7, 8, 9),
                        showEquation = true,
                        enabled = true,
                        onSubmitNumber = { answer = it },
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("خانهٔ ۱ از جدول ده‌خانه‌ای")
            .assertIsDisplayed()
            .assert(hasStateDescription("آبی و پر"))
        composeRule.onNodeWithContentDescription("خانهٔ ۲ از جدول ده‌خانه‌ای")
            .assertIsDisplayed()
            .assert(hasStateDescription("سبز و پر"))
        composeRule.onNodeWithContentDescription("خانهٔ ۸ از جدول ده‌خانه‌ای")
            .assertIsDisplayed()
            .assert(hasStateDescription("سبز و پر"))
        composeRule.onNodeWithContentDescription("خانهٔ ۹ از جدول ده‌خانه‌ای")
            .assertIsDisplayed()
            .assert(hasStateDescription("خالی"))
        composeRule.onNodeWithText("۱ + ۷ = ؟").assertIsDisplayed()
        composeRule.onNodeWithText("۸").performClick()
        composeRule.runOnIdle { assertEquals(8, answer) }
    }

    @Test
    fun aFullTenFrameShowsTenFilledCellsWithoutIntroducingPlaceValue() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    TenFrameAdditionBoard(
                        firstCount = 5,
                        secondCount = 5,
                        questionFa = "دو قاب را کامل کن و تعداد خانه‌های رنگی را پیدا کن.",
                        answerOptions = listOf(9, 10, 8),
                        showEquation = true,
                        enabled = true,
                        onSubmitNumber = {},
                    )
                }
            }
        }

        repeat(10) { index ->
            composeRule.onNodeWithContentDescription("خانهٔ ${(index + 1).let { it.toString().map { d -> if (d in '0'..'9') ('۰'.code + d - '0').toChar() else d }.joinToString("") }} از جدول ده‌خانه‌ای")
                .assert(hasStateDescription(if (index < 5) "آبی و پر" else "سبز و پر"))
        }
        composeRule.onNodeWithText("۵ + ۵ = ؟").assertIsDisplayed()
        composeRule.onNodeWithText("هر قاب پنج خانه دارد؛ قاب پر را یک‌جا پنج بشمار.").assertIsDisplayed()
    }
}
