package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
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
class World3VerticalSymmetryVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun page89UsesVerticalCenterAxisAndRequiresOfflinePaperFold() {
        composeRule.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(Modifier.width(320.dp)) {
                        World3VerticalSymmetryVerticalSliceScreen(onExit = {})
                    }
                }
            }
        }

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین تا کردن روی خط عمودی را انجام دادم")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("محور تقارن").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("خانهٔ داده‌شده، سطر ۱ ستون ۳").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۱ ستون ۷")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun page89CompletesFourAuthoredVerticalMirrorTasks() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3VerticalSymmetryVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstMirrorTask()
        selectExpectedCells(
            "خانهٔ آینه‌ای خالی، سطر ۱ ستون ۵",
            "خانهٔ آینه‌ای خالی، سطر ۲ ستون ۶",
            "خانهٔ آینه‌ای خالی، سطر ۳ ستون ۵",
            "خانهٔ آینه‌ای خالی، سطر ۴ ستون ۷",
            "خانهٔ آینه‌ای خالی، سطر ۵ ستون ۶",
        )
        composeRule.onNodeWithText("درست است؛ خانه‌ها در همان ردیف و با فاصلهٔ برابر از محور عمودی قرار گرفتند.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        selectExpectedCells(
            "خانهٔ آینه‌ای خالی، سطر ۱ ستون ۷",
            "خانهٔ آینه‌ای خالی، سطر ۱ ستون ۵",
            "خانهٔ آینه‌ای خالی، سطر ۲ ستون ۶",
            "خانهٔ آینه‌ای خالی، سطر ۳ ستون ۷",
            "خانهٔ آینه‌ای خالی، سطر ۴ ستون ۵",
            "خانهٔ آینه‌ای خالی، سطر ۵ ستون ۷",
        )
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        selectExpectedCells(
            "خانهٔ آینه‌ای خالی، سطر ۱ ستون ۶",
            "خانهٔ آینه‌ای خالی، سطر ۲ ستون ۷",
            "خانهٔ آینه‌ای خالی، سطر ۲ ستون ۵",
            "خانهٔ آینه‌ای خالی، سطر ۳ ستون ۶",
            "خانهٔ آینه‌ای خالی، سطر ۴ ستون ۷",
            "خانهٔ آینه‌ای خالی، سطر ۴ ستون ۵",
            "خانهٔ آینه‌ای خالی، سطر ۵ ستون ۶",
        )
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        selectExpectedCells(
            "خانهٔ آینه‌ای خالی، سطر ۱ ستون ۷",
            "خانهٔ آینه‌ای خالی، سطر ۱ ستون ۵",
            "خانهٔ آینه‌ای خالی، سطر ۲ ستون ۶",
            "خانهٔ آینه‌ای خالی، سطر ۳ ستون ۷",
            "خانهٔ آینه‌ای خالی، سطر ۳ ستون ۵",
            "خانهٔ آینه‌ای خالی، سطر ۴ ستون ۶",
            "خانهٔ آینه‌ای خالی، سطر ۵ ستون ۷",
            "خانهٔ آینه‌ای خالی، سطر ۵ ستون ۵",
        )
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("شکل‌های کامل‌شده: ۴ از ۴", substring = true)
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun anIncorrectVerticalMirrorCellCanBeUndoneAndReplaced() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3VerticalSymmetryVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstMirrorTask()
        selectExpectedCells(
            "خانهٔ آینه‌ای خالی، سطر ۱ ستون ۵",
            "خانهٔ آینه‌ای خالی، سطر ۲ ستون ۶",
            "خانهٔ آینه‌ای خالی، سطر ۳ ستون ۵",
            "خانهٔ آینه‌ای خالی، سطر ۴ ستون ۷",
        )
        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۱ ستون ۷")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("همهٔ خانه‌ها انتخاب شده‌اند، اما شکل هنوز قرینه نیست؛ یک انتخاب را برگردان یا از نو شروع کن.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()

        composeRule.onNodeWithText("یک‌قدم عقب").performScrollTo().performClick()
        composeRule.onNodeWithText("۴ از ۵ خانهٔ آینه‌ای انتخاب شد").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۵ ستون ۶")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
    }

    @Test
    fun progressiveHintsDoNotUnlockAnIncompleteVerticalMirror() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World3VerticalSymmetryVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstMirrorTask()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("از خط میانی تا هر خانه چند خانه فاصله است؟")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("در همان ردیف، به همان اندازه از خط به سمت راست برو.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
    }

    private fun enterFirstMirrorTask() {
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین تا کردن روی خط عمودی را انجام دادم")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
    }

    private fun selectExpectedCells(vararg descriptions: String) {
        descriptions.forEach { description ->
            composeRule.onNodeWithContentDescription(description).performScrollTo().performClick()
        }
    }
}
