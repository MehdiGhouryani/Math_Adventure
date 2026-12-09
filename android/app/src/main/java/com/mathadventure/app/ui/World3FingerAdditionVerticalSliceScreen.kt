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
import com.mathadventure.app.ui.theme.AdventurePalette

private const val WORLD3_FINGER_ADDITION_STAGE_COUNT = 7

private data class FingerAdditionTask(
    val activityId: String,
    val firstCount: Int,
    val secondCount: Int,
    val expected: Int,
    val questionFa: String,
    val answerOptions: List<Int>,
    val hintOneFa: String,
    val hintTwoFa: String,
    val correctFeedbackFa: String,
    val incorrectFeedbackFa: String,
)

private val world3FingerAdditionTasks = listOf(
    FingerAdditionTask(
        activityId = "g1-world3-finger-addition-001-a1",
        firstCount = 2,
        secondCount = 1,
        expected = 3,
        questionFa = "دو دست چند انگشت را نشان می‌دهند؟ همه را با هم بشمار.",
        answerOptions = listOf(2, 3, 4),
        hintOneFa = "اول انگشت‌های دست اول را بشمار.",
        hintTwoFa = "حالا انگشت‌های دست دوم را هم بشمار؛ هر انگشت را فقط یک بار حساب کن.",
        correctFeedbackFa = "آفرین؛ دو مقدار را درست با هم ترکیب کردی.",
        incorrectFeedbackFa = "هر دو دست را دوباره ببین و انگشت‌ها را یکی‌یکی بشمار.",
    ),
    FingerAdditionTask(
        activityId = "g1-world3-finger-addition-001-a2",
        firstCount = 2,
        secondCount = 3,
        expected = 5,
        questionFa = "دو مقدار را با علامت + به هم وصل کن و حاصل را پیدا کن.",
        answerOptions = listOf(4, 5, 6),
        hintOneFa = "عدد دست اول و عدد دست دوم را جداگانه بخوان.",
        hintTwoFa = "علامت + یعنی دو مقدار را با هم ترکیب کن؛ حاصل را با انگشت‌ها بشمار.",
        correctFeedbackFa = "آفرین؛ دو مقدار را درست با هم ترکیب کردی.",
        incorrectFeedbackFa = "هر دو دست را دوباره ببین و انگشت‌ها را یکی‌یکی بشمار.",
    ),
    FingerAdditionTask(
        activityId = "g1-world3-finger-addition-001-a3",
        firstCount = 4,
        secondCount = 2,
        expected = 6,
        questionFa = "چهار انگشت و دو انگشت دیگر با هم چند می‌شوند؟",
        answerOptions = listOf(5, 6, 7),
        hintOneFa = "از چهار انگشت شروع کن.",
        hintTwoFa = "دو انگشت دیگر را هم اضافه کن و همه را با هم بشمار.",
        correctFeedbackFa = "آفرین؛ دو مقدار را درست با هم ترکیب کردی.",
        incorrectFeedbackFa = "هر دو دست را دوباره ببین و انگشت‌ها را یکی‌یکی بشمار.",
    ),
    FingerAdditionTask(
        activityId = "g1-world3-finger-addition-001-a4",
        firstCount = 5,
        secondCount = 3,
        expected = 8,
        questionFa = "یک دست کامل و سه انگشت دیگر چند انگشت می‌شوند؟",
        answerOptions = listOf(7, 8, 9),
        hintOneFa = "یک دست کامل پنج انگشت دارد.",
        hintTwoFa = "سه انگشت دیگر را به پنج انگشت اضافه کن و حاصل را انتخاب کن.",
        correctFeedbackFa = "آفرین؛ دو مقدار را درست با هم ترکیب کردی.",
        incorrectFeedbackFa = "هر دو دست را دوباره ببین و انگشت‌ها را یکی‌یکی بشمار.",
    ),
)

/** Page 86 QA preview. Reuses FingerAdditionBoard and stays outside Pilot/Room/Progress. */
@Composable
internal fun World3FingerAdditionVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }
    var selectedAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var totalHintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongAttempts by rememberSaveable { mutableIntStateOf(0) }
    var completedActivityIds by rememberSaveable { mutableStateOf("") }

    val completedIds = completedActivityIds.split('|').filter(String::isNotBlank).toSet()
    val currentTask = world3FingerAdditionTasks.getOrNull(stageIndex - 3)
    val currentTaskComplete = currentTask != null &&
        selectedAnswer == currentTask.expected &&
        currentTask.activityId in completedIds

    val stageTitle = when (stageIndex) {
        1 -> "داستان و زمینه‌سازی"
        2 -> "دست‌ورزی با انگشت‌های واقعی"
        3 -> "دیدن دو مقدار پیش از نمادها"
        4 -> "معرفی علامت‌های + و ="
        5 -> "تمرین هدایت‌شده"
        6 -> "انتقال با مقدارهای تازه"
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

    fun revealHint() {
        if (hintLevel < 2) {
            hintLevel += 1
            totalHintCount += 1
        }
    }

    LessonStageScaffold(
        lessonTitle = "جمع با انگشت‌ها",
        stageIndex = stageIndex,
        stageCount = WORLD3_FINGER_ADDITION_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD3_FINGER_ADDITION_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == WORLD3_FINGER_ADDITION_STAGE_COUNT) {
                onExit()
            } else {
                stageIndex += 1
                selectedAnswer = -1
                hintLevel = 0
            }
        },
    ) {
        when (stageIndex) {
            1 -> FingerAdditionStoryStage()
            2 -> FingerAdditionHandsOnStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            in 3..6 -> currentTask?.let { task ->
                FingerAdditionActivityStage(
                    task = task,
                    taskNumber = stageIndex - 2,
                    showEquation = stageIndex >= 4,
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
                    onRevealHint = ::revealHint,
                )
            }
            7 -> FingerAdditionEvidenceStage(
                completedIds = completedIds,
                wrongAttempts = wrongAttempts,
                hintCount = totalHintCount,
            )
        }
    }
}

