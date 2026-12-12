package com.mathadventure.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.ui.theme.AdventurePalette

private const val WORLD3_MAGIC_GRID_STAGE_COUNT = 7

private data class MagicGridTask(
    val activityId: String,
    val cells: List<Int>,
    val targetCellIndex: Int,
    val expected: Int,
    val questionFa: String,
    val hintOneFa: String,
    val hintTwoFa: String,
)

private val world3MagicGridTasks = listOf(
    MagicGridTask(
        activityId = "g1-world3-magic-grid-001-a1",
        cells = listOf(1, 0, 3, 4, 5, 6, 7, 0, 9, 4, 5, 6, 7, 8, 9, 1, 2, 3, 7, 8, 9, 1, 2, 3, 4, 5, 6, 2, 3, 4, 5, 6, 7, 8, 9, 1, 5, 6, 7, 8, 9, 1, 2, 3, 4, 8, 9, 1, 2, 3, 4, 5, 6, 7, 3, 0, 5, 6, 7, 8, 9, 1, 2, 6, 7, 8, 9, 1, 2, 3, 4, 5, 9, 1, 2, 3, 4, 5, 6, 7, 0),
        targetCellIndex = 1,
        expected = 2,
        questionFa = "در مربع پررنگِ بالا و چپ، عدد جاافتاده را پیدا کن.",
        hintOneFa = "اول ردیف یا ستونی را پیدا کن که فقط یک خانهٔ خالی دارد.",
        hintTwoFa = "اگر ردیف و ستون کافی نبودند، مربع پررنگ ۳×۳ را بررسی کن.",
    ),
    MagicGridTask(
        activityId = "g1-world3-magic-grid-001-a2",
        cells = listOf(1, 2, 3, 4, 5, 6, 7, 0, 9, 4, 5, 6, 7, 8, 9, 1, 2, 3, 7, 8, 9, 1, 2, 3, 4, 5, 6, 2, 3, 4, 5, 6, 7, 8, 9, 1, 5, 6, 7, 8, 9, 1, 2, 3, 4, 8, 9, 1, 2, 3, 4, 5, 6, 7, 3, 0, 5, 6, 7, 8, 9, 1, 2, 6, 7, 8, 9, 1, 2, 3, 4, 5, 9, 1, 2, 3, 4, 5, 6, 7, 0),
        targetCellIndex = 7,
        expected = 8,
        questionFa = "حالا خانهٔ خالی ردیف بالا را با کمک همان ردیف کامل کن.",
        hintOneFa = "اول ردیف یا ستونی را پیدا کن که فقط یک خانهٔ خالی دارد.",
        hintTwoFa = "اگر ردیف و ستون کافی نبودند، مربع پررنگ ۳×۳ را بررسی کن.",
    ),
    MagicGridTask(
        activityId = "g1-world3-magic-grid-001-a3",
        cells = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 4, 5, 6, 7, 8, 9, 1, 2, 3, 7, 8, 9, 1, 2, 3, 4, 5, 6, 2, 3, 4, 5, 6, 7, 8, 9, 1, 5, 6, 7, 8, 9, 1, 2, 3, 4, 8, 9, 1, 2, 3, 4, 5, 6, 7, 3, 0, 5, 6, 7, 8, 9, 1, 2, 6, 7, 8, 9, 1, 2, 3, 4, 5, 9, 1, 2, 3, 4, 5, 6, 7, 0),
        targetCellIndex = 55,
        expected = 4,
        questionFa = "در ستون دوم از چپ چه عددی کم است؟",
        hintOneFa = "اول ردیف یا ستونی را پیدا کن که فقط یک خانهٔ خالی دارد.",
        hintTwoFa = "اگر ردیف و ستون کافی نبودند، مربع پررنگ ۳×۳ را بررسی کن.",
    ),
    MagicGridTask(
        activityId = "g1-world3-magic-grid-001-a4",
        cells = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 4, 5, 6, 7, 8, 9, 1, 2, 3, 7, 8, 9, 1, 2, 3, 4, 5, 6, 2, 3, 4, 5, 6, 7, 8, 9, 1, 5, 6, 7, 8, 9, 1, 2, 3, 4, 8, 9, 1, 2, 3, 4, 5, 6, 7, 3, 4, 5, 6, 7, 8, 9, 1, 2, 6, 7, 8, 9, 1, 2, 3, 4, 5, 9, 1, 2, 3, 4, 5, 6, 7, 0),
        targetCellIndex = 80,
        expected = 8,
        questionFa = "خانهٔ خالی پایینِ سمت راست را با کمک ردیف، ستون و مربع پیدا کن.",
        hintOneFa = "اول ردیف یا ستونی را پیدا کن که فقط یک خانهٔ خالی دارد.",
        hintTwoFa = "اگر ردیف و ستون کافی نبودند، مربع پررنگ ۳×۳ را بررسی کن.",
    )
)

