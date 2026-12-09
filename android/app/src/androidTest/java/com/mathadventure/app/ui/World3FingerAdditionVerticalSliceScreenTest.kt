package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class World3FingerAdditionVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun page86RequiresOfflineHandsOnAndIntroducesSymbolsOnlyAfterFingerModel() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3FingerAdditionVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین با انگشت‌های واقعی را انجام دادم")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("دست اول، ۲ انگشت بالا").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("دست دوم، ۱ انگشت بالا").assertIsDisplayed()
        composeRule.onNodeWithText("هر دو دست را با هم بشمار.").assertIsDisplayed()
        composeRule.onAllNodesWithText("۲ + ۱ = ؟").assertCountEquals(0)
        composeRule.onNodeWithText("۲").performScrollTo().performClick()
        composeRule.onNodeWithText("هر دو دست را دوباره ببین و انگشت‌ها را یکی‌یکی بشمار.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("۳").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۲ + ۳ = ؟").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("علامت + می‌گوید دو مقدار را با هم ترکیب کن؛ علامت = رابطهٔ دو طرف را نشان می‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun page86CompletesGuidedPracticeAndTransferWithFreshAddends() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3FingerAdditionVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstSymbolStage()
        composeRule.onNodeWithText("۵").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۴ + ۲ = ؟").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("۶").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۵ + ۳ = ؟").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("۸").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("تکمیل‌شده: ۴ از ۴", substring = true)
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun progressiveHintsDoNotUnlockAnUnansweredAddition() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3FingerAdditionVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstSymbolStage()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("عدد دست اول و عدد دست دوم را جداگانه بخوان.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("علامت + یعنی دو مقدار را با هم ترکیب کن؛ حاصل را با انگشت‌ها بشمار.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
    }

    private fun enterFirstSymbolStage() {
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین با انگشت‌های واقعی را انجام دادم")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۳").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
    }
}
