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
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.EvaluationResult
import com.mathadventure.app.ui.theme.AdventurePalette

private const val WORLD3_NUMBER_NINE_STAGE_COUNT = 7
private const val NUMBER_NINE_A1 = "g1-world3-number-nine-001-a1"
private const val NUMBER_NINE_A2 = "g1-world3-number-nine-001-a2"
private const val NUMBER_NINE_A3 = "g1-world3-number-nine-001-a3"
private const val NUMBER_NINE_A4 = "g1-world3-number-nine-001-a4"

private val numberNineLeafIds = (1..9).map { "nine-leaf-$it" }
private val numberNineOptions = listOf(8, 9, 10)
private val numberNineActivityIds = listOf(NUMBER_NINE_A1, NUMBER_NINE_A2, NUMBER_NINE_A3, NUMBER_NINE_A4)

/**
 * Page 81 QA preview: compose 5+4, connect nine leaves to numeral 9, then transfer to 4+5.
 * It uses the native ActivityPromptRenderer boards and never writes Room or Pilot Progress.
 */
@Composable
internal fun World3NumberNineVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }
    var visualCombineAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var visualCombineDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var numeralAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var guidedCountedIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var transferCombineAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var transferCombineDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var totalHintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongAttempts by rememberSaveable { mutableIntStateOf(0) }
    var completedActivityIds by rememberSaveable { mutableStateOf("") }

    val completedIds = completedActivityIds.split('|').filter(String::isNotBlank).toSet()
    val visualCombineComplete = visualCombineAnswer == 9
    val numeralComplete = evaluateSelectedTotal(expected = 9, selected = numeralAnswer) == EvaluationResult.CORRECT
    val guidedCountComplete = evaluateUniqueTouchSet(numberNineLeafIds, guidedCountedIds) == EvaluationResult.CORRECT
    val transferCombineComplete = transferCombineAnswer == 9

    val stageTitle = when (stageIndex) {
        1 -> "داستان و زمینه‌سازی"
        2 -> "دست‌ورزی با پنج و چهار"
        3 -> "ساختن مقدار ۹ با ۵+۴"
        4 -> "پیوند مقدار با رقم ۹"
        5 -> "شمارش منظم نه برگ"
        6 -> "انتقال: چهار و پنج"
        else -> "مرور شواهد یادگیری"
    }
    val canContinue = when (stageIndex) {
        1 -> true
        2 -> handsOnAcknowledged
        3 -> visualCombineComplete
        4 -> numeralComplete
        5 -> guidedCountComplete
        6 -> transferCombineComplete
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
        lessonTitle = "عدد ۹ را بساز و بشناس",
        stageIndex = stageIndex,
        stageCount = WORLD3_NUMBER_NINE_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD3_NUMBER_NINE_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == WORLD3_NUMBER_NINE_STAGE_COUNT) {
                onExit()
            } else {
                stageIndex += 1
                hintLevel = 0
            }
        },
    ) {
        when (stageIndex) {
            1 -> NumberNineStoryStage()
            2 -> NumberNineHandsOnStage(
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            3 -> NumberNineCombineStage(
                activityId = NUMBER_NINE_A1,
                firstCount = 5,
                secondCount = 4,
                answer = visualCombineAnswer,
                draft = visualCombineDraft,
                hintLevel = hintLevel,
                firstHintFa = "اول پنج مهره را در یک گروه و چهار مهرهٔ دیگر را در گروه دوم ببین.",
                secondHintFa = "هر دو گروه را به سینی مشترک منتقل کن؛ پس از ترکیب، همهٔ مهره‌ها را یک‌جا بشمار.",
                onDraftChanged = { visualCombineDraft = it },
                onSubmit = {
                    visualCombineAnswer = it
                    if (it == 9) completeActivity(NUMBER_NINE_A1) else wrongAttempts += 1
                },
                onRevealHint = ::requestHint,
            )
            4 -> NumberNineNumeralStage(
                activityId = NUMBER_NINE_A2,
                answer = numeralAnswer,
                hintLevel = hintLevel,
                onSelect = {
                    numeralAnswer = it
                    if (it == 9) completeActivity(NUMBER_NINE_A2) else wrongAttempts += 1
                },
                onRevealHint = ::requestHint,
            )
            5 -> NumberNineGuidedCountStage(
                activityId = NUMBER_NINE_A3,
                countedIds = guidedCountedIds,
                isComplete = guidedCountComplete,
                hintLevel = hintLevel,
                onTap = { id ->
                    if (id !in guidedCountedIds) {
                        val updated = guidedCountedIds + id
                        guidedCountedIds = updated
                        if (updated.size == numberNineLeafIds.size) completeActivity(NUMBER_NINE_A3)
                    }
                },
                onUndo = { guidedCountedIds = guidedCountedIds.dropLast(1) },
                onReset = { guidedCountedIds = emptyList() },
                onRevealHint = ::requestHint,
            )
            6 -> NumberNineCombineStage(
                activityId = NUMBER_NINE_A4,
                firstCount = 4,
                secondCount = 5,
                answer = transferCombineAnswer,
                draft = transferCombineDraft,
                hintLevel = hintLevel,
                firstHintFa = "این بار چهار نشان در یک جعبه و پنج نشان در جعبهٔ دیگر است.",
                secondHintFa = "جای گروه‌ها عوض شده؛ باز هم هر دو گروه را با هم ترکیب کن و کل را بشمار.",
                onDraftChanged = { transferCombineDraft = it },
                onSubmit = {
                    transferCombineAnswer = it
                    if (it == 9) completeActivity(NUMBER_NINE_A4) else wrongAttempts += 1
                },
                onRevealHint = ::requestHint,
            )
            7 -> NumberNineEvidenceStage(
                completedIds = completedIds,
                wrongAttempts = wrongAttempts,
                hintCount = totalHintCount,
                guidedCounted = guidedCountedIds.size,
            )
        }
    }
}

