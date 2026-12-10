package com.mathadventure.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.ui.theme.AdventurePalette

private const val WORLD2_REMOVE_STAGE_COUNT = 7

/**
 * QA-only native preview for the World 2 Section 6 removal/remained lesson.
 *
 * The physical stage remains offline. Candidate interactions use the existing
 * RemoveObjectsBoard renderer and local saveable state only; no Pilot session,
 * Attempt, Room, Progress or Skill evidence is created.
 */
@Composable
internal fun World2RemoveVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }

    var visualDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var visualAnswer by rememberSaveable { mutableIntStateOf(-1) }

    var languageDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var languageAnswer by rememberSaveable { mutableIntStateOf(-1) }

    var guidedDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var guidedAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var guidedHintLevel by rememberSaveable { mutableIntStateOf(0) }

    var transferDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var transferAnswer by rememberSaveable { mutableIntStateOf(-1) }

    val visualComplete = visualAnswer == 3
    val languageComplete = languageAnswer == 3
    val guidedComplete = guidedAnswer == 1
    val transferComplete = transferAnswer == 0

    val stageTitle = when (stageIndex) {
        1 -> "داستان و موقعیت"
        2 -> "تجربهٔ عینی با اشیای واقعی"
        3 -> "بازنمایی دیداری"
        4 -> "زبان و بیان نتیجه"
        5 -> "تمرین هدایت‌شده"
        6 -> "انتقال یادگیری"
        else -> "مرور شواهد یادگیری"
    }

    val canContinue = when (stageIndex) {
        1, 7 -> true
        2 -> handsOnAcknowledged
        3 -> visualComplete
        4 -> languageComplete
        5 -> guidedComplete
        6 -> transferComplete
        else -> false
    }

    LessonStageScaffold(
        lessonTitle = "برداشتن و یافتن باقی‌مانده",
        stageIndex = stageIndex,
        stageCount = WORLD2_REMOVE_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD2_REMOVE_STAGE_COUNT) {
            "پایان پیش‌نمایش"
        } else {
            "ادامه ماجراجویی"
        },
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == WORLD2_REMOVE_STAGE_COUNT) onExit() else stageIndex += 1
        },
    ) {
        when (stageIndex) {
            1 -> RemoveStoryStage()
            2 -> RemovePhysicalHandsOnStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            3 -> RemovalCandidateStage(
                prompt = "پنج برگ در سینی است. دو برگ را بردار و فقط برگ‌هایی را که مانده‌اند بشمار.",
                totalCount = 5,
                removedCount = 2,
                objectAssetId = "leaf.token",
                objectNameFa = "برگ",
                expected = 3,
                answer = visualAnswer,
                draft = visualDraft,
                onDraftChanged = { visualDraft = it },
                onSubmit = { visualAnswer = it },
                successText = "درست است؛ از پنج برگ، دو برگ برداشته شد و سه برگ باقی ماند.",
            )
            4 -> RemovalCandidateStage(
                prompt = "چهار مهره در سینی است. یک مهره را بردار؛ چند مهره باقی می‌ماند؟",
                totalCount = 4,
                removedCount = 1,
                objectAssetId = "bead.teal",
                objectNameFa = "مهره",
                expected = 3,
                answer = languageAnswer,
                draft = languageDraft,
                onDraftChanged = { languageDraft = it },
                onSubmit = { languageAnswer = it },
                successText = "درست شمردی؛ سه مهره باقی مانده است.",
                noteFa = "با اشیا و واژه‌ها نتیجه را بیان کن؛ در این مرحله نماد رسمی تفریق یا الگوریتم آن وارد نمی‌شود.",
            )
            5 -> RemovalCandidateStage(
                prompt = "سه نشانگر در سینی است. دو نشانگر را بردار؛ چند نشانگر باقی می‌ماند؟",
                totalCount = 3,
                removedCount = 2,
                objectAssetId = "token.default",
                objectNameFa = "نشانگر",
                expected = 1,
                answer = guidedAnswer,
                draft = guidedDraft,
                onDraftChanged = { guidedDraft = it },
                onSubmit = { guidedAnswer = it },
                successText = "آفرین؛ از سه نشانگر، دو نشانگر برداشته شد و یک نشانگر باقی ماند.",
                hintLevel = guidedHintLevel,
                onRevealHint = { if (guidedHintLevel < 2) guidedHintLevel += 1 },
            )
            6 -> RemovalCandidateStage(
                prompt = "دو برگ روی سینی است. هر دو برگ را بردار؛ حالا چند برگ باقی مانده است؟",
                totalCount = 2,
                removedCount = 2,
                objectAssetId = "leaf.token",
                objectNameFa = "برگ",
                expected = 0,
                answer = transferAnswer,
                draft = transferDraft,
                onDraftChanged = { transferDraft = it },
                onSubmit = { transferAnswer = it },
                successText = "درست است؛ هیچ برگی در سینی نمانده و تعداد باقی‌مانده صفر است.",
                noteFa = "این مثالِ ۲−۲ فقط بسط محصول برای دیدن مجموعهٔ خالی است؛ صفحات ۳۸ و ۴۰ کتاب، درس مستقل صفر را مستقیماً آموزش نمی‌دهند.",
            )
            7 -> RemoveEvidenceStage(
                handsOnComplete = handsOnAcknowledged,
                visualComplete = visualComplete,
                languageComplete = languageComplete,
                guidedComplete = guidedComplete,
                transferComplete = transferComplete,
                guidedHintLevel = guidedHintLevel,
            )
        }
    }
}

