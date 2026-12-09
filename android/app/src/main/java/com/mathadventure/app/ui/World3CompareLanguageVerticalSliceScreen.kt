package com.mathadventure.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.ui.theme.AdventurePalette

private const val WORLD3_COMPARE_STAGE_COUNT = 7

private data class World3CompareTask(
    val activityId: String,
    val instructionFa: String,
    val leftCount: Int,
    val rightCount: Int,
    val leftLabelFa: String,
    val rightLabelFa: String,
    val expectedRelation: String,
    val hintOneFa: String,
    val hintTwoFa: String,
)

private val world3CompareTasks = listOf(
    World3CompareTask(
        activityId = "g1-world3-compare-language-001-a1",
        instructionFa = "کدام گروه مهرهٔ بیشتری دارد؟",
        leftCount = 3,
        rightCount = 4,
        leftLabelFa = "گروه چپ",
        rightLabelFa = "گروه راست",
        expectedRelation = "right_more",
        hintOneFa = "از یک مهره در گروه چپ شروع کن و برای آن یک جفت در گروه راست پیدا کن.",
        hintTwoFa = "اگر پس از جفت‌کردن، مهره‌ای بدون جفت ماند، همان گروه مهرهٔ بیشتری دارد.",
    ),
    World3CompareTask(
        activityId = "g1-world3-compare-language-001-a2",
        instructionFa = "این بار کدام گروه مهرهٔ بیشتری دارد؟",
        leftCount = 5,
        rightCount = 3,
        leftLabelFa = "گروه چپ",
        rightLabelFa = "گروه راست",
        expectedRelation = "left_more",
        hintOneFa = "هر مهره را فقط با یک مهره از گروه دیگر جفت کن.",
        hintTwoFa = "این بار به مهره‌های بدون جفت در طرف چپ و راست دقت کن؛ جای گروه‌ها معیار نیست.",
    ),
    World3CompareTask(
        activityId = "g1-world3-compare-language-001-a3",
        instructionFa = "آیا تعداد دو گروه برابر است؟",
        leftCount = 4,
        rightCount = 4,
        leftLabelFa = "گروه چپ",
        rightLabelFa = "گروه راست",
        expectedRelation = "equal",
        hintOneFa = "برای هر مهره در گروه چپ، یک جفت در گروه راست پیدا کن.",
        hintTwoFa = "وقتی همهٔ مهره‌ها جفت دارند و چیزی باقی نمی‌ماند، دو گروه برابرند.",
    ),
    World3CompareTask(
        activityId = "g1-world3-compare-language-001-a4",
        instructionFa = "کدام ظرف مهرهٔ بیشتری دارد؟",
        leftCount = 2,
        rightCount = 5,
        leftLabelFa = "سبد مهره‌ها",
        rightLabelFa = "جعبهٔ مهره‌ها",
        expectedRelation = "right_more",
        hintOneFa = "مهره‌های دو ظرف را یکی‌یکی روبه‌روی هم جفت کن.",
        hintTwoFa = "به ظرفی نگاه کن که پس از جفت‌کردن، مهرهٔ بدون جفت دارد.",
    ),
    World3CompareTask(
        activityId = "g1-world3-compare-language-001-a5",
        instructionFa = "در این موقعیت تازه کدام گروه مهرهٔ بیشتری دارد؟",
        leftCount = 5,
        rightCount = 4,
        leftLabelFa = "مهره‌های روی میز",
        rightLabelFa = "مهره‌های در جعبه",
        expectedRelation = "left_more",
        hintOneFa = "زمینه عوض شده است؛ همان روش جفت‌کردن را به کار ببر.",
        hintTwoFa = "هر دو گروه را بررسی کن و ببین کدام مهره بدون جفت می‌ماند.",
    ),
)

private val world3CompareRelations = listOf(
    "left_more" to "گروه چپ بیشتر است",
    "right_more" to "گروه راست بیشتر است",
    "equal" to "دو گروه برابرند",
)

/**
 * Page 79 verbal-comparison QA preview.
 * It remains separate from the active Pilot Pack and writes no Room/Progress evidence.
 */
