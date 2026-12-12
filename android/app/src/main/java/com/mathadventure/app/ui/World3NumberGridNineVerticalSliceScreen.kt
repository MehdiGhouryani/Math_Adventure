package com.mathadventure.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.ui.theme.AdventurePalette

private const val WORLD3_NUMBER_GRID_STAGE_COUNT = 7
private val world3NumberGridActivityIds = listOf(
    "g1-world3-number-grid-nine-001-a1",
    "g1-world3-number-grid-nine-001-a2",
    "g1-world3-number-grid-nine-001-a3",
    "g1-world3-number-grid-nine-001-a4",
)

private data class NumberGridTask(
    val activityId: String,
    val cells: List<Int>,
    val targetCellIndex: Int,
    val expectedNumber: Int,
    val questionFa: String,
    val hintOneFa: String,
    val hintTwoFa: String,
)

private val world3NumberGridTasks = listOf(
    NumberGridTask(
        activityId = "g1-world3-number-grid-nine-001-a1",
        cells = listOf(0, 2, 3, 4, 5, 6, 7, 8, 9, 4, 5, 0, 7, 8, 9, 1, 2, 3, 7, 8, 9, 1, 0, 3, 4, 5, 6, 2, 3, 4, 5, 6, 7, 0, 9, 1, 5, 6, 7, 8, 9, 1, 2, 3, 0, 8, 0, 1, 2, 3, 4, 5, 6, 7, 3, 4, 5, 0, 7, 8, 9, 1, 2, 6, 7, 8, 9, 1, 0, 3, 4, 5, 9, 1, 2, 3, 4, 5, 6, 0, 8),
        targetCellIndex = 0,
        expectedNumber = 1,
        questionFa = "عدد جاافتادهٔ خانهٔ مشخص‌شده چیست؟",
        hintOneFa = "عددهای ۱ تا ۹ را در همان ردیف وارسی کن؛ هرکدام فقط یک بار می‌آید.",
        hintTwoFa = "جواب ردیف را با همان ستون و مربع ۳×۳ هم کنترل کن.",
    ),
    NumberGridTask(
        activityId = "g1-world3-number-grid-nine-001-a2",
        cells = listOf(2, 0, 4, 5, 6, 7, 8, 9, 1, 5, 6, 7, 0, 9, 1, 2, 3, 4, 8, 9, 1, 2, 3, 0, 5, 6, 7, 3, 4, 5, 6, 7, 8, 9, 0, 2, 0, 7, 8, 9, 1, 2, 3, 4, 5, 9, 1, 0, 3, 4, 5, 6, 7, 8, 4, 5, 6, 7, 0, 9, 1, 2, 3, 7, 8, 9, 1, 2, 3, 0, 5, 6, 1, 2, 3, 4, 5, 6, 7, 8, 0),
        targetCellIndex = 23,
        expectedNumber = 4,
        questionFa = "عدد جاافتادهٔ خانهٔ مشخص‌شده چیست؟",
        hintOneFa = "عددهای ۱ تا ۹ را در همان ردیف وارسی کن؛ هرکدام فقط یک بار می‌آید.",
        hintTwoFa = "جواب ردیف را با همان ستون و مربع ۳×۳ هم کنترل کن.",
    ),
    NumberGridTask(
        activityId = "g1-world3-number-grid-nine-001-a3",
        cells = listOf(3, 4, 0, 6, 7, 8, 9, 1, 2, 6, 7, 8, 9, 0, 2, 3, 4, 5, 9, 1, 2, 3, 4, 5, 0, 7, 8, 4, 5, 6, 7, 8, 9, 1, 2, 0, 7, 0, 9, 1, 2, 3, 4, 5, 6, 1, 2, 3, 0, 5, 6, 7, 8, 9, 5, 6, 7, 8, 9, 0, 2, 3, 4, 8, 9, 1, 2, 3, 4, 5, 0, 7, 0, 3, 4, 5, 6, 7, 8, 9, 1),
        targetCellIndex = 48,
        expectedNumber = 4,
        questionFa = "عدد جاافتادهٔ خانهٔ مشخص‌شده چیست؟",
        hintOneFa = "عددهای ۱ تا ۹ را در همان ردیف وارسی کن؛ هرکدام فقط یک بار می‌آید.",
        hintTwoFa = "جواب ردیف را با همان ستون و مربع ۳×۳ هم کنترل کن.",
    ),
    NumberGridTask(
        activityId = "g1-world3-number-grid-nine-001-a4",
        cells = listOf(4, 5, 6, 0, 8, 9, 1, 2, 3, 7, 8, 9, 1, 2, 0, 4, 5, 6, 1, 2, 3, 4, 5, 6, 7, 0, 9, 0, 6, 7, 8, 9, 1, 2, 3, 4, 8, 9, 0, 2, 3, 4, 5, 6, 7, 2, 3, 4, 5, 0, 7, 8, 9, 1, 6, 7, 8, 9, 1, 2, 0, 4, 5, 9, 1, 2, 3, 4, 5, 6, 7, 0, 3, 0, 5, 6, 7, 8, 9, 1, 2),
        targetCellIndex = 73,
        expectedNumber = 4,
        questionFa = "عدد جاافتادهٔ خانهٔ مشخص‌شده چیست؟",
        hintOneFa = "عددهای ۱ تا ۹ را در همان ردیف وارسی کن؛ هرکدام فقط یک بار می‌آید.",
        hintTwoFa = "جواب ردیف را با همان ستون و مربع ۳×۳ هم کنترل کن.",
    )
)

