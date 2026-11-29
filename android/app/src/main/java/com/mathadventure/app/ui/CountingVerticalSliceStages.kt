package com.mathadventure.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.R
import com.mathadventure.app.ui.theme.AdventurePalette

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
internal fun StoryStageContent() {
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
internal fun HandsOnStageContent(countedIds: List<String>, onTap: (String) -> Unit) {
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
internal fun VisualModelStageContent() {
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
internal fun SymbolStageContent() {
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
internal fun GuidedPracticeStageContent(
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
internal fun TransferStageContent(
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
internal fun EvidenceStageContent(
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
internal fun EvidenceItem(title: String, description: String, complete: Boolean) {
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
