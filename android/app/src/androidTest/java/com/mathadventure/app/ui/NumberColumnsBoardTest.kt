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
import com.mathadventure.app.core.learning.ActivityPrompt.NumberColumnItem
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NumberColumnsBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun buildsColumnsFromBottomAndSubmitsTallestColumnValue() {
        var selected: Int? = null
        val prompt = ActivityPrompt.NumberColumns(
            columns = listOf(
                NumberColumnItem("three", "عدد ۳", 3),
                NumberColumnItem("eight", "عدد ۸", 8),
                NumberColumnItem("five", "عدد ۵", 5),
            ),
            questionFa = "کدام ستون بلندتر است؟",
            answerOptions = listOf(3, 8, 5),
        )
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    NumberColumnsBoard(prompt, enabled = true, onSubmitNumber = { selected = it })
                }
            }
        }
        composeRule.onNodeWithContentDescription("ستون عدد ۸، ۸ خانهٔ رنگی").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("پاسخ عدد ۸").performClick()
        composeRule.runOnIdle { assertEquals(8, selected) }
    }
}
