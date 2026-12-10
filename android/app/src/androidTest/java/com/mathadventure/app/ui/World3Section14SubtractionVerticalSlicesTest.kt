package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class World3FingerSubtractionVerticalSliceScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun page93IntroducesMinusOnlyAfterTheVisualFingerModel() {
        composeRule.setContent { MaterialTheme { Surface { World3FingerSubtractionVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۲ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("تمرین خم‌کردن انگشت‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onAllNodesWithContentDescription("عبارت تفریق؛ ۵ منهای ۲ برابر با پاسخ نامشخص").assertCountEquals(0)
        composeRule.onNodeWithContentDescription("انتخاب عدد ۳ به‌عنوان تعداد باقی‌مانده").performScrollTo().performClick()
        composeRule.onNodeWithText("آفرین؛ تعداد انگشت‌های باز را درست شمردی.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("عبارت تفریق؛ ۵ منهای ۱ برابر با پاسخ نامشخص").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("انتخاب عدد ۴ به‌عنوان تعداد باقی‌مانده").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithContentDescription("انتخاب عدد ۴ به‌عنوان تعداد باقی‌مانده").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithContentDescription("انتخاب عدد ۴ به‌عنوان تعداد باقی‌مانده").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("تمرین‌های تکمیل‌شده: ۴ از ۴", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun wrongFingerCountAndHintsDoNotUnlockContinue() {
        composeRule.setContent { MaterialTheme { Surface { World3FingerSubtractionVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین خم‌کردن انگشت‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithText("راهنمایی می‌خواهم").performScrollTo().performClick()
        composeRule.onNodeWithText("اول همهٔ انگشت‌های بالا را ببین.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("انتخاب عدد ۲ به‌عنوان تعداد باقی‌مانده").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("انتخاب عدد ۳ به‌عنوان تعداد باقی‌مانده").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
    }
}

@RunWith(AndroidJUnit4::class)
class World3WereWentRemainedVerticalSliceScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun page94ShowsThreeFramesBeforeMinusEqualsEquation() {
        composeRule.setContent { MaterialTheme { Surface { World3WereWentRemainedVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("مرحلهٔ ۱ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین سه قاب با مهره‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۳ از ۷").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("قاب بودند؛ اشیای قابل‌شمارش").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("قاب رفتند؛ اشیای قابل‌شمارش").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("قاب ماندند؛ اشیای قابل‌شمارش").assertIsDisplayed()
        composeRule.onAllNodesWithContentDescription("عبارت تفریق: ؟ − ؟ = ؟").assertCountEquals(0)
        solveFrames(8,3,5,"ثبت سه عدد")
        composeRule.onNodeWithText("آفرین؛ هر سه عدد را در جای درست گذاشتی.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("عبارت تفریق: ؟ − ؟ = ؟").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun page94CompletesFourStoriesAndPreservesThreeFrameOrder() {
        composeRule.setContent { MaterialTheme { Surface { World3WereWentRemainedVerticalSliceScreen(onExit = {}) } } }
        enterFirstStory()
        solveFrames(7,2,5,"ثبت عبارت تفریق")
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۵ از ۷").assertIsDisplayed()
        solveFrames(9,4,5,"ثبت عبارت تفریق")
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۶ از ۷").assertIsDisplayed()
        solveFrames(6,2,4,"ثبت عبارت تفریق")
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۷ از ۷").assertIsDisplayed()
        composeRule.onNodeWithText("داستان‌های تکمیل‌شده: ۴ از ۴", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun reversedWentAndRemainedValuesAreRejectedAndCanBeCorrected() {
        composeRule.setContent { MaterialTheme { Surface { World3WereWentRemainedVerticalSliceScreen(onExit = {}) } } }
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین سه قاب با مهره‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        select("بودند", 8); select("رفتند", 5); select("ماندند", 3)
        composeRule.onNodeWithText("ثبت سه عدد").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsNotEnabled()
        select("رفتند", 3); select("ماندند", 5)
        composeRule.onNodeWithText("ثبت سه عدد").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").assertIsEnabled()
    }

    private fun enterFirstStory() {
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("تمرین سه قاب با مهره‌های واقعی را انجام دادم").performScrollTo().performClick()
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        solveFrames(8,3,5,"ثبت سه عدد")
        composeRule.onNodeWithText("ادامه ماجراجویی").performClick()
        composeRule.onNodeWithText("مرحلهٔ ۴ از ۷").assertIsDisplayed()
    }
    private fun solveFrames(were: Int, went: Int, remained: Int, label: String) {
        select("بودند",were); select("رفتند",went); select("ماندند",remained)
        composeRule.onNodeWithText(label).performScrollTo().performClick()
        composeRule.onNodeWithText("آفرین؛ هر سه عدد را در جای درست گذاشتی.").performScrollTo().assertIsDisplayed()
    }
    private fun select(slot: String, value: Int) {
        composeRule.onNodeWithContentDescription("انتخاب قاب $slot").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("ثبت عدد " + value.toPersianDigits()).performScrollTo().performClick()
    }
}
