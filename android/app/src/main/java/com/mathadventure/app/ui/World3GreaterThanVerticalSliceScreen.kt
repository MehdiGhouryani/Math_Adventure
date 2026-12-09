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

private const val WORLD3_GREATER_THAN_STAGE_COUNT = 7

private const val GREATER_A1 = "g1-world3-greater-than-001-a1"
private const val GREATER_A2 = "g1-world3-greater-than-001-a2"
private const val GREATER_A3 = "g1-world3-greater-than-001-a3"
private const val GREATER_A4 = "g1-world3-greater-than-001-a4"
private const val GREATER_A5 = "g1-world3-greater-than-001-a5"

private val greaterThanChoiceOptions = listOf(
    StoryChoiceOption(
        optionId = "greater_than",
        labelFa = "۵ از ۳ بیشتر است",
        visualType = "greater_than",
    ),
    StoryChoiceOption(
        optionId = "equal",
        labelFa = "۵ و ۳ برابرند",
        visualType = "equal",
    ),
)

private val guidedGreaterThanOptions = listOf(
    StoryChoiceOption(
        optionId = "greater_than",
        labelFa = "۷ از ۴ بیشتر است",
        visualType = "greater_than",
    ),
    StoryChoiceOption(
        optionId = "equal",
        labelFa = "۷ و ۴ برابرند",
        visualType = "equal",
    ),
)

private val transferGreaterThanOptions = listOf(
    StoryChoiceOption(
        optionId = "greater_than",
        labelFa = "۶ از ۲ بیشتر است",
        visualType = "greater_than",
    ),
    StoryChoiceOption(
        optionId = "equal",
        labelFa = "۶ و ۲ برابرند",
        visualType = "equal",
    ),
)

private val greaterThanActivities = listOf(
    GREATER_A1,
    GREATER_A2,
    GREATER_A3,
    GREATER_A4,
    GREATER_A5,
)

/**
 * Page 80 QA preview: comparison model -> review of = -> introduction of >.
 * The less-than symbol is intentionally absent from this lesson and its choices.
 * This screen is isolated from Pilot Pack, Room, Progress and Release.
 */
