package com.mathadventure.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import com.mathadventure.app.core.learning.EvaluationResult
import com.mathadventure.app.ui.theme.AdventurePalette

private const val WORLD3_VERTICAL_SYMMETRY_STAGE_COUNT = 7

private data class VerticalSymmetryTask(
    val activityId: String,
    val givenCells: List<String>,
    val selectableCells: List<String>,
    val expectedCells: List<String>,
    val questionFa: String,
    val hintOneFa: String,
    val hintTwoFa: String,
)

private val world3VerticalSymmetryTasks = listOf(
    VerticalSymmetryTask(
        activityId = "g1-world3-axis-symmetry-001-a1",
        givenCells = listOf("r0c2", "r1c1", "r2c2", "r3c0", "r4c1"),
        selectableCells = listOf("r0c4", "r1c5", "r2c4", "r3c6", "r4c5", "r0c6", "r2c6", "r4c6"),
        expectedCells = listOf("r0c4", "r1c5", "r2c4", "r3c6", "r4c5"),
        questionFa = "نیمهٔ راست را مثل آینه، روبه‌روی خانه‌های آبی کامل کن.",
        hintOneFa = "از خط میانی تا هر خانه چند خانه فاصله است؟",
        hintTwoFa = "در همان ردیف، به همان اندازه از خط به سمت راست برو.",
    ),
    VerticalSymmetryTask(
        activityId = "g1-world3-axis-symmetry-001-a2",
        givenCells = listOf("r0c0", "r0c2", "r1c1", "r2c0", "r3c2", "r4c0"),
        selectableCells = listOf("r0c6", "r0c4", "r1c5", "r2c6", "r3c4", "r4c6", "r2c4", "r4c4"),
        expectedCells = listOf("r0c6", "r0c4", "r1c5", "r2c6", "r3c4", "r4c6"),
        questionFa = "در هر ردیف، خانهٔ روبه‌رو را با همان فاصله از خط پیدا کن.",
        hintOneFa = "از خط میانی تا هر خانه چند خانه فاصله است؟",
        hintTwoFa = "در همان ردیف، به همان اندازه از خط به سمت راست برو.",
    ),
    VerticalSymmetryTask(
        activityId = "g1-world3-axis-symmetry-001-a3",
        givenCells = listOf("r0c1", "r1c0", "r1c2", "r2c1", "r3c0", "r3c2", "r4c1"),
        selectableCells = listOf("r0c5", "r1c6", "r1c4", "r2c5", "r3c6", "r3c4", "r4c5", "r4c6", "r0c6"),
        expectedCells = listOf("r0c5", "r1c6", "r1c4", "r2c5", "r3c6", "r3c4", "r4c5"),
        questionFa = "این شکل پله‌ای را در سوی دیگر محور قرینه کن.",
        hintOneFa = "از خط میانی تا هر خانه چند خانه فاصله است؟",
        hintTwoFa = "در همان ردیف، به همان اندازه از خط به سمت راست برو.",
    ),
    VerticalSymmetryTask(
        activityId = "g1-world3-axis-symmetry-001-a4",
        givenCells = listOf("r0c0", "r0c2", "r1c1", "r2c0", "r2c2", "r3c1", "r4c0", "r4c2"),
        selectableCells = listOf("r0c6", "r0c4", "r1c5", "r2c6", "r2c4", "r3c5", "r4c6", "r4c4"),
        expectedCells = listOf("r0c6", "r0c4", "r1c5", "r2c6", "r2c4", "r3c5", "r4c6", "r4c4"),
        questionFa = "الگوی کامل را با حفظ فاصلهٔ همهٔ خانه‌ها از محور بساز.",
        hintOneFa = "از خط میانی تا هر خانه چند خانه فاصله است؟",
        hintTwoFa = "در همان ردیف، به همان اندازه از خط به سمت راست برو.",
    ),
)

