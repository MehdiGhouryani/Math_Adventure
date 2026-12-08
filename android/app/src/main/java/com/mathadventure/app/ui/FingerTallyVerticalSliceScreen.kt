package com.mathadventure.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import com.mathadventure.app.ui.theme.AdventurePalette

/** Isolated QA route for the visually reviewed Section 5 page 33 interaction. */
@Composable
internal fun FingerTallyVerticalSliceScreen(onExit: () -> Unit) {
    LessonStageScaffold(
        lessonTitle = "انگشت‌ها و چوب‌خط",
        stageIndex = 1,
        stageCount = 1,
        stageTitle = "پیش‌نمایش تعاملی صفحهٔ ۳۳",
        continueLabel = "بازگشت به مسیر QA",
        canContinue = true,
        onExit = onExit,
        onContinue = onExit,
    ) {
        Text(
            text = "در این نمونهٔ تألیفی، سه شکل کوچک دیده می‌شود. به تعداد شکل‌ها، هر انگشت دلخواه را ببند و بعد تعداد انگشت‌های باز را با چوب‌خط نشان بده.",
            style = MaterialTheme.typography.bodyMedium,
            color = AdventurePalette.ink,
            textAlign = TextAlign.Start,
        )
        Page33ShapePrompt()
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.softOrange,
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = "پیش‌نمایش فنی و ذخیره‌نشده است. جایگاه آموزشی و Skill Evidence این تمرین هنوز به تصمیم متخصص و بازبینی آموزگار نیاز دارد.",
                modifier = Modifier.padding(12.dp),
                color = AdventurePalette.ink,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        FingerTallyRemainingBoard(
            targetClosedCount = 3,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}


/** Three countable, accessible shapes for the authored page-33 QA scenario. */
@Composable
internal fun Page33ShapePrompt() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "سه شکل را بشمار:",
            style = MaterialTheme.typography.titleSmall,
            color = AdventurePalette.tealDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf("circle", "triangle", "square").forEach { shapeId ->
                Surface(
                    modifier = Modifier.weight(1f).heightIn(min = 76.dp),
                    color = AdventurePalette.cream,
                    shape = MaterialTheme.shapes.medium,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
                ) {
                    Box(
                        modifier = Modifier.padding(10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        ShapeGlyph(shapeId, Modifier.size(48.dp))
                    }
                }
            }
        }
    }
}
