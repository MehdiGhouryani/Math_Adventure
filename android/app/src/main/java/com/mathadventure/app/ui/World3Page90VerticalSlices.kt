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

private const val NUMBER_BONDS_STAGE_COUNT = 7
private const val GREEN_GRID_STAGE_COUNT = 7

private data class NumberBondsTask(
    val activityId: String,
    val target: Int,
    val question: String,
    val expected: String,
    val hintOne: String,
    val hintTwo: String,
)

private val numberBondsTasks = listOf(
    NumberBondsTask("g1-world3-number-bonds-7-10-001-a1", 7, "همهٔ جفت‌عددهایی را پیدا کن که با هم ۷ می‌شوند.", "0:7|1:6|2:5|3:4|4:3|5:2|6:1|7:0", "از ردیف صفر شروع کن؛ همهٔ مهره‌ها اول در ظرف راست هستند.", "هر بار یکی را به چپ ببر؛ وقتی ظرف راست خالی شد، آخرین ردیف صفر و عدد هدف است."),
    NumberBondsTask("g1-world3-number-bonds-7-10-001-a2", 8, "همهٔ جفت‌عددهایی را پیدا کن که با هم ۸ می‌شوند.", "0:8|1:7|2:6|3:5|4:4|5:3|6:2|7:1|8:0", "از ردیف صفر شروع کن؛ همهٔ مهره‌ها اول در ظرف راست هستند.", "هر بار یکی را به چپ ببر؛ وقتی ظرف راست خالی شد، آخرین ردیف صفر و عدد هدف است."),
    NumberBondsTask("g1-world3-number-bonds-7-10-001-a3", 9, "همهٔ جفت‌عددهایی را پیدا کن که با هم ۹ می‌شوند.", "0:9|1:8|2:7|3:6|4:5|5:4|6:3|7:2|8:1|9:0", "از ردیف صفر شروع کن؛ همهٔ مهره‌ها اول در ظرف راست هستند.", "هر بار یکی را به چپ ببر؛ وقتی ظرف راست خالی شد، آخرین ردیف صفر و عدد هدف است."),
    NumberBondsTask("g1-world3-number-bonds-7-10-001-a4", 10, "همهٔ جفت‌عددهایی را پیدا کن که با هم ۱۰ می‌شوند.", "0:10|1:9|2:8|3:7|4:6|5:5|6:4|7:3|8:2|9:1|10:0", "از ردیف صفر شروع کن؛ همهٔ مهره‌ها اول در ظرف راست هستند.", "هر بار یکی را به چپ ببر؛ وقتی ظرف راست خالی شد، آخرین ردیف صفر و عدد هدف است."),
)

private data class GreenGridTask(
    val activityId: String,
    val unit: List<Int>,
    val given: List<Int>,
    val targetColumns: Int,
    val question: String,
    val expected: String,
    val hintOne: String,
    val hintTwo: String,
)

private val greenGridTasks = listOf(
    GreenGridTask("g1-world3-green-grid-pattern-001-a1", listOf(0,1,1,2,1,1), listOf(0,1,1,2,1,1), 1, "ستون سبز بعدی باید در کدام ردیف باشد؟", "0", "در شش ستون اول، خانهٔ سبز یک بار بالا، دو بار وسط و یک بار پایین آمده است.", "جایگاه شش‌ستونی را از ابتدا دوباره بخوان؛ ستون بعدی باید در ردیف بالا باشد."),
    GreenGridTask("g1-world3-green-grid-pattern-001-a2", listOf(0,1,1,2,1,1), listOf(0,1,1,2,1,1), 3, "سه ستون بعدی را با همان تکهٔ تکراری کامل کن.", "0,1,1", "تکهٔ تکراری شش ستون دارد.", "ترتیب آن بالا، وسط، وسط، پایین، وسط، وسط است."),
    GreenGridTask("g1-world3-green-grid-pattern-001-a3", listOf(0,1,1,2,1,1), listOf(0,1,1,2,1,1,0,1,1), 3, "پس از دیدن یک تکهٔ کامل و سه ستون بعدی، سه ستون را ادامه بده.", "2,1,1", "بعد از ستون بالا، وسط و وسط، نوبت خانهٔ پایین است.", "پس از خانهٔ پایین، دو ستون وسط می‌آیند."),
    GreenGridTask("g1-world3-green-grid-pattern-001-a4", listOf(0,1,1,2,1,1), listOf(0,1,1,2,1,1,0,1,1,2,1,1), 6, "شش ستون بعدی را تا پایان یک تکهٔ کامل ادامه بده.", "0,1,1,2,1,1", "هر تکه شش ستون دارد و با خانهٔ سبز بالا شروع می‌شود.", "ترتیب کامل را یک بار دیگر تکرار کن: بالا، وسط، وسط، پایین، وسط، وسط."),
)