@Composable
internal fun World3GreaterThanVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }
    var pairingDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var modelComparison by rememberSaveable { mutableStateOf<String?>(null) }
    var modelRelationChoice by rememberSaveable { mutableStateOf<String?>(null) }
    var equalityAnswer by rememberSaveable { mutableStateOf<String?>(null) }
    var symbolAnswer by rememberSaveable { mutableStateOf<String?>(null) }
    var guidedAnswer by rememberSaveable { mutableStateOf<String?>(null) }
    var transferAnswer by rememberSaveable { mutableStateOf<String?>(null) }
    var languageSubStep by rememberSaveable { mutableIntStateOf(0) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var totalHintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongAttempts by rememberSaveable { mutableIntStateOf(0) }
    var completedActivityIds by rememberSaveable { mutableStateOf("") }

    val completedIds = completedActivityIds.split('|').filter(String::isNotBlank).toSet()
    val stageTitle = when (stageIndex) {
        1 -> "داستان و زمینه‌سازی"
        2 -> "دست‌ورزی با مهره‌های واقعی"
        3 -> "مدل دیداری و مقایسه"
        4 -> if (languageSubStep == 0) "مرور نشانهٔ مساوی" else "معرفی نشانهٔ بزرگ‌تر از"
        5 -> "تمرین هدایت‌شده"
        6 -> "انتقال به موقعیت تازه"
        else -> "مرور شواهد یادگیری"
    }
    val canContinue = when (stageIndex) {
        1 -> true
        2 -> handsOnAcknowledged
        3 -> modelRelationChoice == "right_more"
        4 -> if (languageSubStep == 0) equalityAnswer == "equal" else symbolAnswer == "greater_than"
        5 -> guidedAnswer == "greater_than"
        6 -> transferAnswer == "greater_than"
        7 -> true
        else -> false
    }
    val continueLabel = when {
        stageIndex == WORLD3_GREATER_THAN_STAGE_COUNT -> "پایان پیش‌نمایش"
        stageIndex == 4 && languageSubStep == 0 -> "حالا نشانهٔ > را بشناس"
        else -> "ادامه ماجراجویی"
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

    fun resetActivityState() {
        hintLevel = 0
        pairingDraft = null
        modelComparison = null
        modelRelationChoice = null
        equalityAnswer = null
        symbolAnswer = null
        guidedAnswer = null
        transferAnswer = null
    }

    LessonStageScaffold(
        lessonTitle = "نشانهٔ بزرگ‌تر از را کشف کن",
        stageIndex = stageIndex,
        stageCount = WORLD3_GREATER_THAN_STAGE_COUNT,
        stageTitle = stageTitle,
        scrollResetKey = stageIndex * 10 + languageSubStep,
        continueLabel = continueLabel,
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            when {
                stageIndex == WORLD3_GREATER_THAN_STAGE_COUNT -> onExit()
                stageIndex == 4 && languageSubStep == 0 -> {
                    languageSubStep = 1
                    hintLevel = 0
                    symbolAnswer = null
                }
                else -> {
                    stageIndex += 1
                    languageSubStep = 0
                    resetActivityState()
                }
            }
        },
    ) {
        when (stageIndex) {
            1 -> GreaterThanStoryStage()
            2 -> GreaterThanHandsOnStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            3 -> GreaterThanVisualStage(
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
                        completeActivity(GREATER_A1)
                    } else {
                        wrongAttempts += 1
                    }
                },
                onRevealHint = ::requestHint,
            )
            4 -> if (languageSubStep == 0) {
                GreaterThanEqualityReviewStage(
                    answer = equalityAnswer,
                    hintLevel = hintLevel,
                    onSelect = { answer ->
                        equalityAnswer = answer
                        if (answer == "equal") {
                            completeActivity(GREATER_A2)
                        } else {
                            wrongAttempts += 1
                        }
                    },
                    onRevealHint = ::requestHint,
                )
            } else {
                GreaterThanSymbolIntroductionStage(
                    answer = symbolAnswer,
                    hintLevel = hintLevel,
                    onSelect = { answer ->
                        symbolAnswer = answer
                        if (answer == "greater_than") {
                            completeActivity(GREATER_A3)
                        } else {
                            wrongAttempts += 1
                        }
                    },
                    onRevealHint = ::requestHint,
                )
            }
            5 -> GreaterThanChoicePracticeStage(
                storyFa = "در قفسهٔ اول ۷ کتاب و در قفسهٔ دوم ۴ کتاب است.",
                questionFa = "کدام نشانه رابطهٔ ۷ و ۴ را درست نشان می‌دهد؟",
                options = guidedGreaterThanOptions,
                answer = guidedAnswer,
                hintLevel = hintLevel,
                firstHintFa = "دو عدد را به ترتیب بخوان و مشخص کن کدام مقدار بیشتر است.",
                secondHintFa = "دهانهٔ باز نشانه به سمت مقدار بزرگ‌تر است و نوک آن به مقدار کوچک‌تر اشاره می‌کند.",
                successText = "درست است؛ ۷ از ۴ بیشتر است و نشانهٔ > این رابطه را نشان می‌دهد.",
                onSelect = { answer ->
                    guidedAnswer = answer
                    if (answer == "greater_than") {
                        completeActivity(GREATER_A4)
                    } else {
                        wrongAttempts += 1
                    }
                },
                onRevealHint = ::requestHint,
            )
            6 -> GreaterThanChoicePracticeStage(
                storyFa = "در جعبهٔ آبی ۶ نشان و در جعبهٔ سبز ۲ نشان است.",
                questionFa = "برای خواندن رابطهٔ تعداد دو جعبه، کدام نشانه مناسب است؟",
                options = transferGreaterThanOptions,
                answer = transferAnswer,
                hintLevel = hintLevel,
                firstHintFa = "این بار به زمینهٔ تازه توجه کن، اما رابطهٔ دو مقدار را بررسی کن.",
                secondHintFa = "۶ در سمت چپ و ۲ در سمت راست است؛ دهانهٔ باز باید به سمت مقدار بزرگ‌تر باشد.",
                successText = "آفرین؛ همان رابطه را در موقعیت تازه تشخیص دادی: ۶ از ۲ بیشتر است.",
                onSelect = { answer ->
                    transferAnswer = answer
                    if (answer == "greater_than") {
                        completeActivity(GREATER_A5)
                    } else {
                        wrongAttempts += 1
                    }
                },
                onRevealHint = ::requestHint,
            )
            7 -> GreaterThanEvidenceStage(
                completedIds = completedIds,
                wrongAttempts = wrongAttempts,
                hintCount = totalHintCount,
            )
        }
    }
}