/** Page 89 vertical-axis symmetry QA preview. Reuses SymmetryBoard and remains outside Runtime. */
@Composable
internal fun World3VerticalSymmetryVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }
    var selectedCellIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var totalHintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongAttempts by rememberSaveable { mutableIntStateOf(0) }
    var completedActivityIds by rememberSaveable { mutableStateOf("") }

    val completedIds = completedActivityIds.split('|').filter(String::isNotBlank).toSet()
    val currentTask = world3VerticalSymmetryTasks.getOrNull(stageIndex - 3)
    val currentResult = currentTask?.let { evaluateUniqueTouchSet(it.expectedCells, selectedCellIds) }
    val currentTaskComplete = currentTask != null &&
        currentResult == EvaluationResult.CORRECT &&
        currentTask.activityId in completedIds

    val stageTitle = when (stageIndex) {
        1 -> "داستان و زمینه‌سازی"
        2 -> "دست‌ورزی با خط تقارن عمودی"
        3 -> "بازنمایی دیداری"
        4 -> "خواندن محور و فاصله"
        5 -> "تمرین هدایت‌شده"
        6 -> "انتقال به شکل تازه"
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
        lessonTitle = "تقارن نسبت به محور عمودی",
        stageIndex = stageIndex,
        stageCount = WORLD3_VERTICAL_SYMMETRY_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD3_VERTICAL_SYMMETRY_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == WORLD3_VERTICAL_SYMMETRY_STAGE_COUNT) {
                onExit()
            } else {
                stageIndex += 1
                selectedCellIds = emptyList()
                hintLevel = 0
            }
        },
    ) {
        when (stageIndex) {
            1 -> VerticalSymmetryStoryStage()
            2 -> VerticalSymmetryHandsOnStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            in 3..6 -> currentTask?.let { task ->
                VerticalSymmetryActivityStage(
                    task = task,
                    taskNumber = stageIndex - 2,
                    selectedCellIds = selectedCellIds,
                    isComplete = currentTaskComplete,
                    hintLevel = hintLevel,
                    onSelect = { cellId ->
                        if (cellId !in selectedCellIds && selectedCellIds.size < task.expectedCells.size) {
                            val updated = selectedCellIds + cellId
                            selectedCellIds = updated
                            if (evaluateUniqueTouchSet(task.expectedCells, updated) == EvaluationResult.CORRECT) {
                                completeActivity(task.activityId)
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
            7 -> VerticalSymmetryEvidenceStage(
                completedIds = completedIds,
                wrongAttempts = wrongAttempts,
                hintCount = totalHintCount,
            )
        }
    }
}

@Composable
private fun VerticalSymmetryStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-world3-number-grid-mirror-001",
        modifier = Modifier.fillMaxWidth().height(166.dp),
        description = "شکل و نیمهٔ آینه‌ای در دو سوی یک محور عمودی",
    )
    MascotGuide(
        messageFa = "اگر کاغذ را روی خط عمودی تا کنیم، خانه‌های دو طرف باید روی هم بیفتند.",
        descriptionFa = "راهنمای قطب‌نما مفهوم تقارن عمودی را معرفی می‌کند",
    )
    Text(
        "برای هر خانه، ردیف را نگه دار و فاصله‌اش تا خط میانی را در سوی دیگر تکرار کن.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    VerticalSymmetryInfoCard("این برش فقط محور عمودی را بررسی می‌کند؛ محور افقی هدف این درس نیست.")
}

@Composable
private fun VerticalSymmetryHandsOnStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "کاغذ را از خط عمودی تا کن",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "یک خط عمودی وسط کاغذ بکش. سمت چپ چند خانه را رنگ کن، کاغذ را روی خط تا کن و جای خانه‌های روبه‌رو را در نیمهٔ راست ببین.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    VerticalSymmetryInfoCard("این تجربه بیرون از برنامه است؛ تأیید آن فقط برای عبور از مرحله است و پاسخ یا Attempt دیجیتال ثبت نمی‌کند.")
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (acknowledged) "دست‌ورزی واقعی انجام شد" else "تمرین تا کردن روی خط عمودی را انجام دادم")
    }
}

@Composable
private fun VerticalSymmetryActivityStage(
    task: VerticalSymmetryTask,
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
        "خانهٔ روبه‌رو باید در همان ردیف و با فاصلهٔ برابر از خط عمودی باشد.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(modifier = Modifier.width(360.dp)) {
            SymmetryBoard(
                rows = 7,
                columns = 7,
                axisOrientation = "vertical",
                axisIndex = 3,
                givenCells = task.givenCells,
                selectableCells = task.selectableCells,
                selectionLimit = task.expectedCells.size,
                selectedCellIds = selectedCellIds,
                enabled = !isComplete,
                onSelectCell = onSelect,
                onUndo = onUndo,
                onReset = onReset,
            )
        }
    }
    when {
        isComplete -> FeedbackNotice(
            "درست است؛ خانه‌ها در همان ردیف و با فاصلهٔ برابر از محور عمودی قرار گرفتند.",
            success = true,
        )
        selectedCellIds.size == task.expectedCells.size -> FeedbackNotice(
            "همهٔ خانه‌ها انتخاب شده‌اند، اما شکل هنوز قرینه نیست؛ یک انتخاب را برگردان یا از نو شروع کن.",
            success = false,
        )
    }
    Text(
        "خانه‌های انتخاب‌شده: ${selectedCellIds.size.toPersianDigits()} از ${task.expectedCells.size.toPersianDigits()}",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
    )
    OutlinedButton(
        onClick = onRevealHint,
        enabled = !isComplete && hintLevel < 2,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (hintLevel == 0) "راهنمایی می‌خواهم" else if (hintLevel == 1) "راهنمایی بیشتر" else "همهٔ راهنماها نمایش داده شد")
    }
    if (hintLevel > 0) {
        VerticalSymmetryInfoCard(if (hintLevel == 1) task.hintOneFa else task.hintTwoFa)
    }
}

@Composable
private fun VerticalSymmetryEvidenceStage(
    completedIds: Set<String>,
    wrongAttempts: Int,
    hintCount: Int,
) {
    Text(
        "چهار شکل را با هم مرور کنیم.",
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
    world3VerticalSymmetryTasks.forEachIndexed { index, task ->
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
                    Text("شکل ${(index + 1).toPersianDigits()}", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    Text("تقارن عمودی در شبکهٔ ۷×۷", color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
    VerticalSymmetryInfoCard(
        "شکل‌های کامل‌شده: ${completedIds.intersect(world3VerticalSymmetryTasks.map { it.activityId }.toSet()).size.toPersianDigits()} از ۴ · پاسخ‌های نیازمند بازنگری: ${wrongAttempts.toPersianDigits()} · راهنمایی‌ها: ${hintCount.toPersianDigits()}",
    )
    VerticalSymmetryInfoCard(
        "این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.",
    )
}

@Composable
private fun VerticalSymmetryInfoCard(text: String) {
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