/** Page 90 number-bonds preview; uses the existing NumberBondsBoard through ActivityPromptRenderer. */
@Composable
internal fun World3NumberBondsVerticalSliceScreen(onExit: () -> Unit) {
    var stage by rememberSaveable { mutableIntStateOf(1) }
    var handsOnDone by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf<String?>(null) }
    var answer by rememberSaveable { mutableStateOf<String?>(null) }
    var hint by rememberSaveable { mutableIntStateOf(0) }
    var hintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongCount by rememberSaveable { mutableIntStateOf(0) }
    var completed by rememberSaveable { mutableStateOf("") }
    val done = completed.split('|').filter(String::isNotBlank).toSet()
    val task = numberBondsTasks.getOrNull(stage - 3)
    val correct = task != null && answer == task.expected && task.activityId in done
    val canContinue = when (stage) {
        1 -> true
        2 -> handsOnDone
        in 3..6 -> correct
        7 -> true
        else -> false
    }
    fun markDone(id: String) { completed = (done + id).sorted().joinToString("|") }
    LessonStageScaffold(
        lessonTitle = "ترکیب‌های نظام‌دار عددهای ۷ تا ۱۰",
        stageIndex = stage,
        stageCount = NUMBER_BONDS_STAGE_COUNT,
        stageTitle = listOf("","داستان و زمینه‌سازی","مهره‌های واقعی و دو بشقاب","ساخت جفت‌های عدد ۷","خواندن جفت‌ها به شکل جمع","تمرین جفت‌های عدد ۹","انتقال به عدد ۱۰","مرور شواهد یادگیری")[stage],
        continueLabel = if (stage == 7) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stage == 7) onExit() else {
                stage += 1
                draft = null
                answer = null
                hint = 0
            }
        },
    ) {
        when (stage) {
            1 -> {
                StageSceneIllustration("g1-world3-group-sets-001", Modifier.fillMaxWidth().height(166.dp), "مهره‌هایی که میان دو بشقاب تقسیم می‌شوند")
                MascotGuide("تعداد مهره‌ها ثابت می‌ماند؛ هر بار یکی را از بشقاب راست به چپ می‌بریم.", "راهنمای قطب‌نما ترکیب یک عدد به دو گروه را معرفی می‌کند")
                NumberBondsInfo("با جابه‌جایی یکی‌یکی مهره‌ها، همهٔ راه‌های ساختن یک عدد را پیدا می‌کنیم.")
            }
            2 -> {
                NumberBondsHandsOnStage(handsOnDone) { handsOnDone = true }
            }
            in 3..6 -> task?.let {
                NumberBondsActivityStage(
                    task = it,
                    taskNumber = stage - 2,
                    visualFirst = stage == 3,
                    draft = draft,
                    answer = answer,
                    hintLevel = hint,
                    onDraftChanged = { draft = it; answer = null },
                    onSubmit = { value ->
                        answer = value
                        if (value == it.expected) markDone(it.activityId) else wrongCount += 1
                    },
                    onHint = { if (hint < 2) { hint += 1; hintCount += 1 } },
                )
            }
            7 -> NumberBondsEvidence(done, handsOnDone, wrongCount, hintCount)
        }
    }
}

