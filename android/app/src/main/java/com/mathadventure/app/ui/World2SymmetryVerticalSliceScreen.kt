package com.mathadventure.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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

private const val WORLD2_SYMMETRY_STAGE_COUNT = 7

private data class World2SymmetryTask(
    val activityId: String,
    val givenCells: List<String>,
    val selectableCells: List<String>,
    val expectedCells: List<String>,
    val questionFa: String,
    val hintOneFa: String,
    val hintTwoFa: String,
)

private val world2SymmetryTasks = listOf(
    World2SymmetryTask(
        activityId = "g1-world2-symmetry-001-a1",
        givenCells = listOf("r0c0", "r1c1"),
        selectableCells = listOf("r0c3", "r0c4", "r1c3", "r1c4", "r2c3", "r2c4"),
        expectedCells = listOf("r0c4", "r1c3"),
        questionFa = "خانه‌های روبه‌روی دو خانهٔ پر را در سوی دیگر محور کامل کن.",
        hintOneFa = "هر خانه در همان ردیف می‌ماند؛ فقط فاصله‌اش تا محور را نگاه کن.",
        hintTwoFa = "از محور دو خانه به راست و از ردیف دوم یک خانه به راست برو.",
    ),
    World2SymmetryTask(
        activityId = "g1-world2-symmetry-001-a2",
        givenCells = listOf("r2c0"),
        selectableCells = listOf("r2c3", "r2c4", "r3c3", "r3c4"),
        expectedCells = listOf("r2c4"),
        questionFa = "با توجه به محور تقارن، خانهٔ روبه‌روی خانهٔ پر را در سمت دیگر کامل کن.",
        hintOneFa = "خانهٔ داده‌شده در ردیف سوم است؛ خانهٔ روبه‌رو هم باید در همان ردیف باشد.",
        hintTwoFa = "خانهٔ داده‌شده دو ستون از محور فاصله دارد؛ همین فاصله را در سمت راست نگه دار.",
    ),
    World2SymmetryTask(
        activityId = "g1-world2-symmetry-001-a3",
        givenCells = listOf("r0c0", "r1c1", "r2c0"),
        selectableCells = listOf("r0c3", "r0c4", "r1c3", "r1c4", "r2c3", "r2c4"),
        expectedCells = listOf("r0c4", "r1c3", "r2c4"),
        questionFa = "سه خانهٔ روبه‌رو را پیدا کن تا نیمهٔ شکل کامل شود.",
        hintOneFa = "هر خانه را در همان ردیف خودش نگه دار.",
        hintTwoFa = "فاصلهٔ خانه از محور را بشمار و همان فاصله را در سوی دیگر بساز.",
    ),
    World2SymmetryTask(
        activityId = "g1-world2-symmetry-001-a4",
        givenCells = listOf("r0c1", "r2c0", "r4c1"),
        selectableCells = listOf("r0c3", "r0c4", "r2c3", "r2c4", "r4c3", "r4c4"),
        expectedCells = listOf("r0c3", "r2c4", "r4c3"),
        questionFa = "در چیدمان تازه، خانه‌های آینه‌ای سه نقطه را در سوی دیگر محور انتخاب کن.",
        hintOneFa = "سه خانه در سه ردیف متفاوت قرار دارند؛ هرکدام را در ردیف خودش بازتاب بده.",
        hintTwoFa = "خانه‌های روبه‌رو به‌ترتیب یک، دو و یک ستون از محور فاصله دارند.",
    ),
)

/**
 * QA-only native preview for the World 2 Section 6 symmetry lesson.
 *
 * The stencil/paper-fold stage stays offline. Digital grid selections and the
 * evidence summary use local saveable state only; no Pilot, Room or Progress writes.
 */
