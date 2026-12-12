package com.mathadventure.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.ui.theme.AdventurePalette

/**
 * QA-only preview for the Section 1 pages 4-5 four-slot pattern-construction Candidate.
 * Uses the production ContinuePattern renderer; all state stays local and outside the Pilot Pack.
 */
@Composable
internal fun PatternBuildVerticalSliceScreen(onExit: () -> Unit) {
    var interactionDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var submittedAnswer by rememberSaveable { mutableStateOf<String?>(null) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }

    val prompt = remember {
        ActivityPrompt.ContinuePattern(
            sequence = listOf("leaf", "star"),
            answerOptions = listOf(
                "leaf|star|leaf|star",
                "leaf|leaf|star|star",
                "star|leaf|star|leaf",
            ),
            repeatingUnit = listOf("leaf", "star"),
            questionFa = "قطعه‌ها را از روی واحد برگ و ستاره بچین.",
            constructionLength = 4,
            constructionTiles = listOf("leaf", "star", "leaf", "star", "heart"),
            revealRepeatingUnit = true,
        )
    }
    val solved = submittedAnswer == "leaf|star|leaf|star"

    LessonStageScaffold(
        lessonTitle = "ساخت واحد تکرارشونده",
        stageIndex = 1,
        stageCount = 1,
        stageTitle = "پیش‌نمایش Candidate دست‌ورزی · صفحه‌های ۴ و ۵",
        continueLabel = "بازگشت به QA",
        canContinue = true,
        onExit = onExit,
        onContinue = onExit,
    ) {
        StageSceneIllustration(
            lessonId = "g1-pattern-001",
            modifier = Modifier.fillMaxWidth().height(150.dp),
            description = "گنجشک کنار مسیر تکرارشوندهٔ برگ و ستاره در باغ",
        )
        MascotGuide(
            messageFa = "برگ و ستاره یک واحد می‌سازند. همین ترتیب را دو بار بچین.",
            descriptionFa = "قطب‌نمای کودک راهنمای ساخت الگوی برگ و ستاره است",
        )

        OutlinedButton(
            onClick = { if (hintLevel < 2) hintLevel += 1 },
            enabled = !solved && hintLevel < 2,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(if (hintLevel == 0) "راهنمایی می‌خواهم" else "راهنمایی بیشتر")
        }
        if (hintLevel > 0) {
            PatternBuildNotice(
                text = if (hintLevel == 1) {
                    "دو قطعهٔ نخست را با هم ببین؛ این یک واحد است."
                } else {
                    "واحد را به همان ترتیب دوباره بچین: برگ، سپس ستاره."
                },
                success = false,
            )
        }

        ActivityPromptRenderer(
            prompt = prompt,
            currentTappedIds = emptyList(),
            isCurrentCorrect = solved,
            isInputEnabled = true,
            onTapObject = {},
            onSubmitNumber = {},
            onSubmitChoice = { submittedAnswer = it },
            onResetCount = {},
            onUndoCount = {},
            interactionDraft = interactionDraft,
            onInteractionDraftChanged = {
                interactionDraft = it
                submittedAnswer = null
            },
            visualFirst = false,
        )

        when {
            solved -> PatternBuildNotice(
                text = "آفرین؛ واحد برگ و ستاره را دو بار به ترتیب ساختی.",
                success = true,
            )
            submittedAnswer != null -> PatternBuildNotice(
                text = "به واحد برگ و ستاره نگاه کن؛ ترتیب قطعه‌ها را از آغاز بررسی کن.",
                success = false,
            )
        }
    }
}

@Composable
private fun PatternBuildNotice(text: String, success: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (success) AdventurePalette.softGreen else AdventurePalette.softOrange,
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(12.dp),
            color = AdventurePalette.ink,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
        )
    }
}
