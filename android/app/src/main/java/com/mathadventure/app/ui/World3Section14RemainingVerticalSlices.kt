package com.mathadventure.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import com.mathadventure.app.core.learning.EvaluationResult
import com.mathadventure.app.ui.theme.AdventurePalette

private const val SECTION14_STAGE_COUNT = 7

private data class Section14NumericTask(
    val activityId: String,
    val prompt: ActivityPrompt,
    val expected: Int,
    val questionFa: String,
    val hintOneFa: String,
    val hintTwoFa: String,
    val correctFeedbackFa: String,
    val incorrectFeedbackFa: String,
    val explanationFa: String,
)

private val page95AdditionTasks = listOf(
    Section14NumericTask(
        "g1-world3-page95-addition-001-a1",
        ActivityPrompt.CombineGroups(2, 3, "bead.teal", listOf(4, 5, 6), questionFa = "دو گروه مهره را یکی کن؛ همهٔ مهره‌ها چندتا می‌شوند؟"),
        5, "دو گروه مهره را یکی کن؛ همهٔ مهره‌ها چندتا می‌شوند؟",
        "هر گروه را جداگانه بشمار.",
        "همهٔ مهره‌های دو گروه را در سینی مشترک جمع کن و دوباره بشمار.",
        "درست است؛ دو گروه را یکی کردی و کل را شمردی.",
        "هر گروه را جداگانه بشمار و سپس مهره‌ها را در سینی مشترک یکی کن.",
        "برد ترکیب دو گروه را مدل می‌کند؛ پاسخ فقط پس از تکمیل انتقال همهٔ مهره‌ها ثبت می‌شود.",
    ),
    Section14NumericTask(
        "g1-world3-page95-addition-001-a2",
        ActivityPrompt.CombineGroups(4, 2, "bead.teal", listOf(5, 6, 7), questionFa = "عبارت ۴ + ۲ را بخوان؛ تعداد کل را پیدا کن."),
        6, "عبارت ۴ + ۲ را بخوان؛ تعداد کل را پیدا کن.",
        "هر گروه را جداگانه بشمار.",
        "همهٔ مهره‌های دو گروه را در سینی مشترک جمع کن و دوباره بشمار.",
        "درست است؛ دو گروه را یکی کردی و کل را شمردی.",
        "هر گروه را جداگانه بشمار و سپس مهره‌ها را در سینی مشترک یکی کن.",
        "برد ترکیب دو گروه را مدل می‌کند؛ پاسخ فقط پس از تکمیل انتقال همهٔ مهره‌ها ثبت می‌شود.",
    ),
    Section14NumericTask(
        "g1-world3-page95-addition-001-a3",
        ActivityPrompt.CombineGroups(3, 4, "bead.teal", listOf(6, 7, 8), questionFa = "سه مهره و چهار مهره را ترکیب کن؛ حاصل چند است؟"),
        7, "سه مهره و چهار مهره را ترکیب کن؛ حاصل چند است؟",
        "هر گروه را جداگانه بشمار.",
        "همهٔ مهره‌های دو گروه را در سینی مشترک جمع کن و دوباره بشمار.",
        "درست است؛ دو گروه را یکی کردی و کل را شمردی.",
        "هر گروه را جداگانه بشمار و سپس مهره‌ها را در سینی مشترک یکی کن.",
        "برد ترکیب دو گروه را مدل می‌کند؛ پاسخ فقط پس از تکمیل انتقال همهٔ مهره‌ها ثبت می‌شود.",
    ),
    Section14NumericTask(
        "g1-world3-page95-addition-001-a4",
        ActivityPrompt.CombineGroups(5, 2, "bead.teal", listOf(6, 7, 8), questionFa = "در دو سبد تازه ۵ و ۲ مهره هست؛ پس از ترکیب چند مهره داریم؟"),
        7, "در دو سبد تازه ۵ و ۲ مهره هست؛ پس از ترکیب چند مهره داریم؟",
        "هر گروه را جداگانه بشمار.",
        "همهٔ مهره‌های دو گروه را در سینی مشترک جمع کن و دوباره بشمار.",
        "درست است؛ دو گروه را یکی کردی و کل را شمردی.",
        "هر گروه را جداگانه بشمار و سپس مهره‌ها را در سینی مشترک یکی کن.",
        "برد ترکیب دو گروه را مدل می‌کند؛ پاسخ فقط پس از تکمیل انتقال همهٔ مهره‌ها ثبت می‌شود.",
    ),
)

