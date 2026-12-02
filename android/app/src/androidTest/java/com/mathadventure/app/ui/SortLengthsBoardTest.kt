package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mathadventure.app.core.learning.ActivityPrompt
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SortLengthsBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rtlBoardPreservesDisplayOrderAndRecordsShortestToLongestTapOrder() {
        val selected = mutableListOf<String>()
        val prompt = ActivityPrompt.SortLengths(
            items = listOf(
                ActivityPrompt.LengthSortItem("long", "چوب بلند", 4),
                ActivityPrompt.LengthSortItem("short", "چوب کوتاه", 1),
                ActivityPrompt.LengthSortItem("middle", "چوب میانه", 2),
            ),
            questionFa = "چوب‌ها را از کوتاه‌ترین به بلندترین مرتب کن؟",
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme {
                    Surface {
                        SortLengthsBoard(
                            prompt = prompt,
                            selectedIds = selected,
                            enabled = true,
                            onSelect = { selected += it },
                            onUndo = {},
                            onReset = {},
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("چوب کوتاه، ۱ خانهٔ هم‌اندازه").performClick()
        composeRule.onNodeWithContentDescription("چوب میانه، ۲ خانهٔ هم‌اندازه").performClick()
        composeRule.onNodeWithContentDescription("چوب بلند، ۴ خانهٔ هم‌اندازه").performClick()
        composeRule.runOnIdle {
            assertEquals(listOf("short", "middle", "long"), selected)
        }
    }

    @Test
    fun undoAndResetControlsInvokeTheirActions() {
        var undoCount = 0
        var resetCount = 0
        val prompt = ActivityPrompt.SortLengths(
            items = listOf(
                ActivityPrompt.LengthSortItem("long", "چوب بلند", 4),
                ActivityPrompt.LengthSortItem("short", "چوب کوتاه", 1),
                ActivityPrompt.LengthSortItem("middle", "چوب میانه", 2),
            ),
            questionFa = "چوب‌ها را از کوتاه‌ترین به بلندترین مرتب کن؟",
        )
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    SortLengthsBoard(
                        prompt = prompt,
                        selectedIds = listOf("short"),
                        enabled = true,
                        onSelect = {},
                        onUndo = { undoCount += 1 },
                        onReset = { resetCount += 1 },
                    )
                }
            }
        }
        composeRule.onNodeWithText("یک مرحله عقب").performClick()
        composeRule.onNodeWithText("شروع دوباره").performClick()
        composeRule.runOnIdle {
            assertEquals(1, undoCount)
            assertEquals(1, resetCount)
        }
    }
}
