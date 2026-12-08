@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mathadventure.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.ui.theme.AdventurePalette

@Composable
internal fun SubtractionStoryStageContent() {
    ImageArtwork(
        resource = com.mathadventure.app.R.drawable.world_counting_garden,
        description = "باغی که مهره‌های بازی در آن قرار دارند",
        modifier = Modifier.fillMaxWidth().heightIn(min = 132.dp),
    )
    Text("مأموریت سبد مهره‌ها", style = MaterialTheme.typography.titleLarge, color = AdventurePalette.tealDark)
    Text(
        "سه مهره در سینی است. یکی از مهره‌ها باید کنار گذاشته شود. با هم کشف می‌کنیم چند مهره در سینی می‌ماند.",
        style = MaterialTheme.typography.bodyMedium,
        color = AdventurePalette.ink,
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.softOrange,
        shape = RoundedCornerShape(15.dp),
    ) {
        Text(
            "عجله لازم نیست؛ مهره‌ها را می‌توانی یکی‌یکی جابه‌جا کنی.",
            modifier = Modifier.padding(12.dp),
            color = AdventurePalette.ink,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
internal fun SubtractionHandsOnStageContent(
    answer: Int,
    draft: String?,
    onDraftChanged: (String) -> Unit,
    onSubmit: (Int) -> Unit,
) {
    Text(
        "سه مهره را ببین و فقط یکی را بردار.",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = AdventurePalette.tealDark,
        textAlign = TextAlign.Center,
    )
    Text(
        "وقتی یک مهره را به بخش برداشته‌شده بردی، مهره‌های باقی‌مانده را بررسی کن.",
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    RemoveObjectsBoard(
        totalCount = 3,
        removedCount = 1,
        objectAssetId = "bead.teal",
        enabled = answer != 2,
        initialDraft = draft,
        onDraftChanged = onDraftChanged,
        onSubmitNumber = onSubmit,
    )
    if (answer == 2) {
        FeedbackNotice("درست است؛ از سه مهره، یکی برداشته شد و دو مهره ماند.", success = true)
    }
}

@Composable
internal fun SubtractionVisualModelStageContent(
    answer: Int,
    wrongAttempts: Int,
    onChoose: (Int) -> Unit,
) {
    Text("به دو گروه نگاه کن.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark)
    Text(
        "چهار مهره بودند. دو مهره در بخش برداشته‌شده‌اند و دو مهره در سینی مانده‌اند.",
        color = AdventurePalette.ink,
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StaticBeadGroup(label = "برداشته‌شده", count = 2, modifier = Modifier.weight(1f))
        StaticBeadGroup(label = "باقی‌مانده", count = 2, modifier = Modifier.weight(1f))
    }
    Text("چند مهره در سینی مانده است؟", style = MaterialTheme.typography.titleSmall, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
    NumberChoiceRow(
        values = listOf(1, 2, 3),
        selected = answer,
        enabled = answer != 2,
        onChoose = onChoose,
    )
    when {
        answer == 2 -> FeedbackNotice("آفرین؛ دو مهره در سینی باقی مانده است.", success = true)
        answer > 0 -> FeedbackNotice("فقط مهره‌های بخش «باقی‌مانده» را بشمار.", success = false)
    }
    if (wrongAttempts > 0) {
        Text("می‌توانی دوباره نگاه کنی و پاسخ را تغییر بدهی.", color = AdventurePalette.muted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun StaticBeadGroup(label: String, count: Int, modifier: Modifier = Modifier) {
    val countLabel = count.toPersianDigits()
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "$label؛ $countLabel مهره"
        },
        color = if (label == "باقی‌مانده") AdventurePalette.softGreen else AdventurePalette.softOrange,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(label, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                repeat(count) { index ->
                    CountableToken(
                        objectOrdinal = index + 1,
                        assetId = "bead.teal",
                        objectNameFa = "مهرهٔ $label",
                        counted = false,
                        onTap = null,
                        modifier = Modifier.size(52.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun SubtractionLanguageStageContent() {
    Text("برای چیزی که دیدی، واژه پیدا کن.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark)
    Text(
        "وقتی یک شیء از گروه بیرون می‌رود، می‌گوییم «برداشته شد». چیزهایی که هنوز در گروه هستند، «باقی مانده‌اند».",
        color = AdventurePalette.ink,
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WordMeaningCard(word = "برداشته شد", meaning = "از گروه بیرون رفت", modifier = Modifier.weight(1f))
        WordMeaningCard(word = "باقی ماند", meaning = "هنوز در گروه است", modifier = Modifier.weight(1f))
    }
    Surface(modifier = Modifier.fillMaxWidth(), color = AdventurePalette.softBlue, shape = RoundedCornerShape(14.dp)) {
        Text(
            "در این بخش، با اشیا و واژه‌ها کار می‌کنیم؛ نماد رسمی تفریق هنوز وارد نشده است.",
            modifier = Modifier.padding(12.dp),
            color = AdventurePalette.ink,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun WordMeaningCard(word: String, meaning: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
        border = BorderStroke(1.dp, AdventurePalette.border),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(word, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(meaning, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun SubtractionGuidedPracticeStageContent(
    answer: Int,
    draft: String?,
    hintLevel: Int,
    onDraftChanged: (String) -> Unit,
    onSubmit: (Int) -> Unit,
    onRevealHint: () -> Unit,
) {
    Text(
        "پنج مهره در سینی است. دو مهره را کنار بگذار.",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = AdventurePalette.tealDark,
    )
    Text("بعد، مهره‌هایی را که در سینی مانده‌اند یکی‌یکی بشمار.", color = AdventurePalette.ink)
    RemoveObjectsBoard(
        totalCount = 5,
        removedCount = 2,
        objectAssetId = "token.default",
        enabled = answer != 3,
        initialDraft = draft,
        onDraftChanged = onDraftChanged,
        onSubmitNumber = onSubmit,
    )
    OutlinedButton(
        onClick = onRevealHint,
        enabled = hintLevel < 2 && answer != 3,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (hintLevel == 0) "راهنمایی می‌خواهم" else "راهنمایی بیشتر")
    }
    if (hintLevel > 0) {
        val hintLevelFa = hintLevel.toPersianDigits()
        Surface(modifier = Modifier.fillMaxWidth(), color = AdventurePalette.softOrange, shape = RoundedCornerShape(14.dp)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("راهنمای $hintLevelFa", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                Text(
                    if (hintLevel == 1) "اول تعداد مهره‌های آغازین را در ذهنت نگه دار."
                    else "دو مهره را به بخش برداشته‌شده ببر؛ سپس فقط مهره‌های مانده را بشمار.",
                    color = AdventurePalette.ink,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
    if (answer == 3) {
        FeedbackNotice("آفرین؛ پس از برداشتن دو مهره از پنج مهره، سه مهره باقی ماند.", success = true)
    }
}

@Composable
internal fun SubtractionTransferStageContent(
    answer: Int,
    draft: String?,
    onDraftChanged: (String) -> Unit,
    onSubmit: (Int) -> Unit,
) {
    Text("این بار در موقعیتی تازه امتحان کن.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark)
    Text("چهار مهره روی میز بود. دو مهره برداشته شد؛ چند مهره روی میز باقی می‌ماند؟", color = AdventurePalette.ink)
    RemoveObjectsBoard(
        totalCount = 4,
        removedCount = 2,
        objectAssetId = "bead.teal",
        enabled = answer != 2,
        initialDraft = draft,
        onDraftChanged = onDraftChanged,
        onSubmitNumber = onSubmit,
    )
    if (answer == 2) {
        FeedbackNotice("درست است؛ دو مهره از چهار مهره برداشته شد و دو مهره ماند.", success = true)
    }
}

@Composable
internal fun SubtractionEvidenceStageContent(
    foundationComplete: Boolean,
    visualComplete: Boolean,
    guidedComplete: Boolean,
    transferComplete: Boolean,
    visualWrongAttempts: Int,
    guidedHintLevel: Int,
) {
    val wrongAttemptsFa = visualWrongAttempts.toPersianDigits()
    val hintLevelFa = guidedHintLevel.toPersianDigits()
    Text("با هم ردّ تلاش‌هایت را مرور کنیم.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark)
    Text(
        "این پیش‌نمایش فقط فعالیت‌های انجام‌شده در همین اجرا را نشان می‌دهد؛ نتیجه به معنی تسلط قطعی نیست.",
        color = AdventurePalette.ink,
        style = MaterialTheme.typography.bodySmall,
    )
    SubtractionEvidenceItem("تجربهٔ عینی · برداشتن یک مهره از سه مهره", foundationComplete)
    SubtractionEvidenceItem("بازنمایی دیداری · تشخیص دو مهرهٔ باقی‌مانده", visualComplete)
    SubtractionEvidenceItem("تمرین هدایت‌شده · برداشتن دو مهره از پنج مهره", guidedComplete)
    SubtractionEvidenceItem("انتقال · برداشتن دو مهره از چهار مهره در موقعیت تازه", transferComplete)
    Text("تعداد پاسخ‌های نیازمند بازنگری در مدل دیداری: $wrongAttemptsFa", color = AdventurePalette.muted, style = MaterialTheme.typography.labelSmall)
    Text("راهنمایی‌های درخواستی در تمرین هدایت‌شده: $hintLevelFa", color = AdventurePalette.muted, style = MaterialTheme.typography.labelSmall)
    Surface(modifier = Modifier.fillMaxWidth(), color = AdventurePalette.softBlue, shape = RoundedCornerShape(14.dp)) {
        Text(
            "این پیش‌نمایش به نشست اصلی یا Room متصل نیست و چیزی را به پیشرفت ذخیره‌شده اضافه نمی‌کند.",
            modifier = Modifier.padding(12.dp),
            color = AdventurePalette.ink,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun SubtractionEvidenceItem(title: String, completed: Boolean) {
    val stateLabel = if (completed) "انجام شده" else "هنوز ثبت نشده"
    Surface(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            contentDescription = "$title؛ $stateLabel"
        },
        color = if (completed) AdventurePalette.softGreen else AdventurePalette.cream,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(11.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(if (completed) "✓" else "○", color = if (completed) AdventurePalette.tealDark else AdventurePalette.muted, fontWeight = FontWeight.Bold)
            Text(title, modifier = Modifier.weight(1f), color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
        }
    }
}
