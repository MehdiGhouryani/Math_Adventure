package com.mathadventure.app.ui

import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StoryManipulationVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun page30RequiresIndividualMovesAndRechecksTheStoryGateAfterUndoAndReset() {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(density = 1f, fontScale = 1.25f),
            ) {
                MaterialTheme {
                    Surface(Modifier.width(320.dp)) {
                        StoryManipulationVerticalSliceScreen(onExit = {})
                    }
                }
            }
        }

        val combineOption = "+، گروه تازه به گروه اول می‌پیوندد"
        val removeOption = "−، یک پرنده از گروه دور می‌شود"

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۱").assertIsDisplayed()
        composeRule.onNodeWithText("کدام مدل این پیوستن را نشان می‌دهد؟").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithContentDescription(combineOption).assertCountEquals(0)
        composeRule.onAllNodesWithContentDescription(removeOption).assertCountEquals(0)
        composeRule.onNodeWithText("ترکیب کامل شد؛ ثبت تعداد").performScrollTo().assertIsNotEnabled()
        composeRule.onAllNodesWithText("ترکیب همه").assertCountEquals(0)

        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("به واژهٔ «پیوست» در داستان توجه کن؛ گروه دوم باید به گروه اول برسد.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("هر سه مهره را به سینی مشترک منتقل کن؛ سپس گزینهٔ پیوستن را انتخاب کن.")
            .performScrollTo().assertIsDisplayed()

        moveToSharedTray("گروه اول، مهرهٔ شماره ۱")
        composeRule.onAllNodesWithText("گروه دیگر").assertCountEquals(0)
        moveToSharedTray("گروه اول، مهرهٔ شماره ۲")
        moveToSharedTray("گروه دوم، مهرهٔ شماره ۱")

        composeRule.onNodeWithText("ترکیب کامل شد؛ ثبت تعداد").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription(removeOption).performScrollTo().assertIsDisplayed()

        // Undo changes the object arrangement after submission; story choices must close again.
        composeRule.onNodeWithText("بازگردانی").performScrollTo().performClick()
        composeRule.onAllNodesWithContentDescription(combineOption).assertCountEquals(0)
        composeRule.onAllNodesWithContentDescription(removeOption).assertCountEquals(0)
        composeRule.onNodeWithText("ترکیب کامل شد؛ ثبت تعداد").performScrollTo().assertIsNotEnabled()

        // Reset must return every token to its original group and keep the gate closed.
        composeRule.onNodeWithText("بازنشانی").performScrollTo().performClick()
        composeRule.onNodeWithText("۰ از ۳ مهره در سینی مشترک").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithContentDescription(combineOption).assertCountEquals(0)

        moveToSharedTray("گروه اول، مهرهٔ شماره ۱")
        moveToSharedTray("گروه اول، مهرهٔ شماره ۲")
        moveToSharedTray("گروه دوم، مهرهٔ شماره ۱")
        composeRule.onNodeWithText("ترکیب کامل شد؛ ثبت تعداد").performScrollTo().performClick()

        composeRule.onNodeWithContentDescription(removeOption).performScrollTo().performClick()
        composeRule.onNodeWithText("داستان را دوباره ببین؛ پرندهٔ تازه به گروه پیوست یا از آن دور شد؟")
            .performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithContentDescription(combineOption).performScrollTo().performClick()
        composeRule.onNodeWithText("آفرین؛ دو گروه را به یک گروه مشترک تبدیل کردی و پیوستن را درست تشخیص دادی.")
            .performScrollTo().assertIsDisplayed()
    }

    private fun moveToSharedTray(description: String) {
        composeRule.onNodeWithContentDescription(description).performScrollTo().performClick()
        composeRule.onAllNodesWithText("گروه دیگر").assertCountEquals(0)
        composeRule.onAllNodesWithText("سینی مشترک")[0].performScrollTo().performClick()
    }
}