private val page96SubtractionTasks = listOf(
    Section14NumericTask(
        "g1-world3-page96-subtraction-001-a1",
        ActivityPrompt.RemoveObjects(6, 2, "token.default", listOf(3, 4, 5), visualMode = "objects", showEquation = false),
        4, "همهٔ مهره‌ها را ببین؛ دو مهره را بردار و باقی‌مانده را بشمار.",
        "اول تعداد همهٔ مهره‌ها را بشمار.",
        "مهره‌های برداشته‌شده را کنار بگذار و فقط باقی‌مانده‌ها را بشمار.",
        "درست است؛ تعداد باقی‌مانده را شمردی.",
        "مهره‌های برداشته‌شده را از مهره‌های باقی‌مانده جدا کن و دوباره بشمار.",
        "برد حذف مهره‌ها را مدل می‌کند؛ نماد − پس از تجربهٔ دیداری عمل برداشتن وارد می‌شود.",
    ),
    Section14NumericTask(
        "g1-world3-page96-subtraction-001-a2",
        ActivityPrompt.RemoveObjects(8, 3, "token.default", listOf(4, 5, 6), visualMode = "objects", showEquation = true),
        5, "عبارت ۸ − ۳ را بخوان؛ چند مهره باقی می‌ماند؟",
        "اول تعداد همهٔ مهره‌ها را بشمار.",
        "مهره‌های برداشته‌شده را کنار بگذار و فقط باقی‌مانده‌ها را بشمار.",
        "درست است؛ تعداد باقی‌مانده را شمردی.",
        "مهره‌های برداشته‌شده را از مهره‌های باقی‌مانده جدا کن و دوباره بشمار.",
        "برد حذف مهره‌ها را مدل می‌کند؛ نماد − پس از تجربهٔ دیداری عمل برداشتن وارد می‌شود.",
    ),
    Section14NumericTask(
        "g1-world3-page96-subtraction-001-a3",
        ActivityPrompt.RemoveObjects(7, 2, "token.default", listOf(4, 5, 6), visualMode = "objects", showEquation = true),
        5, "از هفت مهره، دو مهره را کنار بگذار و باقی‌مانده را پیدا کن.",
        "اول تعداد همهٔ مهره‌ها را بشمار.",
        "مهره‌های برداشته‌شده را کنار بگذار و فقط باقی‌مانده‌ها را بشمار.",
        "درست است؛ تعداد باقی‌مانده را شمردی.",
        "مهره‌های برداشته‌شده را از مهره‌های باقی‌مانده جدا کن و دوباره بشمار.",
        "برد حذف مهره‌ها را مدل می‌کند؛ نماد − پس از تجربهٔ دیداری عمل برداشتن وارد می‌شود.",
    ),
    Section14NumericTask(
        "g1-world3-page96-subtraction-001-a4",
        ActivityPrompt.RemoveObjects(9, 4, "token.default", listOf(4, 5, 6), visualMode = "objects", showEquation = true),
        5, "از نه مهره، چهار مهره بردار؛ چندتا می‌ماند؟",
        "اول تعداد همهٔ مهره‌ها را بشمار.",
        "مهره‌های برداشته‌شده را کنار بگذار و فقط باقی‌مانده‌ها را بشمار.",
        "درست است؛ تعداد باقی‌مانده را شمردی.",
        "مهره‌های برداشته‌شده را از مهره‌های باقی‌مانده جدا کن و دوباره بشمار.",
        "برد حذف مهره‌ها را مدل می‌کند؛ نماد − پس از تجربهٔ دیداری عمل برداشتن وارد می‌شود.",
    ),
)