@Composable
internal fun World3CompareLanguageVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var visualTaskIndex by rememberSaveable { mutableIntStateOf(0) }
    var interactionDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var modelRelation by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedRelation by rememberSaveable { mutableStateOf<String?>(null) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var totalHintCount by rememberSaveable { mutableIntStateOf(0) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }
    var wrongAttempts by rememberSaveable { mutableIntStateOf(0) }
    var completedActivityIds by rememberSaveable { mutableStateOf("") }

    val currentTask = when (stageIndex) {
        3 -> world3CompareTasks.getOrNull(visualTaskIndex)
        4 -> world3CompareTasks[2]
        5 -> world3CompareTasks[3]
        6 -> world3CompareTasks[4]
        else -> null
    }
    val completedIds = completedActivityIds.split('|').filter(String::isNotBlank).toSet()
    val currentTaskComplete = currentTask != null && currentTask.activityId in completedIds
    val stageTitle = when (stageIndex) {
        1 -> "داستان و زمینه‌سازی"
        2 -> "دست‌ورزی با اشیای واقعی"
        3 -> "بازنمایی دیداری و جفت‌سازی"
        4 -> "بیان رابطه با واژهٔ برابر"
        5 -> "تمرین هدایت‌شده"
        6 -> "انتقال به موقعیت تازه"
        else -> "مرور شواهد همین اجرا"
    }
    val canContinue = when (stageIndex) {
        1, 7 -> true
        2 -> handsOnAcknowledged
        in 3..6 -> currentTaskComplete
        else -> false
    }

    fun clearCurrentInteraction() {
        interactionDraft = null
        modelRelation = null
        selectedRelation = null
        hintLevel = 0
    }

    LessonStageScaffold(
        lessonTitle = "بیشتر، کمتر یا برابر؟",
        stageIndex = stageIndex,
        stageCount = WORLD3_COMPARE_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = when {
            stageIndex == WORLD3_COMPARE_STAGE_COUNT -> "پایان پیش‌نمایش"
            stageIndex == 3 && visualTaskIndex == 0 -> "تمرین دیداری بعدی"
            else -> "ادامه ماجراجویی"
        },
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            when {
                stageIndex == WORLD3_COMPARE_STAGE_COUNT -> onExit()
                stageIndex == 3 && visualTaskIndex == 0 -> {
                    visualTaskIndex = 1
                    clearCurrentInteraction()
                }
                else -> {
                    stageIndex += 1
                    clearCurrentInteraction()
                }
            }
        },
    ) {
        when (stageIndex) {
            1 -> World3CompareStoryStage()
            2 -> World3CompareHandsOnStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            in 3..6 -> currentTask?.let { task ->
                World3CompareActivityStage(
                    task = task,
                    taskNumber = if (stageIndex == 3) visualTaskIndex + 1 else 1,
                    taskCount = if (stageIndex == 3) 2 else 1,
                    interactionDraft = interactionDraft,
                    modelRelation = modelRelation,
                    selectedRelation = selectedRelation,
                    hintLevel = hintLevel,
                    onDraftChanged = {
                        interactionDraft = it
                        modelRelation = null
                        selectedRelation = null
                    },
                    onModelCompleted = { modelRelation = it },
                    onSelectRelation = { relation ->
                        if (selectedRelation != relation && relation != task.expectedRelation) {
                            wrongAttempts += 1
                        }
                        selectedRelation = relation
                        if (relation == task.expectedRelation) {
                            completedActivityIds = (completedIds + task.activityId).sorted().joinToString("|")
                        }
                    },
                    onRevealHint = {
                        if (hintLevel < 2) {
                            hintLevel += 1
                            totalHintCount += 1
                        }
                    },
                )
            }
            7 -> World3CompareEvidenceStage(
                completedActivityIds = completedIds,
                wrongAttempts = wrongAttempts,
                hintCount = totalHintCount,
            )
        }
    }
}

@Composable
private fun World3CompareStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-compare-sets-001",
        modifier = Modifier.fillMaxWidth().height(180.dp),
    )
    MascotGuide(
        messageFa = "دو گروه مهره داریم. بیا ببینیم تعدادشان چه رابطه‌ای با هم دارد.",
        descriptionFa = "راهنمای قطب‌نما کودک را به مقایسهٔ دو گروه دعوت می‌کند",
    )
    Text(
        "گاهی یک گروه مهرهٔ بیشتری دارد، گاهی کمتر؛ و گاهی تعداد دو گروه برابر است.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyMedium,
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.softBlue,
        shape = RoundedCornerShape(15.dp),
    ) {
        Text(
            "برای فهمیدن رابطه، به تعداد مهره‌ها نگاه می‌کنیم؛ نه به طول ردیف یا جای آن روی صفحه.",
            modifier = Modifier.padding(12.dp),
            color = AdventurePalette.ink,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun World3CompareHandsOnStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "این بار با مهره‌های واقعی امتحان کن.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = AdventurePalette.tealDark,
        textAlign = TextAlign.Center,
    )
    Text(
        "روی میز، سه مهره در یک گروه و چهار مهره در گروه دیگر بچین. از یک مهره شروع کن و برای هر مهره یک جفت پیدا کن.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    StaticCompareGroups(leftCount = 3, rightCount = 4, leftLabel = "گروه اول", rightLabel = "گروه دوم")
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.softOrange,
        shape = RoundedCornerShape(15.dp),
    ) {
        Text(
            "این دست‌ورزی بیرون از برنامه انجام می‌شود؛ تأیید کودک فقط برای عبور از مرحله است و پاسخ یا Attempt دیجیتال ثبت نمی‌شود.",
            modifier = Modifier.padding(12.dp),
            color = AdventurePalette.ink,
            style = MaterialTheme.typography.bodySmall,
        )
    }
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
    ) {
        Text(if (acknowledged) "تمرین واقعی انجام شد" else "تمرین با مهره‌های واقعی را انجام دادم")
    }
}

