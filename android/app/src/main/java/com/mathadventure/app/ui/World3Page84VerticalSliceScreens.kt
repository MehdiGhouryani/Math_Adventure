package com.mathadventure.app.ui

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.ui.theme.AdventurePalette

private const val WORLD3_PAGE84_STAGE_COUNT = 7

private data class Page84NumericTask(
    val activityId: String,
    val prompt: ActivityPrompt,
    val expected: Int,
    val summaryFa: String,
    val hintOneFa: String,
    val hintTwoFa: String,
    val correctFeedbackFa: String,
    val incorrectFeedbackFa: String,
)

private val world3NumberColumnsTasks = listOf(
    Page84NumericTask(
        activityId = "g1-world3-number-columns-001-a1",
        prompt = ActivityPrompt.NumberColumns(
            columns = listOf(
                ActivityPrompt.NumberColumnItem("column-1", "عدد ۳", 3),
                ActivityPrompt.NumberColumnItem("column-2", "عدد ۸", 8),
                ActivityPrompt.NumberColumnItem("column-3", "عدد ۵", 5),
            ),
            questionFa = "کدام ستون از همه بلندتر است؟",
            answerOptions = listOf(3, 8, 5),
        ),
        expected = 8,
        summaryFa = "ستون‌های ۳، ۸ و ۵",
        hintOneFa = "از پایین ستون‌ها شروع کن؛ هر مربع یک واحد است.",
        hintTwoFa = "تعداد مربع‌های ستون‌ها را مقایسه کن؛ بلندترین ستون عدد بزرگ‌تر را نشان می‌دهد.",
        correctFeedbackFa = "درست است؛ ستون بلندتر مربع‌های بیشتری دارد.",
        incorrectFeedbackFa = "ستون‌ها را از خط پایین بشمار؛ رنگ به‌تنهایی معیار نیست.",
    ),
    Page84NumericTask(
        activityId = "g1-world3-number-columns-001-a2",
        prompt = ActivityPrompt.NumberColumns(
            columns = listOf(
                ActivityPrompt.NumberColumnItem("column-1", "عدد ۴", 4),
                ActivityPrompt.NumberColumnItem("column-2", "عدد ۷", 7),
                ActivityPrompt.NumberColumnItem("column-3", "عدد ۲", 2),
            ),
            questionFa = "کدام عدد ستون بلندتری دارد؟",
            answerOptions = listOf(4, 7, 2),
        ),
        expected = 7,
        summaryFa = "ستون‌های ۴، ۷ و ۲",
        hintOneFa = "از پایین ستون‌ها شروع کن؛ هر مربع یک واحد است.",
        hintTwoFa = "تعداد مربع‌های ستون‌ها را مقایسه کن؛ بلندترین ستون عدد بزرگ‌تر را نشان می‌دهد.",
        correctFeedbackFa = "درست است؛ ستون بلندتر مربع‌های بیشتری دارد.",
        incorrectFeedbackFa = "ستون‌ها را از خط پایین بشمار؛ رنگ به‌تنهایی معیار نیست.",
    ),
    Page84NumericTask(
        activityId = "g1-world3-number-columns-001-a3",
        prompt = ActivityPrompt.NumberColumns(
            columns = listOf(
                ActivityPrompt.NumberColumnItem("column-1", "عدد ۰", 0),
                ActivityPrompt.NumberColumnItem("column-2", "عدد ۶", 6),
                ActivityPrompt.NumberColumnItem("column-3", "عدد ۴", 4),
            ),
            questionFa = "کدام ستون بلندترین است؟",
            answerOptions = listOf(0, 6, 4),
        ),
        expected = 6,
        summaryFa = "ستون‌های ۰، ۶ و ۴",
        hintOneFa = "از پایین ستون‌ها شروع کن؛ هر مربع یک واحد است.",
        hintTwoFa = "تعداد مربع‌های ستون‌ها را مقایسه کن؛ بلندترین ستون عدد بزرگ‌تر را نشان می‌دهد.",
        correctFeedbackFa = "درست است؛ ستون بلندتر مربع‌های بیشتری دارد.",
        incorrectFeedbackFa = "ستون‌ها را از خط پایین بشمار؛ رنگ به‌تنهایی معیار نیست.",
    ),
    Page84NumericTask(
        activityId = "g1-world3-number-columns-001-a4",
        prompt = ActivityPrompt.NumberColumns(
            columns = listOf(
                ActivityPrompt.NumberColumnItem("column-1", "عدد ۲", 2),
                ActivityPrompt.NumberColumnItem("column-2", "عدد ۹", 9),
                ActivityPrompt.NumberColumnItem("column-3", "عدد ۵", 5),
            ),
            questionFa = "در جدول تازه، ستون کدام عدد از همه بلندتر است؟",
            answerOptions = listOf(2, 9, 5),
        ),
        expected = 9,
        summaryFa = "ستون‌های ۲، ۹ و ۵",
        hintOneFa = "از پایین ستون‌ها شروع کن؛ هر مربع یک واحد است.",
        hintTwoFa = "تعداد مربع‌های ستون‌ها را مقایسه کن؛ بلندترین ستون عدد بزرگ‌تر را نشان می‌دهد.",
        correctFeedbackFa = "درست است؛ ستون بلندتر مربع‌های بیشتری دارد.",
        incorrectFeedbackFa = "ستون‌ها را از خط پایین بشمار؛ رنگ به‌تنهایی معیار نیست.",
    ),
)

