package com.mathadventure.app.data.content

import org.junit.Test

import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.DataCategory
import com.mathadventure.app.core.learning.StoryChoiceOption
import com.mathadventure.app.core.learning.SortCategory
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.ExpectedAnswer
import com.mathadventure.app.core.learning.LearningGraphAnalyzer
import com.mathadventure.app.core.learning.NumberRelation
import com.mathadventure.app.core.learning.SectionSkillMap
import com.mathadventure.app.core.learning.SkillDefinition
import com.mathadventure.app.core.learning.SkillGraph

/** Dependency-free semantic checks for content packs before they reach the UI. */
fun activityContentValidatorChecks() {
    val graph = testGraph()

    fun errors(
        prompt: ActivityPrompt,
        expected: ExpectedAnswer,
        lessonSkills: List<String> = listOf("skill-1"),
        activitySkills: List<String> = listOf("skill-1"),
        activitySections: List<Int> = listOf(1),
        packSections: List<Int> = listOf(1),
        grade: Int = 1,
        lessonActivityIds: List<String> = listOf("activity-1"),
    ): List<String> {
        val responseMode = "tap_select"
        val task = ActivityTask(
            activityId = "activity-1",
            lessonTitleFa = "درس آزمایشی",
            lessonId = "lesson-1",
            objectiveFa = "هدف آزمایشی",
            relatedSections = activitySections,
            responseMode = responseMode,
            activityVersion = 1,
            skillIds = activitySkills,
            instructionFa = "دستور آزمایشی",
            prompt = prompt,
            expectedAnswer = expected,
            hintsFa = listOf("راهنمایی اول"),
            correctFeedbackFa = "آفرین",
            incorrectFeedbackFa = "دوباره تلاش کن",
            explanationFa = null,
        )
        val lesson = LessonContent(
            lessonId = "lesson-1",
            titleFa = "درس آزمایشی",
            objectiveFa = "هدف آزمایشی",
            skillIds = lessonSkills,
            relatedSections = listOf(1),
            activityIds = lessonActivityIds,
        )
        val pack = PilotContentPack(
            packId = "test-pack",
            contentReleaseId = "test-release-001",
            schemaVersion = "1.0",
            curriculumVersionId = "grade-1-draft",
            grade = grade,
            status = "draft",
            sectionNumbers = packSections,
            titleFa = "بسته آزمایشی",
            lessons = listOf(lesson),
            activities = listOf(task),
            skillGraph = graph,
            skillGraphAnalysis = LearningGraphAnalyzer.analyze(graph),
        )
        return ActivityContentValidator.validate(pack, graph)
    }

    check(errors(ActivityPrompt.CountSequence(listOf("a", "b"), "token.default"), ExpectedAnswer.UniqueIds(setOf("a", "b"))).isEmpty())
    check(errors(ActivityPrompt.CountSequence(listOf("a", "b"), "token.default"), ExpectedAnswer.UniqueIds(setOf("b", "a"))).isEmpty())
    check(errors(ActivityPrompt.CountTotal(4, "token.default", listOf(3, 4, 5)), ExpectedAnswer.NumericValue(setOf(4))).isEmpty())
    check(errors(ActivityPrompt.ContinuePattern(listOf("leaf.token", "star", "leaf.token"), listOf("star", "heart")), ExpectedAnswer.ExactChoice(setOf("star"))).isEmpty())
    check(errors(ActivityPrompt.CompareSets(5, 3, "token.default", "گروه اول", "گروه دوم", listOf("left_more", "right_more", "equal")), ExpectedAnswer.ExactChoice(setOf("left_more"))).isEmpty())
    check(errors(ActivityPrompt.CompareSets(3, 3, "bead.teal", "گروه اول", "گروه دوم", listOf("left_more", "right_more", "equal")), ExpectedAnswer.ExactChoice(setOf("equal"))).isEmpty())
    check(errors(ActivityPrompt.CompareSets(3, 4, "bead.teal", "گروه اول", "گروه دوم", listOf("left_more", "right_more", "equal")), ExpectedAnswer.ExactChoice(setOf("right_more"))).isEmpty())
    val sortItems = listOf(
        com.mathadventure.app.core.learning.SortItem("leaf", "leaf.token", "برگ", "leaves", "🍃"),
        com.mathadventure.app.core.learning.SortItem("bird", "token.default", "پرنده", "animals", "🐦"),
    )
    val sortCategories = listOf(SortCategory("leaves", "برگ‌ها"), SortCategory("animals", "جانوران"))
    check(errors(
        ActivityPrompt.CategorySort("leaf.token", "برگ", "اشیا را دسته‌بندی کن", sortCategories, sortItems),
        ExpectedAnswer.CategoryAssignments(mapOf("leaf" to "leaves", "bird" to "animals")),
    ).isEmpty())
    check(errors(
        ActivityPrompt.CategorySort("leaf.token", "برگ", "اشیا را دسته‌بندی کن", sortCategories, sortItems),
        ExpectedAnswer.CategoryAssignments(mapOf("leaf" to "animals", "bird" to "leaves")),
    ).isNotEmpty())
    check(errors(ActivityPrompt.NumberNeighbor(4, NumberRelation.BEFORE, listOf(2, 3, 5)), ExpectedAnswer.NumericValue(setOf(3))).isEmpty())
    check(errors(ActivityPrompt.CombineGroups(2, 3, "token.default", listOf(4, 5, 6)), ExpectedAnswer.NumericValue(setOf(5))).isEmpty())
    check(errors(ActivityPrompt.RemoveObjects(5, 2, "token.default", listOf(2, 3, 4)), ExpectedAnswer.NumericValue(setOf(3))).isEmpty())

    check(errors(ActivityPrompt.CountTotal(4, "token.default", listOf(3, 4, 5)), ExpectedAnswer.NumericValue(setOf(3))).isNotEmpty()) {
        "CountTotal must reject an answer that does not equal the number of objects"
    }
    check(errors(ActivityPrompt.CountTotal(4, "token.default", listOf(1, 2, 5)), ExpectedAnswer.NumericValue(setOf(4))).isNotEmpty()) {
        "Expected numeric answer must be present in answer options"
    }
    check(errors(ActivityPrompt.CombineGroups(2, 3, "token.default", listOf(4, 5, 6)), ExpectedAnswer.NumericValue(setOf(4))).isNotEmpty())
    check(errors(ActivityPrompt.RemoveObjects(5, 6, "token.default", listOf(0, 1, 2)), ExpectedAnswer.NumericValue(setOf(-1))).isNotEmpty())
    check(errors(ActivityPrompt.DataGrid(
        categories = listOf(DataCategory("leaves", "برگ‌ها", 3), DataCategory("birds", "پرنده‌ها", 2)),
        questionFa = "در ردیف برگ‌ها چند خانه پر است؟", targetCategoryId = "leaves", answerOptions = listOf(2, 3, 4), visualMode = "grid",
    ), ExpectedAnswer.NumericValue(setOf(3))).isEmpty())
    check(errors(ActivityPrompt.ShapeQuestion("triangle", "corners", listOf("2", "3", "4")), ExpectedAnswer.ExactChoice(setOf("3"))).isEmpty())
    check(errors(ActivityPrompt.ShapeQuestion("triangle", "rods", listOf("2", "3", "4")), ExpectedAnswer.ExactChoice(setOf("3"))).isEmpty())
    check(errors(ActivityPrompt.ShapeQuestion("triangle", "rods", listOf("2", "3", "4")), ExpectedAnswer.ExactChoice(setOf("2"))).isNotEmpty())
    check(errors(ActivityPrompt.ShapeQuestion("rectangle", "edges", listOf("3", "4", "5")), ExpectedAnswer.ExactChoice(setOf("4"))).isEmpty())
    check(errors(ActivityPrompt.ShapeQuestion("rectangle", "edges", listOf("3", "4", "5")), ExpectedAnswer.ExactChoice(setOf("3"))).isNotEmpty())
    check(errors(ActivityPrompt.ShapeQuestion("circle", "edges", listOf("0", "1", "2")), ExpectedAnswer.ExactChoice(setOf("0"))).isNotEmpty())
    check(errors(ActivityPrompt.StoryChoice(
        "یک پرنده دیگر آمد.", "کدام مدل مناسب است؟",
        listOf(StoryChoiceOption("combine", "گروه بزرگ‌تر شد", "combine"), StoryChoiceOption("remove", "یک مورد برداشته شد", "remove")),
    ), ExpectedAnswer.ExactChoice(setOf("combine"))).isEmpty())
    check(errors(ActivityPrompt.StoryChoice(
        "دو سبد هر کدام سه گل دارند.", "کدام نشانه رابطه را نشان می‌دهد؟",
        listOf(StoryChoiceOption("equal", "دو دسته برابرند", "equal"), StoryChoiceOption("not_equal", "دو دسته برابر نیستند", "not_equal")),
    ), ExpectedAnswer.ExactChoice(setOf("equal"))).isEmpty())

    check(errors(
        ActivityPrompt.ContinuePattern(
            sequence = listOf("leaf", "leaf", "star", "leaf", "leaf", "star"),
            answerOptions = listOf("unit_two_leaf_one_star", "unit_leaf_star"),
            repeatingUnit = listOf("leaf", "leaf", "star"),
            questionFa = "کدام جمله واحد تکرار را درست توصیف می‌کند؟",
            answerLabels = mapOf("unit_two_leaf_one_star" to "دو برگ و سپس یک ستاره", "unit_leaf_star" to "یک برگ و سپس یک ستاره"),
        ),
        ExpectedAnswer.ExactChoice(setOf("unit_two_leaf_one_star")),
    ).isEmpty())
    check(errors(ActivityPrompt.CategorySort(
        "leaf.token", "برگ سبز", "این برگ به کدام دسته تعلق دارد؟",
        listOf(SortCategory("leaves", "برگ‌ها"), SortCategory("animals", "جانوران"), SortCategory("tools", "ابزارها")),
    ), ExpectedAnswer.ExactChoice(setOf("leaves"))).isEmpty())
    check(errors(ActivityPrompt.NumberNeighbor(4, NumberRelation.BEFORE, listOf(2, 3, 5)), ExpectedAnswer.NumericValue(setOf(2))).isNotEmpty())
    check(errors(ActivityPrompt.CompareSets(5, 3, "token.default", "گروه اول", "گروه دوم", listOf("left_more", "right_more", "equal")), ExpectedAnswer.ExactChoice(setOf("equal"))).isNotEmpty())
    check(errors(ActivityPrompt.ContinuePattern(listOf("leaf.token", "star", "leaf.token"), listOf("star", "heart")), ExpectedAnswer.ExactChoice(setOf("moon"))).isNotEmpty())
    check(errors(ActivityPrompt.CountSequence(listOf("a", "b"), "token.default"), ExpectedAnswer.UniqueIds(setOf("a", "c"))).isNotEmpty())
    check(errors(ActivityPrompt.CountSequence(listOf("a", "b"), "unsupported.asset"), ExpectedAnswer.UniqueIds(setOf("a", "b"))).isNotEmpty())
    check(errors(ActivityPrompt.CountSequence(listOf("a", "b"), "token.default", "unsupported-layout"), ExpectedAnswer.UniqueIds(setOf("a", "b"))).isNotEmpty())

    check(errors(ActivityPrompt.CountTotal(4, "token.default", listOf(3, 4, 5)), ExpectedAnswer.NumericValue(setOf(4)), lessonActivityIds = emptyList()).isNotEmpty()) {
        "A lesson must explicitly reference its activities"
    }
    check(errors(ActivityPrompt.CountTotal(4, "token.default", listOf(3, 4, 5)), ExpectedAnswer.NumericValue(setOf(4)), activitySkills = listOf("unknown-skill")).isNotEmpty())
    check(errors(ActivityPrompt.CountTotal(4, "token.default", listOf(3, 4, 5)), ExpectedAnswer.NumericValue(setOf(4)), activitySections = listOf(2)).isNotEmpty())
    check(errors(ActivityPrompt.CountTotal(4, "token.default", listOf(3, 4, 5)), ExpectedAnswer.NumericValue(setOf(4)), grade = 2).isNotEmpty())

    println("CONTENT VALIDATOR: PASS (14 valid prompt cases + 14 invalid-content cases)")
}

private fun testGraph(): SkillGraph = SkillGraph(
    graphId = "test-graph",
    curriculumVersionId = "test-curriculum",
    schemaVersion = "1",
    status = "draft",
    skills = listOf(SkillDefinition("skill-1", "CNT", "شمارش", "هدف قابل مشاهده", emptyList(), listOf(1))),
    sectionSkillMap = listOf(SectionSkillMap(1, listOf("skill-1"))),
)

class ActivityContentValidatorLegacyRegressionTest {
    @Test
    fun legacyPromptValidationCasesRemainCovered() {
        activityContentValidatorChecks()
    }
}
