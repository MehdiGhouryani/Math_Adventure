package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class World3Section14RemainingVerticalSlicesTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun page95RequiresHandsOnAndCompletesTheFirstTwoGroupAdditionTasks() {
        composeRule.setContent { MaterialTheme { Surface { World3Page95AdditionVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین ترکیب دو گروه با مهرهٔ واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ترکیب کامل شد؛ ثبت تعداد").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithText("ترکیب همه").performScrollTo().performClick()
        composeRule.onNodeWithText("ترکیب کامل شد؛ ثبت تعداد").performScrollTo().performClick()
        composeRule.onNodeWithText("درست است؛ دو گروه را یکی کردی و کل را شمردی.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۴ + ۲ = ؟").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("هر گروه را جداگانه بشمار.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
    }


    @Test
    fun page95CompletesAllFourAdditionCandidatesInTheirOwnStages() {
        composeRule.setContent { MaterialTheme { Surface { World3Page95AdditionVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین ترکیب دو گروه با مهرهٔ واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        repeat(4) { index ->
            val stage = index + 3
            composeRule.onNodeWithText("مرحلهٔ ${stage.toPersianDigits()} از ۷").assertIsDisplayed()
            composeRule.onNodeWithText("ترکیب همه").performScrollTo().performClick()
            composeRule.onNodeWithText("ترکیب کامل شد؛ ثبت تعداد").performScrollTo().performClick()
            composeRule.onNodeWithText("درست است؛ دو گروه را یکی کردی و کل را شمردی.").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()
        }

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("فعالیت‌های تکمیل‌شده: ۴ از ۴", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun page96SubtractionIntroducesMinusAfterTheRemovalModel() {
        composeRule.setContent { MaterialTheme { Surface { World3Page96SubtractionVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین برداشتن مهره‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onAllNodesWithText("−").assertCountEquals(0)
        composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۱").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۲").performScrollTo().performClick()
        composeRule.onNodeWithText("ثبت تعداد باقی‌مانده").performScrollTo().performClick()
        composeRule.onNodeWithText("درست است؛ تعداد باقی‌مانده را شمردی.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۸ − ۳ = ؟").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
    }


    @Test
    fun page96CompletesAllFourSubtractionCandidatesBeforeEvidenceReview() {
        composeRule.setContent { MaterialTheme { Surface { World3Page96SubtractionVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین برداشتن مهره‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        val removedCounts = listOf(2, 3, 2, 4)
        repeat(4) { index ->
            repeat(removedCounts[index]) {
                composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۱").performScrollTo().performClick()
            }
            composeRule.onNodeWithText("ثبت تعداد باقی‌مانده").performScrollTo().performClick()
            composeRule.onNodeWithText("درست است؛ تعداد باقی‌مانده را شمردی.").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()
        }

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("فعالیت‌های تکمیل‌شده: ۴ از ۴", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun page96MeasurementUsesEqualGapFreeUnitsAndIndependentTasks() {
        composeRule.setContent { MaterialTheme { Surface { World3Page96MeasurementVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین اندازه‌گیری با گیره‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("گیره‌های هم‌اندازه").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("۲").performScrollTo().performClick()
        composeRule.onNodeWithText("درست است؛ واحدها را پیوسته شمردی.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("۴").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()
        composeRule.onNodeWithText("۳").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()
        composeRule.onNodeWithText("۵").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("فعالیت‌های تکمیل‌شده: ۴ از ۴", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun page98KeepsTheProvisionalAxisVisibleAndAllowsCorrection() {
        composeRule.setContent { MaterialTheme { Surface(Modifier.width(320.dp)) { World3Page98StencilSymmetryVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین تا کردن کاغذ و شابلون را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("محور تقارن").performScrollTo()
        composeRule.onNodeWithContentDescription("محور تقارن").assertIsDisplayed()
        composeRule.onNodeWithText("محور عمودی در این پیش‌نمایش فرض طراحی اولیه است و هنوز با PDF رسمی تطبیق نشده است.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("خانهٔ داده‌شده، سطر ۱ ستون ۱").performScrollTo().assertIsDisplayed()

        tapSymmetryCell("خانهٔ آینه‌ای خالی، سطر ۳ ستون ۶")
        tapSymmetryCell("خانهٔ آینه‌ای خالی، سطر ۱ ستون ۷")
        tapSymmetryCell("خانهٔ آینه‌ای خالی، سطر ۲ ستون ۶")
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("از نو").performScrollTo().performClick()

        tapSymmetryCell("خانهٔ آینه‌ای خالی، سطر ۱ ستون ۷")
        tapSymmetryCell("خانهٔ آینه‌ای خالی، سطر ۲ ستون ۶")
        tapSymmetryCell("خانهٔ آینه‌ای خالی، سطر ۴ ستون ۵")
        composeRule.onNodeWithText("آفرین؛ خانه‌ها را با فاصلهٔ برابر در سوی دیگر محور گذاشتی.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
    }

    @Test
    fun page98CompletesAllFourCandidateReflectionsAndReviewsEvidence() {
        composeRule.setContent { MaterialTheme { Surface(Modifier.width(320.dp)) { World3Page98StencilSymmetryVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین تا کردن کاغذ و شابلون را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        val expectedByTask = listOf(
            listOf("سطر ۱ ستون ۷", "سطر ۲ ستون ۶", "سطر ۴ ستون ۵"),
            listOf("سطر ۱ ستون ۶", "سطر ۳ ستون ۷", "سطر ۵ ستون ۶", "سطر ۶ ستون ۵"),
            listOf("سطر ۱ ستون ۵", "سطر ۲ ستون ۷", "سطر ۳ ستون ۶", "سطر ۴ ستون ۵", "سطر ۶ ستون ۷"),
            listOf("سطر ۱ ستون ۷", "سطر ۲ ستون ۵", "سطر ۴ ستون ۶", "سطر ۵ ستون ۷", "سطر ۶ ستون ۵"),
        )
        expectedByTask.forEachIndexed { index, cells ->
            composeRule.onNodeWithText("مرحلهٔ ${(index + 3).toPersianDigits()} از ۷").assertIsDisplayed()
            composeRule.onNodeWithText("محور تقارن").performScrollTo()
            cells.forEach { coordinates ->
                tapSymmetryCell("خانهٔ آینه‌ای خالی، $coordinates")
            }
            composeRule.onNodeWithText("آفرین؛ خانه‌ها را با فاصلهٔ برابر در سوی دیگر محور گذاشتی.").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled().performClick()
        }
        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("نقش‌های تکمیل‌شده: ۴ از ۴", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("محور عمودی همچنان فرض طراحی اولیه است؛ پیش از تأیید محتوا باید با PDF رسمی و آموزگار تطبیق شود.")
            .performScrollTo().assertIsDisplayed()
    }

    private fun tapSymmetryCell(description: String) {
        val columnDigit = description.substringAfterLast("ستون ").firstOrNull()
        val column = columnDigit?.let { "۰۱۲۳۴۵۶۷۸۹".indexOf(it) }?.takeIf { it >= 0 } ?: 1
        composeRule.onNodeWithText("محور تقارن").performScrollTo()
        composeRule.onNodeWithContentDescription("شبکهٔ تقارن").performTouchInput {
            if (column >= 5) swipeLeft() else swipeRight()
        }
        composeRule.onNodeWithContentDescription(description)
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
    }
}
