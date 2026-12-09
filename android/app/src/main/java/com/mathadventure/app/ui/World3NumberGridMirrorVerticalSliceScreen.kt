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
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.core.learning.EvaluationResult
import com.mathadventure.app.ui.theme.AdventurePalette

private const val WORLD3_SYMMETRY_STAGE_COUNT = 7
private val world3SymmetryActivityIds = listOf(
    "g1-world3-number-grid-mirror-001-a1",
    "g1-world3-number-grid-mirror-001-a2",
    "g1-world3-number-grid-mirror-001-a3",
    "g1-world3-number-grid-mirror-001-a4",
)

private data class SymmetryTask(
    val activityId: String,
    val rows: Int,
    val columns: Int,
    val axisOrientation: String,
    val axisIndex: Int,
    val givenCells: List<String>,
    val selectableCells: List<String>,
    val selectionLimit: Int,
    val expectedCells: List<String>,
    val questionFa: String,
    val hintOneFa: String,
    val hintTwoFa: String,
)

private val world3SymmetryTasks = listOf(
    SymmetryTask(
        activityId = "g1-world3-number-grid-mirror-001-a1",
        rows = 7,
        columns = 7,
        axisOrientation = "horizontal",
        axisIndex = 3,
        givenCells = listOf("r0c2", "r0c4", "r1c1", "r1c5", "r2c3"),
        selectableCells = listOf("r6c2", "r6c4", "r5c1", "r5c5", "r4c3", "r4c0", "r5c6", "r6c6", "r4c6"),
        selectionLimit = 5,
        expectedCells = listOf("r6c2", "r6c4", "r5c1", "r5c5", "r4c3"),
        questionFa = "پایین خط را طوری کامل کن که دو نیمه روی هم بیفتند.",
        hintOneFa = "برای هر خانه، فاصله‌اش تا خط میانی را ببین.",
        hintTwoFa = "جفت آن در همان ستون و با فاصلهٔ برابر در سوی دیگر قرار می‌گیرد.",
    ),
    SymmetryTask(
        activityId = "g1-world3-number-grid-mirror-001-a2",
        rows = 7,
        columns = 7,
        axisOrientation = "horizontal",
        axisIndex = 3,
        givenCells = listOf("r0c1", "r1c2", "r1c4", "r2c3"),
        selectableCells = listOf("r6c1", "r5c2", "r5c4", "r4c3", "r4c0", "r5c6", "r6c6", "r4c6"),
        selectionLimit = 4,
        expectedCells = listOf("r6c1", "r5c2", "r5c4", "r4c3"),
        questionFa = "پایین خط را طوری کامل کن که دو نیمه روی هم بیفتند.",
        hintOneFa = "برای هر خانه، فاصله‌اش تا خط میانی را ببین.",
        hintTwoFa = "جفت آن در همان ستون و با فاصلهٔ برابر در سوی دیگر قرار می‌گیرد.",
    ),
    SymmetryTask(
        activityId = "g1-world3-number-grid-mirror-001-a3",
        rows = 7,
        columns = 7,
        axisOrientation = "horizontal",
        axisIndex = 3,
        givenCells = listOf("r0c3", "r1c1", "r1c5", "r2c2", "r2c4"),
        selectableCells = listOf("r6c3", "r5c1", "r5c5", "r4c2", "r4c4", "r4c0", "r5c6", "r6c6", "r4c6"),
        selectionLimit = 5,
        expectedCells = listOf("r6c3", "r5c1", "r5c5", "r4c2", "r4c4"),
        questionFa = "پایین خط را طوری کامل کن که دو نیمه روی هم بیفتند.",
        hintOneFa = "برای هر خانه، فاصله‌اش تا خط میانی را ببین.",
        hintTwoFa = "جفت آن در همان ستون و با فاصلهٔ برابر در سوی دیگر قرار می‌گیرد.",
    ),
    SymmetryTask(
        activityId = "g1-world3-number-grid-mirror-001-a4",
        rows = 7,
        columns = 7,
        axisOrientation = "horizontal",
        axisIndex = 3,
        givenCells = listOf("r0c1", "r0c5", "r1c2", "r2c3"),
        selectableCells = listOf("r6c1", "r6c5", "r5c2", "r4c3", "r4c0", "r5c6", "r6c6", "r4c6"),
        selectionLimit = 4,
        expectedCells = listOf("r6c1", "r6c5", "r5c2", "r4c3"),
        questionFa = "پایین خط را طوری کامل کن که دو نیمه روی هم بیفتند.",
        hintOneFa = "برای هر خانه، فاصله‌اش تا خط میانی را ببین.",
        hintTwoFa = "جفت آن در همان ستون و با فاصلهٔ برابر در سوی دیگر قرار می‌گیرد.",
    )
)

