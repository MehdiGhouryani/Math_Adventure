package com.mathadventure.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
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

private const val WORLD3_RULER_TOOLS_STAGE_COUNT = 7

/** Page 91 is intentionally physical-only: no digital ruler, Activity, Attempt or score. */
@Composable
internal fun World3RulerToolsVerticalSliceScreen(onExit: () -> Unit) {
    var stageIndex by rememberSaveable { mutableIntStateOf(1) }
    var handsOnDone by rememberSaveable { mutableStateOf(false) }
    var visualReviewDone by rememberSaveable { mutableStateOf(false) }
    var ruleRehearsed by rememberSaveable { mutableStateOf(false) }
    var guidedPracticeDone by rememberSaveable { mutableStateOf(false) }
    var transferDone by rememberSaveable { mutableStateOf(false) }
    var teacherSawReference by rememberSaveable { mutableStateOf(false) }
    var teacherSawMatchingPoints by rememberSaveable { mutableStateOf(false) }
    var teacherSawStableRuler by rememberSaveable { mutableStateOf(false) }
    var teacherSawSymmetryReview by rememberSaveable { mutableStateOf(false) }

    val canContinue = when (stageIndex) {
        1, 7 -> true
        2 -> handsOnDone
        3 -> visualReviewDone
        4 -> ruleRehearsed
        5 -> guidedPracticeDone
        6 -> transferDone
        else -> false
    }
    val stageTitle = when (stageIndex) {
        1 -> "داستان و زمینه‌سازی"
        2 -> "دست‌ورزی با خط‌کش واقعی"
        3 -> "مقایسهٔ نمونه و برگه"
        4 -> "قاعدهٔ نقطه‌های هم‌عدد"
        5 -> "تمرین هدایت‌شده"
        6 -> "انتقال نزدیک و تقارن"
        else -> "مرور کیفی آموزگار"
    }

    LessonStageScaffold(
        lessonTitle = "کار با خط‌کش واقعی",
        stageIndex = stageIndex,
        stageCount = WORLD3_RULER_TOOLS_STAGE_COUNT,
        stageTitle = stageTitle,
        continueLabel = if (stageIndex == WORLD3_RULER_TOOLS_STAGE_COUNT) "پایان پیش‌نمایش" else "ادامه ماجراجویی",
        canContinue = canContinue,
        onExit = onExit,
        onContinue = { if (stageIndex == WORLD3_RULER_TOOLS_STAGE_COUNT) onExit() else stageIndex += 1 },
    ) {
        when (stageIndex) {
            1 -> RulerToolsStoryStage()
            2 -> RulerToolsHandsOnStage(handsOnDone) { handsOnDone = true }
            3 -> RulerToolsVisualStage(visualReviewDone) { visualReviewDone = true }
            4 -> RulerToolsRuleStage(ruleRehearsed) { ruleRehearsed = true }
            5 -> RulerToolsGuidedPracticeStage(guidedPracticeDone) { guidedPracticeDone = true }
            6 -> RulerToolsTransferStage(transferDone) { transferDone = true }
            7 -> RulerToolsEvidenceStage(
                referenceSeen = teacherSawReference,
                onReferenceSeen = { teacherSawReference = it },
                matchingPointsSeen = teacherSawMatchingPoints,
                onMatchingPointsSeen = { teacherSawMatchingPoints = it },
                stableRulerSeen = teacherSawStableRuler,
                onStableRulerSeen = { teacherSawStableRuler = it },
                symmetrySeen = teacherSawSymmetryReview,
                onSymmetrySeen = { teacherSawSymmetryReview = it },
            )
        }
    }
}

@Composable
private fun RulerToolsStoryStage() {
    StageSceneIllustration("g1-world3-number-grid-mirror-001", Modifier.fillMaxWidth().height(154.dp), "نمونهٔ شکل هندسی با نقطه‌های شماره‌گذاری‌شده")
    MascotGuide("اول مسیر شکل را با چشم و انگشت دنبال کن؛ بعد خط‌کش را برمی‌داری.", "راهنمای قطب‌نما کودک را برای کار با خط‌کش آماده می‌کند")
    RulerToolsInfoCard("پیش از کشیدن خط، شمارهٔ نقطه‌ها و مسیر شکل را پیدا کن.")
    RulerToolsInfoCard("این درس دربارهٔ ابزار واقعی است؛ صفحه خط‌کش دیجیتال را شبیه‌سازی نمی‌کند.")
}

@Composable
private fun RulerToolsHandsOnStage(done: Boolean, onDone: () -> Unit) {
    RulerToolsHeading("با خط‌کش کوتاه و پهن کار کن")
    RulerToolsStep("۱", "نقطه‌های دارای شمارهٔ یکسان را با انگشت پیدا کن.")
    RulerToolsStep("۲", "لبهٔ خط‌کش را دقیقاً زیر دو نقطه قرار بده.")
    RulerToolsStep("۳", "وسط خط‌کش را ثابت نگه دار و از یک نقطه تا نقطهٔ بعدی خط بکش.")
    RulerToolsInfoCard("مسیر را دور شکل ادامه بده؛ نقطه‌های دور از هم را ضربدری به هم وصل نکن.")
    RulerToolsInfoCard("کاغذ را در صورت نیاز ثابت کن. کمک آموزگار جایگزین فشار یا حرکت اجباری دست است.")
    RulerToolsPhysicalConfirmation(done, "تمرین خط‌کش واقعی را انجام دادم", onDone)
}

