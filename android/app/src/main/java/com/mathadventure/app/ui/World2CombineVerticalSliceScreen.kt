package com.mathadventure.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.mergeDescendants
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.core.learning.StoryChoiceOption
import com.mathadventure.app.ui.theme.AdventurePalette

private const val WORLD2_COMBINE_STAGE_COUNT = 7

private val world2CombineStoryOptions = listOf(
    StoryChoiceOption("combine", "یک گروه به گروه دیگر پیوست", "combine"),
    StoryChoiceOption("remove", "یک عضو از گروه برداشته شد", "remove"),
)

/**
 * QA-only native preview for the Section 6 composition lesson.
 *
 * It follows the authored seven-stage map, reuses the existing Compose boards,
 * and keeps physical manipulation separate from scored/digital interaction.
 * It does not create a Pilot session or write Room, Progress, Attempt or Skill evidence.
 */
@Composable
internal fun World2CombineVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }

    var visualSubStep by rememberSaveable { mutableIntStateOf(1) }
    var visualDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var visualSubmittedCount by rememberSaveable { mutableIntStateOf(-1) }
    var visualAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var visualStoryAnswer by rememberSaveable { mutableStateOf("") }
    var visualWrongAttempts by rememberSaveable { mutableIntStateOf(0) }

    var languageDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var languageSubmittedCount by rememberSaveable { mutableIntStateOf(-1) }
    var languageAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var languageWrongAttempts by rememberSaveable { mutableIntStateOf(0) }

    var guidedDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var guidedSubmittedCount by rememberSaveable { mutableIntStateOf(-1) }
    var guidedAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var guidedHintLevel by rememberSaveable { mutableIntStateOf(0) }
    var guidedWrongAttempts by rememberSaveable { mutableIntStateOf(0) }

    var transferAcknowledged by rememberSaveable { mutableStateOf(false) }

    val visualCombineComplete = visualSubStep == 2 && visualAnswer == 3
    val visualStoryComplete = visualStoryAnswer == "combine"
    val languageComplete = languageAnswer == 3
    val guidedComplete = guidedAnswer == 4

    val stageTitle = when (stageIndex) {
        1 -> "داستان و موقعیت"
        2 -> "تجربهٔ عینی با اشیای واقعی"
        3 -> "بازنمایی دیداری"
        4 -> "زبان و بیان نتیجه"
        5 -> "تمرین هدایت‌شده"
        6 -> "انتقال عینی بیرون از اپ"
        else -> "مرور شواهد یادگیری"
    }

    val canContinue = when (stageIndex) {
        1, 7 -> true
        2 -> handsOnAcknowledged
        3 -> visualCombineComplete && visualStoryComplete
        4 -> languageComplete
        5 -> guidedComplete
        6 -> transferAcknowledged
        else -> false
    }

    LessonStageScaffold(
        lessonTitle = "دو گروه را با هم ترکیب کن",
        stageIndex = stageIndex,
        stageCount = WORLD2_COMBINE_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD2_COMBINE_STAGE_COUNT) {
            "پایان پیش‌نمایش"
        } else {
            "ادامه ماجراجویی"
        },
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == WORLD2_COMBINE_STAGE_COUNT) onExit() else stageIndex += 1
        },
    ) {
        when (stageIndex) {
            1 -> CombineStoryStage()
            2 -> CombinePhysicalHandsOnStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            3 -> {
                if (visualSubStep == 1) {
                    CombineNumberCandidate(
                        prompt = "دو برگ و یک برگ دیگر را کنار هم بگذار؛ روی هم چند برگ می‌شود؟",
                        firstCount = 2,
                        secondCount = 1,
                        assetId = "leaf.token",
                        expected = 3,
                        answer = visualAnswer,
                        submittedCount = visualSubmittedCount,
                        draft = visualDraft,
                        options = listOf(2, 3, 4),
                        onDraftChanged = {
                            visualDraft = it
                            visualSubmittedCount = -1
                            visualAnswer = -1
                        },
                        onSubmit = { visualSubmittedCount = it },
                        onChoose = {
                            visualAnswer = it
                            if (it == 3) {
                                visualSubStep = 2
                            } else {
                                visualWrongAttempts += 1
                            }
                        },
                    )
                } else {
                    Text(
                        "در اردوگاه، دو پرنده کنار چادر بودند و یک پرندهٔ دیگر به آن‌ها پیوست.",
                        modifier = Modifier.fillMaxWidth(),
                        color = AdventurePalette.ink,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "کدام تصویر با این داستان جور است؟",
                        modifier = Modifier.fillMaxWidth(),
                        color = AdventurePalette.tealDark,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    StoryChoiceBoard(
                        storyFa = "دو پرنده کنار چادر بودند؛ یک پرندهٔ دیگر به آن‌ها پیوست.",
                        questionFa = "کدام تصویر با این داستان جور است؟",
                        options = world2CombineStoryOptions,
                        enabled = visualStoryAnswer != "combine",
                        showPromptText = false,
                        onSelect = {
                            visualStoryAnswer = it
                            if (it != "combine") visualWrongAttempts += 1
                        },
                    )
                    when (visualStoryAnswer) {
                        "combine" -> FeedbackNotice(
                            "درست است؛ پرندهٔ تازه به گروه پیوست و گروه بزرگ‌تر شد.",
                            success = true,
                        )
                        "remove" -> FeedbackNotice(
                            "این بار چیزی برداشته نشد؛ یک پرنده به گروه پیوست.",
                            success = false,
                        )
                    }
                }
            }
            4 -> CombineNumberCandidate(
                prompt = "یک مهره را با دو مهرهٔ دیگر ترکیب کن؛ روی هم چند مهره می‌شود؟",
                firstCount = 1,
                secondCount = 2,
                assetId = "token.default",
                expected = 3,
                answer = languageAnswer,
                submittedCount = languageSubmittedCount,
                draft = languageDraft,
                options = listOf(2, 3, 4),
                onDraftChanged = {
                    languageDraft = it
                    languageSubmittedCount = -1
                    languageAnswer = -1
                },
                onSubmit = { languageSubmittedCount = it },
                onChoose = {
                    languageAnswer = it
                    if (it != 3) languageWrongAttempts += 1
                },
            )
            5 -> {
                CombineNumberCandidate(
                    prompt = "یک مهره را با سه مهرهٔ دیگر در سینی مشترک بگذار؛ چند مهره می‌شود؟",
                    firstCount = 1,
                    secondCount = 3,
                    assetId = "bead.teal",
                    expected = 4,
                    answer = guidedAnswer,
                    submittedCount = guidedSubmittedCount,
                    draft = guidedDraft,
                    options = listOf(3, 4, 5),
                    onDraftChanged = {
                        guidedDraft = it
                        guidedSubmittedCount = -1
                        guidedAnswer = -1
                    },
                    onSubmit = { guidedSubmittedCount = it },
                    onChoose = {
                        guidedAnswer = it
                        if (it != 4) guidedWrongAttempts += 1
                    },
                )
                OutlinedButton(
                    onClick = { if (guidedHintLevel < 2) guidedHintLevel += 1 },
                    enabled = !guidedComplete && guidedHintLevel < 2,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(
                        when (guidedHintLevel) {
                            0 -> "راهنمایی می‌خواهم"
                            1 -> "راهنمایی بیشتر"
                            else -> "همهٔ راهنماها نمایش داده شد"
                        },
                    )
                }
                when (guidedHintLevel) {
                    1 -> CombineHintCard(
                        hintFa = "اول مهره‌های هر گروه را جداگانه بشمار؛ بعد دو گروه را با هم ببین.",
                    )
                    2 -> CombineHintCard(
                        hintFa = "یک گروه یک مهره دارد و گروه دیگر سه مهره؛ همه را فقط یک‌بار بشمار.",
                    )
                }
            }
            6 -> CombinePhysicalTransferStage(
                acknowledged = transferAcknowledged,
                onAcknowledge = { transferAcknowledged = true },
            )
            7 -> CombineEvidenceStage(
                visualCombineComplete = visualCombineComplete,
                visualStoryComplete = visualStoryComplete,
                languageComplete = languageComplete,
                guidedComplete = guidedComplete,
                handsOnAcknowledged = handsOnAcknowledged,
                transferAcknowledged = transferAcknowledged,
                wrongAttempts = visualWrongAttempts + languageWrongAttempts + guidedWrongAttempts,
                hintCount = guidedHintLevel,
            )
        }
    }
}

