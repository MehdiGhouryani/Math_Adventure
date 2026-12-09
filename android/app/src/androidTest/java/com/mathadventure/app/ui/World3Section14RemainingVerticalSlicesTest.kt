package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
        composeRule.setContent { MaterialTheme { Surface { World3Page98StencilSymmetryVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین تا کردن کاغذ و شابلون را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()

        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("محور تقارن").assertIsDisplayed()
        composeRule.onNodeWithText("محور عمودی در این پیش‌نمایش فرض طراحی اولیه است و هنوز با PDF رسمی تطبیق نشده است.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("خانهٔ داده‌شده، سطر ۱ ستون ۱").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۳ ستون ۶").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۱ ستون ۷").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۲ ستون ۶").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("از نو").performScrollTo().performClick()

        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۱ ستون ۷").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۲ ستون ۶").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۴ ستون ۵").performScrollTo().performClick()
        composeRule.onNodeWithText("درست است؛ خانه‌ها در همان ردیف و با فاصلهٔ برابر در سوی دیگر محور قرار گرفتند.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
    }
}
