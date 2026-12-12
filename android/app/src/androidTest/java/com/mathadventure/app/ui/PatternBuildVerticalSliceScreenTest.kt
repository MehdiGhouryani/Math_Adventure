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
class PatternBuildVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun section01PatternBuildRequiresFourOrderedSlotsAndSupportsUndoReset() {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(density = 1f, fontScale = 1.25f),
            ) {
                MaterialTheme {
                    Surface(Modifier.width(320.dp)) {
                        PatternBuildVerticalSliceScreen(onExit = {})
                    }
                }
            }
        }

        val incorrectFeedback = "به واحد برگ و ستاره نگاه کن؛ ترتیب قطعه‌ها را از آغاز بررسی کن."
        val correctFeedback = "آفرین؛ واحد برگ و ستاره را دو بار به ترتیب ساختی."

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۱").assertIsDisplayed()
        composeRule.onNodeWithText("قطعه‌ها را از روی واحد برگ و ستاره بچین.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("واحد تکرار:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("جایگاه‌های الگو: ۰ از ۴").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("جایگاه ۱: خالی").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("جایگاه ۴: خالی").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("قطعهٔ قلب شمارهٔ ۱").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ثبت الگو").performScrollTo().assertIsNotEnabled()

        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("دو قطعهٔ نخست را با هم ببین؛ این یک واحد است.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("واحد را به همان ترتیب دوباره بچین: برگ، سپس ستاره.")
            .performScrollTo().assertIsDisplayed()

        // A grouped ordering is incorrect even though it uses the right number of leaves and stars.
        placeTile("قطعهٔ برگ شمارهٔ ۱")
        placeTile("قطعهٔ برگ شمارهٔ ۲")
        placeTile("قطعهٔ ستاره شمارهٔ ۱")
        placeTile("قطعهٔ ستاره شمارهٔ ۲")
        composeRule.onNodeWithText("ثبت الگو").performScrollTo().performClick()
        composeRule.onNodeWithText(incorrectFeedback).performScrollTo().assertIsDisplayed()

        // Reset clears both the draft and incorrect feedback.
        composeRule.onNodeWithContentDescription("شروع دوبارهٔ چیدن الگو").performScrollTo().performClick()
        composeRule.onNodeWithText("جایگاه‌های الگو: ۰ از ۴").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText(incorrectFeedback).assertCountEquals(0)

        // Undo the second leaf, then build the exact repeating unit in the correct order.
        placeTile("قطعهٔ برگ شمارهٔ ۱")
        placeTile("قطعهٔ برگ شمارهٔ ۲")
        composeRule.onNodeWithContentDescription("بازگرداندن آخرین قطعهٔ الگو").performScrollTo().performClick()
        placeTile("قطعهٔ ستاره شمارهٔ ۱")
        placeTile("قطعهٔ برگ شمارهٔ ۲")
        placeTile("قطعهٔ ستاره شمارهٔ ۲")
        composeRule.onNodeWithText("جایگاه‌های الگو: ۴ از ۴").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ثبت الگو").performScrollTo().performClick()
        composeRule.onNodeWithText(correctFeedback).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("جایگاه ۴: ستاره").performScrollTo().assertIsDisplayed()
    }

    private fun placeTile(description: String) {
        composeRule.onNodeWithContentDescription(description).performScrollTo().performClick()
    }
}
