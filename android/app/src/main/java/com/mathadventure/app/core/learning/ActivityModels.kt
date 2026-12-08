package com.mathadventure.app.core.learning

/** Whitelisted, data-only prompts. Unknown content types are rejected by the repository mapper. */
sealed interface ActivityPrompt {
    /** Tap events are recorded in event order, but counting correctness is order-independent. */
    data class CountSequence(
        val objectIds: List<String>,
        val objectAssetId: String,
        val layoutVariant: String = "grid",
    ) : ActivityPrompt

    /** Build a requested quantity by selecting that many objects from a larger set. */
    data class MakeQuantity(
        val objectIds: List<String>,
        val targetCount: Int,
        val objectAssetId: String,
        val layoutVariant: String = "grid",
    ) : ActivityPrompt
    data class CountTotal(
        val objectCount: Int,
        val objectAssetId: String,
        val answerOptions: List<Int>,
        val layoutVariant: String = "grid",
        val questionMode: String = "count_total",
    ) : ActivityPrompt

    /** Guided tracing of a whitelisted Persian numeral; not freehand handwriting recognition. */
    data class TraceNumber(
        val number: Int,
        val templateVersion: String = "fa-grade1-v1",
    ) : ActivityPrompt
    /** Build all ordered two-part compositions of a fixed total by moving one counter at a time. */
    data class NumberBonds(
        val targetNumber: Int,
        val questionFa: String,
        val leftLabelFa: String = "بشقاب چپ",
        val rightLabelFa: String = "بشقاب راست",
    ) : ActivityPrompt

    /** Continue the vertical position pattern of green cells in a three-row grid strip. */
    data class GridPatternContinue(
        val repeatingUnit: List<Int>,
        val givenRows: List<Int>,
        val targetColumnCount: Int,
        val questionFa: String,
    ) : ActivityPrompt

    data class ContinuePattern(
        val sequence: List<String>,
        val answerOptions: List<String>,
        val repeatingUnit: List<String> = emptyList(),
        /** Optional stage-specific question for language/symbol linkage. */
        val questionFa: String = "کدام شکل بعد از این می‌آید؟",
        /** Human-readable labels keyed by stable answer option IDs; empty keeps the visual glyph choices. */
        val answerLabels: Map<String, String> = emptyMap(),
        /** Optional build mode: learner places a repeated unit into ordered slots instead of choosing one tile. */
        val constructionLength: Int? = null,
        /** Individual source tiles; duplicates are intentional and each index is independently movable. */
        val constructionTiles: List<String> = emptyList(),
        /** Hide the solution highlight when the learner must independently discover the repeating unit. */
        val revealRepeatingUnit: Boolean = true,
    ) : ActivityPrompt

    data class CompareSets(
        val leftCount: Int,
        val rightCount: Int,
        val objectAssetId: String,
        val leftLabelFa: String,
        val rightLabelFa: String,
        val answerOptions: List<String>,
        val interactionKind: String = "compare_sets",
    ) : ActivityPrompt

    /** Pairwise length comparison using equal-sized visual units and a shared start edge. */
    data class CompareLengths(
        val leftLengthUnits: Int,
        val rightLengthUnits: Int,
        val leftLabelFa: String,
        val rightLabelFa: String,
        val questionFa: String,
        val answerOptions: List<String>,
        val visualMode: String = "equal_unit_bars",
    ) : ActivityPrompt

    /** Orders three or four unequal lengths from shortest to longest by an accessible tap sequence. */
    data class SortLengths(
        val items: List<LengthSortItem>,
        val questionFa: String,
    ) : ActivityPrompt

    data class LengthSortItem(
        val itemId: String,
        val labelFa: String,
        val lengthUnits: Int,
    )

    /** Measures one object by iterating equal, gap-free non-standard units end-to-end. */
    data class MeasureLength(
        val measuredUnits: Int,
        val objectLabelFa: String,
        val unitKind: String,
        val unitLabelFa: String,
        val questionFa: String,
        val answerOptions: List<Int>,
        val visualMode: String = "repeated_equal_units",
    ) : ActivityPrompt

    data class NumberNeighbor(
        val shownNumber: Int,
        val relation: NumberRelation,
        val answerOptions: List<Int>,
    ) : ActivityPrompt

    data class CombineGroups(
        val firstCount: Int,
        val secondCount: Int,
        val objectAssetId: String,
        val answerOptions: List<Int>,
        val visualMode: String = "object_groups",
        val questionFa: String = "دو دست را ببین و تعداد انگشتان را با هم بشمار.",
    ) : ActivityPrompt

