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
class World3LessThanVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun offlineHandsOnMustBeAcknowledgedBeforeDigitalPairing() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3LessThanVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onAllNodesWithText("<").assertCountEquals(0)
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onAllNodesWithText("<").assertCountEquals(0)
        composeRule.onNodeWithText("تمرین با مهره‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()
        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("سه مهره را با شش مهره مقایسه کن.").assertIsDisplayed()
        composeRule.onAllNodesWithText("<").assertCountEquals(0)
    }

    @Test
    fun page82IntroducesLessThanOnlyAfterTheVisualModelAndCompletesTransfer() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3LessThanVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterSymbolStage()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("کدام نشانه نشان می‌دهد عدد سمت چپ از عدد سمت راست کوچک‌تر است؟")
            .assertIsDisplayed()
        composeRule.onNodeWithText("۴ از ۷ کوچک‌تر است").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("۴ از ۷ بزرگ‌تر است").performScrollTo().performClick()
        composeRule.onNodeWithText("دو مقدار را دوباره از چپ به راست بخوان و جهت دهانهٔ باز را بررسی کن.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("۴ از ۷ کوچک‌تر است").performScrollTo().performClick()
        composeRule.onNodeWithText("در نشانهٔ <، دهانهٔ باز به مقدار بزرگ‌تر و نوک به مقدار کوچک‌تر اشاره می‌کند.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("کدام نشانه رابطهٔ ۲ و ۸ را درست نشان می‌دهد؟").assertIsDisplayed()
        composeRule.onNodeWithText("۲ از ۸ بزرگ‌تر است").performScrollTo().performClick()
        composeRule.onNodeWithText("مقدارها را از چپ به راست بخوان و دوباره نشانه را انتخاب کن.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("۲ از ۸ کوچک‌تر است").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("برای مقایسهٔ تعداد دو سبد، کدام نشانه درست است؟").assertIsDisplayed()
        composeRule.onNodeWithText("۳ از ۵ کوچک‌تر است").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("فعالیت‌های کامل‌شده: ۴ از ۴", substring = true)
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun visualModelUsesVerbalRelationBeforeAnyComparisonSymbolAppears() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3LessThanVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterStageThree()
        pairThreeMembers()
        composeRule.onNodeWithText("ثبت مقایسه").performScrollTo().performClick()
        composeRule.onNodeWithText("گروه سه‌تایی بیشتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onAllNodesWithText("<").assertCountEquals(0)
        composeRule.onNodeWithText("گروه شش‌تایی بیشتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
        composeRule.onAllNodesWithText("<").assertCountEquals(0)
    }

    @Test
    fun progressiveHintsDoNotUnlockUnansweredLessThanChoices() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3LessThanVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterSymbolStage()
        composeRule.onNodeWithText("۴ از ۷ کوچک‌تر است").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("اول دو عدد را بخوان و مشخص کن کدام مقدار کوچک‌تر است.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("۴ کوچک‌تر از ۷ است؛ دهانهٔ باز نشانه باید رو به ۷ باشد.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
    }

    private fun enterStageThree() {
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین با مهره‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
    }

    private fun enterVisualModelAndCompletePairing() {
        enterStageThree()
        pairThreeMembers()
        composeRule.onNodeWithText("ثبت مقایسه").performScrollTo().performClick()
    }

    private fun enterSymbolStage() {
        enterVisualModelAndCompletePairing()
        composeRule.onNodeWithText("گروه شش‌تایی بیشتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()
    }

    private fun pairThreeMembers() {
        repeat(3) { index ->
            val ordinal = (index + 1).toPersianDigits()
            composeRule.onNodeWithContentDescription("سه مهره، $ordinal").performScrollTo().performClick()
            composeRule.onNodeWithContentDescription("شش مهره، $ordinal").performScrollTo().performClick()
        }
    }
}