@Composable
private fun CombineStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-world2-combine-001",
        modifier = Modifier.fillMaxWidth().height(170.dp),
        description = "صحنهٔ اردوگاه عددها و گروهی از پرنده‌ها کنار چادر",
    )
    MascotGuide(
        messageFa = "دو پرنده کنار چادر هستند. یک دوست تازه به آن‌ها می‌پیوندد!",
        descriptionFa = "راهنمای قطب‌نما داستان پیوستن یک عضو به گروه را معرفی می‌کند",
    )
    Text(
        "بیا ببینیم وقتی دو گروه کنار هم قرار می‌گیرند، چندتا می‌شوند.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    CombineInfoCard(
        text = "در این ماجراجویی، «پیوستن» را از «برداشتن» جدا می‌کنیم.",
    )
}

@Composable
private fun CombinePhysicalHandsOnStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "دو گروه واقعی از مهره یا برگ بساز.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PhysicalGroupCard(
            label = "گروه اول",
            count = 2,
            modifier = Modifier.weight(1f),
        )
        PhysicalGroupCard(
            label = "گروه دوم",
            count = 1,
            modifier = Modifier.weight(1f),
        )
    }
    Text(
        "حالا هر دو گروه را در یک سینی بگذار. با دست خودت همه را یکی‌یکی بشمار.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    CombineInfoCard(
        text = "این مرحله با اشیای واقعی انجام می‌شود؛ لمس شکل‌های روی صفحه جای دست‌ورزی را نمی‌گیرد و پاسخ یا امتیاز دیجیتال ثبت نمی‌شود.",
    )
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (acknowledged) "دست‌ورزی واقعی انجام شد" else "تمرین با اشیای واقعی را انجام دادم")
    }
}

