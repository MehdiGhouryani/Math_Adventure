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
import com.mathadventure.app.core.learning.DataCategory
import com.mathadventure.app.ui.theme.AdventurePalette

private const val WORLD3_TALLY_ADDITION_STAGE_COUNT = 7

private data class TallyAdditionTask(
    val activityId: String,
    val firstCount: Int,
    val secondCount: Int,
    val expected: Int,
    val visualMode: String,
    val questionFa: String,
    val hintOneFa: String,
    val hintTwoFa: String,
)

private val world3TallyAdditionTasks = listOf(
    TallyAdditionTask(
        activityId = "g1-world3-tally-addition-001-a1",
        firstCount = 4,
        secondCount = 5,
        expected = 9,
        visualMode = "combined_tally_model",
        questionFa = "دو گروه را با چوب‌خط نشان بده و تعداد کل را پیدا کن.",
        hintOneFa = "چوب‌خط‌های هر دو گروه را جداگانه بساز.",
        hintTwoFa = "پنج‌تایی را یک‌جا بشمار و سپس خط‌های باقی‌مانده را اضافه کن.",
    ),
    TallyAdditionTask(
        activityId = "g1-world3-tally-addition-001-a2",
        firstCount = 3,
        secondCount = 4,
        expected = 7,
        visualMode = "combined_tally_equation",
        questionFa = "دو گروه را با چوب‌خط بساز و عبارت جمع را کامل کن.",
        hintOneFa = "اول سه نشانه و چهار نشانه را جداگانه ببین.",
        hintTwoFa = "دو گروه را با هم ترکیب کن؛ تعداد کل بعد از علامت مساوی می‌آید.",
    ),
    TallyAdditionTask(
        activityId = "g1-world3-tally-addition-001-a3",
        firstCount = 5,
        secondCount = 2,
        expected = 7,
        visualMode = "combined_tally_equation",
        questionFa = "پنج نشانه و دو نشانهٔ دیگر با هم چند می‌شوند؟",
        hintOneFa = "گروه اول یک دستهٔ کامل پنج‌تایی است.",
        hintTwoFa = "دو نشانهٔ دیگر را به پنج‌تایی اضافه کن.",
    ),
    TallyAdditionTask(
        activityId = "g1-world3-tally-addition-001-a4",
        firstCount = 3,
        secondCount = 5,
        expected = 8,
        visualMode = "combined_tally_equation",
        questionFa = "سه نشانه و یک دستهٔ پنج‌تایی چند نشانه می‌شوند؟",
        hintOneFa = "دستهٔ پنج‌تایی را یک‌جا پنج بشمار.",
        hintTwoFa = "سه نشانهٔ دیگر را هم اضافه کن و کل را ثبت کن.",
    ),
)

/** Page 87 QA preview: two groups, one shared tally and physical number-bond transfer. */
@Composable
internal fun World3TallyAdditionVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }
    var physicalTransferAcknowledged by rememberSaveable { mutableStateOf(false) }
    var interactionDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var totalHintCount by rememberSaveable { mutableIntStateOf(0) }
    var completedActivityIds by rememberSaveable { mutableStateOf("") }

    val completedIds = completedActivityIds.split('|').filter(String::isNotBlank).toSet()
    val currentTask = world3TallyAdditionTasks.getOrNull(stageIndex - 3)
    val currentTaskComplete = currentTask != null &&
        selectedAnswer == currentTask.expected &&
        currentTask.activityId in completedIds

    val stageTitle = when (stageIndex) {
        1 -> "داستان و زمینه‌سازی"
        2 -> "چوب‌خط و مهره‌های واقعی"
        3 -> "دو گروه و یک چوب‌خط"
        4 -> "عبارت جمع با چوب‌خط"
        5 -> "شمارش از پنج"
        6 -> "انتقال: ساخت عدد با دو رنگ مهره"
        else -> "مرور شواهد یادگیری"
    }
    val canContinue = when (stageIndex) {
        1 -> true
        2 -> handsOnAcknowledged
        in 3..5 -> currentTaskComplete
        6 -> currentTaskComplete && physicalTransferAcknowledged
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
        lessonTitle = "جمع با چوب‌خط",
        stageIndex = stageIndex,
        stageCount = WORLD3_TALLY_ADDITION_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD3_TALLY_ADDITION_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == WORLD3_TALLY_ADDITION_STAGE_COUNT) {
                onExit()
            } else {
                stageIndex += 1
                interactionDraft = null
                selectedAnswer = -1
                hintLevel = 0
            }
        },
    ) {
        when (stageIndex) {
            1 -> TallyAdditionStoryStage()
            2 -> TallyAdditionHandsOnStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            in 3..6 -> currentTask?.let { task ->
                TallyAdditionActivityStage(
                    task = task,
                    taskNumber = stageIndex - 2,
                    answer = selectedAnswer,
                    draft = interactionDraft,
                    hintLevel = hintLevel,
                    onDraftChanged = {
                        interactionDraft = it
                        selectedAnswer = -1
                    },
                    onSubmit = {
                        selectedAnswer = it
                        completeActivity(task.activityId)
                    },
                    onRevealHint = ::revealHint,
                )
                if (stageIndex == 6) {
                    TallyAdditionPhysicalTransferStage(
                        acknowledged = physicalTransferAcknowledged,
                        onAcknowledge = { physicalTransferAcknowledged = true },
                    )
                }
            }
            7 -> TallyAdditionEvidenceStage(
                completedIds = completedIds,
                handsOnAcknowledged = handsOnAcknowledged,
                physicalTransferAcknowledged = physicalTransferAcknowledged,
                hintCount = totalHintCount,
            )
        }
    }
}