/** Page 89 multi-blank magic-grid QA. Reuses NumberGridCompleteBoard and typed evaluation. */
@Composable
internal fun World3MagicGridVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }
    var selectedAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var totalHintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongAttempts by rememberSaveable { mutableIntStateOf(0) }
    var completedActivityIds by rememberSaveable { mutableStateOf("") }

    val completedIds = completedActivityIds.split('|').filter(String::isNotBlank).toSet()
    val currentTask = world3MagicGridTasks.getOrNull(stageIndex - 3)
    val currentTaskComplete = currentTask != null &&
        selectedAnswer == currentTask.expected &&
        currentTask.activityId in completedIds

    val stageTitle = when (stageIndex) {
        1 -> "داستان و زمینه‌سازی"
        2 -> "دست‌ورزی با کارت‌های عدد"
        3 -> "بازنمایی دیداری"
        4 -> "خواندن قانون ردیف و ستون"
        5 -> "بررسی مربع ۳×۳"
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
        lessonTitle = "جدول جادویی ۹×۹",
        stageIndex = stageIndex,
        stageCount = WORLD3_MAGIC_GRID_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD3_MAGIC_GRID_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == WORLD3_MAGIC_GRID_STAGE_COUNT) {
                onExit()
            } else {
                stageIndex += 1
                selectedAnswer = -1
                hintLevel = 0
            }
        },
    ) {
        when (stageIndex) {
            1 -> MagicGridStoryStage()
            2 -> MagicGridHandsOnStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            in 3..6 -> currentTask?.let { task ->
                MagicGridActivityStage(
                    task = task,
                    taskNumber = stageIndex - 2,
                    visualFirst = stageIndex == 3,
                    answer = selectedAnswer,
                    hintLevel = hintLevel,
                    onSelect = { value ->
                        selectedAnswer = value
                        if (value == task.expected) {
                            completeActivity(task.activityId)
                        } else {
                            wrongAttempts += 1
                        }
                    },
                    onRevealHint = ::requestHint,
                )
            }
            7 -> MagicGridEvidenceStage(
                completedIds = completedIds,
                wrongAttempts = wrongAttempts,
                hintCount = totalHintCount,
            )
        }
    }
}

@Composable
private fun MagicGridStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-world3-number-grid-nine-001",
        modifier = Modifier.fillMaxWidth().height(166.dp),
        description = "جدول ۹ در ۹ با ردیف‌ها، ستون‌ها و مربع‌های کوچک سه در سه",
    )
    MascotGuide(
        messageFa = "در هر ردیف، ستون و مربع کوچک، عددهای یک تا نه تکرار نمی‌شوند.",
        descriptionFa = "راهنمای قطب‌نما قانون جدول جادویی را معرفی می‌کند",
    )
    Text(
        "گاهی چند خانه خالی‌اند. از بخشی شروع کن که فقط یک جای خالی دارد؛ بعد قانون سه بخش را با هم بررسی کن.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    MagicGridInfoCard("این جدول با جدول جمع و ده‌خانه‌ای فرق دارد؛ اینجا قانون تکرارنشدن عددها مهم است.")
}

