package com.mathadventure.app.core.learning

import org.junit.Test

/** Dependency-free regression checks for child-centred, type-aware feedback. */
fun feedbackEngineChecks() {
    fun task(prompt: ActivityPrompt, expected: ExpectedAnswer) = ActivityTask(
        activityId = "feedback-test",
        lessonTitleFa = "تمرین",
        skillIds = listOf("MA-G1-CNT-001"),
        instructionFa = "تمرین کن",
        prompt = prompt,
        expectedAnswer = expected,
        hintsFa = listOf("راهنمایی اول", "راهنمایی دوم"),
        correctFeedbackFa = "پاسخ درست است.",
        incorrectFeedbackFa = "متن عمومی قدیمی",
        explanationFa = "توضیح آموزشی کوتاه.",
    )
    fun attempt(response: ActivityResponse, result: EvaluationResult = EvaluationResult.INCORRECT) =
        RecordedActivityAttempt(response, result, hintsUsed = 1, submittedAtEpochMillis = 10L)

    val countSequence = task(
        ActivityPrompt.CountSequence(listOf("o1", "o2", "o3"), "bead.teal"),
        ExpectedAnswer.UniqueIds(setOf("o1", "o2", "o3")),
    )
    val sequenceFeedback = FeedbackEngine.create(
        countSequence, attempt(ActivityResponse.OrderedIds(listOf("o2", "o1", "o3"))),
    )
    check(sequenceFeedback.kind == FeedbackKind.COUNT_SEQUENCE_REVIEW)
    check(sequenceFeedback.retryAllowed && sequenceFeedback.strategyFa!!.contains("فقط یک بار"))

    val total = task(ActivityPrompt.CountTotal(5, "leaf.token", listOf(4, 5, 6)), ExpectedAnswer.NumericValue(setOf(5)))
    val totalFeedback = FeedbackEngine.create(total, attempt(ActivityResponse.NumericValue(4)))
    check(totalFeedback.kind == FeedbackKind.COUNT_TOTAL_REVIEW)
    check(totalFeedback.strategyFa!!.contains("آخرین عدد"))
    check(totalFeedback.messageFa == "متن عمومی قدیمی")

    val pattern = task(ActivityPrompt.ContinuePattern(listOf("leaf.token", "star", "leaf.token"), listOf("star", "heart")), ExpectedAnswer.ExactChoice(setOf("star")))
    check(FeedbackEngine.create(pattern, attempt(ActivityResponse.ExactChoice("heart"))).kind == FeedbackKind.PATTERN_REVIEW)

    val bonds = task(
        ActivityPrompt.NumberBonds(7, "همهٔ جفت‌های هفت را پیدا کن."),
        ExpectedAnswer.ExactChoice(setOf("0:7|1:6|2:5|3:4|4:3|5:2|6:1|7:0")),
    )
    val bondsFeedback = FeedbackEngine.create(bonds, attempt(ActivityResponse.ExactChoice("1:6|2:5")))
    check(bondsFeedback.kind == FeedbackKind.NUMBER_BONDS_REVIEW)
    check(bondsFeedback.strategyFa!!.contains("صفر") && bondsFeedback.strategyFa!!.contains("ظرف راست"))

    val gridPattern = task(
        ActivityPrompt.GridPatternContinue(
            repeatingUnit = listOf(0, 1, 1, 2, 1, 1),
            givenRows = listOf(0, 1, 1, 2, 1, 1),
            targetColumnCount = 3,
            questionFa = "نوار را ادامه بده.",
        ),
        ExpectedAnswer.ExactChoice(setOf("0,1,1")),
    )
    val gridPatternFeedback = FeedbackEngine.create(gridPattern, attempt(ActivityResponse.ExactChoice("1,1,2")))
    check(gridPatternFeedback.kind == FeedbackKind.GRID_PATTERN_REVIEW)
    check(gridPatternFeedback.strategyFa!!.contains("از چپ"))

    val compare = task(
        ActivityPrompt.CompareSets(3, 3, "bead.teal", "گروه اول", "گروه دوم", listOf("left_more", "right_more", "equal")),
        ExpectedAnswer.ExactChoice(setOf("equal")),
    )
    val compareFeedback = FeedbackEngine.create(compare, attempt(ActivityResponse.ExactChoice("left_more")))
    check(compareFeedback.kind == FeedbackKind.SET_COMPARISON_REVIEW)
    check(compareFeedback.messageFa == "متن عمومی قدیمی")
    check(compareFeedback.strategyFa!!.contains("تعداد دو گروه برابر است"))

    val neighbor = task(
        ActivityPrompt.NumberNeighbor(4, NumberRelation.BEFORE, listOf(3, 5)),
        ExpectedAnswer.NumericValue(setOf(3)),
    )
    val neighborFeedback = FeedbackEngine.create(neighbor, attempt(ActivityResponse.NumericValue(5)))
    check(neighborFeedback.kind == FeedbackKind.NUMBER_DIRECTION_REVIEW)
    check(neighborFeedback.strategyFa!!.contains("جهت مخالف"))

    val combine = task(ActivityPrompt.CombineGroups(2, 3, "bead.teal", listOf(4, 5, 6)), ExpectedAnswer.NumericValue(setOf(5)))
    check(FeedbackEngine.create(combine, attempt(ActivityResponse.NumericValue(4))).kind == FeedbackKind.COMBINE_GROUPS_REVIEW)

    val remove = task(ActivityPrompt.RemoveObjects(4, 1, "bead.teal", listOf(2, 3, 4)), ExpectedAnswer.NumericValue(setOf(3)))
    val removeFeedback = FeedbackEngine.create(remove, attempt(ActivityResponse.NumericValue(4)))
    check(removeFeedback.kind == FeedbackKind.REMAINING_OBJECTS_REVIEW)
    check(removeFeedback.strategyFa!!.contains("باقی"))

    val correctFeedback = FeedbackEngine.create(total, attempt(ActivityResponse.NumericValue(5), EvaluationResult.CORRECT))
    check(correctFeedback.kind == FeedbackKind.SUCCESS)
    check(!correctFeedback.retryAllowed)
    check(correctFeedback.messageFa == "پاسخ درست است.")

    val incompleteFeedback = FeedbackEngine.createInputGuidance(countSequence, EvaluationResult.INCOMPLETE)
    check(incompleteFeedback.kind == FeedbackKind.INCOMPLETE_RESPONSE && incompleteFeedback.retryAllowed)
    val invalidFeedback = FeedbackEngine.createInputGuidance(total, EvaluationResult.INVALID)
    check(invalidFeedback.kind == FeedbackKind.INVALID_RESPONSE && invalidFeedback.retryAllowed)


    fun assertReview(
        prompt: ActivityPrompt,
        response: ActivityResponse,
        expectedAnswer: ExpectedAnswer,
        expectedKind: FeedbackKind,
        strategyFragment: String,
    ) {
        val presentation = FeedbackEngine.create(task(prompt, expectedAnswer), attempt(response))
        check(presentation.kind == expectedKind) { "Unexpected feedback kind for $prompt: \${presentation.kind}" }
        check(presentation.retryAllowed) { "Incorrect answers must remain retryable" }
        check(presentation.messageFa == "متن عمومی قدیمی") { "Authored feedback must be preserved" }
        check(presentation.strategyFa?.contains(strategyFragment) == true) { "Missing strategy fragment '$strategyFragment' for $prompt" }
    }

    assertReview(
        ActivityPrompt.MakeQuantity(listOf("leaf-1", "leaf-2", "leaf-3"), 2, "leaf.token"),
        ActivityResponse.OrderedIds(listOf("leaf-1")),
        ExpectedAnswer.QuantitySelection(2),
        FeedbackKind.COUNT_SEQUENCE_REVIEW,
        "برگ جداگانه",
    )
    assertReview(
        ActivityPrompt.TraceNumber(3),
        ActivityResponse.NumberTrace(emptyList()),
        ExpectedAnswer.NumberTrace(3),
        FeedbackKind.NUMBER_TRACE_REVIEW,
        "نقطهٔ سبز",
    )
    assertReview(
        ActivityPrompt.CompareLengths(2, 4, "نوار اول", "نوار دوم", "کدام بلندتر است؟", listOf("left", "right", "equal")),
        ActivityResponse.ExactChoice("equal"),
        ExpectedAnswer.ExactChoice(setOf("right")),
        FeedbackKind.LENGTH_COMPARISON_REVIEW,
        "انتهای دو نوار",
    )
    assertReview(
        ActivityPrompt.SortLengths(
            listOf(
                ActivityPrompt.LengthSortItem("short", "کوتاه", 1),
                ActivityPrompt.LengthSortItem("medium", "متوسط", 2),
                ActivityPrompt.LengthSortItem("long", "بلند", 3),
            ),
            "از کوتاه به بلند مرتب کن",
        ),
        ActivityResponse.OrderedIds(listOf("medium", "short", "long")),
        ExpectedAnswer.OrderedIds(listOf("short", "medium", "long")),
        FeedbackKind.LENGTH_SORT_REVIEW,
        "اول کوتاه‌ترین",
    )
    assertReview(
        ActivityPrompt.DataGrid(
            categories = listOf(
                DataCategory("left", "سمت چپ", 2),
                DataCategory("right", "سمت راست", 3),
            ),
            questionFa = "شکل‌های سمت چپ و راست با هم چندتا هستند؟",
            targetCategoryId = "combined",
            answerOptions = listOf(2, 4, 5),
            visualMode = "combined_tally",
        ),
        ActivityResponse.NumericValue(4),
        ExpectedAnswer.NumericValue(setOf(5)),
        FeedbackKind.DATA_REVIEW,
        "یک چوب‌خط برای مجموع",
    )
    assertReview(
        ActivityPrompt.DataGrid(
            categories = listOf(DataCategory("fruit", "میوه", 2)),
            questionFa = "چند میوه داریم؟",
            targetCategoryId = "fruit",
            answerOptions = listOf(1, 2, 3),
        ),
        ActivityResponse.NumericValue(1),
        ExpectedAnswer.NumericValue(setOf(2)),
        FeedbackKind.DATA_REVIEW,
        "نام دسته",
    )
    assertReview(
        ActivityPrompt.ShapeQuestion("triangle", "corners", listOf("3", "4")),
        ActivityResponse.ExactChoice("4"),
        ExpectedAnswer.ExactChoice(setOf("3")),
        FeedbackKind.SHAPE_REVIEW,
        "نقطه‌هایی را پیدا کن",
    )
    assertReview(
        ActivityPrompt.ShapeQuestion("triangle", "rods", listOf("2", "3", "4")),
        ActivityResponse.ExactChoice("2"),
        ExpectedAnswer.ExactChoice(setOf("3")),
        FeedbackKind.SHAPE_REVIEW,
        "میلهٔ مستقیم",
    )
    assertReview(
        ActivityPrompt.ShapeQuestion("rectangle", "edges", listOf("3", "4", "5")),
        ActivityResponse.ExactChoice("3"),
        ExpectedAnswer.ExactChoice(setOf("4")),
        FeedbackKind.SHAPE_REVIEW,
        "لبهٔ مستقیم",
    )
    assertReview(
        ActivityPrompt.StoryChoice(
            storyFa = "دو سیب به سبد اضافه شد",
            questionFa = "چه اتفاقی افتاد؟",
            options = listOf(
                StoryChoiceOption("add", "اضافه شد", "addition"),
                StoryChoiceOption("remove", "کم شد", "subtraction"),
            ),
        ),
        ActivityResponse.ExactChoice("remove"),
        ExpectedAnswer.ExactChoice(setOf("add")),
        FeedbackKind.STORY_MODEL_REVIEW,
        "چیزی به گروه اضافه می‌شود",
    )
    assertReview(
        ActivityPrompt.CategorySort(
            itemAssetId = "leaf.token",
            itemLabelFa = "برگ",
            questionFa = "برگ کجا قرار می‌گیرد؟",
            categories = listOf(SortCategory("plants", "گیاهان"), SortCategory("animals", "جانوران")),
            items = listOf(SortItem("leaf-1", "leaf.token", "برگ", "plants")),
        ),
        ActivityResponse.CategoryAssignments(mapOf("leaf-1" to "animals")),
        ExpectedAnswer.CategoryAssignments(mapOf("leaf-1" to "plants")),
        FeedbackKind.CATEGORY_SORT_REVIEW,
        "ویژگی مهم شیء",
    )

    assertReview(
        ActivityPrompt.MeasureLength(
            measuredUnits = 3,
            objectLabelFa = "نوار کاغذی",
            unitKind = "paper_clip",
            unitLabelFa = "گیرهٔ هم‌اندازه",
            questionFa = "طول نوار چند گیره است؟",
            answerOptions = listOf(2, 3, 4),
        ),
        ActivityResponse.NumericValue(2),
        ExpectedAnswer.NumericValue(setOf(3)),
        FeedbackKind.MEASUREMENT_REVIEW,
        "واحدهای هم‌اندازه",
    )
    assertReview(
        ActivityPrompt.NumberGridComplete(
            cells = listOf(1, 2, 0, 4, 5, 6, 7, 8, 9),
            targetCellIndex = 2,
            questionFa = "عدد جاافتاده را پیدا کن.",
            answerOptions = (1..9).toList(),
        ),
        ActivityResponse.NumericValue(4),
        ExpectedAnswer.NumericValue(setOf(3)),
        FeedbackKind.DATA_REVIEW,
        "مربع ۳×۳",
    )
    assertReview(
        ActivityPrompt.NumberColumns(
            columns = listOf(
                ActivityPrompt.NumberColumnItem("three", "عدد ۳", 3),
                ActivityPrompt.NumberColumnItem("eight", "عدد ۸", 8),
                ActivityPrompt.NumberColumnItem("five", "عدد ۵", 5),
            ),
            questionFa = "کدام ستون بلندتر است؟",
            answerOptions = listOf(3, 8, 5),
        ),
        ActivityResponse.NumericValue(5),
        ExpectedAnswer.NumericValue(setOf(8)),
        FeedbackKind.DATA_REVIEW,
        "خط پایین",
    )
    assertReview(
        ActivityPrompt.SymmetryComplete(
            rows = 5,
            columns = 5,
            axisOrientation = "vertical",
            axisIndex = 2,
            givenCells = listOf("r0c0", "r1c1"),
            selectableCells = listOf("r0c3", "r0c4", "r1c3", "r1c4"),
            selectionLimit = 2,
            questionFa = "خانه‌های آینه‌ای را پیدا کن.",
        ),
        ActivityResponse.OrderedIds(listOf("r0c3")),
        ExpectedAnswer.UniqueIds(setOf("r0c3", "r1c3")),
        FeedbackKind.SHAPE_REVIEW,
        "فاصلهٔ برابر",
    )
    val leafComparison = FeedbackEngine.create(
        task(
            ActivityPrompt.CompareSets(2, 3, "leaf.token", "گروه اول", "گروه دوم", listOf("left_more", "right_more", "equal")),
            ExpectedAnswer.ExactChoice(setOf("right_more")),
        ),
        attempt(ActivityResponse.ExactChoice("equal")),
    )
    check(leafComparison.strategyFa!!.contains("برگ‌ها را یکی‌یکی"))

    val leafSequence = FeedbackEngine.create(
        task(
            ActivityPrompt.CountSequence(listOf("leaf-1", "leaf-2"), "leaf.token"),
            ExpectedAnswer.UniqueIds(setOf("leaf-1", "leaf-2")),
        ),
        attempt(ActivityResponse.OrderedIds(listOf("leaf-2", "leaf-1"))),
    )
    check(leafSequence.strategyFa!!.contains("هر برگ را"))

    val leafCombine = FeedbackEngine.create(
        task(ActivityPrompt.CombineGroups(2, 1, "leaf.token", listOf(2, 3, 4)), ExpectedAnswer.NumericValue(setOf(3))),
        attempt(ActivityResponse.NumericValue(2)),
    )
    check(leafCombine.strategyFa!!.contains("برگ‌های گروه دوم"))


    val fingerRemoval = FeedbackEngine.create(
        task(
            ActivityPrompt.RemoveObjects(
                7, 2, "token.default", listOf(4, 5, 6),
                visualMode = "finger_subtraction",
                showEquation = true,
            ),
            ExpectedAnswer.NumericValue(setOf(5)),
        ),
        attempt(ActivityResponse.NumericValue(6)),
    )
    check(fingerRemoval.kind == FeedbackKind.REMAINING_OBJECTS_REVIEW)
    check(fingerRemoval.titleFa.contains("انگشت") && fingerRemoval.strategyFa!!.contains("خم‌شده"))

    val storySubtraction = FeedbackEngine.create(
        task(
            ActivityPrompt.WereWentRemained(
                storyTitleFa = "برگ‌های باغچه",
                objectNameFa = "برگ",
                objectAssetId = "leaf.token",
                totalCount = 8,
                wentCount = 3,
                remainedCount = 5,
                numberOptions = (0..10).toList(),
                questionFa = "چند برگ بودند، چند برگ رفتند و چند برگ ماندند؟",
            ),
            ExpectedAnswer.ExactChoice(setOf("8|3|5")),
        ),
        attempt(ActivityResponse.ExactChoice("8|5|3")),
    )
    check(storySubtraction.kind == FeedbackKind.STORY_SUBTRACTION_REVIEW)
    check(storySubtraction.strategyFa!!.contains("رفتند") && storySubtraction.strategyFa!!.contains("ماندند"))

    val pointRemoval = FeedbackEngine.create(
        task(ActivityPrompt.RemoveObjects(4, 1, "grid.point", listOf(2, 3, 4)), ExpectedAnswer.NumericValue(setOf(3))),
        attempt(ActivityResponse.NumericValue(4)),
    )
    check(pointRemoval.strategyFa!!.contains("نقطه‌های برداشته‌شده"))

    println("FEEDBACK ENGINE: PASS (22 prompt strategies, object-specific guidance, transient states and retry)")
}

class FeedbackEngineTest {
    @Test
    fun feedbackStrategiesCoverAllPilotRenderersAndRetryStates() {
        feedbackEngineChecks()
    }
}
