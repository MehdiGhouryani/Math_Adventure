package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class World2SymmetryVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun section6SymmetryLessonCompletesItsSevenStagesUsingVerticalMirrorCellsOnly() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World2SymmetryVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("راز دو سوی شکل").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین تا کردن روی محور را انجام دادم")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("محور تقارن").assertIsDisplayed()
        tapMirrorCell("خانهٔ آینه‌ای خالی، سطر ۱ ستون ۵")
        tapMirrorCell("خانهٔ آینه‌ای خالی، سطر ۲ ستون ۴")
        composeRule.onNodeWithText("خانه‌ها در همان ردیف و با فاصلهٔ برابر در دو سوی محور قرار گرفتند.", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        tapMirrorCell("خانهٔ آینه‌ای خالی، سطر ۳ ستون ۵")
        composeRule.onNodeWithText("تمرین ۲ از ۴").assertIsDisplayed()
        composeRule.onNodeWithText("خانه‌ها در همان ردیف و با فاصلهٔ برابر در دو سوی محور قرار گرفتند.", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("هر خانه را در همان ردیف خودش نگه دار.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("فاصلهٔ خانه از محور را بشمار و همان فاصله را در سوی دیگر بساز.")
            .performScrollTo()
            .assertIsDisplayed()
        tapMirrorCell("خانهٔ آینه‌ای خالی، سطر ۱ ستون ۵")
        tapMirrorCell("خانهٔ آینه‌ای خالی، سطر ۲ ستون ۴")
        tapMirrorCell("خانهٔ آینه‌ای خالی، سطر ۳ ستون ۵")
        composeRule.onNodeWithText("تمرین ۳ از ۴").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        tapMirrorCell("خانهٔ آینه‌ای خالی، سطر ۱ ستون ۴")
        tapMirrorCell("خانهٔ آینه‌ای خالی، سطر ۳ ستون ۵")
        tapMirrorCell("خانهٔ آینه‌ای خالی، سطر ۵ ستون ۴")
        composeRule.onNodeWithText("تمرین ۴ از ۴").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("دست‌ورزی با کاغذ و شابلون").assertIsDisplayed()
        composeRule.onNodeWithText("تمرین ۱؛ بازتاب خانه‌ها در محور عمودی").assertIsDisplayed()
        composeRule.onNodeWithText("تمرین ۲؛ بازتاب خانه‌ها در محور عمودی").assertIsDisplayed()
        composeRule.onNodeWithText("تمرین ۳؛ بازتاب خانه‌ها در محور عمودی").assertIsDisplayed()
        composeRule.onNodeWithText("تمرین ۴؛ بازتاب خانه‌ها در محور عمودی").assertIsDisplayed()
        composeRule.onNodeWithText("مرور این چهار شبکه به‌تنهایی نشانهٔ تسلط پایدار بر همهٔ موقعیت‌های تقارن نیست.")
            .performScrollTo()
            .assertIsDisplayed()
    }

    private fun tapMirrorCell(description: String) {
        composeRule.onNodeWithContentDescription(description)
            .performScrollTo()
            .performClick()
    }
}
