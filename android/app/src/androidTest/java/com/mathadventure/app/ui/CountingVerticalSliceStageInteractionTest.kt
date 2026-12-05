package com.mathadventure.app.ui

import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CountingVerticalSliceStageInteractionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun visualModelStageRequiresCorrectQuantityChoiceBeforeContinuing() {
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    CountingVerticalSliceScreen(onExit = {}, initialStageIndex = 3)
                }
            }
        }

        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("عدد ۴").performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("خانه‌های پر و انگشتان را دوباره با هم مقایسه کن.").assertExists()

        composeRule.onNodeWithContentDescription("عدد ۵").performClick()
        composeRule.onNodeWithText("درست است؛ قاب و انگشتان هر دو مقدار پنج را نشان می‌دهند.").assertExists()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
    }

    @Test
    fun symbolStageRevealsPersianNumeralOnlyAfterCorrectChoice() {
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    CountingVerticalSliceScreen(onExit = {}, initialStageIndex = 4)
                }
            }
        }

        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("عدد ۴").performClick()
        composeRule.onNodeWithText("تعداد برگ‌ها را دوباره ببین و نماد مناسب را پیدا کن.").assertExists()
        composeRule.onNodeWithContentDescription("عدد ۵؛ پنج برگ در همه").assertDoesNotExist()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()

        composeRule.onNodeWithContentDescription("عدد ۵").performClick()
        composeRule.onNodeWithText("آفرین؛ نماد ۵ تعداد پنج برگ را نشان می‌دهد.").assertExists()
        composeRule.onNodeWithContentDescription("عدد ۵؛ پنج برگ در همه").assertExists()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
    }
}