@Composable
private fun RulerToolsVisualStage(done: Boolean, onDone: () -> Unit) {
    StageSceneIllustration("g1-world3-number-grid-mirror-001", Modifier.fillMaxWidth().height(142.dp), "نمونهٔ شکل و مسیر نقطه‌های شماره‌گذاری‌شده")
    RulerToolsHeading("نمونه را کنار برگهٔ بزرگ بگذار")
    RulerToolsInfoCard("آموزگار یک مسیر را نشان می‌دهد. همان شماره یا رنگ را در نمونه و برگه پیدا کن.")
    RulerToolsInfoCard("این مرحله مقایسهٔ دیداری است؛ شکل روی صفحه کشیده یا خودکار ارزیابی نمی‌شود.")
    RulerToolsPhysicalConfirmation(done, "مسیر نمونه را با برگه مقایسه کردم", onDone)
}

@Composable
private fun RulerToolsRuleStage(done: Boolean, onDone: () -> Unit) {
    RulerToolsHeading("اول شماره، بعد مسیر")
    RulerToolsStep("۱", "شمارهٔ نقطه را بخوان.")
    RulerToolsStep("۲", "نقطه‌های هم‌عدد را پیدا کن.")
    RulerToolsStep("۳", "فقط همان نقطه‌ها را در مسیر دور شکل به هم وصل کن.")
    RulerToolsInfoCard("نماد تازه‌ای نداریم؛ قاعده را با صدای بلند برای آموزگار توضیح بده.")
    RulerToolsPhysicalConfirmation(done, "قاعدهٔ نقطه‌های هم‌عدد را توضیح دادم", onDone)
}

@Composable
private fun RulerToolsGuidedPracticeStage(done: Boolean, onDone: () -> Unit) {
    RulerToolsHeading("یک شکل ساده را کامل کن")
    RulerToolsInfoCard("روی برگهٔ تمرینی، آموزگار یک مسیر را نمونه‌سازی می‌کند؛ تو مسیر دوم را با خط‌کش واقعی می‌کشی.")
    RulerToolsStep("۱", "شمارهٔ نقطهٔ آغاز را پیدا کن.")
    RulerToolsStep("۲", "خط‌کش را زیر دو نقطهٔ هم‌عدد ثابت نگه دار.")
    RulerToolsStep("۳", "دور شکل حرکت کن و از روی قطر عبور نکن.")
    RulerToolsPhysicalConfirmation(done, "شکل را روی برگه با خط‌کش کامل کردم", onDone)
}

@Composable
private fun RulerToolsTransferStage(done: Boolean, onDone: () -> Unit) {
    RulerToolsHeading("دو نیمه را با هم مقایسه کن")
    RulerToolsInfoCard("پس از کامل‌شدن شکل، خط میانی فرضی را پیدا کن و بخش‌های روبه‌رو را با هم مقایسه کن.")
    RulerToolsInfoCard("شکل بسته‌شده همیشه به‌تنهایی قرینه نیست؛ بسته‌شدن مسیر و شباهت دو نیمه را جدا بررسی کن.")
    RulerToolsStep("یادآوری", "از آموزگار بپرس کدام بخش در نیمهٔ دیگر روبه‌روی آن قرار گرفته است.")
    RulerToolsPhysicalConfirmation(done, "دو نیمهٔ شکل را از نظر تقارن مقایسه کردم", onDone)
}

@Composable
private fun RulerToolsEvidenceStage(
    referenceSeen: Boolean, onReferenceSeen: (Boolean) -> Unit,
    matchingPointsSeen: Boolean, onMatchingPointsSeen: (Boolean) -> Unit,
    stableRulerSeen: Boolean, onStableRulerSeen: (Boolean) -> Unit,
    symmetrySeen: Boolean, onSymmetrySeen: (Boolean) -> Unit,
) {
    RulerToolsHeading("یادداشت کیفی آموزگار")
    RulerToolsInfoCard("این موارد فقط برای مرور همین پیش‌نمایش هستند؛ نمره، Attempt یا وضعیت مهارت ذخیره نمی‌شود.")
    RulerToolsObservationItem("نمونه را با چشم و انگشت دنبال کرد", referenceSeen, onReferenceSeen)
    RulerToolsObservationItem("نقطه‌های هم‌عدد را درست پیدا کرد", matchingPointsSeen, onMatchingPointsSeen)
    RulerToolsObservationItem("خط‌کش را ثابت نگه داشت و از اتصال ضربدری پرهیز کرد", stableRulerSeen, onStableRulerSeen)
    RulerToolsObservationItem("دو نیمهٔ شکل را جداگانه از نظر تقارن مقایسه کرد", symmetrySeen, onSymmetrySeen)
    RulerToolsInfoCard("ثبت نهایی با مشاهده و قضاوت توصیفی آموزگار انجام می‌شود؛ این صفحه فقط چک‌لیست QA محلی را نشان می‌دهد.")
}

@Composable
private fun RulerToolsPhysicalConfirmation(done: Boolean, label: String, onDone: () -> Unit) {
    OutlinedButton(onClick = onDone, enabled = !done, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
        Text(if (done) "انجام شد" else label)
    }
}

@Composable
private fun RulerToolsObservationItem(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(label, color = AdventurePalette.ink, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun RulerToolsHeading(text: String) {
    Text(text, modifier = Modifier.fillMaxWidth(), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun RulerToolsStep(number: String, text: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(color = AdventurePalette.softGreen, shape = RoundedCornerShape(10.dp)) {
            Text(number, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
        }
        Text(text, modifier = Modifier.weight(1f), color = AdventurePalette.ink, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun RulerToolsInfoCard(text: String) {
    Surface(modifier = Modifier.fillMaxWidth(), color = AdventurePalette.softBlue, shape = RoundedCornerShape(14.dp)) {
        Text(text, modifier = Modifier.padding(12.dp), color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}
