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

private const val SECTION14_STAGE_COUNT = 7

private data class FingerTask(
    val activityId: String, val total: Int, val removed: Int, val assetId: String,
    val options: List<Int>, val showEquation: Boolean, val answer: Int,
    val instruction: String, val hint1: String, val hint2: String,
    val correct: String, val incorrect: String,
)
private val page93Tasks = listOf(
    FingerTask("g1-world3-finger-subtraction-001-a1", 5, 2, "token.default", listOf(2, 3, 4), false, 3, "انگشت‌های خم‌شده را کنار بگذار و فقط انگشت‌های باز را بشمار.", "اول همهٔ انگشت‌های بالا را ببین.", "دو انگشت خم‌شده را نشمار؛ بقیه را یکی‌یکی بشمار.", "آفرین؛ تعداد انگشت‌های باز را درست شمردی.", "انگشت‌های خم‌شده را کنار بگذار و دوباره انگشت‌های باز را بشمار."),
    FingerTask("g1-world3-finger-subtraction-001-a2", 5, 1, "token.default", listOf(3, 4, 5), true, 4, "علامت − را بخوان؛ یک انگشت را از پنج انگشت کم کن.", "عدد اول تعداد انگشت‌های آغازین است.", "عدد دوم تعداد انگشت‌های خم‌شده است؛ فقط انگشت‌های باز را بشمار.", "آفرین؛ تعداد انگشت‌های باز را درست شمردی.", "انگشت‌های خم‌شده را کنار بگذار و دوباره انگشت‌های باز را بشمار."),
    FingerTask("g1-world3-finger-subtraction-001-a3", 7, 3, "token.default", listOf(3, 4, 5), true, 4, "هفت انگشت را ببین، سه انگشت خم‌شده را کنار بگذار و پاسخ را انتخاب کن.", "ابتدا پنج انگشت دست اول را بشمار؛ سپس دست دوم را هم ببین.", "سه انگشت خم‌شده را کنار بگذار؛ انگشت‌های باز باقی می‌مانند.", "آفرین؛ تعداد انگشت‌های باز را درست شمردی.", "انگشت‌های خم‌شده را کنار بگذار و دوباره انگشت‌های باز را بشمار."),
    FingerTask("g1-world3-finger-subtraction-001-a4", 8, 4, "token.default", listOf(3, 4, 5), true, 4, "هر دو دست را بررسی کن؛ چهار انگشت خم‌شده را نشمار و تعداد بازها را انتخاب کن.", "هشت انگشت روی دو دست پخش شده‌اند.", "چهار انگشت خم‌شده را کنار بگذار و فقط بقیه را بشمار.", "آفرین؛ تعداد انگشت‌های باز را درست شمردی.", "انگشت‌های خم‌شده را کنار بگذار و دوباره انگشت‌های باز را بشمار.")
)

