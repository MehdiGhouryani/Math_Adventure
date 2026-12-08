package com.mathadventure.app.data.content

import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.ExpectedAnswer
import com.mathadventure.app.core.learning.LearningGraphAnalyzer
import com.mathadventure.app.core.learning.NumberRelation
import com.mathadventure.app.core.learning.tapSequenceObjectIds
import com.mathadventure.app.core.learning.tapSequenceSelectionLimit
import com.mathadventure.app.core.learning.SectionSkillMap
import com.mathadventure.app.core.learning.SkillDefinition
import com.mathadventure.app.core.learning.SkillGraph
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityContentValidatorTest {
    @Test
    fun combinedTallyDataGridAcceptsTwoGroupsAndTheirSum() {
        val prompt = ActivityPrompt.DataGrid(
            categories = listOf(
                com.mathadventure.app.core.learning.DataCategory("left", "سمت چپ", 2),
                com.mathadventure.app.core.learning.DataCategory("right", "سمت راست", 3),
            ),
            questionFa = "شکل‌های سمت چپ و راست با هم چندتا هستند؟",
            targetCategoryId = "combined",
            answerOptions = listOf(2, 4, 5),
            visualMode = "combined_tally",
        )
        val errors = validate(prompt, ExpectedAnswer.NumericValue(setOf(5)))
        assertTrue(errors.toString(), errors.isEmpty())
    }

    @Test
    fun combinedTallyDataGridRejectsOneGroupTotalInsteadOfTheSum() {
        val prompt = ActivityPrompt.DataGrid(
            categories = listOf(
                com.mathadventure.app.core.learning.DataCategory("left", "سمت چپ", 2),
                com.mathadventure.app.core.learning.DataCategory("right", "سمت راست", 3),
            ),
            questionFa = "شکل‌های سمت چپ و راست با هم چندتا هستند؟",
            targetCategoryId = "combined",
            answerOptions = listOf(2, 4, 5),
            visualMode = "combined_tally",
        )
        assertFalse(validate(prompt, ExpectedAnswer.NumericValue(setOf(2))).isEmpty())
    }

    @Test
    fun validCombineGroupsActivityIsAccepted() {
        val prompt = ActivityPrompt.CombineGroups(2, 3, "token.default", listOf(4, 5, 6))
        val errors = validate(prompt, ExpectedAnswer.NumericValue(setOf(5)))
        assertTrue(errors.toString(), errors.isEmpty())
    }

    @Test
    fun combineGroupsRejectsIncorrectExpectedAnswer() {
        val prompt = ActivityPrompt.CombineGroups(2, 3, "token.default", listOf(4, 5, 6))
        val errors = validate(prompt, ExpectedAnswer.NumericValue(setOf(4)))
        assertFalse(errors.isEmpty())
    }

    @Test
    fun numericExpectedAnswerMustAppearInOptions() {
        val prompt = ActivityPrompt.CountTotal(4, "token.default", listOf(1, 2, 5))
        val errors = validate(prompt, ExpectedAnswer.NumericValue(setOf(4)))
        assertTrue(errors.any { it.contains("گزینه") })
    }

    @Test
    fun countSequenceAcceptsAllObjectIdsRegardlessOfExpectedListOrder() {
        val prompt = ActivityPrompt.CountSequence(
            objectIds = listOf("o1", "o2", "o3", "o4"),
            objectAssetId = "bead.teal",
            layoutVariant = "scattered-not-overlapping",
        )
        val errors = validate(prompt, ExpectedAnswer.UniqueIds(setOf("o4", "o2", "o1", "o3")))
        assertTrue(errors.toString(), errors.isEmpty())
    }

    @Test
    fun unsupportedCountAssetsAndLayoutsAreRejected() {
        val unsupportedAsset = ActivityPrompt.CountTotal(5, "leaf.unknown", listOf(4, 5, 6), "new-layout")
        val unsupportedLayout = ActivityPrompt.CountTotal(5, "leaf.token", listOf(4, 5, 6), "unmapped-layout")
        assertTrue(validate(unsupportedAsset, ExpectedAnswer.NumericValue(setOf(5))).isNotEmpty())
        assertTrue(validate(unsupportedLayout, ExpectedAnswer.NumericValue(setOf(5))).isNotEmpty())
    }

    @Test
    fun fivePlusCountTotalAcceptsSixAndSevenAndRejectsOtherTotals() {
        val six = ActivityPrompt.CountTotal(
            objectCount = 6,
            objectAssetId = "bead.teal",
            answerOptions = listOf(5, 6, 7),
            layoutVariant = "five-plus",
            questionMode = "symbol_match",
        )
        val seven = ActivityPrompt.CountTotal(
            objectCount = 7,
            objectAssetId = "leaf.token",
            answerOptions = listOf(6, 7, 8),
            layoutVariant = "five-plus",
            questionMode = "symbol_match",
        )
        assertTrue(validate(six, ExpectedAnswer.NumericValue(setOf(6))).isEmpty())
        assertTrue(validate(seven, ExpectedAnswer.NumericValue(setOf(7))).isEmpty())

        val five = six.copy(objectCount = 5, answerOptions = listOf(4, 5, 6))
        val eight = seven.copy(objectCount = 8, answerOptions = listOf(7, 8, 9))
        assertTrue(validate(five, ExpectedAnswer.NumericValue(setOf(5))).any { it.contains("five-plus") })
        assertTrue(validate(eight, ExpectedAnswer.NumericValue(setOf(8))).any { it.contains("five-plus") })
    }


    @Test
    fun patternConstructionRequiresCompleteOrderedRepeatingUnit() {
        val expectedSequence = "leaf|star|leaf|star"
        val prompt = ActivityPrompt.ContinuePattern(
            sequence = listOf("leaf", "star"),
            answerOptions = listOf(
                expectedSequence,
                "leaf|leaf|star|star",
                "star|leaf|star|leaf",
            ),
            repeatingUnit = listOf("leaf", "star"),
            questionFa = "قطعه‌ها را از روی واحد برگ و ستاره بچین.",
            constructionLength = 4,
            constructionTiles = listOf("leaf", "star", "leaf", "star", "heart"),
        )
        val validErrors = validate(prompt, ExpectedAnswer.ExactChoice(setOf(expectedSequence)))
        assertTrue(validErrors.toString(), validErrors.isEmpty())
        assertFalse(
            validate(prompt, ExpectedAnswer.ExactChoice(setOf("leaf|leaf|star|star"))).isEmpty(),
        )
        assertFalse(
            validate(
                prompt.copy(constructionTiles = listOf("leaf", "star", "heart")),
                ExpectedAnswer.ExactChoice(setOf(expectedSequence)),
            ).isEmpty(),
        )
    }

    @Test
    fun patternUnitConstructionWithHiddenGuideRemainsAValidAuthoredPrompt() {
        val prompt = ActivityPrompt.ContinuePattern(
            sequence = listOf("leaf", "leaf", "star", "leaf", "leaf", "star"),
            answerOptions = listOf("leaf|leaf|star", "leaf|star|leaf"),
            repeatingUnit = listOf("leaf", "leaf", "star"),
            questionFa = "بخش تکرارشونده را در سه جایگاه بساز.",
            answerLabels = mapOf(
                "leaf|leaf|star" to "دو برگ و سپس یک ستاره",
                "leaf|star|leaf" to "یک برگ، یک ستاره و سپس یک برگ",
            ),
            constructionLength = 3,
            constructionTiles = listOf("leaf", "star", "leaf", "heart", "leaf", "star"),
            revealRepeatingUnit = false,
        )
        val errors = validate(prompt, ExpectedAnswer.ExactChoice(setOf("leaf|leaf|star")))
        assertTrue(errors.toString(), errors.isEmpty())
    }

    @Test
    fun languagePatternMayUseStableLabelIdsForTheRepeatingUnitDescription() {
        val prompt = ActivityPrompt.ContinuePattern(
            sequence = listOf("leaf", "leaf", "star", "leaf", "leaf", "star"),
            answerOptions = listOf("unit_two_leaf_one_star", "unit_leaf_star"),
            repeatingUnit = listOf("leaf", "leaf", "star"),
            questionFa = "کدام جمله واحد تکرار را درست توصیف می‌کند؟",
            answerLabels = mapOf(
                "unit_two_leaf_one_star" to "دو برگ و سپس یک ستاره",
                "unit_leaf_star" to "یک برگ و سپس یک ستاره",
            ),
        )
        val errors = validate(prompt, ExpectedAnswer.ExactChoice(setOf("unit_two_leaf_one_star")))
        assertTrue(errors.toString(), errors.isEmpty())
    }

    @Test
    fun languagePatternRejectsExpectedChoiceWithoutDescriptionLabel() {
        val prompt = ActivityPrompt.ContinuePattern(
            sequence = listOf("leaf", "leaf", "star", "leaf", "leaf", "star"),
            answerOptions = listOf("unit_two_leaf_one_star", "unit_leaf_star"),
            repeatingUnit = listOf("leaf", "leaf", "star"),
            questionFa = "کدام جمله واحد تکرار را درست توصیف می‌کند؟",
            answerLabels = mapOf("unit_two_leaf_one_star" to "دو برگ و سپس یک ستاره"),
        )
        val errors = validate(prompt, ExpectedAnswer.ExactChoice(setOf("unit_leaf_star")))
        assertTrue(errors.any { it.contains("برچسب") })
    }

    @Test
    fun continuePatternRejectsSequenceThatBreaksItsRepeatingUnit() {
        val prompt = ActivityPrompt.ContinuePattern(
            sequence = listOf("leaf", "star", "star", "leaf"),
            answerOptions = listOf("leaf", "star", "heart"),
            repeatingUnit = listOf("leaf", "star"),
        )
        val errors = validate(prompt, ExpectedAnswer.ExactChoice(setOf("leaf")))
        assertTrue(errors.any { it.contains("دنبالهٔ الگو") })
    }

    @Test
    fun continuePatternChecksNextAnswerAfterValidSequence() {
        val prompt = ActivityPrompt.ContinuePattern(
            sequence = listOf("leaf", "star", "leaf"),
            answerOptions = listOf("leaf", "star", "heart"),
            repeatingUnit = listOf("leaf", "star"),
        )
        val errors = validate(prompt, ExpectedAnswer.ExactChoice(setOf("leaf")))
        assertTrue(errors.any { it.contains("پاسخ ادامه الگو") })
    }

    @Test
    fun sortLengthsAcceptsExactShortestToLongestAnswer() {
        val prompt = ActivityPrompt.SortLengths(
            items = listOf(
                ActivityPrompt.LengthSortItem("long", "چوب بلند", 4),
                ActivityPrompt.LengthSortItem("short", "چوب کوتاه", 1),
                ActivityPrompt.LengthSortItem("middle", "چوب میانه", 2),
            ),
            questionFa = "چوب‌ها را از کوتاه‌ترین به بلندترین مرتب کن؟",
        )
        val errors = validate(
            prompt,
            ExpectedAnswer.OrderedIds(listOf("short", "middle", "long")),
            responseMode = "tap_sequence",
        )
        assertTrue(errors.toString(), errors.isEmpty())
    }

    @Test
    fun sortLengthsRejectsWrongOrderAndEqualLengthAmbiguity() {
        val prompt = ActivityPrompt.SortLengths(
            items = listOf(
                ActivityPrompt.LengthSortItem("long", "چوب بلند", 4),
                ActivityPrompt.LengthSortItem("short", "چوب کوتاه", 1),
                ActivityPrompt.LengthSortItem("middle", "چوب میانه", 2),
            ),
            questionFa = "چوب‌ها را از کوتاه‌ترین به بلندترین مرتب کن؟",
        )
        val wrongOrder = validate(
            prompt,
            ExpectedAnswer.OrderedIds(listOf("long", "middle", "short")),
            responseMode = "tap_sequence",
        )
        assertTrue(wrongOrder.any { it.contains("کوتاه‌ترین به بلندترین") })

        val ambiguous = prompt.copy(
            items = listOf(
                ActivityPrompt.LengthSortItem("a", "چوب اول", 2),
                ActivityPrompt.LengthSortItem("b", "چوب دوم", 2),
                ActivityPrompt.LengthSortItem("c", "چوب سوم", 1),
            ),
        )
        val ambiguousErrors = validate(
            ambiguous,
            ExpectedAnswer.OrderedIds(listOf("c", "a", "b")),
            responseMode = "tap_sequence",
        )
        assertTrue(ambiguousErrors.any { it.contains("همگی متمایز") })
    }

    @Test
    fun compareLengthsAcceptsCorrectLongerChoice() {
        val prompt = ActivityPrompt.CompareLengths(
            leftLengthUnits = 2,
            rightLengthUnits = 4,
            leftLabelFa = "نوار آبی",
            rightLabelFa = "نوار سبز",
            questionFa = "کدام نوار بلندتر است؟",
            answerOptions = listOf("left_longer", "right_longer", "equal"),
        )
        val errors = validate(prompt, ExpectedAnswer.ExactChoice(setOf("right_longer")))
        assertTrue(errors.toString(), errors.isEmpty())
    }

    @Test
    fun compareLengthsAcceptsEqualLengthAndRejectsWrongComparison() {
        val equal = ActivityPrompt.CompareLengths(3, 3, "نوار اول", "نوار دوم", "کدام نوار بلندتر است؟", listOf("left_longer", "right_longer", "equal"))
        assertTrue(validate(equal, ExpectedAnswer.ExactChoice(setOf("equal"))).isEmpty())
        val wrong = ActivityPrompt.CompareLengths(2, 4, "نوار اول", "نوار دوم", "کدام نوار بلندتر است؟", listOf("left_longer", "right_longer", "equal"))
        assertTrue(validate(wrong, ExpectedAnswer.ExactChoice(setOf("left_longer"))).any { it.contains("واحدهای دیداری سازگار نیست") })
    }

    @Test
    fun compareLengthsRejectsOutOfRangeUnits() {
        val prompt = ActivityPrompt.CompareLengths(0, 6, "نوار اول", "نوار دوم", "کدام نوار بلندتر است؟", listOf("left_longer", "right_longer", "equal"))
        assertFalse(validate(prompt, ExpectedAnswer.ExactChoice(setOf("right_longer"))).isEmpty())
    }

    @Test
    fun compareSetsAcceptsEqualityAnswerWhenVisibleCountsAreEqual() {
        val prompt = ActivityPrompt.CompareSets(
            leftCount = 3,
            rightCount = 3,
            objectAssetId = "bead.teal",
            leftLabelFa = "گروه سبز",
            rightLabelFa = "گروه آبی",
            answerOptions = listOf("left_more", "right_more", "equal"),
        )
        val errors = validate(prompt, ExpectedAnswer.ExactChoice(setOf("equal")))
        assertTrue(errors.toString(), errors.isEmpty())
    }

    @Test
    fun compareSetsRejectsAnswerThatDisagreesWithVisibleCounts() {
        val prompt = ActivityPrompt.CompareSets(
            leftCount = 3,
            rightCount = 3,
            objectAssetId = "bead.teal",
            leftLabelFa = "گروه سبز",
            rightLabelFa = "گروه آبی",
            answerOptions = listOf("left_more", "right_more", "equal"),
        )
        val errors = validate(prompt, ExpectedAnswer.ExactChoice(setOf("left_more")))
        assertTrue(errors.any { it.contains("با تعداد دو گروه سازگار نیست") })
    }


    @Test
    fun storyChoiceManipulationMustMatchAValidCombineOptionAndExpectedAnswer() {
        val prompt = ActivityPrompt.StoryChoice(
            storyFa = "دو پرنده روی شاخه بودند و یک پرندهٔ دیگر به آن‌ها پیوست.",
            questionFa = "کدام مدل این پیوستن را نشان می‌دهد؟",
            options = listOf(
                com.mathadventure.app.core.learning.StoryChoiceOption("combine", "گروه تازه می‌پیوندد", "combine"),
                com.mathadventure.app.core.learning.StoryChoiceOption("remove", "یک پرنده دور می‌شود", "remove"),
            ),
            combineManipulation = com.mathadventure.app.core.learning.StoryCombineManipulation(
                firstCount = 2,
                secondCount = 1,
                objectAssetId = "bead.teal",
                completionOptionId = "combine",
            ),
        )
        val valid = validate(prompt, ExpectedAnswer.ExactChoice(setOf("combine")))
        assertTrue(valid.toString(), valid.isEmpty())
        assertFalse(validate(prompt, ExpectedAnswer.ExactChoice(setOf("remove"))).isEmpty())

        val invalidCounts = prompt.copy(
            combineManipulation = prompt.combineManipulation!!.copy(firstCount = 4, secondCount = 3),
        )
        assertFalse(validate(invalidCounts, ExpectedAnswer.ExactChoice(setOf("combine"))).isEmpty())

        val miswiredOption = prompt.copy(
            combineManipulation = prompt.combineManipulation!!.copy(completionOptionId = "remove"),
        )
        assertFalse(validate(miswiredOption, ExpectedAnswer.ExactChoice(setOf("remove"))).isEmpty())
    }

    @Test
    fun storyChoiceSupportsEqualityAndInequalitySymbols() {
        val prompt = ActivityPrompt.StoryChoice(
            storyFa = "دو دسته سه‌تایی گل داریم.",
            questionFa = "کدام نشانه تعداد برابر را نشان می‌دهد؟",
            options = listOf(
                com.mathadventure.app.core.learning.StoryChoiceOption("equal", "دو دسته برابرند", "equal"),
                com.mathadventure.app.core.learning.StoryChoiceOption("not_equal", "دو دسته برابر نیستند", "not_equal"),
            ),
        )
        val errors = validate(prompt, ExpectedAnswer.ExactChoice(setOf("equal")))
        assertTrue(errors.toString(), errors.isEmpty())
    }

    @Test
    fun activityMustBelongToItsLessonAndPackSection() {
        val prompt = ActivityPrompt.CountTotal(4, "token.default", listOf(3, 4, 5))
        val wrongLesson = validate(prompt, ExpectedAnswer.NumericValue(setOf(4)), lessonActivityIds = emptyList())
        val wrongSection = validate(prompt, ExpectedAnswer.NumericValue(setOf(4)), activitySections = listOf(2))
        assertFalse(wrongLesson.isEmpty())
        assertFalse(wrongSection.isEmpty())
    }

    @Test
    fun symmetryCompletionValidatesTheComputedMirrorCellsAndTapLimit() {
        val prompt = ActivityPrompt.SymmetryComplete(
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
            questionFa = "خانه‌های روبه‌روی شکل را در سوی دیگر محور کامل کن.",
        )
        val expected = ExpectedAnswer.UniqueIds(setOf("r0c4", "r1c3"))
        val errors = validate(prompt, expected)
        assertTrue(errors.toString(), errors.isEmpty())
        assertEquals(prompt.selectableCells, prompt.tapSequenceObjectIds())
        assertEquals(2, prompt.tapSequenceSelectionLimit())
        assertFalse(
            validate(prompt, ExpectedAnswer.UniqueIds(setOf("r0c3", "r1c4"))).isEmpty(),
        )
    }

    @Test
    fun symmetryCompletionRejectsCellsOnTheWrongSideAndWrongAxis() {
        val prompt = ActivityPrompt.SymmetryComplete(
            rows = 5,
            columns = 5,
            axisOrientation = "vertical",
            axisIndex = 2,
            givenCells = listOf("r0c0"),
            selectableCells = listOf("r0c3", "r0c4", "r1c3", "r1c4"),
            selectionLimit = 1,
            questionFa = "نیمهٔ دیگر شکل را کامل کن.",
        )
        val invalidAnswer = ExpectedAnswer.UniqueIds(setOf("r0c4"))
        val invalidPrompt = prompt.copy(selectableCells = listOf("r0c0", "r0c4"))
        assertFalse(validate(invalidPrompt, invalidAnswer).isEmpty())
        val wrongAxis = prompt.copy(axisIndex = 1)
        assertFalse(validate(wrongAxis, ExpectedAnswer.UniqueIds(setOf("r0c4"))).isEmpty())
    }

    @Test
    fun measureLengthBindsNumericAnswerToTheRepeatedEqualUnitCount() {
        val prompt = ActivityPrompt.MeasureLength(
            measuredUnits = 3,
            objectLabelFa = "نوار کاغذی",
            unitKind = "paper_clip",
            unitLabelFa = "گیرهٔ هم‌اندازه",
            questionFa = "نوار کاغذی را با گیره‌های هم‌اندازه اندازه بگیر.",
            answerOptions = listOf(2, 3, 4),
        )
        assertTrue(validate(prompt, ExpectedAnswer.NumericValue(setOf(3))).isEmpty())
        assertFalse(validate(prompt, ExpectedAnswer.NumericValue(setOf(2))).isEmpty())
        assertFalse(validate(prompt.copy(measuredUnits = 0), ExpectedAnswer.NumericValue(setOf(0))).isEmpty())
        assertFalse(validate(prompt.copy(unitKind = "mixed_units"), ExpectedAnswer.NumericValue(setOf(3))).isEmpty())
    }


    @Test
    fun numberBondsRequiresTheCompleteZeroInclusiveSequence() {
        val prompt = ActivityPrompt.NumberBonds(
            targetNumber = 7,
            questionFa = "همهٔ جفت‌عددهایی را بساز که با هم هفت می‌شوند.",
            leftLabelFa = "بشقاب چپ",
            rightLabelFa = "بشقاب راست",
        )
        val expected = (0..7).joinToString("|") { left -> "$left:${7 - left}" }
        assertTrue(validate(prompt, ExpectedAnswer.ExactChoice(setOf(expected)), responseMode = "tap_sequence").isEmpty())
        assertFalse(validate(prompt, ExpectedAnswer.ExactChoice(setOf("1:6|2:5|3:4|4:3|5:2|6:1")), responseMode = "tap_sequence").isEmpty())
        assertFalse(validate(prompt.copy(targetNumber = 6), ExpectedAnswer.ExactChoice(setOf(expected)), responseMode = "tap_sequence").isEmpty())
    }

    @Test
    fun gridPatternRequiresTheExactNextColumnsOfTheRepeatingUnit() {
        val unit = listOf(0, 1, 1, 2, 1, 1)
        val prompt = ActivityPrompt.GridPatternContinue(
            repeatingUnit = unit,
            givenRows = unit + unit,
            targetColumnCount = 6,
            questionFa = "نوار شطرنجی را با همان ترتیب خانه‌های سبز ادامه بده.",
        )
        assertTrue(validate(prompt, ExpectedAnswer.ExactChoice(setOf("0,1,1,2,1,1")), responseMode = "tap_sequence").isEmpty())
        assertFalse(validate(prompt, ExpectedAnswer.ExactChoice(setOf("0,1,2,1,1,2")), responseMode = "tap_sequence").isEmpty())
        assertFalse(validate(prompt.copy(givenRows = listOf(0,1,1,2,2,1)), ExpectedAnswer.ExactChoice(setOf("0,1,1,2,1,1")), responseMode = "tap_sequence").isEmpty())
    }


    @Test
    fun fingerSubtractionModeAcceptsNumbersUpToTen() {
        val prompt = ActivityPrompt.RemoveObjects(
            totalCount = 7,
            removedCount = 2,
            objectAssetId = "token.default",
            answerOptions = listOf(4, 5, 6),
            visualMode = "finger_subtraction",
            showEquation = true,
        )
        val errors = validate(prompt, ExpectedAnswer.NumericValue(setOf(5)))
        assertTrue(errors.toString(), errors.isEmpty())
    }

    @Test
    fun fingerSubtractionModeRejectsMoreThanTenFingers() {
        val prompt = ActivityPrompt.RemoveObjects(
            totalCount = 11,
            removedCount = 2,
            objectAssetId = "token.default",
            answerOptions = listOf(8, 9, 10),
            visualMode = "finger_subtraction",
            showEquation = true,
        )
        val errors = validate(prompt, ExpectedAnswer.NumericValue(setOf(9)))
        assertTrue(errors.toString(), errors.any { it.contains("ده انگشت") })
    }


    @Test
    fun wereWentRemainedAcceptsTheThreeFrameEquationInStoryOrder() {
        val prompt = ActivityPrompt.WereWentRemained(
            storyTitleFa = "برگ‌های باغچه",
            objectNameFa = "برگ",
            objectAssetId = "leaf.token",
            totalCount = 8,
            wentCount = 3,
            remainedCount = 5,
            numberOptions = (0..10).toList(),
            questionFa = "چند برگ بودند، چند برگ رفتند و چند برگ ماندند؟",
        )
        val errors = validate(
            prompt,
            ExpectedAnswer.ExactChoice(setOf("8|3|5")),
            responseMode = "tap_sequence",
            activitySections = listOf(14),
        )
        assertTrue(errors.toString(), errors.isEmpty())
    }

    @Test
    fun wereWentRemainedRejectsSwappedWentAndRemainedValues() {
        val prompt = ActivityPrompt.WereWentRemained(
            storyTitleFa = "برگ‌های باغچه",
            objectNameFa = "برگ",
            objectAssetId = "leaf.token",
            totalCount = 8,
            wentCount = 3,
            remainedCount = 5,
            numberOptions = (0..10).toList(),
            questionFa = "چند برگ بودند، چند برگ رفتند و چند برگ ماندند؟",
        )
        val errors = validate(
            prompt,
            ExpectedAnswer.ExactChoice(setOf("8|5|3")),
            responseMode = "tap_sequence",
            activitySections = listOf(14),
        )
        assertFalse(errors.isEmpty())
    }

    @Test
    fun wereWentRemainedRejectsAStoryThatDoesNotConserveTheInitialCount() {
        val prompt = ActivityPrompt.WereWentRemained(
            storyTitleFa = "برگ‌های باغچه",
            objectNameFa = "برگ",
            objectAssetId = "leaf.token",
            totalCount = 8,
            wentCount = 3,
            remainedCount = 4,
            numberOptions = (0..10).toList(),
            questionFa = "چند برگ بودند، چند برگ رفتند و چند برگ ماندند؟",
        )
        val errors = validate(
            prompt,
            ExpectedAnswer.ExactChoice(setOf("8|3|4")),
            responseMode = "tap_sequence",
            activitySections = listOf(14),
        )
        assertFalse(errors.isEmpty())
    }

    private fun validate(
        prompt: ActivityPrompt,
        expected: ExpectedAnswer,
        lessonActivityIds: List<String> = listOf("activity-1"),
        activitySections: List<Int> = listOf(1),
        responseMode: String = "tap_select",
    ): List<String> {
        val graph = SkillGraph(
            graphId = "test-graph",
            curriculumVersionId = "test-curriculum",
            schemaVersion = "1",
            status = "draft",
            skills = listOf(SkillDefinition("skill-1", "CNT", "شمارش", "هدف", emptyList(), listOf(1))),
            sectionSkillMap = listOf(SectionSkillMap(1, listOf("skill-1"))),
        )
        val task = ActivityTask(
            activityId = "activity-1",
            lessonTitleFa = "درس آزمایشی",
            lessonId = "lesson-1",
            objectiveFa = "هدف",
            relatedSections = activitySections,
            responseMode = responseMode,
            activityVersion = 1,
            skillIds = listOf("skill-1"),
            instructionFa = "دستور آزمایشی",
            prompt = prompt,
            expectedAnswer = expected,
            hintsFa = listOf("راهنمایی"),
            correctFeedbackFa = "آفرین",
            incorrectFeedbackFa = "دوباره تلاش کن",
            explanationFa = null,
        )
        val lesson = LessonContent("lesson-1", "درس", "هدف", listOf("skill-1"), listOf(1), lessonActivityIds)
        val pack = PilotContentPack(
            packId = "test-pack",
            contentReleaseId = "test-release",
            schemaVersion = "1",
            curriculumVersionId = "test-curriculum",
            grade = 1,
            status = "draft",
            sectionNumbers = listOf(1),
            titleFa = "بسته آزمایشی",
            lessons = listOf(lesson),
            activities = listOf(task),
            skillGraph = graph,
            skillGraphAnalysis = LearningGraphAnalyzer.analyze(graph),
        )
        return ActivityContentValidator.validate(pack, graph)
    }

}