@Composable
private fun RemoveStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-world2-remove-001",
        modifier = Modifier.fillMaxWidth().height(170.dp),
        description = "سبد برگ‌ها در اردوگاه",
    )
    Text(
        "مأموریت سبد برگ‌ها",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleLarge,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    MascotGuide(
        messageFa = "در اردوگاه پنج برگ در سبد داریم. دو برگ را برمی‌داریم؛ بیا ببینیم چند برگ در سبد می‌ماند.",
        descriptionFa = "راهنمای اردوگاه دربارهٔ برگ‌های باقی‌مانده توضیح می‌دهد.",
    )
    RemovalInfoCard(
        text = "وقتی چند برگ را از سبد برمی‌داریم، فقط برگ‌هایی را می‌شماریم که هنوز داخل سبد مانده‌اند.",
        background = AdventurePalette.softBlue,
    )
}

@Composable
private fun RemovePhysicalHandsOnStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "این مرحله را با اشیای واقعی انجام بده.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    PhysicalRemovalStep(number = "۱", text = "پنج برگ، مهره یا شیء کوچک واقعی را در یک سینی بگذار.")
    PhysicalRemovalStep(number = "۲", text = "دو شیء را با دست بردار و در ظرف کناری قرار بده.")
    PhysicalRemovalStep(number = "۳", text = "فقط اشیایی را که در سینی اصلی مانده‌اند، یکی‌یکی بشمار.")
    RemovalInfoCard(
        text = "اپ در این گام چیزی را جابه‌جا یا ثبت نمی‌کند؛ دست‌ورزی و مشاهدهٔ آموزگار بیرون از اپ انجام می‌شود.",
        background = AdventurePalette.softOrange,
    )
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (acknowledged) "تمرین عینی انجام شد" else "تمرین با اشیای واقعی را انجام دادم")
    }
    if (acknowledged) {
        FeedbackNotice("خوب است؛ دو شیء را جدا کردی و فقط باقی‌مانده را شمردی.", success = true)
    }
}

