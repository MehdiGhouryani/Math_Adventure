package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Page89VerticalSymmetryBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun verticalAxisKeepsRowsAndMirrorsCellsAtEqualDistance() {
        var lastSelected: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    SymmetryBoard(
                        rows = 7,
                        columns = 7,
                        axisOrientation = "vertical",
                        axisIndex = 3,
                        givenCells = listOf("r0c2", "r1c1"),
                        selectableCells = listOf("r0c4", "r1c5", "r0c5", "r2c6"),
                        selectionLimit = 2,
                        selectedCellIds = emptyList(),
                        enabled = true,
                        onSelectCell = { lastSelected = it },
                        onUndo = {},
                        onReset = {},
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("محور تقارن").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۱ ستون ۵").performClick()
        composeRule.runOnIdle { assertEquals("r0c4", lastSelected) }
        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۲ ستون ۶").performClick()
        composeRule.runOnIdle { assertEquals("r1c5", lastSelected) }
    }
}