@Composable
private fun FingerAdditionStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-world3-group-sets-001",
        modifier = Modifier.fillMaxWidth().height(166.dp),
        description = "راهنمای قطب‌نما کنار دو گروه برای کشف جمع",
    )
    MascotGuide(
        messageFa = "دو گروه داریم. ببین وقتی کنار هم قرار می‌گیرند چندتا می‌شوند.",
        descriptionFa = "راهنمای قطب‌نما کودک را برای دیدن دو مقدار آماده می‌کند",
    )
    Text(
        "اول هر گروه را جداگانه ببین. هنوز نیازی به نوشتن علامت جمع نداریم.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    FingerAdditionInfoCard("در این مرحله فقط داستان را می‌بینیم؛ هنوز پاسخ ریاضی ثبت نمی‌شود.")
}

@Composable
private fun FingerAdditionHandsOnStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "با دو دستت نشان بده",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "یک مقدار را با دست اول و مقدار دیگر را با دست دوم نشان بده. سپس همهٔ انگشت‌های بالا را با هم بشمار.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    FingerAdditionInfoCard("این تمرین بیرون از برنامه انجام می‌شود و Attempt یا Progress دیجیتال نمی‌سازد.")
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (acknowledged) "دست‌ورزی واقعی انجام شد" else "تمرین با انگشت‌های واقعی را انجام دادم")
    }
}

@Composable
private fun FingerAdditionActivityStage(
    task: FingerAdditionTask,
    taskNumber: Int,
    showEquation: Boolean,
    answer: Int,
    hintLevel: Int,
    onSelect: (Int) -> Unit,
    onRevealHint: () -> Unit,
) {
    Text(
        "تمرین ${taskNumber.toPersianDigits()} از ۴",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        style = MaterialTheme.typography.labelMedium,
        textAlign = TextAlign.Center,
    )
    FingerAdditionBoard(
        firstCount = task.firstCount,
        secondCount = task.secondCount,
        questionFa = task.questionFa,
        answerOptions = task.answerOptions,
        showEquation = showEquation,
        enabled = answer != task.expected,
        onSubmitNumber = onSelect,
    )
    when {
        answer == task.expected -> FeedbackNotice(task.correctFeedbackFa, success = true)
        answer >= 0 -> FeedbackNotice(task.incorrectFeedbackFa, success = false)
    }
    OutlinedButton(
        onClick = onRevealHint,
        enabled = answer != task.expected && hintLevel < 2,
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
        FingerAdditionInfoCard(if (hintLevel == 1) task.hintOneFa else task.hintTwoFa)
    }
    if (showEquation) {
        FingerAdditionInfoCard("علامت + می‌گوید دو مقدار را با هم ترکیب کن؛ علامت = رابطهٔ دو طرف را نشان می‌دهد.")
    }
}

@Composable
private fun FingerAdditionEvidenceStage(
    completedIds: Set<String>,
    wrongAttempts: Int,
    hintCount: Int,
) {
    Text(
        "چهار فعالیت این درس را با هم مرور کنیم.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "این خلاصه فقط پاسخ‌های همین اجرای آزمایشی را نشان می‌دهد؛ به معنی تسلط قطعی یا ذخیره‌شدن پیشرفت نیست.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
    )
    world3FingerAdditionTasks.forEachIndexed { index, task ->
        val complete = task.activityId in completedIds
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = if (complete) AdventurePalette.softGreen else AdventurePalette.softBlue,
            shape = RoundedCornerShape(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(11.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Text(if (complete) "✓" else "○", color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                Column(modifier = Modifier.weight(1f)) {
                    Text("تمرین ${(index + 1).toPersianDigits()}", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    Text(
                        when (index) {
                            0 -> "شمارش دو دست بدون نماد"
                            1 -> "معرفی + و = با ۲ و ۳"
                            2 -> "ترکیب ۴ و ۲"
                            else -> "انتقال به ۵ و ۳"
                        },
                        color = AdventurePalette.ink,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
    FingerAdditionInfoCard(
        "تکمیل‌شده: ${completedIds.intersect(world3FingerAdditionTasks.map { it.activityId }.toSet()).size.toPersianDigits()} از ۴ · پاسخ‌های نیازمند بازنگری: ${wrongAttempts.toPersianDigits()} · راهنمایی‌ها: ${hintCount.toPersianDigits()}",
    )
    FingerAdditionInfoCard(
        "این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.",
    )
}

@Composable
private fun FingerAdditionInfoCard(text: String) {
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
