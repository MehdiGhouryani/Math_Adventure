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
class World3TallyAdditionVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun page87RequiresOfflineHandsOnAndOneSharedTallyPerTwoGroups() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3TallyAdditionVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین چوب‌خط و مهره را انجام دادم")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("گروه اول").assertIsDisplayed()
        composeRule.onNodeWithText("گروه دوم").assertIsDisplayed()
        composeRule.onAllNodesWithText("۴ + ۵ = ؟").assertCountEquals(0)
        val sharedIncrease = "افزودن یک نشانه به ردیف مجموع دو گروه"
        repeat(9) {
            composeRule.onNodeWithContentDescription(sharedIncrease).performScrollTo().performClick()
        }
        composeRule.onNodeWithText("ثبت مجموع دو گروه").performScrollTo().assertIsEnabled().performClick()
        composeRule.onNodeWithText("آفرین؛ دو گروه را درست با چوب‌خط جمع کردی.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۳ + ۴ = ؟").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun page87CompletesFourDigitalTalliesThenRequiresPhysicalNumberBondObservation() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3TallyAdditionVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstTallyStage()
        buildAndSubmitTally(9)
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۳ + ۴ = ؟").performScrollTo().assertIsDisplayed()
        buildAndSubmitTally(7)
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۵ + ۲ = ؟").performScrollTo().assertIsDisplayed()
        buildAndSubmitTally(7)
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۳ + ۵ = ؟").performScrollTo().assertIsDisplayed()
        buildAndSubmitTally(8)
        composeRule.onNodeWithText("ساخت عدد با دو رنگ مهره را انجام دادم")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("ساخت عدد با دو رنگ مهره را انجام دادم")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("تکمیل فعالیت‌های دیجیتال: ۴ از ۴", substring = true)
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ساخت عدد با مهره در انتقال: انجام شد", substring = true)
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun progressiveHintsDoNotUnlockAnIncorrectOrIncompleteTally() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3TallyAdditionVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstTallyStage()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("چوب‌خط‌های هر دو گروه را جداگانه بساز.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("پنج‌تایی را یک‌جا بشمار و سپس خط‌های باقی‌مانده را اضافه کن.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
    }

    private fun enterFirstTallyStage() {
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین چوب‌خط و مهره را انجام دادم")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
    }

    private fun buildAndSubmitTally(total: Int) {
        val sharedIncrease = "افزودن یک نشانه به ردیف مجموع دو گروه"
        repeat(total) {
            composeRule.onNodeWithContentDescription(sharedIncrease).performScrollTo().performClick()
        }
        composeRule.onNodeWithText("ثبت مجموع دو گروه").performScrollTo().assertIsEnabled().performClick()
    }
}