private val page96MeasurementTasks = listOf(
    Section14NumericTask(
        "g1-world3-page96-measure-small-units-001-a1",
        ActivityPrompt.MeasureLength(2, "نوار شکل اول", "paper_clip", "گیره‌های هم‌اندازه", "نوار شکل اول را با گیره‌های هم‌اندازه اندازه بگیر؛ چند واحد شد؟", listOf(1, 2, 3)),
        2, "نوار شکل اول را با گیره‌های هم‌اندازه اندازه بگیر؛ چند واحد شد؟",
        "از یک سر شکل شروع کن.",
        "گیره‌ها را هم‌اندازه و بدون فاصله، پشت سر هم قرار بده و تعدادشان را بشمار.",
        "درست است؛ واحدها را پیوسته شمردی.",
        "واحدها باید هم‌اندازه باشند و فاصله یا هم‌پوشانی نداشته باشند.",
        "این برد یک طول را با واحدهای تکراری می‌سنجد؛ مقایسهٔ دو طول در گفت‌وگوی آموزگار جدا می‌ماند.",
    ),
    Section14NumericTask(
        "g1-world3-page96-measure-small-units-001-a2",
        ActivityPrompt.MeasureLength(4, "مسیر شکل دوم", "paper_clip", "گیره‌های هم‌اندازه", "طول مسیر شکل دوم چند گیرهٔ هم‌اندازه است؟", listOf(3, 4, 5)),
        4, "طول مسیر شکل دوم چند گیرهٔ هم‌اندازه است؟",
        "از یک سر شکل شروع کن.",
        "گیره‌ها را هم‌اندازه و بدون فاصله، پشت سر هم قرار بده و تعدادشان را بشمار.",
        "درست است؛ واحدها را پیوسته شمردی.",
        "واحدها باید هم‌اندازه باشند و فاصله یا هم‌پوشانی نداشته باشند.",
        "این برد یک طول را با واحدهای تکراری می‌سنجد؛ مقایسهٔ دو طول در گفت‌وگوی آموزگار جدا می‌ماند.",
    ),
    Section14NumericTask(
        "g1-world3-page96-measure-small-units-001-a3",
        ActivityPrompt.MeasureLength(3, "لبهٔ شکل سوم", "paper_clip", "گیره‌های هم‌اندازه", "لبهٔ شکل سوم را با همان گیره‌ها اندازه بگیر.", listOf(2, 3, 4)),
        3, "لبهٔ شکل سوم را با همان گیره‌ها اندازه بگیر.",
        "از یک سر شکل شروع کن.",
        "گیره‌ها را هم‌اندازه و بدون فاصله، پشت سر هم قرار بده و تعدادشان را بشمار.",
        "درست است؛ واحدها را پیوسته شمردی.",
        "واحدها باید هم‌اندازه باشند و فاصله یا هم‌پوشانی نداشته باشند.",
        "این برد یک طول را با واحدهای تکراری می‌سنجد؛ مقایسهٔ دو طول در گفت‌وگوی آموزگار جدا می‌ماند.",
    ),
    Section14NumericTask(
        "g1-world3-page96-measure-small-units-001-a4",
        ActivityPrompt.MeasureLength(5, "خط شکل تازه", "paper_clip", "گیره‌های هم‌اندازه", "واحدهای هم‌اندازه را بدون فاصله کنار هم بگذار و تعدادشان را پیدا کن.", listOf(4, 5, 6)),
        5, "واحدهای هم‌اندازه را بدون فاصله کنار هم بگذار و تعدادشان را پیدا کن.",
        "از یک سر شکل شروع کن.",
        "گیره‌ها را هم‌اندازه و بدون فاصله، پشت سر هم قرار بده و تعدادشان را بشمار.",
        "درست است؛ واحدها را پیوسته شمردی.",
        "واحدها باید هم‌اندازه باشند و فاصله یا هم‌پوشانی نداشته باشند.",
        "این برد یک طول را با واحدهای تکراری می‌سنجد؛ مقایسهٔ دو طول در گفت‌وگوی آموزگار جدا می‌ماند.",
    ),
)

/** Page 95: isolated QA preview of the authored two-group addition Candidates. */
@Composable
internal fun World3Page95AdditionVerticalSliceScreen(onExit: () -> Unit) {
    Section14NumericVerticalSliceScreen(
        lessonTitle = "ترکیب دو گروه",
        storyTitle = "دو سبد به شهر رسیده‌اند",
        storyMessage = "هر سبد چند مهره دارد؛ وقتی دو گروه را یکی کنیم، تعداد کل را پیدا می‌کنیم.",
        storyDescription = "دو گروه مهره و یک سینی مشترک برای تمرین ترکیب",
        storyBody = "اول هر گروه را جدا ببین؛ سپس همهٔ مهره‌ها را در یک سینی مشترک جمع کن.",
        handsOnTitle = "دو گروه واقعی بساز و ترکیب کن",
        handsOnInstruction = "با مهره یا چینه دو گروه بساز، هرکدام را جداگانه بشمار و همه را در یک سینی بریز. مجموع این تمرین‌ها حداکثر ده است.",
        handsOnButton = "تمرین ترکیب دو گروه با مهرهٔ واقعی را انجام دادم",
        tasks = page95AdditionTasks,
        onExit = onExit,
        sourceNote = "این مسیر پیش‌نمایش QA و محتوای Draft است؛ جدول شگفت‌انگیز صفحه تا بررسی تصویر PDF عمداً دیجیتالی نشده است.",
        stageFourTitle = "خواندن نماد جمع",
    )
}

