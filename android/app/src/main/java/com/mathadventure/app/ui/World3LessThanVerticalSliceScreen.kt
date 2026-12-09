package com.mathadventure.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.core.learning.StoryChoiceOption
import com.mathadventure.app.ui.theme.AdventurePalette

private const val WORLD3_LESS_THAN_STAGE_COUNT = 7
private const val LESS_THAN_A1 = "g1-world3-less-than-001-a1"
private const val LESS_THAN_A2 = "g1-world3-less-than-001-a2"
private const val LESS_THAN_A3 = "g1-world3-less-than-001-a3"
private const val LESS_THAN_A4 = "g1-world3-less-than-001-a4"

private val lessThanActivities = listOf(LESS_THAN_A1, LESS_THAN_A2, LESS_THAN_A3, LESS_THAN_A4)

private val lessThanModelChoices = listOf(
    "left_more" to "گروه سه‌تایی بیشتر است",
    "right_more" to "گروه شش‌تایی بیشتر است",
    "equal" to "دو گروه برابرند",
)

private val lessThanSymbolOptions = listOf(
    StoryChoiceOption(optionId = "less_than", labelFa = "۴ از ۷ کوچک‌تر است", visualType = "less_than"),
    StoryChoiceOption(optionId = "greater_than", labelFa = "۴ از ۷ بزرگ‌تر است", visualType = "greater_than"),
)

private val guidedLessThanOptions = listOf(
    StoryChoiceOption(optionId = "less_than", labelFa = "۲ از ۸ کوچک‌تر است", visualType = "less_than"),
    StoryChoiceOption(optionId = "greater_than", labelFa = "۲ از ۸ بزرگ‌تر است", visualType = "greater_than"),
)

private val transferLessThanOptions = listOf(
    StoryChoiceOption(optionId = "less_than", labelFa = "۳ از ۵ کوچک‌تر است", visualType = "less_than"),
    StoryChoiceOption(optionId = "greater_than", labelFa = "۳ از ۵ بزرگ‌تر است", visualType = "greater_than"),
)

/**
 * Page 82 QA preview: visual comparison first, then introduction of < beside previously learned >.
 * The Candidate remains Draft-only and this screen has no Room or Pilot Progress integration.
 */
