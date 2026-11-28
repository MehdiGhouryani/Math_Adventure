package com.mathadventure.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.R
import com.mathadventure.app.core.learning.ActivityAnswerEvaluator
import com.mathadventure.app.core.learning.ActivityResponse
import com.mathadventure.app.core.learning.ActivityPromptVisualContract
import com.mathadventure.app.core.learning.EvaluationResult
import com.mathadventure.app.core.learning.ExpectedAnswer
import com.mathadventure.app.ui.theme.AdventurePalette

private const val COUNTING_STAGE_COUNT = 7
private val countingBeadIds = listOf("bead-01", "bead-02", "bead-03", "bead-04")
private val guidedBeadIds = listOf("guided-01", "guided-02", "guided-03")
private val transferLeafIds = listOf("leaf-01", "leaf-02", "leaf-03", "leaf-04", "leaf-05")

/**
 * Native Compose design preview for the seven MA-02 stages.
 * This preview is intentionally isolated from Room and the production Pilot session.
 */
@Composable
internal fun CountingVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableStateOf(1) }
    var countedBeads by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var guidedCounted by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var transferCounted by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var guidedAnswer by rememberSaveable { mutableStateOf(-1) }
    var transferAnswer by rememberSaveable { mutableStateOf(-1) }
    var hintLevel by rememberSaveable { mutableStateOf(0) }
    var guidedWrongAttempts by rememberSaveable { mutableStateOf(0) }
    var transferWrongAttempts by rememberSaveable { mutableStateOf(0) }

    val stageTitle = when (stageIndex) {
        1 -> "داستان و موقعیت"
        2 -> "تجربه عینی"
        3 -> "نمایش تصویری"
        4 -> "زبان و نماد ریاضی"
        5 -> "تمرین هدایت‌شده"
        6 -> "انتقال یادگیری"
        else -> "شاهد یادگیری"
    }
    val beadResult = evaluateUniqueTouchSet(countingBeadIds, countedBeads)
    val guidedTouchResult = evaluateUniqueTouchSet(guidedBeadIds, guidedCounted)
    val transferTouchResult = evaluateUniqueTouchSet(transferLeafIds, transferCounted)
    val guidedNumberResult = evaluateSelectedTotal(expected = 3, selected = guidedAnswer)
    val transferNumberResult = evaluateSelectedTotal(expected = 5, selected = transferAnswer)
    val guidedComplete = guidedTouchResult == EvaluationResult.CORRECT && guidedNumberResult == EvaluationResult.CORRECT
    val transferComplete = transferTouchResult == EvaluationResult.CORRECT && transferNumberResult == EvaluationResult.CORRECT

    val canContinue = when (stageIndex) {
        1, 3, 4, 7 -> true
        2 -> beadResult == EvaluationResult.CORRECT
        5 -> guidedComplete
        6 -> transferComplete
        else -> false
    }

    LessonStageScaffold(
        lessonTitle = "بشمار و پیدا کن",
        stageIndex = stageIndex,
        stageCount = COUNTING_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == COUNTING_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == COUNTING_STAGE_COUNT) onExit() else stageIndex += 1
        },
    ) {
        when (stageIndex) {
            1 -> StoryStageContent()
            2 -> HandsOnStageContent(
                countedIds = countedBeads,
                onTap = { id -> if (id !in countedBeads) countedBeads = countedBeads + id },
            )
            3 -> VisualModelStageContent()
            4 -> SymbolStageContent()
            5 -> GuidedPracticeStageContent(
                countedIds = guidedCounted,
                answer = guidedAnswer,
                hintLevel = hintLevel,
                onTap = { id -> if (id !in guidedCounted) guidedCounted = guidedCounted + id },
                onChoose = {
                    guidedAnswer = it
                    if (it != 3) guidedWrongAttempts += 1
                },
                onRevealHint = { if (hintLevel < 2) hintLevel += 1 },
            )
            6 -> TransferStageContent(
                countedIds = transferCounted,
                answer = transferAnswer,
                onTap = { id -> if (id !in transferCounted) transferCounted = transferCounted + id },
                onChoose = {
                    transferAnswer = it
                    if (it != 5) transferWrongAttempts += 1
                },
            )
            7 -> EvidenceStageContent(
                countingTouchesComplete = beadResult == EvaluationResult.CORRECT && guidedTouchResult == EvaluationResult.CORRECT,
                transferTouchesComplete = transferTouchResult == EvaluationResult.CORRECT,
                guidedTotalComplete = guidedNumberResult == EvaluationResult.CORRECT,
                transferTotalComplete = transferNumberResult == EvaluationResult.CORRECT,
                countingContextsCompleted = listOf(beadResult, guidedTouchResult, transferTouchResult).count { it == EvaluationResult.CORRECT },
                totalContextsCompleted = listOf(guidedNumberResult, transferNumberResult).count { it == EvaluationResult.CORRECT },
                hintCount = hintLevel,
                guidedWrongAttempts = guidedWrongAttempts,
                transferWrongAttempts = transferWrongAttempts,
            )
        }
    }
}

