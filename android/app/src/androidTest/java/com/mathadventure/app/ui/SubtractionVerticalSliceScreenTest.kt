package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SubtractionVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun foundationStageRequiresConcreteRemovalBeforeContinuing() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    SubtractionVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("مأموریت سبد مهره‌ها").assertIsDisplayed()
        composeRule.onAllNodesWithText("−").assertCountEquals(0)
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        composeRule.onNodeWithText("ثبت تعداد باقی‌مانده").assertIsNotEnabled()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۱").performClick()
        composeRule.onNodeWithText("۱ از ۱ مهره برداشته شده · ۲ مهره مانده").assertIsDisplayed()
        composeRule.onNodeWithText("ثبت تعداد باقی‌مانده").assertIsEnabled()
        composeRule.onNodeWithText("ثبت تعداد باقی‌مانده").performClick()

        composeRule.onNodeWithText("درست است؛ از سه مهره، یکی برداشته شد و دو مهره ماند.").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
    }

    @Test
    fun visualModelAllowsRetryAndGatesProgressUntilRemainingCountIsCorrect() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    SubtractionVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۱").performClick()
        composeRule.onNodeWithText("ثبت تعداد باقی‌مانده").performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        composeRule.onNodeWithText("چند مهره در سینی مانده است؟").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("عدد ۱").performClick()
        composeRule.onNodeWithText("فقط مهره‌های بخش «باقی‌مانده» را بشمار.").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("عدد ۲").performClick()
        composeRule.onNodeWithText("دو مهره در سینی باقی مانده است.").assertIsDisplayed()
        composeRule.onAllNodesWithText("−").assertCountEquals(0)
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
    }

    @Test
    fun guidedPracticeAndTransferRequireTheirOwnIndependentAttempts() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    SubtractionVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۱").performClick()
        composeRule.onNodeWithText("ثبت تعداد باقی‌مانده").performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        composeRule.onNodeWithContentDescription("عدد ۲").performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        composeRule.onNodeWithText("برداشته شد").assertIsDisplayed()
        composeRule.onNodeWithText("باقی ماند").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onAllNodesWithText("−").assertCountEquals(0)

        composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۱").performClick()
        composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۲").performClick()
        composeRule.onNodeWithText("۲ از ۲ مهره برداشته شده · ۳ مهره مانده").assertIsDisplayed()
        composeRule.onNodeWithText("ثبت تعداد باقی‌مانده").performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        composeRule.onNodeWithText("چهار مهره روی میز بود. دو مهره برداشته شد؛ چند مهره روی میز باقی می‌ماند؟").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۱").performClick()
        composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۲").performClick()
        composeRule.onNodeWithText("۲ از ۲ مهره برداشته شده · ۲ مهره مانده").assertIsDisplayed()
        composeRule.onNodeWithText("ثبت تعداد باقی‌مانده").performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        composeRule.onNodeWithText("تجربهٔ عینی · برداشتن یک مهره از سه مهره").assertIsDisplayed()
        composeRule.onNodeWithText("بازنمایی دیداری · تشخیص دو مهرهٔ باقی‌مانده").assertIsDisplayed()
        composeRule.onNodeWithText("تمرین هدایت‌شده · برداشتن دو مهره از پنج مهره").assertIsDisplayed()
        composeRule.onNodeWithText("انتقال · برداشتن دو مهره از چهار مهره در موقعیت تازه").assertIsDisplayed()
    }
}
