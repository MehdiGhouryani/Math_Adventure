package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class World2RemoveVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun section6RemovalLessonCompletesItsSevenStagesAndExplainsEmptySetWithoutPilotEvidence() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World2RemoveVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("مأموریت سبد برگ‌ها").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین با اشیای واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("برگ‌های باقی‌مانده").assertIsDisplayed()
        removeFirstItems(count = 2, objectLabel = "برداشتن برگ شماره ۱")
        composeRule.onNodeWithText("ثبت تعداد باقی‌مانده").performScrollTo().performClick()
        composeRule.onNodeWithText("درست است؛ از پنج برگ، دو برگ برداشته شد و سه برگ باقی ماند.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        removeFirstItems(count = 1, objectLabel = "برداشتن مهرهٔ شماره ۱")
        composeRule.onNodeWithText("ثبت تعداد باقی‌مانده").performScrollTo().performClick()
        composeRule.onNodeWithText("درست شمردی؛ سه مهره باقی مانده است.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("نماد رسمی تفریق یا الگوریتم آن وارد نمی‌شود.", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("نشانگر‌های باقی‌مانده").assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("اول تعداد آغازین را در ذهنت نگه دار؛ بعد اشیایی را که برداشته‌ای جدا ببین.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("دو نشانگر را کنار بگذار؛ سپس فقط نشانگری را که در سینی مانده است بشمار.")
            .performScrollTo()
            .assertIsDisplayed()
        removeFirstItems(count = 2, objectLabel = "برداشتن نشانگر شماره ۱")
        composeRule.onNodeWithText("ثبت تعداد باقی‌مانده").performScrollTo().performClick()
        composeRule.onNodeWithText("آفرین؛ از سه نشانگر، دو نشانگر برداشته شد و یک نشانگر باقی ماند.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("این مثالِ ۲−۲ فقط بسط محصول برای دیدن مجموعهٔ خالی است؛ صفحات ۳۸ و ۴۰ کتاب، درس مستقل صفر را مستقیماً آموزش نمی‌دهند.")
            .performScrollTo()
            .assertIsDisplayed()
        removeFirstItems(count = 2, objectLabel = "برداشتن برگ شماره ۱")
        composeRule.onNodeWithText("ثبت تعداد باقی‌مانده").performScrollTo().performClick()
        composeRule.onNodeWithText("درست است؛ هیچ برگی در سینی نمانده و تعداد باقی‌مانده صفر است.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("بازنمایی دیداری؛ برداشتن دو برگ از پنج برگ").assertIsDisplayed()
        composeRule.onNodeWithText("بیان نتیجه؛ برداشتن یک مهره از چهار مهره").assertIsDisplayed()
        composeRule.onNodeWithText("تمرین هدایت‌شده؛ برداشتن دو نشانگر از سه نشانگر").assertIsDisplayed()
        composeRule.onNodeWithText("انتقال؛ خالی‌شدن سینی با برداشتن هر دو برگ").assertIsDisplayed()
        composeRule.onNodeWithText("یک پاسخ درست در این مثال به‌تنهایی نشانهٔ تسلط پایدار بر مفهوم صفر نیست.")
            .performScrollTo()
            .assertIsDisplayed()
    }

    private fun removeFirstItems(count: Int, objectLabel: String) {
        repeat(count) {
            composeRule.onNodeWithContentDescription(objectLabel).performScrollTo().performClick()
        }
    }
}
