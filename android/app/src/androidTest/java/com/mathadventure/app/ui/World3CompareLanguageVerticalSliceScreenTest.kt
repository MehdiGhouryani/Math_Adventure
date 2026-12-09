package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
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
class World3CompareLanguageVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun offlineHandsOnStageMustBeAcknowledgedBeforeDigitalComparison() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3CompareLanguageVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین با مهره‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("تمرین واقعی انجام شد").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()
        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("کدام گروه مهرهٔ بیشتری دارد؟").assertIsDisplayed()
    }

    @Test
    fun page79ComparesBothDirectionsAndEqualityWithVerbalChoicesOnly() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3CompareLanguageVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstDigitalComparison()
        pairGroups("گروه چپ", "گروه راست", 3)
        composeRule.onNodeWithText("گروه چپ بیشتر و گروه راست کمتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("یک بار دیگر جفت‌ها را نگاه کن؛ کدام واژه با مهره‌های بدون جفت هماهنگ است؟")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("تمرین دیداری بعدی").assertIsNotEnabled()
        composeRule.onNodeWithText("گروه راست بیشتر و گروه چپ کمتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("تمرین دیداری بعدی").assertIsEnabled().performClick()

        pairGroups("گروه چپ", "گروه راست", 3)
        composeRule.onNodeWithText("گروه چپ بیشتر و گروه راست کمتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        pairGroups("گروه چپ", "گروه راست", 4)
        composeRule.onNodeWithText("دو گروه برابرند").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        pairGroups("سبد مهره‌ها", "جعبهٔ مهره‌ها", 2)
        composeRule.onNodeWithText("گروه راست بیشتر و گروه چپ کمتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        pairGroups("مهره‌های روی میز", "مهره‌های در جعبه", 4)
        composeRule.onNodeWithText("گروه چپ بیشتر و گروه راست کمتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("تمرین‌های کامل‌شده: ۵ از ۵", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("این یک پیش‌نمایش QA مستقل است؛ Room، Pilot Pack، Progress و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }


    @Test
    fun incompletePairingCannotBeSubmittedAndAnUndonePairCanBeRebuilt() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3CompareLanguageVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstDigitalComparison()
        composeRule.onNodeWithText("ثبت مقایسه").performScrollTo().assertIsNotEnabled()

        repeat(2) { index ->
            val ordinal = (index + 1).toPersianDigits()
            composeRule.onNodeWithContentDescription("گروه چپ، $ordinal").performScrollTo().performClick()
            composeRule.onNodeWithContentDescription("گروه راست، $ordinal").performScrollTo().performClick()
        }
        composeRule.onNodeWithText("ثبت مقایسه").performScrollTo().assertIsNotEnabled()

        val thirdOrdinal = 3.toPersianDigits()
        composeRule.onNodeWithContentDescription("گروه چپ، $thirdOrdinal").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("گروه راست، $thirdOrdinal").performScrollTo().performClick()
        composeRule.onNodeWithText("ثبت مقایسه").performScrollTo().assertIsEnabled()

        composeRule.onAllNodesWithText("اصلاح")[0].performScrollTo().performClick()
        composeRule.onNodeWithText("ثبت مقایسه").performScrollTo().assertIsNotEnabled()

        // The first "اصلاح" control removes the first (left-group 1) pair above.
        // Rebuild that exact pair rather than toggling the still-paired third item.
        val rebuiltOrdinal = 1.toPersianDigits()
        composeRule.onNodeWithContentDescription("گروه چپ، $rebuiltOrdinal").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("گروه راست، $rebuiltOrdinal").performScrollTo().performClick()
        composeRule.onNodeWithText("ثبت مقایسه").performScrollTo().assertIsEnabled().performClick()
        composeRule.onNodeWithText("گروه راست بیشتر و گروه چپ کمتر است").performScrollTo().performClick()
        composeRule.onNodeWithText("تمرین دیداری بعدی").assertIsEnabled()
    }

    @Test
    fun progressiveHintsAppearOnRequestAndDoNotUnlockAnUnfinishedComparison() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3CompareLanguageVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstDigitalComparison()
        composeRule.onNodeWithText("تمرین دیداری بعدی").assertIsNotEnabled()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("از یک مهره در گروه چپ شروع کن و برای آن یک جفت در گروه راست پیدا کن.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("اگر پس از جفت‌کردن، مهره‌ای بدون جفت ماند، همان گروه مهرهٔ بیشتری دارد.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("تمرین دیداری بعدی").assertIsNotEnabled()
    }

    private fun enterFirstDigitalComparison() {
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین با مهره‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
    }

    private fun pairGroups(leftLabel: String, rightLabel: String, pairCount: Int) {
        repeat(pairCount) { index ->
            val ordinal = (index + 1).toPersianDigits()
            composeRule.onNodeWithContentDescription("$leftLabel، $ordinal").performScrollTo().performClick()
            composeRule.onNodeWithContentDescription("$rightLabel، $ordinal").performScrollTo().performClick()
        }
        composeRule.onNodeWithText("ثبت مقایسه").performScrollTo().performClick()
    }
}
