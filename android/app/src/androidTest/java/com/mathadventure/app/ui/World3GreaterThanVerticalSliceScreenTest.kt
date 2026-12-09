package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class World3GreaterThanVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun offlineHandsOnMustBeAcknowledgedBeforeTheVisualModel() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3GreaterThanVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین با مهره‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()
        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("سه مهره را با پنج مهره مقایسه کن.").assertIsDisplayed()
    }

    @Test
    fun page80ReviewsEqualityBeforeIntroducingGreaterThanAndCompletesTransfer() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3GreaterThanVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterVisualModelAndIdentifyLargerGroup()
        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("اول نشانهٔ مساویِ آشنا را مرور کنیم.").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("نماد مساوی").performScrollTo().performClick()
        composeRule.onNodeWithText("حالا نشانهٔ > را بشناس").assertIsEnabled().performClick()

        composeRule.onNodeWithText("۵ مهره در سمت چپ و ۳ مهره در سمت راست قرار دارد.").assertIsDisplayed()
        composeRule.onNodeWithText("۵ و ۳ برابرند").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("<").assertCountEquals(0)
        composeRule.onAllNodesWithText("≠").assertCountEquals(0)

        composeRule.onNodeWithText("۵ و ۳ برابرند").performScrollTo().performClick()
        composeRule.onNodeWithText("دو مقدار را دوباره مقایسه کن؛ جهت دهانهٔ باز نشانه را بررسی کن.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("۵ از ۳ بیشتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("نوک نشانه به ۳ اشاره می‌کند و دهانهٔ باز آن رو به ۵ است.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("کدام نشانه رابطهٔ ۷ و ۴ را درست نشان می‌دهد؟").assertIsDisplayed()
        composeRule.onNodeWithText("۷ و ۴ برابرند").performScrollTo().performClick()
        composeRule.onNodeWithText("رابطه را از مقدار سمت چپ به مقدار سمت راست بررسی کن و دوباره نشانه را انتخاب کن.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("۷ از ۴ بیشتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("برای خواندن رابطهٔ تعداد دو جعبه، کدام نشانه مناسب است؟").assertIsDisplayed()
        composeRule.onNodeWithText("۶ از ۲ بیشتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("تمرین‌های کامل‌شده: ۵ از ۵", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun pairingCannotBeSubmittedUntilEveryMemberOfTheSmallerGroupHasAPair() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3GreaterThanVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterStageThree()
        composeRule.onNodeWithText("ثبت مقایسه").performScrollTo().assertIsNotEnabled()
        pairThreeMembers()
        composeRule.onNodeWithText("ثبت مقایسه").performScrollTo().assertIsEnabled()
        composeRule.onNodeWithText("ثبت مقایسه").performScrollTo().performClick()
        composeRule.onNodeWithText("گروه سه‌تایی بیشتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("گروه پنج‌تایی بیشتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
    }


    @Test
    fun changingFromEqualityReviewToGreaterThanResetsTheStageContentScroll() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3GreaterThanVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterVisualModelAndIdentifyLargerGroup()
        composeRule.onNodeWithContentDescription("نماد مساوی").performScrollTo().performClick()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("حالا نشانهٔ > را بشناس").performClick()

        composeRule.onNodeWithText("۵ مهره در سمت چپ و ۳ مهره در سمت راست قرار دارد.")
            .assertIsDisplayed()
    }

    @Test
    fun twoProgressiveHintsDoNotUnlockAnUnansweredSymbolChoice() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3GreaterThanVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterVisualModelAndIdentifyLargerGroup()
        composeRule.onNodeWithContentDescription("نماد مساوی").performScrollTo().performClick()
        composeRule.onNodeWithText("حالا نشانهٔ > را بشناس").performClick()

        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("اول دو عدد را بخوان و مشخص کن کدام مقدار بیشتر است.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("دهانهٔ باز نشانه به طرف عدد بزرگ‌تر و نوک آن به طرف عدد کوچک‌تر است.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
    }

    private fun enterStageThree() {
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین با مهره‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
    }

    private fun enterVisualModelAndIdentifyLargerGroup() {
        enterStageThree()
        pairThreeMembers()
        composeRule.onNodeWithText("ثبت مقایسه").performScrollTo().performClick()
        composeRule.onNodeWithText("گروه پنج‌تایی بیشتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
    }

    private fun pairThreeMembers() {
        repeat(3) { index ->
            val ordinal = (index + 1).toPersianDigits()
            composeRule.onNodeWithContentDescription("سه مهره، $ordinal").performScrollTo().performClick()
            composeRule.onNodeWithContentDescription("پنج مهره، $ordinal").performScrollTo().performClick()
        }
    }
}
