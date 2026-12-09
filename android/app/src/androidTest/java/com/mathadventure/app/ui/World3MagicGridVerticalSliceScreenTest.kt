package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class World3MagicGridVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun page89RequiresOfflineNumberCardManipulationBeforeDigitalGrid() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3MagicGridVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین کارت‌های عددی و برگهٔ ۹×۹ را انجام دادم")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ردیف ۱، ستون ۲، خانهٔ خالیِ هدف")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ردیف ۱، ستون ۸، خانهٔ خالی")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ردیف ۷، ستون ۲، خانهٔ خالی")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ردیف ۹، ستون ۹، خانهٔ خالی")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun page89ProgressivelyReducesFourBlanksToOneAndSolvesEachTarget() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3MagicGridVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstMagicGrid()
        composeRule.onNodeWithContentDescription("پاسخ عدد ۹").performScrollTo().performClick()
        composeRule.onNodeWithText("این عدد با همهٔ قاعده‌ها سازگار نیست؛ ردیف، ستون و مربع را دوباره بررسی کن.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("پاسخ عدد ۲").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ردیف ۱، ستون ۸، خانهٔ خالیِ هدف")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("پاسخ عدد ۸").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ردیف ۷، ستون ۲، خانهٔ خالیِ هدف")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("پاسخ عدد ۴").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ردیف ۹، ستون ۹، خانهٔ خالیِ هدف")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("پاسخ عدد ۸").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("جدول‌های کامل‌شده: ۴ از ۴", substring = true)
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun magicGridRuleAndProgressiveHintsDoNotUnlockAnUnansweredTarget() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3MagicGridVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstMagicGrid()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("اول ردیف یا ستونی را پیدا کن که فقط یک خانهٔ خالی دارد.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("اگر ردیف و ستون کافی نبودند، مربع پررنگ ۳×۳ را بررسی کن.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()

        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
    }

    @Test
    fun mathLanguageStageStatesTheThreeIndependentNoRepeatRules() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3MagicGridVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstMagicGrid()
        composeRule.onNodeWithContentDescription("پاسخ عدد ۲").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("قانون: عددهای ۱ تا ۹ در هر ردیف، هر ستون و هر مربع ۳×۳ فقط یک بار می‌آیند.")
            .performScrollTo().assertIsDisplayed()
    }

    private fun enterFirstMagicGrid() {
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین کارت‌های عددی و برگهٔ ۹×۹ را انجام دادم")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
    }
}
