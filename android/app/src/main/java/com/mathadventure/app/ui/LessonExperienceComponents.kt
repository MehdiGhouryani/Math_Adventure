package com.mathadventure.app.ui

import android.speech.tts.TextToSpeech
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mathadventure.app.R
import com.mathadventure.app.core.learning.FeedbackPresentation
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.data.content.LessonStageContent
import com.mathadventure.app.core.learning.SkillEvidenceRecord
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.theme.LocalReduceMotion
import com.mathadventure.app.ui.theme.animateContentSizeForMotion
import com.mathadventure.app.ui.theme.gentleShake
import com.mathadventure.app.ui.theme.mathAdventureMotionSpec
import com.mathadventure.app.ui.components.AnimatedMascotView
import com.mathadventure.app.ui.components.MascotMood
import com.mathadventure.app.ui.components.WorldStageProgressBar
import java.util.Locale

@Composable
internal fun LessonStageScaffold(
    titleFa: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(titleFa, style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
internal fun LessonHeader(
    titleFa: String,
    stageTitleFa: String,
    isReview: Boolean,
    onExit: () -> Unit,
    compact: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(titleFa, style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleLarge, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, maxLines = 1)
            if (!compact) Text(stageTitleFa, style = MaterialTheme.typography.labelMedium, color = AdventurePalette.muted)
        }
        TextButton(onClick = onExit, modifier = Modifier.height(48.dp)) {
            Text(if (isReview) "بازگشت" else "خروج")
        }
    }
}

@Composable
internal fun LessonProgress(
    step: Int,
    total: Int,
    modifier: Modifier = Modifier,
    label: String = "پیشرفت فعالیت‌های درس",
) {
    val safeTotal = total.coerceAtLeast(1)
    val safeStep = step.coerceIn(0, safeTotal)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = AdventurePalette.muted)
            Text("${safeStep.toPersianDigits()} از ${safeTotal.toPersianDigits()}", style = MaterialTheme.typography.labelSmall, color = AdventurePalette.tealDark)
        }
        LinearProgressIndicator(
            progress = { safeStep.toFloat() / safeTotal.toFloat() },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = AdventurePalette.teal,
            trackColor = AdventurePalette.softGreen,
        )
    }
}

@Composable
internal fun LessonStageProgress(
    stages: List<LessonStageContent>,
    activities: List<ActivityTask>,
    completedActivityIds: Set<String>,
    currentStageId: String?,
    currentActivityId: String? = null,
    isReview: Boolean,
) {
    WorldStageProgressBar(
        stages = stages,
        activities = activities,
        completedActivityIds = completedActivityIds,
        currentStageId = currentStageId,
        currentActivityId = currentActivityId,
        isReview = isReview,
    )
}