@Composable
internal fun World3LessThanVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }
    var pairingDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var modelComparison by rememberSaveable { mutableStateOf<String?>(null) }
    var modelRelationChoice by rememberSaveable { mutableStateOf<String?>(null) }
    var symbolAnswer by rememberSaveable { mutableStateOf<String?>(null) }
    var guidedAnswer by rememberSaveable { mutableStateOf<String?>(null) }
    var transferAnswer by rememberSaveable { mutableStateOf<String?>(null) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var totalHintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongAttempts by rememberSaveable { mutableIntStateOf(0) }
    var completedActivityIds by rememberSaveable { mutableStateOf("") }

    val completedIds = completedActivityIds.split('|').filter(String::isNotBlank).toSet()
    val stageTitle = when (stageIndex) {
        1 -> "داستان و زمینه‌سازی"
        2 -> "دست‌ورزی با سه و شش"
        3 -> "مدل دیداری و جفت‌سازی"
        4 -> "معرفی نشانهٔ کوچک‌تر از"
        5 -> "تمرین هدایت‌شده"
        6 -> "انتقال به موقعیت تازه"
        else -> "مرور شواهد یادگیری"
    }
    val canContinue = when (stageIndex) {
        1 -> true
        2 -> handsOnAcknowledged
        3 -> modelRelationChoice == "right_more"
        4 -> symbolAnswer == "less_than"
        5 -> guidedAnswer == "less_than"
        6 -> transferAnswer == "less_than"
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
        lessonTitle = "نشانهٔ کوچک‌تر از را کشف کن",
        stageIndex = stageIndex,
        stageCount = WORLD3_LESS_THAN_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD3_LESS_THAN_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == WORLD3_LESS_THAN_STAGE_COUNT) {
                onExit()
            } else {
                stageIndex += 1
                hintLevel = 0
            }
        },
    ) {
        when (stageIndex) {
            1 -> LessThanStoryStage()
            2 -> LessThanHandsOnStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            3 -> LessThanVisualStage(
                pairingDraft = pairingDraft,
                modelComparison = modelComparison,
                selectedRelation = modelRelationChoice,
                hintLevel = hintLevel,
                onDraftChanged = {
                    pairingDraft = it
                    modelComparison = null
                    modelRelationChoice = null
                },
                onModelCompleted = { modelComparison = it },
                onSelectRelation = { relation ->
                    modelRelationChoice = relation
                    if (relation == "right_more") {
                        completeActivity(LESS_THAN_A1)
                    } else {
                        wrongAttempts += 1
                    }
                },
                onRevealHint = ::requestHint,
            )
            4 -> LessThanSymbolStage(
                answer = symbolAnswer,
                hintLevel = hintLevel,
                onSelect = { answer ->
                    symbolAnswer = answer
                    if (answer == "less_than") completeActivity(LESS_THAN_A2) else wrongAttempts += 1
                },
                onRevealHint = ::requestHint,
            )
            5 -> LessThanChoicePracticeStage(
                storyFa = "روی کارت سمت چپ عدد ۲ و روی کارت سمت راست عدد ۸ نوشته شده است.",
                questionFa = "کدام نشانه رابطهٔ ۲ و ۸ را درست نشان می‌دهد؟",
                options = guidedLessThanOptions,
                answer = guidedAnswer,
                hintLevel = hintLevel,
                firstHintFa = "دو عدد را از چپ به راست بخوان و مشخص کن کدام مقدار کوچک‌تر است.",
                secondHintFa = "دهانهٔ باز نشانه به مقدار بزرگ‌تر و نوک آن به مقدار کوچک‌تر اشاره می‌کند.",
                successText = "درست است؛ ۲ از ۸ کوچک‌تر است و نشانهٔ < این رابطه را نشان می‌دهد.",
                onSelect = { answer ->
                    guidedAnswer = answer
                    if (answer == "less_than") completeActivity(LESS_THAN_A3) else wrongAttempts += 1
                },
                onRevealHint = ::requestHint,
            )
            6 -> LessThanChoicePracticeStage(
                storyFa = "در سبد اول ۳ توپ و در سبد دوم ۵ توپ قرار دارد.",
                questionFa = "برای مقایسهٔ تعداد دو سبد، کدام نشانه درست است؟",
                options = transferLessThanOptions,
                answer = transferAnswer,
                hintLevel = hintLevel,
                firstHintFa = "این بار شکل مسئله عوض شده است؛ ابتدا مقدارهای دو سبد را مقایسه کن.",
                secondHintFa = "۳ کوچک‌تر از ۵ است؛ دهانهٔ باز باید رو به ۵ باشد.",
                successText = "آفرین؛ همان رابطه را در موقعیت تازه تشخیص دادی: ۳ از ۵ کوچک‌تر است.",
                onSelect = { answer ->
                    transferAnswer = answer
                    if (answer == "less_than") completeActivity(LESS_THAN_A4) else wrongAttempts += 1
                },
                onRevealHint = ::requestHint,
            )
            7 -> LessThanEvidenceStage(
                completedIds = completedIds,
                wrongAttempts = wrongAttempts,
                hintCount = totalHintCount,
            )
        }
    }
}

@Composable
private fun LessThanStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-compare-sets-001",
        modifier = Modifier.fillMaxWidth().height(176.dp),
        description = "دو گروه مهره برای مقایسه و شناخت نشانهٔ کوچک‌تر از",
    )
    MascotGuide(
        messageFa = "می‌دانیم کدام مقدار بیشتر است. حالا می‌خواهیم رابطه را از سمت چپ به راست بخوانیم و نشانهٔ تازه را بشناسیم.",
        descriptionFa = "راهنمای قطب‌نما کودک را برای شناخت نشانهٔ کوچک‌تر از آماده می‌کند",
    )
    Text(
        "ابتدا مقدار هر گروه را می‌بینیم و مقایسه می‌کنیم؛ بعد نشانهٔ مناسب را انتخاب می‌کنیم.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    LessThanInfoCard(
        text = "در این درس نشانهٔ < در کنار نشانهٔ > که پیش‌تر آموختی تمرین می‌شود. جهت خواندن رابطه از عدد سمت چپ به عدد سمت راست است.",
    )
}

