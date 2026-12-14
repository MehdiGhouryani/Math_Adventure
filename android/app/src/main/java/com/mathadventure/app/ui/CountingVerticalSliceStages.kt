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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.runtime.LaunchedEffect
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
    scrollResetKey: Int = stageIndex,
    continueLabel: String,
    canContinue: Boolean,
    onExit: () -> Unit,
    onContinue: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    require(stageCount > 0 && stageIndex in 1..stageCount)
    val scrollState = rememberScrollState()
    LaunchedEffect(stageIndex, scrollResetKey) {
        scrollState.scrollTo(0)
    }
    Scaffold(
        containerColor = AdventurePalette.cream,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onExit, modifier = Modifier.height(48.dp)) {
                        Text("بازگشت")
                    }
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
                            .semantics {
                                contentDescription = "پیشرفت مرحلهٔ ${stageIndex.toPersianDigits()} از ${stageCount.toPersianDigits()}"
                            },
                        color = AdventurePalette.teal,
                        trackColor = AdventurePalette.softGreen,
                    )
                    Text(stageTitle, style = MaterialTheme.typography.titleMedium, color = AdventurePalette.ink)
                }
            }
        },
        bottomBar = {
            Surface(
                color = AdventurePalette.cream,
                tonalElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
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
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = AdventurePalette.muted,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        },
    ) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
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
internal fun VisualModelStageContent(answer: Int, onChoose: (Int) -> Unit) {
    Text("قاب پنج‌خانه‌ای و مدل انگشتان را با هم ببین.", style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
    Text(
        "هر خانه یک برگ را نشان می‌دهد و پنج انگشت هم همان مقدار را بازنمایی می‌کنند.",
        style = MaterialTheme.typography.bodyMedium,
        color = AdventurePalette.ink,
    )
    FiveFrame(filledCount = 5, assetId = "leaf.token")
    FingerModel(raisedFingers = 5)
    Text("این دو نمایش چه تعداد را نشان می‌دهند؟", style = MaterialTheme.typography.titleSmall, color = AdventurePalette.tealDark)
    NumberChoiceRow(values = listOf(4, 5, 6), selected = answer, enabled = answer != 5, onChoose = onChoose)
    when {
        answer == 5 -> FeedbackNotice("درست است؛ قاب و انگشتان هر دو مقدار پنج را نشان می‌دهند.", success = true)
        answer > 0 -> FeedbackNotice("خانه‌های پر و انگشتان را دوباره با هم مقایسه کن.", success = false)
    }
}

@Composable
internal fun SymbolStageContent(answer: Int, onChoose: (Int) -> Unit) {
    Text("حالا مقدار را به نماد عددی پیوند بده.", style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
    Text(
        "به پنج برگ در قاب نگاه کن؛ کدام عدد نام تعداد کل این مجموعه است؟",
        style = MaterialTheme.typography.bodyMedium,
        color = AdventurePalette.ink,
    )
    FiveFrame(filledCount = 5, assetId = "leaf.token")
    NumberChoiceRow(values = listOf(4, 5, 6), selected = answer, enabled = answer != 5, onChoose = onChoose)
    when {
        answer == 5 -> {
            FeedbackNotice("آفرین؛ نماد ۵ تعداد پنج برگ را نشان می‌دهد.", success = true)
            PersianNumeralCard(value = 5, quantityLabel = "پنج برگ در همه")
        }
        answer > 0 -> FeedbackNotice("تعداد برگ‌ها را دوباره ببین و نماد مناسب را پیدا کن.", success = false)
    }
}

@Composable
internal fun GuidedPracticeStageContent(
    answer: Int,
    hintLevel: Int,
    onChoose: (Int) -> Unit,
    onRevealHint: () -> Unit,
) {
    Text("با یک نگاه، چند مهره می‌بینی؟", style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
    Text(
        "به چیدمان سه‌تایی نگاه کن و تعداد را انتخاب کن؛ لازم نیست مهره‌ها را لمس کنی یا برای پاسخ عجله داشته باشی.",
        style = MaterialTheme.typography.bodyMedium,
        color = AdventurePalette.ink,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { index ->
            CountableToken(
                objectOrdinal = index + 1,
                assetId = "bead.teal",
                objectNameFa = "مهره",
                counted = false,
                onTap = null,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
    NumberChoiceRow(values = listOf(2, 3, 4), selected = answer, enabled = answer != 3, onChoose = onChoose)
    when {
        answer == 3 -> FeedbackNotice("درست است؛ سه مهره را یک‌جا تشخیص دادی.", success = true)
        answer > 0 -> FeedbackNotice("به چیدمان کلی نگاه کن؛ چند مهره کنار هم می‌بینی؟", success = false)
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
                    if (hintLevel == 1) "به شکل کلی چیدمان نگاه کن."
                    else "سه مهره یک گروه کوچک می‌سازند؛ لازم نیست آن‌ها را یکی‌یکی بشماری.",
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
    onTap: (String) -> Unit,
) {
    Text("این بار برگ‌ها را بشمار.", style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
    Text(
        "برگ‌ها شکل و جای تازه‌ای دارند؛ روش شمارش همان است. هر برگ را فقط یک‌بار لمس کن؛ از هر برگی که دوست داری شروع کن.",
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
    Text("${countedIds.size.toPersianDigits()} از ${transferLeafIds.size.toPersianDigits()} برگ بررسی شده", style = MaterialTheme.typography.labelLarge, color = AdventurePalette.tealDark)
    CountedTray(countedIds.size, "برگ", "leaf.token")
    if (countedIds.size == transferLeafIds.size) {
        FeedbackNotice("همهٔ پنج برگ را دقیقاً یک‌بار شمردی؛ آفرین!", success = true)
    }
}

@Composable
internal fun EvidenceStageContent(
    countingTouchesComplete: Boolean,
    transferTouchesComplete: Boolean,
    visualModelComplete: Boolean,
    symbolMatchComplete: Boolean,
    guidedRecognitionComplete: Boolean,
    hintCount: Int,
    guidedWrongAttempts: Int,
) {
    Text("چه چیزهایی را در این پیش‌نمایش دیدیم؟", style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
    Text(
        "این کارت‌ها فقط رویدادهای همین اجرای آزمایشی را خلاصه می‌کنند؛ به پایگاه داده ذخیره نشده‌اند و به معنی تسلط قطعی نیستند.",
        style = MaterialTheme.typography.bodySmall,
        color = AdventurePalette.muted,
    )
    EvidenceItem(
        title = "CNT-001 · شمردن هر شیء یک‌بار",
        description = "دو موقعیت مستقل: چهار مهره در تجربهٔ عینی و پنج برگ در انتقال. هر دو باید کامل شوند.",
        complete = countingTouchesComplete && transferTouchesComplete,
    )
    EvidenceItem(
        title = "CNT-002 · انتخاب تعداد از بازنمایی دیداری",
        description = "پاسخ به پرسش تعداد کل با استفاده از قاب پنج‌خانه‌ای و مدل پنج انگشت.",
        complete = visualModelComplete,
    )
    EvidenceItem(
        title = "CNT-002 · پیوند مقدار با نماد ۵",
        description = "انتخاب نماد عددی پنج برای مجموعهٔ پنج‌تایی برگ‌ها.",
        complete = symbolMatchComplete,
    )
    EvidenceItem(
        title = "CNT-003 · تشخیص سریع مقدار کوچک",
        description = "یک چیدمان سه‌مهره‌ای برای انتخاب مقدار از روی نگاه کلی؛ بدون الزام به لمس تک‌تک مهره‌ها.",
        complete = guidedRecognitionComplete,
    )
    Surface(color = AdventurePalette.softBlue, shape = RoundedCornerShape(16.dp)) {
        Text(
            "راهنماهای استفاده‌شده: ${hintCount.toPersianDigits()} · انتخاب‌های نادرست در تشخیص سریع: ${guidedWrongAttempts.toPersianDigits()}",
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