private data class StoryTask(
    val activityId: String, val story: String, val objectName: String, val assetId: String,
    val total: Int, val went: Int, val remained: Int, val options: List<Int>,
    val question: String, val instruction: String, val answer: String,
    val hint1: String, val hint2: String, val correct: String, val incorrect: String, val explanation: String,
)
private val page94Tasks = listOf(
    StoryTask("g1-world3-were-went-remained-001-a1", "برگ‌های باغچه", "برگ", "leaf.token", 8, 3, 5, listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10), "چند برگ بودند، چند برگ رفتند و چند برگ ماندند؟", "سه قاب برگ‌های باغچه را از چپ بخوان و عدد هر قاب را در خانهٔ خودش بنویس.", "8|3|5", "از قاب سمت چپ شروع کن؛ آن قاب نشان می‌دهد اول چندتا بودند.", "عدد قاب وسط برای «رفتند» است؛ عدد قاب سمت راست برای «ماندند» است.", "آفرین؛ هر سه عدد را در جای درست گذاشتی.", "سه قاب را از چپ دوباره بخوان؛ عدد رفتند باید وسط و عدد ماندند باید آخر باشد.", "در این قصه، همهٔ چیزهایی که بودند به دو گروه تقسیم می‌شوند: آن‌هایی که رفتند و آن‌هایی که ماندند. پس عدد قاب اول برابر مجموع دو قاب بعدی است."),
    StoryTask("g1-world3-were-went-remained-001-a2", "مهره‌های بازی", "مهره", "bead.teal", 7, 2, 5, listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10), "چند مهره بودند، چند مهره رفتند و چند مهره ماندند؟", "سه قاب مهره‌های بازی را از چپ بخوان و عدد هر قاب را در خانهٔ خودش بنویس.", "7|2|5", "از قاب سمت چپ شروع کن؛ آن قاب نشان می‌دهد اول چندتا بودند.", "عدد قاب وسط برای «رفتند» است؛ عدد قاب سمت راست برای «ماندند» است.", "آفرین؛ هر سه عدد را در جای درست گذاشتی.", "سه قاب را از چپ دوباره بخوان؛ عدد رفتند باید وسط و عدد ماندند باید آخر باشد.", "در این قصه، همهٔ چیزهایی که بودند به دو گروه تقسیم می‌شوند: آن‌هایی که رفتند و آن‌هایی که ماندند. پس عدد قاب اول برابر مجموع دو قاب بعدی است."),
    StoryTask("g1-world3-were-went-remained-001-a3", "نشان‌های روی میز", "نشان", "token.default", 9, 4, 5, listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10), "چند نشان بودند، چند نشان رفتند و چند نشان ماندند؟", "سه قاب نشان‌های روی میز را از چپ بخوان و عدد هر قاب را در خانهٔ خودش بنویس.", "9|4|5", "از قاب سمت چپ شروع کن؛ آن قاب نشان می‌دهد اول چندتا بودند.", "عدد قاب وسط برای «رفتند» است؛ عدد قاب سمت راست برای «ماندند» است.", "آفرین؛ هر سه عدد را در جای درست گذاشتی.", "سه قاب را از چپ دوباره بخوان؛ عدد رفتند باید وسط و عدد ماندند باید آخر باشد.", "در این قصه، همهٔ چیزهایی که بودند به دو گروه تقسیم می‌شوند: آن‌هایی که رفتند و آن‌هایی که ماندند. پس عدد قاب اول برابر مجموع دو قاب بعدی است."),
    StoryTask("g1-world3-were-went-remained-001-a4", "نقطه‌های روی برگه", "نقطه", "grid.point", 6, 2, 4, listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10), "چند نقطه بودند، چند نقطه رفتند و چند نقطه ماندند؟", "سه قاب نقطه‌های روی برگه را از چپ بخوان و عدد هر قاب را در خانهٔ خودش بنویس.", "6|2|4", "از قاب سمت چپ شروع کن؛ آن قاب نشان می‌دهد اول چندتا بودند.", "عدد قاب وسط برای «رفتند» است؛ عدد قاب سمت راست برای «ماندند» است.", "آفرین؛ هر سه عدد را در جای درست گذاشتی.", "سه قاب را از چپ دوباره بخوان؛ عدد رفتند باید وسط و عدد ماندند باید آخر باشد.", "در این قصه، همهٔ چیزهایی که بودند به دو گروه تقسیم می‌شوند: آن‌هایی که رفتند و آن‌هایی که ماندند. پس عدد قاب اول برابر مجموع دو قاب بعدی است.")
)