@Composable
internal fun StageStoryCard(
    stage: LessonStageContent,
    lessonId: String,
    isPaused: Boolean = false,
    onRevealHint: () -> Unit = {},
    includeAudio: Boolean = true,
    imageSize: androidx.compose.ui.unit.Dp = 198.dp,
) {
    var expanded by rememberSaveable(stage.stageId, lessonId, includeAudio) { mutableStateOf(false) }
    var showHint by rememberSaveable(stage.stageId, lessonId) { mutableStateOf(false) }
    if (stage.narrativeFa.isBlank() && stage.childPromptFa.isBlank()) return
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSizeForMotion(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
        border = BorderStroke(1.dp, AdventurePalette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            StageSceneIllustration(lessonId, Modifier.size(imageSize))
            Text(
                stage.hookTitleFa.ifBlank { "بیا کشف کنیم!" },
                style = MaterialTheme.typography.titleMedium,
                color = AdventurePalette.tealDark,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (includeAudio && stage.audioScriptFa.isNotBlank()) {
                    AudioInstruction(
                        instructionFa = stage.audioScriptFa,
                        audioAssetId = stage.audioAssetId,
                        assetRole = "stage_narration",
                        isPaused = isPaused,
                        compact = true,
                    )
                }
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.heightIn(min = 48.dp).semantics {
                        contentDescription = if (expanded) "بستن داستان" else "نمایش داستان"
                    },
                ) {
                    Text(if (expanded) "کمتر" else "داستان")
                }
            }
            if (expanded) {
                if (stage.narrativeFa.isNotBlank()) {
                    Text(stage.narrativeFa, style = MaterialTheme.typography.bodyMedium, color = AdventurePalette.ink, textAlign = TextAlign.Center)
                }
                if (stage.childPromptFa.isNotBlank()) {
                    Surface(color = AdventurePalette.softBlue, shape = RoundedCornerShape(14.dp)) {
                        Text(stage.childPromptFa, modifier = Modifier.fillMaxWidth().padding(11.dp), style = MaterialTheme.typography.bodyMedium, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                    }
                }
                if (stage.hintFa.isNotBlank()) {
                    OutlinedButton(
                        onClick = { if (!showHint) onRevealHint(); showHint = !showHint },
                        modifier = Modifier.heightIn(min = 48.dp).semantics {
                            contentDescription = if (showHint) "بستن راهنمای مرحله" else "نمایش راهنمای مرحله"
                        },
                        shape = RoundedCornerShape(14.dp),
                    ) { Text(if (showHint) "بستن راهنما" else "راهنما") }
                    if (showHint) {
                        Surface(modifier = Modifier.fillMaxWidth(), color = AdventurePalette.softGreen, shape = RoundedCornerShape(12.dp)) {
                            Text(stage.hintFa, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall, color = AdventurePalette.ink, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun MascotGuide(
    messageFa: String,
    descriptionFa: String,
    resourceId: Int = R.drawable.mascot_idle,
    mood: MascotMood? = null,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().animateContentSizeForMotion(),
        color = AdventurePalette.softBlue,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            AnimatedMascotView(
                mood = mood ?: when (resourceId) {
                    R.drawable.mascot_point -> MascotMood.POINT
                    R.drawable.mascot_hint -> MascotMood.HINT
                    R.drawable.mascot_success -> MascotMood.SUCCESS
                    R.drawable.mascot_celebrate -> MascotMood.CELEBRATE
                    R.drawable.mascot_surprise -> MascotMood.SURPRISE
                    else -> MascotMood.IDLE
                },
                descriptionFa = descriptionFa,
                modifier = Modifier.size(42.dp),
            )
            Text(messageFa, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = AdventurePalette.ink, maxLines = 2)
        }
    }
}

@Composable
internal fun AudioInstruction(
    instructionFa: String,
    audioAssetId: String? = null,
    assetRole: String = "activity_instruction",
    isPaused: Boolean = false,
    compact: Boolean = false,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val bundledPlayer = remember(context) { BundledAudioPlayer(context.assets) }
    val bundledAudioAvailable = remember(audioAssetId, assetRole, instructionFa, bundledPlayer) {
        bundledPlayer.canPlay(audioAssetId, assetRole, instructionFa)
    }
    var engine by remember { mutableStateOf<TextToSpeech?>(null) }
    var isReady by remember { mutableStateOf(false) }
    var isEnabled by rememberSaveable { mutableStateOf(true) }
    var availabilityMessage by remember { mutableStateOf("") }

    val speakFallback = {
        val tts = engine
        if (!isPaused && isEnabled && isReady && tts != null && instructionFa.isNotBlank()) {
            tts.speak(instructionFa, TextToSpeech.QUEUE_FLUSH, null, "math-adventure-instruction")
        }
    }
    val playInstruction = {
        if (!isPaused && isEnabled && instructionFa.isNotBlank()) {
            val started = bundledPlayer.play(audioAssetId, assetRole, instructionFa, speakFallback)
            if (!started) speakFallback()
        }
    }

    DisposableEffect(bundledPlayer) {
        onDispose { bundledPlayer.release() }
    }
    DisposableEffect(context) {
        var created: TextToSpeech? = null
        created = TextToSpeech(context) { status ->
            val tts = created
            if (status == TextToSpeech.SUCCESS && tts != null) {
                val languageStatus = tts.setLanguage(Locale("fa", "IR"))
                isReady = languageStatus != TextToSpeech.LANG_MISSING_DATA &&
                    languageStatus != TextToSpeech.LANG_NOT_SUPPORTED
                availabilityMessage = if (isReady) "" else "صدای فارسی در این دستگاه در دسترس نیست؛ متن دستور نمایش داده می‌شود."
            } else {
                isReady = false
                availabilityMessage = "موتور گفتار در دسترس نیست؛ متن دستور نمایش داده می‌شود."
            }
        }
        engine = created
        onDispose {
            created?.stop()
            created?.shutdown()
            if (engine === created) engine = null
            isReady = false
        }
    }
    LaunchedEffect(isPaused) {
        if (isPaused) {
            engine?.stop()
            bundledPlayer.stop()
        }
    }
    DisposableEffect(lifecycleOwner, engine, bundledPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                engine?.stop()
                bundledPlayer.stop()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Row(
        modifier = if (compact) Modifier.wrapContentWidth() else Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (compact) {
            TextButton(
                onClick = { playInstruction() },
                enabled = !isPaused && isEnabled && instructionFa.isNotBlank() && (bundledAudioAvailable || isReady),
                modifier = Modifier.size(48.dp).semantics { contentDescription = "پخش دستور صوتی" },
            ) { Text("🔊", fontSize = 22.sp) }
            TextButton(
                onClick = {
                    isEnabled = !isEnabled
                    if (!isEnabled) {
                        engine?.stop()
                        bundledPlayer.stop()
                    }
                },
                modifier = Modifier.size(48.dp).semantics { contentDescription = if (isEnabled) "خاموش کردن صدا" else "روشن کردن صدا" },
            ) { Text(if (isEnabled) "🔇" else "🔈", fontSize = 21.sp) }
        } else {
            ReplayAudioButton(
                onReplay = { playInstruction() },
                enabled = !isPaused && isEnabled && instructionFa.isNotBlank() && (bundledAudioAvailable || isReady),
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = {
                    isEnabled = !isEnabled
                    if (!isEnabled) {
                        engine?.stop()
                        bundledPlayer.stop()
                    }
                },
                modifier = Modifier.height(48.dp),
            ) { Text(if (isEnabled) "خاموش‌کردن صدا" else "روشن‌کردن صدا") }
        }
    }
    if (!compact && !isReady && !bundledAudioAvailable && availabilityMessage.isNotBlank()) {
        Text(availabilityMessage, modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.labelSmall, color = AdventurePalette.muted)
    }
}

@Composable
internal fun ReplayAudioButton(onReplay: () -> Unit, enabled: Boolean = true, modifier: Modifier = Modifier) {
    OutlinedButton(onClick = onReplay, enabled = enabled, modifier = modifier.height(48.dp), shape = RoundedCornerShape(14.dp)) {
        Text("تکرار دستور")
    }
}

@Composable
internal fun HintPanel(hintFa: String, onDismiss: (() -> Unit)? = null) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.softBlue),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("یک راهنمایی", style = MaterialTheme.typography.titleSmall, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                if (onDismiss != null) TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("بستن") }
            }
            Text(hintFa, color = AdventurePalette.ink, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun FeedbackPanel(
    feedback: FeedbackPresentation,
    isCorrect: Boolean,
    compactStudent: Boolean = false,
    shakeTrigger: Int = 0,
) {
    var expanded by rememberSaveable(feedback.titleFa, feedback.messageFa, compactStudent) { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth()
            .animateContentSizeForMotion()
            .gentleShake(trigger = shakeTrigger, enabled = !isCorrect)
            .semantics {
                if (compactStudent) {
                    contentDescription = when {
                        isCorrect -> "${feedback.titleFa}. ${feedback.messageFa}"
                        expanded -> listOf(
                            feedback.titleFa,
                            feedback.messageFa,
                            feedback.strategyTitleFa.orEmpty(),
                            feedback.strategyFa.orEmpty(),
                        ).filter(String::isNotBlank).joinToString(". ")
                        else -> "بازخورد تازه است؛ برای خواندن پیام و راهبرد، دکمهٔ نمایش راهنمای پاسخ را انتخاب کن."
                    }
                    if (!isCorrect) {
                        stateDescription = if (expanded) "راهنمای پاسخ باز است" else "راهنمای پاسخ بسته است"
                    }
                }
            },
        colors = CardDefaults.cardColors(containerColor = if (isCorrect) AdventurePalette.softGreen else AdventurePalette.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (isCorrect) AdventurePalette.teal.copy(alpha = 0.25f) else AdventurePalette.border),
    ) {
        if (compactStudent) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(if (isCorrect) "🌟" else "💡", fontSize = 24.sp)
                Text(
                    if (isCorrect) "آفرین!" else "یک‌بار دیگر نگاه کن!",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    color = AdventurePalette.tealDark,
                    fontWeight = FontWeight.Bold,
                )
                if (!isCorrect && (feedback.messageFa.isNotBlank() || !feedback.strategyFa.isNullOrBlank())) {
                    TextButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier.heightIn(min = 48.dp).semantics {
                            contentDescription = if (expanded) "بستن راهنمای پاسخ" else "نمایش راهنمای پاسخ"
                        },
                    ) {
                        Text(if (expanded) "کمتر" else "راهنما")
                    }
                }
            }
            if (expanded && !isCorrect) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(feedback.messageFa, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
                    if (!feedback.strategyFa.isNullOrBlank()) {
                        Text(feedback.strategyTitleFa ?: "یک راه دیگر", style = MaterialTheme.typography.labelLarge, color = AdventurePalette.tealDark)
                        Text(feedback.strategyFa, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(feedback.titleFa, style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
                Text(feedback.messageFa, color = AdventurePalette.ink, style = MaterialTheme.typography.bodyMedium)
                if (!feedback.strategyFa.isNullOrBlank()) {
                    Text(feedback.strategyTitleFa ?: "یک راه دیگر", style = MaterialTheme.typography.labelLarge, color = AdventurePalette.tealDark)
                    Text(feedback.strategyFa, color = AdventurePalette.ink, style = MaterialTheme.typography.bodyMedium)
                }
                if (feedback.retryAllowed) {
                    Text("هر وقت آماده‌ای، دوباره امتحان کن. می‌توانی از راهنمایی هم کمک بگیری.", style = MaterialTheme.typography.labelMedium, color = AdventurePalette.tealDark)
                }
            }
        }
    }
}

@Composable
internal fun AccessibleChoice(
    labelFa: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalReduceMotion.current
    val background by animateColorAsState(
        targetValue = if (selected) AdventurePalette.softGreen else AdventurePalette.surface,
        animationSpec = mathAdventureMotionSpec(reduceMotion),
        label = "choice-background",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) AdventurePalette.teal else AdventurePalette.border,
        animationSpec = mathAdventureMotionSpec(reduceMotion),
        label = "choice-border",
    )
    Surface(
        modifier = modifier.fillMaxWidth().heightIn(min = 54.dp)
            .semantics {
                contentDescription = labelFa
                role = Role.Button
                stateDescription = if (selected) "انتخاب‌شده" else "انتخاب‌نشده"
            }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        color = background,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        shadowElevation = if (selected) 2.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (selected) {
                Text("✓", color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 8.dp))
            }
            Text(labelFa, color = AdventurePalette.ink, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
        }
    }
}


@Composable
internal fun PrimaryAction(labelFa: String, enabled: Boolean = true, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = onClick, enabled = enabled, modifier = modifier.fillMaxWidth().heightIn(min = 56.dp), shape = RoundedCornerShape(18.dp)) {
        Text(labelFa, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
internal fun RetryAction(labelFa: String = "دوباره تلاش کن", enabled: Boolean = true, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp)) {
        Text(labelFa)
    }
}

@Composable
internal fun PauseResumeControls(isPaused: Boolean, onToggle: () -> Unit) {
    TextButton(
        onClick = onToggle,
        modifier = Modifier.size(48.dp).semantics {
            contentDescription = if (isPaused) "ادامهٔ فعالیت" else "مکث فعالیت"
        },
    ) {
        Text(if (isPaused) "▶" else "Ⅱ", fontSize = 20.sp)
    }
}

@Composable
internal fun StageResult(isCorrect: Boolean, stageTitleFa: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AdventurePalette.softGreen,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AdventurePalette.teal.copy(alpha = 0.25f)),
    ) {
        Text(
            if (isCorrect) "مرحلهٔ «$stageTitleFa» با پاسخ درست ثبت شد." else "پاسخ ثبت شد؛ می‌توانی دوباره فکر کنی.",
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = AdventurePalette.tealDark,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun SkillEvidenceCard(skillId: String, evidence: SkillEvidenceRecord?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("شواهد مهارت $skillId", style = MaterialTheme.typography.labelLarge, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
            if (evidence == null || evidence.attemptCount == 0) {
                Text("هنوز پاسخی برای ثبت در این مهارت وجود ندارد.", style = MaterialTheme.typography.bodySmall, color = AdventurePalette.muted)
            } else {
                Text(
                    "تلاش‌ها: ${evidence.attemptCount.toPersianDigits()} · درست: ${evidence.correctAttemptCount.toPersianDigits()} · نیازمند بازنگری: ${evidence.incorrectAttemptCount.toPersianDigits()} · راهنمایی: ${evidence.hintsUsed.toPersianDigits()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AdventurePalette.ink,
                )
            }
        }
    }
}

@Composable
internal fun EvidenceCapture(
    activityId: String,
    skillIds: List<String>,
    evidenceBySkill: Map<String, SkillEvidenceRecord>,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text("ثبت شواهد یادگیری", style = MaterialTheme.typography.titleSmall, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
        Text("شناسه فعالیت: $activityId", style = MaterialTheme.typography.labelSmall, color = AdventurePalette.muted)
        skillIds.forEach { skillId -> SkillEvidenceCard(skillId, evidenceBySkill[skillId]) }
    }
}

@Composable
internal fun AudioInstructionText(textFa: String) {
    Text(textFa, modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyMedium, color = AdventurePalette.ink)
}

