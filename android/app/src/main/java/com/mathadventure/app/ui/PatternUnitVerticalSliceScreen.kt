package com.mathadventure.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.ui.theme.AdventurePalette

/**
 * Isolated QA preview for page 34: the learner constructs the repeating unit without a revealed guide.
 * The Candidate remains a draft and this screen does not record ActivityAttempt or Skill Evidence.
 */
@Composable
internal fun PatternUnitVerticalSliceScreen(onExit: () -> Unit) {
    var interactionDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var submittedAnswer by rememberSaveable { mutableStateOf<String?>(null) }
    val solved = submittedAnswer == "leaf|leaf|star"

    LessonStageScaffold(
        lessonTitle = "ساخت بخش تکرارشونده",
        stageIndex = 1,
        stageCount = 1,
        stageTitle = "پیش‌نمایش تعاملی صفحهٔ ۳۴",
        continueLabel = "بازگشت به مسیر QA",
        canContinue = true,
        onExit = onExit,
        onContinue = onExit,
    ) {
        Text(
            text = "به ردیف شکل‌ها نگاه کن. بخشی را که با همان ترتیب تکرار می‌شود، در سه جایگاه بساز.",
            style = MaterialTheme.typography.bodyMedium,
            color = AdventurePalette.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.softOrange,
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = "راهنمای واحد تکرار عمداً پنهان است تا ترتیب پاسخ از قبل نشان داده نشود. جایگاه آموزشی Candidate هنوز به بازبینی آموزگار نیاز دارد.",
                modifier = Modifier.padding(12.dp),
                color = AdventurePalette.ink,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        PatternStrip(
            sequence = listOf("leaf", "leaf", "star", "leaf", "leaf", "star"),
            repeatingUnit = emptyList(),
        )
        PatternConstructionBoard(
            tiles = listOf("leaf", "star", "leaf", "heart", "leaf", "star"),
            targetLength = 3,
            enabled = !solved,
            initialDraft = interactionDraft,
            onDraftChanged = {
                interactionDraft = it
                submittedAnswer = null
            },
            onComplete = { submittedAnswer = it },
            selectionKey = "page34-repeating-unit-qa",
        )
        when {
            solved -> Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AdventurePalette.softGreen,
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(
                    text = "درست است؛ دو برگ و سپس یک ستاره با همان ترتیب تکرار می‌شود.",
                    modifier = Modifier.padding(12.dp),
                    color = AdventurePalette.ink,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
            submittedAnswer != null -> Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AdventurePalette.softOrange,
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(
                    text = "هنوز همان بخش تکرارشونده ساخته نشده است؛ ترتیب قطعه‌ها را دوباره بررسی کن.",
                    modifier = Modifier.padding(12.dp),
                    color = AdventurePalette.ink,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