    /** Three-frame subtraction story: were, went, remained; all three counts form one ordered answer. */
    data class WereWentRemained(
        val storyTitleFa: String,
        val objectNameFa: String,
        val objectAssetId: String,
        val totalCount: Int,
        val wentCount: Int,
        val remainedCount: Int,
        val numberOptions: List<Int>,
        val questionFa: String,
    ) : ActivityPrompt

    data class RemoveObjects(
        val totalCount: Int,
        val removedCount: Int,
        val objectAssetId: String,
        val answerOptions: List<Int>,
        val visualMode: String = "objects",
        val showEquation: Boolean = false,
    ) : ActivityPrompt

    /** A small, source-traceable data representation shown as a tally or a row/column grid. */
    data class DataGrid(
        val categories: List<DataCategory>,
        val questionFa: String,
        val targetCategoryId: String,
        val answerOptions: List<Int>,
        val visualMode: String = "tally",
    ) : ActivityPrompt

    /** A 9x9 number grid with one missing number in each row and column. */
    data class NumberGridComplete(
        val cells: List<Int>,
        val targetCellIndex: Int,
        val questionFa: String,
        val answerOptions: List<Int>,
        val visualMode: String = "sudoku_3x3",
    ) : ActivityPrompt

    data class NumberColumnItem(
        val columnId: String,
        val labelFa: String,
        val value: Int,
    )

    /** Vertical number columns use equal-sized cells and a shared bottom baseline. */
    data class NumberColumns(
        val columns: List<NumberColumnItem>,
        val questionFa: String,
        val answerOptions: List<Int>,
        val visualMode: String = "bottom_up_equal_cells",
    ) : ActivityPrompt

    /** Shape identification and feature-counting use the same visual model with different questions. */
    data class ShapeQuestion(
        val shapeId: String,
        val questionMode: String,
        val answerOptions: List<String>,
    ) : ActivityPrompt

    /** Complete the missing half of a grid-based mirror shape by tapping its reflected cells. */
    data class SymmetryComplete(
        val rows: Int,
        val columns: Int,
        val axisOrientation: String,
        val axisIndex: Int,
        val givenCells: List<String>,
        val selectableCells: List<String>,
        val selectionLimit: Int,
        val questionFa: String,
    ) : ActivityPrompt

    /** Interpreting a short illustrated story before choosing a mathematical model. */
    data class StoryChoice(
        val storyFa: String,
        val questionFa: String,
        val options: List<StoryChoiceOption>,
        /** Optional concrete model that must be built before the learner classifies the story change. */
        val combineManipulation: StoryCombineManipulation? = null,
    ) : ActivityPrompt

    /** One-object classification interaction used to introduce sorting into simple data work. */
    data class CategorySort(
        val itemAssetId: String,
        val itemLabelFa: String,
        val questionFa: String,
        val categories: List<SortCategory>,
        /** Multiple independently movable items; an empty list retains the legacy single-item prompt. */
        val items: List<SortItem> = emptyList(),
        val interactionKind: String = "category_sort",
    ) : ActivityPrompt
}

/** Available object IDs for count and target-quantity selection interactions. */
fun ActivityPrompt.countSelectionObjectIds(): List<String>? = when (this) {
    is ActivityPrompt.CountSequence -> objectIds
    is ActivityPrompt.MakeQuantity -> objectIds
    else -> null
}

/** Returns the tap count which completes a count/target-quantity interaction. */
fun ActivityPrompt.countSelectionLimit(): Int? = when (this) {
    is ActivityPrompt.CountSequence -> objectIds.size
    is ActivityPrompt.MakeQuantity -> targetCount
    else -> null
}

/** IDs accepted by ordered tap interactions; response order is the learner's evidence sequence. */
fun ActivityPrompt.tapSequenceObjectIds(): List<String>? = when (this) {
    is ActivityPrompt.CountSequence -> objectIds
    is ActivityPrompt.SortLengths -> items.map { it.itemId }
    is ActivityPrompt.SymmetryComplete -> selectableCells
    else -> null
}

/** Number of taps that completes an ordered selection; symmetry leaves distractor cells untapped. */
fun ActivityPrompt.tapSequenceSelectionLimit(): Int? = when (this) {
    is ActivityPrompt.SymmetryComplete -> selectionLimit
    else -> tapSequenceObjectIds()?.size
}

internal fun parseSymmetryCellPosition(cellId: String): Pair<Int, Int>? {
    if (!cellId.startsWith("r")) return null
    val separator = cellId.indexOf('c')
    if (separator <= 1 || separator == cellId.lastIndex) return null
    val row = cellId.substring(1, separator).toIntOrNull() ?: return null
    val column = cellId.substring(separator + 1).toIntOrNull() ?: return null
    return row to column
}

