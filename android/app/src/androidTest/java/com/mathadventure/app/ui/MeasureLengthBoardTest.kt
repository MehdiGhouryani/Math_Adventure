package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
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
class MeasureLengthBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun paperClipMeasurementShowsEqualUnitsAndSubmitsTheCountInRtl() {
        var selected: Int? = null
        val prompt = ActivityPrompt.MeasureLength(
            measuredUnits = 3,
            objectLabelFa = "نوار کاغذی",
            unitKind = "paper_clip",
            unitLabelFa = "گیرهٔ هم‌اندازه",
            questionFa = "نوار کاغذی را با گیره‌های هم‌اندازه اندازه بگیر.",
            answerOptions = listOf(2, 3, 4),
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme {
                    Surface {
                        MeasureLengthBoard(prompt, enabled = true, onSubmitCount = { selected = it })
                    }
                }
            }
        }
        composeRule.onNodeWithText("نوار کاغذی").assertExists()
        composeRule.onAllNodesWithContentDescription("گیرهٔ هم‌اندازه").assertCountEquals(3)
        composeRule.onNodeWithText("۳").performClick()
        composeRule.runOnIdle { assertEquals(3, selected) }
    }

    @Test
    fun linkingCubeUnitsKeepTheSameLengthAndDisabledAnswersStayDisabled() {
        val prompt = ActivityPrompt.MeasureLength(
            measuredUnits = 4,
            objectLabelFa = "مداد",
            unitKind = "linking_cube",
            unitLabelFa = "چینهٔ هم‌اندازه",
            questionFa = "طول مداد را با چینه‌های هم‌اندازه اندازه بگیر.",
            answerOptions = listOf(3, 4, 5),
        )
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    MeasureLengthBoard(prompt, enabled = false, onSubmitCount = {})
                }
            }
        }
        composeRule.onAllNodesWithContentDescription("چینهٔ هم‌اندازه").assertCountEquals(4)
        composeRule.onNodeWithText("۴").assertIsNotEnabled()
    }

    @Test
    fun eightSmallerUnitsCanRepresentTheSameLongerMeasurement() {
        var selected: Int? = null
        val prompt = ActivityPrompt.MeasureLength(
            measuredUnits = 8,
            objectLabelFa = "مداد",
            unitKind = "linking_cube",
            unitLabelFa = "چینهٔ کوچک و هم‌اندازه",
            questionFa = "همان مداد را با چینه‌های کوچک اندازه بگیر.",
            answerOptions = listOf(7, 8, 9),
        )
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    MeasureLengthBoard(prompt, enabled = true, onSubmitCount = { selected = it })
                }
            }
        }
        composeRule.onAllNodesWithContentDescription("چینهٔ کوچک و هم‌اندازه").assertCountEquals(8)
        composeRule.onNodeWithText("۸").performClick()
        composeRule.runOnIdle { assertEquals(8, selected) }
    }

}