/**
 * Page 83 symmetry QA preview. Four authored 7x7 horizontal-mirror tasks use the native SymmetryBoard.
 * Each task is evaluated as an exact set of unique reflected cells; no Room/Progress writes occur.
 */
@Composable
internal fun World3NumberGridMirrorVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }
    var selectedCellIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var totalHintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongAttempts by rememberSaveable { mutableIntStateOf(0) }
    var completedActivityIds by rememberSaveable { mutableStateOf("") }

    val completedIds = completedActivityIds.split('|').filter(String::isNotBlank).toSet()
    val currentTask = world3SymmetryTasks.getOrNull(stageIndex - 3)
    val currentResult = currentTask?.let { evaluateUniqueTouchSet(it.expectedCells, selectedCellIds) }
    val currentTaskComplete = currentTask != null &&
        currentResult == EvaluationResult.CORRECT &&
        currentTask.activityId in completedIds

    val stageTitle = when (stageIndex) {
        1 -> "داستان و زمینه‌سازی"
        2 -> "دست‌ورزی با خط تقارن"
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
        lessonTitle = "شکل را نسبت به محور قرینه کن",
        stageIndex = stageIndex,
        stageCount = WORLD3_SYMMETRY_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD3_SYMMETRY_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == WORLD3_SYMMETRY_STAGE_COUNT) {
                onExit()
            } else {
                stageIndex += 1
                selectedCellIds = emptyList()
                hintLevel = 0
            }
        },
    ) {
        when (stageIndex) {
            1 -> SymmetryStoryStage()
            2 -> SymmetryHandsOnStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            in 3..6 -> currentTask?.let { task ->
                SymmetryActivityStage(
                    task = task,
                    taskNumber = stageIndex - 2,
                    selectedCellIds = selectedCellIds,
                    isComplete = currentTaskComplete,
                    hintLevel = hintLevel,
                    onSelect = { cellId ->
                        if (cellId !in selectedCellIds && selectedCellIds.size < task.selectionLimit) {
                            val updated = selectedCellIds + cellId
                            selectedCellIds = updated
                            if (evaluateUniqueTouchSet(task.expectedCells, updated) == EvaluationResult.CORRECT) {
                                completeActivity(task.activityId)
                            } else if (updated.size == task.selectionLimit) {
                                wrongAttempts += 1
                            }
                        }
                    },
                    onUndo = { selectedCellIds = selectedCellIds.dropLast(1) },
                    onReset = { selectedCellIds = emptyList() },
                    onRevealHint = ::requestHint,
                )
            }
            7 -> SymmetryEvidenceStage(
                completedIds = completedIds,
                wrongAttempts = wrongAttempts,
                hintCount = totalHintCount,
            )
        }
    }
}

@Composable
private fun SymmetryStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-shapes-data-001",
        modifier = Modifier.fillMaxWidth().height(176.dp),
        description = "شکل‌ها و خانه‌های قرینه در دو سوی یک خط",
    )
    MascotGuide(
        messageFa = "گاهی یک شکل را در دو سوی یک خط می‌بینیم؛ اگر دو نیمه روی هم بیفتند، شکل قرینه است.",
        descriptionFa = "راهنمای قطب‌نما مفهوم بازتاب شکل نسبت به محور را معرفی می‌کند",
    )
    Text(
        "امروز خانه‌های روبه‌روی هم را پیدا می‌کنیم. فاصله از خط میانی مهم است؛ فقط جای نزدیک یا دور کافی نیست.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    SymmetryInfoCard(
        text = "اول با یک خط تا روی کاغذ تمرین می‌کنیم؛ بعد شکل را در شبکهٔ خانه‌ها کامل می‌کنیم.",
    )
}