@Composable
private fun GreaterThanStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-compare-sets-001",
        modifier = Modifier.fillMaxWidth().height(176.dp),
        description = "دو گروه مهره در صحنهٔ مقایسه؛ آماده برای کشف نشانهٔ بزرگ‌تر از",
    )
    MascotGuide(
        messageFa = "دیروز با واژه‌ها گفتیم کدام گروه بیشتر است. امروز می‌خواهیم رابطه را با یک نشانه نشان بدهیم.",
        descriptionFa = "راهنمای قطب‌نما کودک را برای کشف نشانهٔ بزرگ‌تر از آماده می‌کند",
    )
    Text(
        "اول مقدارها را می‌بینیم و مقایسه می‌کنیم؛ بعد نشانه را انتخاب می‌کنیم.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyMedium,
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    InfoPanel(
        text = "در این درس نشانهٔ > را در کنار نشانهٔ آشنای = می‌شناسیم. نشانهٔ دیگری هنوز وارد این تمرین نمی‌شود.",
        tone = InfoTone.NEUTRAL,
    )
}

@Composable
private fun GreaterThanHandsOnStage(
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        "با مهره‌های واقعی دو گروه بساز.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Text(
        "سه مهره در یک گروه و پنج مهره در گروه دیگر بچین. آن‌ها را یکی‌یکی جفت کن و دربارهٔ مهره‌های باقی‌مانده توضیح بده.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    StaticGreaterThanGroups()
    InfoPanel(
        text = "این دست‌ورزی با اشیای واقعی و بیرون از برنامه انجام می‌شود. تأیید انجام آن فقط برای عبور از مرحله است و پاسخ یا Attempt ریاضی ثبت نمی‌کند.",
        tone = InfoTone.WARNING,
    )
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
    ) {
        Text(if (acknowledged) "تمرین واقعی انجام شد" else "تمرین با مهره‌های واقعی را انجام دادم")
    }
}

