package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class World3NumberBondsVerticalSliceScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun page90RequiresOfflineCountersAndCompletesTotalsSevenThroughTen() {
        composeRule.setContent { MaterialTheme { Surface { World3NumberBondsVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین ساخت جفت‌عددها با مهرهٔ واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        solvePairs(7)
        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        solvePairs(8)
        composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        solvePairs(9)
        composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        solvePairs(10)
        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("مجموعه‌های تکمیل‌شده: ۴ از ۴", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun allZeroRowsArePresentAndContinueWaitsForSubmission() {
        enterFirstBonds()
        composeRule.onNodeWithText("۰ + ۷ = ۷").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("از ردیف صفر شروع کن؛ همهٔ مهره‌ها اول در ظرف راست هستند.").performScrollTo().assertIsDisplayed()
        repeat(7) { moveOne() }
        composeRule.onNodeWithText("۷ + ۰ = ۷").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ثبت همهٔ جفت‌ها").performScrollTo().performClick()
        composeRule.onNodeWithText("درست است؛ همهٔ جفت‌ها از صفر تا عدد هدف و به ترتیب ثبت شدند.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
    }

    private fun enterFirstBonds() {
        composeRule.setContent { MaterialTheme { Surface { World3NumberBondsVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین ساخت جفت‌عددها با مهرهٔ واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
    }

    private fun moveOne() = composeRule.onNodeWithContentDescription("انتقال یک مهره به سمت چپ").performScrollTo().performClick()

    private fun solvePairs(total: Int) {
        repeat(total) { moveOne() }
        composeRule.onNodeWithText("ثبت همهٔ جفت‌ها").performScrollTo().performClick()
        composeRule.onNodeWithText("درست است؛ همهٔ جفت‌ها از صفر تا عدد هدف و به ترتیب ثبت شدند.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()
    }
}

@RunWith(AndroidJUnit4::class)
class World3GreenGridPatternVerticalSliceScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun page90RequiresOfflineGridPaperPracticeAndCompletesTheSixColumnCycle() {
        composeRule.setContent { MaterialTheme { Surface { World3GreenGridPatternVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین ساخت نوار سه‌ردیفه را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        enterRows(listOf(0),7); submit(); composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        enterRows(listOf(0,1,1),7); submit(); composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        enterRows(listOf(2,1,1),10); submit(); composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        enterRows(listOf(0,1,1,2,1,1),13); submit()
        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("الگوهای تکمیل‌شده: ۴ از ۴", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun selectionsCanBeCorrectedBeforeSubmissionAndHintsDoNotUnlockContinue() {
        composeRule.setContent { MaterialTheme { Surface { World3GreenGridPatternVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین ساخت نوار سه‌ردیفه را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("در شش ستون اول، خانهٔ سبز یک بار بالا، دو بار وسط و یک بار پایین آمده است.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("خانهٔ خالی ردیف وسط، ستون ۷").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("خانهٔ خالی ردیف بالا، ستون ۷").performScrollTo().performClick()
        composeRule.onNodeWithText("ثبت ادامهٔ الگو").performScrollTo().performClick()
        composeRule.onNodeWithText("درست است؛ جای خانه‌های سبز را به همان ترتیب ادامه دادی.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
    }

    private fun enterRows(rows: List<Int>, firstColumn: Int) {
        val labels = listOf("بالا","وسط","پایین")
        rows.forEachIndexed { index,row ->
            val column = (firstColumn + index).toString().map { if (it in '0'..'9') ('۰'.code + (it - '0')).toChar() else it }.joinToString("")
            composeRule.onNodeWithContentDescription("خانهٔ خالی ردیف " + labels[row] + "، ستون " + column)
                .performScrollTo().performClick()
        }
    }

    private fun submit() {
        composeRule.onNodeWithText("ثبت ادامهٔ الگو").performScrollTo().performClick()
        composeRule.onNodeWithText("درست است؛ جای خانه‌های سبز را به همان ترتیب ادامه دادی.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()
    }
}