@Composable
private fun LessThanHandsOnStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "با مهره‌های واقعی دو گروه بساز.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    StaticLessThanGroups()
    LessThanInfoCard(
        text = "روی میز سه مهره در یک گروه و شش مهره در گروه دیگر بچین. آن‌ها را یکی‌یکی جفت کن و ببین کدام گروه مهرهٔ بدون جفت دارد. این مرحله بیرون از برنامه است و پاسخ یا Attempt دیجیتال تولید نمی‌کند.",
    )
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
    ) {
        Text(if (acknowledged) "دست‌ورزی واقعی انجام شد" else "تمرین با مهره‌های واقعی را انجام دادم")
    }
}

@Composable
private fun StaticLessThanGroups() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StaticLessThanGroup(3, "گروه اول", Modifier.weight(1f))
        StaticLessThanGroup(6, "گروه دوم", Modifier.weight(1f))
    }
}

@Composable
private fun StaticLessThanGroup(count: Int, label: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = AdventurePalette.surface, shape = RoundedCornerShape(15.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(label, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(count) { CountingObjectToken("bead.teal", Modifier.size(22.dp)) }
            }
            Text(count.toPersianDigits(), color = AdventurePalette.muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun LessThanVisualStage(
    pairingDraft: String?,
    modelComparison: String?,
    selectedRelation: String?,
    hintLevel: Int,
    onDraftChanged: (String) -> Unit,
    onModelCompleted: (String) -> Unit,
    onSelectRelation: (String) -> Unit,
    onRevealHint: () -> Unit,
) {
    Text(
        "سه مهره را با شش مهره مقایسه کن.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "برای هر مهره در گروه اول یک جفت در گروه دوم پیدا کن.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    PairingBoard(
        leftLabel = "سه مهره",
        leftCount = 3,
        rightLabel = "شش مهره",
        rightCount = 6,
        assetId = "bead.teal",
        enabled = selectedRelation != "right_more",
        initialDraft = pairingDraft,
        onDraftChanged = onDraftChanged,
        onComplete = onModelCompleted,
    )
    if (modelComparison != null) {
        Text(
            "حالا با واژه‌ها رابطهٔ دو گروه را بیان کن.",
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.tealDark,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            lessThanModelChoices.forEach { (relation, label) ->
                val selected = selectedRelation == relation
                OutlinedButton(
                    onClick = { onSelectRelation(relation) },
                    enabled = selectedRelation != "right_more",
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
            "right_more" -> FeedbackNotice("درست است؛ گروه شش‌تایی مهرهٔ بیشتری دارد.", success = true)
            null -> Unit
            else -> FeedbackNotice("به مهره‌های بدون جفت نگاه کن؛ کدام گروه بیشتر است؟", success = false)
        }
    }
    LessThanHintPanel(
        hintLevel = hintLevel,
        firstHintFa = "برای هر مهرهٔ گروه سه‌تایی، یک جفت در گروه شش‌تایی پیدا کن.",
        secondHintFa = "پس از سه جفت، سه مهره در گروه شش‌تایی بدون جفت می‌مانند.",
        canReveal = selectedRelation != "right_more",
        onReveal = onRevealHint,
    )
}

@Composable
private fun LessThanSymbolStage(
    answer: String?,
    hintLevel: Int,
    onSelect: (String) -> Unit,
    onRevealHint: () -> Unit,
) {
    Text(
        "عدد ۴ در سمت چپ و عدد ۷ در سمت راست است.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "کدام نشانه نشان می‌دهد عدد سمت چپ از عدد سمت راست کوچک‌تر است؟",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    StoryChoiceBoard(
        storyFa = "روی کارت اول عدد ۴ و روی کارت دوم عدد ۷ نوشته شده است.",
        questionFa = "کدام نشانه رابطهٔ دو عدد را درست نشان می‌دهد؟",
        options = lessThanSymbolOptions,
        enabled = answer != "less_than",
        onSelect = onSelect,
    )
    when (answer) {
        "less_than" -> {
            FeedbackNotice(
                "درست است؛ ۴ از ۷ کوچک‌تر است. دهانهٔ باز نشانه رو به ۷ و نوک آن به ۴ اشاره می‌کند.",
                success = true,
            )
            LessThanInfoCard(
                text = "در نشانهٔ <، دهانهٔ باز به مقدار بزرگ‌تر و نوک به مقدار کوچک‌تر اشاره می‌کند.",
                success = true,
            )
        }
        null -> Unit
        else -> FeedbackNotice("دو مقدار را دوباره از چپ به راست بخوان و جهت دهانهٔ باز را بررسی کن.", success = false)
    }
    LessThanHintPanel(
        hintLevel = hintLevel,
        firstHintFa = "اول دو عدد را بخوان و مشخص کن کدام مقدار کوچک‌تر است.",
        secondHintFa = "۴ کوچک‌تر از ۷ است؛ دهانهٔ باز نشانه باید رو به ۷ باشد.",
        canReveal = answer != "less_than",
        onReveal = onRevealHint,
    )
}

@Composable
private fun LessThanChoicePracticeStage(
    storyFa: String,
    questionFa: String,
    options: List<StoryChoiceOption>,
    answer: String?,
    hintLevel: Int,
    firstHintFa: String,
    secondHintFa: String,
    successText: String,
    onSelect: (String) -> Unit,
    onRevealHint: () -> Unit,
) {
    StoryChoiceBoard(
        storyFa = storyFa,
        questionFa = questionFa,
        options = options,
        enabled = answer != "less_than",
        onSelect = onSelect,
    )
    when (answer) {
        "less_than" -> {
            FeedbackNotice(successText, success = true)
            LessThanInfoCard(
                text = "دهانهٔ باز نشانه به سمت مقدار بزرگ‌تر و نوک آن به سمت مقدار کوچک‌تر است.",
                success = true,
            )
        }
        null -> Unit
        else -> FeedbackNotice("مقدارها را از چپ به راست بخوان و دوباره نشانه را انتخاب کن.", success = false)
    }
    LessThanHintPanel(
        hintLevel = hintLevel,
        firstHintFa = firstHintFa,
        secondHintFa = secondHintFa,
        canReveal = answer != "less_than",
        onReveal = onRevealHint,
    )
}

@Composable
private fun LessThanEvidenceStage(
    completedIds: Set<String>,
    wrongAttempts: Int,
    hintCount: Int,
) {
    Text(
        "چهار فعالیت این درس را با هم مرور کنیم.",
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
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodySmall,
    )
    val labels = listOf(
        LESS_THAN_A1 to "مقایسهٔ دیداری سه مهره با شش مهره",
        LESS_THAN_A2 to "انتخاب نشانهٔ < برای چهار و هفت",
        LESS_THAN_A3 to "تمرین هدایت‌شدهٔ دو و هشت",
        LESS_THAN_A4 to "انتقال به موقعیت سه و پنج",
    )
    labels.forEachIndexed { index, pair ->
        val (id, label) = pair
        val complete = id in completedIds
        Surface(
            modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                contentDescription = "فعالیت ${(index + 1).toPersianDigits()}؛ " +
                    if (complete) "انجام شده" else "هنوز کامل نشده"
            },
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
                    Text("فعالیت ${(index + 1).toPersianDigits()}", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    Text(label, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
    LessThanInfoCard(
        text = "فعالیت‌های کامل‌شده: ${completedIds.intersect(lessThanActivities.toSet()).size.toPersianDigits()} از ۴ · پاسخ‌های نیازمند بازنگری: ${wrongAttempts.toPersianDigits()} · راهنمایی‌های درخواستی: ${hintCount.toPersianDigits()}",
    )
    LessThanInfoCard(
        text = "این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.",
    )
}

@Composable
private fun LessThanHintPanel(
    hintLevel: Int,
    firstHintFa: String,
    secondHintFa: String,
    canReveal: Boolean,
    onReveal: () -> Unit,
) {
    OutlinedButton(
        onClick = onReveal,
        enabled = canReveal && hintLevel < 2,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (hintLevel == 0) "راهنمایی می‌خواهم" else if (hintLevel == 1) "راهنمایی بیشتر" else "همهٔ راهنماها نمایش داده شد")
    }
    if (hintLevel > 0) {
        LessThanInfoCard(text = if (hintLevel == 1) firstHintFa else secondHintFa)
    }
}

@Composable
private fun LessThanInfoCard(
    text: String,
    success: Boolean = false,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (success) AdventurePalette.softGreen else AdventurePalette.softBlue,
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