@Composable
private fun PhysicalRemovalStep(number: String, text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            contentDescription = "گام $number؛ $text"
        },
        color = AdventurePalette.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(34.dp),
                color = AdventurePalette.softGreen,
                shape = RoundedCornerShape(11.dp),
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Text(number, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                }
            }
            Text(text, color = AdventurePalette.ink, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun RemovalCandidateStage(
    prompt: String,
    totalCount: Int,
    removedCount: Int,
    objectAssetId: String,
    objectNameFa: String,
    expected: Int,
    answer: Int,
    draft: String?,
    onDraftChanged: (String) -> Unit,
    onSubmit: (Int) -> Unit,
    successText: String,
    hintLevel: Int = 0,
    onRevealHint: (() -> Unit)? = null,
    noteFa: String? = null,
) {
    Text(
        prompt,
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Text(
        "برای برداشتن، هر شیء را لمس کن. اگر اشتباه شد، می‌توانی آن را برگردانی یا چیدمان را بازنشانی کنی.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    RemoveObjectsBoard(
        totalCount = totalCount,
        removedCount = removedCount,
        objectAssetId = objectAssetId,
        objectNameFa = objectNameFa,
        enabled = answer != expected,
        initialDraft = draft,
        onDraftChanged = onDraftChanged,
        onSubmitNumber = onSubmit,
    )
    if (onRevealHint != null) {
        OutlinedButton(
            onClick = onRevealHint,
            enabled = answer != expected && hintLevel < 2,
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
            1 -> RemovalInfoCard(
                text = "اول تعداد آغازین را در ذهنت نگه دار؛ بعد اشیایی را که برداشته‌ای جدا ببین.",
                background = AdventurePalette.softOrange,
            )
            2 -> RemovalInfoCard(
                text = "دو نشانگر را کنار بگذار؛ سپس فقط نشانگری را که در سینی مانده است بشمار.",
                background = AdventurePalette.softOrange,
            )
        }
    }
    if (answer == expected) {
        FeedbackNotice(successText, success = true)
    } else if (answer >= 0) {
        FeedbackNotice("دوباره به سینی اصلی نگاه کن و فقط اشیای باقی‌مانده را بشمار.", success = false)
    }
    if (noteFa != null) {
        RemovalInfoCard(text = noteFa, background = AdventurePalette.softBlue)
    }
}

@Composable
private fun RemoveEvidenceStage(
    handsOnComplete: Boolean,
    visualComplete: Boolean,
    languageComplete: Boolean,
    guidedComplete: Boolean,
    transferComplete: Boolean,
    guidedHintLevel: Int,
) {
    Text(
        "با هم ردّ تلاش‌هایت را مرور کنیم.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Text(
        "این خلاصه فقط وضعیت همین پیش‌نمایش را نشان می‌دهد؛ نمره، Attempt ذخیره‌شده یا برچسب تسلط تولید نمی‌کند.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodySmall,
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    RemovalEvidenceRow("تجربهٔ عینی با پنج شیء واقعی", handsOnComplete)
    RemovalEvidenceRow("بازنمایی دیداری؛ برداشتن دو برگ از پنج برگ", visualComplete)
    RemovalEvidenceRow("بیان نتیجه؛ برداشتن یک مهره از چهار مهره", languageComplete)
    RemovalEvidenceRow("تمرین هدایت‌شده؛ برداشتن دو نشانگر از سه نشانگر", guidedComplete)
    RemovalEvidenceRow("انتقال؛ خالی‌شدن سینی با برداشتن هر دو برگ", transferComplete)
    Text(
        "راهنمایی‌های استفاده‌شده در تمرین هدایت‌شده: \${guidedHintLevel.toPersianDigits()} از ۲",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        style = MaterialTheme.typography.labelSmall,
        textAlign = TextAlign.Center,
    )
    RemovalInfoCard(
        text = "صفر در تمرین پایانی یعنی هیچ شیئی در سینی نمانده است؛ یک پاسخ درست در این مثال به‌تنهایی نشانهٔ تسلط پایدار بر مفهوم صفر نیست.",
        background = AdventurePalette.softBlue,
    )
}

@Composable
private fun RemovalEvidenceRow(label: String, complete: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (complete) AdventurePalette.softGreen else AdventurePalette.softOrange,
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
            Text(
                if (complete) "انجام شد" else "بازمانده",
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun RemovalInfoCard(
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
