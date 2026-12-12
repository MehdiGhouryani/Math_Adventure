package com.mathadventure.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.ui.theme.AdventurePalette

private const val WORLD2_PATTERN_STAGE_COUNT = 7
private const val WORLD2_PATTERN_A1_ANSWER = "leaf"
private const val WORLD2_PATTERN_A2_ANSWER = "leaf"
private const val WORLD2_PATTERN_A3_ANSWER = "unit_star_heart_leaf"
private const val WORLD2_PATTERN_A4_ANSWER = "leaf|heart|heart|leaf|heart|heart"
private const val WORLD2_PATTERN_A5_ANSWER = "star"

private val world2PatternA3Labels = mapOf(
    "unit_star_heart_leaf" to "یک ستاره، سپس یک قلب، سپس یک برگ",
    "unit_star_leaf_heart" to "یک ستاره، سپس یک برگ، سپس یک قلب",
    "unit_heart_star_leaf" to "یک قلب، سپس یک ستاره، سپس یک برگ",
)

/**
 * QA-only native preview for the World 2 Section 6 repeating-pattern lesson.
 *
 * Physical card work stays offline. Digital Candidate interactions use local
 * saveable state only: no Pilot session, Attempt, Room, Progress or Skill evidence.
 */
@Composable
internal fun World2RepeatPatternVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }

    var visualSubStep by rememberSaveable { mutableIntStateOf(1) }
    var visualA1Answer by rememberSaveable { mutableStateOf("") }
    var visualA2Answer by rememberSaveable { mutableStateOf("") }

    var languageAnswer by rememberSaveable { mutableStateOf("") }

    var guidedDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var guidedAnswer by rememberSaveable { mutableStateOf("") }
    var guidedHintLevel by rememberSaveable { mutableIntStateOf(0) }

    var transferAnswer by rememberSaveable { mutableStateOf("") }

    val visualComplete =
        visualA1Answer == WORLD2_PATTERN_A1_ANSWER &&
            visualA2Answer == WORLD2_PATTERN_A2_ANSWER
    val languageComplete = languageAnswer == WORLD2_PATTERN_A3_ANSWER
    val guidedComplete = guidedAnswer == WORLD2_PATTERN_A4_ANSWER
    val transferComplete = transferAnswer == WORLD2_PATTERN_A5_ANSWER

    val stageTitle = when (stageIndex) {
        1 -> "داستان و موقعیت"
        2 -> "تجربهٔ عینی با کارت‌های واقعی"
        3 -> "بازنمایی دیداری الگو"
        4 -> "زبان و توصیف"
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
        lessonTitle = "الگوی تکراری",
        stageIndex = stageIndex,
        stageCount = WORLD2_PATTERN_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD2_PATTERN_STAGE_COUNT) {
            "پایان پیش‌نمایش"
        } else {
            "ادامه ماجراجویی"
        },
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == WORLD2_PATTERN_STAGE_COUNT) onExit() else stageIndex += 1
        },
    ) {
        when (stageIndex) {
            1 -> RepeatPatternStoryStage()
            2 -> RepeatPatternPhysicalStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            3 -> {
                if (visualSubStep == 1) {
                    Text(
                        "قلب و برگ یکی‌درمیان تکرار می‌شوند. بعد از آخرین قلب، کدام شکل می‌آید؟",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.titleMedium,
                        color = AdventurePalette.tealDark,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    PatternStrip(
                        sequence = listOf("heart", "leaf", "heart", "leaf", "heart"),
                        repeatingUnit = listOf("heart", "leaf"),
                    )
                    PatternChoiceBoard(
                        options = listOf("leaf", "star", "heart"),
                        enabled = visualA1Answer != WORLD2_PATTERN_A1_ANSWER,
                        onSelect = { visualA1Answer = it },
                        selectionKey = "w2-section06-repeat-pattern-a1",
                    )
                    when {
                        visualA1Answer == WORLD2_PATTERN_A1_ANSWER ->
                            FeedbackNotice("درست است؛ بعد از قلب، برگ می‌آید و ترتیب قلب، برگ دوباره تکرار می‌شود.", success = true)
                        visualA1Answer.isNotBlank() ->
                            FeedbackNotice("به دو شکل نخست با هم نگاه کن و همان ترتیب را ادامه بده.", success = false)
                    }
                    if (visualA1Answer == WORLD2_PATTERN_A1_ANSWER) {
                        OutlinedButton(
                            onClick = { visualSubStep = 2 },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("تمرین بعدی")
                        }
                    }
                } else {
                    Text(
                        "برگ، ستاره، ستاره؛ دوباره همان سه شکل می‌آیند. بعدی کدام است؟",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.titleMedium,
                        color = AdventurePalette.tealDark,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    PatternStrip(
                        sequence = listOf("leaf", "star", "star", "leaf", "star", "star"),
                        repeatingUnit = listOf("leaf", "star", "star"),
                    )
                    PatternChoiceBoard(
                        options = listOf("leaf", "star", "heart"),
                        enabled = visualA2Answer != WORLD2_PATTERN_A2_ANSWER,
                        onSelect = { visualA2Answer = it },
                        selectionKey = "w2-section06-repeat-pattern-a2",
                    )
                    when {
                        visualA2Answer == WORLD2_PATTERN_A2_ANSWER ->
                            FeedbackNotice("آفرین؛ واحد سه‌شکلیِ برگ، ستاره، ستاره را درست ادامه دادی.", success = true)
                        visualA2Answer.isNotBlank() ->
                            FeedbackNotice("سه شکل نخست را یک‌جا ببین؛ دو ستاره هر دو بخشی از واحد هستند.", success = false)
                    }
                }
            }
            4 -> {
                Text(
                    "کدام جمله ترتیب شکل‌های تکرارشونده را درست توصیف می‌کند؟",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleMedium,
                    color = AdventurePalette.tealDark,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                PatternStrip(
                    sequence = listOf("star", "heart", "leaf", "star", "heart", "leaf"),
                    repeatingUnit = listOf("star", "heart", "leaf"),
                )
                PatternChoiceBoard(
                    options = listOf(
                        "unit_star_heart_leaf",
                        "unit_star_leaf_heart",
                        "unit_heart_star_leaf",
                    ),
                    answerLabels = world2PatternA3Labels,
                    enabled = languageAnswer != WORLD2_PATTERN_A3_ANSWER,
                    onSelect = { languageAnswer = it },
                    selectionKey = "w2-section06-repeat-pattern-a3",
                )
                when {
                    languageComplete ->
                        FeedbackNotice("درست گفتی؛ جمله هم نام شکل‌ها و هم ترتیب آن‌ها را حفظ می‌کند.", success = true)
                    languageAnswer.isNotBlank() ->
                        FeedbackNotice("سه شکل نخست را به همان ترتیب نام ببر؛ جابه‌جایی ترتیب، جمله را عوض می‌کند.", success = false)
                }
            }
            5 -> {
                Text(
                    "واحد برگ، قلب، قلب را دو بار بساز تا شش جایگاه کامل شود.",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleMedium,
                    color = AdventurePalette.tealDark,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                PatternStrip(
                    sequence = listOf("leaf", "heart", "heart", "leaf", "heart"),
                    repeatingUnit = listOf("leaf", "heart", "heart"),
                )
                PatternConstructionBoard(
                    tiles = listOf("leaf", "heart", "heart", "leaf", "heart", "heart", "star"),
                    targetLength = 6,
                    enabled = !guidedComplete,
                    initialDraft = guidedDraft,
                    onDraftChanged = {
                        guidedDraft = it
                        guidedAnswer = ""
                    },
                    onComplete = { guidedAnswer = it },
                    selectionKey = "w2-section06-repeat-pattern-a4",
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
                    1 -> PatternInfoCard(
                        "سه شکل نخست یک واحد تکرار هستند؛ ترتیبشان را به خاطر بسپار.",
                        AdventurePalette.softOrange,
                    )
                    2 -> PatternInfoCard(
                        "واحد برگ، قلب، قلب را به همان ترتیب دوباره بچین تا شش جایگاه پر شود.",
                        AdventurePalette.softOrange,
                    )
                }
                when {
                    guidedComplete ->
                        FeedbackNotice("آفرین؛ دو چرخهٔ برگ، قلب، قلب را با ترتیب یکسان ساختی.", success = true)
                    guidedAnswer.isNotBlank() ->
                        FeedbackNotice("ترتیب شش جایگاه هنوز با دو واحد یکسان هماهنگ نیست؛ قطعه‌ها را بازبینی کن.", success = false)
                }
            }
            6 -> {
                Text(
                    "این بار ترتیب تازه‌ای داریم: قلب و ستاره یکی‌درمیان. بعد از آخرین قلب چه شکلی می‌آید؟",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleMedium,
                    color = AdventurePalette.tealDark,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                PatternStrip(
                    sequence = listOf("heart", "star", "heart", "star", "heart", "star", "heart"),
                    repeatingUnit = listOf("heart", "star"),
                )
                PatternChoiceBoard(
                    options = listOf("leaf", "star", "heart"),
                    enabled = transferAnswer != WORLD2_PATTERN_A5_ANSWER,
                    onSelect = { transferAnswer = it },
                    selectionKey = "w2-section06-repeat-pattern-a5",
                )
                when {
                    transferComplete ->
                        FeedbackNotice("درست است؛ الگوی دوتایی را با ترتیب تازه ادامه دادی.", success = true)
                    transferAnswer.isNotBlank() ->
                        FeedbackNotice("به دو شکل آغازین این مسیر برگرد؛ همین ترتیب دوباره می‌آید.", success = false)
                }
            }
            7 -> RepeatPatternEvidenceStage(
                handsOnComplete = handsOnAcknowledged,
                visualComplete = visualComplete,
                languageComplete = languageComplete,
                guidedComplete = guidedComplete,
                transferComplete = transferComplete,
                hintLevel = guidedHintLevel,
            )
        }
    }
}

@Composable
private fun RepeatPatternStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-world2-repeat-pattern-001",
        modifier = Modifier.fillMaxWidth().height(170.dp),
        description = "نشان‌های برگ، قلب و ستاره در مسیر اردوگاه",
    )
    Text(
        "نشان‌های مسیر اردوگاه",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleLarge,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    MascotGuide(
        messageFa = "در مسیر اردوگاه، نشان‌ها با یک ترتیب تکراری چیده شده‌اند. بیا کشف کنیم کدام شکل دوباره می‌آید.",
        descriptionFa = "راهنمای اردوگاه دربارهٔ نشان‌های تکرارشونده توضیح می‌دهد.",
    )
    PatternInfoCard(
        "به چند شکل اول نگاه کن؛ شاید همان ترتیب دوباره تکرار شود.",
        AdventurePalette.softBlue,
    )
}

@Composable
private fun RepeatPatternPhysicalStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "با کارت‌های واقعی الگو بساز.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    PatternPhysicalStep("۱", "کارت قلب و کارت برگ را روی میز بگذار.")
    PatternPhysicalStep("۲", "قلب و برگ را یکی‌درمیان بچین؛ ترتیب را عوض نکن.")
    PatternPhysicalStep("۳", "همین دو کارت را با همان ترتیب دوباره کنار هم بگذار.")
    PatternInfoCard(
        "این دست‌ورزی با کارت‌های واقعی و بیرون از اپ انجام می‌شود؛ هیچ Attempt یا امتیاز دیجیتالی ساخته نمی‌شود.",
        AdventurePalette.softOrange,
    )
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (acknowledged) "تمرین با کارت‌ها انجام شد" else "تمرین با کارت‌های واقعی را انجام دادم")
    }
    if (acknowledged) {
        FeedbackNotice("خوب چیدی؛ ترتیب قلب و برگ را حفظ کردی.", success = true)
    }
}