@Composable
private fun World3CompareActivityStage(
    task: World3CompareTask,
    taskNumber: Int,
    taskCount: Int,
    interactionDraft: String?,
    modelRelation: String?,
    selectedRelation: String?,
    hintLevel: Int,
    onDraftChanged: (String) -> Unit,
    onModelCompleted: (String) -> Unit,
    onSelectRelation: (String) -> Unit,
    onRevealHint: () -> Unit,
) {
    Text(
        task.instructionFa,
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Text(
        "تمرین ${taskNumber.toPersianDigits()} از ${taskCount.toPersianDigits()}",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.labelMedium,
        color = AdventurePalette.muted,
        textAlign = TextAlign.Center,
    )
    PairingBoard(
        leftLabel = task.leftLabelFa,
        leftCount = task.leftCount,
        rightLabel = task.rightLabelFa,
        rightCount = task.rightCount,
        assetId = "bead.teal",
        enabled = selectedRelation != task.expectedRelation,
        initialDraft = interactionDraft,
        onDraftChanged = onDraftChanged,
        onComplete = onModelCompleted,
    )
    if (modelRelation != null) {
        Text(
            "حالا با واژه‌ها رابطهٔ دو گروه را بیان کن.",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleSmall,
            color = AdventurePalette.tealDark,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            world3CompareRelations.forEach { (relation, label) ->
                val selected = selectedRelation == relation
                OutlinedButton(
                    onClick = { onSelectRelation(relation) },
                    enabled = selectedRelation != task.expectedRelation,
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .semantics {
                            contentDescription = label
                            stateDescription = if (selected) "انتخاب شده" else "انتخاب نشده"
                        },
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(label, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        when (selectedRelation) {
            task.expectedRelation -> FeedbackNotice(
                "درست است؛ رابطه را با توجه به جفت‌ها و مهره‌های باقی‌مانده بیان کردی.",
                success = true,
            )
            null -> Unit
            else -> FeedbackNotice(
                "یک بار دیگر جفت‌ها را نگاه کن؛ کدام واژه با مهره‌های بدون جفت هماهنگ است؟",
                success = false,
            )
        }
    }
    OutlinedButton(
        onClick = onRevealHint,
        enabled = hintLevel < 2 && selectedRelation != task.expectedRelation,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (hintLevel == 0) "راهنمایی می‌خواهم" else "راهنمایی بیشتر")
    }
    if (hintLevel > 0) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.softOrange,
            shape = RoundedCornerShape(14.dp),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    "راهنمای ${hintLevel.toPersianDigits()}",
                    color = AdventurePalette.tealDark,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    if (hintLevel == 1) task.hintOneFa else task.hintTwoFa,
                    color = AdventurePalette.ink,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun StaticCompareGroups(
    leftCount: Int,
    rightCount: Int,
    leftLabel: String,
    rightLabel: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StaticCompareGroup(leftCount, leftLabel, Modifier.weight(1f))
        StaticCompareGroup(rightCount, rightLabel, Modifier.weight(1f))
    }
}

@Composable
private fun StaticCompareGroup(
    count: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
        shape = RoundedCornerShape(15.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(label, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                repeat(count) {
                    CountingObjectToken("bead.teal", Modifier.size(23.dp))
                }
            }
            Text("${count.toPersianDigits()} مهره", color = AdventurePalette.muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun World3CompareEvidenceStage(
    completedActivityIds: Set<String>,
    wrongAttempts: Int,
    hintCount: Int,
) {
    Text(
        "ردّ پنج تمرین را با هم مرور کنیم.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Text(
        "این جمع‌بندی فقط پاسخ‌های همین پیش‌نمایش را نشان می‌دهد؛ به معنی تسلط قطعی یا ذخیره‌شدن پیشرفت نیست.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodySmall,
        color = AdventurePalette.muted,
        textAlign = TextAlign.Center,
    )
    world3CompareTasks.forEachIndexed { index, task ->
        val completed = task.activityId in completedActivityIds
        Surface(
            modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                contentDescription = "تمرین ${(index + 1).toPersianDigits()}؛ " +
                    if (completed) "انجام شده" else "هنوز کامل نشده"
            },
            color = if (completed) AdventurePalette.softGreen else AdventurePalette.cream,
            shape = RoundedCornerShape(13.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(if (completed) "✓" else "○", color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                Column(modifier = Modifier.weight(1f)) {
                    Text("تمرین ${(index + 1).toPersianDigits()}", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    Text(task.instructionFa, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.softBlue,
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(
            "تمرین‌های کامل‌شده: ${completedActivityIds.size.toPersianDigits()} از ${world3CompareTasks.size.toPersianDigits()} · پاسخ‌های نیازمند بازنگری: ${wrongAttempts.toPersianDigits()} · راهنمایی‌های درخواستی: ${hintCount.toPersianDigits()}",
            modifier = Modifier.padding(12.dp),
            color = AdventurePalette.ink,
            style = MaterialTheme.typography.bodySmall,
        )
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.softOrange,
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(
            "این یک پیش‌نمایش QA مستقل است؛ Room، Pilot Pack، Progress و وضعیت مهارت‌ها را تغییر نمی‌دهد.",
            modifier = Modifier.padding(12.dp),
            color = AdventurePalette.ink,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