/** Page 96: visual removal comes first; the minus/equal expression appears from Activity 2 onward. */
@Composable
internal fun World3Page96SubtractionVerticalSliceScreen(onExit: () -> Unit) {
    Section14NumericVerticalSliceScreen(
        lessonTitle = "برداشتن و شمردن باقی‌مانده",
        storyTitle = "مهره‌ها از روی میز برداشته می‌شوند",
        storyMessage = "چند مهره داریم؛ بعضی را کنار می‌گذاریم و بعد می‌بینیم چند مهره مانده است.",
        storyDescription = "مهره‌های روی میز و ظرف جداگانه برای مهره‌های برداشته‌شده",
        storyBody = "اول با مهره‌ها عمل برداشتن را تجربه می‌کنیم؛ هنوز نیازی به نماد نیست.",
        handsOnTitle = "با مهره‌های واقعی بردار و بشمار",
        handsOnInstruction = "تعداد آغازین را بساز، مهره‌های گفته‌شده را به ظرف دیگری منتقل کن و فقط باقی‌مانده را بشمار.",
        handsOnButton = "تمرین برداشتن مهره‌های واقعی را انجام دادم",
        tasks = page96SubtractionTasks,
        onExit = onExit,
        sourceNote = "Candidate صفحهٔ ۹۶ تا تطبیق تصویری PDF رسمی چاپ ۱۴۰۵ و بازبینی آموزگار تأیید نشده است.",
        stageFourTitle = "معرفی نماد تفریق",
    )
}

/** Page 96: physical equal-sized clips remain the hands-on source; the native board models one length. */
@Composable
internal fun World3Page96MeasurementVerticalSliceScreen(onExit: () -> Unit) {
    Section14NumericVerticalSliceScreen(
        lessonTitle = "اندازه‌گیری با گیره‌های هم‌اندازه",
        storyTitle = "طول یک نوار را اندازه می‌گیریم",
        storyMessage = "برای اندازه‌گیری، واحدها باید هم‌اندازه باشند و بدون فاصله کنار هم قرار بگیرند.",
        storyDescription = "یک نوار و ردیفی از گیره‌های هم‌اندازه برای اندازه‌گیری",
        storyBody = "از یک نقطهٔ شروع ثابت حرکت کن؛ واحدهای کوچک را یکی‌یکی و بدون فاصله بشمار.",
        handsOnTitle = "با گیره‌های واقعی اندازه بگیر",
        handsOnInstruction = "یک نوار کاغذی را از یک سر با گیره‌های هم‌اندازه بپوشان. گیره‌ها نباید فاصله داشته باشند یا روی هم بیفتند.",
        handsOnButton = "تمرین اندازه‌گیری با گیره‌های واقعی را انجام دادم",
        tasks = page96MeasurementTasks,
        onExit = onExit,
        sourceNote = "این برد فقط یک طول را با واحدهای تکراری می‌سنجد؛ مقایسهٔ دو طول به گفت‌وگوی جداگانهٔ آموزگار نیاز دارد.",
        stageFourTitle = "قاعدهٔ واحدهای هم‌اندازه",
    )
}