private val world3MeasureLengthTasks = listOf(
    Page84NumericTask(
        activityId = "g1-world3-measure-length-units-001-a1",
        prompt = ActivityPrompt.MeasureLength(
            measuredUnits = 4,
            objectLabelFa = "مداد",
            unitKind = "paper_clip",
            unitLabelFa = "گیرهٔ بزرگ و هم‌اندازه",
            questionFa = "طول مداد را با گیره‌های هم‌اندازه اندازه بگیر.",
            answerOptions = listOf(3, 4, 5),
        ),
        expected = 4,
        summaryFa = "اندازه‌گیری مداد با گیره",
        hintOneFa = "اول واحدها را از یک خط شروع بچین و فاصله‌ای میان آن‌ها نگذار.",
        hintTwoFa = "واحدها را یکی‌یکی تا خط پایان بشمار؛ همه باید هم‌اندازه باشند.",
        correctFeedbackFa = "درست اندازه گرفتی؛ هر واحد دقیقاً یک بار شمرده شد.",
        incorrectFeedbackFa = "ابتدای واحدها را روی هم‌خط شروع بگذار و فاصله‌ها را حذف کن.",
    ),
    Page84NumericTask(
        activityId = "g1-world3-measure-length-units-001-a2",
        prompt = ActivityPrompt.MeasureLength(
            measuredUnits = 8,
            objectLabelFa = "مداد",
            unitKind = "linking_cube",
            unitLabelFa = "چینهٔ کوچک و هم‌اندازه",
            questionFa = "همان مداد را با چینه‌های کوچک اندازه بگیر.",
            answerOptions = listOf(7, 8, 9),
        ),
        expected = 8,
        summaryFa = "همان مداد با چینه‌های کوچک",
        hintOneFa = "اول واحدها را از یک خط شروع بچین و فاصله‌ای میان آن‌ها نگذار.",
        hintTwoFa = "واحدها را یکی‌یکی تا خط پایان بشمار؛ همه باید هم‌اندازه باشند.",
        correctFeedbackFa = "درست اندازه گرفتی؛ هر واحد دقیقاً یک بار شمرده شد.",
        incorrectFeedbackFa = "ابتدای واحدها را روی هم‌خط شروع بگذار و فاصله‌ها را حذف کن.",
    ),
    Page84NumericTask(
        activityId = "g1-world3-measure-length-units-001-a3",
        prompt = ActivityPrompt.MeasureLength(
            measuredUnits = 3,
            objectLabelFa = "جامدادی",
            unitKind = "paper_clip",
            unitLabelFa = "گیرهٔ بزرگ و هم‌اندازه",
            questionFa = "طول جامدادی را با گیره‌های هم‌اندازه اندازه بگیر.",
            answerOptions = listOf(2, 3, 4),
        ),
        expected = 3,
        summaryFa = "اندازه‌گیری جامدادی با گیره",
        hintOneFa = "اول واحدها را از یک خط شروع بچین و فاصله‌ای میان آن‌ها نگذار.",
        hintTwoFa = "واحدها را یکی‌یکی تا خط پایان بشمار؛ همه باید هم‌اندازه باشند.",
        correctFeedbackFa = "درست اندازه گرفتی؛ هر واحد دقیقاً یک بار شمرده شد.",
        incorrectFeedbackFa = "ابتدای واحدها را روی هم‌خط شروع بگذار و فاصله‌ها را حذف کن.",
    ),
    Page84NumericTask(
        activityId = "g1-world3-measure-length-units-001-a4",
        prompt = ActivityPrompt.MeasureLength(
            measuredUnits = 6,
            objectLabelFa = "جامدادی",
            unitKind = "linking_cube",
            unitLabelFa = "چینهٔ کوچک و هم‌اندازه",
            questionFa = "همان جامدادی را با چینه‌های کوچک اندازه بگیر.",
            answerOptions = listOf(5, 6, 7),
        ),
        expected = 6,
        summaryFa = "همان جامدادی با چینه‌های کوچک",
        hintOneFa = "اول واحدها را از یک خط شروع بچین و فاصله‌ای میان آن‌ها نگذار.",
        hintTwoFa = "واحدها را یکی‌یکی تا خط پایان بشمار؛ همه باید هم‌اندازه باشند.",
        correctFeedbackFa = "درست اندازه گرفتی؛ هر واحد دقیقاً یک بار شمرده شد.",
        incorrectFeedbackFa = "ابتدای واحدها را روی هم‌خط شروع بگذار و فاصله‌ها را حذف کن.",
    ),
)

