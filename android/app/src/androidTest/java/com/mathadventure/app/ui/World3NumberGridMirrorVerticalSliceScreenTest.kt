package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class World3NumberGridMirrorVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun offlinePaperFoldMustBeAcknowledgedBeforeDigitalReflection() {
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(320.dp)) {
                    World3NumberGridMirrorVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین تا کردن کاغذ را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()
        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("برای دیدن همهٔ خانه‌ها، شبکه را به چپ و راست بکش.")
            .assertIsDisplayed()
        composeRule.onNodeWithContentDescription("شبکهٔ تقارن").assert(hasScrollAction())
        composeRule.onNodeWithContentDescription("خانهٔ داده‌شده، سطر ۱ ستون ۳")
            .performScrollTo()
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun page83CompletesFourAuthoredHorizontalMirrorTasksAndReviewsEvidence() {
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(320.dp)) {
                    World3NumberGridMirrorVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstMirrorTask()
        selectExpectedCells(
            "خانهٔ آینه‌ای خالی، سطر ۷ ستون ۳",
            "خانهٔ آینه‌ای خالی، سطر ۷ ستون ۵",
            "خانهٔ آینه‌ای خالی، سطر ۶ ستون ۲",
            "خانهٔ آینه‌ای خالی، سطر ۶ ستون ۶",
            "خانهٔ آینه‌ای خالی، سطر ۵ ستون ۴",
        )
        composeRule.onNodeWithText("۵ از ۵ خانهٔ آینه‌ای انتخاب شد").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("درست است؛ خانه‌های انتخاب‌شده در همان ستون و با فاصلهٔ برابر، نیمهٔ دیگر شکل را می‌سازند.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        selectExpectedCells(
            "خانهٔ آینه‌ای خالی، سطر ۷ ستون ۲",
            "خانهٔ آینه‌ای خالی، سطر ۶ ستون ۳",
            "خانهٔ آینه‌ای خالی، سطر ۶ ستون ۵",
            "خانهٔ آینه‌ای خالی، سطر ۵ ستون ۴",
        )
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        selectExpectedCells(
            "خانهٔ آینه‌ای خالی، سطر ۷ ستون ۴",
            "خانهٔ آینه‌ای خالی، سطر ۶ ستون ۲",
            "خانهٔ آینه‌ای خالی، سطر ۶ ستون ۶",
            "خانهٔ آینه‌ای خالی، سطر ۵ ستون ۳",
            "خانهٔ آینه‌ای خالی، سطر ۵ ستون ۵",
        )
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        selectExpectedCells(
            "خانهٔ آینه‌ای خالی، سطر ۷ ستون ۲",
            "خانهٔ آینه‌ای خالی، سطر ۷ ستون ۶",
            "خانهٔ آینه‌ای خالی، سطر ۶ ستون ۳",
            "خانهٔ آینه‌ای خالی، سطر ۵ ستون ۴",
        )
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("شکل‌های کامل‌شده: ۴ از ۴", substring = true)
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun anIncorrectMirrorCellCanBeUndoneAndReplaced() {
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(320.dp)) {
                    World3NumberGridMirrorVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstMirrorTask()
        selectExpectedCells(
            "خانهٔ آینه‌ای خالی، سطر ۷ ستون ۳",
            "خانهٔ آینه‌ای خالی، سطر ۷ ستون ۵",
            "خانهٔ آینه‌ای خالی، سطر ۶ ستون ۲",
            "خانهٔ آینه‌ای خالی، سطر ۶ ستون ۶",
        )
        tapSymmetryCell("خانهٔ آینه‌ای خالی، سطر ۵ ستون ۱")
        composeRule.onNodeWithText("۵ از ۵ خانهٔ آینه‌ای انتخاب شد").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("همهٔ خانه‌ها انتخاب شده‌اند، اما شکل هنوز قرینه نیست؛ یک انتخاب را برگردان یا از نو شروع کن.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()

        composeRule.onNodeWithText("یک‌قدم عقب").performScrollTo().performClick()
        composeRule.onNodeWithText("۴ از ۵ خانهٔ آینه‌ای انتخاب شد").performScrollTo().assertIsDisplayed()
        tapSymmetryCell("خانهٔ آینه‌ای خالی، سطر ۵ ستون ۴")
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
    }

    @Test
    fun progressiveHintsDoNotUnlockAnIncompleteMirror() {
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(320.dp)) {
                    World3NumberGridMirrorVerticalSliceScreen(onExit = {})
                }
            }
        }

        enterFirstMirrorTask()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("برای هر خانه، فاصله‌اش تا خط میانی را ببین.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("جفت آن در همان ستون و با فاصلهٔ برابر در سوی دیگر قرار می‌گیرد.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
    }

    private fun enterFirstMirrorTask() {
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین تا کردن کاغذ را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
    }

    private fun selectExpectedCells(vararg descriptions: String) {
        // The cell grid scrolls horizontally inside the lesson's vertical scroller.
        // Bring the outer lesson to the board first; cell-level scrolling then handles X only.
        composeRule.onNodeWithText("محور تقارن").performScrollTo()
        descriptions.forEach(::tapSymmetryCell)
    }

    private fun tapSymmetryCell(description: String) {
        val columnDigit = description.substringAfterLast("ستون ").firstOrNull()
        val column = columnDigit?.let { "۰۱۲۳۴۵۶۷۸۹".indexOf(it) }?.takeIf { it >= 0 } ?: 1
        composeRule.onNodeWithText("محور تقارن").performScrollTo()
        composeRule.onNodeWithContentDescription("شبکهٔ تقارن").performTouchInput {
            if (column >= 5) swipeLeft() else swipeRight()
        }
        composeRule.onNodeWithContentDescription(description)
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
    }
}
