package com.mathadventure.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mathadventure.app.data.content.GradeAvailability
import com.mathadventure.app.data.content.GradeCatalog
import com.mathadventure.app.data.content.GradeCatalogEntry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GradeSelectionScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val catalog = GradeCatalog(
        schemaVersion = "1.0",
        catalogVersion = "test",
        grades = (1..6).map { level ->
            GradeCatalogEntry(
                gradeId = "grade-$level",
                gradeLevel = level,
                titleFa = "پایهٔ $level",
                subtitleFa = if (level == 1) "نسخهٔ آزمایشی" else "در حال آماده‌سازی",
                availability = if (level == 1) {
                    GradeAvailability.AVAILABLE_FOR_PREVIEW
                } else {
                    GradeAvailability.COMING_SOON
                },
                contentManifestAssetName = if (level == 1) "grade1_content_manifest.v1.json" else null,
            )
        },
    )

    @Test
    fun selectionScreenListsAllSixGradesAndReturnsTheChosenGrade() {
        var selectedGradeId: String? = null
        composeRule.setContent {
            GradeSelectionScreen(
                catalog = catalog,
                selectedGradeId = null,
                onSelectGrade = { selectedGradeId = it.gradeId },
            )
        }

        (1..6).forEach { level ->
            composeRule.onNodeWithContentDescription(
                "پایهٔ $level، ${if (level == 1) "نسخهٔ آزمایشی آماده" else "در حال آماده‌سازی"}",
            ).assertIsDisplayed()
        }

        composeRule.onNodeWithContentDescription("پایهٔ 4، در حال آماده‌سازی").performClick()
        composeRule.runOnIdle { assertEquals("grade-4", selectedGradeId) }
    }

    @Test
    fun unavailableGradeShowsItsOwnLandingInsteadOfAnotherGradesLessons() {
        composeRule.setContent {
            GradeComingSoonScreen(
                grade = catalog.grade("grade-3")!!,
                onChooseAnotherGrade = {},
            )
        }

        composeRule.onNodeWithText("پایهٔ 3 انتخاب شد").assertIsDisplayed()
        composeRule.onNodeWithText(
            "محتوای درسی و فعالیت‌های تأییدشدهٔ آن هنوز به برنامه اضافه نشده‌اند.",
            substring = true,
        ).assertIsDisplayed()
        composeRule.onNodeWithText("انتخاب پایهٔ دیگر").assertIsDisplayed()
    }
}