/** Page 84 number-column comparison QA. Isolated from Room, Pilot Progress and active content. */
@Composable
internal fun World3NumberColumnsVerticalSliceScreen(onExit: () -> Unit) {
    Page84NumericLessonScreen(
        lessonTitle = "ستون‌های عددی و مقایسهٔ بلندی",
        sceneLessonId = "g1-world3-number-columns-001",
        storyMessageFa = "هر ستون از مربع‌های هم‌اندازه ساخته شده است. بیا ببینیم کدام ستون بلندتر است.",
        storyDescriptionFa = "راهنمای قطب‌نما کودک را به مقایسهٔ ستون‌های عددی دعوت می‌کند",
        storyTextFa = "از خط پایین شروع کن و مربع‌ها را بشمار. بلندتر بودن ستون یعنی تعداد واحدهای بیشتری دارد.",
        lessonRuleFa = "از یک خط پایین بشمار؛ ستونی که مربع‌های بیشتری دارد بلندتر است.",
        handsOnTitleFa = "با مکعب‌های واقعی ستون بساز",
        handsOnInstructionFa = "سه ستون با تعدادهای متفاوت از مکعب‌های هم‌اندازه بساز. همه را روی یک خط پایه بگذار و ارتفاعشان را مقایسه کن.",
        tasks = world3NumberColumnsTasks,
        onExit = onExit,
    )
}

/** Page 84 non-standard length measurement QA. Isolated from Room, Pilot Progress and active content. */
@Composable
internal fun World3MeasureLengthVerticalSliceScreen(onExit: () -> Unit) {
    Page84NumericLessonScreen(
        lessonTitle = "اندازه‌گیری طول با واحدهای گوناگون",
        sceneLessonId = "g1-world3-measure-length-units-001",
        storyMessageFa = "یک مداد یا جامدادی را می‌توان با واحدهای هم‌اندازه اندازه گرفت. بیا با گیره و چینه امتحان کنیم.",
        storyDescriptionFa = "راهنمای قطب‌نما روش اندازه‌گیری یک جسم با واحدهای غیرمعیار را معرفی می‌کند",
        storyTextFa = "واحدها باید هم‌اندازه، از یک نقطهٔ شروع و بدون فاصله کنار هم قرار بگیرند.",
        lessonRuleFa = "واحدها باید هم‌اندازه و چسبیده باشند؛ واحد کوچک‌تر، تعداد بیشتری می‌خواهد.",
        handsOnTitleFa = "با گیره و چینه اندازه بگیر",
        handsOnInstructionFa = "یک مداد را با گیره‌های هم‌اندازه و سپس با چینه‌های کوچک اندازه بگیر. نقطهٔ شروع را ثابت نگه دار و بین واحدها فاصله نگذار.",
        tasks = world3MeasureLengthTasks,
        onExit = onExit,
    )
}

