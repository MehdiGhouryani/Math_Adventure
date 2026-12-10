package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

class World3RulerToolsVerticalSliceScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun page91KeepsPhysicalRulerPracticeOutsideDigitalActivities() {
        composeRule.setContent { MaterialTheme { Surface { World3RulerToolsVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("لبهٔ خط‌کش را دقیقاً زیر دو نقطه قرار بده.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("مسیر را دور شکل ادامه بده؛ نقطه‌های دور از هم را ضربدری به هم وصل نکن.").performScrollTo().assertIsDisplayed()
        advanceWith("تمرین خط‌کش واقعی را انجام دادم")
        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("نمونه را کنار برگهٔ بزرگ بگذار").performScrollTo().assertIsDisplayed()
        advanceWith("مسیر نمونه را با برگه مقایسه کردم")
        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("فقط همان نقطه‌ها را در مسیر دور شکل به هم وصل کن.").performScrollTo().assertIsDisplayed()
        advanceWith("قاعدهٔ نقطه‌های هم‌عدد را توضیح دادم")
        composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("روی برگهٔ تمرینی، آموزگار یک مسیر را نمونه‌سازی می‌کند؛ تو مسیر دوم را با خط‌کش واقعی می‌کشی.")
            .performScrollTo().assertIsDisplayed()
        advanceWith("شکل را روی برگه با خط‌کش کامل کردم")
        composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("شکل بسته‌شده همیشه به‌تنهایی قرینه نیست؛ بسته‌شدن مسیر و شباهت دو نیمه را جدا بررسی کن.")
            .performScrollTo().assertIsDisplayed()
        advanceWith("دو نیمهٔ شکل را از نظر تقارن مقایسه کردم")
        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("یادداشت کیفی آموزگار").assertIsDisplayed()
        composeRule.onNodeWithText("نمونه را با چشم و انگشت دنبال کرد").assertIsDisplayed()
        composeRule.onNodeWithText("نقطه‌های هم‌عدد را درست پیدا کرد").assertIsDisplayed()
        composeRule.onNodeWithText("خط‌کش را ثابت نگه داشت و از اتصال ضربدری پرهیز کرد").assertIsDisplayed()
        composeRule.onNodeWithText("دو نیمهٔ شکل را جداگانه از نظر تقارن مقایسه کرد").assertIsDisplayed()
    }

    @Test
    fun teacherChecklistIsQualitativeAndLocal() {
        composeRule.setContent { MaterialTheme { Surface { World3RulerToolsVerticalSliceScreen(onExit = {}) } } }
        enterEvidenceStage()
        composeRule.onNodeWithText("نمره، Attempt یا وضعیت مهارت ذخیره نمی‌شود.", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("خط‌کش را ثابت نگه داشت و از اتصال ضربدری پرهیز کرد").performScrollTo().performClick()
        composeRule.onNodeWithText("ثبت نهایی با مشاهده و قضاوت توصیفی آموزگار انجام می‌شود؛ این صفحه فقط چک‌لیست QA محلی را نشان می‌دهد.")
            .performScrollTo().assertIsDisplayed()
    }

    private fun advanceWith(label: String) {
        composeRule.onNodeWithText(label).performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
    }

    private fun enterEvidenceStage() {
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        advanceWith("تمرین خط‌کش واقعی را انجام دادم")
        advanceWith("مسیر نمونه را با برگه مقایسه کردم")
        advanceWith("قاعدهٔ نقطه‌های هم‌عدد را توضیح دادم")
        advanceWith("شکل را روی برگه با خط‌کش کامل کردم")
        advanceWith("دو نیمهٔ شکل را از نظر تقارن مقایسه کردم")
        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
    }
}
