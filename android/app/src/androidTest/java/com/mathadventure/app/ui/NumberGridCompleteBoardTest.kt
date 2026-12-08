package com.mathadventure.app.ui

import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mathadventure.app.core.learning.ActivityPrompt
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NumberGridCompleteBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rendersNineByNineGridAndSubmitsMissingNumberAccessibly() {
        val blankColumns = (0..8).map { (it * 2) % 9 }
        val cells = buildList {
            for (row in 0..8) {
                for (column in 0..8) {
                    val value = ((row * 3 + row / 3 + column) % 9) + 1
                    add(if (column == blankColumns[row]) 0 else value)
                }
            }
        }
        var selected: Int? = null
        val prompt = ActivityPrompt.NumberGridComplete(
            cells = cells,
            targetCellIndex = blankColumns[0],
            questionFa = "عدد جاافتادهٔ ردیف اول را پیدا کن.",
            answerOptions = (1..9).toList(),
        )
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    NumberGridCompleteBoard(prompt, enabled = true, onSubmitNumber = { selected = it })
                }
            }
        }
        composeRule.onNodeWithContentDescription("ردیف ۱، ستون ۱، خانهٔ خالیِ هدف").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("پاسخ عدد ۱").performClick()
        composeRule.runOnIdle { assertEquals(1, selected) }
    }
    @Test
    fun magicGridSupportsSeveralMissingCellsAndHighlightsTheUniqueBoxTarget() {
        val blankIndices = setOf(1, 7, 55, 80)
        val cells = buildList {
            for (row in 0..8) {
                for (column in 0..8) {
                    val index = row * 9 + column
                    val value = ((row * 3 + row / 3 + column) % 9) + 1
                    add(if (index in blankIndices) 0 else value)
                }
            }
        }
        var selected: Int? = null
        val prompt = ActivityPrompt.NumberGridComplete(
            cells = cells,
            targetCellIndex = 1,
            questionFa = "در مربع پررنگِ بالا و چپ، عدد جاافتاده را پیدا کن.",
            answerOptions = (1..9).toList(),
            visualMode = "magic_grid_3x3",
        )
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    NumberGridCompleteBoard(prompt, enabled = true, onSubmitNumber = { selected = it })
                }
            }
        }

        composeRule.onNodeWithContentDescription("ردیف ۱، ستون ۲، خانهٔ خالیِ هدف").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ردیف ۱، ستون ۸، خانهٔ خالی").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ردیف ۷، ستون ۲، خانهٔ خالی").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("پاسخ عدد ۲").performClick()
        composeRule.runOnIdle { assertEquals(2, selected) }
    }

}