/**
 * Page 83 number-grid QA preview. Four authored 9x9 puzzles use the native NumberGridComplete board.
 * No Room, Pilot Progress or active Pilot Pack integration is added.
 */
@Composable
internal fun World3NumberGridNineVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }
    var selectedAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var totalHintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongAttempts by rememberSaveable { mutableIntStateOf(0) }
    var completedActivityIds by rememberSaveable { mutableStateOf("") }

    val completedIds = completedActivityIds.split('|').filter(String::isNotBlank).toSet()
    val currentTask = world3NumberGridTasks.getOrNull(stageIndex - 3)
    val currentTaskComplete = currentTask != null &&
        selectedAnswer == currentTask.expectedNumber &&
        currentTask.activityId in completedIds

    val stageTitle = when (stageIndex) {
        1 -> "داستان و زمینه‌سازی"
        2 -> "دست‌ورزی با کارت‌های عدد"
        3 -> "بازنمایی دیداری"
        4 -> "خواندن و بیان قاعده"
        5 -> "تمرین هدایت‌شده"
        6 -> "انتقال به جدول تازه"
        else -> "مرور شواهد یادگیری"
    }
    val canContinue = when (stageIndex) {
        1 -> true
        2 -> handsOnAcknowledged
        in 3..6 -> currentTaskComplete
        7 -> true
        else -> false
    }

    fun completeActivity(activityId: String) {
        completedActivityIds = (completedIds + activityId).sorted().joinToString("|")
    }

    fun requestHint() {
        if (hintLevel < 2) {
            hintLevel += 1
            totalHintCount += 1
        }
    }

    LessonStageScaffold(
        lessonTitle = "جدول عددی ۹×۹",
        stageIndex = stageIndex,
        stageCount = WORLD3_NUMBER_GRID_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD3_NUMBER_GRID_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == WORLD3_NUMBER_GRID_STAGE_COUNT) {
                onExit()
            } else {
                stageIndex += 1
                selectedAnswer = -1
                hintLevel = 0
            }
        },
    ) {
        when (stageIndex) {
            1 -> NumberGridStoryStage()
            2 -> NumberGridHandsOnStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            in 3..6 -> currentTask?.let { task ->
                NumberGridActivityStage(
                    task = task,
                    taskNumber = stageIndex - 2,
                    answer = selectedAnswer,
                    hintLevel = hintLevel,
                    onSelect = { value ->
                        selectedAnswer = value
                        if (value == task.expectedNumber) {
                            completeActivity(task.activityId)
                        } else {
                            wrongAttempts += 1
                        }
                    },
                    onRevealHint = ::requestHint,
                )
            }
            7 -> NumberGridEvidenceStage(
                completedIds = completedIds,
                wrongAttempts = wrongAttempts,
                hintCount = totalHintCount,
            )
        }
    }
}

@Composable
private fun NumberGridStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-world3-page103-magic-grid-001",
        modifier = Modifier.fillMaxWidth().height(176.dp),
        description = "شبکهٔ عددی برای یافتن خانهٔ خالی",
    )
    MascotGuide(
        messageFa = "در یک جدول عددی، هر عدد جای خودش را دارد. بیا خانهٔ خالی را با فکر و بررسی پیدا کنیم.",
        descriptionFa = "راهنمای قطب‌نما کودک را برای بررسی ردیف و ستون در جدول عددی دعوت می‌کند",
    )
    Text(
        "در این جدول، عددهای ۱ تا ۹ را بررسی می‌کنیم. عجله لازم نیست؛ از ردیف و ستون کمک بگیر.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    NumberGridInfoCard(
        text = "یک پاسخ باید با ردیف خودش، ستون خودش و مربع ۳×۳ سازگار باشد.",
    )
}