@Composable
internal fun World2SymmetryVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }
    var selectedCellIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var totalHintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongAttempts by rememberSaveable { mutableIntStateOf(0) }
    var completedActivityIds by rememberSaveable { mutableStateOf("") }

    val completedIds = completedActivityIds.split('|').filter(String::isNotBlank).toSet()
    val currentTask = world2SymmetryTasks.getOrNull(stageIndex - 3)
    val currentSetMatches = currentTask != null &&
        selectedCellIds.size == currentTask.expectedCells.size &&
        selectedCellIds.toSet() == currentTask.expectedCells.toSet()
    val currentTaskComplete = currentTask != null &&
        currentSetMatches &&
        currentTask.activityId in completedIds

    val stageTitle = when (stageIndex) {
        1 -> "داستان و مشاهدهٔ دو سوی شکل"
        2 -> "تجربهٔ عینی با شابلون و کاغذ"
        3 -> "بازنمایی دیداری محور تقارن"
        4 -> "زبان ریاضی: محور و خانهٔ روبه‌رو"
        5 -> "تمرین هدایت‌شدهٔ سه خانه"
        6 -> "انتقال به چیدمان تازه"
        else -> "مرور شواهد یادگیری"
    }

    val canContinue = when (stageIndex) {
        1, 7 -> true
        2 -> handsOnAcknowledged
        in 3..6 -> currentTaskComplete
        else -> false
    }

    fun markActivityComplete(activityId: String) {
        completedActivityIds = (completedIds + activityId).sorted().joinToString("|")
    }

    fun requestHint() {
        if (hintLevel < 2) {
            hintLevel += 1
            totalHintCount += 1
        }
    }

    LessonStageScaffold(
        lessonTitle = "تقارن نسبت به محور عمودی",
        stageIndex = stageIndex,
        stageCount = WORLD2_SYMMETRY_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD2_SYMMETRY_STAGE_COUNT) {
            "پایان پیش‌نمایش"
        } else {
            "ادامه ماجراجویی"
        },
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == WORLD2_SYMMETRY_STAGE_COUNT) {
                onExit()
            } else {
                stageIndex += 1
                selectedCellIds = emptyList()
                hintLevel = 0
            }
        },
    ) {
        when (stageIndex) {
            1 -> World2SymmetryStoryStage()
            2 -> World2SymmetryHandsOnStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            in 3..6 -> currentTask?.let { task ->
                World2SymmetryActivityStage(
                    task = task,
                    taskNumber = stageIndex - 2,
                    selectedCellIds = selectedCellIds,
                    isComplete = currentTaskComplete,
                    hintLevel = hintLevel,
                    onSelect = { cellId ->
                        if (
                            cellId !in selectedCellIds &&
                            selectedCellIds.size < task.expectedCells.size
                        ) {
                            val updated = selectedCellIds + cellId
                            selectedCellIds = updated
                            if (
                                updated.size == task.expectedCells.size &&
                                updated.toSet() == task.expectedCells.toSet()
                            ) {
                                markActivityComplete(task.activityId)
                            } else if (updated.size == task.expectedCells.size) {
                                wrongAttempts += 1
                            }
                        }
                    },
                    onUndo = { selectedCellIds = selectedCellIds.dropLast(1) },
                    onReset = { selectedCellIds = emptyList() },
                    onRevealHint = ::requestHint,
                )
            }
            7 -> World2SymmetryEvidenceStage(
                completedIds = completedIds,
                handsOnComplete = handsOnAcknowledged,
                wrongAttempts = wrongAttempts,
                hintCount = totalHintCount,
            )
        }
    }
}

@Composable
private fun World2SymmetryStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-world2-symmetry-001",
        modifier = Modifier.fillMaxWidth().height(166.dp),
        description = "شکل‌های دو سوی یک محور عمودی در اردوگاه",
    )
    Text(
        "راز دو سوی شکل",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleLarge,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    MascotGuide(
        messageFa = "اگر کاغذ را روی خط عمودی تا کنیم، خانه‌های دو طرف باید روبه‌روی هم قرار بگیرند.",
        descriptionFa = "راهنمای اردوگاه مفهوم قرینه‌بودن دو سوی محور را معرفی می‌کند.",
    )
    SymmetryInfoCard(
        "برای هر خانه، ردیف را نگه دار و فاصله‌اش تا خط میانی را در سوی دیگر تکرار کن.",
        AdventurePalette.softBlue,
    )
}

