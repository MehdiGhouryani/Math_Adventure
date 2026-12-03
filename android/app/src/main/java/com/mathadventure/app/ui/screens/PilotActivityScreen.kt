package com.mathadventure.app.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mathadventure.app.MathAdventureApplication
import com.mathadventure.app.R
import com.mathadventure.app.core.learning.AdaptiveSupportTip
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.NumberTraceStroke
import com.mathadventure.app.data.progress.PilotProgressRepository
import com.mathadventure.app.data.content.LearningTrailSummary
import com.mathadventure.app.data.content.Grade1CurriculumMap
import com.mathadventure.app.data.content.Grade1CurriculumMapRepository
import com.mathadventure.app.data.content.CurriculumWorld
import com.mathadventure.app.data.content.CurriculumSection
import com.mathadventure.app.data.content.LessonTrailItem
import com.mathadventure.app.data.content.LessonTrailStatus
import com.mathadventure.app.data.content.LearningEngagementBuilder
import com.mathadventure.app.data.content.LessonContent
import com.mathadventure.app.presentation.pilot.PilotAppUiState
import com.mathadventure.app.presentation.pilot.PilotSessionViewModel
import com.mathadventure.app.presentation.pilot.PilotSessionViewModelFactory
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.components.MascotMood
import com.mathadventure.app.ui.components.Tactile3DButton
import kotlinx.coroutines.launch