/** Derives the unique cells that mirror the given half across the declared central axis. */
internal fun ActivityPrompt.SymmetryComplete.expectedMirrorCellIds(): Set<String> =
    givenCells.mapNotNull { cellId ->
        val (row, column) = parseSymmetryCellPosition(cellId) ?: return@mapNotNull null
        when (axisOrientation) {
            "vertical" -> "r${row}c${2 * axisIndex - column}"
            "horizontal" -> "r${2 * axisIndex - row}c${column}"
            else -> null
        }
    }.toSet()

data class DataCategory(
    val categoryId: String,
    val labelFa: String,
    val count: Int,
)

data class StoryChoiceOption(
    val optionId: String,
    val labelFa: String,
    val visualType: String,
)

/** A concrete two-group model for a story in which new objects join an existing group. */
data class StoryCombineManipulation(
    val firstCount: Int,
    val secondCount: Int,
    val objectAssetId: String,
    val completionOptionId: String,
)

data class SortCategory(
    val categoryId: String,
    val labelFa: String,
)

data class SortItem(
    val itemId: String,
    val itemAssetId: String,
    val itemLabelFa: String,
    val expectedCategoryId: String,
    val glyphFa: String = "",
)

/** Normalized drawing evidence. Coordinates are canvas-relative and are never RTL-mirrored. */
data class NumberTracePoint(val x: Float, val y: Float)
data class NumberTraceStroke(val points: List<NumberTracePoint>)

/** Whitelisted visual IDs and arrangements understood by the native prompt renderer. */
object ActivityPromptVisualContract {
    val objectAssetIds: Set<String> = setOf("bead.teal", "leaf.token", "token.default", "grid.point")
    val countSequenceLayouts: Set<String> = setOf("grid", "scattered-not-overlapping", "shape-grid-square")
    val countTotalLayouts: Set<String> = setOf("grid", "new-layout", "subitizing-dots", "five-frame", "five-plus", "finger-model")
    val measurementUnitKinds: Set<String> = setOf("paper_clip", "linking_cube")
}

enum class NumberRelation { BEFORE, AFTER }

sealed interface ExpectedAnswer {
    /** The learner must select every expected object exactly once; tap order is not assessed. */
    data class UniqueIds(val values: Set<String>) : ExpectedAnswer
    /** A fixed number of distinct objects may be chosen from a larger available set. */
    data class QuantitySelection(val count: Int) : ExpectedAnswer
    /** Kept for genuinely order-sensitive activities; not used by CountSequence. */
    data class OrderedIds(val values: List<String>) : ExpectedAnswer
    data class NumericValue(val acceptedValues: Set<Int>) : ExpectedAnswer
    data class ExactChoice(val acceptedValues: Set<String>) : ExpectedAnswer
    data class CategoryAssignments(val acceptedAssignments: Map<String, String>) : ExpectedAnswer
    data class NumberTrace(val targetNumber: Int) : ExpectedAnswer
}

sealed interface ActivityResponse {
    /** The list preserves tap-event order for evidence; evaluators may apply set semantics. */
    data class OrderedIds(val values: List<String>) : ActivityResponse
    data class NumericValue(val value: Int) : ActivityResponse
    data class ExactChoice(val value: String) : ActivityResponse
    data class CategoryAssignments(
        val assignments: Map<String, String>,
        val eventTrace: List<String> = emptyList(),
    ) : ActivityResponse
    data class NumberTrace(val strokes: List<NumberTraceStroke>) : ActivityResponse
}

enum class EvaluationResult {
    CORRECT,
    INCORRECT,
    INCOMPLETE,
    INVALID,
}

data class ActivityTask(
    val activityId: String,
    val lessonTitleFa: String,
    val lessonId: String = "",
    val objectiveFa: String = "",
    val relatedSections: List<Int> = emptyList(),
    val responseMode: String = "tap_select",
    val activityVersion: Int = 1,
    val skillIds: List<String>,
    val instructionFa: String,
    val prompt: ActivityPrompt,
    val expectedAnswer: ExpectedAnswer,
    val hintsFa: List<String>,
    val correctFeedbackFa: String,
    val incorrectFeedbackFa: String,
    val explanationFa: String?,
    val stageId: String = "guided_practice",
    val componentIds: List<String> = emptyList(),
    val sourceTracePages: List<Int> = emptyList(),
    val audioAssetId: String? = null,
)

/**
 * Pure domain evaluator. It calculates answer correctness only; it does not infer mastery.
 * Mastery needs multiple evidence types and an approved, versioned education policy.
 */
