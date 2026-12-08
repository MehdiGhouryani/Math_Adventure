package com.mathadventure.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.mathadventure.app.core.learning.EvaluationResult

private const val SUBTRACTION_STAGE_COUNT = 7

/** Isolated Compose QA preview; it does not create a Pilot session or write Room progress. */
@Composable
internal fun SubtractionVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var foundationAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var foundationDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var visualAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var visualWrongAttempts by rememberSaveable { mutableIntStateOf(0) }
    var guidedAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var guidedDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var guidedHintLevel by rememberSaveable { mutableIntStateOf(0) }
    var transferAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var transferDraft by rememberSaveable { mutableStateOf<String?>(null) }

    val foundationResult = evaluateSelectedTotal(expected = 2, selected = foundationAnswer)
    val visualResult = evaluateSelectedTotal(expected = 2, selected = visualAnswer)
    val guidedResult = evaluateSelectedTotal(expected = 3, selected = guidedAnswer)
    val transferResult = evaluateSelectedTotal(expected = 2, selected = transferAnswer)

    val stageTitle = when (stageIndex) {
        1 -> "داستان و موقعیت"
        2 -> "تجربهٔ عینی"
        3 -> "بازنمایی دیداری"
        4 -> "زبان ریاضی؛ بدون نماد رسمی"
        5 -> "تمرین هدایت‌شده"
        6 -> "انتقال یادگیری"
        else -> "شاهد یادگیری"
    }
    val canContinue = when (stageIndex) {
        1, 4, 7 -> true
        2 -> foundationResult == EvaluationResult.CORRECT
        3 -> visualResult == EvaluationResult.CORRECT
        5 -> guidedResult == EvaluationResult.CORRECT
        6 -> transferResult == EvaluationResult.CORRECT
        else -> false
    }

    LessonStageScaffold(
        lessonTitle = "بردار و باقی‌مانده را پیدا کن",
        stageIndex = stageIndex,
        stageCount = SUBTRACTION_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == SUBTRACTION_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = { if (stageIndex == SUBTRACTION_STAGE_COUNT) onExit() else stageIndex += 1 },
    ) {
        when (stageIndex) {
            1 -> SubtractionStoryStageContent()
            2 -> SubtractionHandsOnStageContent(
                answer = foundationAnswer,
                draft = foundationDraft,
                onDraftChanged = { foundationDraft = it },
                onSubmit = { foundationAnswer = it },
            )
            3 -> SubtractionVisualModelStageContent(
                answer = visualAnswer,
                wrongAttempts = visualWrongAttempts,
                onChoose = {
                    visualAnswer = it
                    if (it != 2) visualWrongAttempts += 1
                },
            )
            4 -> SubtractionLanguageStageContent()
            5 -> SubtractionGuidedPracticeStageContent(
                answer = guidedAnswer,
                draft = guidedDraft,
                hintLevel = guidedHintLevel,
                onDraftChanged = { guidedDraft = it },
                onSubmit = { guidedAnswer = it },
                onRevealHint = { if (guidedHintLevel < 2) guidedHintLevel += 1 },
            )
            6 -> SubtractionTransferStageContent(
                answer = transferAnswer,
                draft = transferDraft,
                onDraftChanged = { transferDraft = it },
                onSubmit = { transferAnswer = it },
            )
            7 -> SubtractionEvidenceStageContent(
                foundationComplete = foundationResult == EvaluationResult.CORRECT,
                visualComplete = visualResult == EvaluationResult.CORRECT,
                guidedComplete = guidedResult == EvaluationResult.CORRECT,
                transferComplete = transferResult == EvaluationResult.CORRECT,
                visualWrongAttempts = visualWrongAttempts,
                guidedHintLevel = guidedHintLevel,
            )
        }
    }
}
