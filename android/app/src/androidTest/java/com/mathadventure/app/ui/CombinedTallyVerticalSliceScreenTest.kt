package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CombinedTallyVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun page30CombinedTallyBuildsOneSharedTallyForBothGroups() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    CombinedTallyVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("سمت چپ").assertIsDisplayed()
        composeRule.onNodeWithText("سمت راست").assertIsDisplayed()

        val sharedIncrease = "افزودن یک نشانه به ردیف مجموع دو گروه"
        repeat(4) {
            composeRule.onNodeWithContentDescription(sharedIncrease).performScrollTo().performClick()
        }
        composeRule.onNodeWithText("ثبت مجموع دو گروه").performScrollTo().assertIsNotEnabled()
        composeRule.onAllNodesWithContentDescription(
            "افزودن یک نشانه به ردیف سمت چپ",
        ).assertCountEquals(0)
        composeRule.onAllNodesWithContentDescription(
            "افزودن یک نشانه به ردیف سمت راست",
        ).assertCountEquals(0)

        composeRule.onNodeWithContentDescription(sharedIncrease).performScrollTo().performClick()
        composeRule.onNodeWithText("ثبت مجموع دو گروه").performScrollTo().assertIsEnabled().performClick()
        composeRule.onNodeWithText(
            "درست است؛ یک چوب‌خط برای مجموع دو گروه ساختی.",
        ).performScrollTo().assertIsDisplayed()
    }
}
