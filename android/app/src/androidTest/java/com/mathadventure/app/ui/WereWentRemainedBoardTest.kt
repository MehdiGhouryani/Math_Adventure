package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mathadventure.app.core.learning.ActivityPrompt
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WereWentRemainedBoardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun fillsWereWentRemainedSlotsAndSubmitsThemInStoryOrder() {
        var answer: String? = null
        var latestDraft: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    WereWentRemainedBoard(
                        prompt = ActivityPrompt.WereWentRemained(
                            storyTitleFa = "برگ‌های باغچه",
                            objectNameFa = "برگ",
                            objectAssetId = "leaf.token",
                            totalCount = 8,
                            wentCount = 3,
                            remainedCount = 5,
                            numberOptions = (0..10).toList(),
                            questionFa = "چند برگ بودند، چند برگ رفتند و چند برگ ماندند؟",
                        ),
                        enabled = true,
                        initialDraft = null,
                        onDraftChanged = { latestDraft = it },
                        onSubmitChoice = { answer = it },
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("قاب بودند؛ اشیای قابل‌شمارش").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("قاب رفتند؛ اشیای قابل‌شمارش").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("قاب ماندند؛ اشیای قابل‌شمارش").assertIsDisplayed()
        composeRule.onNodeWithText("؟ − ؟ = ؟").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("ثبت عدد ۸").performClick()
        composeRule.onNodeWithText("خانهٔ فعال: رفتند").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ثبت عدد ۳").performClick()
        composeRule.onNodeWithText("خانهٔ فعال: ماندند").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ثبت عدد ۵").performClick()
        composeRule.onNodeWithText("۸ − ۳ = ۵").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("انتخاب قاب رفتند").performClick()
        composeRule.onNodeWithContentDescription("ثبت عبارت تفریق").assertIsEnabled()
        composeRule.onNodeWithText("ثبت عبارت تفریق").performClick()

        composeRule.runOnIdle {
            assertEquals("8|3|5", answer)
            assertEquals("8|3|5", latestDraft)
        }
    }

    @Test
    fun allowsCorrectingTheWentAndRemainedSlotsBeforeSubmission() {
        var answer: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    WereWentRemainedBoard(
                        prompt = ActivityPrompt.WereWentRemained(
                            storyTitleFa = "مهره‌های بازی",
                            objectNameFa = "مهره",
                            objectAssetId = "bead.teal",
                            totalCount = 7,
                            wentCount = 2,
                            remainedCount = 5,
                            numberOptions = (0..10).toList(),
                            questionFa = "چند مهره بودند، چند مهره رفتند و چند مهره ماندند؟",
                        ),
                        enabled = true,
                        initialDraft = null,
                        onDraftChanged = {},
                        onSubmitChoice = { answer = it },
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("ثبت عدد ۷").performClick()
        composeRule.onNodeWithText("خانهٔ فعال: رفتند").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ثبت عدد ۵").performClick()
        composeRule.onNodeWithContentDescription("ثبت عدد ۲").performClick()
        composeRule.onNodeWithContentDescription("انتخاب قاب رفتند").performClick()
        composeRule.onNodeWithContentDescription("ثبت عدد ۲").performClick()
        composeRule.onNodeWithContentDescription("انتخاب قاب ماندند").performClick()
        composeRule.onNodeWithContentDescription("ثبت عدد ۵ در قاب ماندند").performClick()
        composeRule.onNodeWithText("ثبت عبارت تفریق").performClick()
        composeRule.runOnIdle { assertEquals("7|2|5", answer) }
    }
}
