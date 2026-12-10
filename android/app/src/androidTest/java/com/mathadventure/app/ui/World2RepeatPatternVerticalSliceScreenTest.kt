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
class World2RepeatPatternVerticalSliceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun section6RepeatPatternLessonCompletesItsSevenStagesAndConstructsTheThreeShapeUnit() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    World2RepeatPatternVerticalSliceScreen(onExit = {})
                }
            }
        }

        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("نشان‌های مسیر اردوگاه").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین با کارت‌های واقعی را انجام دادم")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("گزینهٔ ۱: برگ")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("بعد از قلب، برگ می‌آید و ترتیب قلب، برگ دوباره تکرار می‌شود.", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithContentDescription("گزینهٔ ۱: برگ")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("واحد سه‌شکلیِ برگ، ستاره، ستاره", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("گزینهٔ ۱: یک ستاره، سپس یک قلب، سپس یک برگ")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("جمله هم نام شکل‌ها و هم ترتیب آن‌ها را حفظ می‌کند.", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("سه شکل نخست یک واحد تکرار هستند؛ ترتیبشان را به خاطر بسپار.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("راهنمایی بیشتر").performScrollTo().performClick()
        composeRule.onNodeWithText("واحد برگ، قلب، قلب را به همان ترتیب دوباره بچین تا شش جایگاه پر شود.")
            .performScrollTo()
            .assertIsDisplayed()

        placePatternTile("قطعهٔ برگ شمارهٔ ۱")
        placePatternTile("قطعهٔ قلب شمارهٔ ۱")
        placePatternTile("قطعهٔ قلب شمارهٔ ۲")
        placePatternTile("قطعهٔ برگ شمارهٔ ۲")
        placePatternTile("قطعهٔ قلب شمارهٔ ۳")
        placePatternTile("قطعهٔ قلب شمارهٔ ۴")
        composeRule.onNodeWithText("ثبت الگو").performScrollTo().performClick()
        composeRule.onNodeWithText("دو چرخهٔ برگ، قلب، قلب", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("گزینهٔ ۲: ستاره")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("الگوی دوتایی را با ترتیب تازه ادامه دادی.", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performScrollTo().performClick()

        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("تشخیص دیداری واحدهای دوتایی و سه‌تایی").assertIsDisplayed()
        composeRule.onNodeWithText("توصیف کلامی ترتیب ستاره، قلب و برگ").assertIsDisplayed()
        composeRule.onNodeWithText("ساخت دو چرخهٔ برگ، قلب، قلب").assertIsDisplayed()
        composeRule.onNodeWithText("انتقال به الگوی دوتایی قلب و ستاره").assertIsDisplayed()
        composeRule.onNodeWithText("یک پاسخ درست در این چند الگو به‌تنهایی نشانهٔ تسلط پایدار بر همهٔ الگوهای تکراری نیست.")
            .performScrollTo()
            .assertIsDisplayed()
    }

    private fun placePatternTile(description: String) {
        composeRule.onNodeWithContentDescription(description)
            .performScrollTo()
            .performClick()
    }
}