@Composable
private fun Section14NumericVerticalSliceScreen(
    lessonTitle: String,
    storyTitle: String,
    storyMessage: String,
    storyDescription: String,
    storyBody: String,
    handsOnTitle: String,
    handsOnInstruction: String,
    handsOnButton: String,
    tasks: List<Section14NumericTask>,
    onExit: () -> Unit,
    sourceNote: String,
    stageFourTitle: String,
) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnDone by rememberSaveable { mutableStateOf(false) }
    var answer by rememberSaveable { mutableIntStateOf(-1) }
    var draft by rememberSaveable { mutableStateOf<String?>(null) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var hintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongCount by rememberSaveable { mutableIntStateOf(0) }
    var completedRaw by rememberSaveable { mutableStateOf("") }

    val completed = completedRaw.split('|').filter(String::isNotBlank).toSet()
    val task = tasks.getOrNull(stageIndex - 3)
    val answeredCorrectly = task != null && answer == task.expected
    val canContinue = when (stageIndex) {
        1 -> true
        2 -> handsOnDone
        in 3..6 -> answeredCorrectly
        7 -> true
        else -> false
    }

    fun markCompleted(activityId: String) {
        completedRaw = (completed + activityId).sorted().joinToString("|")
    }

    fun revealHint() {
        if (hintLevel < 2) {
            hintLevel += 1
            hintCount += 1
        }
    }

    LessonStageScaffold(
        lessonTitle = lessonTitle,
        stageIndex = stageIndex,
        stageCount = SECTION14_STAGE_COUNT,
        stageTitle = when (stageIndex) {
            1 -> "داستان و زمینه‌سازی"
            2 -> "دست‌ورزی با ابزار واقعی"
            3 -> "بازنمایی دیداری"
            4 -> stageFourTitle
            5 -> "تمرین هدایت‌شده"
            6 -> "انتقال به موقعیت تازه"
            else -> "مرور شواهد یادگیری"
        },
        continueLabel = if (stageIndex == SECTION14_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == SECTION14_STAGE_COUNT) {
                onExit()
            } else {
                stageIndex += 1
                answer = -1
                draft = null
                hintLevel = 0
            }
        },
    ) {
        when (stageIndex) {
            1 -> {
                StageSceneIllustration(
                    lessonId = "g1-world3-group-sets-001",
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    description = storyDescription,
                )
                MascotGuide(messageFa = storyMessage, descriptionFa = storyDescription)
                Section14InfoCard(storyTitle)
                Text(storyBody, Modifier.fillMaxWidth(), color = AdventurePalette.ink, textAlign = TextAlign.Center)
                Section14InfoCard(sourceNote)
            }
            2 -> {
                Section14Heading(handsOnTitle)
                Text(handsOnInstruction, Modifier.fillMaxWidth(), color = AdventurePalette.ink, textAlign = TextAlign.Center)
                Section14InfoCard("این دست‌ورزی بیرون از برنامه است؛ تأیید آن Attempt یا Progress دیجیتال تولید نمی‌کند.")
                OutlinedButton(
                    onClick = { handsOnDone = true },
                    enabled = !handsOnDone,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                ) {
                    Text(if (handsOnDone) "دست‌ورزی واقعی انجام شد" else handsOnButton)
                }
            }
            in 3..6 -> task?.let { current ->
                Text("تمرین ${(stageIndex - 2).toPersianDigits()} از ۴", Modifier.fillMaxWidth(), color = AdventurePalette.muted, textAlign = TextAlign.Center)
                Text(current.questionFa, Modifier.fillMaxWidth(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
                val equation = when (val prompt = current.prompt) {
                    is ActivityPrompt.CombineGroups -> if (stageIndex >= 4) {
                        "${prompt.firstCount.toPersianDigits()} + ${prompt.secondCount.toPersianDigits()} = ؟"
                    } else null
                    is ActivityPrompt.RemoveObjects -> if (prompt.showEquation) {
                        "${prompt.totalCount.toPersianDigits()} − ${prompt.removedCount.toPersianDigits()} = ؟"
                    } else null
                    else -> null
                }
                if (equation != null) {
                    Text(equation, Modifier.fillMaxWidth(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineSmall)
                }
                ActivityPromptRenderer(
                    prompt = current.prompt,
                    currentTappedIds = emptyList(),
                    isCurrentCorrect = answeredCorrectly,
                    onTapObject = {},
                    onSubmitNumber = { value ->
                        answer = value
                        if (value == current.expected) markCompleted(current.activityId) else wrongCount += 1
                    },
                    onSubmitChoice = {},
                    onResetCount = { draft = null; answer = -1 },
                    onUndoCount = {},
                    interactionDraft = draft,
                    onInteractionDraftChanged = { value -> draft = value; answer = -1 },
                    visualFirst = stageIndex == 3,
                )
                when {
                    answeredCorrectly -> {
                        FeedbackNotice(current.correctFeedbackFa, success = true)
                        Section14InfoCard(current.explanationFa)
                    }
                    answer >= 0 -> FeedbackNotice(current.incorrectFeedbackFa, success = false)
                }
                OutlinedButton(
                    onClick = ::revealHint,
                    enabled = !answeredCorrectly && hintLevel < 2,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(if (hintLevel == 0) "راهنمایی می‌خواهم" else if (hintLevel == 1) "راهنمایی بیشتر" else "همهٔ راهنماها نمایش داده شد")
                }
                if (hintLevel > 0) Section14InfoCard(if (hintLevel == 1) current.hintOneFa else current.hintTwoFa)
            }
            7 -> {
                Section14Heading("چهار فعالیت را با هم مرور کنیم.")
                Text("این خلاصه فقط پاسخ‌های همین پیش‌نمایش را نشان می‌دهد؛ به معنی تسلط قطعی یا ذخیره‌شدن پیشرفت نیست.", Modifier.fillMaxWidth(), color = AdventurePalette.muted, textAlign = TextAlign.Center)
                tasks.forEachIndexed { index, item ->
                    val done = item.activityId in completed
                    Surface(Modifier.fillMaxWidth(), color = if (done) AdventurePalette.softGreen else AdventurePalette.cream, shape = RoundedCornerShape(12.dp)) {
                        Row(Modifier.fillMaxWidth().padding(11.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text(if (done) "✓" else "○", color = AdventurePalette.tealDark)
                            Column(Modifier.weight(1f)) {
                                Text("فعالیت ${(index + 1).toPersianDigits()}", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                                Text(item.questionFa, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Section14InfoCard("فعالیت‌های تکمیل‌شده: ${completed.intersect(tasks.map { it.activityId }.toSet()).size.toPersianDigits()} از ۴ · پاسخ‌های نیازمند بازنگری: ${wrongCount.toPersianDigits()} · راهنمایی‌ها: ${hintCount.toPersianDigits()}")
                Section14InfoCard("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress، Resume و وضعیت مهارت‌ها را تغییر نمی‌دهد.")
            }
        }
    }
}

/** Page 98 vertical-axis symmetry preview. Its axis remains a design assumption until source review. */
@Composable
internal fun World3Page98StencilSymmetryVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnDone by rememberSaveable { mutableStateOf(false) }
    var selectedCells by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var hintCount by rememberSaveable { mutableIntStateOf(0) }
    var wrongCount by rememberSaveable { mutableIntStateOf(0) }
    var completedRaw by rememberSaveable { mutableStateOf("") }

    val completed = completedRaw.split('|').filter(String::isNotBlank).toSet()
    val task = page98SymmetryTasks.getOrNull(stageIndex - 3)
    val result = task?.let { evaluateUniqueTouchSet(it.expectedCells, selectedCells) }
    val solved = task != null && result == EvaluationResult.CORRECT
    val canContinue = when (stageIndex) {
        1 -> true
        2 -> handsOnDone
        in 3..6 -> solved
        7 -> true
        else -> false
    }

    fun markCompleted(activityId: String) {
        completedRaw = (completed + activityId).sorted().joinToString("|")
    }

    LessonStageScaffold(
        lessonTitle = "تقارن با شابلون",
        stageIndex = stageIndex,
        stageCount = SECTION14_STAGE_COUNT,
        stageTitle = when (stageIndex) {
            1 -> "داستان و زمینه‌سازی"
            2 -> "تا کردن کاغذ و شابلون واقعی"
            3 -> "بازنمایی دیداری"
            4 -> "خواندن محور و فاصله"
            5 -> "تمرین هدایت‌شده"
            6 -> "انتقال به شکل تازه"
            else -> "مرور شواهد یادگیری"
        },
        continueLabel = if (stageIndex == SECTION14_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = {
            if (stageIndex == SECTION14_STAGE_COUNT) {
                onExit()
            } else {
                stageIndex += 1
                selectedCells = emptyList()
                hintLevel = 0
            }
        },
    ) {
        when (stageIndex) {
            1 -> {
                StageSceneIllustration("g1-world3-number-grid-mirror-001", Modifier.fillMaxWidth().height(150.dp), "نیمی از نقش و خانه‌های متناظر در دو طرف محور")
                MascotGuide("با تا کردن کاغذ، جای خانه‌های روبه‌رو را پیدا می‌کنیم.", "راهنمای قطب‌نما مفهوم تقارن را معرفی می‌کند")
                Section14InfoCard("نقش را از دو طرف نگاه کن؛ خانه‌های متناظر باید در فاصلهٔ برابر از محور باشند.")
                Section14InfoCard("محور عمودی در این پیش‌نمایش فرض طراحی اولیه است و هنوز با PDF رسمی تطبیق نشده است.")
            }
            2 -> {
                Section14Heading("با کاغذ و شابلون واقعی تمرین کن")
                Text("یک خط عمودی وسط کاغذ بکش. چند خانه یا نقطه را در یک سمت علامت بزن، کاغذ را روی محور تا کن و جای روبه‌روی آن‌ها را در سمت دیگر پیدا کن.", Modifier.fillMaxWidth(), color = AdventurePalette.ink, textAlign = TextAlign.Center)
                Section14InfoCard("این دست‌ورزی واقعی است؛ تأیید آن Attempt دیجیتال یا Progress تولید نمی‌کند.")
                OutlinedButton(onClick = { handsOnDone = true }, enabled = !handsOnDone, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                    Text(if (handsOnDone) "دست‌ورزی واقعی انجام شد" else "تمرین تا کردن کاغذ و شابلون را انجام دادم")
                }
            }
            in 3..6 -> task?.let { current ->
                Text("تمرین ${(stageIndex - 2).toPersianDigits()} از ۴", Modifier.fillMaxWidth(), color = AdventurePalette.muted, textAlign = TextAlign.Center)
                Text(current.questionFa, Modifier.fillMaxWidth(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
                Text("در هر ردیف، فاصله از محور عمودی را در سمت دیگر حفظ کن.", Modifier.fillMaxWidth(), color = AdventurePalette.ink, textAlign = TextAlign.Center)
                Section14InfoCard("محور عمودی در این پیش‌نمایش فرض طراحی اولیه است و هنوز با PDF رسمی تطبیق نشده است.")
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.Center) {
                    Box(Modifier.width(360.dp)) {
                        SymmetryBoard(
                            rows = 7,
                            columns = 7,
                            axisOrientation = "vertical",
                            axisIndex = 3,
                            givenCells = current.givenCells,
                            selectableCells = current.selectableCells,
                            selectionLimit = current.expectedCells.size,
                            selectedCellIds = selectedCells,
                            enabled = !solved,
                            onSelectCell = { cell ->
                                if (cell !in selectedCells && selectedCells.size < current.expectedCells.size) {
                                    val next = selectedCells + cell
                                    selectedCells = next
                                    if (evaluateUniqueTouchSet(current.expectedCells, next) == EvaluationResult.CORRECT) {
                                        markCompleted(current.activityId)
                                    } else if (next.size == current.expectedCells.size) {
                                        wrongCount += 1
                                    }
                                }
                            },
                            onUndo = { selectedCells = selectedCells.dropLast(1) },
                            onReset = { selectedCells = emptyList() },
                        )
                    }
                }
                when {
                    solved -> {
                        FeedbackNotice(current.correctFeedbackFa, success = true)
                        Section14InfoCard(current.explanationFa)
                    }
                    selectedCells.size == current.expectedCells.size -> FeedbackNotice(current.incorrectFeedbackFa, success = false)
                }
                OutlinedButton(
                    onClick = { if (hintLevel < 2) { hintLevel += 1; hintCount += 1 } },
                    enabled = !solved && hintLevel < 2,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) { Text(if (hintLevel == 0) "راهنمایی می‌خواهم" else if (hintLevel == 1) "راهنمایی بیشتر" else "همهٔ راهنماها نمایش داده شد") }
                if (hintLevel > 0) Section14InfoCard(if (hintLevel == 1) current.hintOneFa else current.hintTwoFa)
            }
            7 -> {
                Section14Heading("چهار نقش را با هم مرور کنیم.")
                Text("این مرور فقط پاسخ‌های همین پیش‌نمایش را نشان می‌دهد؛ به معنی تسلط قطعی یا ذخیره‌شدن پیشرفت نیست.", Modifier.fillMaxWidth(), color = AdventurePalette.muted, textAlign = TextAlign.Center)
                page98SymmetryTasks.forEachIndexed { index, item ->
                    val done = item.activityId in completed
                    Surface(Modifier.fillMaxWidth(), color = if (done) AdventurePalette.softGreen else AdventurePalette.cream, shape = RoundedCornerShape(12.dp)) {
                        Row(Modifier.fillMaxWidth().padding(11.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text(if (done) "✓" else "○", color = AdventurePalette.tealDark)
                            Column(Modifier.weight(1f)) {
                                Text("نقش ${(index + 1).toPersianDigits()}", color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                                Text(item.questionFa, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Section14InfoCard("نقش‌های تکمیل‌شده: ${completed.intersect(page98SymmetryTasks.map { it.activityId }.toSet()).size.toPersianDigits()} از ۴ · پاسخ‌های نیازمند بازنگری: ${wrongCount.toPersianDigits()} · راهنمایی‌ها: ${hintCount.toPersianDigits()}")
                Section14InfoCard("محور عمودی همچنان فرض طراحی اولیه است؛ پیش از تأیید محتوا باید با PDF رسمی و آموزگار تطبیق شود.")
                Section14InfoCard("این صفحه فقط پیش‌نمایش QA است؛ Pilot Pack، Release v0.37، Room v5، Progress و Resume را تغییر نمی‌دهد.")
            }
        }
    }
}

private data class Page98SymmetryTask(
    val activityId: String,
    val givenCells: List<String>,
    val selectableCells: List<String>,
    val expectedCells: List<String>,
    val questionFa: String,
    val hintOneFa: String,
    val hintTwoFa: String,
    val correctFeedbackFa: String = "آفرین؛ خانه‌ها را با فاصلهٔ برابر در سوی دیگر محور گذاشتی.",
    val incorrectFeedbackFa: String = "جای خانه باید در همان ردیف باشد و فاصله‌اش از محور تغییر نکند.",
    val explanationFa: String = "در تقارن عمودی، ردیف حفظ می‌شود و فاصله از محور در دو طرف برابر است. جهت محور این Candidate فرض طراحی اولیه و نیازمند تطبیق با تصویر صفحه است.",
)

private val page98SymmetryTasks = listOf(
    Page98SymmetryTask(
        "g1-world3-page98-stencil-symmetry-001-a1",
        listOf("r0c0", "r1c1", "r3c2"),
        listOf("r0c6", "r1c5", "r3c4", "r2c5", "r4c1", "r5c6"),
        listOf("r0c6", "r1c5", "r3c4"),
        "خانه‌های آینه‌ای را در طرف دیگر محور انتخاب کن.",
        "از محور تا خانهٔ پر چند خانه فاصله است؟",
        "در همان ردیف، به همان اندازه از محور به طرف دیگر برو.",
    ),
    Page98SymmetryTask(
        "g1-world3-page98-stencil-symmetry-001-a2",
        listOf("r0c1", "r2c0", "r4c1", "r5c2"),
        listOf("r0c5", "r2c6", "r4c5", "r5c4", "r1c4", "r3c5", "r6c4"),
        listOf("r0c5", "r2c6", "r4c5", "r5c4"),
        "در هر ردیف، خانهٔ آینه‌ای را با همان فاصله از محور پیدا کن.",
        "از محور تا خانهٔ پر چند خانه فاصله است؟",
        "در همان ردیف، به همان اندازه از محور به طرف دیگر برو.",
    ),
    Page98SymmetryTask(
        "g1-world3-page98-stencil-symmetry-001-a3",
        listOf("r0c2", "r1c0", "r2c1", "r3c2", "r5c0"),
        listOf("r0c4", "r1c6", "r2c5", "r3c4", "r5c6", "r4c4", "r6c5"),
        listOf("r0c4", "r1c6", "r2c5", "r3c4", "r5c6"),
        "نیمهٔ راست شکل را با حفظ فاصله از محور کامل کن.",
        "از محور تا خانهٔ پر چند خانه فاصله است؟",
        "در همان ردیف، به همان اندازه از محور به طرف دیگر برو.",
    ),
    Page98SymmetryTask(
        "g1-world3-page98-stencil-symmetry-001-a4",
        listOf("r0c0", "r1c2", "r3c1", "r4c0", "r5c2"),
        listOf("r0c6", "r1c4", "r3c5", "r4c6", "r5c4", "r2c4", "r6c4"),
        listOf("r0c6", "r1c4", "r3c5", "r4c6", "r5c4"),
        "در نقش تازه جای آینه‌ای هر خانه را در طرف دیگر محور پیدا کن.",
        "از محور تا خانهٔ پر چند خانه فاصله است؟",
        "در همان ردیف، به همان اندازه از محور به طرف دیگر برو.",
    ),
)

@Composable
private fun Section14Heading(text: String) {
    Text(text, Modifier.fillMaxWidth(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun Section14InfoCard(text: String) {
    Surface(Modifier.fillMaxWidth(), color = AdventurePalette.softBlue, shape = RoundedCornerShape(14.dp)) {
        Text(text, Modifier.padding(12.dp), color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}