@Composable
private fun StaticGreaterThanGroups() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf("گروه اول" to 3, "گروه دوم" to 5).forEach { (label, count) ->
            Surface(
                modifier = Modifier.weight(1f),
                color = AdventurePalette.surface,
                shape = RoundedCornerShape(15.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(label, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(count) {
                            CountingObjectToken("bead.teal", Modifier.size(20.dp))
                        }
                    }
                    Text("${count.toPersianDigits()} مهره", color = AdventurePalette.muted, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun GreaterThanVisualStage(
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
        "سه مهره را با پنج مهره مقایسه کن.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Text(
        "ابتدا برای هر مهرهٔ گروه اول یک جفت در گروه دوم پیدا کن.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    PairingBoard(
        leftLabel = "سه مهره",
        leftCount = 3,
        rightLabel = "پنج مهره",
        rightCount = 5,
        assetId = "bead.teal",
        enabled = selectedRelation != "right_more",
        initialDraft = pairingDraft,
        onDraftChanged = onDraftChanged,
        onComplete = onModelCompleted,
    )
    if (modelComparison != null) {
        Text(
            "حالا رابطه را با واژه‌ها بیان کن.",
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.tealDark,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        GreaterThanVerbalRelationChoices(
            selectedRelation = selectedRelation,
            enabled = selectedRelation != "right_more",
            onSelect = onSelectRelation,
        )
        when (selectedRelation) {
            "right_more" -> FeedbackNotice(
                "درست است؛ گروه پنج‌تایی مهرهٔ بیشتری دارد.",
                success = true,
            )
            null -> Unit
            else -> FeedbackNotice(
                "به مهره‌های بدون جفت نگاه کن؛ کدام گروه بیشتر است؟",
                success = false,
            )
        }
    }
    HintPanel(
        hintLevel = hintLevel,
        firstHintFa = "برای هر مهره در گروه سه‌تایی، یک جفت در گروه پنج‌تایی پیدا کن.",
        secondHintFa = "پس از سه جفت، دو مهره در گروه پنج‌تایی بدون جفت می‌مانند.",
        canReveal = selectedRelation != "right_more",
        onReveal = onRevealHint,
    )
}

@Composable
private fun GreaterThanVerbalRelationChoices(
    selectedRelation: String?,
    enabled: Boolean,
    onSelect: (String) -> Unit,
) {
    val options = listOf(
        "left_more" to "گروه سه‌تایی بیشتر است",
        "right_more" to "گروه پنج‌تایی بیشتر است",
        "equal" to "دو گروه برابرند",
    )
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        options.forEach { (id, label) ->
            val selected = selectedRelation == id
            OutlinedButton(
                onClick = { onSelect(id) },
                enabled = enabled,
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
}

@Composable
private fun GreaterThanEqualityReviewStage(
    answer: String?,
    hintLevel: Int,
    onSelect: (String) -> Unit,
    onRevealHint: () -> Unit,
) {
    Text(
        "اول نشانهٔ مساویِ آشنا را مرور کنیم.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Text(
        "هر دو گروه چهار مهره دارند. کدام نشانه برابری آن‌ها را نشان می‌دهد؟",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    EqualitySymbolBoard(
        leftCount = 4,
        rightCount = 4,
        leftLabelFa = "گروه اول",
        rightLabelFa = "گروه دوم",
        objectAssetId = "bead.teal",
        answerOptions = listOf("equal", "different"),
        enabled = answer != "equal",
        onSelect = onSelect,
    )
    when (answer) {
        "equal" -> FeedbackNotice(
            "درست است؛ هر دو گروه چهار مهره دارند و با = نشان داده می‌شوند.",
            success = true,
        )
        null -> Unit
        else -> FeedbackNotice(
            "تعداد دو گروه را دوباره بررسی کن؛ هر دو چهار مهره دارند.",
            success = false,
        )
    }
    HintPanel(
        hintLevel = hintLevel,
        firstHintFa = "تعداد مهره‌های هر دو گروه را جداگانه بشمار.",
        secondHintFa = "چهار با چهار برابر است؛ نشانهٔ آشنا = را پیدا کن.",
        canReveal = answer != "equal",
        onReveal = onRevealHint,
    )
}

@Composable
private fun GreaterThanSymbolIntroductionStage(
    answer: String?,
    hintLevel: Int,
    onSelect: (String) -> Unit,
    onRevealHint: () -> Unit,
) {
    Text(
        "۵ مهره در سمت چپ و ۳ مهره در سمت راست قرار دارد.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Text(
        "برای نشان‌دادن اینکه مقدار سمت چپ بیشتر است، کدام نشانه مناسب است؟",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    StoryChoiceBoard(
        storyFa = "در سینی چپ ۵ مهره و در سینی راست ۳ مهره است.",
        questionFa = "کدام نشانه رابطهٔ دو مقدار را درست نشان می‌دهد؟",
        options = greaterThanChoiceOptions,
        enabled = answer != "greater_than",
        onSelect = onSelect,
    )
    when (answer) {
        "greater_than" -> {
            FeedbackNotice(
                "آفرین؛ ۵ از ۳ بیشتر است. دهانهٔ باز نشانهٔ > به سمت مقدار بزرگ‌تر است.",
                success = true,
            )
            InfoPanel(
                text = "نوک نشانه به ۳ اشاره می‌کند و دهانهٔ باز آن رو به ۵ است.",
                tone = InfoTone.SUCCESS,
            )
        }
        null -> Unit
        else -> FeedbackNotice(
            "دو مقدار را دوباره مقایسه کن؛ جهت دهانهٔ باز نشانه را بررسی کن.",
            success = false,
        )
    }
    HintPanel(
        hintLevel = hintLevel,
        firstHintFa = "اول دو عدد را بخوان و مشخص کن کدام مقدار بیشتر است.",
        secondHintFa = "دهانهٔ باز نشانه به طرف عدد بزرگ‌تر و نوک آن به طرف عدد کوچک‌تر است.",
        canReveal = answer != "greater_than",
        onReveal = onRevealHint,
    )
}

@Composable
private fun GreaterThanChoicePracticeStage(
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
        enabled = answer != "greater_than",
        onSelect = onSelect,
    )
    when (answer) {
        "greater_than" -> {
            FeedbackNotice(successText, success = true)
            InfoPanel(
                text = "دهانهٔ باز نشانه > به سمت مقدار بزرگ‌تر قرار می‌گیرد.",
                tone = InfoTone.SUCCESS,
            )
        }
        null -> Unit
        else -> FeedbackNotice(
            "رابطه را از مقدار سمت چپ به مقدار سمت راست بررسی کن و دوباره نشانه را انتخاب کن.",
            success = false,
        )
    }
    HintPanel(
        hintLevel = hintLevel,
        firstHintFa = firstHintFa,
        secondHintFa = secondHintFa,
        canReveal = answer != "greater_than",
        onReveal = onRevealHint,
    )
}

@Composable
private fun GreaterThanEvidenceStage(
    completedIds: Set<String>,
    wrongAttempts: Int,
    hintCount: Int,
) {
    Text(
        "شواهد پنج تمرین را با هم مرور کنیم.",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    Text(
        "این خلاصه فقط پاسخ‌های همین پیش‌نمایش را نشان می‌دهد؛ به معنی تسلط قطعی یا ذخیره‌شدن پیشرفت نیست.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
    )
    val labels = listOf(
        GREATER_A1 to "مقایسهٔ دیداری سه مهره با پنج مهره",
        GREATER_A2 to "مرور نماد مساوی با چهار و چهار",
        GREATER_A3 to "انتخاب نشانهٔ > برای پنج و سه",
        GREATER_A4 to "تمرین هدایت‌شدهٔ هفت و چهار",
        GREATER_A5 to "انتقال به موقعیت شش و دو",
    )
    labels.forEachIndexed { index, (id, label) ->
        val complete = id in completedIds
        Surface(
            modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                contentDescription = "تمرین ${(index + 1).toPersianDigits()}؛ " +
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
                    Text("تمرین ${(index + 1).toPersianDigits()}", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    Text(label, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
    InfoPanel(
        text = "تمرین‌های کامل‌شده: ${completedIds.intersect(greaterThanActivities.toSet()).size.toPersianDigits()} از ۵ · پاسخ‌های نیازمند بازنگری: ${wrongAttempts.toPersianDigits()} · راهنمایی‌های درخواستی: ${hintCount.toPersianDigits()}",
        tone = InfoTone.NEUTRAL,
    )
    InfoPanel(
        text = "این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.",
        tone = InfoTone.WARNING,
    )
}

@Composable
private fun HintPanel(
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
        Text(
            when (hintLevel) {
                0 -> "راهنمایی می‌خواهم"
                1 -> "راهنمایی بیشتر"
                else -> "همهٔ راهنماها نمایش داده شد"
            },
        )
    }
    if (hintLevel > 0) {
        InfoPanel(
            text = if (hintLevel == 1) firstHintFa else secondHintFa,
            tone = InfoTone.WARNING,
        )
    }
}

private enum class InfoTone { NEUTRAL, WARNING, SUCCESS }

@Composable
private fun InfoPanel(text: String, tone: InfoTone) {
    val background = when (tone) {
        InfoTone.NEUTRAL -> AdventurePalette.softBlue
        InfoTone.WARNING -> AdventurePalette.softOrange
        InfoTone.SUCCESS -> AdventurePalette.softGreen
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = background,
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
