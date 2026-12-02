package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mathadventure.app.core.learning.ActivityPrompt
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CompareLengthsBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rtlBoardExposesBothMeasuredBarsAndSubmitsSelectedRelation() {
        var selected: String? = null
        val prompt = ActivityPrompt.CompareLengths(
            leftLengthUnits = 2,
            rightLengthUnits = 4,
            leftLabelFa = "نوار آبی",
            rightLabelFa = "نوار سبز",
            questionFa = "کدام نوار بلندتر است؟",
            answerOptions = listOf("left_longer", "right_longer", "equal"),
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme {
                    Surface {
                        CompareLengthsBoard(prompt, enabled = true, onSelect = { selected = it })
                    }
                }
            }
        }
        composeRule.onNodeWithContentDescription("نوار آبی، ۲ واحد هم‌اندازه").assertExists()
        composeRule.onNodeWithContentDescription("نوار سبز، ۴ واحد هم‌اندازه").assertExists()
        composeRule.onNodeWithText("نوار دوم بلندتر است").performClick()
        composeRule.runOnIdle { assertEquals("right_longer", selected) }
    }

    @Test
    fun answerTargetsRemainLargeAndDisabledAfterCompletion() {
        val prompt = ActivityPrompt.CompareLengths(
            leftLengthUnits = 3,
            rightLengthUnits = 3,
            leftLabelFa = "نوار اول",
            rightLabelFa = "نوار دوم",
            questionFa = "کدام نوار بلندتر است؟",
            answerOptions = listOf("left_longer", "right_longer", "equal"),
        )
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    CompareLengthsBoard(prompt, enabled = false, onSelect = {})
                }
            }
        }
        composeRule.onNodeWithText("دو نوار هم‌اندازه‌اند").assertExists()
        composeRule.onNodeWithText("نوار اول بلندتر است").assertIsNotEnabled()
    }
}
