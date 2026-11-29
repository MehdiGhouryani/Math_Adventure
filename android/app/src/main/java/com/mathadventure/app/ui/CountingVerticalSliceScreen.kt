package com.mathadventure.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.mathadventure.app.core.learning.EvaluationResult
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

private const val COUNTING_STAGE_COUNT = 7
internal val countingBeadIds = listOf("bead-01", "bead-02", "bead-03", "bead-04")
internal val guidedBeadIds = listOf("guided-01", "guided-02", "guided-03")
internal val transferLeafIds = listOf("leaf-01", "leaf-02", "leaf-03", "leaf-04", "leaf-05")

/**
 * Native Compose design preview for the seven MA-02 stages.
 * This preview is intentionally isolated from Room and the production Pilot session.
 */
@Composable
internal fun CountingVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableStateOf(1) }
    var countedBeads by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var guidedCounted by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var transferCounted by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var guidedAnswer by rememberSaveable { mutableStateOf(-1) }
    var transferAnswer by rememberSaveable { mutableStateOf(-1) }
    var hintLevel by rememberSaveable { mutableStateOf(0) }
    var guidedWrongAttempts by rememberSaveable { mutableStateOf(0) }
    var transferWrongAttempts by rememberSaveable { mutableStateOf(0) }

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
    val guidedTouchResult = evaluateUniqueTouchSet(guidedBeadIds, guidedCounted)
    val transferTouchResult = evaluateUniqueTouchSet(transferLeafIds, transferCounted)
    val guidedNumberResult = evaluateSelectedTotal(expected = 3, selected = guidedAnswer)
    val transferNumberResult = evaluateSelectedTotal(expected = 5, selected = transferAnswer)
    val guidedComplete = guidedTouchResult == EvaluationResult.CORRECT && guidedNumberResult == EvaluationResult.CORRECT
    val transferComplete = transferTouchResult == EvaluationResult.CORRECT && transferNumberResult == EvaluationResult.CORRECT

    val canContinue = when (stageIndex) {
        1, 3, 4, 7 -> true
        2 -> beadResult == EvaluationResult.CORRECT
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
            3 -> VisualModelStageContent()
            4 -> SymbolStageContent()
            5 -> GuidedPracticeStageContent(
                countedIds = guidedCounted,
                answer = guidedAnswer,
                hintLevel = hintLevel,
                onTap = { id -> if (id !in guidedCounted) guidedCounted = guidedCounted + id },
                onChoose = {
                    guidedAnswer = it
                    if (it != 3) guidedWrongAttempts += 1
                },
                onRevealHint = { if (hintLevel < 2) hintLevel += 1 },
            )
            6 -> TransferStageContent(
                countedIds = transferCounted,
                answer = transferAnswer,
                onTap = { id -> if (id !in transferCounted) transferCounted = transferCounted + id },
                onChoose = {
                    transferAnswer = it
                    if (it != 5) transferWrongAttempts += 1
                },
            )
            7 -> EvidenceStageContent(
                countingTouchesComplete = beadResult == EvaluationResult.CORRECT && guidedTouchResult == EvaluationResult.CORRECT,
                transferTouchesComplete = transferTouchResult == EvaluationResult.CORRECT,
                guidedTotalComplete = guidedNumberResult == EvaluationResult.CORRECT,
                transferTotalComplete = transferNumberResult == EvaluationResult.CORRECT,
                countingContextsCompleted = listOf(beadResult, guidedTouchResult, transferTouchResult).count { it == EvaluationResult.CORRECT },
                totalContextsCompleted = listOf(guidedNumberResult, transferNumberResult).count { it == EvaluationResult.CORRECT },
                hintCount = hintLevel,
                guidedWrongAttempts = guidedWrongAttempts,
                transferWrongAttempts = transferWrongAttempts,
            )
        }
    }
}