@Composable
private fun Page84NumericLessonScreen(
    lessonTitle: String,
    sceneLessonId: String,
    storyMessageFa: String,
    storyDescriptionFa: String,
    storyTextFa: String,
    lessonRuleFa: String,
    handsOnTitleFa: String,
    handsOnInstructionFa: String,
    tasks: List<Page84NumericTask>,
    onExit: () -> Unit,
) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnAcknowledged by rememberSaveable { mutableStateOf(false) }
    var selectedAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var totalHintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongAttempts by rememberSaveable { mutableIntStateOf(0) }
    var completedActivityIds by rememberSaveable { mutableStateOf("") }

    val completedIds = completedActivityIds.split('|').filter(String::isNotBlank).toSet()
    val currentTask = tasks.getOrNull(stageIndex - 3)
    val currentTaskComplete = currentTask != null &&
        selectedAnswer == currentTask.expected &&
        currentTask.activityId in completedIds

    val stageTitle = when (stageIndex) {
        1 -> "داستان و زمینه‌سازی"
        2 -> "دست‌ورزی واقعی"
        3 -> "بازنمایی دیداری"
        4 -> "خواندن و بیان قاعده"
        5 -> "تمرین هدایت‌شده"
        6 -> "انتقال به موقعیت تازه"
        else -> "مرور شواهد یادگیری"
    }
    val canContinue = when (stageIndex) {
        1 -> true
        2 -> handsOnAcknowledged
        in 3..6 -> currentTaskComplete
        7 -> true
        else -> false
    }

    fun completeActivity(activityId: String) {
        completedActivityIds = (completedIds + activityId).sorted().joinToString("|")
    }

    fun revealHint() {
        if (hintLevel < 2) {
            hintLevel += 1
            totalHintCount += 1
        }
    }

    LessonStageScaffold(
        lessonTitle = lessonTitle,
        stageIndex = stageIndex,
        stageCount = WORLD3_PAGE84_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD3_PAGE84_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == WORLD3_PAGE84_STAGE_COUNT) {
                onExit()
            } else {
                stageIndex += 1
                selectedAnswer = -1
                hintLevel = 0
            }
        },
    ) {
        when (stageIndex) {
            1 -> Page84StoryStage(
                lessonId = sceneLessonId,
                messageFa = storyMessageFa,
                descriptionFa = storyDescriptionFa,
                bodyFa = storyTextFa,
            )
            2 -> Page84HandsOnStage(
                titleFa = handsOnTitleFa,
                instructionFa = handsOnInstructionFa,
                acknowledged = handsOnAcknowledged,
                onAcknowledge = { handsOnAcknowledged = true },
            )
            in 3..6 -> currentTask?.let { task ->
                Page84ActivityStage(
                    task = task,
                    taskNumber = stageIndex - 2,
                    ruleFa = if (stageIndex == 4) lessonRuleFa else null,
                    answer = selectedAnswer,
                    hintLevel = hintLevel,
                    onSelect = { value ->
                        selectedAnswer = value
                        if (value == task.expected) {
                            completeActivity(task.activityId)
                        } else {
                            wrongAttempts += 1
                        }
                    },
                    onRevealHint = ::revealHint,
                )
            }
            7 -> Page84EvidenceStage(
                tasks = tasks,
                completedIds = completedIds,
                wrongAttempts = wrongAttempts,
                hintCount = totalHintCount,
            )
        }
    }
}