@Composable
internal fun PilotActivityScreen(
    state: PilotAppUiState,
    onTapObject: (String) -> Unit,
    onSubmitNumber: (Int) -> Unit,
    onSubmitChoice: (String) -> Unit,
    onSubmitTrace: (List<NumberTraceStroke>) -> Unit,
    onRevealHint: () -> Unit,
    onResetCount: () -> Unit,
    onUndoCount: () -> Unit,
    onSaveInteractionDraft: (String) -> Unit,
    onRetry: () -> Unit,
    onPauseStateChanged: (Boolean) -> Unit,
    onNext: () -> Unit,
    onExit: () -> Unit,
    onClearError: () -> Unit,
) {
    val task = state.currentActivity ?: return
    val hintsUsed = state.currentHintsUsed
    val lesson = remember(state.pack, task.lessonId) { state.pack?.lessons?.firstOrNull { it.lessonId == task.lessonId } }
    val lessonActivities = remember(state.activities, task.lessonId) { state.activities.filter { it.lessonId == task.lessonId } }
    val lessonStep = remember(lessonActivities, task.activityId) { (lessonActivities.indexOfFirst { it.activityId == task.activityId } + 1).coerceAtLeast(1) }
    val lessonActivityCount = remember(lessonActivities) { lessonActivities.size.coerceAtLeast(1) }
    val stage = lesson?.stageMap?.firstOrNull { it.stageId == task.stageId }
    val stageTitleFa = stage?.titleFa ?: task.stageId.toStageTitleFa()
    val isVisualFirstStage = task.stageId in setOf("hands_on", "hands_on_experience", "visual_representation")
    val isCoreCountingActivity = task.lessonId == "g1-counting-001" &&
        task.activityId in setOf(
            "g1-counting-001-a1", "g1-counting-001-a2", "g1-counting-001-a3",
            "g1-counting-001-a4", "g1-counting-001-a5",
        )
    var isPaused by rememberSaveable(task.activityId) { mutableStateOf(false) }
    val mascotMood = PilotMascotReactionPolicy.forActivity(
        isCorrect = state.isCurrentCorrect,
        isCelebrationMoment = !state.isReviewMode &&
            task.activityId in state.completedActivityIds &&
            (
                state.completedActivityIds.size == LearningEngagementBuilder.FIRST_MISSION_TARGET ||
                    (lessonActivities.isNotEmpty() && lessonActivities.all { it.activityId in state.completedActivityIds })
            ),
        hasVisibleHint = state.currentHint != null,
        isIncorrect = state.currentEvaluation == com.mathadventure.app.core.learning.EvaluationResult.INCORRECT,
        hasFeedback = state.currentFeedback != null,
        hasTappedObjects = state.currentTappedIds.isNotEmpty(),
        hasAdaptiveSupport = state.adaptiveSupportTip != null,
    )
    val mascotResource = when (mascotMood) {
        MascotMood.SUCCESS -> R.drawable.mascot_success
        MascotMood.HINT -> R.drawable.mascot_hint
        MascotMood.SURPRISE -> R.drawable.mascot_surprise
        MascotMood.POINT -> R.drawable.mascot_point
        MascotMood.CELEBRATE -> R.drawable.mascot_celebrate
        MascotMood.IDLE -> R.drawable.mascot_idle
    }
    val mascotDescription = when {
        state.isCurrentCorrect && mascotMood == MascotMood.CELEBRATE &&
            state.completedActivityIds.size == LearningEngagementBuilder.FIRST_MISSION_TARGET ->
            "آفرین! راهنمای قطب‌نما برای تکمیل مأموریت سه فعالیت جشن می‌گیرد"
        state.isCurrentCorrect && mascotMood == MascotMood.CELEBRATE ->
            "آفرین! همهٔ فعالیت‌های این درس را کامل کردی"
        state.isCurrentCorrect -> "راهنمای قطب‌نما از پاسخ درست خوشحال است"
        state.currentHint != null || state.currentFeedback != null ||
            state.currentEvaluation == com.mathadventure.app.core.learning.EvaluationResult.INCORRECT ->
            "راهنمای قطب‌نما با آرامش یک راه دیگر برای فکرکردن پیشنهاد می‌کند"
        state.currentTappedIds.isNotEmpty() -> "راهنمای قطب‌نما همراه شمارش است؛ ${state.currentTappedIds.size.toPersianDigits()} شیء لمس شده"
        else -> "راهنمای قطب‌نما کنار کودک است"
    }

    Scaffold(
        containerColor = AdventurePalette.cream,
        bottomBar = {
            if (!isPaused) {
                Surface(
                    color = AdventurePalette.surface,
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    border = BorderStroke(1.dp, AdventurePalette.border),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PilotBottomFeedbackPanel(
                            hintFa = state.currentHint,
                            feedbackTitleFa = state.currentFeedback?.titleFa,
                            feedbackMessageFa = state.currentFeedback?.messageFa,
                            feedbackStrategyFa = state.currentFeedback?.strategyFa,
                            isCorrect = state.isCurrentCorrect,
                        )
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (state.isCurrentCorrect) {
                                Tactile3DButton(
                                    labelFa = when {
                                        state.isReviewMode -> "پایان مرور"
                                        lessonStep == lessonActivityCount -> "پایان درس"
                                        else -> "فعالیت بعدی"
                                    },
                                    onClick = onNext,
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                if (state.currentEvaluation == com.mathadventure.app.core.learning.EvaluationResult.INCORRECT) {
                                    OutlinedButton(
                                        onClick = onRetry,
                                        modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                                        shape = RoundedCornerShape(16.dp),
                                    ) { Text("دوباره تلاش کن") }
                                }
                                Tactile3DButton(
                                    labelFa = "راهنمایی ${hintsUsed.toPersianDigits()}/${task.hintsFa.size.toPersianDigits()}",
                                    onClick = onRevealHint,
                                    enabled = hintsUsed < task.hintsFa.size,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            // Keep exit and stage progress anchored above the activity canvas.
            LessonHeader(
                titleFa = task.lessonTitleFa,
                stageTitleFa = if (state.isReviewMode) "مرور فعالیت · $stageTitleFa" else stageTitleFa,
                isReview = state.isReviewMode,
                onExit = onExit,
                compact = true,
            )
            lesson?.let { lessonContent ->
                LessonStageProgress(
                    stages = lessonContent.stageMap,
                    activities = lessonActivities,
                    completedActivityIds = if (state.isReviewMode) emptySet() else state.completedActivityIds,
                    currentStageId = task.stageId,
                    currentActivityId = task.activityId,
                    isReview = state.isReviewMode,
                )
            }

            // Only the center canvas scrolls; header and bottom feedback/action remain visible.
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        // Visual-first activities already show a short, child-facing cue in their
                        // renderer. Keep the full instruction available through audio/TalkBack,
                        // but do not print a second paragraph above the activity canvas.
                        if (!isVisualFirstStage) {
                            Text(
                                task.instructionFa,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AdventurePalette.ink,
                            )
                        }
                        AudioInstruction(
                            instructionFa = task.instructionFa,
                            audioAssetId = task.audioAssetId,
                            assetRole = "activity_instruction",
                            isPaused = isPaused,
                            compact = true,
                        )
                    }
                    PauseResumeControls(isPaused = isPaused, onToggle = {
                        isPaused = !isPaused
                        onPauseStateChanged(isPaused)
                    })
                }
                state.adaptiveSupportTip?.let { tip ->
                    AdaptiveSupportCard(tip, compactStudent = isVisualFirstStage)
                }
                state.errorMessage?.let { message ->
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(message, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f))
                            TextButton(onClick = onClearError, modifier = Modifier.height(48.dp)) { Text("باشه") }
                        }
                    }
                }
                if (isPaused) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = AdventurePalette.softBlue,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, AdventurePalette.border),
                    ) {
                        Column(
                            Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("فعالیت مکث کرده است", style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
                            Text(
                                "پاسخ‌ها و پیشرفت ذخیره‌شده باقی می‌مانند. هر زمان آماده بودی ادامه بده.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AdventurePalette.ink,
                                textAlign = TextAlign.Center,
                            )
                            PrimaryAction("ادامهٔ فعالیت", onClick = { isPaused = false; onPauseStateChanged(false) })
                        }
                    }
                } else {
                    // Activity-specific renderers already provide the learning stimulus.
                    // Do not repeat the full lesson story scene here: it can distract from,
                    // or contradict, the concrete quantities and objects in the current prompt.
                    if (isCoreCountingActivity || state.isCurrentCorrect || state.currentFeedback != null || state.currentHint != null) {
                        MascotGuide(
                            messageFa = when {
                                state.isCurrentCorrect && task.activityId == "g1-counting-001-a5" -> "پنج برگ را شمردی؛ چه کشف قشنگی! 🌿"
                                state.isCurrentCorrect -> "آفرین! 🌟"
                                state.currentHint != null -> "راهنما کنارته؛ با دقت نگاه کن."
                                state.currentEvaluation == com.mathadventure.app.core.learning.EvaluationResult.INCORRECT ->
                                    stage?.gentleCorrectionFa?.takeIf { it.isNotBlank() } ?: "اشکالی ندارد؛ دوباره با هم نگاه می‌کنیم."
                                state.currentTappedIds.isNotEmpty() -> "${state.currentTappedIds.size.toPersianDigits()} تا را شمردی؛ ادامه بده!"
                                isCoreCountingActivity -> "با هم یکی‌یکی لمس می‌کنیم و می‌شماریم."
                                else -> stage?.gentleCorrectionFa?.takeIf { it.isNotBlank() } ?: "یک‌بار دیگر نگاه کن!"
                            },
                            descriptionFa = if (state.isCurrentCorrect) {
                                "$mascotDescription. ${stage?.successFeedbackFa.orEmpty()}"
                            } else {
                                "$mascotDescription. ${stage?.gentleCorrectionFa.orEmpty()}"
                            },
                            resourceId = mascotResource,
                            mood = mascotMood,
                        )
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
                        shape = MaterialTheme.shapes.extraLarge,
                        border = BorderStroke(1.dp, AdventurePalette.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        ActivityPromptRenderer(
                            prompt = task.prompt,
                            currentTappedIds = state.currentTappedIds,
                            isCurrentCorrect = state.isCurrentCorrect,
                            isInputEnabled = true,
                            onTapObject = onTapObject,
                            onSubmitNumber = onSubmitNumber,
                            onSubmitChoice = onSubmitChoice,
                            onResetCount = onResetCount,
                            onUndoCount = onUndoCount,
                            interactionDraft = state.currentInteractionDraftJson,
                            onInteractionDraftChanged = onSaveInteractionDraft,
                            visualFirst = isVisualFirstStage,
                            onSubmitTrace = onSubmitTrace,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun PilotBottomFeedbackPanel(
    hintFa: String?,
    feedbackTitleFa: String?,
    feedbackMessageFa: String?,
    feedbackStrategyFa: String?,
    isCorrect: Boolean,
) {
    var strategyExpanded by rememberSaveable(feedbackTitleFa, feedbackMessageFa, feedbackStrategyFa) {
        mutableStateOf(false)
    }
    val hasHint = !hintFa.isNullOrBlank()
    val hasFeedback = !feedbackTitleFa.isNullOrBlank() || !feedbackMessageFa.isNullOrBlank() ||
        !feedbackStrategyFa.isNullOrBlank()
    val hasStrategy = !feedbackStrategyFa.isNullOrBlank()
    if (!hasHint && !hasFeedback) return

    Surface(
        modifier = Modifier.fillMaxWidth().semantics {
            contentDescription = buildString {
                append("پنل بازخورد پایین")
                if (hasHint) {
                    append(". یک راهنمایی: ")
                    append(hintFa.orEmpty())
                }
                if (!feedbackTitleFa.isNullOrBlank()) append(". ").append(feedbackTitleFa)
                if (!feedbackMessageFa.isNullOrBlank()) append(". ").append(feedbackMessageFa)
                if (hasStrategy) {
                    if (strategyExpanded) {
                        append(". روش پیشنهادی: ")
                        append(feedbackStrategyFa.orEmpty())
                    } else {
                        append(". برای دیدن روش پیشنهادی، دکمهٔ نمایش روش پیشنهادی را انتخاب کن")
                    }
                }
            }
            if (hasStrategy) {
                stateDescription = if (strategyExpanded) "روش پیشنهادی باز است" else "روش پیشنهادی بسته است"
            }
        },
        color = if (isCorrect) AdventurePalette.softGreen else AdventurePalette.softBlue,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .heightIn(max = 132.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (hasHint) {
                Text("یک راهنمایی", style = MaterialTheme.typography.labelLarge, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                Text(hintFa.orEmpty(), style = MaterialTheme.typography.bodySmall, color = AdventurePalette.ink)
            }
            if (!feedbackTitleFa.isNullOrBlank()) {
                Text(feedbackTitleFa, style = MaterialTheme.typography.labelLarge, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
            }
            if (!feedbackMessageFa.isNullOrBlank()) {
                Text(feedbackMessageFa, style = MaterialTheme.typography.bodySmall, color = AdventurePalette.ink)
            }
            if (hasStrategy) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("یک راه دیگر", style = MaterialTheme.typography.labelMedium, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    TextButton(
                        onClick = { strategyExpanded = !strategyExpanded },
                        modifier = Modifier.heightIn(min = 48.dp).semantics {
                            contentDescription = if (strategyExpanded) "بستن روش پیشنهادی" else "نمایش روش پیشنهادی"
                        },
                    ) {
                        Text(if (strategyExpanded) "کمتر" else "دیدن روش")
                    }
                }
                if (strategyExpanded) {
                    Text(feedbackStrategyFa.orEmpty(), style = MaterialTheme.typography.bodySmall, color = AdventurePalette.ink)
                }
            }
        }
    }
}
internal fun String.toStageTitleFa(): String = when (this) {
    "story_context" -> "داستان و موقعیت"
    "hands_on" -> "تجربهٔ دست‌ورزی"
    "hands_on_experience" -> "تجربهٔ دست‌ورزی"
    "visual_representation" -> "بازنمایی دیداری"
    "language_symbol" -> "زبان و نماد ریاضی"
    "mathematical_language_symbol" -> "زبان و نماد ریاضی"
    "guided_practice" -> "تمرین هدایت‌شده"
    "learning_transfer" -> "انتقال یادگیری"
    "learning_evidence" -> "شواهد یادگیری"
    else -> "فعالیت یادگیری"
}