@Composable
internal fun LessonStageScaffold(
    lessonTitle: String,
    stageIndex: Int,
    stageCount: Int,
    stageTitle: String,
    continueLabel: String,
    canContinue: Boolean,
    onExit: () -> Unit,
    onContinue: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    require(stageCount > 0 && stageIndex in 1..stageCount)
    Scaffold(containerColor = AdventurePalette.cream) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onExit, modifier = Modifier.height(48.dp)) { Text("بازگشت") }
                Surface(
                    color = AdventurePalette.softBlue,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, AdventurePalette.border),
                ) {
                    Text(
                        "مرحلهٔ ${stageIndex.toPersianDigits()} از ${stageCount.toPersianDigits()}",
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = AdventurePalette.tealDark,
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(lessonTitle, style = MaterialTheme.typography.titleLarge, color = AdventurePalette.tealDark)
                LinearProgressIndicator(
                    progress = { stageIndex.toFloat() / stageCount.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .semantics { contentDescription = "پیشرفت مرحلهٔ ${stageIndex.toPersianDigits()} از ${stageCount.toPersianDigits()}" },
                    color = AdventurePalette.teal,
                    trackColor = AdventurePalette.softGreen,
                )
                Text(stageTitle, style = MaterialTheme.typography.titleMedium, color = AdventurePalette.ink)
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
                shape = MaterialTheme.shapes.extraLarge,
                border = BorderStroke(1.dp, AdventurePalette.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    content = content,
                )
            }
            Button(
                onClick = onContinue,
                enabled = canContinue,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp),
            ) {
                Text(continueLabel, style = MaterialTheme.typography.titleMedium)
            }
            Text(
                "پیش‌نمایش طراحی · محتوای آزمایشی و ذخیره‌نشده",
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                textAlign = TextAlign.Center,
                color = AdventurePalette.muted,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun StoryStageContent() {
    Image(
        painter = painterResource(R.drawable.world_counting_garden),
        contentDescription = "تصویر باغ شمارش",
        modifier = Modifier.fillMaxWidth().height(174.dp),
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(
            painter = painterResource(R.drawable.mascot_point),
            contentDescription = "راهنمای قطب‌نما از کودک کمک می‌خواهد",
            modifier = Modifier.size(88.dp),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("یک مأموریت در باغ!", style = MaterialTheme.typography.titleLarge, color = AdventurePalette.tealDark)
            Text(
                "راهنمای باغ چند مهرهٔ آبی پیدا کرده است. کمکش کن هیچ‌کدام جا نمانند؛ هر مهره را فقط یک‌بار بشمار.",
                style = MaterialTheme.typography.bodyMedium,
                color = AdventurePalette.ink,
            )
        }
    }
    Surface(color = AdventurePalette.softOrange, shape = RoundedCornerShape(16.dp)) {
        Text(
            "قرار نیست عجله کنیم؛ با دقت نگاه می‌کنیم و یکی‌یکی می‌شماریم.",
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = AdventurePalette.ink,
        )
    }
}

@Composable
private fun HandsOnStageContent(countedIds: List<String>, onTap: (String) -> Unit) {
    Text("هر مهره را فقط یک‌بار لمس کن.", style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
    Text(
        "می‌توانی از هر مهره‌ای که دوست داری شروع کنی. ترتیب لمس مهم نیست.",
        style = MaterialTheme.typography.bodyMedium,
        color = AdventurePalette.muted,
    )
    CountingBoard(
        objectIds = countingBeadIds,
        objectAssetId = "bead.teal",
        countedIds = countedIds,
        layoutVariant = "scattered-not-overlapping",
        mode = CountingBoardMode.COUNT_SEQUENCE,
        onTapObject = onTap,
        objectNameFa = "مهره",
    )
    Text(
        "${countedIds.size.toPersianDigits()} مهره علامت خورده است.",
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "${countedIds.size} مهره لمس شده است" },
        style = MaterialTheme.typography.labelLarge,
        textAlign = TextAlign.Center,
        color = AdventurePalette.tealDark,
    )
    CountedTray(countedIds.size, "مهره", "bead.teal")
    if (countedIds.size == countingBeadIds.size) {
        FeedbackNotice("همهٔ مهره‌ها را یک‌بار پیدا کردی.", success = true)
    }
}

@Composable
private fun VisualModelStageContent() {
    Text("برای هر مهره، یک خانه", style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
    Text(
        "همان چهار مهره را در یک قاب تصویری می‌بینیم. هر خانهٔ پر، یکی از مهره‌ها را نشان می‌دهد.",
        style = MaterialTheme.typography.bodyMedium,
        color = AdventurePalette.ink,
    )
    FiveFrame(filledCount = 4)
    Text("یک نمایش دیگر با انگشتان", style = MaterialTheme.typography.titleSmall, color = AdventurePalette.tealDark)
    FingerModel(raisedFingers = 4)
    Text(
        "قاب پنج‌خانه‌ای و مدل انگشت، دو نمایش برای همان مقدار هستند.",
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
        color = AdventurePalette.muted,
    )
}

@Composable
private fun SymbolStageContent() {
    Text("عدد آخر چه چیزی را نشان می‌دهد؟", style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
    Text(
        "وقتی همهٔ مهره‌ها را شمردیم، عددی که در پایان گفتیم تعداد همهٔ مهره‌ها را نشان می‌دهد.",
        style = MaterialTheme.typography.bodyMedium,
        color = AdventurePalette.ink,
    )
    PersianNumeralCard(value = 4, quantityLabel = "چهار مهره در همه")
    Surface(color = AdventurePalette.softBlue, shape = RoundedCornerShape(16.dp)) {
        Text(
            "عدد ۴ را می‌خوانیم: چهار. این عدد نام تعداد کل این مجموعه است.",
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = AdventurePalette.ink,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun GuidedPracticeStageContent(
    countedIds: List<String>,
    answer: Int,
    hintLevel: Int,
    onTap: (String) -> Unit,
    onChoose: (Int) -> Unit,
    onRevealHint: () -> Unit,
) {
    Text("این سه مهره چندتا هستند؟", style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
    Text("هر مهره را لمس کن؛ بعد تعداد کل را انتخاب کن.", style = MaterialTheme.typography.bodyMedium, color = AdventurePalette.ink)
    CountingBoard(
        objectIds = guidedBeadIds,
        objectAssetId = "bead.teal",
        countedIds = countedIds,
        layoutVariant = "new-layout",
        mode = CountingBoardMode.COUNT_TOTAL,
        onTapObject = onTap,
        objectNameFa = "مهره",
    )
    Text("${countedIds.size.toPersianDigits()} شیء لمس شده", style = MaterialTheme.typography.labelLarge, color = AdventurePalette.tealDark)
    CountedTray(countedIds.size, "مهره", "bead.teal")
    if (countedIds.size == guidedBeadIds.size) {
        Text("حالا تعداد کل مهره‌ها را انتخاب کن.", style = MaterialTheme.typography.bodyMedium, color = AdventurePalette.ink)
        NumberChoiceRow(values = listOf(2, 3, 4), selected = answer, enabled = answer != 3, onChoose = onChoose)
        when {
            answer == 3 -> FeedbackNotice("درست است؛ سه مهره را شمردی و تعداد کل را هم پیدا کردی.", success = true)
            answer > 0 -> FeedbackNotice("یک‌بار دیگر مهره‌ها را بررسی کن. عددی را انتخاب کن که تعداد همه را نشان می‌دهد.", success = false)
        }
    } else {
        Text("برای دیدن گزینه‌های تعداد، ابتدا هر سه مهره را لمس کن.", style = MaterialTheme.typography.bodySmall, color = AdventurePalette.muted)
    }
    OutlinedButton(
        onClick = onRevealHint,
        enabled = hintLevel < 2 && answer != 3,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(16.dp),
    ) {
        Text(if (hintLevel == 0) "راهنمایی می‌خواهم" else "راهنمایی بیشتر")
    }
    if (hintLevel > 0) {
        Surface(color = AdventurePalette.softOrange, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("راهنمای ${hintLevel.toPersianDigits()}", style = MaterialTheme.typography.labelLarge, color = AdventurePalette.tealDark)
                Text(
                    if (hintLevel == 1) "از یک شیء شروع کن و بعدی‌ها را یکی‌یکی پیدا کن."
                    else "هر چیزی را که شمردی علامت بزن تا دوباره نشماری.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AdventurePalette.ink,
                )
            }
        }
    }
}

@Composable
private fun TransferStageContent(
    countedIds: List<String>,
    answer: Int,
    onTap: (String) -> Unit,
    onChoose: (Int) -> Unit,
) {
    Text("این بار برگ‌ها را بشمار.", style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
    Text(
        "برگ‌ها شکل و جای تازه‌ای دارند؛ روش شمارش همان است. هر برگ را یک‌بار لمس کن و بعد تعداد کل را انتخاب کن.",
        style = MaterialTheme.typography.bodyMedium,
        color = AdventurePalette.ink,
    )
    CountingBoard(
        objectIds = transferLeafIds,
        objectAssetId = "leaf.token",
        countedIds = countedIds,
        layoutVariant = "scattered-not-overlapping",
        mode = CountingBoardMode.COUNT_SEQUENCE,
        onTapObject = onTap,
        objectNameFa = "برگ",
    )
    Text("${countedIds.size.toPersianDigits()} برگ لمس شده", style = MaterialTheme.typography.labelLarge, color = AdventurePalette.tealDark)
    CountedTray(countedIds.size, "برگ", "leaf.token")
    if (countedIds.size == transferLeafIds.size) {
        Text("همهٔ برگ‌ها را بررسی کردی. تعداد کل چندتاست؟", style = MaterialTheme.typography.bodyMedium, color = AdventurePalette.ink)
        NumberChoiceRow(values = listOf(4, 5, 6), selected = answer, enabled = answer != 5, onChoose = onChoose)
        when {
            answer == 5 -> FeedbackNotice("آفرین؛ همان روش را روی پنج برگ با چیدمان تازه به کار بردی.", success = true)
            answer > 0 -> FeedbackNotice("برگ‌ها را دوباره بررسی کن؛ چیزی جا نمانده؟", success = false)
        }
    }
}

@Composable
private fun EvidenceStageContent(
    countingTouchesComplete: Boolean,
    transferTouchesComplete: Boolean,
    guidedTotalComplete: Boolean,
    transferTotalComplete: Boolean,
    countingContextsCompleted: Int,
    totalContextsCompleted: Int,
    hintCount: Int,
    guidedWrongAttempts: Int,
    transferWrongAttempts: Int,
) {
    Text("چه چیزهایی را در این پیش‌نمایش دیدیم؟", style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
    Text(
        "این کارت‌ها فقط رویدادهای همین اجرای آزمایشی را خلاصه می‌کنند؛ به پایگاه داده ذخیره نشده‌اند و به معنی تسلط قطعی نیستند.",
        style = MaterialTheme.typography.bodySmall,
        color = AdventurePalette.muted,
    )
    EvidenceItem(
        title = "CNT-001 · شمردن هر شیء یک‌بار",
        description = "${countingContextsCompleted.toPersianDigits()} از ۳ موقعیت کامل؛ عینی، تمرین هدایت‌شده و انتقال. این خلاصه نتیجهٔ کامل‌شدن پوشش و یکتایی را نشان می‌دهد.",
        complete = countingTouchesComplete && transferTouchesComplete,
    )
    EvidenceItem(
        title = "CNT-002 · فهم تعداد کل",
        description = "${totalContextsCompleted.toPersianDigits()} از ۲ موقعیت انتخاب تعداد کل کامل؛ تمرین سه‌مهره‌ای و انتقال به برگ‌ها.",
        complete = guidedTotalComplete && transferTotalComplete,
    )
    Surface(color = AdventurePalette.softBlue, shape = RoundedCornerShape(16.dp)) {
        Text(
            "راهنماهای استفاده‌شده: ${hintCount.toPersianDigits()} · انتخاب‌های نادرست در تمرین: ${(guidedWrongAttempts + transferWrongAttempts).toPersianDigits()}",
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = AdventurePalette.ink,
        )
    }
    Surface(color = AdventurePalette.softOrange, shape = RoundedCornerShape(16.dp)) {
        Text(
            "وضعیت تسلط تعیین نشده است. برای تصمیم آموزشی به بازبینی متخصص و شواهد بیشتر نیاز داریم.",
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = AdventurePalette.ink,
        )
    }
}

@Composable
private fun EvidenceItem(title: String, description: String, complete: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = if (complete) AdventurePalette.softGreen else AdventurePalette.softBlue),
        border = BorderStroke(1.dp, AdventurePalette.border),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = AdventurePalette.tealDark)
            Text(description, style = MaterialTheme.typography.bodySmall, color = AdventurePalette.ink)
            Text(
                if (complete) "شواهد لازم در این نمونه ثبت شد" else "برخی شواهد هنوز کامل نشده‌اند",
                style = MaterialTheme.typography.labelMedium,
                color = AdventurePalette.tealDark,
            )
        }
    }
}

private enum class CountingBoardMode { COUNT_SEQUENCE, COUNT_TOTAL }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CountingBoard(
    objectIds: List<String>,
    objectAssetId: String,
    countedIds: List<String>,
    layoutVariant: String,
    mode: CountingBoardMode,
    onTapObject: ((String) -> Unit)?,
    objectNameFa: String,
) {
    require(objectIds.size <= 5 && objectIds.distinct().size == objectIds.size) {
        "CountingBoard requires at most five unique object IDs."
    }
    require(objectAssetId in ActivityPromptVisualContract.objectAssetIds) {
        "Unsupported counting object asset: $objectAssetId"
    }
    val supportedLayouts = when (mode) {
        CountingBoardMode.COUNT_SEQUENCE -> ActivityPromptVisualContract.countSequenceLayouts
        CountingBoardMode.COUNT_TOTAL -> ActivityPromptVisualContract.countTotalLayouts
    }
    require(layoutVariant in supportedLayouts) {
        "Unsupported $mode counting board layout: $layoutVariant"
    }
    val displayIndices = if (layoutVariant == "scattered-not-overlapping") {
        listOf(2, 0, 3, 1, 4).filter { it < objectIds.size }
    } else {
        objectIds.indices.toList()
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.softBlue,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        if (layoutVariant == "new-layout") {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    displayIndices.take(2).forEach { sourceIndex ->
                        BoardToken(objectIds, sourceIndex, objectAssetId, objectNameFa, countedIds, onTapObject, 0f)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    displayIndices.drop(2).forEach { sourceIndex ->
                        BoardToken(objectIds, sourceIndex, objectAssetId, objectNameFa, countedIds, onTapObject, 0f)
                    }
                }
            }
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                maxItemsInEachRow = 3,
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                displayIndices.forEachIndexed { displayIndex, sourceIndex ->
                    BoardToken(
                        objectIds = objectIds,
                        sourceIndex = sourceIndex,
                        assetId = objectAssetId,
                        objectNameFa = objectNameFa,
                        countedIds = countedIds,
                        onTapObject = onTapObject,
                        rotation = if (layoutVariant == "scattered-not-overlapping") listOf(-7f, 4f, 7f, -3f, 5f)[displayIndex] else 0f,
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardToken(
    objectIds: List<String>,
    sourceIndex: Int,
    assetId: String,
    objectNameFa: String,
    countedIds: List<String>,
    onTapObject: ((String) -> Unit)?,
    rotation: Float,
) {
    val id = objectIds[sourceIndex]
    CountableToken(
        objectOrdinal = sourceIndex + 1,
        assetId = assetId,
        objectNameFa = objectNameFa,
        counted = id in countedIds,
        onTap = onTapObject?.let { tap -> { tap(id) } },
        modifier = Modifier.rotate(rotation),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CountedTray(count: Int, objectNameFa: String, assetId: String) {
    require(count in 0..5)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = "$count ${objectNameFa} شمرده شده در سینی" },
        color = AdventurePalette.softGreen,
        shape = RoundedCornerShape(15.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text("${objectNameFa}های شمرده‌شده", style = MaterialTheme.typography.labelMedium, color = AdventurePalette.tealDark)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                repeat(count) {
                    CountingObjectToken(assetId, Modifier.size(25.dp))
                }
            }
        }
    }
}

@Composable
internal fun CountableToken(
    objectOrdinal: Int,
    assetId: String,
    objectNameFa: String,
    counted: Boolean,
    onTap: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val clickAction = onTap?.takeUnless { counted }
    val isInteractive = clickAction != null
    val interactionModifier = clickAction?.let { action ->
        Modifier.clickable(role = Role.Button, onClick = action)
    } ?: Modifier
    Surface(
        modifier = modifier
            .size(72.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "$objectNameFa ${objectOrdinal.toPersianDigits()}"
                if (isInteractive) role = Role.Button
                stateDescription = if (counted) "شمرده شده" else "هنوز شمرده نشده"
            }
            .then(interactionModifier),
        shape = CircleShape,
        color = if (counted) Color(0xFFD8F1E2) else AdventurePalette.surface,
        border = BorderStroke(if (counted) 2.dp else 1.dp, if (counted) AdventurePalette.teal else AdventurePalette.border),
        shadowElevation = if (counted) 1.dp else 3.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            CountingObjectToken(assetId, Modifier.size(42.dp))
            if (counted) {
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).size(23.dp),
                    shape = CircleShape,
                    color = AdventurePalette.tealDark,
                    contentColor = Color.White,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("✓", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun FiveFrame(filledCount: Int, modifier: Modifier = Modifier) {
    require(filledCount in 0..5)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = "قاب پنج‌خانه‌ای؛ ${filledCount.toPersianDigits()} خانه پر از پنج خانه" },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(5) { index ->
            val filled = index < filledCount
            Surface(
                modifier = Modifier.weight(1f).aspectRatio(1f),
                color = if (filled) AdventurePalette.softGreen else AdventurePalette.surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(2.dp, if (filled) AdventurePalette.teal else AdventurePalette.border),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (filled) BeadToken(Modifier.size(25.dp))
                }
            }
        }
    }
}

@Composable
internal fun FingerModel(raisedFingers: Int, modifier: Modifier = Modifier) {
    require(raisedFingers in 0..5)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = "مدل پنج انگشت؛ ${raisedFingers.toPersianDigits()} انگشت نشان داده شده" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
            repeat(5) { index ->
                val active = index < raisedFingers
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height(if (active) 58.dp else 42.dp)
                        .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                        .background(if (active) Color(0xFFEAB98F) else Color(0xFFE7E2DC))
                        .border(1.dp, if (active) Color(0xFFC98F6A) else AdventurePalette.border, RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 8.dp, bottomEnd = 8.dp)),
                )
            }
        }
        Box(
            modifier = Modifier
                .width(142.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFEAB98F))
                .border(1.dp, Color(0xFFC98F6A), RoundedCornerShape(18.dp)),
        )
    }
}

@Composable
internal fun PersianNumeralCard(value: Int, quantityLabel: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().semantics { contentDescription = "عدد ${value.toPersianDigits()}؛ $quantityLabel" },
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.softBlue),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(value.toPersianDigits(), fontSize = 62.sp, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark)
            Text(quantityLabel, style = MaterialTheme.typography.titleSmall, color = AdventurePalette.ink)
        }
    }
}

