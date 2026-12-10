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
class World2CombineVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun section6CombineLessonCompletesItsSevenStagesWithoutCreatingPilotEvidence() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World2CombineVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("دو گروه را با هم ترکیب کن").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین با اشیای واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ترکیب همه").performScrollTo().performClick()
        composeRule.onNodeWithText("ترکیب کامل شد؛ ثبت تعداد").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("عدد ۳").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("+، یک گروه به گروه دیگر پیوست")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("درست است؛ پرندهٔ تازه به گروه پیوست و گروه بزرگ‌تر شد.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ترکیب همه").performScrollTo().performClick()
        composeRule.onNodeWithText("ترکیب کامل شد؛ ثبت تعداد").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("عدد ۳").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("اول مهره‌های هر گروه را جداگانه بشمار؛ بعد دو گروه را با هم ببین.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("یک گروه یک مهره دارد و گروه دیگر سه مهره؛ همه را فقط یک‌بار بشمار.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("ترکیب همه").performScrollTo().performClick()
        composeRule.onNodeWithText("ترکیب کامل شد؛ ثبت تعداد").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("عدد ۴").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("تمرین تازه با اشیای واقعی را انجام دادم")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ترکیب دو گروه در تصویر").assertIsDisplayed()
        composeRule.onNodeWithText("تشخیص داستانِ پیوستن").assertIsDisplayed()
        composeRule.onNodeWithText("پیدا کردن تعداد کل در مدل تازه").assertIsDisplayed()
        composeRule.onNodeWithText("تمرین هدایت‌شدهٔ ترکیب").assertIsDisplayed()
        composeRule.onNodeWithText("شواهد هر فعالیت جدا می‌مانند. این مرور به‌تنهایی برچسب تسلط یا نمرهٔ نهایی نمی‌سازد.")
            .performScrollTo()
            .assertIsDisplayed()
    }
}