@Composable
private fun SymmetryHandsOnStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "با کاغذ و خط‌کش خط تقارن بساز.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "یک خط افقی وسط کاغذ بکش. بالای خط چند نقطه بگذار، کاغذ را روی خط تا کن و ببین جای نقطه‌ها در پایین کجاست.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    SymmetryMiniFoldDemo()
    SymmetryInfoCard(
        text = "این تجربه بیرون از برنامه انجام می‌شود؛ تأیید آن فقط برای عبور از مرحله است و پاسخ یا Attempt دیجیتال ثبت نمی‌کند.",
    )
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
    ) {
        Text(if (acknowledged) "دست‌ورزی واقعی انجام شد" else "تمرین تا کردن کاغذ را انجام دادم")
    }
}

@Composable
private fun SymmetryMiniFoldDemo() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            repeat(3) { index ->
                Surface(
                    modifier = Modifier.size(42.dp),
                    color = AdventurePalette.softBlue,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        "●",
                        modifier = Modifier.padding(9.dp),
                        color = AdventurePalette.tealDark,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        Text("خط تا / محور", color = AdventurePalette.orange, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            repeat(3) {
                Surface(
                    modifier = Modifier.size(42.dp),
                    color = AdventurePalette.softGreen,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        "●",
                        modifier = Modifier.padding(9.dp),
                        color = AdventurePalette.tealDark,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun SymmetryActivityStage(
    task: SymmetryTask,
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
        "خانهٔ روبه‌رو باید در همان ستون و با فاصلهٔ برابر از خط میانی باشد.",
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
                rows = task.rows,
                columns = task.columns,
                axisOrientation = task.axisOrientation,
                axisIndex = task.axisIndex,
                givenCells = task.givenCells,
                selectableCells = task.selectableCells,
                selectionLimit = task.selectionLimit,
                selectedCellIds = selectedCellIds,
                enabled = !isComplete,
                onSelectCell = onSelect,
                onUndo = onUndo,
                onReset = onReset,
            )
        }
    }
    if (isComplete) {
        FeedbackNotice(
            "درست است؛ خانه‌های انتخاب‌شده در همان ستون و با فاصلهٔ برابر، نیمهٔ دیگر شکل را می‌سازند.",
            success = true,
        )
    } else if (selectedCellIds.size == task.selectionLimit) {
        FeedbackNotice(
            "همهٔ خانه‌ها انتخاب شده‌اند، اما شکل هنوز قرینه نیست؛ یک انتخاب را برگردان یا از نو شروع کن.",
            success = false,
        )
    }
    if (task.rows == 7) {
        Text(
            "خانه‌های انتخاب‌شده: ${selectedCellIds.size.toPersianDigits()} از ${task.selectionLimit.toPersianDigits()}",
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.tealDark,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
    }
    SymmetryHintPanel(
        hintLevel = hintLevel,
        firstHintFa = task.hintOneFa,
        secondHintFa = task.hintTwoFa,
        canReveal = !isComplete,
        onReveal = onRevealHint,
    )
}

@Composable
private fun SymmetryEvidenceStage(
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
    world3SymmetryActivityIds.forEachIndexed { index, id ->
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
                    Text("شکل ${(index + 1).toPersianDigits()}", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    Text("تکمیل خانه‌های قرینه در شبکهٔ ۷×۷", color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
    SymmetryInfoCard(
        text = "شکل‌های کامل‌شده: ${completedIds.intersect(world3SymmetryActivityIds.toSet()).size.toPersianDigits()} از ۴ · پاسخ‌های نیازمند بازنگری: ${wrongAttempts.toPersianDigits()} · راهنمایی‌های درخواستی: ${hintCount.toPersianDigits()}",
    )
    SymmetryInfoCard(
        text = "این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.",
    )
}

@Composable
private fun SymmetryHintPanel(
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
        Text(if (hintLevel == 0) "راهنمایی می‌خواهم" else if (hintLevel == 1) "راهنمایی بیشتر" else "همهٔ راهنماها نمایش داده شد")
    }
    if (hintLevel > 0) {
        SymmetryInfoCard(text = if (hintLevel == 1) firstHintFa else secondHintFa)
    }
}

@Composable
private fun SymmetryInfoCard(text: String) {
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