@Composable
private fun PatternPhysicalStep(number: String, text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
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
                color = AdventurePalette.softGreen,
                shape = RoundedCornerShape(11.dp),
            ) {
                Text(
                    number,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = AdventurePalette.tealDark,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(text, color = AdventurePalette.ink, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun RepeatPatternEvidenceStage(
    handsOnComplete: Boolean,
    visualComplete: Boolean,
    languageComplete: Boolean,
    guidedComplete: Boolean,
    transferComplete: Boolean,
    hintLevel: Int,
) {
    Text(
        "با هم مسیر ساخت و ادامهٔ الگو را مرور کنیم.",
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
    PatternEvidenceRow("تجربهٔ عینی با کارت‌های قلب و برگ", handsOnComplete)
    PatternEvidenceRow("تشخیص دیداری واحدهای دوتایی و سه‌تایی", visualComplete)
    PatternEvidenceRow("توصیف کلامی ترتیب ستاره، قلب و برگ", languageComplete)
    PatternEvidenceRow("ساخت دو چرخهٔ برگ، قلب، قلب", guidedComplete)
    PatternEvidenceRow("انتقال به الگوی دوتایی قلب و ستاره", transferComplete)
    Text(
        "راهنمایی‌های تمرین هدایت‌شده: ${hintLevel.toPersianDigits()} از ۲",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        style = MaterialTheme.typography.labelSmall,
        textAlign = TextAlign.Center,
    )
    PatternInfoCard(
        "یک پاسخ درست در این چند الگو به‌تنهایی نشانهٔ تسلط پایدار بر همهٔ الگوهای تکراری نیست.",
        AdventurePalette.softBlue,
    )
}

@Composable
private fun PatternEvidenceRow(label: String, complete: Boolean) {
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
                if (complete) "انجام شد" else "نیازمند انجام",
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun PatternInfoCard(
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