object ActivityAnswerEvaluator {
    fun evaluate(expected: ExpectedAnswer, response: ActivityResponse): EvaluationResult =
        when {
            expected is ExpectedAnswer.NumberTrace && response is ActivityResponse.NumberTrace ->
                NumberTraceEvaluator.evaluate(expected.targetNumber, response.strokes)
            expected is ExpectedAnswer.UniqueIds && response is ActivityResponse.OrderedIds -> {
                when {
                    response.values.isEmpty() -> EvaluationResult.INCOMPLETE
                    response.values.size != response.values.distinct().size -> EvaluationResult.INVALID
                    response.values.any { it !in expected.values } -> EvaluationResult.INVALID
                    response.values.size < expected.values.size -> EvaluationResult.INCOMPLETE
                    response.values.size > expected.values.size -> EvaluationResult.INVALID
                    response.values.toSet() == expected.values -> EvaluationResult.CORRECT
                    else -> EvaluationResult.INCORRECT
                }
            }
            expected is ExpectedAnswer.QuantitySelection && response is ActivityResponse.OrderedIds -> {
                val selected = response.values
                when {
                    expected.count <= 0 -> EvaluationResult.INVALID
                    selected.isEmpty() -> EvaluationResult.INCOMPLETE
                    selected.distinct().size != selected.size -> EvaluationResult.INVALID
                    selected.size < expected.count -> EvaluationResult.INCOMPLETE
                    selected.size > expected.count -> EvaluationResult.INVALID
                    else -> EvaluationResult.CORRECT
                }
            }
            expected is ExpectedAnswer.OrderedIds && response is ActivityResponse.OrderedIds -> {
                when {
                    response.values.isEmpty() -> EvaluationResult.INCOMPLETE
                    response.values.size < expected.values.size -> EvaluationResult.INCOMPLETE
                    response.values.size != expected.values.size -> EvaluationResult.INVALID
                    response.values.toSet().size != response.values.size -> EvaluationResult.INVALID
                    expected.values.toSet().size != expected.values.size -> EvaluationResult.INVALID
                    response.values == expected.values -> EvaluationResult.CORRECT
                    else -> EvaluationResult.INCORRECT
                }
            }
            expected is ExpectedAnswer.NumericValue && response is ActivityResponse.NumericValue ->
                if (response.value in expected.acceptedValues) EvaluationResult.CORRECT else EvaluationResult.INCORRECT
            expected is ExpectedAnswer.ExactChoice && response is ActivityResponse.ExactChoice ->
                if (response.value in expected.acceptedValues) EvaluationResult.CORRECT else EvaluationResult.INCORRECT
            expected is ExpectedAnswer.CategoryAssignments && response is ActivityResponse.CategoryAssignments -> {
                val expectedAssignments = expected.acceptedAssignments
                val actualAssignments = response.assignments
                when {
                    actualAssignments.isEmpty() || actualAssignments.size < expectedAssignments.size -> EvaluationResult.INCOMPLETE
                    actualAssignments.keys.any { it !in expectedAssignments.keys } -> EvaluationResult.INVALID
                    actualAssignments.values.any { it !in expectedAssignments.values } -> EvaluationResult.INVALID
                    actualAssignments.keys != expectedAssignments.keys -> EvaluationResult.INCOMPLETE
                    actualAssignments == expectedAssignments -> EvaluationResult.CORRECT
                    else -> EvaluationResult.INCORRECT
                }
            }
            else -> EvaluationResult.INVALID
        }
}

/** One hint is revealed at a time. Exhaustion returns null; hints are never auto-revealed. */
class HintSequence(private val hints: List<String>) {
    private var nextIndex: Int = 0

    val usedCount: Int
        get() = nextIndex

    fun revealNext(): String? {
        if (nextIndex >= hints.size) return null
        return hints[nextIndex++]
    }
}

/** Canonical status labels from MA-02. The pilot records evidence but does not assign status. */

/** A persisted learner response decoded from Room; safe to feed into deterministic feedback. */
data class RecordedActivityAttempt(
    val response: ActivityResponse,
    val result: EvaluationResult,
    val hintsUsed: Int,
    val submittedAtEpochMillis: Long,
) {
    init {
        require(result == EvaluationResult.CORRECT || result == EvaluationResult.INCORRECT)
        require(hintsUsed >= 0)
        require(submittedAtEpochMillis >= 0)
    }
}

enum class SkillEvidenceStatus {
    UNRECORDED,
    FAMILIARIZING,
    DEVELOPING,
    INDEPENDENT,
    STABLE,
}

/** A compact, non-mastery summary suitable for local evidence reporting. */
data class ActivityEvidenceSummary(
    val attemptCount: Int,
    val correctAttemptCount: Int,
    val incorrectAttemptCount: Int,
    val hintsUsed: Int,
    val distinctActivityIds: Set<String>,
) {
    init {
        require(attemptCount >= 0)
        require(correctAttemptCount >= 0 && incorrectAttemptCount >= 0)
        require(correctAttemptCount + incorrectAttemptCount == attemptCount)
        require(hintsUsed >= 0)
    }
}