@Composable
private fun MagicGridHandsOnStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "با کارت‌های عدد و برگه تمرین کن",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "کارت‌های عدد ۱ تا ۹ را در یک مربع ۳×۳ بچین. سپس روی برگهٔ ۹×۹، ردیف، ستون و مربع کوچک یک خانهٔ خالی را جداگانه بررسی کن.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    MagicGridInfoCard("این دست‌ورزی بیرون از برنامه است و Attempt یا Progress دیجیتال نمی‌سازد.")
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (acknowledged) "دست‌ورزی واقعی انجام شد" else "تمرین کارت‌های عددی و برگهٔ ۹×۹ را انجام دادم")
    }
}

@Composable
private fun MagicGridActivityStage(
    task: MagicGridTask,
    taskNumber: Int,
    visualFirst: Boolean,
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
    if (!visualFirst) {
        MagicGridInfoCard(
            "قانون: عددهای ۱ تا ۹ در هر ردیف، هر ستون و هر مربع ۳×۳ فقط یک بار می‌آیند.",
        )
    }
    ActivityPromptStateScope(task.activityId) {
        ActivityPromptRenderer(
            prompt = ActivityPrompt.NumberGridComplete(
                cells = task.cells,
                targetCellIndex = task.targetCellIndex,
                questionFa = task.questionFa,
                answerOptions = (1..9).toList(),
                visualMode = "magic_grid_3x3",
            ),
            currentTappedIds = emptyList(),
            isCurrentCorrect = answer == task.expected,
            onTapObject = {},
            onSubmitNumber = onSelect,
            onSubmitChoice = {},
            onResetCount = {},
            onUndoCount = {},
            interactionDraft = null,
            onInteractionDraftChanged = {},
            visualFirst = visualFirst,
        )
    }
    when {
        answer == task.expected -> FeedbackNotice(
            "درست است؛ پاسخ با ردیف، ستون و مربع ۳×۳ سازگار است.",
            success = true,
        )
        answer in 1..9 -> FeedbackNotice(
            "این عدد با همهٔ قاعده‌ها سازگار نیست؛ ردیف، ستون و مربع را دوباره بررسی کن.",
            success = false,
        )
    }
    OutlinedButton(
        onClick = onRevealHint,
        enabled = answer != task.expected && hintLevel < 2,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (hintLevel == 0) "راهنمایی می‌خواهم" else if (hintLevel == 1) "راهنمایی بیشتر" else "همهٔ راهنماها نمایش داده شد")
    }
    if (hintLevel > 0) {
        MagicGridInfoCard(if (hintLevel == 1) task.hintOneFa else task.hintTwoFa)
    }
}

@Composable
private fun MagicGridEvidenceStage(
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
    world3MagicGridTasks.forEachIndexed { index, task ->
        val complete = task.activityId in completedIds
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = if (complete) AdventurePalette.softGreen else AdventurePalette.cream,
            shape = RoundedCornerShape(13.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(11.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(if (complete) "✓" else "○", color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                Column(modifier = Modifier.weight(1f)) {
                    Text("جدول ${(index + 1).toPersianDigits()}", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    Text(
                        when (index) {
                            0 -> "شروع از مربع ۳×۳ با چهار خانهٔ خالی"
                            1 -> "تکمیل خانهٔ خالی ردیف بالا"
                            2 -> "بررسی خانهٔ خالی ستون دوم"
                            else -> "انتقال به خانهٔ پایین سمت راست"
                        },
                        color = AdventurePalette.ink,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
    MagicGridInfoCard(
        "جدول‌های کامل‌شده: ${completedIds.intersect(world3MagicGridTasks.map { it.activityId }.toSet()).size.toPersianDigits()} از ۴ · پاسخ‌های نیازمند بازنگری: ${wrongAttempts.toPersianDigits()} · راهنمایی‌ها: ${hintCount.toPersianDigits()}",
    )
    MagicGridInfoCard(
        "این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.",
    )
}

@Composable
private fun MagicGridInfoCard(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.softBlue,
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(
            text,
            modifier = Modifier.padding(12.dp),
            color = AdventurePalette.ink,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
    }
}
