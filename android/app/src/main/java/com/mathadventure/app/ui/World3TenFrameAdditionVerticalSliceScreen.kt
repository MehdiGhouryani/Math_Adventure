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

private const val WORLD3_TEN_FRAME_STAGE_COUNT = 7

private data class TenFrameAdditionTask(
    val activityId: String,
    val firstCount: Int,
    val secondCount: Int,
    val expected: Int,
    val visualMode: String,
    val questionFa: String,
    val answerOptions: List<Int>,
    val hintOneFa: String,
    val hintTwoFa: String,
)

private val world3TenFrameAdditionTasks = listOf(
    TenFrameAdditionTask(
        activityId = "g1-world3-ten-frame-addition-001-a1",
        firstCount = 1,
        secondCount = 7,
        expected = 8,
        visualMode = "ten_frame_model",
        questionFa = "خانه‌های آبی و سبز روی هم چندتا می‌شوند؟",
        answerOptions = listOf(7, 8, 9),
        hintOneFa = "اول تعداد خانه‌های آبی را جدا ببین.",
        hintTwoFa = "سبزها درست بعد از آبی‌ها می‌آیند؛ همهٔ خانه‌های رنگی را بشمار.",
    ),
    TenFrameAdditionTask(
        activityId = "g1-world3-ten-frame-addition-001-a2",
        firstCount = 2,
        secondCount = 3,
        expected = 5,
        visualMode = "ten_frame_equation",
        questionFa = "دو رنگ را در جدول نشان بده و عبارت جمع را بخوان.",
        answerOptions = listOf(4, 5, 6),
        hintOneFa = "دو خانهٔ آبی را از ابتدای جدول پر کن.",
        hintTwoFa = "سه خانهٔ سبز را بعد از آبی‌ها پر کن؛ حاصل تعداد همهٔ خانه‌هاست.",
    ),
    TenFrameAdditionTask(
        activityId = "g1-world3-ten-frame-addition-001-a3",
        firstCount = 5,
        secondCount = 5,
        expected = 10,
        visualMode = "ten_frame_equation",
        questionFa = "وقتی هر دو قاب پنج‌خانه‌ای پر شوند، چند خانه رنگی داریم؟",
        answerOptions = listOf(9, 10, 11),
        hintOneFa = "قاب اول پنج خانه دارد.",
        hintTwoFa = "وقتی قاب دوم هم پر شد، همهٔ خانه‌های جدول را بشمار.",
    ),
    TenFrameAdditionTask(
        activityId = "g1-world3-ten-frame-addition-001-a4",
        firstCount = 4,
        secondCount = 2,
        expected = 6,
        visualMode = "ten_frame_equation",
        questionFa = "چهار خانهٔ آبی و دو خانهٔ سبز روی هم چند خانه می‌شوند؟",
        answerOptions = listOf(5, 6, 7),
        hintOneFa = "چهار خانهٔ اول آبی هستند.",
        hintTwoFa = "دو خانهٔ بعدی سبز می‌شوند؛ همهٔ خانه‌های پر را با هم بشمار.",
    ),
)

/** Page 88 QA preview. Reuses TenFrameAdditionBoard; numeral writing remains physical. */
@Composable
internal fun World3TenFrameAdditionVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }
    var numeralWritingAcknowledged by rememberSaveable { mutableStateOf(false) }
    var selectedAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var totalHintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongAttempts by rememberSaveable { mutableIntStateOf(0) }
    var completedActivityIds by rememberSaveable { mutableStateOf("") }

    val completedIds = completedActivityIds.split('|').filter(String::isNotBlank).toSet()
    val currentTask = world3TenFrameAdditionTasks.getOrNull(stageIndex - 3)
    val currentTaskComplete = currentTask != null &&
        selectedAnswer == currentTask.expected &&
        currentTask.activityId in completedIds

    val stageTitle = when (stageIndex) {
        1 -> "داستان و زمینه‌سازی"
        2 -> "ده خانه و نوشتن ۱۰ با مداد"
        3 -> "دو قاب پنج‌خانه‌ای"
        4 -> "عبارت جمع با دو رنگ"
        5 -> "دیدن ده خانهٔ کامل"
        6 -> "انتقال و نوشتن ۱۰"
        else -> "مرور شواهد یادگیری"
    }
    val canContinue = when (stageIndex) {
        1 -> true
        2 -> handsOnAcknowledged
        in 3..5 -> currentTaskComplete
        6 -> currentTaskComplete && numeralWritingAcknowledged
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
        lessonTitle = "جمع با جدول ده‌خانه‌ای",
        stageIndex = stageIndex,
        stageCount = WORLD3_TEN_FRAME_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD3_TEN_FRAME_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == WORLD3_TEN_FRAME_STAGE_COUNT) {
                onExit()
            } else {
                stageIndex += 1
                selectedAnswer = -1
                hintLevel = 0
            }
        },
    ) {
        when (stageIndex) {
            1 -> TenFrameStoryStage()
            2 -> TenFrameHandsOnStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            in 3..6 -> currentTask?.let { task ->
                TenFrameActivityStage(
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
                if (stageIndex == 6) {
                    TenFrameNumeralTransferStage(
                        acknowledged = numeralWritingAcknowledged,
                        onAcknowledge = { numeralWritingAcknowledged = true },
                    )
                }
            }
            7 -> TenFrameEvidenceStage(
                completedIds = completedIds,
                handsOnAcknowledged = handsOnAcknowledged,
                numeralWritingAcknowledged = numeralWritingAcknowledged,
                wrongAttempts = wrongAttempts,
                hintCount = totalHintCount,
            )
        }
    }
}