@Composable
private fun NumberChoiceRow(values: List<Int>, selected: Int, enabled: Boolean, onChoose: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        values.forEach { value ->
            val isSelected = selected == value
            OutlinedButton(
                onClick = { onChoose(value) },
                enabled = enabled,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .semantics {
                        contentDescription = "عدد ${value.toPersianDigits()}"
                        stateDescription = if (isSelected) "انتخاب شده" else "انتخاب نشده"
                    },
                border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) AdventurePalette.teal else AdventurePalette.border),
                shape = RoundedCornerShape(15.dp),
            ) {
                Text(value.toPersianDigits(), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FeedbackNotice(message: String, success: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (success) AdventurePalette.softGreen else AdventurePalette.softOrange,
        shape = RoundedCornerShape(15.dp),
    ) {
        Text(
            message,
            modifier = Modifier.padding(12.dp),
            color = AdventurePalette.ink,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

private fun evaluateUniqueTouchSet(expectedIds: List<String>, touchedIds: List<String>): EvaluationResult =
    ActivityAnswerEvaluator.evaluate(
        expected = ExpectedAnswer.UniqueIds(expectedIds.toSet()),
        response = ActivityResponse.OrderedIds(touchedIds),
    )

private fun evaluateSelectedTotal(expected: Int, selected: Int): EvaluationResult =
    if (selected < 0) EvaluationResult.INCOMPLETE
    else ActivityAnswerEvaluator.evaluate(
        expected = ExpectedAnswer.NumericValue(setOf(expected)),
        response = ActivityResponse.NumericValue(selected),
    )