@Composable
private fun Page84StoryStage(
    lessonId: String,
    messageFa: String,
    descriptionFa: String,
    bodyFa: String,
) {
    StageSceneIllustration(
        lessonId = lessonId,
        modifier = Modifier.fillMaxWidth().height(166.dp),
        description = descriptionFa,
    )
    MascotGuide(messageFa = messageFa, descriptionFa = descriptionFa)
    Text(
        bodyFa,
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    Page84InfoCard("آرام پیش برو؛ برای پیدا کردن پاسخ لازم نیست عجله کنی.")
}

@Composable
private fun Page84HandsOnStage(
    titleFa: String,
    instructionFa: String,
    acknowledged: Boolean,
    onAcknowledge: () -> Unit,
) {
    Text(
        titleFa,
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        instructionFa,
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.ink,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
    )
    Page84InfoCard("این تمرین بیرون از برنامه انجام می‌شود و پاسخ یا پیشرفت دیجیتال ثبت نمی‌کند.")
    OutlinedButton(
        onClick = onAcknowledge,
        enabled = !acknowledged,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(if (acknowledged) "دست‌ورزی واقعی انجام شد" else "تمرین واقعی را انجام دادم")
    }
}

@Composable
private fun Page84ActivityStage(
    task: Page84NumericTask,
    taskNumber: Int,
    ruleFa: String?,
    answer: Int,
    hintLevel: Int,
    onSelect: (Int) -> Unit,
    onRevealHint: () -> Unit,
) {
    Text(
        "تمرین ${taskNumber.toPersianDigits()} از ۴",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        style = MaterialTheme.typography.labelMedium,
        textAlign = TextAlign.Center,
    )
    Text(
        when (val prompt = task.prompt) {
            is ActivityPrompt.NumberColumns -> prompt.questionFa
            is ActivityPrompt.MeasureLength -> prompt.questionFa
            else -> task.summaryFa
        },
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    if (ruleFa != null) Page84InfoCard(ruleFa)
    when (val prompt = task.prompt) {
        is ActivityPrompt.NumberColumns -> NumberColumnsBoard(
            prompt = prompt,
            enabled = answer != task.expected,
            onSubmitNumber = onSelect,
        )
        is ActivityPrompt.MeasureLength -> MeasureLengthBoard(
            prompt = prompt,
            enabled = answer != task.expected,
            onSubmitCount = onSelect,
        )
        else -> Page84InfoCard("نوع این تمرین برای پیش‌نمایش صفحهٔ ۸۴ پشتیبانی نمی‌شود.")
    }
    when {
        answer == task.expected -> FeedbackNotice(task.correctFeedbackFa, success = true)
        answer >= 0 -> FeedbackNotice(task.incorrectFeedbackFa, success = false)
    }
    OutlinedButton(
        onClick = onRevealHint,
        enabled = answer != task.expected && hintLevel < 2,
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
        Page84InfoCard(if (hintLevel == 1) task.hintOneFa else task.hintTwoFa)
    }
}

@Composable
private fun Page84EvidenceStage(
    tasks: List<Page84NumericTask>,
    completedIds: Set<String>,
    wrongAttempts: Int,
    hintCount: Int,
) {
    Text(
        "چهار تمرین را با هم مرور کنیم.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.tealDark,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        "این خلاصه فقط پاسخ‌های همین اجرای آزمایشی را نشان می‌دهد؛ به معنی تسلط قطعی یا ذخیره‌شدن پیشرفت نیست.",
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.muted,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
    )
    tasks.forEachIndexed { index, task ->
        val complete = task.activityId in completedIds
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = if (complete) AdventurePalette.softGreen else AdventurePalette.softBlue,
            shape = RoundedCornerShape(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(11.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Text(if (complete) "✓" else "○", color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                Column(modifier = Modifier.weight(1f)) {
                    Text("تمرین ${(index + 1).toPersianDigits()}", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    Text(task.summaryFa, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
    Page84InfoCard(
        "تکمیل‌شده: ${completedIds.intersect(tasks.map { it.activityId }.toSet()).size.toPersianDigits()} از ۴ · پاسخ‌های نیازمند بازنگری: ${wrongAttempts.toPersianDigits()} · راهنمایی‌ها: ${hintCount.toPersianDigits()}",
    )
    Page84InfoCard(
        "این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.",
    )
}

@Composable
private fun Page84InfoCard(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.softBlue,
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