@Composable
private fun NumberNineStoryStage() {
    StageSceneIllustration(
        lessonId = "g1-world3-group-sets-001",
        modifier = Modifier.fillMaxWidth().height(176.dp),
        description = "راهنمای شهر نشانه‌ها در کنار دو گروه مهره برای ساختن عدد ۹",
    )
    MascotGuide(
        messageFa = "امروز می‌خواهیم دو گروه مهره را کنار هم بگذاریم و عدد تازه‌ای را کشف کنیم.",
        descriptionFa = "راهنمای قطب‌نما کودک را برای ساخت عدد ۹ با دو گروه آماده می‌کند",
    )
    Text(
        "گاهی یک مقدار را می‌توان از دو گروه کوچک‌تر ساخت. امروز پنج و چهار را با هم ترکیب می‌کنیم.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    NumberNineInfoCard(
        text = "اول گروه‌ها را جدا می‌بینیم؛ سپس همهٔ مهره‌ها را در یک مجموعه می‌شماریم. هنوز لازم نیست عدد را حدس بزنی.",
    )
}

@Composable
private fun NumberNineHandsOnStage(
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
    StaticNumberNineGroups(
        firstCount = 5,
        secondCount = 4,
        firstLabel = "گروه اول",
        secondLabel = "گروه دوم",
    )
    NumberNineInfoCard(
        text = "روی میز پنج مهره در یک گروه و چهار مهره در گروه دیگر بچین. آن‌ها را به هم نزدیک کن و همه را با هم بشمار. این تجربه بیرون از برنامه است و پاسخ یا Attempt دیجیتال تولید نمی‌کند.",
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
private fun StaticNumberNineGroups(
    firstCount: Int,
    secondCount: Int,
    firstLabel: String,
    secondLabel: String,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StaticNumberNineGroup(firstCount, firstLabel, Modifier.weight(1f))
        StaticNumberNineGroup(secondCount, secondLabel, Modifier.weight(1f))
    }
}

@Composable
private fun StaticNumberNineGroup(
    count: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, color = AdventurePalette.surface, shape = RoundedCornerShape(15.dp)) {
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
                repeat(count) { CountingObjectToken("bead.teal", Modifier.size(22.dp)) }
            }
            Text(count.toPersianDigits(), color = AdventurePalette.muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun NumberNineCombineStage(
    activityId: String,
    firstCount: Int,
    secondCount: Int,
    answer: Int,
    draft: String?,
    hintLevel: Int,
    firstHintFa: String,
    secondHintFa: String,
    onDraftChanged: (String) -> Unit,
    onSubmit: (Int) -> Unit,
    onRevealHint: () -> Unit,
) {
    Text(
        "دو گروه را در یک سینی مشترک ترکیب کن.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "هر مهره را لمس کن و به سینی مشترک ببر. می‌توانی از دکمهٔ «ترکیب همه» هم استفاده کنی.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    ActivityPromptStateScope(activityId) {
        ActivityPromptRenderer(
            prompt = ActivityPrompt.CombineGroups(
                firstCount = firstCount,
                secondCount = secondCount,
                objectAssetId = "bead.teal",
                answerOptions = numberNineOptions,
                visualMode = "object_groups",
                questionFa = "دو گروه را با هم ترکیب کن؛ روی هم چند مهره می‌شوند؟",
            ),
            currentTappedIds = emptyList(),
            isCurrentCorrect = answer == 9,
            isInputEnabled = answer != 9,
            onTapObject = {},
            onSubmitNumber = onSubmit,
            onSubmitChoice = {},
            onResetCount = {},
            onUndoCount = {},
            interactionDraft = draft,
            onInteractionDraftChanged = onDraftChanged,
            visualFirst = true,
        )
    }
    when (answer) {
        9 -> FeedbackNotice("درست است؛ پنج مهره و چهار مهرهٔ دیگر روی هم ۹ مهره می‌شوند.", success = true)
        in 0..8, 10 -> FeedbackNotice("تعداد دو گروه را دوباره بررسی کن؛ همهٔ مهره‌ها را فقط یک بار بشمار.", success = false)
    }
    NumberNineHintPanel(
        hintLevel = hintLevel,
        firstHintFa = firstHintFa,
        secondHintFa = secondHintFa,
        canReveal = answer != 9,
        onReveal = onRevealHint,
    )
}

@Composable
private fun NumberNineNumeralStage(
    activityId: String,
    answer: Int,
    hintLevel: Int,
    onSelect: (Int) -> Unit,
    onRevealHint: () -> Unit,
) {
    Text(
        "همهٔ برگ‌ها را ببین و عدد درست را انتخاب کن.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "هر برگ یک واحد است. کدام رقم تعداد این گروه را نشان می‌دهد؟",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    ActivityPromptStateScope(activityId) {
        ActivityPromptRenderer(
            prompt = ActivityPrompt.CountTotal(
                objectCount = 9,
                objectAssetId = "leaf.token",
                answerOptions = numberNineOptions,
                layoutVariant = "grid",
                questionMode = "symbol_match",
            ),
            currentTappedIds = emptyList(),
            isCurrentCorrect = answer == 9,
            isInputEnabled = answer != 9,
            onTapObject = {},
            onSubmitNumber = onSelect,
            onSubmitChoice = {},
            onResetCount = {},
            onUndoCount = {},
            interactionDraft = null,
            onInteractionDraftChanged = {},
            visualFirst = true,
        )
    }
    when (answer) {
        9 -> FeedbackNotice("آفرین؛ پس از دیدن و شمردن نه برگ، رقم ۹ را انتخاب کردی.", success = true)
        in 0..8, 10 -> FeedbackNotice("برگ‌ها را دوباره بشمار و عددی را انتخاب کن که با تعدادشان برابر است.", success = false)
    }
    NumberNineHintPanel(
        hintLevel = hintLevel,
        firstHintFa = "از ردیف بالا شروع کن و هر برگ را یک‌بار بشمار.",
        secondHintFa = "وقتی به برگ نهم رسیدی، رقم متناظر با مقدار کل را انتخاب کن.",
        canReveal = answer != 9,
        onReveal = onRevealHint,
    )
}

@Composable
private fun NumberNineGuidedCountStage(
    activityId: String,
    countedIds: List<String>,
    isComplete: Boolean,
    hintLevel: Int,
    onTap: (String) -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    onRevealHint: () -> Unit,
) {
    Text(
        "این بار هر برگ را یک‌بار لمس کن.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "از هر برگ که دوست داری شروع کن؛ جای برگ‌ها ترتیب شمارش را تعیین نمی‌کند.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
    )
    ActivityPromptStateScope(activityId) {
        ActivityPromptRenderer(
            prompt = ActivityPrompt.CountSequence(
                objectIds = numberNineLeafIds,
                objectAssetId = "leaf.token",
                layoutVariant = "grid",
            ),
            currentTappedIds = countedIds,
            isCurrentCorrect = isComplete,
            isInputEnabled = !isComplete,
            onTapObject = onTap,
            onSubmitNumber = {},
            onSubmitChoice = {},
            onResetCount = onReset,
            onUndoCount = onUndo,
            interactionDraft = null,
            onInteractionDraftChanged = {},
            visualFirst = true,
            countProgressLabelFa = "${countedIds.size.toPersianDigits()} از ۹ برگ بررسی شده",
        )
    }
    when {
        isComplete -> FeedbackNotice("هر نه برگ را دقیقاً یک‌بار شمردی؛ عالی بود!", success = true)
        countedIds.isNotEmpty() -> Text(
            "برگ‌های شمرده‌شده نشانه‌گذاری می‌شوند؛ می‌توانی یک قدم عقب بروی یا از نو شروع کنی.",
            modifier = Modifier.fillMaxWidth(),
            color = AdventurePalette.muted,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
        )
    }
    NumberNineHintPanel(
        hintLevel = hintLevel,
        firstHintFa = "از هر برگ که دوست داری شروع کن؛ با هر لمس، یک برگ تازه را می‌شماری.",
        secondHintFa = "به نشانه‌های برگ‌های شمرده‌شده نگاه کن؛ هر برگ باید دقیقاً یک‌بار لمس شود.",
        canReveal = !isComplete,
        onReveal = onRevealHint,
    )
}

@Composable
private fun NumberNineEvidenceStage(
    completedIds: Set<String>,
    wrongAttempts: Int,
    hintCount: Int,
    guidedCounted: Int,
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
        "این خلاصه فقط رویدادهای همین پیش‌نمایش را نشان می‌دهد؛ به معنی تسلط قطعی یا ذخیره‌شدن پیشرفت نیست.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodySmall,
    )
    val labels = listOf(
        NUMBER_NINE_A1 to "ترکیب پنج مهره و چهار مهره",
        NUMBER_NINE_A2 to "پیوند نه برگ با رقم ۹",
        NUMBER_NINE_A3 to "شمارش منظم و یکتای نه برگ",
        NUMBER_NINE_A4 to "انتقال: ترکیب چهار و پنج",
    )
    labels.forEachIndexed { index, pair ->
        val (id, label) = pair
        val complete = id in completedIds
        Surface(
            modifier = Modifier.fillMaxWidth(),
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
    NumberNineInfoCard(
        text = "فعالیت‌های کامل‌شده: ${completedIds.intersect(numberNineActivityIds.toSet()).size.toPersianDigits()} از ۴ · برگ‌های شمرده‌شده: ${guidedCounted.toPersianDigits()} از ۹ · پاسخ‌های نیازمند بازنگری: ${wrongAttempts.toPersianDigits()} · راهنمایی‌های درخواستی: ${hintCount.toPersianDigits()}",
    )
    NumberNineInfoCard(
        text = "این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.",
    )
}

@Composable
private fun NumberNineHintPanel(
    hintLevel: Int,
    firstHintFa: String,
    secondHintFa: String,
    canReveal: Boolean,
    onReveal: () -> Unit,
) {
    OutlinedButton(
        onClick = onReveal,
        enabled = canReveal && hintLevel < 2,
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
    if (hintLevel > 0) {
        NumberNineInfoCard(
            text = if (hintLevel == 1) firstHintFa else secondHintFa,
        )
    }
}

@Composable
private fun NumberNineInfoCard(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.softBlue,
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