@Composable
private fun NumberBondsHandsOnStage(done: Boolean, onDone: () -> Unit) {
    Text("با مهرهٔ واقعی همهٔ حالت‌ها را بساز", Modifier.fillMaxWidth(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    Text("همهٔ مهره‌ها را در بشقاب راست بگذار. هر بار فقط یک مهره به بشقاب چپ منتقل کن و جفت عددها را روی برگه بنویس. ردیف اول و آخر را که یکی از عددها صفر است، فراموش نکن.", Modifier.fillMaxWidth(), color = AdventurePalette.ink, textAlign = TextAlign.Center)
    NumberBondsInfo("این دست‌ورزی بیرون از برنامه است؛ تأیید آن Attempt یا Progress دیجیتال نمی‌سازد.")
    OutlinedButton(onClick = onDone, enabled = !done, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
        Text(if (done) "دست‌ورزی واقعی انجام شد" else "تمرین ساخت جفت‌عددها با مهرهٔ واقعی را انجام دادم")
    }
}

@Composable
private fun NumberBondsActivityStage(
    task: NumberBondsTask, taskNumber: Int, visualFirst: Boolean, draft: String?, answer: String?, hintLevel: Int,
    onDraftChanged: (String) -> Unit, onSubmit: (String) -> Unit, onHint: () -> Unit,
) {
    Text("عدد هدف " + task.target.toPersianDigits() + " · تمرین " + taskNumber.toPersianDigits() + " از ۴", Modifier.fillMaxWidth(), color = AdventurePalette.muted, textAlign = TextAlign.Center)
    ActivityPromptStateScope(task.activityId) {
        ActivityPromptRenderer(
            prompt = ActivityPrompt.NumberBonds(task.target, task.question, "بشقاب چپ", "بشقاب راست"),
            currentTappedIds = emptyList(),
            isCurrentCorrect = answer == task.expected,
            onTapObject = {},
            onSubmitNumber = {},
            onSubmitChoice = onSubmit,
            onResetCount = {},
            onUndoCount = {},
            interactionDraft = draft,
            onInteractionDraftChanged = onDraftChanged,
            visualFirst = visualFirst,
        )
    }
    if (answer == task.expected) FeedbackNotice("درست است؛ همهٔ جفت‌ها از صفر تا عدد هدف و به ترتیب ثبت شدند.", success = true)
    else if (answer != null) FeedbackNotice("ردیفی جا افتاده یا جابه‌جا شده است؛ از صفر شروع کن و هر بار یک مهره منتقل کن.", success = false)
    OutlinedButton(onClick = onHint, enabled = answer != task.expected && hintLevel < 2, modifier = Modifier.fillMaxWidth().height(48.dp)) {
        Text(if (hintLevel == 0) "راهنمایی می‌خواهم" else if (hintLevel == 1) "راهنمایی بیشتر" else "همهٔ راهنماها نمایش داده شد")
    }
    if (hintLevel > 0) NumberBondsInfo(if (hintLevel == 1) task.hintOne else task.hintTwo)
}

@Composable
private fun NumberBondsEvidence(done: Set<String>, handsOnDone: Boolean, wrong: Int, hints: Int) {
    Text("چهار مجموعهٔ جفت‌عدد را با هم مرور کنیم.", Modifier.fillMaxWidth(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    numberBondsTasks.forEach { task ->
        Surface(Modifier.fillMaxWidth(), color = if (task.activityId in done) AdventurePalette.softGreen else AdventurePalette.softBlue, shape = RoundedCornerShape(12.dp)) {
            Row(Modifier.fillMaxWidth().padding(11.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(if (task.activityId in done) "✓" else "○", color = AdventurePalette.tealDark)
                Column(Modifier.weight(1f)) {
                    Text("ترکیب عدد " + task.target.toPersianDigits(), color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    Text((task.target + 1).toPersianDigits() + " ردیف؛ از صفر تا عدد هدف", color = AdventurePalette.ink)
                }
            }
        }
    }
    NumberBondsInfo("دست‌ورزی واقعی: " + if (handsOnDone) "انجام شد" else "ثبت نشده")
    NumberBondsInfo("مجموعه‌های تکمیل‌شده: " + done.intersect(numberBondsTasks.map { it.activityId }.toSet()).size.toPersianDigits() + " از ۴ · پاسخ‌های نیازمند بازنگری: " + wrong.toPersianDigits() + " · راهنمایی‌ها: " + hints.toPersianDigits())
    NumberBondsInfo("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
}

@Composable
private fun NumberBondsInfo(text: String) {
    Surface(Modifier.fillMaxWidth(), color = AdventurePalette.softBlue, shape = RoundedCornerShape(14.dp)) {
        Text(text, Modifier.padding(12.dp), color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}

/** Page 90 green-grid preview; uses GridPatternContinueBoard and its strict tap order. */
@Composable
internal fun World3GreenGridPatternVerticalSliceScreen(onExit: () -> Unit) {
    var stage by rememberSaveable { mutableIntStateOf(1) }
    var handsOnDone by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf<String?>(null) }
    var answer by rememberSaveable { mutableStateOf<String?>(null) }
    var hint by rememberSaveable { mutableIntStateOf(0) }
    var hintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongCount by rememberSaveable { mutableIntStateOf(0) }
    var completed by rememberSaveable { mutableStateOf("") }
    val done = completed.split('|').filter(String::isNotBlank).toSet()
    val task = greenGridTasks.getOrNull(stage - 3)
    val correct = task != null && answer == task.expected && task.activityId in done
    val canContinue = when (stage) {
        1 -> true
        2 -> handsOnDone
        in 3..6 -> correct
        7 -> true
        else -> false
    }
    fun markDone(id: String) { completed = (done + id).sorted().joinToString("|") }
    LessonStageScaffold(
        lessonTitle = "الگوی شبکه‌ای سه‌ردیفه",
        stageIndex = stage,
        stageCount = GREEN_GRID_STAGE_COUNT,
        stageTitle = listOf("","داستان و زمینه‌سازی","ساخت نوار روی کاغذ شطرنجی","کشف واحد شش‌ستونی","بیان ترتیب تکرار","تمرین هدایت‌شده","تکرار یک واحد کامل","مرور شواهد یادگیری")[stage],
        continueLabel = if (stage == 7) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stage == 7) onExit() else {
                stage += 1
                draft = null
                answer = null
                hint = 0
            }
        },
    ) {
        when (stage) {
            1 -> {
                StageSceneIllustration("g1-world3-number-grid-nine-001", Modifier.fillMaxWidth().height(166.dp), "نوار سه‌ردیفه با خانه‌های سبز در جایگاه‌های تکرارشونده")
                MascotGuide("خانهٔ سبز در هر ستون جابه‌جا می‌شود؛ بعد از شش ستون، همان ترتیب دوباره آغاز می‌شود.", "راهنمای قطب‌نما واحد تکراری نوار سبز را معرفی می‌کند")
                GreenGridInfo("از چپ به راست نگاه کن و جای خانهٔ سبز را در هر ستون دنبال کن.")
                GreenGridInfo("واحد شش‌ستونی: بالا، وسط، وسط، پایین، وسط، وسط.")
            }
            2 -> GreenGridHandsOnStage(handsOnDone) { handsOnDone = true }
            in 3..6 -> task?.let {
                GreenGridActivityStage(
                    task = it,
                    taskNumber = stage - 2,
                    visualFirst = stage == 3,
                    draft = draft,
                    answer = answer,
                    hintLevel = hint,
                    onDraftChanged = { draft = it; answer = null },
                    onSubmit = { value ->
                        answer = value
                        if (value == it.expected) markDone(it.activityId) else wrongCount += 1
                    },
                    onHint = { if (hint < 2) { hint += 1; hintCount += 1 } },
                )
            }
            7 -> GreenGridEvidence(done, handsOnDone, wrongCount, hintCount)
        }
    }
}

@Composable
private fun GreenGridHandsOnStage(done: Boolean, onDone: () -> Unit) {
    Text("تکهٔ تکراری را روی کاغذ بساز", Modifier.fillMaxWidth(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    Text("روی کاغذ شطرنجی سه ردیف بکش. در هر ستون یک خانه را سبز کن و شش ستون اول را به‌عنوان یک تکهٔ تکراری قاب بگیر. سپس همان شش ستون را دوباره از چپ بساز.", Modifier.fillMaxWidth(), color = AdventurePalette.ink, textAlign = TextAlign.Center)
    GreenGridInfo("این تمرین بیرون از برنامه است؛ تأیید آن Attempt یا Progress دیجیتال تولید نمی‌کند.")
    OutlinedButton(onClick = onDone, enabled = !done, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
        Text(if (done) "دست‌ورزی واقعی انجام شد" else "تمرین ساخت نوار سه‌ردیفه را انجام دادم")
    }
}

@Composable
private fun GreenGridActivityStage(
    task: GreenGridTask, taskNumber: Int, visualFirst: Boolean, draft: String?, answer: String?, hintLevel: Int,
    onDraftChanged: (String) -> Unit, onSubmit: (String) -> Unit, onHint: () -> Unit,
) {
    Text("الگو " + taskNumber.toPersianDigits() + " از ۴", Modifier.fillMaxWidth(), color = AdventurePalette.muted, textAlign = TextAlign.Center)
    ActivityPromptStateScope(task.activityId) {
        ActivityPromptRenderer(
            prompt = ActivityPrompt.GridPatternContinue(task.unit, task.given, task.targetColumns, task.question),
            currentTappedIds = emptyList(),
            isCurrentCorrect = answer == task.expected,
            onTapObject = {},
            onSubmitNumber = {},
            onSubmitChoice = onSubmit,
            onResetCount = {},
            onUndoCount = {},
            interactionDraft = draft,
            onInteractionDraftChanged = onDraftChanged,
            visualFirst = visualFirst,
        )
    }
    if (answer == task.expected) FeedbackNotice("درست است؛ جای خانه‌های سبز را به همان ترتیب ادامه دادی.", success = true)
    else if (answer != null) FeedbackNotice("ترتیب را از ستون اول دوباره بخوان؛ انتخاب‌ها باید از چپ به راست باشند.", success = false)
    OutlinedButton(onClick = onHint, enabled = answer != task.expected && hintLevel < 2, modifier = Modifier.fillMaxWidth().height(48.dp)) {
        Text(if (hintLevel == 0) "راهنمایی می‌خواهم" else if (hintLevel == 1) "راهنمایی بیشتر" else "همهٔ راهنماها نمایش داده شد")
    }
    if (hintLevel > 0) GreenGridInfo(if (hintLevel == 1) task.hintOne else task.hintTwo)
}

@Composable
private fun GreenGridEvidence(done: Set<String>, handsOnDone: Boolean, wrong: Int, hints: Int) {
    Text("چهار ادامهٔ الگو را با هم مرور کنیم.", Modifier.fillMaxWidth(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    greenGridTasks.forEachIndexed { index, task ->
        Surface(Modifier.fillMaxWidth(), color = if (task.activityId in done) AdventurePalette.softGreen else AdventurePalette.softBlue, shape = RoundedCornerShape(12.dp)) {
            Row(Modifier.fillMaxWidth().padding(11.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(if (task.activityId in done) "✓" else "○", color = AdventurePalette.tealDark)
                Column(Modifier.weight(1f)) {
                    Text("الگو " + (index + 1).toPersianDigits(), color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    Text("واحد شش‌ستونی · " + task.targetColumns.toPersianDigits() + " ستون تازه", color = AdventurePalette.ink)
                }
            }
        }
    }
    GreenGridInfo("دست‌ورزی با کاغذ: " + if (handsOnDone) "انجام شد" else "ثبت نشده")
    GreenGridInfo("الگوهای تکمیل‌شده: " + done.intersect(greenGridTasks.map { it.activityId }.toSet()).size.toPersianDigits() + " از ۴ · پاسخ‌های نیازمند بازنگری: " + wrong.toPersianDigits() + " · راهنمایی‌ها: " + hints.toPersianDigits())
    GreenGridInfo("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
}

@Composable
private fun GreenGridInfo(text: String) {
    Surface(Modifier.fillMaxWidth(), color = AdventurePalette.softBlue, shape = RoundedCornerShape(14.dp)) {
        Text(text, Modifier.padding(12.dp), color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}
