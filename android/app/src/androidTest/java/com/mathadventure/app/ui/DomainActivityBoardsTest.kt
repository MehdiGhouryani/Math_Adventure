package com.mathadventure.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.SkillDefinition
import com.mathadventure.app.core.learning.SkillEvidenceRecord
import com.mathadventure.app.core.learning.ExpectedAnswer
import com.mathadventure.app.core.learning.FeedbackKind
import com.mathadventure.app.core.learning.FeedbackPresentation
import com.mathadventure.app.presentation.pilot.InteractionDraftTarget
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.size
import com.mathadventure.app.ui.components.TactileMathToken
import com.mathadventure.app.ui.components.AnimatedMascotView
import com.mathadventure.app.ui.components.MascotMood
import com.mathadventure.app.ui.components.Tactile3DButton
import com.mathadventure.app.ui.components.PlayfulEmptyState
import com.mathadventure.app.ui.components.PlayfulErrorState
import com.mathadventure.app.ui.components.PlayfulLoadingState
import com.mathadventure.app.ui.components.WorldStageProgressBar
import com.mathadventure.app.ui.theme.LocalReduceMotion
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mathadventure.app.core.learning.DataCategory
import com.mathadventure.app.core.learning.DataSortingEngine
import com.mathadventure.app.core.learning.SortCategory
import com.mathadventure.app.core.learning.SortItem
import com.mathadventure.app.core.learning.StoryChoiceOption
import com.mathadventure.app.data.content.LessonContent
import com.mathadventure.app.data.content.LearningEngagementBuilder
import com.mathadventure.app.data.content.LearningTrailSummary
import com.mathadventure.app.data.content.LessonTrailItem
import com.mathadventure.app.data.content.LessonTrailStatus
import com.mathadventure.app.data.content.LessonStageContent
import com.mathadventure.app.data.content.CurriculumSection
import com.mathadventure.app.data.content.CurriculumWorld
import com.mathadventure.app.data.content.Grade1CurriculumMap
import com.mathadventure.app.presentation.pilot.PilotAppUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DomainActivityBoardsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun mutedMissingAudioStillShowsTheInstructionAfterRestoration() {
        val context = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("audio", android.content.Context.MODE_PRIVATE)
        val previous = prefs.all["enabled"] as? Boolean
        val text = "هر برگ را یک بار لمس کن."
        val restoration = StateRestorationTester(composeRule)
        try {
            prefs.edit().putBoolean("enabled", false).apply()
            restoration.setContent {
                MaterialTheme {
                    AudioInstruction(text, audioAssetId = "aud.fixture.absent", compact = true)
                }
            }
            composeRule.onNodeWithContentDescription("نمایش دستور، $text").performClick()
            composeRule.onNodeWithText(text).assertExists()
            composeRule.onNodeWithText("بستن").performClick()
            restoration.emulateSavedInstanceStateRestore()
            composeRule.onNodeWithContentDescription("روشن کردن صدا").assertIsEnabled()
        } finally {
            val editor = prefs.edit()
            if (previous == null) editor.remove("enabled") else editor.putBoolean("enabled", previous)
            editor.apply()
        }
    }

    @Test
    fun reducedMotionTokenRestoresSelectionAtDoubleFontScale() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent {
            CompositionLocalProvider(
                LocalReduceMotion provides true,
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(1f, 2f),
            ) {
                var selected by rememberSaveable { mutableStateOf(false) }
                Column(Modifier.width(320.dp)) {
                    TactileMathToken(
                        assetId = "bead.teal", objectNameFa = "مهره",
                        selected = selected, onClick = { selected = !selected },
                    )
                }
            }
        }
        composeRule.onNodeWithContentDescription("مهره")
            .assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp).performClick()
        restoration.emulateSavedInstanceStateRestore()
        composeRule.onNodeWithContentDescription("مهره")
            .assert(hasStateDescription("انتخاب‌شده")).performClick()
            .assert(hasStateDescription("آماده برای لمس"))
    }


    @Test
    fun activityPromptRendererRoutesAuthoredPatternConstructionToOrderedBoard() {
        var answer: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    ActivityPromptRenderer(
                        prompt = ActivityPrompt.ContinuePattern(
                            sequence = listOf("leaf", "heart", "heart", "leaf", "heart"),
                            answerOptions = listOf(
                                "leaf|heart|heart|leaf|heart|heart",
                                "leaf|heart|leaf|heart|heart|heart",
                                "heart|leaf|heart|leaf|heart|heart",
                            ),
                            repeatingUnit = listOf("leaf", "heart", "heart"),
                            questionFa = "واحد برگ، قلب، قلب را ببین؛ شش جایگاه را با همین ترتیب کامل کن.",
                            constructionLength = 6,
                            constructionTiles = listOf("leaf", "heart", "heart", "leaf", "heart", "heart", "star"),
                        ),
                        currentTappedIds = emptyList(),
                        isCurrentCorrect = false,
                        onTapObject = {},
                        onSubmitNumber = {},
                        onSubmitChoice = { answer = it },
                        onResetCount = {},
                        onUndoCount = {},
                        interactionDraft = null,
                        onInteractionDraftChanged = {},
                        visualFirst = false,
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("قطعهٔ برگ شمارهٔ ۱").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ قلب شمارهٔ ۱").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ قلب شمارهٔ ۲").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ برگ شمارهٔ ۲").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ قلب شمارهٔ ۳").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ قلب شمارهٔ ۴").performClick()
        composeRule.onNodeWithText("ثبت الگو").performClick()
        composeRule.runOnIdle { assertEquals("leaf|heart|heart|leaf|heart|heart", answer) }
    }

    @Test
    fun patternUnitConstructionDoesNotRevealTheRepeatingUnitInTheGuide() {
        var answer: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    ActivityPromptRenderer(
                        prompt = ActivityPrompt.ContinuePattern(
                            sequence = listOf("leaf", "leaf", "star", "leaf", "leaf", "star"),
                            answerOptions = listOf("leaf|leaf|star", "leaf|star|leaf"),
                            repeatingUnit = listOf("leaf", "leaf", "star"),
                            questionFa = "بخش تکرارشونده را در سه جایگاه بساز.",
                            constructionLength = 3,
                            constructionTiles = listOf("leaf", "star", "leaf", "heart", "leaf", "star"),
                            revealRepeatingUnit = false,
                        ),
                        currentTappedIds = emptyList(),
                        isCurrentCorrect = false,
                        onTapObject = {},
                        onSubmitNumber = {},
                        onSubmitChoice = { answer = it },
                        onResetCount = {},
                        onUndoCount = {},
                        interactionDraft = null,
                        onInteractionDraftChanged = {},
                        visualFirst = true,
                    )
                }
            }
        }

        composeRule.onAllNodesWithText("واحد تکرار:").assertCountEquals(0)
        composeRule.onNodeWithContentDescription("قطعهٔ برگ شمارهٔ ۱").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ برگ شمارهٔ ۲").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ ستاره شمارهٔ ۱").performClick()
        composeRule.onNodeWithText("ثبت الگو").performClick()
        composeRule.runOnIdle { assertEquals("leaf|leaf|star", answer) }
    }

    @Test
    fun patternConstructionBoardBuildsOrderedSequenceWithUndoAndAccessibleSlots() {
        var answer: String? = null
        var savedDraft: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    PatternConstructionBoard(
                        tiles = listOf("leaf", "star", "leaf", "star", "heart"),
                        targetLength = 4,
                        enabled = true,
                        initialDraft = null,
                        onDraftChanged = { savedDraft = it },
                        onComplete = { answer = it },
                        selectionKey = "pattern-construction-order",
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("قطعهٔ قلب شمارهٔ ۱").performClick()
        composeRule.onNodeWithContentDescription("بازگرداندن آخرین قطعهٔ الگو").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ برگ شمارهٔ ۱").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ ستاره شمارهٔ ۱").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ برگ شمارهٔ ۲").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ ستاره شمارهٔ ۲").performClick()

        composeRule.onNodeWithContentDescription("جایگاه ۱: برگ").assertExists()
        composeRule.onNodeWithContentDescription("جایگاه ۲: ستاره").assertExists()
        composeRule.onNodeWithContentDescription("جایگاه ۳: برگ").assertExists()
        composeRule.onNodeWithContentDescription("جایگاه ۴: ستاره").assertExists()
        composeRule.onNodeWithText("ثبت الگو").performClick()
        composeRule.runOnIdle {
            assertEquals("leaf|star|leaf|star", answer)
            assertTrue(!savedDraft.isNullOrBlank())
        }
    }

    @Test
    fun patternConstructionBoardRestoresItsOrderedDraftAfterRecomposition() {
        var savedDraft: String? = null
        var restoredDraft by mutableStateOf<String?>(null)
        var answer: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    PatternConstructionBoard(
                        tiles = listOf("leaf", "star", "leaf", "star", "heart"),
                        targetLength = 4,
                        enabled = true,
                        initialDraft = restoredDraft,
                        onDraftChanged = { savedDraft = it },
                        onComplete = { answer = it },
                        selectionKey = "pattern-construction-restore",
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("قطعهٔ برگ شمارهٔ ۱").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ ستاره شمارهٔ ۱").performClick()
        composeRule.runOnIdle {
            assertTrue(!savedDraft.isNullOrBlank())
            restoredDraft = savedDraft
        }

        composeRule.onNodeWithContentDescription("جایگاه ۱: برگ").assertExists()
        composeRule.onNodeWithContentDescription("جایگاه ۲: ستاره").assertExists()
        composeRule.onNodeWithContentDescription("قطعهٔ برگ شمارهٔ ۲").performClick()
        composeRule.onNodeWithContentDescription("قطعهٔ ستاره شمارهٔ ۲").performClick()
        composeRule.onNodeWithText("ثبت الگو").performClick()
        composeRule.runOnIdle { assertEquals("leaf|star|leaf|star", answer) }
    }


    @Test
    fun storyChoiceRequiresMovingBothGroupsBeforeChoosingTheStoryModel() {
        var answer: String? = null
        var savedDraft: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    ActivityPromptRenderer(
                        prompt = ActivityPrompt.StoryChoice(
                            storyFa = "دو پرنده روی شاخه بودند و یک پرندهٔ دیگر به آن‌ها پیوست.",
                            questionFa = "کدام مدل این پیوستن را نشان می‌دهد؟",
                            options = listOf(
                                StoryChoiceOption("combine", "گروه تازه به گروه اول می‌پیوندد", "combine"),
                                StoryChoiceOption("remove", "یک پرنده از گروه دور می‌شود", "remove"),
                            ),
                            combineManipulation = com.mathadventure.app.core.learning.StoryCombineManipulation(
                                firstCount = 2,
                                secondCount = 1,
                                objectAssetId = "bead.teal",
                                completionOptionId = "combine",
                            ),
                        ),
                        currentTappedIds = emptyList(),
                        isCurrentCorrect = false,
                        onTapObject = {},
                        onSubmitNumber = {},
                        onSubmitChoice = { answer = it },
                        onResetCount = {},
                        onUndoCount = {},
                        interactionDraft = null,
                        onInteractionDraftChanged = { savedDraft = it },
                        visualFirst = false,
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("گروه اول، مهرهٔ شماره ۱").performClick()
        composeRule.onAllNodesWithText("سینی مشترک")[0].performClick()
        composeRule.onNodeWithContentDescription("گروه اول، مهرهٔ شماره ۲").performClick()
        composeRule.onAllNodesWithText("سینی مشترک")[0].performClick()
        composeRule.onNodeWithContentDescription("گروه دوم، مهرهٔ شماره ۱").performClick()
        composeRule.onAllNodesWithText("سینی مشترک")[0].performClick()
        composeRule.onNodeWithText("ترکیب کامل شد؛ ثبت تعداد").performClick()
        composeRule.onNodeWithContentDescription("+، گروه تازه به گروه اول می‌پیوندد").performClick()
        composeRule.runOnIdle {
            assertEquals("combine", answer)
            assertTrue(!savedDraft.isNullOrBlank())
        }
    }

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

        composeRule.onNodeWithContentDescription("سیب، ۱").performClick()
        composeRule.onNodeWithContentDescription("بشقاب، ۱").performClick()
        composeRule.onNodeWithContentDescription("سیب، ۲").performClick()
        composeRule.onNodeWithContentDescription("بشقاب، ۲").performClick()
        composeRule.onNodeWithText("ثبت مقایسه").performClick()

        composeRule.runOnIdle { assertEquals("equal", answer) }
    }


    @Test
    fun pairingBoardRestoresDraftThatArrivesAfterFirstComposition() {
        composeRule.setContent {
            var initialDraft by remember { mutableStateOf<String?>(null) }
            MaterialTheme {
                Surface {
                    Column {
                        Button(onClick = { initialDraft = "-1#0:0" }) { Text("بازیابی وضعیت") }
                        PairingBoard(
                            leftLabel = "سیب",
                            leftCount = 2,
                            rightLabel = "بشقاب",
                            rightCount = 2,
                            assetId = "bead.teal",
                            enabled = true,
                            initialDraft = initialDraft,
                            onDraftChanged = {},
                            onComplete = {},
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("بازیابی وضعیت").performClick()
        composeRule.onNodeWithText("۱ جفت ساخته شد · ۱ شیء در طرف اول و ۱ شیء در طرف دوم بدون جفت مانده‌اند")
            .assertExists()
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
    fun combinedTallyBoardBuildsOneTallyForTwoSourceGroups() {
        var answer: Int? = null
        var latestDraft: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    DataGridBoard(
                        categories = listOf(
                            DataCategory("left", "سمت چپ", 2),
                            DataCategory("right", "سمت راست", 3),
                        ),
                        visualMode = "combined_tally",
                        targetCategoryId = "combined",
                        enabled = true,
                        initialDraft = null,
                        onDraftChanged = { latestDraft = it },
                        onSubmitCount = { answer = it },
                    )
                }
            }
        }

        composeRule.onAllNodesWithText("+").assertCountEquals(1)
        repeat(2) { composeRule.onAllNodesWithText("+")[0].performClick() }
        composeRule.onNodeWithText("ثبت مجموع دو گروه").assertIsNotEnabled()
        repeat(3) { composeRule.onAllNodesWithText("+")[0].performClick() }
        composeRule.onNodeWithText("ثبت مجموع دو گروه").performClick()
        composeRule.runOnIdle {
            assertEquals(5, answer)
            assertEquals("5", latestDraft)
        }
    }

    @Test
    fun extendedTallyModelCanRepresentNineBeforeTheEquationIsIntroduced() {
        var answer: Int? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    DataGridBoard(
                        categories = listOf(
                            DataCategory("first", "دستهٔ اول", 4),
                            DataCategory("second", "دستهٔ دوم", 5),
                        ),
                        visualMode = "combined_tally_model",
                        targetCategoryId = "combined",
                        enabled = true,
                        initialDraft = null,
                        onDraftChanged = {},
                        onSubmitCount = { answer = it },
                    )
                }
            }
        }

        repeat(9) { composeRule.onAllNodesWithText("+")[0].performClick() }
        composeRule.onNodeWithText("ثبت مجموع دو گروه").performClick()
        composeRule.runOnIdle { assertEquals(9, answer) }
    }

    @Test
    fun extendedTallyEquationDisplaysAddendsAndSubmitsAResultUpToTen() {
        var answer: Int? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    DataGridBoard(
                        categories = listOf(
                            DataCategory("first", "دستهٔ اول", 4),
                            DataCategory("second", "دستهٔ دوم", 5),
                        ),
                        visualMode = "combined_tally_equation",
                        targetCategoryId = "combined",
                        enabled = true,
                        initialDraft = "9",
                        onDraftChanged = {},
                        onSubmitCount = { answer = it },
                    )
                }
            }
        }

        composeRule.onNodeWithText("۴ + ۵ = ؟").assertExists()
        composeRule.onNodeWithText("ثبت مجموع دو گروه").performClick()
        composeRule.runOnIdle { assertEquals(9, answer) }
    }


    @Test
    fun positiveSymbolMatchPromptDoesNotRepeatTheExpectedCountInItsQuestion() {
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    ActivityPromptRenderer(
                        prompt = ActivityPrompt.CountTotal(
                            objectCount = 3,
                            objectAssetId = "bead.teal",
                            answerOptions = listOf(2, 3, 4),
                            questionMode = "symbol_match",
                        ),
                        currentTappedIds = emptyList(),
                        isCurrentCorrect = false,
                        onTapObject = {},
                        onSubmitNumber = {},
                        onSubmitChoice = {},
                        onResetCount = {},
                        onUndoCount = {},
                        interactionDraft = null,
                        onInteractionDraftChanged = {},
                        visualFirst = false,
                    )
                }
            }
        }

        composeRule.onNodeWithText("کدام عدد تعداد این گروه را نشان می‌دهد؟").assertExists()
        composeRule.onAllNodesWithText("کدام عدد نشان می‌دهد که ۳ مهره داریم؟").assertCountEquals(0)
    }

    @Test
    fun zeroCountSymbolPromptShowsAnEmptySetWithoutRevealingTheNumeral() {
        composeRule.setContent {
            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(currentDensity.density, fontScale = 1.5f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalReduceMotion provides true,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        ActivityPromptRenderer(
                            prompt = ActivityPrompt.CountTotal(
                                objectCount = 0,
                                objectAssetId = "bead.teal",
                                answerOptions = listOf(0, 1, 2),
                                questionMode = "symbol_match",
                            ),
                            currentTappedIds = emptyList(),
                            isCurrentCorrect = false,
                            onTapObject = {},
                            onSubmitNumber = {},
                            onSubmitChoice = {},
                            onResetCount = {},
                            onUndoCount = {},
                            interactionDraft = null,
                            onInteractionDraftChanged = {},
                            visualFirst = true,
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription(
            "گروه خالی؛ هیچ شیء شمارشی در آن باقی نمانده است"
        ).assertExists()
        composeRule.onNodeWithText("گروه خالی").assertExists()
        composeRule.onNodeWithText("هیچ شیء شمارشی در این گروه نیست.").assertExists()
        // The only visible zero is the answer option; the visual board must not print it.
        composeRule.onAllNodesWithText("۰").assertCountEquals(1)
    }

    @Test
    fun unscoredStagesAreNotMarkedAsDigitallyCompletedWhenProgressMovesForward() {
        val stages = listOf(
            LessonStageContent(
                stageId = "story_context",
                titleFa = "داستان و موقعیت",
                objectiveFa = "آشنایی با موقعیت",
                experienceFa = "داستان کوتاه",
                componentIds = emptyList(),
                interactionMode = "story_acknowledgement",
                completionMode = "lesson_entry",
            ),
            LessonStageContent(
                stageId = "hands_on",
                titleFa = "تجربهٔ دست‌ورزی",
                objectiveFa = "ساخت گروه با اشیای واقعی",
                experienceFa = "کار با مهره‌ها",
                componentIds = emptyList(),
                interactionMode = "offline_manipulative",
                completionMode = "unscored_guidance",
            ),
            LessonStageContent(
                stageId = "visual_representation",
                titleFa = "بازنمایی دیداری",
                objectiveFa = "دیدن مدل",
                experienceFa = "مدل دیداری",
                componentIds = emptyList(),
                interactionMode = "visual_prompt",
                completionMode = "unscored_guidance",
            ),
            LessonStageContent(
                stageId = "learning_evidence",
                titleFa = "شواهد یادگیری",
                objectiveFa = "مرور آموخته‌ها",
                experienceFa = "نگاهی به چیزهایی که یاد گرفتی",
                componentIds = emptyList(),
                interactionMode = "evidence_summary",
                completionMode = "evidence_summary",
            ),
        )

        val currentGame = ActivityTask(
            activityId = "stage-game-1",
            lessonTitleFa = "باغ شمارش",
            lessonId = "stage-progress-lesson",
            skillIds = listOf("MA-G1-CNT-001"),
            instructionFa = "مهره‌ها را بشمار.",
            prompt = ActivityPrompt.CountTotal(1, "bead.teal", listOf(1)),
            expectedAnswer = ExpectedAnswer.NumericValue(setOf(1)),
            hintsFa = emptyList(),
            correctFeedbackFa = "آفرین!",
            incorrectFeedbackFa = "یک بار دیگر نگاه کن.",
            explanationFa = null,
            stageId = "visual_representation",
        )
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f, 1.5f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalReduceMotion provides true,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(320.dp)) {
                        WorldStageProgressBar(
                            stages = stages,
                            activities = listOf(currentGame.copy(activityId = "stage-game-0"), currentGame),
                            completedActivityIds = emptySet(),
                            currentStageId = "visual_representation",
                            currentActivityId = "stage-game-1",
                            isReview = false,
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription(
            "مسیر یادگیری؛ گام ۳ از ۴: بازنمایی دیداری؛ بازی ۲ از ۲؛ راهنمایی؛ بدون امتیاز",
        ).assertExists()
        composeRule.onNodeWithText("بازی ۲ از ۲ در این گام").assertExists()

        composeRule.onNode(
            hasContentDescription("گام ۱: داستان و موقعیت") and hasStateDescription("گام آشنایی با درس؛ بدون امتیاز"),
            useUnmergedTree = true,
        ).assertExists()
        composeRule.onNode(
            hasContentDescription("گام ۲: تجربهٔ دست‌ورزی") and hasStateDescription("گام کار با ابزار واقعی؛ بدون ثبت پاسخ در برنامه"),
            useUnmergedTree = true,
        ).assertExists()
        composeRule.onNode(
            hasContentDescription("گام ۳: بازنمایی دیداری") and hasStateDescription("گام فعلی"),
            useUnmergedTree = true,
        ).assertExists()
        composeRule.onNode(
            hasContentDescription("گام ۴: مرور یادگیری") and hasStateDescription("مرور یادگیری؛ بدون امتیاز"),
            useUnmergedTree = true,
        ).assertExists()
    }

    @Test
    fun numberOptionsExpandInsteadOfClippingAtLargeFontScaleOnSmallScreen() {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f, 2f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalReduceMotion provides true,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        ActivityPromptRenderer(
                            prompt = ActivityPrompt.CountTotal(
                                objectCount = 1,
                                objectAssetId = "bead.teal",
                                answerOptions = listOf(0, 1, 2),
                            ),
                            currentTappedIds = emptyList(),
                            isCurrentCorrect = false,
                            onTapObject = {},
                            onSubmitNumber = {},
                            onSubmitChoice = {},
                            onResetCount = {},
                            onUndoCount = {},
                            interactionDraft = null,
                            onInteractionDraftChanged = {},
                            visualFirst = false,
                        )
                    }
                }
            }
        }

        listOf("۰", "۱", "۲").forEach { option ->
            val optionHeight = composeRule.onNodeWithText(option).fetchSemanticsNode().boundsInRoot.height
            assertTrue("number option $option must grow for 200% font scale; was $optionHeight px", optionHeight > 60f)
        }
    }

    @Test
    fun tallyControlsExposePersianTalkBackLabelsAtLargeFontScaleAnd360Dp() {
        composeRule.setContent {
            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(currentDensity.density, fontScale = 1.5f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        DataGridBoard(
                            categories = listOf(DataCategory("red", "قرمز", 2)),
                            visualMode = "tally",
                            targetCategoryId = "red",
                            enabled = true,
                            initialDraft = null,
                            onDraftChanged = {},
                            onSubmitCount = {},
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("افزودن یک نشانه به ردیف قرمز")
            .assertExists()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.onNodeWithContentDescription("کم‌کردن یک نشانه از ردیف قرمز")
            .assertExists()
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithText("۱ نشانه").assertExists()
        composeRule.onNodeWithText("ثبت جدول و پاسخ")
            .assertExists()
            .assertHeightIsAtLeast(56.dp)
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

        composeRule.onNodeWithContentDescription("گروه اول، مهرهٔ شماره ۱").performClick()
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

        composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۱").performClick()
        composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۲").performClick()
        composeRule.onNodeWithText("۲ از ۲ مهره برداشته شده · ۱ مهره مانده").assertExists()
        composeRule.onNodeWithText("برگرداندن آخرین تغییر").performClick()
        composeRule.onNodeWithText("۱ از ۲ مهره برداشته شده · ۲ مهره مانده").assertExists()
        composeRule.onNodeWithContentDescription("بازگرداندن مهرهٔ شماره ۱").performClick()
        composeRule.onNodeWithText("۰ از ۲ مهره برداشته شده · ۳ مهره مانده").assertExists()
        composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۲").performClick()
        composeRule.onNodeWithText("بازنشانی").performClick()
        composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۳").assertExists()
        composeRule.runOnIdle { assertEquals(null, answer) }
    }

    @Test
    fun removalBoardRestoresItsDraftAfterRecomposition() {
        var savedDraft: String? = null
        var restoredDraft by mutableStateOf<String?>(null)
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    RemoveObjectsBoard(
                        totalCount = 4,
                        removedCount = 2,
                        objectAssetId = "bead.teal",
                        enabled = true,
                        initialDraft = restoredDraft,
                        onDraftChanged = { savedDraft = it },
                        onSubmitNumber = {},
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("برداشتن مهرهٔ شماره ۱").performClick()
        composeRule.onNodeWithText("۱ از ۲ مهره برداشته شده · ۳ مهره مانده").assertExists()
        composeRule.runOnIdle {
            assertTrue(!savedDraft.isNullOrBlank())
            restoredDraft = savedDraft
        }

        // Changing the save key forces the board to restore the persisted interaction draft.
        composeRule.onNodeWithText("۱ از ۲ مهره برداشته شده · ۳ مهره مانده").assertExists()
        composeRule.onNodeWithContentDescription("بازگرداندن مهرهٔ شماره ۱").performClick()
        composeRule.onNodeWithText("۰ از ۲ مهره برداشته شده · ۴ مهره مانده").assertExists()
    }

    @Test
    fun symmetryBoardCompletesMirrorCellsWithTapUndoResetAndTalkBackLabels() {
        var selectedIds by mutableStateOf(emptyList<String>())
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    ActivityPromptRenderer(
                        prompt = ActivityPrompt.SymmetryComplete(
                            rows = 5,
                            columns = 5,
                            axisOrientation = "vertical",
                            axisIndex = 2,
                            givenCells = listOf("r0c0", "r1c1"),
                            selectableCells = listOf(
                                "r0c3", "r0c4", "r1c3", "r1c4", "r2c3",
                                "r2c4", "r3c3", "r3c4", "r4c3", "r4c4",
                            ),
                            selectionLimit = 2,
                            questionFa = "خانه‌های متناظر را در سوی دیگر محور تقارن انتخاب کن.",
                        ),
                        currentTappedIds = selectedIds,
                        isCurrentCorrect = false,
                        onTapObject = { selectedIds = selectedIds + it },
                        onSubmitNumber = {},
                        onSubmitChoice = {},
                        onResetCount = { selectedIds = emptyList() },
                        onUndoCount = { selectedIds = selectedIds.dropLast(1) },
                        interactionDraft = null,
                        onInteractionDraftChanged = {},
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۱ ستون ۵")
            .assertExists()
            .performClick()
        composeRule.onNodeWithText("۱ از ۲ خانهٔ آینه‌ای انتخاب شد").assertExists()
        composeRule.onNodeWithText("یک‌قدم عقب").performClick()
        composeRule.onNodeWithText("۰ از ۲ خانهٔ آینه‌ای انتخاب شد").assertExists()

        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۱ ستون ۵").performClick()
        composeRule.onNodeWithContentDescription("خانهٔ آینه‌ای خالی، سطر ۲ ستون ۴").performClick()
        composeRule.onNodeWithText("۲ از ۲ خانهٔ آینه‌ای انتخاب شد").assertExists()
        composeRule.onNodeWithText("از نو").performClick()
        composeRule.onNodeWithText("۰ از ۲ خانهٔ آینه‌ای انتخاب شد").assertExists()
    }


    @Test
    fun geometryFeatureSelectionIsTapAccessibleAndOrderIndependentThroughRenderer() {
        var answer: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    ActivityPromptRenderer(
                        prompt = ActivityPrompt.ShapeQuestion(
                            shapeId = "triangle",
                            questionMode = "corners",
                            answerOptions = listOf("3"),
                        ),
                        currentTappedIds = emptyList(),
                        isCurrentCorrect = false,
                        onTapObject = {},
                        onSubmitNumber = {},
                        onSubmitChoice = { answer = it },
                        onResetCount = {},
                        onUndoCount = {},
                        interactionDraft = null,
                        onInteractionDraftChanged = {},
                        visualFirst = false,
                    )
                }
            }
        }

        composeRule.onNodeWithText("گوشه ۳").performClick()
        composeRule.onNodeWithText("گوشه ۱").performClick()
        composeRule.onNodeWithText("گوشه ۲").performClick()
        composeRule.onNodeWithText("ثبت تعداد").performClick()
        composeRule.runOnIdle { assertEquals("3", answer) }
    }

    @Test
    fun matchstickCountingUsesAccessibleTapTargetsAndSubmitsThreeRodsThroughRenderer() {
        var answer: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    ActivityPromptRenderer(
                        prompt = ActivityPrompt.ShapeQuestion(
                            shapeId = "triangle",
                            questionMode = "rods",
                            answerOptions = listOf("2", "3", "4"),
                        ),
                        currentTappedIds = emptyList(),
                        isCurrentCorrect = false,
                        onTapObject = {},
                        onSubmitNumber = {},
                        onSubmitChoice = { answer = it },
                        onResetCount = {},
                        onUndoCount = {},
                        interactionDraft = null,
                        onInteractionDraftChanged = {},
                        visualFirst = false,
                    )
                }
            }
        }

        composeRule.onNodeWithText("میله ۳").performClick()
        composeRule.onNodeWithText("میله ۱").performClick()
        composeRule.onNodeWithText("میله ۲").performClick()
        composeRule.onNodeWithText("ثبت تعداد").performClick()
        composeRule.runOnIdle { assertEquals("3", answer) }
    }

    @Test
    fun edgeCountingUsesAccessibleTapTargetsAndSubmitsFourEdgesThroughRenderer() {
        var answer: String? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    ActivityPromptRenderer(
                        prompt = ActivityPrompt.ShapeQuestion(
                            shapeId = "rectangle",
                            questionMode = "edges",
                            answerOptions = listOf("3", "4", "5"),
                        ),
                        currentTappedIds = emptyList(),
                        isCurrentCorrect = false,
                        onTapObject = {},
                        onSubmitNumber = {},
                        onSubmitChoice = { answer = it },
                        onResetCount = {},
                        onUndoCount = {},
                        interactionDraft = null,
                        onInteractionDraftChanged = {},
                        visualFirst = false,
                    )
                }
            }
        }

        composeRule.onNodeWithText("لبه ۳").performClick()
        composeRule.onNodeWithText("لبه ۱").performClick()
        composeRule.onNodeWithText("لبه ۴").performClick()
        composeRule.onNodeWithText("لبه ۲").performClick()
        composeRule.onNodeWithText("ثبت تعداد").performClick()
        composeRule.runOnIdle { assertEquals("4", answer) }
    }

    @Test
    fun multiItemDataSortingBoardMovesItemsByTapAndEmitsAssignmentsThroughRenderer() {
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
                        ActivityPromptRenderer(
                            prompt = ActivityPrompt.CategorySort(
                                itemAssetId = "leaf.token",
                                itemLabelFa = "اشیای باغ",
                                questionFa = "هر شیء را در دستهٔ مناسب بگذار.",
                                categories = categories,
                                items = items,
                            ),
                            currentTappedIds = emptyList(),
                            isCurrentCorrect = false,
                            onTapObject = {},
                            onSubmitNumber = {},
                            onSubmitChoice = { submitted = it },
                            onResetCount = {},
                            onUndoCount = {},
                            interactionDraft = null,
                            onInteractionDraftChanged = { latestDraft = it },
                            visualFirst = false,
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

    @Test
    fun tactileMathTokenKeepsPersianSemanticsAndMinimumTouchTargetWithReduceMotion() {
        var tapped = false
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface {
                        TactileMathToken(
                            assetId = "leaf.token",
                            objectNameFa = "برگ",
                            objectOrdinal = 4,
                            enabled = true,
                            onClick = { tapped = true },
                            modifier = Modifier.size(48.dp),
                            minimumTouchTarget = 48.dp,
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("برگ ۴")
            .assertExists()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.runOnIdle { assertEquals(true, tapped) }
    }

    @Test
    fun guideKeepsOneDescriptionWhenMotionStopsDuringFeedback() {
        val reduced = mutableStateOf(false)
        val mood = mutableStateOf(MascotMood.POINT)
        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.setContent {
                CompositionLocalProvider(LocalReduceMotion provides reduced.value) {
                    MaterialTheme {
                        AnimatedMascotView(mood.value, "راهنمای قطب‌نما")
                    }
                }
            }
            composeRule.runOnIdle { mood.value = MascotMood.HINT }
            composeRule.mainClock.advanceTimeBy(80)
            composeRule.onAllNodesWithContentDescription("راهنمای قطب‌نما").assertCountEquals(1)
            composeRule.runOnIdle { reduced.value = true }
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.onAllNodesWithContentDescription("راهنمای قطب‌نما").assertCountEquals(1)
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
    }

    @Test
    fun animatedMascotExposesOnePersianAccessibleDescription() {
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface {
                        AnimatedMascotView(
                            mood = MascotMood.HINT,
                            descriptionFa = "راهنمای قطب‌نما راهنمایی می‌کند",
                            modifier = Modifier.size(64.dp),
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("راهنمای قطب‌نما راهنمایی می‌کند")
            .assertExists()
    }


    @Test
    fun countingSequenceShowsPersianTapOrderAndProgressForBeadsAndLeavesWithReduceMotion() {
        val selectedAssetId = mutableStateOf("bead.teal")
        val tappedIds = mutableStateOf(emptyList<String>())

        // One Activity/Compose root per test. Switch the rendered token type through
        // state instead of invoking setContent twice on the same test Activity.
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        ActivityPromptRenderer(
                            prompt = ActivityPrompt.CountSequence(
                                objectIds = listOf("object_1", "object_2", "object_3", "object_4"),
                                objectAssetId = selectedAssetId.value,
                                layoutVariant = "scattered-not-overlapping",
                            ),
                            currentTappedIds = tappedIds.value,
                            isCurrentCorrect = false,
                            onTapObject = { id ->
                                if (id !in tappedIds.value) tappedIds.value = tappedIds.value + id
                            },
                            onSubmitNumber = {},
                            onSubmitChoice = {},
                            onResetCount = { tappedIds.value = emptyList() },
                            onUndoCount = { tappedIds.value = tappedIds.value.dropLast(1) },
                            interactionDraft = null,
                            onInteractionDraftChanged = {},
                            visualFirst = true,
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("مهره شماره ۱")
            .assertExists()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.onNodeWithText("۱ از ۴").assertExists()
        composeRule.onNodeWithContentDescription("سینی شمارش؛ ۱ از ۴ مهره شمرده شده").assertExists()
        composeRule.onNodeWithContentDescription("مهره شماره ۱").assertIsNotEnabled()

        // A selected token cannot be counted twice; the other tokens remain tappable.
        listOf("مهره شماره ۲", "مهره شماره ۳", "مهره شماره ۴").forEach { description ->
            composeRule.onNodeWithContentDescription(description).performClick()
        }
        composeRule.onNodeWithText("۴ از ۴").assertExists()
        composeRule.onNodeWithContentDescription("بازگرداندن آخرین لمس").performClick()
        composeRule.onNodeWithText("۳ از ۴").assertExists()
        composeRule.onNodeWithContentDescription("شروع دوباره").performClick()
        composeRule.onNodeWithText("۰ از ۴").assertExists()

        composeRule.runOnIdle {
            selectedAssetId.value = "leaf.token"
            tappedIds.value = emptyList()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithContentDescription("برگ شماره ۱")
            .assertExists()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.onNodeWithText("۱ از ۴").assertExists()
        composeRule.onNodeWithContentDescription("سینی شمارش؛ ۱ از ۴ برگ شمرده شده").assertExists()
        composeRule.onNodeWithContentDescription("برگ شماره ۱").assertIsNotEnabled()
    }
    @Test
    fun symbolMatchPromptKeepsOneObjectQuantityInTheVisualModel() {
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    ActivityPromptRenderer(
                        prompt = ActivityPrompt.CountTotal(
                            objectCount = 1,
                            objectAssetId = "bead.teal",
                            answerOptions = listOf(0, 1, 2),
                            layoutVariant = "finger-model",
                            questionMode = "symbol_match",
                        ),
                        currentTappedIds = emptyList(),
                        isCurrentCorrect = false,
                        onTapObject = {},
                        onSubmitNumber = {},
                        onSubmitChoice = {},
                        onResetCount = {},
                        onUndoCount = {},
                        interactionDraft = null,
                        onInteractionDraftChanged = {},
                        visualFirst = false,
                    )
                }
            }
        }

        composeRule.onNodeWithText("کدام عدد تعداد این گروه را نشان می‌دهد؟").assertExists()
        composeRule.onNodeWithContentDescription("مدل دو دست؛ ۱ انگشت بالا است").assertExists()
    }

    @Test
    fun symbolMatchPromptKeepsTwoObjectQuantityInTheVisualModel() {
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    ActivityPromptRenderer(
                        prompt = ActivityPrompt.CountTotal(
                            objectCount = 2,
                            objectAssetId = "bead.teal",
                            answerOptions = listOf(1, 2, 3),
                            layoutVariant = "finger-model",
                            questionMode = "symbol_match",
                        ),
                        currentTappedIds = emptyList(),
                        isCurrentCorrect = false,
                        onTapObject = {},
                        onSubmitNumber = {},
                        onSubmitChoice = {},
                        onResetCount = {},
                        onUndoCount = {},
                        interactionDraft = null,
                        onInteractionDraftChanged = {},
                        visualFirst = false,
                    )
                }
            }
        }

        composeRule.onNodeWithText("کدام عدد تعداد این گروه را نشان می‌دهد؟").assertExists()
        composeRule.onNodeWithContentDescription("مدل دو دست؛ ۲ انگشت بالا است").assertExists()
    }

    @Test
    fun fiveFrameFillsImmediatelyWithReduceMotionAndKeepsNumberChoiceTappable() {
        var submitted: Int? = null
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        ActivityPromptRenderer(
                            prompt = ActivityPrompt.CountTotal(
                                objectCount = 5,
                                objectAssetId = "leaf.token",
                                answerOptions = listOf(4, 5, 6),
                                layoutVariant = "five-frame",
                                questionMode = "symbol_match",
                            ),
                            currentTappedIds = emptyList(),
                            isCurrentCorrect = false,
                            onTapObject = {},
                            onSubmitNumber = { submitted = it },
                            onSubmitChoice = {},
                            onResetCount = {},
                            onUndoCount = {},
                            interactionDraft = null,
                            onInteractionDraftChanged = {},
                            visualFirst = true,
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("قاب پنج‌خانه‌ای، خانه‌های پر را بشمار").assertExists()
        composeRule.onAllNodesWithContentDescription("قاب پنج‌خانه‌ای؛ ۵ از پنج خانه پر").assertCountEquals(0)
        composeRule.onAllNodesWithText("۵ از ۵", substring = true).assertCountEquals(0)
        (1..5).forEach { cell ->
            composeRule.onNodeWithContentDescription(
                "خانهٔ ${cell.toPersianDigits()} از پنج؛ پر", useUnmergedTree = true,
            ).assertExists()
        }
        composeRule.onNode(hasText("۵") and hasClickAction())
            .assertHeightIsAtLeast(56.dp)
            .performClick()
        composeRule.runOnIdle { assertEquals(5, submitted) }
    }

    @Test
    fun fivePlusBoardShowsFiveBaseAndOneExtraWithoutPrintingTheTotalForSix() {
        var submitted: Int? = null
        composeRule.setContent {
            CompositionLocalProvider(
                LocalReduceMotion provides true,
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(1f, 1.5f),
            ) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        ActivityPromptRenderer(
                            prompt = ActivityPrompt.CountTotal(
                                objectCount = 6,
                                objectAssetId = "bead.teal",
                                answerOptions = listOf(5, 6, 7),
                                layoutVariant = "five-plus",
                                questionMode = "symbol_match",
                            ),
                            currentTappedIds = emptyList(),
                            isCurrentCorrect = false,
                            onTapObject = {},
                            onSubmitNumber = { submitted = it },
                            onSubmitChoice = {},
                            onResetCount = {},
                            onUndoCount = {},
                            interactionDraft = null,
                            onInteractionDraftChanged = {},
                            visualFirst = true,
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("گروه پایه").assertExists()
        composeRule.onNodeWithContentDescription("قاب پنج‌خانه‌ای؛ ۵ از پنج خانه پر", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("یک واحد اضافه").assertExists()
        composeRule.onNodeWithContentDescription(
            "یک مهره اضافه در کنار گروه پنج‌تایی",
            useUnmergedTree = true,
        ).assertExists()
        // The board shows five plus one, but never prints the total before the child chooses it.
        composeRule.onAllNodesWithText("۶").assertCountEquals(1)
        composeRule.onNode(hasText("۶") and hasClickAction()).performClick()
        composeRule.runOnIdle { assertEquals(6, submitted) }
    }

    @Test
    fun fivePlusBoardShowsFiveBaseAndTwoSeparateExtrasWithoutPrintingSeven() {
        var submitted: Int? = null
        composeRule.setContent {
            CompositionLocalProvider(
                LocalReduceMotion provides true,
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(1f, 1.5f),
            ) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        ActivityPromptRenderer(
                            prompt = ActivityPrompt.CountTotal(
                                objectCount = 7,
                                objectAssetId = "leaf.token",
                                answerOptions = listOf(6, 7, 8),
                                layoutVariant = "five-plus",
                                questionMode = "symbol_match",
                            ),
                            currentTappedIds = emptyList(),
                            isCurrentCorrect = false,
                            onTapObject = {},
                            onSubmitNumber = { submitted = it },
                            onSubmitChoice = {},
                            onResetCount = {},
                            onUndoCount = {},
                            interactionDraft = null,
                            onInteractionDraftChanged = {},
                            visualFirst = true,
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("گروه پایه").assertExists()
        composeRule.onNodeWithContentDescription("قاب پنج‌خانه‌ای؛ ۵ از پنج خانه پر", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("دو واحد اضافه").assertExists()
        composeRule.onNodeWithContentDescription(
            "واحد اضافهٔ اول؛ برگ در کنار گروه پنج‌تایی",
            useUnmergedTree = true,
        ).assertExists()
        composeRule.onNodeWithContentDescription(
            "واحد اضافهٔ دوم؛ برگ در کنار گروه پنج‌تایی",
            useUnmergedTree = true,
        ).assertExists()
        // The answer numeral is visible only once, as a selectable response option.
        composeRule.onAllNodesWithText("۷").assertCountEquals(1)
        composeRule.onNode(hasText("۷") and hasClickAction()).performClick()
        composeRule.runOnIdle { assertEquals(7, submitted) }
    }

    @Test
    fun subitizingClusterUsesLargePersianNumberChoicesOnProductionPromptPath() {
        var submitted: Int? = null
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        ActivityPromptRenderer(
                            prompt = ActivityPrompt.CountTotal(
                                objectCount = 3,
                                objectAssetId = "bead.teal",
                                answerOptions = listOf(2, 3, 4),
                                layoutVariant = "subitizing-dots",
                            ),
                            currentTappedIds = emptyList(),
                            isCurrentCorrect = false,
                            onTapObject = {},
                            onSubmitNumber = { submitted = it },
                            onSubmitChoice = {},
                            onResetCount = {},
                            onUndoCount = {},
                            interactionDraft = null,
                            onInteractionDraftChanged = {},
                            visualFirst = true,
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("خوشهٔ دیداری، به چیدمان گروه نگاه کن").assertExists()
        composeRule.onAllNodesWithContentDescription("خوشهٔ دیداری؛ ۳ مهره برای تشخیص سریع مقدار").assertCountEquals(0)
        composeRule.onNode(hasText("۳") and hasClickAction())
            .assertHeightIsAtLeast(56.dp)
            .performClick()
        composeRule.runOnIdle { assertEquals(3, submitted) }
    }

    @Test
    fun gardenLeafInspectionDoesNotConsumeAnswerAndNumberChoiceStillSubmits() {
        var submitted: Int? = null
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        ActivityPromptRenderer(
                            prompt = ActivityPrompt.CountTotal(
                                objectCount = 5,
                                objectAssetId = "leaf.token",
                                answerOptions = listOf(4, 5, 6),
                                layoutVariant = "new-layout",
                            ),
                            currentTappedIds = emptyList(),
                            isCurrentCorrect = false,
                            onTapObject = {},
                            onSubmitNumber = { submitted = it },
                            onSubmitChoice = {},
                            onResetCount = {},
                            onUndoCount = {},
                            interactionDraft = null,
                            onInteractionDraftChanged = {},
                            visualFirst = true,
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("برگ شمارهٔ ۱")
            .assertExists()
            .assertHeightIsAtLeast(56.dp)
            .performClick()
        composeRule.onNodeWithText("برگ شمارهٔ ۱ را بررسی می‌کنی.").assertExists()
        composeRule.runOnIdle { assertEquals(null, submitted) }
        composeRule.onNode(hasText("۵") and hasClickAction())
            .assertHeightIsAtLeast(56.dp)
            .performClick()
        composeRule.runOnIdle { assertEquals(5, submitted) }
    }

    @Test
    fun numberPathGardenStonesIlluminateTrailAndRemainTapAccessibleWithReduceMotion() {
        var selected: Int? = null
        var shownNumber by mutableStateOf(3)
        var relationLabel by mutableStateOf("بزرگ‌تر از")
        var answerOptions by mutableStateOf(listOf(2, 4, 5))
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        NumberPathBoard(
                            shownNumber = shownNumber,
                            relationLabel = relationLabel,
                            answerOptions = answerOptions,
                            enabled = true,
                            onSelect = { selected = it },
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithContentDescription("عدد ۵ روی مسیر")
            .assertExists()
            .assertHeightIsAtLeast(58.dp)
            .performClick()
        composeRule.onNodeWithContentDescription("عدد ۴ روی مسیر")
            .assert(hasStateDescription("ردپای مسیر روشن است"))
        composeRule.onNodeWithContentDescription("عدد ۲ روی مسیر")
            .assert(hasStateDescription("برای رفتن به این سنگ لمس کن"))
        composeRule.onNodeWithContentDescription("عدد ۵ روی مسیر")
            .assert(hasStateDescription("نشانگر روی این سنگ است؛ انتخاب‌شده"))
        composeRule.onNodeWithText("ردپای باغچه تا عدد ۵ روشن شده است.").assertExists()
        composeRule.runOnIdle {
            assertEquals(5, selected)
            shownNumber = 5
            relationLabel = "کوچک‌تر از"
            answerOptions = listOf(3, 4, 6)
            selected = null
        }
        composeRule.onNodeWithContentDescription("عدد ۳ روی مسیر").performClick()
        composeRule.onNodeWithContentDescription("عدد ۴ روی مسیر")
            .assert(hasStateDescription("ردپای مسیر روشن است"))
        composeRule.onNodeWithContentDescription("عدد ۶ روی مسیر")
            .assert(hasStateDescription("برای رفتن به این سنگ لمس کن"))
        composeRule.onNodeWithContentDescription("عدد ۳ روی مسیر")
            .assert(hasStateDescription("نشانگر روی این سنگ است؛ انتخاب‌شده"))
        composeRule.onNodeWithText("ردپای باغچه تا عدد ۳ روشن شده است.").assertExists()
        composeRule.runOnIdle { assertEquals(3, selected) }
    }

    @Test
    fun pairingBoardShowsAccessibleSpringConnectorAfterTapPairingWithReduceMotion() {
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        PairingBoard(
                            leftLabel = "سیب",
                            leftCount = 2,
                            rightLabel = "بشقاب",
                            rightCount = 2,
                            assetId = "bead.teal",
                            enabled = true,
                            initialDraft = null,
                            onDraftChanged = {},
                            onComplete = {},
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithContentDescription("سیب، ۱").performClick()
        composeRule.onNodeWithContentDescription("بشقاب، ۱").performClick()
        composeRule.onNodeWithContentDescription("اتصال جفت‌شده؛ ۱  ↔  ۱").assertExists()
    }

    @Test
    fun patternMissingSlotHintGlowAndSpringChoiceRemainAccessibleWithReduceMotion() {
        var chosen: String? = null
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        PatternChoiceBoard(
                            options = listOf("leaf", "star"),
                            enabled = true,
                            onSelect = { chosen = it },
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithContentDescription("جای خالی الگو؛ هالهٔ راهنما، گزینهٔ ادامه را انتخاب کن").assertExists()
        composeRule.onNodeWithContentDescription("گزینهٔ ۱: برگ")
            .assertExists()
            .assertHeightIsAtLeast(64.dp)
            .performClick()
        composeRule.runOnIdle { assertEquals("leaf", chosen) }
    }

    @Test
    fun curriculumAdventurePathShowsProgressAndKeepsUpcomingLessonsAvailableWithReduceMotion() {
        var opened: String? = null
        val lessons = listOf(
            LessonContent("lesson-one", "باغ کوچک", "شمارش", listOf("s1"), listOf(1), listOf("a1")),
            LessonContent("lesson-two", "باغ رنگی", "الگو", listOf("s2"), listOf(1), listOf("a2", "a3")),
            LessonContent("lesson-three", "باغ شکل‌ها", "شکل", listOf("s3"), listOf(1), listOf("a4")),
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        AdventureLessonPath(lessons, setOf("a1")) { opened = it }
                    }
                }
            }
        }
        composeRule.onNodeWithContentDescription("درس باغ کوچک").assertExists()
        composeRule.onNodeWithContentDescription("درس باغ رنگی").assertExists()
        composeRule.onNodeWithContentDescription("درس باغ شکل‌ها").assertExists()
        composeRule.onNodeWithContentDescription("درس باغ رنگی").performClick()
        composeRule.runOnIdle { assertEquals("lesson-two", opened) }
    }

    @Test
    fun compactMapKeepsLongLessonTitlesAndSeparateTargetsAt320RtlDoubleFont() {
        val title = "شمارش و مقایسهٔ میوه‌های رنگارنگ باغ کوچک"
        val lessons = listOf(
            LessonContent("first", title, "شمارش", listOf("s1"), listOf(1), listOf("a1")),
            LessonContent("second", "الگوها", "الگو", listOf("s2"), listOf(2), listOf("a2")),
        )
        var opened: String? = null
        composeRule.setContent {
            CompositionLocalProvider(
                LocalReduceMotion provides true,
                LocalDensity provides Density(1f, 2f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(320.dp)) {
                        AdventureLessonPath(lessons, emptySet()) { opened = it }
                    }
                }
            }
        }
        val first = composeRule.onNodeWithContentDescription("درس $title")
        val second = composeRule.onNodeWithContentDescription("درس الگوها")
        first.assertHeightIsAtLeast(90.dp).assertIsEnabled()
        second.assertHeightIsAtLeast(90.dp).assertIsEnabled()
        assertTrue(first.fetchSemanticsNode().boundsInRoot.bottom <= second.fetchSemanticsNode().boundsInRoot.top)
        first.performClick()
        composeRule.runOnIdle { assertEquals("first", opened) }
        second.performClick()
        composeRule.runOnIdle { assertEquals("second", opened) }
    }

    @Test
    fun tactilePrimaryButtonIsReadableAndTapAccessibleAt360RtlFontScaleWithReduceMotion() {
        var tapped = false
        composeRule.setContent {
            CompositionLocalProvider(
                LocalReduceMotion provides true,
                LocalDensity provides Density(1f, 1.5f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        Tactile3DButton(
                            labelFa = "شروع ماجراجویی",
                            onClick = { tapped = true },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("شروع ماجراجویی")
            .assertExists()
            .assertHeightIsAtLeast(56.dp)
            .performClick()
        composeRule.runOnIdle { assertEquals(true, tapped) }
    }

    @Test
    fun playfulErrorStateRetryActionIsAccessibleAndInvokedOnce() {
        var retries = 0
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        PlayfulErrorState(
                            messageFa = "بارگذاری بازی کامل نشد.",
                            onRetry = { retries += 1 },
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("بارگذاری بازی کامل نشد.").assertExists()
        composeRule.onNodeWithText("دوباره تلاش کنیم")
            .assertExists()
            .assertIsEnabled()
            .performClick()
        composeRule.runOnIdle { assertEquals(1, retries) }
    }

    @Test
    fun reviewLibraryUsesChildFacingGameLanguageForEmptyAndAvailableGames() {
        var activities by mutableStateOf<List<ActivityTask>>(emptyList())
        var selectedActivityId: String? = null
        val activity = ActivityTask(
            activityId = "review-copy-a1",
            lessonTitleFa = "باغ شمارش",
            lessonId = "review-copy-lesson",
            skillIds = listOf("MA-G1-CNT-001"),
            instructionFa = "مهره‌ها را بشمار.",
            prompt = ActivityPrompt.CountTotal(
                objectCount = 1,
                objectAssetId = "bead.teal",
                answerOptions = listOf(1),
            ),
            expectedAnswer = ExpectedAnswer.NumericValue(setOf(1)),
            hintsFa = emptyList(),
            correctFeedbackFa = "آفرین!",
            incorrectFeedbackFa = "یک بار دیگر نگاه کن.",
            explanationFa = null,
        )
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f, 1.5f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalReduceMotion provides true,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(320.dp)) {
                        ReviewLibraryScreen(
                            activities = activities,
                            onBack = {},
                            onSelectActivity = { selectedActivityId = it.activityId },
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("کدام بازی را انتخاب می‌کنی؟").assertExists()
        composeRule.onNodeWithText("فعلاً بازی‌ای برای انتخاب نیست.").assertExists()
        composeRule.onNodeWithText("وقتی بازی‌ها آماده باشند، می‌توانی یکی را از اینجا انتخاب کنی.")
            .assertExists()

        val secondActivity = activity.copy(
            activityId = "review-copy-a2",
            lessonTitleFa = "باغ الگو",
            lessonId = "review-copy-lesson-2",
            instructionFa = "رنگ‌ها را دنبال کن.",
        )
        composeRule.runOnIdle { activities = listOf(activity, secondActivity) }
        composeRule.onNodeWithText("۲ درس · ۲ بازی").assertExists()
        composeRule.onNodeWithText("بازی ۱").assertExists()
        composeRule.onNodeWithText("مهره‌ها را بشمار.").assertExists()
        composeRule.onAllNodesWithText("رنگ‌ها را دنبال کن.").assertCountEquals(0)
        composeRule.onNodeWithText("بازی")
            .assertIsEnabled()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.runOnIdle { assertEquals("review-copy-a1", selectedActivityId) }

        composeRule.onNodeWithContentDescription("نمایش بازی‌های درس باغ الگو")
            .assert(hasStateDescription("فهرست بازی‌های این درس بسته است"))
            .performClick()
        composeRule.onNodeWithText("رنگ‌ها را دنبال کن.").assertExists()
        composeRule.onAllNodesWithText("مهره‌ها را بشمار.").assertCountEquals(0)
        composeRule.onNodeWithContentDescription("بستن بازی‌های درس باغ الگو")
            .assert(hasStateDescription("فهرست بازی‌های این درس باز است"))
            .assertExists()
    }

    @Test
    fun countingCheckpointReopensAndRejectsDamagedFile() {
        val context = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val directory = java.io.File(context.cacheDir, "garden-test-" + java.util.UUID.randomUUID())
        check(directory.mkdir())
        val visible = mutableStateOf(true)
        val snapshot = GardenDraft(
            step = GardenStep.TRANSFER,
            beads = countingBeadIds,
            selectedLeaf = 3,
            pairs = listOf(5, 0, 0, 2, 0),
        )
        try {
            GardenCheckpoint.save(directory, snapshot)
            composeRule.setContent {
                MaterialTheme {
                    if (visible.value) {
                        CountingCorrespondencePreview(
                            onExit = { visible.value = false },
                            onCompare = {},
                            directory = directory,
                        )
                    }
                }
            }
            fun resume() {
                val label = "ادامه از جای قبلی · کنار آب"
                composeRule.waitUntil(5_000) {
                    composeRule.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty()
                }
                composeRule.onNodeWithText(label).performScrollTo().performClick()
            }
            resume()
            composeRule.onNodeWithContentDescription("خانهٔ ۲").performScrollTo().performClick()
            composeRule.onNodeWithText("ذخیره و خروج").performScrollTo().performClick()
            composeRule.waitUntil(5_000) { !visible.value }
            composeRule.waitForIdle()
            assertEquals(snapshot.copy(selectedLeaf = 0, pairs = listOf(5, 3, 0, 2, 0)), GardenCheckpoint.load(directory))
            composeRule.runOnIdle { visible.value = true }
            resume()
            composeRule.onNodeWithContentDescription("خانهٔ ۲").assert(hasStateDescription("دارای برگ ۳"))
            java.io.File(directory, GardenDraft.VERSION).writeText("broken")
            val failure = runCatching { GardenCheckpoint.load(directory) }.exceptionOrNull()
            assertEquals(true, failure is java.io.IOException)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun countingCandidateRestoresPairsAndRequiresEveryLeafExactlyOnce() {
        val restore = StateRestorationTester(composeRule)
        restore.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalReduceMotion provides true,
            ) {
                MaterialTheme {
                    Surface(Modifier.size(320.dp, 600.dp)) { CountingVerticalSliceScreen(onExit = {}) }
                }
            }
        }
        fun next() = composeRule.onNodeWithText("ادامه").assertIsEnabled().performClick()
        fun tap(name: String) = composeRule.onNodeWithContentDescription(name).performScrollTo().performClick()
        next()
        for (n in listOf("۴", "۱", "۳", "۲")) tap("مهره $n")
        next()
        for (n in listOf("۲", "۱", "۳")) tap("برگ $n")
        next()
        composeRule.onNodeWithText(GardenStep.SAY.cue).assertExists()
        next()
        composeRule.onNodeWithText("ادامه").assertIsNotEnabled()
        tap("برگ ۲")
        next()
        tap("برگ ۵")
        tap("خانهٔ ۱")
        restore.emulateSavedInstanceStateRestore()
        composeRule.onNodeWithContentDescription("خانهٔ ۱").assert(hasStateDescription("دارای برگ ۵"))
        tap("خانهٔ ۱")
        composeRule.onNodeWithContentDescription("خانهٔ ۱").assert(hasStateDescription("خالی"))
        for ((leaf, slot) in listOf("۵" to "۳", "۱" to "۲", "۴" to "۱", "۲" to "۵", "۳" to "۴")) {
            composeRule.onNodeWithText("ادامه").assertIsNotEnabled()
            tap("برگ $leaf")
            tap("خانهٔ $slot")
        }
        next()
        composeRule.onNodeWithText(GardenStep.REFLECT.cue).assertExists()
    }

    @Test
    fun countingReflectionCanFindAndUndoAMissingMark() {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalReduceMotion provides true,
            ) {
                MaterialTheme { Surface(Modifier.width(320.dp)) { CountingReflection() } }
            }
        }
        composeRule.onNodeWithContentDescription("برگ ۳").performClick()
        composeRule.onNodeWithContentDescription("برگ ۱").performClick()
        composeRule.onNodeWithText("زیر کدوم برگ هنوز خالیه؟").assertExists()
        val middle = composeRule.onNodeWithContentDescription("برگ ۲")
        middle.assertHeightIsAtLeast(48.dp).performClick()
        composeRule.onNodeWithText("زیر هر برگ یک نشونه هست!").assertExists()
        middle.performClick()
        composeRule.onNodeWithText("زیر کدوم برگ هنوز خالیه؟").assertExists()
    }

    @Test
    fun lessonCompletionKeepsReflectionAndNextActionAccessibleAt320RtlDoubleFontScale() {
        var continued = false
        var openedHome = false
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f, 2f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalReduceMotion provides true,
            ) {
                MaterialTheme {
                    Surface(Modifier.size(320.dp, 560.dp)) {
                        LessonCompleteScreen(
                            lessonTitle = "بشمار و تعداد کل را پیدا کن",
                            activityCount = 5,
                            evidenceNarrative = "امروز با مهره‌ها و برگ‌ها کار کردی.",
                            evidencePrompt = "چطور مطمئن شدی هیچ برگی جا نمانده؟",
                            onContinue = { continued = true },
                            onHome = { openedHome = true },
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("آفرین! یک درس را تمام کردی").assertExists()
        composeRule.onNodeWithText("۵ بازی را انجام دادی.")
            .performScrollTo()
            .assertExists()
        composeRule.onNodeWithText("امروز با مهره‌ها و برگ‌ها کار کردی.")
            .performScrollTo()
            .assertExists()
        composeRule.onNodeWithText("چطور مطمئن شدی هیچ برگی جا نمانده؟")
            .performScrollTo()
            .assertExists()
        composeRule.onAllNodesWithText("یادداشت ماجراجویی").assertCountEquals(0)
        composeRule.onAllNodesWithText("شواهد را دیدم؛ ادامهٔ ماجراجویی").assertCountEquals(0)

        // The primary action stays in Scaffold.bottomBar, outside the scrollable recap.
        composeRule.onNodeWithText("بریم بازی بعدی!")
            .assertIsEnabled()
            .performClick()
        composeRule.runOnIdle { assertTrue(continued) }

        composeRule.onNodeWithText("بازگشت به خانه").assertIsEnabled().performClick()
        composeRule.runOnIdle { assertTrue(openedHome) }
    }

    @Test
    fun lessonIntroShowsTheLessonSpecificMissionHook() {
        val storyStage = LessonStageContent(
            stageId = "story_context",
            titleFa = "۱. داستان و موقعیت",
            objectiveFa = "آشنایی با داستان شمارش",
            experienceFa = "در باغچه مهره‌ها را پیدا کن.",
            componentIds = emptyList(),
            hookTitleFa = "باغچهٔ مهره‌ها منتظر توست!",
            narrativeFa = "چند مهره در باغچه افتاده‌اند.",
            childPromptFa = "چه چیزهایی را می‌بینی؟",
        )
        val lesson = LessonContent(
            lessonId = "g1-counting-001",
            titleFa = "بشمار و تعداد کل را پیدا کن",
            objectiveFa = "شمارش مجموعه",
            skillIds = emptyList(),
            relatedSections = listOf(1),
            activityIds = emptyList(),
            stageMap = listOf(storyStage),
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme {
                    Surface(Modifier.size(320.dp, 700.dp)) {
                        LessonIntroScreen(
                            lesson = lesson,
                            onStart = {},
                            onBack = {},
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("باغچهٔ مهره‌ها منتظر توست!").assertExists()
        composeRule.onNodeWithText("داستان").assertExists()
        composeRule.onNodeWithText("شروع بازی!").assertExists()
        composeRule.onAllNodesWithText("بیا کشف کنیم!").assertCountEquals(0)
    }

    @Test
    fun lessonCompletionShowsOnlyRecordedPracticeWithoutInternalSkillIds() {
        val skillId = "MA-G1-CNT-001"
        val skill = SkillDefinition(
            skillId = skillId,
            domainCode = "CNT",
            domainTitleFa = "شمارش و حس مقدار",
            observableGoalFa = "هر مهره را فقط یک بار می‌شماری.",
            prerequisiteSkillIds = emptyList(),
            relatedSections = listOf(1),
        )
        val attempted = ActivityTask(
            activityId = "count-a1",
            lessonTitleFa = "بشمار",
            lessonId = "lesson-count",
            objectiveFa = "شمارش مهره‌ها",
            skillIds = listOf(skillId),
            instructionFa = "بازی با مهره‌ها را انجام بده.",
            prompt = ActivityPrompt.CountTotal(2, "bead", listOf(1, 2, 3)),
            expectedAnswer = ExpectedAnswer.NumericValue(setOf(2)),
            hintsFa = emptyList(),
            correctFeedbackFa = "آفرین",
            incorrectFeedbackFa = "دوباره نگاه کن",
            explanationFa = null,
        )
        val notAttempted = attempted.copy(
            activityId = "count-a2",
            objectiveFa = "شمارش برگ‌ها",
            instructionFa = "بازی با برگ‌ها را انجام بده.",
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme {
                    Surface(Modifier.size(320.dp, 700.dp)) {
                        LessonCompleteScreen(
                            lessonTitle = "بشمار و تعداد کل را پیدا کن",
                            activityCount = 2,
                            activities = listOf(attempted, notAttempted),
                            evidenceNarrative = "امروز با مهره‌ها کار کردی.",
                            evidencePrompt = "چه چیزی را شمردی؟",
                            onContinue = {},
                            onHome = {},
                            evidenceSkillIds = listOf(skillId),
                            skillDefinitions = listOf(skill),
                            skillEvidence = mapOf(
                                skillId to SkillEvidenceRecord(
                                    skillId = skillId,
                                    attemptCount = 1,
                                    correctAttemptCount = 1,
                                    activitiesSeen = setOf("count-a1"),
                                    hintsUsed = 0,
                                ),
                            ),
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("ردّ بازی‌های تو").assertExists()
        composeRule.onNodeWithText("۱ بازی در ردّ بازی‌هایت ثبت شده.").assertExists()
        composeRule.onAllNodesWithText("بازی با مهره‌ها را انجام بده.").assertCountEquals(0)
        composeRule.onNodeWithContentDescription("نمایش جزئیات ردّ بازی‌ها").performClick()
        composeRule.onNodeWithContentDescription("بستن جزئیات ردّ بازی‌ها").assertExists()
        composeRule.onNodeWithText("شمارش و حس مقدار").performScrollTo().assertExists()
        composeRule.onNodeWithText("بازی‌هایی که امتحان کردی").performScrollTo().assertExists()
        composeRule.onNodeWithText("بازی با مهره‌ها را انجام بده.").performScrollTo().assertExists()
        composeRule.onAllNodesWithText("بازی با برگ‌ها را انجام بده.").assertCountEquals(0)
        composeRule.onAllNodesWithText(skillId).assertCountEquals(0)
    }

    @Test
    fun lessonCompletionDoesNotInventPracticeWhenNoEvidenceWasRecorded() {
        val skillId = "MA-G1-CNT-001"
        val skill = SkillDefinition(
            skillId = skillId,
            domainCode = "CNT",
            domainTitleFa = "شمارش و حس مقدار",
            observableGoalFa = "هر مهره را فقط یک بار می‌شماری.",
            prerequisiteSkillIds = emptyList(),
            relatedSections = listOf(1),
        )
        val activity = ActivityTask(
            activityId = "count-a1",
            lessonTitleFa = "بشمار",
            lessonId = "lesson-count",
            objectiveFa = "شمارش مهره‌ها",
            skillIds = listOf(skillId),
            instructionFa = "بازی با مهره‌ها را انجام بده.",
            prompt = ActivityPrompt.CountTotal(2, "bead", listOf(1, 2, 3)),
            expectedAnswer = ExpectedAnswer.NumericValue(setOf(2)),
            hintsFa = emptyList(),
            correctFeedbackFa = "آفرین",
            incorrectFeedbackFa = "دوباره نگاه کن",
            explanationFa = null,
        )
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.size(320.dp, 700.dp)) {
                    LessonCompleteScreen(
                        lessonTitle = "بشمار و تعداد کل را پیدا کن",
                        activityCount = 1,
                        activities = listOf(activity),
                        evidenceNarrative = "",
                        evidencePrompt = "",
                        onContinue = {},
                        onHome = {},
                        evidenceSkillIds = listOf(skillId),
                        skillDefinitions = listOf(skill),
                        skillEvidence = emptyMap(),
                    )
                }
            }
        }

        composeRule.onNodeWithText("ردّ بازی‌های تو").assertExists()
        composeRule.onNodeWithText("می‌توانی بازی‌هایی را که انجام دادی اینجا ببینی.").assertExists()
        composeRule.onAllNodesWithText("هنوز بازی‌ای از این بخش در ردّ بازی‌هایت ثبت نشده.").assertCountEquals(0)
        composeRule.onNodeWithContentDescription("نمایش جزئیات ردّ بازی‌ها").performClick()
        composeRule.onNodeWithContentDescription("بستن جزئیات ردّ بازی‌ها").assertExists()
        composeRule.onNodeWithText("هنوز بازی‌ای از این بخش در ردّ بازی‌هایت ثبت نشده.")
            .performScrollTo()
            .assertExists()
        composeRule.onAllNodesWithText("بازی با مهره‌ها را انجام بده.").assertCountEquals(0)
        composeRule.onAllNodesWithText(skillId).assertCountEquals(0)
    }

    @Test
    fun playfulLoadingStateRemainsReadableWithReduceMotionEnabled() {
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        PlayfulLoadingState(
                            titleFa = "در حال آماده‌سازی مسیر…",
                            messageFa = "راهنمای قطب‌نما دارد وسایل بازی را مرتب می‌کند.",
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("در حال آماده‌سازی مسیر…").assertExists()
        composeRule.onNodeWithText("راهنمای قطب‌نما دارد وسایل بازی را مرتب می‌کند.").assertExists()
    }

    @Test
    fun pilotBottomFeedbackPanelStaysReadableAt360RtlFontScaleWithReduceMotion() {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalReduceMotion provides true,
                LocalDensity provides Density(1f, 1.5f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        PilotBottomFeedbackPanel(
                            hintFa = "از روی تعداد برگ‌ها دوباره بشمار.",
                            feedbackTitleFa = "یک‌بار دیگر نگاه کن",
                            feedbackMessageFa = "هر برگ را فقط یک بار بشمار.",
                            feedbackStrategyFa = "از سمت راست شروع کن و یکی‌یکی پیش برو.",
                            isCorrect = false,
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("پنل بازخورد پایین").assertExists()
        composeRule.onNodeWithText("یک‌بار دیگر نگاه کن").assertExists()
        composeRule.onAllNodesWithText("از سمت راست شروع کن و یکی‌یکی پیش برو.").assertCountEquals(0)
        composeRule.onNodeWithContentDescription("روش پیشنهادی")
            .assertHeightIsAtLeast(48.dp)
            .assert(hasStateDescription("روش پیشنهادی بسته است"))
            .assert(hasClickAction())
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("روش پیشنهادی")
            .assert(hasStateDescription("روش پیشنهادی باز است"))
        composeRule.onNodeWithText("کمتر").assertExists()
        composeRule.onNodeWithText("از سمت راست شروع کن و یکی‌یکی پیش برو.").performScrollTo().assertExists()
        composeRule.onNodeWithContentDescription("روش پیشنهادی").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("روش پیشنهادی")
            .assert(hasStateDescription("روش پیشنهادی بسته است"))
        composeRule.onNodeWithText("دیدن روش").assertExists()
        composeRule.onAllNodesWithText("از سمت راست شروع کن و یکی‌یکی پیش برو.").assertCountEquals(0)
    }

    @Test
    fun expandedFeedbackStrategyCollapsesWhenNewActivityFeedbackArrives() {
        var nextFeedback by mutableStateOf(false)
        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    Column {
                        Button(onClick = { nextFeedback = true }) { Text("فعالیت بعدی") }
                        PilotBottomFeedbackPanel(
                            hintFa = null,
                            feedbackTitleFa = "راهنمایی",
                            feedbackMessageFa = "با دقت نگاه کن.",
                            feedbackStrategyFa = if (nextFeedback) "راهبرد فعالیت تازه" else "راهبرد فعالیت قبلی",
                            isCorrect = false,
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("روش پیشنهادی").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("روش پیشنهادی")
            .assert(hasStateDescription("روش پیشنهادی باز است"))
        composeRule.onNodeWithText("فعالیت بعدی").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("روش پیشنهادی")
            .assert(hasStateDescription("روش پیشنهادی بسته است"))
        composeRule.onAllNodesWithText("راهبرد فعالیت تازه").assertCountEquals(0)
    }

    @Test
    fun learningEngagementCardShowsStarsMissionAndCollectedLessonBadgesInRtl() {
        val summary = LearningEngagementBuilder.build(
            LearningTrailSummary(
                lessons = listOf(
                    LessonTrailItem(
                        lessonId = "lesson-counting",
                        titleFa = "باغ شمارش",
                        objectiveFa = "شمارش",
                        status = LessonTrailStatus.COMPLETED,
                        completedActivityCount = 3,
                        totalActivityCount = 3,
                        skillsWithEvidence = 1,
                        totalSkillCount = 1,
                    ),
                    LessonTrailItem(
                        lessonId = "lesson-pattern",
                        titleFa = "باغ الگو",
                        objectiveFa = "الگو",
                        status = LessonTrailStatus.IN_PROGRESS,
                        completedActivityCount = 1,
                        totalActivityCount = 3,
                        skillsWithEvidence = 1,
                        totalSkillCount = 1,
                    ),
                ),
                completedLessonCount = 1,
                totalLessonCount = 2,
                completedActivityCount = 4,
                totalActivityCount = 6,
            ),
        )
        composeRule.setContent {
            CompositionLocalProvider(
                LocalReduceMotion provides true,
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(1f, 1.5f),
            ) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        LearningEngagementCard(summary, compact = true)
                    }
                }
            }
        }

        composeRule.onNodeWithText("پاداش‌های مسیر").assertExists()
        composeRule.onNodeWithText("۴ از ۶").assertExists()
        composeRule.onNodeWithText("جزئیات")
            .assert(hasStateDescription("جزئیات بسته است"))
            .assertExists()
        composeRule.onNodeWithContentDescription(
            "پاداش‌های مسیر؛ ستاره‌ها: ۴ از ۶؛ برای دیدن مأموریت و نشان‌ها، جزئیات را باز کن",
        ).assertExists()
        composeRule.onAllNodesWithText("سه قدم نخست").assertCountEquals(0)
        composeRule.onAllNodesWithText("مجموعهٔ نشان‌ها").assertCountEquals(0)

        composeRule.onNodeWithText("جزئیات").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("بستن")
            .assert(hasStateDescription("جزئیات باز است"))
            .assertExists()
        composeRule.onNodeWithText("سه قدم نخست").assertExists()
        composeRule.onNodeWithText("سه بازی متفاوت را کامل کردی؛ آفرین!").assertExists()
        composeRule.onNodeWithText("مجموعهٔ نشان‌ها").assertExists()
        composeRule.onNodeWithText("باغ شمارش").assertExists()
        composeRule.onNodeWithContentDescription(
            "ستاره‌ها: ۴ از ۶؛ مأموریت سه قدم نخست: ۳ از ۳؛ نشان‌های جمع‌آوری‌شده: ۱ از ۲",
        ).assertExists()

        composeRule.onNodeWithText("بستن").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("جزئیات").assertExists()
        composeRule.onAllNodesWithText("سه قدم نخست").assertCountEquals(0)
        composeRule.onAllNodesWithText("مجموعهٔ نشان‌ها").assertCountEquals(0)
        composeRule.onNodeWithContentDescription(
            "پاداش‌های مسیر؛ ستاره‌ها: ۴ از ۶؛ برای دیدن مأموریت و نشان‌ها، جزئیات را باز کن",
        ).assertExists()
    }

    @Test
    fun longBottomFeedbackScrollsIndependentlyAtSmallWidthAndLargeFontScale() {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalReduceMotion provides true,
                LocalDensity provides Density(1f, 1.5f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        Column {
                            PilotBottomFeedbackPanel(
                                hintFa = "برای پاسخ، از اولین شیء شروع کن و هرکدام را فقط یک‌بار بشمار. اگر گروه‌ها نزدیک‌اند، آن‌ها را جدا نگه دار و دوباره تعداد را بررسی کن.",
                                feedbackTitleFa = "یک‌بار دیگر با دقت نگاه کن",
                                feedbackMessageFa = "پاسخ هنوز درست نیست. تعداد هر گروه را جداگانه پیدا کن و سپس مقدارها را با هم مقایسه کن. عجله لازم نیست.",
                                feedbackStrategyFa = "اشیا را یکی‌یکی جابه‌جا کن، هرکدام را در یک جای مشخص بگذار و پس از پایان شمارش، تعداد را دوباره از ابتدا مرور کن.",
                                isCorrect = false,
                            )
                            Tactile3DButton(labelFa = "راهنمایی بعدی", onClick = {})
                        }
                    }
                }
            }
        }

        val panel = composeRule.onNodeWithContentDescription("پنل بازخورد پایین")
        panel.assertExists()
        val panelHeight = panel.fetchSemanticsNode().boundsInRoot.height
        assertTrue("feedback panel must stay within its 132dp viewport at density 1", panelHeight <= 132f)
        composeRule.onAllNodesWithText(
            "اشیا را یکی‌یکی جابه‌جا کن، هرکدام را در یک جای مشخص بگذار و پس از پایان شمارش، تعداد را دوباره از ابتدا مرور کن."
        ).assertCountEquals(0)
        composeRule.onNode(hasScrollAction()).assertExists()
        composeRule.onNodeWithText("راهنمایی بعدی").assertExists()
        composeRule.onNodeWithText("یک‌بار دیگر با دقت نگاه کن").assertExists()
        composeRule.onNodeWithContentDescription("روش پیشنهادی")
            .assert(hasStateDescription("روش پیشنهادی بسته است"))
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.onNodeWithContentDescription("روش پیشنهادی")
            .assert(hasStateDescription("روش پیشنهادی باز است"))
        composeRule.onNodeWithText(
            "اشیا را یکی‌یکی جابه‌جا کن، هرکدام را در یک جای مشخص بگذار و پس از پایان شمارش، تعداد را دوباره از ابتدا مرور کن."
        ).performScrollTo().assertExists()
    }

    @Test
    fun windingGardenPathKeepsUpcomingCircularNodesAccessibleInRtlWithReduceMotion() {
        var opened: String? = null
        val lessons = listOf(
            LessonContent("spiral-one", "باغ نخست", "شمارش", listOf("s1"), listOf(1), listOf("p1")),
            LessonContent("spiral-two", "باغ دوم", "الگو", listOf("s2"), listOf(1), listOf("p2")),
            LessonContent("spiral-three", "باغ سوم", "شکل", listOf("s3"), listOf(1), listOf("p3")),
            LessonContent("spiral-four", "باغ چهارم", "داده", listOf("s4"), listOf(1), listOf("p4")),
        )
        composeRule.setContent {
            CompositionLocalProvider(
                LocalReduceMotion provides true,
                LocalDensity provides Density(1f, 1.5f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        AdventureLessonPath(lessons, setOf("p1")) { opened = it }
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("درس باغ نخست").assertExists().assertHeightIsAtLeast(70.dp)
        val firstNodeTop = composeRule.onNodeWithContentDescription("درس باغ نخست")
            .fetchSemanticsNode().boundsInRoot.top
        val secondNodeTop = composeRule.onNodeWithContentDescription("درس باغ دوم")
            .fetchSemanticsNode().boundsInRoot.top
        composeRule.runOnIdle { assertEquals(true, secondNodeTop > firstNodeTop) }
        val secondLessonRow = composeRule.onNodeWithContentDescription("درس باغ دوم")
        val secondLessonBounds = secondLessonRow.fetchSemanticsNode().boundsInRoot
        composeRule.runOnIdle {
            assertTrue("The whole lesson row should be a generous tap target", secondLessonBounds.width >= 350f)
        }
        secondLessonRow
            .assertExists()
            .assert(hasClickAction())
            .assertIsEnabled()
            .assertHeightIsAtLeast(90.dp)
            .performClick()
        composeRule.runOnIdle { assertEquals("spiral-two", opened) }
        composeRule.onNodeWithContentDescription("درس باغ سوم")
            .assertExists()
            .assertIsEnabled()
            .performClick()
        composeRule.runOnIdle { assertEquals("spiral-three", opened) }
    }

    @Test
    fun visualFirstPromptCuesUseConsistentVectorIconsAndAccessibleDescriptions() {
        val cues = PromptCueKind.values().map { kind ->
            kind to "توضیح دسترس‌پذیر ${kind.name}"
        }
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        Column(Modifier.verticalScroll(rememberScrollState())) {
                            cues.forEach { (kind, description) ->
                                PromptVisualCue(
                                    kind = kind,
                                    shortLabel = "نشانهٔ دیداری",
                                    fullDescription = description,
                                )
                            }
                        }
                    }
                }
            }
        }

        cues.forEach { (_, description) ->
            composeRule.onNodeWithContentDescription(description).assertExists()
        }
        composeRule.onAllNodesWithText("نشانهٔ دیداری").assertCountEquals(cues.size)
    }

    @Test
    fun curriculumSectionSixCanRenderAndOpenItsWorldTwoLesson() {
        var opened: String? = null
        val section = CurriculumSection(
            sectionNumber = 6,
            printedPageStart = 36,
            printedPageEnd = 42,
            workingTitleFa = "آمادگی جمع و تفریق با مدل عینی",
            focusSummaryFa = "ترکیب و برداشتن با اشیای دیداری",
            worldId = "world-2",
            skillIds = listOf("MA-G1-ADD-001"),
            pilotActivityIds = listOf("world2-activity-a1"),
            pilotSkillIds = listOf("MA-G1-ADD-001"),
            statusLabelFa = "در صف تولید",
        )
        val lesson = LessonContent(
            lessonId = "g1-world2-combine-001",
            titleFa = "اردوگاه گروه‌های عددی",
            objectiveFa = "تمرین ترکیب گروه‌ها",
            skillIds = listOf("MA-G1-ADD-001"),
            relatedSections = listOf(6),
            activityIds = listOf("world2-activity-a1", "world2-activity-a2"),
        )

        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        CurriculumSectionRow(
                            section = section,
                            lessons = listOf(lesson),
                            completedActivityIds = emptySet(),
                            onOpenLesson = { opened = it },
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("درس اردوگاه گروه‌های عددی")
            .assertExists()
            .assertIsEnabled()
            .performClick()
        composeRule.runOnIdle { assertEquals("g1-world2-combine-001", opened) }
    }


    @Test
    fun laterLessonCanBeOpenedBeforeEarlierLessonIsCompleted() {
        var openedLessonId: String? = null
        val lessons = listOf(
            LessonContent("lesson-1", "شمارش", "شمارش اشیا", listOf("count"), listOf(1), listOf("a1")),
            LessonContent("lesson-2", "الگو", "ادامه الگو", listOf("pattern"), listOf(2), listOf("b1")),
        )
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    AdventureLessonPath(
                        lessons = lessons,
                        completedActivityIds = emptySet(),
                        onOpenLesson = { openedLessonId = it },
                    )
                }
            }
        }
        composeRule.onNodeWithContentDescription("درس الگو").performClick()
        composeRule.runOnIdle { assertEquals("lesson-2", openedLessonId) }
    }

    @Test
    fun pilotActionsHideExhaustedHintsAndKeepRetryAvailable() {
        var retries = 0
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        PilotActivityActions(
                            isCorrect = false,
                            isIncorrect = true,
                            isReviewMode = false,
                            lessonStep = 1,
                            lessonActivityCount = 3,
                            hintsUsed = 2,
                            hintCount = 2,
                            onNext = {},
                            onRetry = { retries += 1 },
                            onRevealHint = {},
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("دوباره تلاش کن")
            .assertExists()
            .assertHeightIsAtLeast(56.dp)
            .performClick()
        composeRule.runOnIdle { assertEquals(1, retries) }
        composeRule.onAllNodesWithText("راهنمایی ۲/۲").assertCountEquals(0)
    }

    @Test
    fun pilotActionsOfferOnlyAvailableHintsAndAdvanceAfterCorrectAnswer() {
        var isCorrect by mutableStateOf(false)
        var hintsUsed by mutableStateOf(0)
        var nextCount = 0
        var hintCount = 0
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        PilotActivityActions(
                            isCorrect = isCorrect,
                            isIncorrect = false,
                            isReviewMode = false,
                            lessonStep = 1,
                            lessonActivityCount = 3,
                            hintsUsed = hintsUsed,
                            hintCount = 2,
                            onNext = { nextCount += 1 },
                            onRetry = {},
                            onRevealHint = { hintCount += 1; hintsUsed += 1 },
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("راهنمایی ۰/۲").assertExists().performClick()
        composeRule.runOnIdle { assertEquals(1, hintsUsed); assertEquals(1, hintCount) }
        composeRule.onNodeWithText("راهنمایی ۱/۲").assertExists()
        composeRule.runOnIdle { isCorrect = true }
        composeRule.onNodeWithText("بازی بعدی").assertExists().performClick()
        composeRule.runOnIdle { assertEquals(1, nextCount) }
        composeRule.onAllNodesWithText("راهنمایی ۱/۲").assertCountEquals(0)
    }

    @Test
    fun compactFeedbackKeepsGuidanceCollapsedUntilRequested() {
        val feedbackMessage = "این بار گروه را دوباره بررسی کن."
        val strategy = "هر برگ را یکی‌یکی بشمار."
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    FeedbackPanel(
                        feedback = FeedbackPresentation(
                            kind = FeedbackKind.COUNT_TOTAL_REVIEW,
                            titleFa = "دوباره تعداد کل را پیدا کنیم",
                            messageFa = feedbackMessage,
                            strategyTitleFa = "روش پیشنهادی",
                            strategyFa = strategy,
                            retryAllowed = true,
                        ),
                        isCorrect = false,
                        compactStudent = true,
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription(
            "بازخورد تازه است؛ برای خواندن پیام و راهبرد، دکمهٔ نمایش راهنمای پاسخ را انتخاب کن."
        ).assertExists()
        composeRule.onAllNodesWithText(feedbackMessage).assertCountEquals(0)
        composeRule.onAllNodesWithText(strategy).assertCountEquals(0)

        composeRule.onNodeWithContentDescription("نمایش راهنمای پاسخ").performClick()

        composeRule.onNodeWithText(feedbackMessage).assertExists()
        composeRule.onNodeWithText("روش پیشنهادی").assertExists()
        composeRule.onNodeWithText(strategy).assertExists()
    }



    @Test
    fun largeNumberChoicesWrapAndKeepTheirOwnValuesInRtl() {
        var answer: Int? = null
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f, 2f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalReduceMotion provides true,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(260.dp)) {
                        NumberOptions(listOf(10, 11, 12), enabled = true) { answer = it }
                    }
                }
            }
        }
        val first = composeRule.onNodeWithText("۱۰")
        val last = composeRule.onNodeWithText("۱۲")
        first.assertHeightIsAtLeast(60.dp).assertWidthIsAtLeast(60.dp)
        assertTrue(last.fetchSemanticsNode().boundsInRoot.top >= first.fetchSemanticsNode().boundsInRoot.bottom)
        last.performClick()
        composeRule.runOnIdle { assertEquals(12, answer) }
    }

    @Test
    fun countingUndoAndResetStayDistinctAndDisableTogether() {
        var action by mutableStateOf("")
        composeRule.setContent {
            MaterialTheme {
                CountingEditActions(
                    enabled = action != "reset",
                    visualFirst = true,
                    onUndo = { action = "undo" },
                    onReset = { action = "reset" },
                )
            }
        }
        val undo = composeRule.onNodeWithContentDescription("بازگرداندن آخرین لمس")
        val reset = composeRule.onNodeWithContentDescription("شروع دوباره")
        undo.assertHeightIsAtLeast(48.dp).performClick()
        composeRule.runOnIdle { assertEquals("undo", action) }
        reset.assertHeightIsAtLeast(48.dp).performClick()
        composeRule.runOnIdle { assertEquals("reset", action) }
        undo.assertIsNotEnabled()
        reset.assertIsNotEnabled()
    }

    @Test
    fun correctFeedbackReplacesOldHintAndDoesNotRepeatMatchingMessage() {
        var correct by mutableStateOf(false)
        composeRule.setContent {
            CompositionLocalProvider(LocalReduceMotion provides true) {
                MaterialTheme {
                    PilotBottomFeedbackPanel(
                        hintFa = "برگ‌ها را بشمار",
                        feedbackTitleFa = if (correct) "درست شمردی" else null,
                        feedbackMessageFa = if (correct) "درست شمردی" else null,
                        feedbackStrategyFa = null,
                        isCorrect = correct,
                    )
                }
            }
        }
        composeRule.onNodeWithText("برگ‌ها را بشمار").assertIsDisplayed()
        composeRule.runOnIdle { correct = true }
        composeRule.onAllNodesWithText("برگ‌ها را بشمار").assertCountEquals(0)
        composeRule.onAllNodesWithText("درست شمردی").assertCountEquals(1)
        composeRule.onNodeWithContentDescription("پاسخ درست").assertExists()
    }

    @Test
    fun replacingScrolledFeedbackShowsTheStartOfTheNextHint() {
        var hint by mutableStateOf("اول بشمار")
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f, 2f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalReduceMotion provides true,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(320.dp)) {
                        PilotBottomFeedbackPanel(
                            hintFa = hint,
                            feedbackTitleFa = null,
                            feedbackMessageFa = "با هم نگاه کنیم. ".repeat(20),
                            feedbackStrategyFa = "از سمت راست شروع کن.",
                            isCorrect = false,
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithContentDescription("روش پیشنهادی").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle { hint = "حالا مقایسه کن" }
        composeRule.onNodeWithText("حالا مقایسه کن").assertIsDisplayed()
    }

    @Test
    fun pilotBottomFeedbackRevealsStrategyOnlyWhenRequested() {
        val strategy = "گروه اول را بشمار و سپس برگ‌های گروه دوم را هم بشمار."
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    PilotBottomFeedbackPanel(
                        hintFa = "به اشیا یکی‌یکی نگاه کن.",
                        feedbackTitleFa = "دو گروه را با هم جمع کنیم",
                        feedbackMessageFa = "این بار تعداد هر دو گروه را دوباره بررسی کن.",
                        feedbackStrategyFa = strategy,
                        isCorrect = false,
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("روش پیشنهادی").assertExists()
        composeRule.onAllNodesWithText(strategy).assertCountEquals(0)

        composeRule.onNodeWithContentDescription("روش پیشنهادی").performClick()

        composeRule.onNodeWithText(strategy).assertExists()
        composeRule.onNodeWithContentDescription("روش پیشنهادی").assertExists()
    }



    @Test
    fun curriculumPathShowsCollectedBadgeWithoutLockingUpcomingLessons() {
        var openedLessonId: String? = null
        val lessons = listOf(
            LessonContent("badge-lesson", "نشان‌دار", "شمارش", listOf("s1"), listOf(1), listOf("a1", "a2")),
            LessonContent("active-lesson", "درس بعدی", "الگو", listOf("s2"), listOf(1), listOf("a3")),
            LessonContent("upcoming-lesson", "قابل کاوش", "شکل", listOf("s3"), listOf(1), listOf("a4")),
        )
        composeRule.setContent {
            CompositionLocalProvider(
                LocalReduceMotion provides true,
                LocalDensity provides Density(1f, 1.5f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        AdventureLessonPath(
                            lessons = lessons,
                            completedActivityIds = setOf("a1", "a2"),
                            collectedBadgeLessonIds = setOf("badge-lesson"),
                            onOpenLesson = { openedLessonId = it },
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("درس نشان‌دار")
            .assertExists()
            .assert(hasStateDescription("تکمیل‌شده؛ باغچه شکوفا شده؛ نشان پایان درس دریافت شده"))
        composeRule.onNodeWithText("★", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("🌼", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("🌱", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("🌿", useUnmergedTree = true).assertExists()

        composeRule.onNodeWithContentDescription("درس قابل کاوش")
            .assertExists()
            .assertIsEnabled()
            .performClick()
        composeRule.runOnIdle { assertEquals("upcoming-lesson", openedLessonId) }
    }



    @Test
    fun curriculumMapKeepsCurrentGardenProminentAndUpcomingWorldsCompactAndNonPlayable() {
        var openedLessonId: String? = null
        val worlds = listOf(
            CurriculumWorld("world-1", 1, "باغ شمارش", 1, 5, "تمرین شمارش", "آماده‌سازی"),
            CurriculumWorld("world-2", 2, "اردوگاه عددها", 6, 10, "عددها", "در صف تولید"),
            CurriculumWorld("world-3", 3, "شهر نشانه‌ها", 11, 15, "نشانه‌ها", "در صف تولید"),
            CurriculumWorld("world-4", 4, "جزیره ده‌تایی‌ها", 16, 20, "ده‌تایی‌ها", "در صف تولید"),
            CurriculumWorld("world-5", 5, "سرزمین مسئله‌ها", 21, 25, "مسئله‌ها", "در صف تولید"),
        )
        val sections = listOf(
            CurriculumSection(
                sectionNumber = 1,
                printedPageStart = 1,
                printedPageEnd = 7,
                workingTitleFa = "شمارش مجموعه‌های کوچک",
                focusSummaryFa = "شمارش و مقدار",
                worldId = "world-1",
                skillIds = listOf("MA-G1-CNT-001"),
                pilotActivityIds = listOf("count-a1"),
                pilotSkillIds = listOf("MA-G1-CNT-001"),
                statusLabelFa = "درس اجرایی",
            ),
            CurriculumSection(
                sectionNumber = 6,
                printedPageStart = 36,
                printedPageEnd = 42,
                workingTitleFa = "آمادگی جمع و تفریق با مدل عینی",
                focusSummaryFa = "ترکیب و برداشتن",
                worldId = "world-2",
                skillIds = listOf("MA-G1-ADD-001"),
                pilotActivityIds = emptyList(),
                pilotSkillIds = emptyList(),
                statusLabelFa = "در صف تولید",
            ),
        )
        val curriculum = Grade1CurriculumMap(
            sourceVersion = "MA-02 v0.4",
            status = "draft_requires_educator_review",
            importantNoteFa = "یادداشت منبع داخلی",
            sectionCount = 25,
            skillCount = 52,
            pilotLessonCount = 1,
            pilotActivityCount = 1,
            skillsWithDraftActivities = 1,
            skillsWithoutActivities = 51,
            worlds = worlds,
            sections = sections,
        )
        val lesson = LessonContent(
            "garden-counting",
            "باغ نخست",
            "شمارش",
            listOf("MA-G1-CNT-001"),
            listOf(1),
            listOf("count-a1"),
        )

        composeRule.setContent {
            CompositionLocalProvider(
                LocalReduceMotion provides true,
                LocalDensity provides Density(1f, 1.5f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        CurriculumMapScreen(
                            curriculum = curriculum,
                            lessons = listOf(lesson),
                            completedActivityIds = emptySet(),
                            onOpenLesson = { openedLessonId = it },
                            onBack = {},
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("نقشهٔ پایه اول").assertExists()
        composeRule.onNodeWithText("پیشرفت باغ شمارش").assertExists()
        composeRule.onNode(
            hasContentDescription("پیشرفت باغ شمارش") and
                hasStateDescription("۰ از ۱ بازی کامل شده است"),
        ).assertExists()
        composeRule.onNodeWithText("۱ درس").assertExists()
        composeRule.onNodeWithText("۱ بازی").assertExists()
        composeRule.onAllNodesWithText("فعالیت").assertCountEquals(0)
        composeRule.onAllNodesWithText("تمرین").assertCountEquals(0)
        composeRule.onNodeWithText("جهان‌های بعدی").assertExists()
        composeRule.onAllNodesWithText("اردوگاه عددها").assertCountEquals(0)
        composeRule.onNodeWithContentDescription("نمایش جهان‌های بعدی")
            .assert(hasStateDescription("فهرست جهان‌های بعدی بسته است"))
            .performClick()
        listOf("اردوگاه عددها", "شهر نشانه‌ها", "جزیره ده‌تایی‌ها", "سرزمین مسئله‌ها").forEach { title ->
            composeRule.onNodeWithText(title).assertExists()
        }
        composeRule.onAllNodesWithText("در راه").assertCountEquals(4)
        composeRule.onNode(
            hasContentDescription("جهان ۲، اردوگاه عددها") and
                hasStateDescription("در راه؛ هنوز برای بازی آماده نیست"),
        ).assertExists()
        composeRule.onAllNodesWithText("آمادگی جمع و تفریق با مدل عینی").assertCountEquals(0)
        composeRule.onNodeWithContentDescription("بستن فهرست جهان‌های بعدی")
            .assert(hasStateDescription("فهرست جهان‌های بعدی باز است"))
            .performClick()
        composeRule.onAllNodesWithText("اردوگاه عددها").assertCountEquals(0)

        composeRule.onNodeWithContentDescription("درس باغ نخست")
            .performScrollTo()
            .assertIsEnabled()
            .performClick()
        composeRule.runOnIdle { assertEquals("garden-counting", openedLessonId) }
    }


    @Test
    fun compactLearningTrailStartsAsSummaryAndExpandsOnDemand() {
        val lessons = (1..7).map { number ->
            LessonTrailItem(
                lessonId = "lesson_$number",
                titleFa = "درس شماره ${number.toPersianDigits()}",
                objectiveFa = "هدف درس",
                status = if (number == 2) LessonTrailStatus.CURRENT else LessonTrailStatus.UPCOMING,
                completedActivityCount = 0,
                totalActivityCount = 5,
                skillsWithEvidence = if (number == 2) 1 else 0,
                totalSkillCount = 1,
            )
        }
        val trail = LearningTrailSummary(
            lessons = lessons,
            completedLessonCount = 0,
            totalLessonCount = lessons.size,
            completedActivityCount = 0,
            totalActivityCount = 35,
        )

        val engagement = LearningEngagementBuilder.build(trail)
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f, 1.5f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalReduceMotion provides true,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        LearningTrailCard(
                            trail = trail,
                            compact = true,
                            engagementSummary = engagement,
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("مسیر یادگیری").assertExists()
        composeRule.onNodeWithText("درس شماره ۲").assertExists()
        composeRule.onNodeWithText("۰ از ۳۵").assertExists()
        composeRule.onAllNodesWithText("سه قدم نخست").assertCountEquals(0)
        composeRule.onAllNodesWithText("درس شماره ۷").assertCountEquals(0)
        composeRule.onNode(
            hasContentDescription("نمایش همه درس‌ها") and hasStateDescription("فهرست درس‌ها بسته است"),
        ).assertExists().performClick()

        composeRule.onNodeWithText("درس شماره ۷").assertExists()
        composeRule.onNodeWithText("سه قدم نخست").assertExists()
        composeRule.onNodeWithText("مجموعهٔ نشان‌ها").assertExists()
        composeRule.onNode(
            hasContentDescription("بستن فهرست درس‌ها") and hasStateDescription("فهرست درس‌ها باز است"),
        ).assertExists().performClick()
        composeRule.onAllNodesWithText("درس شماره ۷").assertCountEquals(0)
        composeRule.onAllNodesWithText("سه قدم نخست").assertCountEquals(0)
    }

    @Test
    fun compactLearningTrailHighlightsLatestCompletedLessonWhenAllLessonsAreComplete() {
        val lessons = (1..7).map { number ->
            LessonTrailItem(
                lessonId = "completed_lesson_$number",
                titleFa = "درس کامل‌شده ${number.toPersianDigits()}",
                objectiveFa = "هدف درس",
                status = LessonTrailStatus.COMPLETED,
                completedActivityCount = 5,
                totalActivityCount = 5,
                skillsWithEvidence = 1,
                totalSkillCount = 1,
            )
        }
        val trail = LearningTrailSummary(
            lessons = lessons,
            completedLessonCount = lessons.size,
            totalLessonCount = lessons.size,
            completedActivityCount = 35,
            totalActivityCount = 35,
        )

        composeRule.setContent {
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    LearningTrailCard(trail = trail, compact = true)
                }
            }
        }

        composeRule.onNodeWithText("درس کامل‌شده ۷").assertExists()
        composeRule.onAllNodesWithText("درس کامل‌شده ۱").assertCountEquals(0)
    }

    @Test
    fun completionScreenShowsWholePilotProgressWithoutLastLessonOnlySummaryAt320Rtl() {
        val lessons = (1..3).map { number ->
            LessonTrailItem(
                lessonId = "completion-lesson-$number",
                titleFa = "درس کامل‌شده ${number.toPersianDigits()}",
                objectiveFa = "هدف درس",
                status = LessonTrailStatus.COMPLETED,
                completedActivityCount = 4,
                totalActivityCount = 4,
                skillsWithEvidence = 1,
                totalSkillCount = 1,
            )
        }
        val trail = LearningTrailSummary(
            lessons = lessons,
            completedLessonCount = lessons.size,
            totalLessonCount = lessons.size,
            completedActivityCount = 12,
            totalActivityCount = 12,
        )
        var restarted = false
        var reviewed = false
        var returnedHome = false
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f, 1.5f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalReduceMotion provides true,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(320.dp)) {
                        CompletionScreen(
                            correctCount = 12,
                            activityCount = 12,
                            learningTrail = trail,
                            onRestart = { restarted = true },
                            onReview = { reviewed = true },
                            onHome = { returnedHome = true },
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("آفرین! مسیر نمونه را به پایان رساندی.").assertExists()
        composeRule.onNodeWithText("۱۲ از ۱۲ بازی را درست انجام دادی.").assertExists()
        composeRule.onNodeWithText("۳ از ۳ درس به پایان رسیده · ۱۲ از ۱۲ بازی انجام شده").assertExists()
        composeRule.onAllNodesWithText("داستان مسیرت").assertCountEquals(0)

        composeRule.onNodeWithContentDescription("نمایش همه درس‌ها")
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.onNodeWithText("درس کامل‌شده ۱").assertExists()
        composeRule.onNodeWithText("شروع دوباره از ابتدا")
            .performScrollTo()
            .assertHeightIsAtLeast(56.dp)
            .performClick()
        composeRule.runOnIdle { assertTrue(restarted) }
        composeRule.onNodeWithText("انتخاب یک بازی برای مرور")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.runOnIdle { assertTrue(reviewed) }
        composeRule.onNodeWithText("بازگشت به خانه")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.runOnIdle { assertTrue(returnedHome) }
    }

    @Test
    fun homeRecommendsTheFirstIncompleteLessonAndRestartsAfterTheTrailIsComplete() {
        val trail = LearningTrailSummary(
            lessons = listOf(
                LessonTrailItem("lesson-1", "درس یک", "هدف یک", LessonTrailStatus.COMPLETED, 2, 2, 1, 1),
                LessonTrailItem("lesson-2", "درس دو", "هدف دو", LessonTrailStatus.IN_PROGRESS, 1, 3, 0, 1),
                LessonTrailItem("lesson-3", "درس سه", "هدف سه", LessonTrailStatus.UPCOMING, 0, 2, 0, 1),
            ),
            completedLessonCount = 1,
            totalLessonCount = 3,
            completedActivityCount = 3,
            totalActivityCount = 7,
        )

        assertEquals("lesson-2", recommendedLessonIdForTrail(trail))

        val completedTrail = trail.copy(
            lessons = trail.lessons.map { it.copy(status = LessonTrailStatus.COMPLETED, completedActivityCount = it.totalActivityCount) },
            completedLessonCount = 3,
            completedActivityCount = 7,
        )
        assertEquals("lesson-1", recommendedLessonIdForTrail(completedTrail))
    }

    @Test
    fun homeReplacesBlankReferenceTilesWithNamedAccessibleNavigationActions() {
        var openedCurriculum = false
        var openedReview = false
        val activity = ActivityTask(
            activityId = "home-activity",
            lessonTitleFa = "باغ شمارش",
            lessonId = "home-lesson",
            skillIds = listOf("MA-G1-CNT-001"),
            instructionFa = "تعداد را پیدا کن",
            prompt = ActivityPrompt.CountTotal(1, "token.default", listOf(1)),
            expectedAnswer = ExpectedAnswer.NumericValue(setOf(1)),
            hintsFa = emptyList(),
            correctFeedbackFa = "آفرین",
            incorrectFeedbackFa = "دوباره تلاش کن",
            explanationFa = null,
        )
        composeRule.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalReduceMotion provides true,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(360.dp)) {
                        HomeScreen(
                            state = PilotAppUiState(isLoading = false, activities = listOf(activity)),
                            onStartOrResume = {},
                            onStartNew = {},
                            onOpenReview = { openedReview = true },
                            onOpenCurriculum = { openedCurriculum = true },
                            onRetryLoad = {},
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("نقشه یادگیری")
            .performScrollTo()
            .assertIsEnabled()
            .assert(hasClickAction())
            .performClick()
        composeRule.runOnIdle { assertTrue(openedCurriculum) }

        composeRule.onNodeWithText("انتخاب بازی")
            .performScrollTo()
            .assertIsEnabled()
            .assert(hasClickAction())
            .performClick()
        composeRule.runOnIdle { assertTrue(openedReview) }
    }


    @Test
    fun homeNavigationActionsRemainReachableAt320RtlAndDoubleFontScale() {
        var startedNewLesson = false
        var openedCurriculum = false
        var openedReview = false
        val activity = ActivityTask(
            activityId = "home-accessibility-activity",
            lessonTitleFa = "باغ شمارش",
            lessonId = "home-accessibility-lesson",
            skillIds = listOf("MA-G1-CNT-001"),
            instructionFa = "تعداد را پیدا کن",
            prompt = ActivityPrompt.CountTotal(1, "token.default", listOf(1)),
            expectedAnswer = ExpectedAnswer.NumericValue(setOf(1)),
            hintsFa = emptyList(),
            correctFeedbackFa = "آفرین",
            incorrectFeedbackFa = "دوباره تلاش کن",
            explanationFa = null,
        )
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f, 2f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalReduceMotion provides true,
            ) {
                MaterialTheme {
                    Surface(Modifier.width(320.dp)) {
                        HomeScreen(
                            state = PilotAppUiState(isLoading = false, activities = listOf(activity)),
                            onStartOrResume = {},
                            onStartNew = { startedNewLesson = true },
                            onOpenReview = { openedReview = true },
                            onOpenCurriculum = { openedCurriculum = true },
                            onRetryLoad = {},
                        )
                    }
                }
            }
        }

        composeRule.onAllNodesWithText("✦").assertCountEquals(0)

        composeRule.onNodeWithText("شروع ماجراجویی")
            .performScrollTo()
            .assertIsEnabled()
            .assert(hasClickAction())
            .performClick()
        composeRule.runOnIdle { assertTrue(startedNewLesson) }

        composeRule.onNodeWithText("نقشه یادگیری")
            .performScrollTo()
            .assertIsEnabled()
            .assertHeightIsAtLeast(48.dp)
            .assert(hasClickAction())
            .performClick()
        composeRule.runOnIdle { assertTrue(openedCurriculum) }

        composeRule.onNodeWithText("انتخاب بازی")
            .performScrollTo()
            .assertIsEnabled()
            .assertHeightIsAtLeast(48.dp)
            .assert(hasClickAction())
            .performClick()
        composeRule.runOnIdle { assertTrue(openedReview) }
    }



    @Test
    fun numberNeighborPromptRoutesToAccessibleNumberPathBoard() {
        var answer: Int? = null
        composeRule.setContent {
            MaterialTheme {
                Surface {
                    ActivityPromptRenderer(
                        prompt = ActivityPrompt.NumberNeighbor(
                            shownNumber = 4,
                            relation = com.mathadventure.app.core.learning.NumberRelation.BEFORE,
                            answerOptions = listOf(3, 5),
                        ),
                        currentTappedIds = emptyList(),
                        isCurrentCorrect = false,
                        onTapObject = {},
                        onSubmitNumber = { answer = it },
                        onSubmitChoice = {},
                        onResetCount = {},
                        onUndoCount = {},
                        interactionDraft = null,
                        onInteractionDraftChanged = {},
                        visualFirst = true,
                    )
                }
            }
        }

        composeRule.onAllNodesWithText("کدام عدد یکی قبل از ۴ است؟").assertCountEquals(1)
        composeRule.onNodeWithText("کدام عدد یکی قبل از ۴ است؟").assertExists()
        composeRule.onNodeWithContentDescription("عدد ۳ روی مسیر")
            .assertExists()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule.runOnIdle { assertEquals(3, answer) }
    }

    @Test
    fun activityPromptRendererScopesRememberedBoardStateToFullActivityOwner() {
        val initialOwner = InteractionDraftTarget(
            activityId = "activity-a",
            isReviewMode = false,
            sessionId = "session-a",
            packId = "pilot-pack",
            contentReleaseId = "release-1",
        )
        composeRule.setContent {
            var activeOwner by remember { mutableStateOf(initialOwner) }
            MaterialTheme {
                Surface(Modifier.width(360.dp)) {
                    Column {
                        Button(onClick = { activeOwner = activeOwner.copy(isReviewMode = true) }) {
                            Text("همان بازی در مرور")
                        }
                        Button(onClick = {
                            activeOwner = activeOwner.copy(isReviewMode = false, sessionId = "session-b")
                        }) {
                            Text("جلسهٔ جدید")
                        }
                        Button(onClick = { activeOwner = activeOwner.copy(activityId = "activity-b") }) {
                            Text("فعالیت بعدی")
                        }
                        ActivityPromptRenderer(
                            stateKey = activeOwner,
                            prompt = ActivityPrompt.NumberBonds(
                                7,
                                "همهٔ جفت‌عددهایی را بساز که با هم هفت می‌شوند.",
                            ),
                            currentTappedIds = emptyList(),
                            isCurrentCorrect = false,
                            onTapObject = {},
                            onSubmitNumber = {},
                            onSubmitChoice = {},
                            onResetCount = {},
                            onUndoCount = {},
                            interactionDraft = null,
                            onInteractionDraftChanged = {},
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("انتقال یک مهره به سمت چپ").performClick()
        composeRule.onNodeWithText("۱ + ۶ = ۷").assertExists()
        composeRule.onNodeWithText("جفت‌های پیدا‌شده: ۲ از ۸").assertExists()

        composeRule.onNodeWithText("همان بازی در مرور").performClick()
        composeRule.onNodeWithText("۰ + ۷ = ۷").assertExists()
        composeRule.onNodeWithText("جفت‌های پیدا‌شده: ۱ از ۸").assertExists()

        composeRule.onNodeWithContentDescription("انتقال یک مهره به سمت چپ").performClick()
        composeRule.onNodeWithText("جفت‌های پیدا‌شده: ۲ از ۸").assertExists()
        composeRule.onNodeWithText("جلسهٔ جدید").performClick()
        composeRule.onNodeWithText("۰ + ۷ = ۷").assertExists()
        composeRule.onNodeWithText("جفت‌های پیدا‌شده: ۱ از ۸").assertExists()

        composeRule.onNodeWithText("فعالیت بعدی").performClick()
        composeRule.onNodeWithText("۰ + ۷ = ۷").assertExists()
        composeRule.onNodeWithText("جفت‌های پیدا‌شده: ۱ از ۸").assertExists()
    }


    @Test
    fun pauseResumeControlUsesChildFriendlyGameLanguageForTalkBack() {
        var isPaused by mutableStateOf(false)
        composeRule.setContent {
            MaterialTheme {
                PauseResumeControls(
                    isPaused = isPaused,
                    onToggle = { isPaused = !isPaused },
                )
            }
        }

        composeRule.onNodeWithContentDescription("مکث بازی")
            .assertExists()
            .performClick()
        composeRule.onNodeWithContentDescription("ادامهٔ بازی")
            .assertExists()
            .performClick()
        composeRule.onNodeWithContentDescription("مکث بازی").assertExists()
    }

}
