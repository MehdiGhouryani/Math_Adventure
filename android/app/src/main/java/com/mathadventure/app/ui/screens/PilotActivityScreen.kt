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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mathadventure.app.MathAdventureApplication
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
import com.mathadventure.app.presentation.pilot.InteractionDraftTarget
import com.mathadventure.app.presentation.pilot.PilotAppUiState
import com.mathadventure.app.presentation.pilot.PilotSessionViewModel
import com.mathadventure.app.presentation.pilot.PilotSessionViewModelFactory
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.components.AnimatedMascotView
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
    onSaveInteractionDraft: (InteractionDraftTarget, String) -> Unit,
    onRetry: () -> Unit,
    onPauseStateChanged: (Boolean) -> Unit,
    onNext: () -> Unit,
    onExit: () -> Unit,
    onClearError: () -> Unit,
) {
    val task = state.currentActivity ?: return
    val draftTarget = state.interactionDraftTarget ?: return
    val hintsUsed = state.currentHintsUsed
    val isIncorrect = state.currentEvaluation == com.mathadventure.app.core.learning.EvaluationResult.INCORRECT
    val hasRemainingHints = hintsUsed < task.hintsFa.size
    val shouldShowBottomBar = state.isCurrentCorrect || isIncorrect || hasRemainingHints ||
        state.currentHint != null || state.currentFeedback != null
    val lesson = remember(state.pack, task.lessonId) { state.pack?.lessons?.firstOrNull { it.lessonId == task.lessonId } }
    val lessonActivities = remember(state.activities, task.lessonId) { state.activities.filter { it.lessonId == task.lessonId } }
    val lessonStep = remember(lessonActivities, task.activityId) { (lessonActivities.indexOfFirst { it.activityId == task.activityId } + 1).coerceAtLeast(1) }
    val lessonActivityCount = remember(lessonActivities) { lessonActivities.size.coerceAtLeast(1) }
    val stage = lesson?.stageMap?.firstOrNull { it.stageId == task.stageId }
    val stageTitleFa = when {
        stage?.completionMode == "evidence_summary" -> "مرور یادگیری"
        stage != null -> stage.titleFa
        else -> task.stageId.toStageTitleFa()
    }
    val isVisualFirstStage = task.stageId in setOf("hands_on", "hands_on_experience", "visual_representation")
    var isPaused by rememberSaveable(draftTarget.activityId, draftTarget.isReviewMode, draftTarget.sessionId, draftTarget.packId, draftTarget.contentReleaseId) { mutableStateOf(false) }
    val mascotMood = PilotMascotReactionPolicy.forActivity(
        isCorrect = state.isCurrentCorrect,
        isCelebrationMoment = !state.isReviewMode &&
            task.activityId in state.completedActivityIds &&
            (
                state.completedActivityIds.size == LearningEngagementBuilder.FIRST_MISSION_TARGET ||
                    (lessonActivities.isNotEmpty() && lessonActivities.all { it.activityId in state.completedActivityIds })
            ),
        hasVisibleHint = state.currentHint != null,
        isIncorrect = isIncorrect,
        hasFeedback = state.currentFeedback != null,
        hasTappedObjects = state.currentTappedIds.isNotEmpty(),
        hasAdaptiveSupport = state.adaptiveSupportTip != null,
    )
    val completed = task.activityId in state.completedActivityIds
    val guideEvents = remember(draftTarget) { GuideEvents(completed, hintsUsed) }
    var guideCue by remember(draftTarget) { mutableStateOf<MascotMood?>(null) }
    LaunchedEffect(guideEvents, completed, hintsUsed, mascotMood, isPaused) {
        guideCue = guideEvents.update(completed, hintsUsed, mascotMood, isPaused || state.isReviewMode)
        if (guideCue != null) {
            kotlinx.coroutines.delay(500)
            guideCue = null
        }
    }
    val mascotDescription = when {
        state.isCurrentCorrect && mascotMood == MascotMood.CELEBRATE &&
            state.completedActivityIds.size == LearningEngagementBuilder.FIRST_MISSION_TARGET ->
            "آفرین! راهنمای قطب‌نما برای تکمیل مأموریت سه بازی جشن می‌گیرد"
        state.isCurrentCorrect && mascotMood == MascotMood.CELEBRATE ->
            "آفرین! همهٔ بازی‌های این درس را کامل کردی"
        state.isCurrentCorrect -> "راهنمای قطب‌نما از پاسخ درست خوشحال است"
        state.currentHint != null -> "یک راهنمایی"
        isIncorrect -> "راهنمای قطب‌نما یک راه دیگر پیشنهاد می‌کند"
        else -> "راهنمای قطب‌نما کنار کودک است"
    }

    Scaffold(
        containerColor = AdventurePalette.cream,
        bottomBar = {
            if (!isPaused && shouldShowBottomBar) {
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
                        key(draftTarget) {
                            PilotBottomFeedbackPanel(
                                hintFa = state.currentHint.takeUnless { state.isCurrentCorrect },
                                guideMood = mascotMood,
                                guideDescription = if (state.isCurrentCorrect) {
                                    listOfNotNull(mascotDescription, stage?.successFeedbackFa?.takeIf { it.isNotBlank() })
                                        .joinToString(". ")
                                } else mascotDescription,
                                guideCue = guideCue,
                                feedbackTitleFa = state.currentFeedback?.titleFa?.takeIf { it.isNotBlank() }
                                    ?: when {
                                        state.isCurrentCorrect -> "آفرین، پیداش کردی!"
                                        !isIncorrect || !state.currentHint.isNullOrBlank() -> null
                                        else -> stage?.gentleCorrectionFa?.takeIf { it.isNotBlank() }
                                            ?: "بیا یک بار دیگه نگاه کنیم."
                                    },
                                feedbackMessageFa = state.currentFeedback?.messageFa,
                                feedbackStrategyFa = state.currentFeedback?.strategyFa,
                                isCorrect = state.isCurrentCorrect,
                            )
                        }
                        if (state.isCurrentCorrect || isIncorrect || hasRemainingHints) {
                            PilotActivityActions(
                                isCorrect = state.isCurrentCorrect,
                                isIncorrect = isIncorrect,
                                isReviewMode = state.isReviewMode,
                                lessonStep = lessonStep,
                                lessonActivityCount = lessonActivityCount,
                                hintsUsed = hintsUsed,
                                hintCount = task.hintsFa.size,
                                onNext = onNext,
                                onRetry = onRetry,
                                onRevealHint = onRevealHint,
                            )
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
            // Keep exit pinned. Let progress scroll away when the board needs more space.
            LessonHeader(
                titleFa = task.lessonTitleFa,
                stageTitleFa = if (state.isReviewMode) "مرور بازی · $stageTitleFa" else stageTitleFa,
                isReview = state.isReviewMode,
                onExit = onExit,
                compact = true,
            )
            val scrollProgress = LocalConfiguration.current.screenHeightDp < 540 ||
                LocalDensity.current.fontScale > 1.3f
            val progress: @Composable () -> Unit = {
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
            }
            if (!isPaused && !scrollProgress) progress()

            val gameScroll = key(draftTarget) { rememberScrollState() }
            val canvasScroll = if (isPaused) rememberScrollState() else gameScroll
            // Only the center canvas scrolls; header and bottom feedback/action remain visible.
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .verticalScroll(canvasScroll),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                if (!isPaused && scrollProgress) progress()
                if (!isPaused) Row(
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
                            guideSounds = !state.isReviewMode,
                            cue = guideCue,
                        )
                    }
                    PauseResumeControls(isPaused = false, onToggle = {
                        isPaused = true
                        onPauseStateChanged(true)
                    })
                }
                if (!isPaused && !state.isCurrentCorrect && state.currentHint == null && state.currentFeedback == null) {
                    state.adaptiveSupportTip?.let { tip ->
                        AdaptiveSupportCard(tip, compactStudent = isVisualFirstStage)
                    }
                }
                state.errorMessage?.let { message ->
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(message, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f))
                            TextButton(onClick = onClearError, modifier = Modifier.heightIn(min = 48.dp)) { Text("باشه") }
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
                            Text("بازی متوقف شده است", style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
                            Text(
                                "هر وقت آماده بودی، ادامه بده.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AdventurePalette.ink,
                                textAlign = TextAlign.Center,
                            )
                            PrimaryAction("ادامهٔ بازی", onClick = { isPaused = false; onPauseStateChanged(false) })
                        }
                    }
                } else {
                    // Activity-specific renderers already provide the learning stimulus.
                    // Do not repeat the full lesson story scene here: it can distract from,
                    // or contradict, the concrete quantities and objects in the current prompt.
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
                        shape = MaterialTheme.shapes.extraLarge,
                        border = BorderStroke(1.dp, AdventurePalette.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        ActivityPromptRenderer(
                            stateKey = draftTarget,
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
                            onInteractionDraftChanged = { compactState -> onSaveInteractionDraft(draftTarget, compactState) },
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
internal fun PilotActivityActions(
    isCorrect: Boolean,
    isIncorrect: Boolean,
    isReviewMode: Boolean,
    lessonStep: Int,
    lessonActivityCount: Int,
    hintsUsed: Int,
    hintCount: Int,
    onNext: () -> Unit,
    onRetry: () -> Unit,
    onRevealHint: () -> Unit,
) {
    val hasRemainingHints = hintsUsed < hintCount
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isCorrect) {
            Tactile3DButton(
                labelFa = when {
                    isReviewMode -> "پایان مرور"
                    lessonStep == lessonActivityCount -> "پایان درس"
                    else -> "بازی بعدی"
                },
                onClick = onNext,
                modifier = Modifier.weight(1f),
            )
        } else {
            if (isIncorrect) {
                Tactile3DButton(
                    labelFa = "دوباره تلاش کن",
                    onClick = onRetry,
                    modifier = Modifier.weight(1f),
                )
            }
            if (hasRemainingHints) {
                OutlinedButton(
                    onClick = onRevealHint,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Text("راهنمایی ${hintsUsed.toPersianDigits()}/${hintCount.toPersianDigits()}")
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
    guideMood: MascotMood = if (isCorrect) MascotMood.SUCCESS else MascotMood.HINT,
    guideDescription: String = if (isCorrect) "پاسخ درست" else "راهنمای قطب‌نما",
    guideCue: MascotMood? = null,
) {
    // A newly authored feedback state starts collapsed; do not carry an expanded
    // explanation from the previous Activity into the next one.
    var strategyExpanded by remember(hintFa, feedbackTitleFa, feedbackMessageFa, feedbackStrategyFa) {
        mutableStateOf(false)
    }
    // Read the state during composition so the merged accessibility semantics refresh
    // together with the visible expanded/collapsed content.
    val strategyStateDescription = if (strategyExpanded) {
        "روش پیشنهادی باز است"
    } else {
        "روش پیشنهادی بسته است"
    }
    val hasHint = !isCorrect && !hintFa.isNullOrBlank()
    val hasFeedback = !feedbackTitleFa.isNullOrBlank() || !feedbackMessageFa.isNullOrBlank() ||
        !feedbackStrategyFa.isNullOrBlank()
    val hasStrategy = !feedbackStrategyFa.isNullOrBlank()
    if (!hasHint && !hasFeedback) return
    val heading = if (hasHint) hintFa.orEmpty() else feedbackTitleFa?.takeIf { it.isNotBlank() }
        ?: feedbackMessageFa?.takeIf { it.isNotBlank() }
        ?: "با هم نگاه کنیم."
    // A replacement hint or result must start at its first line, even in the same game.
    val feedbackScroll = key(hintFa, feedbackTitleFa, feedbackMessageFa, feedbackStrategyFa, isCorrect) {
        rememberScrollState()
    }

    Surface(
        modifier = Modifier.fillMaxWidth().semantics {
            // Keep the container label concise; its visible text children remain
            // independently available to TalkBack and accessibility services.
            contentDescription = "پنل بازخورد پایین"
        },
        color = if (isCorrect) AdventurePalette.softGreen else AdventurePalette.softBlue,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .heightIn(max = if (LocalConfiguration.current.screenHeightDp < 480) 96.dp else 132.dp)
                .verticalScroll(feedbackScroll)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // Keep the guide beside the active message without shifting the play board.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AnimatedMascotView(
                    mood = guideMood,
                    descriptionFa = guideDescription,
                    modifier = Modifier.size(40.dp).then(guideAccent(guideCue)),
                )
                Text(
                    heading,
                    modifier = Modifier.weight(1f),
                    style = if (hasHint) MaterialTheme.typography.bodySmall else MaterialTheme.typography.labelLarge,
                    color = AdventurePalette.tealDark,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (!feedbackTitleFa.isNullOrBlank() && feedbackTitleFa != heading) {
                Text(feedbackTitleFa, style = MaterialTheme.typography.labelLarge, color = AdventurePalette.tealDark)
            }
            if (!feedbackMessageFa.isNullOrBlank() && feedbackMessageFa != heading && feedbackMessageFa != feedbackTitleFa) {
                Text(feedbackMessageFa, style = MaterialTheme.typography.bodySmall, color = AdventurePalette.ink)
            }
            if (hasStrategy) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(
                            role = Role.Button,
                            onClick = { strategyExpanded = !strategyExpanded },
                        )
                        .semantics {
                            contentDescription = "روش پیشنهادی"
                            stateDescription = strategyStateDescription
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("یک راه دیگر", modifier = Modifier.weight(1f).padding(end = 8.dp), style = MaterialTheme.typography.labelMedium, color = AdventurePalette.tealDark, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (strategyExpanded) "کمتر" else "دیدن روش",
                        style = MaterialTheme.typography.labelLarge,
                        color = AdventurePalette.tealDark,
                        fontWeight = FontWeight.Bold,
                    )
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
    "learning_evidence" -> "مرور یادگیری"
    else -> "بازی یادگیری"
}
