package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.and
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.onNode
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
class World3TenFrameAdditionVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun page88RequiresPhysicalTenFrameAndNumeralWritingBeforeContinuing() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3TenFrameAdditionVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین دو قاب و نوشتن ۱۰ را انجام دادم")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۸").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۵").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۱۰").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("نوشتن ۱۰ را با مداد انجام دادم")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("نوشتن ۱۰ را با مداد انجام دادم")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("تکمیل فعالیت‌های دیجیتال: ۴ از ۴", substring = true)
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("نوشتن ۱۰ با مداد: انجام شد")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("هیچ مفهوم ده‌تایی و یکی در این پیش‌نمایش آموزش داده نمی‌شود.", substring = true)
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun page88VisualModelIsBlueThenGreenWithoutEquationAndLaterStageIntroducesSymbols() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3TenFrameAdditionVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstVisualStage()
        composeRule.onNode(
            hasContentDescription("خانهٔ ۱ از جدول ده‌خانه‌ای") and hasStateDescription("آبی و پر")
        ).assertIsDisplayed()
        composeRule.onNode(
            hasContentDescription("خانهٔ ۲ از جدول ده‌خانه‌ای") and hasStateDescription("سبز و پر")
        ).assertIsDisplayed()
        composeRule.onNode(
            hasContentDescription("خانهٔ ۸ از جدول ده‌خانه‌ای") and hasStateDescription("سبز و پر")
        ).assertIsDisplayed()
        composeRule.onNode(
            hasContentDescription("خانهٔ ۹ از جدول ده‌خانه‌ای") and hasStateDescription("خالی")
        ).assertIsDisplayed()
        composeRule.onAllNodesWithText("۱ + ۷ = ؟").assertCountEquals(0)

        composeRule.onNodeWithText("۷").performScrollTo().performClick()
        composeRule.onNodeWithText("از خانهٔ اول دوباره شروع کن؛ خانه‌های سبز باید بلافاصله بعد از آبی‌ها باشند.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("۸").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۲ + ۳ = ؟").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun progressiveHintsDoNotUnlockAnUnansweredTenFrameActivity() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3TenFrameAdditionVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstVisualStage()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("اول تعداد خانه‌های آبی را جدا ببین.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("سبزها درست بعد از آبی‌ها می‌آیند؛ همهٔ خانه‌های رنگی را بشمار.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
    }

    @Test
    fun twoFullFramesShowTenWithoutTensAndOnesLanguage() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    TenFrameAdditionBoard(
                        firstCount = 5,
                        secondCount = 5,
                        questionFa = "وقتی هر دو قاب پنج‌خانه‌ای پر شوند، چند خانه رنگی داریم؟",
                        answerOptions = listOf(9, 10, 11),
                        showEquation = true,
                        enabled = true,
                        onSubmitNumber = {},
                    )
                }
            }
        }

        composeRule.onNode(
            hasContentDescription("خانهٔ ۵ از جدول ده‌خانه‌ای") and hasStateDescription("آبی و پر")
        ).assertIsDisplayed()
        composeRule.onNode(
            hasContentDescription("خانهٔ ۶ از جدول ده‌خانه‌ای") and hasStateDescription("سبز و پر")
        ).assertIsDisplayed()
        composeRule.onNode(
            hasContentDescription("خانهٔ ۱۰ از جدول ده‌خانه‌ای") and hasStateDescription("سبز و پر")
        ).assertIsDisplayed()
        composeRule.onNodeWithText("۵ + ۵ = ؟").assertIsDisplayed()
        composeRule.onAllNodesWithText("ده‌تایی").assertCountEquals(0)
        composeRule.onAllNodesWithText("یکی").assertCountEquals(0)
    }

    private fun enterFirstVisualStage() {
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین دو قاب و نوشتن ۱۰ را انجام دادم")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
    }
}
