package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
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
class World3NumberNineVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun offlineHandsOnMustBeAcknowledgedBeforeDigitalNumberConstruction() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3NumberNineVerticalSliceScreen(onExit = {})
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
        composeRule.onNodeWithText("دو گروه را در یک سینی مشترک ترکیب کن.").assertIsDisplayed()
    }

    @Test
    fun page81BuildsFivePlusFourLinksNineLeavesAndTransfersToFourPlusFive() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3NumberNineVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterVisualCombinationStage()
        composeRule.onNodeWithText("ترکیب همه").performScrollTo().performClick()
        composeRule.onNodeWithText("ترکیب کامل شد؛ ثبت تعداد").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onAllNodesWithContentDescription("برگ").assertCountEquals(9)
        composeRule.onNodeWithText("۸").performScrollTo().performClick()
        composeRule.onNodeWithText("برگ‌ها را دوباره بشمار و عددی را انتخاب کن که با تعدادشان برابر است.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("۹").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        repeat(9) { index ->
            val ordinal = (index + 1).toPersianDigits()
            composeRule.onNodeWithContentDescription("برگ شماره $ordinal").performScrollTo().performClick()
        }
        composeRule.onNodeWithText("۹ از ۹ برگ بررسی شده").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ترکیب همه").performScrollTo().performClick()
        composeRule.onNodeWithText("ترکیب کامل شد؛ ثبت تعداد").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("فعالیت‌های کامل‌شده: ۴ از ۴", substring = true)
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun guidedNineLeafCountingSupportsUndoAndResetBeforeCompletion() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3NumberNineVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterGuidedCountStage()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("از هر برگ که دوست داری شروع کن؛ با هر لمس، یک برگ تازه را می‌شماری.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("به نشانه‌های برگ‌های شمرده‌شده نگاه کن؛ هر برگ باید دقیقاً یک‌بار لمس شود.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("۰ از ۹ برگ بررسی شده").performScrollTo()
        composeRule.onNodeWithContentDescription("برگ شماره ۱").performScrollTo().performClick()
        composeRule.onNodeWithText("۱ از ۹ برگ بررسی شده").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithContentDescription("بازگرداندن آخرین لمس").performScrollTo().performClick()
        composeRule.onNodeWithText("۰ از ۹ برگ بررسی شده").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("شروع دوباره").assertIsNotEnabled()

        composeRule.onNodeWithContentDescription("برگ شماره ۲").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("برگ شماره ۳").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("شروع دوباره").performScrollTo().performClick()
        composeRule.onNodeWithText("۰ از ۹ برگ بررسی شده").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
    }

    @Test
    fun progressiveHintsDoNotUnlockNumberNineActivities() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3NumberNineVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterVisualCombinationStage()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("اول پنج مهره را در یک گروه و چهار مهرهٔ دیگر را در گروه دوم ببین.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("هر دو گروه را به سینی مشترک منتقل کن؛ پس از ترکیب، همهٔ مهره‌ها را یک‌جا بشمار.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
    }

    private fun enterGuidedCountStage() {
        enterVisualCombinationStage()
        composeRule.onNodeWithText("ترکیب همه").performScrollTo().performClick()
        composeRule.onNodeWithText("ترکیب کامل شد؛ ثبت تعداد").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("۹").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
    }

    private fun enterVisualCombinationStage() {
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین با مهره‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
    }
}