@Composable
private fun TallyAdditionStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-world3-group-sets-001",
        modifier = Modifier.fillMaxWidth().height(166.dp),
        description = "راهنمای قطب‌نما کنار دو گروه برای ساخت یک چوب‌خط مشترک",
    )
    MascotGuide(
        messageFa = "دو گروه داریم؛ می‌توانیم هر دو را با یک چوب‌خط نشان بدهیم.",
        descriptionFa = "راهنمای قطب‌نما روش نمایش مجموع دو گروه را معرفی می‌کند",
    )
    Text(
        "اول هر گروه را جدا ببین. بعد نشانه‌های هر دو گروه را برای پیدا کردن تعداد کل کنار هم می‌گذاریم.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    TallyAdditionInfoCard("در این مرحله فقط داستان را می‌بینیم؛ هنوز پاسخ ریاضی ثبت نمی‌شود.")
}

@Composable
private fun TallyAdditionHandsOnStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "با مداد و مهره امتحان کن",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "برای هر شیء یک خط بکش؛ خط پنجم را خوابیده بگذار تا یک دستهٔ پنج‌تایی بسازی. سپس با مهره‌های دو رنگ یک عدد را به دو گروه مختلف تقسیم کن.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    TallyAdditionInfoCard("این دست‌ورزی بیرون از برنامه است و Attempt یا Progress دیجیتال نمی‌سازد.")
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (acknowledged) "دست‌ورزی واقعی انجام شد" else "تمرین چوب‌خط و مهره را انجام دادم")
    }
}

@Composable
private fun TallyAdditionActivityStage(
    task: TallyAdditionTask,
    taskNumber: Int,
    answer: Int,
    draft: String?,
    hintLevel: Int,
    onDraftChanged: (String) -> Unit,
    onSubmit: (Int) -> Unit,
    onRevealHint: () -> Unit,
) {
    Text(
        "تمرین ${taskNumber.toPersianDigits()} از ۴",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        style = MaterialTheme.typography.labelMedium,
        textAlign = TextAlign.Center,
    )
    Text(
        task.questionFa,
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    DataGridBoard(
        categories = listOf(
            DataCategory("first", "گروه اول", task.firstCount),
            DataCategory("second", "گروه دوم", task.secondCount),
        ),
        visualMode = task.visualMode,
        targetCategoryId = "combined",
        enabled = answer != task.expected,
        initialDraft = draft,
        onDraftChanged = onDraftChanged,
        onSubmitCount = onSubmit,
        showPromptText = false,
    )
    if (answer == task.expected) {
        FeedbackNotice("آفرین؛ دو گروه را درست با چوب‌خط جمع کردی.", success = true)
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
        TallyAdditionInfoCard(if (hintLevel == 1) task.hintOneFa else task.hintTwoFa)
    }
}

@Composable
private fun TallyAdditionPhysicalTransferStage(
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
                "حالا با مهره‌ها یک عدد دیگر بساز",
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                "یک عدد هدف انتخاب کن و با مهره‌های دو رنگ آن را به دو گروه متفاوت تقسیم کن. این مشاهدهٔ آموزگار برای مهارت NUM-007 است؛ پاسخ دیجیتال یا امتیاز جداگانه ندارد.",
                color = AdventurePalette.ink,
                style = MaterialTheme.typography.bodySmall,
            )
            OutlinedButton(
                onClick = onAcknowledge,
                enabled = !acknowledged,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(if (acknowledged) "دست‌ورزی انتقال انجام شد" else "ساخت عدد با دو رنگ مهره را انجام دادم")
            }
        }
    }
}

@Composable
private fun TallyAdditionEvidenceStage(
    completedIds: Set<String>,
    handsOnAcknowledged: Boolean,
    physicalTransferAcknowledged: Boolean,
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
        "شواهد دیجیتال جمع با چوب‌خط از مشاهدهٔ حضوری ساخت عدد با مهره جدا نگه داشته شده‌اند.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
    )
    world3TallyAdditionTasks.forEachIndexed { index, task ->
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
                            0 -> "نمایش ۴ و ۵ با یک چوب‌خط"
                            1 -> "۳ + ۴ با چوب‌خط و عبارت جمع"
                            2 -> "شمارش از پنج: ۵ + ۲"
                            else -> "انتقال: ۳ + ۵ و یک دستهٔ پنج‌تایی"
                        },
                        color = AdventurePalette.ink,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
    TallyAdditionInfoCard(
        "تمرین واقعی چوب‌خط: ${if (handsOnAcknowledged) "انجام شد" else "ثبت نشده"} · ساخت عدد با مهره در انتقال: ${if (physicalTransferAcknowledged) "انجام شد" else "ثبت نشده"}",
    )
    TallyAdditionInfoCard(
        "تکمیل فعالیت‌های دیجیتال: ${completedIds.intersect(world3TallyAdditionTasks.map { it.activityId }.toSet()).size.toPersianDigits()} از ۴ · راهنمایی‌ها: ${hintCount.toPersianDigits()}",
    )
    TallyAdditionInfoCard(
        "این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.",
    )
}

@Composable
private fun TallyAdditionInfoCard(text: String) {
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
