package com.mathadventure.app.ui

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.Modifier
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
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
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
        }

        composeRule.onNodeWithContentDescription("قاب بودند؛ اشیای قابل‌شمارش").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("قاب رفتند؛ اشیای قابل‌شمارش").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("قاب ماندند؛ اشیای قابل‌شمارش").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("؟ − ؟ = ؟").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithContentDescription("ثبت عدد ۸").performScrollTo().performClick()
        composeRule.onNodeWithText("خانهٔ فعال: رفتند").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ثبت عدد ۳").performScrollTo().performClick()
        composeRule.onNodeWithText("خانهٔ فعال: ماندند").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ثبت عدد ۵").performScrollTo().performClick()
        composeRule.onNodeWithText("۸ − ۳ = ۵").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("انتخاب قاب رفتند").performScrollTo().performClick()
        composeRule.onNodeWithText("ثبت عبارت تفریق").performScrollTo().assertIsEnabled()
        composeRule.onNodeWithText("ثبت عبارت تفریق").performScrollTo().performClick()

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
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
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
        }

        composeRule.onNodeWithContentDescription("ثبت عدد ۷").performScrollTo().performClick()
        composeRule.onNodeWithText("خانهٔ فعال: رفتند").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ثبت عدد ۵").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("ثبت عدد ۲").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("انتخاب قاب رفتند").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("ثبت عدد ۲").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("انتخاب قاب ماندند").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("ثبت عدد ۵").performScrollTo().performClick()
        composeRule.onNodeWithText("ثبت عبارت تفریق").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals("7|2|5", answer) }
    }

    @Test
    fun restoresLateLoadedStoryDraftAndSelectsTheFirstMissingFrame() {
        composeRule.setContent {
            var initialDraft by remember { mutableStateOf<String?>(null) }
            MaterialTheme {
                Surface {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        Button(onClick = { initialDraft = "8|3|x" }) { Text("بازیابی وضعیت") }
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
                            initialDraft = initialDraft,
                            onDraftChanged = {},
                            onSubmitChoice = {},
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("بازیابی وضعیت").performClick()
        composeRule.onNodeWithText("خانهٔ فعال: ماندند").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("ثبت عدد ۵").performScrollTo().performClick()
        composeRule.onNodeWithText("۸ − ۳ = ۵").performScrollTo().assertIsDisplayed()
    }

}