@Composable
private fun TenFrameStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-world3-number-nine-001",
        modifier = Modifier.fillMaxWidth().height(166.dp),
        description = "راهنمای قطب‌نما کنار دو قاب پنج‌خانه‌ای برای شمارش ده خانه",
    )
    MascotGuide(
        messageFa = "دو قاب داریم؛ هر کدام پنج خانه. با دو رنگ آن‌ها را پشت سر هم پر می‌کنیم.",
        descriptionFa = "راهنمای قطب‌نما روش پر کردن دو قاب پنج‌خانه‌ای را معرفی می‌کند",
    )
    Text(
        "اول هر گروه را جدا ببین. خانه‌ها را از چپ و بدون فاصله پر می‌کنیم تا تعداد کل را پیدا کنیم.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    TenFrameInfoCard("هنوز نماد جمع یا مفهوم ده‌تایی و یکی را وارد نمی‌کنیم؛ فقط تعداد خانه‌ها را می‌شماریم.")
}

@Composable
private fun TenFrameHandsOnStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "با کاغذ، دو رنگ و مداد بساز",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "یک نوار ده‌خانه‌ای بکش و آن را به دو قاب پنج‌خانه‌ای تقسیم کن. مقدار اول را آبی و مقدار دوم را سبز، از چپ و بی‌فاصله رنگ کن. سپس عدد ۱۰ را با مداد بنویس: اول ۱ و بعد ۰ را سمت راست آن.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    TenFrameInfoCard("این تمرین بیرون از برنامه است؛ نوشتن دو رقم ۱۰ با ابزار فعلی دیجیتال سنجیده نمی‌شود و Attempt نمی‌سازد.")
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (acknowledged) "دست‌ورزی واقعی انجام شد" else "تمرین دو قاب و نوشتن ۱۰ را انجام دادم")
    }
}

@Composable
private fun TenFrameActivityStage(
    task: TenFrameAdditionTask,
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
    TenFrameAdditionBoard(
        firstCount = task.firstCount,
        secondCount = task.secondCount,
        questionFa = task.questionFa,
        answerOptions = task.answerOptions,
        showEquation = showEquation,
        enabled = answer != task.expected,
        onSubmitNumber = onSelect,
    )
    when {
        answer == task.expected -> FeedbackNotice("آفرین؛ دو قاب را درست با هم شمردی.", success = true)
        answer >= 0 -> FeedbackNotice("از خانهٔ اول دوباره شروع کن؛ خانه‌های سبز باید بلافاصله بعد از آبی‌ها باشند.", success = false)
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
        TenFrameInfoCard(if (hintLevel == 1) task.hintOneFa else task.hintTwoFa)
    }
}

@Composable
private fun TenFrameNumeralTransferStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.softOrange,
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "این بار عدد ۱۰ را با مداد بنویس",
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                "حالا پس از کامل کردن دو قاب، یک‌بار دیگر عدد ۱۰ را با مداد بنویس: اول ۱ و سپس ۰ را سمت راست آن قرار بده. آموزگار می‌تواند نوشتنت را مشاهده کند؛ این مرحله پاسخ دیجیتال یا Attempt جدا ندارد.",
                color = AdventurePalette.ink,
                style = MaterialTheme.typography.bodySmall,
            )
            OutlinedButton(
                onClick = onAcknowledge,
                enabled = !acknowledged,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(if (acknowledged) "نوشتن ۱۰ انجام شد" else "نوشتن دوبارهٔ ۱۰ را انجام دادم")
            }
        }
    }
}

@Composable
private fun TenFrameEvidenceStage(
    completedIds: Set<String>,
    handsOnAcknowledged: Boolean,
    numeralWritingAcknowledged: Boolean,
    wrongAttempts: Int,
    hintCount: Int,
) {
    Text(
        "چهار تمرین این درس را با هم مرور کنیم.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "شواهد دیجیتال جمع با ده‌خانه‌ای از مشاهدهٔ حضوری نوشتن ۱۰ جدا نگه داشته شده‌اند.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
    )
    world3TenFrameAdditionTasks.forEachIndexed { index, task ->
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
                            0 -> "مدل دو رنگ بدون نماد: ۱ + ۷"
                            1 -> "معرفی + و =: ۲ + ۳"
                            2 -> "دو قاب پر: ۵ + ۵"
                            else -> "انتقال تازه: ۴ + ۲"
                        },
                        color = AdventurePalette.ink,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
    TenFrameInfoCard("دست‌ورزی دو قاب: ${if (handsOnAcknowledged) "انجام شد" else "ثبت نشده"}")
    TenFrameInfoCard("نوشتن ۱۰ با مداد: ${if (numeralWritingAcknowledged) "انجام شد" else "ثبت نشده"}")
    TenFrameInfoCard(
        "تکمیل فعالیت‌های دیجیتال: ${completedIds.intersect(world3TenFrameAdditionTasks.map { it.activityId }.toSet()).size.toPersianDigits()} از ۴ · پاسخ‌های نیازمند بازنگری: ${wrongAttempts.toPersianDigits()} · راهنمایی‌ها: ${hintCount.toPersianDigits()}",
    )
    TenFrameInfoCard(
        "هیچ مفهوم ده‌تایی و یکی در این پیش‌نمایش آموزش داده نمی‌شود. این صفحه فقط QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.",
    )
}

@Composable
private fun TenFrameInfoCard(text: String) {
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