/** Page 93: physical finger manipulation precedes the minus/equality equation. */
@Composable
internal fun World3FingerSubtractionVerticalSliceScreen(onExit: () -> Unit) {
    var stage by rememberSaveable { mutableIntStateOf(1) }
    var handsOn by rememberSaveable { mutableStateOf(false) }
    var answer by rememberSaveable { mutableIntStateOf(-1) }
    var hints by rememberSaveable { mutableIntStateOf(0) }
    var hintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongCount by rememberSaveable { mutableIntStateOf(0) }
    var doneRaw by rememberSaveable { mutableStateOf("") }
    val done = doneRaw.split('|').filter(String::isNotBlank).toSet()
    val task = page93Tasks.getOrNull(stage - 3)
    val solved = task != null && answer == task.answer && task.activityId in done
    val canContinue = when (stage) { 1 -> true; 2 -> handsOn; in 3..6 -> solved; else -> true }
    fun markDone(id: String) { doneRaw = (done + id).sorted().joinToString("|") }

    LessonStageScaffold(
        lessonTitle = "تفریق با انگشت‌ها",
        stageIndex = stage,
        stageCount = SECTION14_STAGE_COUNT,
        stageTitle = listOf("", "داستان آغاز بخش", "خم‌کردن انگشت‌های واقعی", "مدل دیداری بدون نماد", "معرفی علامت‌های − و =", "تمرین هدایت‌شده", "انتقال با دو دست", "مرور شواهد یادگیری")[stage],
        continueLabel = if (stage == 7) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = { if (stage == 7) onExit() else { stage++; answer = -1; hints = 0 } },
    ) {
        when (stage) {
            1 -> {
                StageSceneIllustration("g1-world3-group-sets-001", Modifier.fillMaxWidth().height(150.dp), "دستی که چند انگشت آن خم می‌شوند و بقیه باز می‌مانند")
                MascotGuide("همهٔ انگشت‌ها را ببین؛ چندتا را خم کن و بعد انگشت‌های باز را بشمار.", "راهنمای قطب‌نما تفریق با انگشت را معرفی می‌کند")
                S14InfoCard("صفحهٔ ۹۲ آغاز بخش ۱۴ است؛ قصهٔ «بودند، رفتند، ماندند» در درس جداگانهٔ صفحهٔ ۹۴ می‌آید.")
            }
            2 -> {
                S14Heading("با دست خودت امتحان کن")
                S14Step("۱", "همهٔ انگشت‌های یک دست را بالا بگیر.")
                S14Step("۲", "به تعداد گفته‌شده، انگشت‌ها را آرام خم کن.")
                S14Step("۳", "انگشت‌های باز را یکی‌یکی بشمار.")
                S14InfoCard("این تمرین بیرون از برنامه است و Attempt یا Progress دیجیتال نمی‌سازد.")
                S14Confirm(handsOn, "تمرین خم‌کردن انگشت‌های واقعی را انجام دادم") { handsOn = true }
            }
            in 3..6 -> task?.let { current ->
                Text("تمرین " + (stage - 2).toPersianDigits() + " از ۴", Modifier.fillMaxWidth(), color = AdventurePalette.muted, textAlign = TextAlign.Center)
                Text(current.instruction, Modifier.fillMaxWidth(), color = AdventurePalette.ink, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
                ActivityPromptStateScope(current.activityId) {
                    ActivityPromptRenderer(
                        prompt = ActivityPrompt.RemoveObjects(
                            totalCount = current.total,
                            removedCount = current.removed,
                            objectAssetId = current.assetId,
                            answerOptions = current.options,
                            visualMode = "finger_subtraction",
                            showEquation = current.showEquation,
                        ),
                        currentTappedIds = emptyList(),
                        isCurrentCorrect = answer == current.answer,
                        onTapObject = {},
                        onSubmitNumber = { value ->
                            answer = value
                            if (value == current.answer) markDone(current.activityId) else wrongCount++
                        },
                        onSubmitChoice = {},
                        onResetCount = {},
                        onUndoCount = {},
                        interactionDraft = null,
                        onInteractionDraftChanged = {},
                        visualFirst = stage == 3,
                    )
                }
                when {
                    answer == current.answer -> FeedbackNotice(current.correct, success = true)
                    answer >= 0 -> FeedbackNotice(current.incorrect, success = false)
                }
                OutlinedButton(
                    onClick = { if (hints < 2) { hints++; hintCount++ } },
                    enabled = answer != current.answer && hints < 2,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) { Text(if (hints == 0) "راهنمایی می‌خواهم" else if (hints == 1) "راهنمایی بیشتر" else "همهٔ راهنماها نمایش داده شد") }
                if (hints > 0) S14InfoCard(if (hints == 1) current.hint1 else current.hint2)
                if (current.showEquation) S14InfoCard("علامت − تعدادی را از مقدار آغازین برمی‌دارد؛ علامت = دو طرف رابطه را برابر نشان می‌دهد.")
            }
            7 -> {
                S14Heading("چهار تمرین انگشتی را مرور کنیم.")
                page93Tasks.forEachIndexed { index, item ->
                    val complete = item.activityId in done
                    Surface(Modifier.fillMaxWidth(), color = if (complete) AdventurePalette.softGreen else AdventurePalette.softBlue, shape = RoundedCornerShape(12.dp)) {
                        Row(Modifier.fillMaxWidth().padding(11.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text(if (complete) "✓" else "○", color = AdventurePalette.tealDark)
                            Column(Modifier.weight(1f)) {
                                Text("تمرین " + (index + 1).toPersianDigits(), color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                                Text(item.total.toPersianDigits() + " − " + item.removed.toPersianDigits(), color = AdventurePalette.ink)
                            }
                        }
                    }
                }
                S14InfoCard("دست‌ورزی واقعی: " + if (handsOn) "انجام شد" else "ثبت نشده")
                S14InfoCard("تمرین‌های تکمیل‌شده: " + done.intersect(page93Tasks.map { it.activityId }.toSet()).size.toPersianDigits() + " از ۴ · پاسخ‌های نیازمند بازنگری: " + wrongCount.toPersianDigits() + " · راهنمایی‌ها: " + hintCount.toPersianDigits())
                S14InfoCard("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            }
        }
    }
}

/** Page 94: three ordered semantic frames appear before the subtraction equation. */
@Composable
internal fun World3WereWentRemainedVerticalSliceScreen(onExit: () -> Unit) {
    var stage by rememberSaveable { mutableIntStateOf(1) }
    var handsOn by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf<String?>(null) }
    var submitted by rememberSaveable { mutableStateOf<String?>(null) }
    var hints by rememberSaveable { mutableIntStateOf(0) }
    var hintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongCount by rememberSaveable { mutableIntStateOf(0) }
    var doneRaw by rememberSaveable { mutableStateOf("") }
    val done = doneRaw.split('|').filter(String::isNotBlank).toSet()
    val task = page94Tasks.getOrNull(stage - 3)
    val solved = task != null && submitted == task.answer && task.activityId in done
    val canContinue = when (stage) { 1 -> true; 2 -> handsOn; in 3..6 -> solved; else -> true }
    fun markDone(id: String) { doneRaw = (done + id).sorted().joinToString("|") }

    LessonStageScaffold(
        lessonTitle = "بودند، رفتند، ماندند",
        stageIndex = stage,
        stageCount = SECTION14_STAGE_COUNT,
        stageTitle = listOf("", "داستان سه قاب", "شمارش با مهره‌های واقعی", "دیدن قاب‌ها", "معرفی عبارت تفریق", "تمرین هدایت‌شده", "انتقال به داستان تازه", "مرور شواهد یادگیری")[stage],
        continueLabel = if (stage == 7) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = { if (stage == 7) onExit() else { stage++; draft = null; submitted = null; hints = 0 } },
    ) {
        when (stage) {
            1 -> {
                StageSceneIllustration("g1-world3-group-sets-001", Modifier.fillMaxWidth().height(150.dp), "سه قاب جدا برای چیزهایی که بودند، رفتند و ماندند")
                MascotGuide("اول همه را می‌بینیم؛ بعد چندتا می‌روند و بقیه می‌مانند.", "راهنمای قطب‌نما داستان سه قاب را معرفی می‌کند")
                S14InfoCard("از چپ به راست نگاه کن: بودند، رفتند، ماندند.")
            }
            2 -> {
                S14Heading("با سه گروه و دو ظرف تمرین کن")
                S14Step("۱", "تعداد آغازین را در گروه «بودند» بچین و بشمار.")
                S14Step("۲", "چند مهره را به ظرف دوم ببر؛ آن‌ها «رفتند».")
                S14Step("۳", "مهره‌های باقی‌مانده را بشمار؛ آن‌ها «ماندند».")
                S14InfoCard("سه عدد را به ترتیب روی کاغذ بنویس. این تمرین واقعی است و Attempt دیجیتال تولید نمی‌کند.")
                S14Confirm(handsOn, "تمرین سه قاب با مهره‌های واقعی را انجام دادم") { handsOn = true }
            }
            in 3..6 -> task?.let { current ->
                Text("داستان " + (stage - 2).toPersianDigits() + " از ۴", Modifier.fillMaxWidth(), color = AdventurePalette.muted, textAlign = TextAlign.Center)
                ActivityPromptStateScope(current.activityId) {
                    ActivityPromptRenderer(
                        prompt = ActivityPrompt.WereWentRemained(
                            storyTitleFa = current.story,
                            objectNameFa = current.objectName,
                            objectAssetId = current.assetId,
                            totalCount = current.total,
                            wentCount = current.went,
                            remainedCount = current.remained,
                            numberOptions = current.options,
                            questionFa = current.question,
                        ),
                        currentTappedIds = emptyList(),
                        isCurrentCorrect = submitted == current.answer,
                        onTapObject = {},
                        onSubmitNumber = {},
                        onSubmitChoice = { value ->
                            submitted = value
                            if (value == current.answer) markDone(current.activityId) else wrongCount++
                        },
                        onResetCount = {},
                        onUndoCount = {},
                        interactionDraft = draft,
                        onInteractionDraftChanged = { draft = it; submitted = null },
                        visualFirst = stage == 3,
                    )
                }
                when {
                    submitted == current.answer -> {
                        FeedbackNotice(current.correct, success = true)
                        S14InfoCard(current.explanation)
                    }
                    submitted != null -> FeedbackNotice(current.incorrect, success = false)
                }
                OutlinedButton(
                    onClick = { if (hints < 2) { hints++; hintCount++ } },
                    enabled = submitted != current.answer && hints < 2,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) { Text(if (hints == 0) "راهنمایی می‌خواهم" else if (hints == 1) "راهنمایی بیشتر" else "همهٔ راهنماها نمایش داده شد") }
                if (hints > 0) S14InfoCard(if (hints == 1) current.hint1 else current.hint2)
            }
            7 -> {
                S14Heading("چهار داستان را با هم مرور کنیم.")
                page94Tasks.forEach { item ->
                    val complete = item.activityId in done
                    Surface(Modifier.fillMaxWidth(), color = if (complete) AdventurePalette.softGreen else AdventurePalette.softBlue, shape = RoundedCornerShape(12.dp)) {
                        Row(Modifier.fillMaxWidth().padding(11.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text(if (complete) "✓" else "○", color = AdventurePalette.tealDark)
                            Column(Modifier.weight(1f)) {
                                Text(item.story, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                                Text(item.total.toPersianDigits() + " · " + item.went.toPersianDigits() + " · " + item.remained.toPersianDigits(), color = AdventurePalette.ink)
                            }
                        }
                    }
                }
                S14InfoCard("دست‌ورزی واقعی: " + if (handsOn) "انجام شد" else "ثبت نشده")
                S14InfoCard("داستان‌های تکمیل‌شده: " + done.intersect(page94Tasks.map { it.activityId }.toSet()).size.toPersianDigits() + " از ۴ · پاسخ‌های نیازمند بازنگری: " + wrongCount.toPersianDigits() + " · راهنمایی‌ها: " + hintCount.toPersianDigits())
                S14InfoCard("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress و Resume را تغییر نمی‌دهد.")
            }
        }
    }
}

@Composable
private fun S14Heading(text: String) {
    Text(text, Modifier.fillMaxWidth(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
}
@Composable
private fun S14Step(number: String, text: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Surface(color = AdventurePalette.softGreen, shape = RoundedCornerShape(10.dp)) {
            Text(number, Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
        }
        Text(text, Modifier.weight(1f), color = AdventurePalette.ink)
    }
}
@Composable
private fun S14Confirm(done: Boolean, label: String, onDone: () -> Unit) {
    OutlinedButton(onClick = onDone, enabled = !done, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
        Text(if (done) "انجام شد" else label)
    }
}
@Composable
private fun S14InfoCard(text: String) {
    Surface(Modifier.fillMaxWidth(), color = AdventurePalette.softBlue, shape = RoundedCornerShape(14.dp)) {
        Text(text, Modifier.padding(12.dp), color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}