@Composable
private fun World2SymmetryHandsOnStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "با کاغذ و شابلون دو نیمه را روبه‌روی هم بساز.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    SymmetryPhysicalStep("۱", "یک خط عمودی وسط کاغذ بکش.")
    SymmetryPhysicalStep("۲", "در یک سمت خط، چند خانه یا بخش ساده را با مداد رنگی مشخص کن.")
    SymmetryPhysicalStep("۳", "کاغذ را از روی خط تا کن؛ جای خانه‌های روبه‌رو را در نیمهٔ دیگر ببین.")
    SymmetryInfoCard(
        "این تجربه با کاغذ و شابلون، بیرون از اپ انجام می‌شود؛ تأیید آن پاسخ یا Attempt دیجیتال ثبت نمی‌کند.",
        AdventurePalette.softOrange,
    )
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (acknowledged) "دست‌ورزی واقعی انجام شد" else "تمرین تا کردن روی محور را انجام دادم")
    }
    if (acknowledged) {
        FeedbackNotice("خوب است؛ دو سوی شکل را با تا کردن کاغذ مقایسه کردی.", success = true)
    }
}

@Composable
private fun SymmetryPhysicalStep(number: String, text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("گام $number", color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
            Text(text, color = AdventurePalette.ink, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun World2SymmetryActivityStage(
    task: World2SymmetryTask,
    taskNumber: Int,
    selectedCellIds: List<String>,
    isComplete: Boolean,
    hintLevel: Int,
    onSelect: (String) -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit,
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
    Text(
        "خانهٔ آینه‌ای در همان ردیف و با فاصلهٔ برابر از محور قرار می‌گیرد.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    SymmetryBoard(
        rows = 5,
        columns = 5,
        axisOrientation = "vertical",
        axisIndex = 2,
        givenCells = task.givenCells,
        selectableCells = task.selectableCells,
        selectionLimit = task.expectedCells.size,
        selectedCellIds = selectedCellIds,
        enabled = !isComplete,
        onSelectCell = onSelect,
        onUndo = onUndo,
        onReset = onReset,
    )
    when {
        isComplete -> FeedbackNotice(
            "درست است؛ خانه‌ها در همان ردیف و با فاصلهٔ برابر در دو سوی محور قرار گرفتند.",
            success = true,
        )
        selectedCellIds.size == task.expectedCells.size -> FeedbackNotice(
            "همهٔ خانه‌ها انتخاب شده‌اند، اما شکل هنوز قرینه نیست؛ یک انتخاب را برگردان یا از نو شروع کن.",
            success = false,
        )
    }
    OutlinedButton(
        onClick = onRevealHint,
        enabled = !isComplete && hintLevel < 2,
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
    when (hintLevel) {
        1 -> SymmetryInfoCard(task.hintOneFa, AdventurePalette.softOrange)
        2 -> SymmetryInfoCard(task.hintTwoFa, AdventurePalette.softOrange)
    }
}

@Composable
private fun World2SymmetryEvidenceStage(
    completedIds: Set<String>,
    handsOnComplete: Boolean,
    wrongAttempts: Int,
    hintCount: Int,
) {
    Text(
        "چهار چیدمان را با هم مرور کنیم.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "این خلاصه فقط وضعیت همین پیش‌نمایش را نشان می‌دهد؛ نمره، Attempt ذخیره‌شده یا برچسب تسلط تولید نمی‌کند.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
    )
    SymmetryEvidenceRow("دست‌ورزی با کاغذ و شابلون", handsOnComplete)
    world2SymmetryTasks.forEachIndexed { index, task ->
        SymmetryEvidenceRow("تمرین ${(index + 1).toPersianDigits()}؛ بازتاب خانه‌ها در محور عمودی", task.activityId in completedIds)
    }
    Text(
        "انتخاب‌های نیازمند بازنگری: ${wrongAttempts.toPersianDigits()} · راهنمایی‌ها: ${hintCount.toPersianDigits()}",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        style = MaterialTheme.typography.labelSmall,
        textAlign = TextAlign.Center,
    )
    SymmetryInfoCard(
        "مرور این چهار شبکه به‌تنهایی نشانهٔ تسلط پایدار بر همهٔ موقعیت‌های تقارن نیست.",
        AdventurePalette.softBlue,
    )
}

@Composable
private fun SymmetryEvidenceRow(label: String, complete: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (complete) AdventurePalette.softGreen else AdventurePalette.softOrange,
        shape = RoundedCornerShape(12.dp),
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
            Text(
                if (complete) "انجام شد" else "نیازمند انجام",
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun SymmetryInfoCard(
    text: String,
    background: androidx.compose.ui.graphics.Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = background,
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