@Composable
private fun NumberGridHandsOnStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "با کارت‌های عددی یک جدول کوچک بساز.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "کارت‌های ۱ تا ۹ را بیرون از برنامه آماده کن. در هر ردیف و ستون، هر عدد فقط یک‌بار بیاید. بعد خانهٔ خالی را با بررسی کارت‌ها پیدا کن.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        repeat(3) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                repeat(3) { column ->
                    val value = row * 3 + column + 1
                    Surface(
                        modifier = Modifier.size(58.dp),
                        color = AdventurePalette.softBlue,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            value.toPersianDigits(),
                            modifier = Modifier.padding(12.dp),
                            color = AdventurePalette.tealDark,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
    NumberGridInfoCard(
        text = "این تجربه با کارت‌های واقعی انجام می‌شود؛ تأیید کودک فقط برای عبور از مرحله است و پاسخ یا Attempt دیجیتال ثبت نمی‌کند.",
    )
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
    ) {
        Text(if (acknowledged) "دست‌ورزی واقعی انجام شد" else "تمرین با کارت‌های عددی را انجام دادم")
    }
}

@Composable
private fun NumberGridActivityStage(
    task: NumberGridTask,
    taskNumber: Int,
    answer: Int,
    hintLevel: Int,
    onSelect: (Int) -> Unit,
    onRevealHint: () -> Unit,
) {
    Text(
        "جدول ${taskNumber.toPersianDigits()} از ۴",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        style = MaterialTheme.typography.labelMedium,
        textAlign = TextAlign.Center,
    )
    ActivityPromptStateScope(task.activityId) {
        ActivityPromptRenderer(
            prompt = ActivityPrompt.NumberGridComplete(
                cells = task.cells,
                targetCellIndex = task.targetCellIndex,
                questionFa = task.questionFa,
                answerOptions = (1..9).toList(),
                visualMode = "sudoku_3x3",
            ),
            currentTappedIds = emptyList(),
            isCurrentCorrect = answer == task.expectedNumber,
            onTapObject = {},
            onSubmitNumber = onSelect,
            onSubmitChoice = {},
            onResetCount = {},
            onUndoCount = {},
            interactionDraft = null,
            onInteractionDraftChanged = {},
            visualFirst = true,
        )
    }
    when {
        answer == task.expectedNumber -> FeedbackNotice(
            "درست است؛ پاسخ با ردیف، ستون و مربع ۳×۳ سازگار است.",
            success = true,
        )
        answer in 1..9 -> FeedbackNotice(
            "این عدد با همهٔ قاعده‌ها سازگار نیست؛ ردیف، ستون و مربع را دوباره بررسی کن.",
            success = false,
        )
    }
    NumberGridHintPanel(
        hintLevel = hintLevel,
        firstHintFa = task.hintOneFa,
        secondHintFa = task.hintTwoFa,
        canReveal = answer != task.expectedNumber,
        onReveal = onRevealHint,
    )
}

@Composable
private fun NumberGridEvidenceStage(
    completedIds: Set<String>,
    wrongAttempts: Int,
    hintCount: Int,
) {
    Text(
        "چهار جدول این درس را با هم مرور کنیم.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "این خلاصه فقط پاسخ‌های همین پیش‌نمایش را نشان می‌دهد؛ به معنی تسلط قطعی یا ذخیره‌شدن پیشرفت نیست.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
    )
    world3NumberGridActivityIds.forEachIndexed { index, id ->
        val complete = id in completedIds
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = if (complete) AdventurePalette.softGreen else AdventurePalette.cream,
            shape = RoundedCornerShape(13.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(if (complete) "✓" else "○", color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                Column(modifier = Modifier.weight(1f)) {
                    Text("جدول ${(index + 1).toPersianDigits()}", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    Text("یافتن عدد خانهٔ خالی با ردیف، ستون و مربع ۳×۳", color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
    NumberGridInfoCard(
        text = "جدول‌های کامل‌شده: ${completedIds.intersect(world3NumberGridActivityIds.toSet()).size.toPersianDigits()} از ۴ · پاسخ‌های نیازمند بازنگری: ${wrongAttempts.toPersianDigits()} · راهنمایی‌های درخواستی: ${hintCount.toPersianDigits()}",
    )
    NumberGridInfoCard(
        text = "این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.",
    )
}

@Composable
private fun NumberGridHintPanel(
    hintLevel: Int,
    firstHintFa: String,
    secondHintFa: String,
    canReveal: Boolean,
    onReveal: () -> Unit,
) {
    OutlinedButton(
        onClick = onReveal,
        enabled = canReveal && hintLevel < 2,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(
            when (hintLevel) {
                0 -> "راهنمایی می‌خواهم"
                1 -> "راهنمایی بیشتر"
                else -> "همهٔ راهنماها نمایش داده شد"
            },
        )
    }
    if (hintLevel > 0) {
        NumberGridInfoCard(text = if (hintLevel == 1) firstHintFa else secondHintFa)
    }
}

@Composable
private fun NumberGridInfoCard(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.softBlue,
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(12.dp),
            color = AdventurePalette.ink,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
    }
}
