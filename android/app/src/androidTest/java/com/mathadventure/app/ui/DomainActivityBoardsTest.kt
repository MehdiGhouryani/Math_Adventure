package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mathadventure.app.core.learning.DataCategory
import com.mathadventure.app.core.learning.DataSortingEngine
import com.mathadventure.app.core.learning.SortCategory
import com.mathadventure.app.core.learning.SortItem
import com.mathadventure.app.core.learning.StoryChoiceOption
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DomainActivityBoardsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun pairingBoardCreatesUniquePairsAndReturnsComparison() {
        var answer: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    PairingBoard(
                        leftLabel = "سیب",
                        leftCount = 2,
                        rightLabel = "بشقاب",
                        rightCount = 2,
                        assetId = "bead.teal",
                        enabled = true,
                        initialDraft = null,
                        onDraftChanged = {},
                        onComplete = { answer = it },
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("سیب، 1").performClick()
        composeRule.onNodeWithContentDescription("بشقاب، 1").performClick()
        composeRule.onNodeWithContentDescription("سیب، 2").performClick()
        composeRule.onNodeWithContentDescription("بشقاب، 2").performClick()
        composeRule.onNodeWithText("ثبت مقایسه").performClick()

        composeRule.runOnIdle { assertEquals("equal", answer) }
    }

    @Test
    fun tallyGridAllowsCountEditingAndSubmitsOnlyMatchingTable() {
        var answer: Int? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    DataGridBoard(
                        categories = listOf(
                            DataCategory("red", "قرمز", 2),
                            DataCategory("blue", "آبی", 1),
                        ),
                        visualMode = "tally",
                        targetCategoryId = "red",
                        enabled = true,
                        initialDraft = null,
                        onDraftChanged = {},
                        onSubmitCount = { answer = it },
                    )
                }
            }
        }

        composeRule.onAllNodesWithText("+")[0].performClick()
        composeRule.onAllNodesWithText("+")[0].performClick()
        composeRule.onAllNodesWithText("+")[1].performClick()
        composeRule.onNodeWithText("ثبت جدول و پاسخ").performClick()
        composeRule.runOnIdle { assertEquals(2, answer) }
    }

    @Test
    fun combineBoardSupportsMovingAndUndoingObjectsByTap() {
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    CombineGroupsBoard(
                        firstCount = 2,
                        secondCount = 1,
                        objectAssetId = "bead.teal",
                        enabled = true,
                        initialDraft = null,
                        onDraftChanged = {},
                        onSubmitNumber = {},
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("مهرهٔ first-0 در گروه اول").performClick()
        composeRule.onAllNodesWithText("سینی مشترک")[0].performClick()
        composeRule.onNodeWithText("۱ از ۳ مهره در سینی مشترک").assertExists()
        composeRule.onNodeWithText("بازگردانی").performClick()
        composeRule.onNodeWithText("۰ از ۳ مهره در سینی مشترک").assertExists()
    }


    @Test
    fun removalBoardSupportsUndoRestoreAndResetByTap() {
        var answer: Int? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    RemoveObjectsBoard(
                        totalCount = 3,
                        removedCount = 2,
                        objectAssetId = "bead.teal",
                        enabled = true,
                        initialDraft = null,
                        onDraftChanged = {},
                        onSubmitNumber = { answer = it },
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("برداشتن مهره item-0").performClick()
        composeRule.onNodeWithContentDescription("برداشتن مهره item-1").performClick()
        composeRule.onNodeWithText("۲ از ۲ مهره برداشته شده · ۱ مهره مانده").assertExists()
        composeRule.onNodeWithText("برگرداندن آخرین تغییر").performClick()
        composeRule.onNodeWithText("۱ از ۲ مهره برداشته شده · ۲ مهره مانده").assertExists()
        composeRule.onNodeWithContentDescription("بازگرداندن مهره item-0").performClick()
        composeRule.onNodeWithText("۰ از ۲ مهره برداشته شده · ۳ مهره مانده").assertExists()
        composeRule.onNodeWithContentDescription("برداشتن مهره item-2").performClick()
        composeRule.onNodeWithText("بازنشانی").performClick()
        composeRule.onNodeWithContentDescription("برداشتن مهره item-2").assertExists()
        composeRule.runOnIdle { assertEquals(null, answer) }
    }

    @Test
    fun geometryFeatureSelectionIsTapAccessibleAndOrderIndependent() {
        var answer: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    ShapeQuestionBoard(
                        shapeId = "triangle",
                        questionMode = "corners",
                        answerOptions = listOf("3"),
                        enabled = true,
                        initialDraft = null,
                        onDraftChanged = {},
                        onSelect = { answer = it },
                    )
                }
            }
        }

        composeRule.onNodeWithText("گوشه 3").performClick()
        composeRule.onNodeWithText("گوشه 1").performClick()
        composeRule.onNodeWithText("گوشه 2").performClick()
        composeRule.onNodeWithText("ثبت تعداد").performClick()
        composeRule.runOnIdle { assertEquals("3", answer) }
    }
    @Test
    fun multiItemDataSortingBoardMovesItemsByTapAndEmitsAssignments() {
        val items = listOf(
            SortItem("leaf_1", "leaf.token", "برگ سبز", "leaves", "🍃"),
            SortItem("bird_1", "token.default", "پرندهٔ باغ", "animals", "🐦"),
            SortItem("tool_1", "bead.teal", "ابزار شمارش", "tools", "📐"),
        )
        val categories = listOf(
            SortCategory("leaves", "برگ‌ها"),
            SortCategory("animals", "جانوران"),
            SortCategory("tools", "ابزارها"),
        )
        var latestDraft: String? = null
        var submitted: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        CategorySortingBoard(
                            itemAssetId = "leaf.token",
                            itemLabelFa = "اشیای باغ",
                            questionFa = "هر شیء را در دستهٔ مناسب بگذار.",
                            categories = categories.map { it.categoryId to it.labelFa },
                            items = items,
                            enabled = true,
                            initialDraft = null,
                            onDraftChanged = { latestDraft = it },
                            onSelect = { submitted = it },
                        )
                    }
                }
            }
        }

        composeRule.onNode(hasContentDescription("برگ سبز") and hasClickAction()).performClick()
        composeRule.onNode(hasContentDescription("دستهٔ برگ‌ها") and hasClickAction()).performClick()
        composeRule.waitForIdle()
        composeRule.onNode(hasContentDescription("پرندهٔ باغ") and hasClickAction()).performClick()
        composeRule.onNode(hasContentDescription("دستهٔ جانوران") and hasClickAction()).performClick()
        composeRule.waitForIdle()
        composeRule.onNode(hasContentDescription("ابزار شمارش") and hasClickAction()).performClick()
        composeRule.onNode(hasContentDescription("دستهٔ ابزارها") and hasClickAction()).performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            val draft = requireNotNull(latestDraft)
            assertEquals(
                mapOf("leaf_1" to "leaves", "bird_1" to "animals", "tool_1" to "tools"),
                DataSortingEngine.restoreDraft(items, categories, draft).assignments,
            )
        }
        composeRule.onNodeWithText("ثبت دسته‌بندی")
            .performScrollTo()
            .assertIsEnabled()
            .performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            val encoded = requireNotNull(submitted)
            val response = DataSortingEngine.decodeResponse(encoded, items, categories)
            assertEquals(
                mapOf("leaf_1" to "leaves", "bird_1" to "animals", "tool_1" to "tools"),
                response.assignments,
            )
        }
    }

    @Test
    fun patternLanguageStageShowsPersianChoiceLabelsAndReturnsStableAnswerId() {
        var answer: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    PatternChoiceBoard(
                        options = listOf("unit_two_leaf_one_star", "unit_leaf_star"),
                        answerLabels = mapOf(
                            "unit_two_leaf_one_star" to "دو برگ و سپس یک ستاره",
                            "unit_leaf_star" to "یک برگ و سپس یک ستاره",
                        ),
                        enabled = true,
                        onSelect = { answer = it },
                    )
                }
            }
        }

        composeRule.onNodeWithText("دو برگ و سپس یک ستاره").assertExists().performClick()
        composeRule.runOnIdle { assertEquals("unit_two_leaf_one_star", answer) }
    }

    @Test
    fun relationSymbolStageShowsAccessibleEqualityAndInequalityChoices() {
        var answer: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    StoryChoiceBoard(
                        storyFa = "دو سبد هر کدام سه گل دارند.",
                        questionFa = "کدام نشانه رابطهٔ دو دسته را نشان می‌دهد؟",
                        options = listOf(
                            StoryChoiceOption("equal", "دو دسته برابرند (=)", "equal"),
                            StoryChoiceOption("not_equal", "دو دسته برابر نیستند (≠)", "not_equal"),
                        ),
                        enabled = true,
                        onSelect = { answer = it },
                    )
                }
            }
        }

        composeRule.onNodeWithText("دو دسته برابرند (=)").assertExists().performClick()
        composeRule.onNodeWithText("دو دسته برابر نیستند (≠)").assertExists()
        composeRule.runOnIdle { assertEquals("equal", answer) }
    }

}
