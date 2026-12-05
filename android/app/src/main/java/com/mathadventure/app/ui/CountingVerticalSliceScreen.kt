package com.mathadventure.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.mathadventure.app.core.learning.EvaluationResult
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

private const val COUNTING_STAGE_COUNT = 7
internal val countingBeadIds = listOf("bead-01", "bead-02", "bead-03", "bead-04")
internal val transferLeafIds = listOf("leaf-01", "leaf-02", "leaf-03", "leaf-04", "leaf-05")
internal val visualLeafIds = listOf("visual-leaf-01", "visual-leaf-02", "visual-leaf-03", "visual-leaf-04", "visual-leaf-05")

/**
 * Native Compose design preview for the seven MA-02 stages.
 * This preview is intentionally isolated from Room and the production Pilot session.
 */
@Composable
internal fun CountingVerticalSliceScreen(onExit: () -> Unit, initialStageIndex: Int = 1) {
    require(initialStageIndex in 1..COUNTING_STAGE_COUNT)
    var stageIndex by rememberSaveable(initialStageIndex) { mutableStateOf(initialStageIndex) }
    var countedBeads by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var transferCounted by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var visualTotalAnswer by rememberSaveable { mutableStateOf(-1) }
    var symbolMatchAnswer by rememberSaveable { mutableStateOf(-1) }
    var guidedAnswer by rememberSaveable { mutableStateOf(-1) }
    var hintLevel by rememberSaveable { mutableStateOf(0) }
    var guidedWrongAttempts by rememberSaveable { mutableStateOf(0) }

    val stageTitle = when (stageIndex) {
        1 -> "داستان و موقعیت"
        2 -> "تجربه عینی"
        3 -> "نمایش تصویری"
        4 -> "زبان و نماد ریاضی"
        5 -> "تمرین هدایت‌شده"
        6 -> "انتقال یادگیری"
        else -> "شاهد یادگیری"
    }
    val beadResult = evaluateUniqueTouchSet(countingBeadIds, countedBeads)
    val transferTouchResult = evaluateUniqueTouchSet(transferLeafIds, transferCounted)
    val visualTotalResult = evaluateSelectedTotal(expected = 5, selected = visualTotalAnswer)
    val symbolMatchResult = evaluateSelectedTotal(expected = 5, selected = symbolMatchAnswer)
    val visualTotalComplete = visualTotalResult == EvaluationResult.CORRECT
    val symbolMatchComplete = symbolMatchResult == EvaluationResult.CORRECT
    val guidedRecognitionResult = evaluateSelectedTotal(expected = 3, selected = guidedAnswer)
    val guidedComplete = guidedRecognitionResult == EvaluationResult.CORRECT
    val transferComplete = transferTouchResult == EvaluationResult.CORRECT

    val canContinue = when (stageIndex) {
        1, 7 -> true
        2 -> beadResult == EvaluationResult.CORRECT
        3 -> visualTotalComplete
        4 -> symbolMatchComplete
        5 -> guidedComplete
        6 -> transferComplete
        else -> false
    }

    LessonStageScaffold(
        lessonTitle = "بشمار و پیدا کن",
        stageIndex = stageIndex,
        stageCount = COUNTING_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == COUNTING_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == COUNTING_STAGE_COUNT) onExit() else stageIndex += 1
        },
    ) {
        when (stageIndex) {
            1 -> StoryStageContent()
            2 -> HandsOnStageContent(
                countedIds = countedBeads,
                onTap = { id -> if (id !in countedBeads) countedBeads = countedBeads + id },
            )
            3 -> VisualModelStageContent(
                answer = visualTotalAnswer,
                onChoose = { visualTotalAnswer = it },
            )
            4 -> SymbolStageContent(
                answer = symbolMatchAnswer,
                onChoose = { symbolMatchAnswer = it },
            )
            5 -> GuidedPracticeStageContent(
                answer = guidedAnswer,
                hintLevel = hintLevel,
                onChoose = {
                    guidedAnswer = it
                    if (it != 3) guidedWrongAttempts += 1
                },
                onRevealHint = { if (hintLevel < 2) hintLevel += 1 },
            )
            6 -> TransferStageContent(
                countedIds = transferCounted,
                onTap = { id -> if (id !in transferCounted) transferCounted = transferCounted + id },
            )
            7 -> EvidenceStageContent(
                countingTouchesComplete = beadResult == EvaluationResult.CORRECT,
                transferTouchesComplete = transferTouchResult == EvaluationResult.CORRECT,
                visualModelComplete = visualTotalComplete,
                symbolMatchComplete = symbolMatchComplete,
                guidedRecognitionComplete = guidedRecognitionResult == EvaluationResult.CORRECT,
                hintCount = hintLevel,
                guidedWrongAttempts = guidedWrongAttempts,
            )
        }
    }
}
