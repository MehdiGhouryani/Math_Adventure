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
class World3NumberGridMirrorVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun offlinePaperFoldMustBeAcknowledgedBeforeDigitalReflection() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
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
        composeRule.onNodeWithContentDescription("خانهٔ داده‌شده، سطر ۱ ستون ۳")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun page83CompletesFourAuthoredHorizontalMirrorTasksAndReviewsEvidence() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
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
                Surface {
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
        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۵ ستون ۱")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("۵ از ۵ خانهٔ آینه‌ای انتخاب شد").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("همهٔ خانه‌ها انتخاب شده‌اند، اما شکل هنوز قرینه نیست؛ یک انتخاب را برگردان یا از نو شروع کن.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()

        composeRule.onNodeWithText("یک‌قدم عقب").performScrollTo().performClick()
        composeRule.onNodeWithText("۴ از ۵ خانهٔ آینه‌ای انتخاب شد").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۵ ستون ۴")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
    }

    @Test
    fun progressiveHintsDoNotUnlockAnIncompleteMirror() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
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
        descriptions.forEach { description ->
            composeRule.onNodeWithContentDescription(description).performScrollTo().performClick()
        }
    }
}
