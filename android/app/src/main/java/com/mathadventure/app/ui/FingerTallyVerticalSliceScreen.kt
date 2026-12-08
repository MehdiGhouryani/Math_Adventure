package com.mathadventure.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
