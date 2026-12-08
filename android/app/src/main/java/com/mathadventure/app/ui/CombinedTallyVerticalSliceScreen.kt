package com.mathadventure.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.core.learning.DataCategory
import com.mathadventure.app.ui.theme.AdventurePalette

/**
 * Isolated QA preview for page 30: two visible groups, one shared tally for their combined count.
 * It uses the existing DataGridBoard but does not create ActivityAttempt, Skill Evidence or Room data.
 */
@Composable
internal fun CombinedTallyVerticalSliceScreen(onExit: () -> Unit) {
    var interactionDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var submittedCount by rememberSaveable { mutableIntStateOf(-1) }

    LessonStageScaffold(
        lessonTitle = "دو گروه و یک چوب‌خط",
        stageIndex = 1,
        stageCount = 1,
        stageTitle = "پیش‌نمایش تعاملی صفحهٔ ۳۰",
        continueLabel = "بازگشت به مسیر QA",
        canContinue = true,
        onExit = onExit,
        onContinue = onExit,
    ) {
        Text(
            text = "شکل‌های سمت چپ و راست را بشمار. برای تعداد هر دو گروه با هم، فقط یک چوب‌خط بساز.",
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
                text = "پیش‌نمایش QA از Candidate تألیفی ۲ و ۳ تایی است. جایگاه در توالی ADD-001 هنوز به بازبینی آموزگار نیاز دارد.",
                modifier = Modifier.padding(12.dp),
                color = AdventurePalette.ink,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        DataGridBoard(
            categories = listOf(
                DataCategory("left_group", "سمت چپ", 2),
                DataCategory("right_group", "سمت راست", 3),
            ),
            visualMode = "combined_tally",
            targetCategoryId = "combined",
            enabled = submittedCount < 0,
            initialDraft = interactionDraft,
            onDraftChanged = {
                interactionDraft = it
                submittedCount = -1
            },
            onSubmitCount = { submittedCount = it },
            showPromptText = false,
        )
        if (submittedCount == 5) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AdventurePalette.softGreen,
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(
                    text = "درست است؛ یک چوب‌خط برای مجموع دو گروه ساختی.",
                    modifier = Modifier.padding(12.dp),
                    color = AdventurePalette.ink,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