@Composable
private fun CombineNumberCandidate(
    prompt: String,
    firstCount: Int,
    secondCount: Int,
    assetId: String,
    expected: Int,
    answer: Int,
    submittedCount: Int,
    draft: String?,
    options: List<Int>,
    onDraftChanged: (String) -> Unit,
    onSubmit: (Int) -> Unit,
    onChoose: (Int) -> Unit,
) {
    Text(
        prompt,
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
    )
    CombineGroupsBoard(
        firstCount = firstCount,
        secondCount = secondCount,
        objectAssetId = assetId,
        enabled = submittedCount < 0,
        initialDraft = draft,
        onDraftChanged = onDraftChanged,
        onSubmitNumber = onSubmit,
    )
    if (submittedCount >= 0) {
        Text(
            "حالا تعداد کل را انتخاب کن.",
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.ink,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
        NumberChoiceRow(
            values = options,
            selected = answer,
            enabled = answer != expected,
            onChoose = onChoose,
        )
        when {
            answer == expected -> FeedbackNotice(
                "آفرین؛ همهٔ مهره‌ها را در یک گروه شمردی.",
                success = true,
            )
            answer >= 0 -> FeedbackNotice(
                "دو گروه را یکی‌یکی بشمار؛ هیچ مهره‌ای را جا نینداز و دوبار نشمار.",
                success = false,
            )
        }
    }
}

@Composable
private fun CombinePhysicalTransferStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "حالا در یک موقعیت تازه دو گروه واقعی بساز.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PhysicalGroupCard(label = "مهره‌های آبی", count = 2, modifier = Modifier.weight(1f))
        PhysicalGroupCard(label = "مهره‌های زرد", count = 2, modifier = Modifier.weight(1f))
    }
    Text(
        "دو گروه را با هم بگذار و با صدای بلند بگو چطور تعداد کل را پیدا کردی.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    CombineInfoCard(
        text = "این انتقال بیرون از اپ انجام می‌شود. تأیید انجام آن فقط یادآوری فعالیت است، نه Attempt یا امتیاز دیجیتال.",
    )
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (acknowledged) "انتقال عینی انجام شد" else "تمرین تازه با اشیای واقعی را انجام دادم")
    }
}

@Composable
private fun CombineEvidenceStage(
    visualCombineComplete: Boolean,
    visualStoryComplete: Boolean,
    languageComplete: Boolean,
    guidedComplete: Boolean,
    handsOnAcknowledged: Boolean,
    transferAcknowledged: Boolean,
    wrongAttempts: Int,
    hintCount: Int,
) {
    Text(
        "بیا ببینیم کدام بخش‌های ماجراجویی را انجام دادی.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
    )
    EvidenceStatusRow("ترکیب دو گروه در تصویر", visualCombineComplete)
    EvidenceStatusRow("تشخیص داستانِ پیوستن", visualStoryComplete)
    EvidenceStatusRow("پیدا کردن تعداد کل در مدل تازه", languageComplete)
    EvidenceStatusRow("تمرین هدایت‌شدهٔ ترکیب", guidedComplete)
    EvidenceStatusRow("دست‌ورزی واقعی", handsOnAcknowledged)
    EvidenceStatusRow("انتقال با اشیای واقعی", transferAcknowledged)
    CombineInfoCard(
        text = "شواهد هر فعالیت جدا می‌مانند. این مرور به‌تنهایی برچسب تسلط یا نمرهٔ نهایی نمی‌سازد.",
    )
    Text(
        "تلاش‌های نیازمند بازبینی: ${wrongAttempts.toPersianDigits()}  ·  راهنمایی‌های دیده‌شده: ${hintCount.toPersianDigits()}",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.labelMedium,
    )
}

@Composable
private fun PhysicalGroupCard(
    label: String,
    count: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "$label، $count شیء برای دست‌ورزی واقعی"
        },
        color = AdventurePalette.softBlue,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Text(label, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                repeat(count) {
                    Surface(
                        modifier = Modifier.size(24.dp),
                        shape = CircleShape,
                        color = if (label.contains("زرد")) AdventurePalette.softOrange else AdventurePalette.softGreen,
                    ) {}
                }
            }
        }
    }
}

@Composable
private fun CombineInfoCard(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.softOrange,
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

@Composable
private fun EvidenceStatusRow(label: String, completed: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (completed) AdventurePalette.softGreen else AdventurePalette.softOrange,
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, color = AdventurePalette.ink, style = MaterialTheme.typography.bodyMedium)
            Text(
                if (completed) "انجام شد" else "نیازمند تمرین",
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun CombineHintCard(hintFa: String) {
    CombineInfoCard(hintFa)
}
