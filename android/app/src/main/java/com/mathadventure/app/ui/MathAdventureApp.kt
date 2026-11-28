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
import com.mathadventure.app.data.progress.PilotProgressRepository
import com.mathadventure.app.data.content.LearningTrailSummary
import com.mathadventure.app.data.content.Grade1CurriculumMap
import com.mathadventure.app.data.content.Grade1CurriculumMapRepository
import com.mathadventure.app.data.content.CurriculumWorld
import com.mathadventure.app.data.content.CurriculumSection
import com.mathadventure.app.data.content.LessonTrailItem
import com.mathadventure.app.data.content.LessonTrailStatus
import com.mathadventure.app.data.content.LessonContent
import com.mathadventure.app.presentation.pilot.PilotAppUiState
import com.mathadventure.app.presentation.pilot.PilotSessionViewModel
import com.mathadventure.app.presentation.pilot.PilotSessionViewModelFactory
import com.mathadventure.app.ui.theme.AdventurePalette
import kotlinx.coroutines.launch

private object AppRoute {
    const val HOME = "home"
    const val PILOT = "pilot"
    const val COMPLETE = "complete"
    const val REVIEW_LIBRARY = "review-library"
    const val REVIEW_ACTIVITY = "review-activity"
    const val CURRICULUM_MAP = "curriculum-map"
    const val LESSON_INTRO = "lesson-intro"
    const val LESSON_COMPLETE = "lesson-complete"
    const val COUNTING_VERTICAL_SLICE = "counting-vertical-slice-preview"
}

@Composable
fun MathAdventureApp() {
    val application = LocalContext.current.applicationContext as MathAdventureApplication
    val factory = remember(application) {
        PilotSessionViewModelFactory(
            contentRepository = application.container.contentRepository,
            progressRepository = application.container.progressRepository,
        )
    }
    val viewModel: PilotSessionViewModel = viewModel(factory = factory)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val curriculumMap = remember(application) { Grade1CurriculumMapRepository(application).load() }
    var completedLessonTitle by rememberSaveable { mutableStateOf("") }
    var completedLessonActivityCount by rememberSaveable { mutableStateOf(0) }
    var completedEvidenceLines by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var completedEvidenceNarrative by rememberSaveable { mutableStateOf("") }
    var completedEvidencePrompt by rememberSaveable { mutableStateOf("") }
    var introLessonId by rememberSaveable { mutableStateOf("") }

    NavHost(navController = navController, startDestination = AppRoute.HOME) {
        composable(AppRoute.HOME) {
            HomeScreen(
                state = uiState,
                onStartOrResume = {
                    scope.launch {
                        val session = viewModel.startOrResume()
                        navController.navigate(if (session.status == PilotProgressRepository.STATUS_COMPLETED) AppRoute.COMPLETE else AppRoute.PILOT) {
                            launchSingleTop = true
                        }
                    }
                },
                onStartNew = {
                    introLessonId = uiState.pack?.lessons?.firstOrNull()?.lessonId.orEmpty()
                    navController.navigate(AppRoute.LESSON_INTRO) { launchSingleTop = true }
                },
                onOpenReview = {
                    if (uiState.isReviewMode) viewModel.finishReview()
                    navController.navigate(AppRoute.REVIEW_LIBRARY) { launchSingleTop = true }
                },
                onOpenCurriculum = {
                    navController.navigate(AppRoute.CURRICULUM_MAP) { launchSingleTop = true }
                },
                onOpenVerticalSlice = {
                    introLessonId = uiState.pack?.lessons?.firstOrNull { it.lessonId == "g1-counting-001" }?.lessonId
                        ?: uiState.pack?.lessons?.firstOrNull()?.lessonId.orEmpty()
                    navController.navigate(AppRoute.LESSON_INTRO) { launchSingleTop = true }
                },
            )
        }
        composable(AppRoute.LESSON_INTRO) {
            val lesson = uiState.pack?.lessons?.firstOrNull { it.lessonId == introLessonId }
                ?: uiState.pack?.lessons?.firstOrNull()
            LessonIntroScreen(
                lesson = lesson,
                onStart = {
                    scope.launch {
                        viewModel.startNewSession(lesson?.lessonId)
                        if (lesson?.stageMap?.any { it.stageId == "story_context" } == true) {
                            viewModel.recordLessonStageMilestone(lesson.lessonId, "story_context", "acknowledged")
                        }
                        navController.navigate(AppRoute.PILOT) {
                            popUpTo(AppRoute.LESSON_INTRO) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                onBack = {
                    navController.navigate(AppRoute.HOME) {
                        popUpTo(AppRoute.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(AppRoute.LESSON_COMPLETE) {
            LessonCompleteScreen(
                lessonTitle = completedLessonTitle,
                activityCount = completedLessonActivityCount,
                evidenceLines = completedEvidenceLines,
                evidenceNarrative = completedEvidenceNarrative,
                evidencePrompt = completedEvidencePrompt,
                onContinue = {
                    scope.launch {
                        val completedSession = uiState.latestSession
                        val completedLesson = uiState.pack?.lessons?.firstOrNull { it.titleFa == completedLessonTitle }
                        if (completedSession != null && completedLesson?.stageMap?.any { it.stageId == "learning_evidence" } == true) {
                            viewModel.recordLessonStageMilestone(completedLesson.lessonId, "learning_evidence", "reviewed")
                        }
                        navController.navigate(AppRoute.LESSON_INTRO) {
                            popUpTo(AppRoute.LESSON_COMPLETE) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                onHome = {
                    navController.navigate(AppRoute.HOME) {
                        popUpTo(AppRoute.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(AppRoute.CURRICULUM_MAP) {
            CurriculumMapScreen(
                curriculum = curriculumMap,
                lessons = uiState.pack?.lessons.orEmpty(),
                completedActivityIds = uiState.completedActivityIds,
                onOpenLesson = { lessonId ->
                    introLessonId = lessonId
                    navController.navigate(AppRoute.LESSON_INTRO) { launchSingleTop = true }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(AppRoute.COUNTING_VERTICAL_SLICE) {
            CountingVerticalSliceScreen(onExit = { navController.popBackStack() })
        }
        composable(AppRoute.PILOT) {
            val session = uiState.latestSession
            val task = uiState.currentActivity
            if (uiState.isLoading || (!uiState.isReviewMode && session == null)) {
                LoadingOrErrorScreen(
                    loading = uiState.isLoading,
                    error = uiState.errorMessage,
                    onBack = { navController.popBackStack() },
                )
            } else if (!uiState.isReviewMode && session?.status == PilotProgressRepository.STATUS_COMPLETED) {
                CompletionScreen(
                    correctCount = session.correctCount,
                    activityCount = uiState.activities.size,
                    learningTrail = uiState.learningTrail,
                    evidenceNarrative = uiState.pack?.lessons?.lastOrNull()?.stageMap
                        ?.firstOrNull { it.stageId == "learning_evidence" }?.narrativeFa.orEmpty(),
                    onRestart = {
                        introLessonId = uiState.pack?.lessons?.firstOrNull()?.lessonId.orEmpty()
                        navController.navigate(AppRoute.LESSON_INTRO) {
                            popUpTo(AppRoute.PILOT) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onReview = { navController.navigate(AppRoute.REVIEW_LIBRARY) { launchSingleTop = true } },
                    onHome = {
                        navController.navigate(AppRoute.HOME) {
                            popUpTo(AppRoute.HOME) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            } else if (task != null) {
                PilotActivityScreen(
                    state = uiState,
                    onTapObject = viewModel::tapCountObject,
                    onSubmitNumber = { value -> scope.launch { viewModel.submitNumeric(value) } },
                    onSubmitChoice = { value -> scope.launch { viewModel.submitChoice(value) } },
                    onRevealHint = { scope.launch { viewModel.revealNextHint() } },
                    onResetCount = viewModel::resetCountSequence,
                    onUndoCount = viewModel::undoLastCountObject,
                    onSaveInteractionDraft = viewModel::saveCurrentInteractionDraft,
                    onRetry = viewModel::clearCurrentFeedback,
                    onPauseStateChanged = viewModel::setPaused,
                    onNext = {
                        if (uiState.isReviewMode) {
                            viewModel.finishReview()
                            navController.navigate(AppRoute.REVIEW_LIBRARY) {
                                popUpTo(AppRoute.REVIEW_ACTIVITY) { inclusive = true }
                                launchSingleTop = true
                            }
                        } else {
                            scope.launch {
                                val finishedTask = uiState.currentActivity
                                val updated = viewModel.advance()
                                if (updated.status == PilotProgressRepository.STATUS_COMPLETED) {
                                    navController.navigate(AppRoute.COMPLETE) {
                                        popUpTo(AppRoute.PILOT) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                } else if (finishedTask != null) {
                                    val nextTask = uiState.activities.getOrNull(updated.activeActivityIndex)
                                    if (nextTask != null && nextTask.lessonId != finishedTask.lessonId) {
                                        completedLessonTitle = finishedTask.lessonTitleFa
                                        completedLessonActivityCount = uiState.activities.count { it.lessonId == finishedTask.lessonId }
                                        val finishedLesson = uiState.pack?.lessons?.firstOrNull { it.lessonId == finishedTask.lessonId }
                                        completedEvidenceNarrative = finishedLesson?.stageMap?.firstOrNull { it.stageId == "learning_evidence" }?.narrativeFa.orEmpty()
                                        completedEvidencePrompt = finishedLesson?.stageMap?.firstOrNull { it.stageId == "learning_evidence" }?.childPromptFa.orEmpty()
                                        completedEvidenceLines = finishedLesson?.skillIds.orEmpty().map { skillId ->
                                            val evidence = uiState.skillEvidence[skillId]
                                            if (evidence == null) "$skillId: هنوز شواهد ثبت‌شده‌ای در نمای جاری در دسترس نیست."
                                            else "$skillId: ${evidence.attemptCount.toPersianDigits()} تلاش، ${evidence.correctAttemptCount.toPersianDigits()} پاسخ درست، ${evidence.hintsUsed.toPersianDigits()} راهنما"
                                        }
                                        introLessonId = nextTask.lessonId
                                        navController.navigate(AppRoute.LESSON_COMPLETE) {
                                            popUpTo(AppRoute.PILOT) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            }
                        }
                    },
                    onExit = {
                        if (uiState.isReviewMode) {
                            viewModel.finishReview()
                            navController.navigate(AppRoute.REVIEW_LIBRARY) {
                                popUpTo(AppRoute.REVIEW_ACTIVITY) { inclusive = true }
                                launchSingleTop = true
                            }
                        } else navController.navigate(AppRoute.HOME) { launchSingleTop = true }
                    },
                    onClearError = viewModel::clearError,
                )
            } else {
                LoadingOrErrorScreen(
                    loading = false,
                    error = "فعالیت جاری پیدا نشد.",
                    onBack = { navController.navigate(AppRoute.HOME) { launchSingleTop = true } },
                )
            }
        }
        composable(AppRoute.REVIEW_LIBRARY) {
            ReviewLibraryScreen(
                activities = uiState.activities,
                onBack = {
                    viewModel.finishReview()
                    navController.navigate(AppRoute.HOME) { launchSingleTop = true }
                },
                onSelectActivity = { activity ->
                    scope.launch {
                        viewModel.startReview(activity.activityId)
                        navController.navigate(AppRoute.REVIEW_ACTIVITY) { launchSingleTop = true }
                    }
                },
            )
        }
        composable(AppRoute.REVIEW_ACTIVITY) {
            val task = uiState.currentActivity
            if (uiState.isLoading || !uiState.isReviewMode || task == null) {
                LoadingOrErrorScreen(
                    loading = uiState.isLoading,
                    error = uiState.errorMessage ?: "تمرین مرور در دسترس نیست.",
                    onBack = { navController.popBackStack() },
                )
            } else {
                PilotActivityScreen(
                    state = uiState,
                    onTapObject = viewModel::tapCountObject,
                    onSubmitNumber = { value -> scope.launch { viewModel.submitNumeric(value) } },
                    onSubmitChoice = { value -> scope.launch { viewModel.submitChoice(value) } },
                    onRevealHint = { scope.launch { viewModel.revealNextHint() } },
                    onResetCount = viewModel::resetCountSequence,
                    onUndoCount = viewModel::undoLastCountObject,
                    onSaveInteractionDraft = viewModel::saveCurrentInteractionDraft,
                    onRetry = viewModel::clearCurrentFeedback,
                    onPauseStateChanged = viewModel::setPaused,
                    onNext = {
                        viewModel.finishReview()
                        navController.navigate(AppRoute.REVIEW_LIBRARY) {
                            popUpTo(AppRoute.REVIEW_ACTIVITY) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onExit = {
                        viewModel.finishReview()
                        navController.navigate(AppRoute.REVIEW_LIBRARY) {
                            popUpTo(AppRoute.REVIEW_ACTIVITY) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onClearError = viewModel::clearError,
                )
            }
        }
        composable(AppRoute.COMPLETE) {
            val session = uiState.latestSession
            CompletionScreen(
                correctCount = session?.correctCount ?: 0,
                activityCount = uiState.activities.size,
                learningTrail = uiState.learningTrail,
                evidenceNarrative = uiState.pack?.lessons?.lastOrNull()?.stageMap?.firstOrNull { it.stageId == "learning_evidence" }?.narrativeFa.orEmpty(),
                onRestart = {
                    introLessonId = uiState.pack?.lessons?.firstOrNull()?.lessonId.orEmpty()
                    navController.navigate(AppRoute.LESSON_INTRO) {
                        popUpTo(AppRoute.COMPLETE) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onReview = { navController.navigate(AppRoute.REVIEW_LIBRARY) { launchSingleTop = true } },
                onHome = {
                    navController.navigate(AppRoute.HOME) {
                        popUpTo(AppRoute.HOME) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
    }

}

@Composable
private fun HomeScreen(
    state: PilotAppUiState,
    onStartOrResume: () -> Unit,
    onStartNew: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenCurriculum: () -> Unit,
    onOpenVerticalSlice: () -> Unit,
) {
    val active = state.latestSession?.status == PilotProgressRepository.STATUS_ACTIVE
    val canStart = !state.isLoading && state.errorMessage == null && state.activities.isNotEmpty()
    Scaffold(containerColor = AdventurePalette.cream) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "ماجراجویی ریاضی",
                        style = MaterialTheme.typography.titleLarge,
                        color = AdventurePalette.tealDark,
                    )
                    Text("یک دنیای تازه برای کشف کردن!", color = AdventurePalette.muted, style = MaterialTheme.typography.bodySmall)
                }
                Surface(color = AdventurePalette.surface, shape = CircleShape, border = BorderStroke(1.dp, AdventurePalette.border)) {
                    Text("✦", modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), color = AdventurePalette.orange, fontSize = 23.sp)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                border = BorderStroke(1.dp, AdventurePalette.border),
                colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFFEAF8F2), Color(0xFFFFF1D9))))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ImageArtwork(
                            resource = R.drawable.mascot_idle,
                            description = "راهنمای قطب‌نما که به کودک سلام می‌کند",
                            modifier = Modifier.size(112.dp),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("سلام قهرمان کوچک!", style = MaterialTheme.typography.titleLarge, color = AdventurePalette.tealDark)
                            Text(
                                "آماده‌ای با هم بشماریم و چیزهای تازه پیدا کنیم؟",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AdventurePalette.ink,
                            )
                            Surface(color = AdventurePalette.surface.copy(alpha = 0.88f), shape = RoundedCornerShape(50)) {
                                Text(
                                    "جهان ۱  ·  باغ شمارش",
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AdventurePalette.tealDark,
                                )
                            }
                        }
                    }
                    Text(
                        text = when {
                            state.isLoading -> "داریم وسایل ماجراجویی را آماده می‌کنیم…"
                            active -> "آخرین ماجراجویی‌ات همین‌جا منتظر توست."
                            else -> "چهار مهره منتظرند تا با هم بشماریم!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = AdventurePalette.muted,
                    )
                    Button(
                        onClick = if (active) onStartOrResume else onStartNew,
                        enabled = canStart,
                        modifier = Modifier.fillMaxWidth().height(58.dp),
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Text(
                            text = when {
                                state.isLoading -> "در حال آماده‌سازی…"
                                active -> "ادامه ماجراجویی"
                                else -> "شروع ماجراجویی"
                            },
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    state.errorMessage?.let { message ->
                        Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, AdventurePalette.border),
                colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ImageArtwork(
                        resource = R.drawable.world_counting_garden,
                        description = "تصویر باغ شمارش با درخت‌ها و مهره‌های رنگی",
                        modifier = Modifier.size(104.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("ماجراجویی این روزها", style = MaterialTheme.typography.labelMedium, color = AdventurePalette.muted)
                        Text("باغ شمارش", style = MaterialTheme.typography.titleLarge, color = AdventurePalette.tealDark)
                        Text("با لمس مهره‌ها بشمار و تعدادشان را پیدا کن.", style = MaterialTheme.typography.bodySmall, color = AdventurePalette.ink)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onOpenCurriculum,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AdventurePalette.teal.copy(alpha = 0.35f)),
                ) { Text("نقشه یادگیری", style = MaterialTheme.typography.labelLarge) }
                OutlinedButton(
                    onClick = onOpenReview,
                    enabled = canStart,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AdventurePalette.border),
                ) { Text("مرور تمرین‌ها", style = MaterialTheme.typography.labelLarge, color = AdventurePalette.ink) }
            }
            OutlinedButton(
                onClick = onOpenVerticalSlice,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, AdventurePalette.orange.copy(alpha = 0.55f)),
            ) {
                Text("پیش‌نمایش هفت‌مرحله‌ای درس شمارش · آزمایشی", style = MaterialTheme.typography.labelLarge)
            }

            if (state.learningTrail.lessons.isNotEmpty()) {
                LearningTrailCard(state.learningTrail, compact = true)
            }
            Text(
                "بازی‌های فعلی نمونهٔ اولیه‌اند و هنوز به بازبینی آموزگار نیاز دارند.",
                style = MaterialTheme.typography.labelSmall,
                color = AdventurePalette.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 8.dp),
            )
        }
    }
}

@Composable
private fun ImageArtwork(resource: Int, description: String, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Image(
        painter = painterResource(resource),
        contentDescription = description,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}

@Composable
private fun MiniStat(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = AdventurePalette.cream,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark)
            Text(label, style = MaterialTheme.typography.labelSmall, color = AdventurePalette.muted, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun CurriculumMapScreen(
    curriculum: Grade1CurriculumMap,
    lessons: List<LessonContent>,
    completedActivityIds: Set<String>,
    onOpenLesson: (String) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(containerColor = AdventurePalette.cream) { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets).padding(horizontal = 18.dp, vertical = 14.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TextButton(onClick = onBack, modifier = Modifier.height(48.dp)) { Text("بازگشت به خانه") }
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("نقشهٔ ماجراجویی", style = MaterialTheme.typography.headlineSmall, color = AdventurePalette.tealDark)
                Text("پنج جهان را یکی‌یکی کشف کن؛ هر جهان پنج بخش دارد.", style = MaterialTheme.typography.bodyMedium, color = AdventurePalette.muted)
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, AdventurePalette.border),
                colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStat(curriculum.worlds.size.toPersianDigits(), "جهان", Modifier.weight(1f))
                        MiniStat(curriculum.sectionCount.toPersianDigits(), "بخش", Modifier.weight(1f))
                        MiniStat(curriculum.skillCount.toPersianDigits(), "مهارت", Modifier.weight(1f))
                    }
                    Surface(color = AdventurePalette.softOrange, shape = RoundedCornerShape(16.dp)) {
                        Text(
                            "این نقشه پیش‌نویس آموزشی است. در نسخهٔ جاری ${curriculum.pilotLessonCount.toPersianDigits()} درس و ${curriculum.pilotActivityCount.toPersianDigits()} فعالیت برای بخش‌های ۱ تا ۵ جهان اول ثبت شده‌اند؛ جهان‌های دیگر هنوز در حال توسعه‌اند.",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = AdventurePalette.ink,
                        )
                    }
                }
            }
            curriculum.worlds.sortedBy { it.order }.forEach { world ->
                WorldRoadmapCard(
                    world = world,
                    sections = curriculum.sections.filter { it.worldId == world.worldId }.sortedBy { it.sectionNumber },
                    lessons = lessons,
                    completedActivityIds = completedActivityIds,
                    onOpenLesson = onOpenLesson,
                )
            }
            Surface(color = AdventurePalette.surface, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, AdventurePalette.border)) {
                Text(
                    "یادداشت منبع: این نقشه از MA-02 v0.4 و کتاب ریاضی اول کد ۱۰۵، چاپ شانزدهم ۱۴۰۵ استخراج شده است. عنوان بخش‌ها کاری/تحلیلی است؛ تأیید نهایی ترتیب، پوشش سال تحصیلی، پیش‌نیازها و محتوا به بررسی راهنمای تدریس و آموزگار نیاز دارد.",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = AdventurePalette.muted,
                )
            }
            Text(
                "وجود یک بخش در نقشه به معنی آماده‌بودن درس یا تأیید آموزشی آن نیست.",
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                color = AdventurePalette.tealDark,
            )
        }
    }
}

@Composable
private fun WorldRoadmapCard(
    world: CurriculumWorld,
    sections: List<CurriculumSection>,
    lessons: List<LessonContent>,
    completedActivityIds: Set<String>,
    onOpenLesson: (String) -> Unit,
) {
    var expanded by rememberSaveable(world.worldId) { mutableStateOf(world.order == 1) }
    val accent = when (world.order) {
        1 -> AdventurePalette.worldGarden
        2 -> AdventurePalette.worldCamp
        3 -> AdventurePalette.worldCity
        4 -> AdventurePalette.worldTens
        else -> AdventurePalette.worldProblem
    }
    val art = when (world.order) {
        1 -> R.drawable.world_counting_garden
        2 -> R.drawable.world_number_camp
        3 -> R.drawable.world_symbol_city
        4 -> R.drawable.world_tens_island
        else -> R.drawable.world_problem_land
    }
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, AdventurePalette.border),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clickable(role = Role.Button) { expanded = !expanded }
                    .semantics { contentDescription = "${world.titleFa}، ${if (expanded) "بستن بخش‌ها" else "نمایش بخش‌ها"}" },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ImageArtwork(art, "تصویر ${world.titleFa}", Modifier.size(88.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("جهان ${world.order.toPersianDigits()}", style = MaterialTheme.typography.labelSmall, color = accent)
                    Text(world.titleFa, style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
                    Text("بخش‌های ${world.sectionStart.toPersianDigits()} تا ${world.sectionEnd.toPersianDigits()}", style = MaterialTheme.typography.bodySmall, color = AdventurePalette.muted)
                    Text(if (expanded) "بخش‌ها را پنهان کن" else "برای دیدن بخش‌ها لمس کن", style = MaterialTheme.typography.labelSmall, color = accent)
                }
                Surface(color = accent.copy(alpha = 0.12f), shape = CircleShape) {
                    Text(if (expanded) "−" else "+", modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp), color = accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (expanded) {
                Text(world.descriptionFa, style = MaterialTheme.typography.bodySmall, color = AdventurePalette.ink)
                sections.forEach { section ->
                    val sectionLessons = lessons.filter { section.sectionNumber in it.relatedSections }
                    CurriculumSectionRow(
                        section = section,
                        lessons = sectionLessons,
                        completedActivityIds = completedActivityIds,
                        onOpenLesson = onOpenLesson,
                    )
                }
                Text(world.statusLabelFa, style = MaterialTheme.typography.labelSmall, color = AdventurePalette.muted)
            }
        }
    }
}

@Composable
private fun CurriculumSectionRow(
    section: CurriculumSection,
    lessons: List<LessonContent>,
    completedActivityIds: Set<String>,
    onOpenLesson: (String) -> Unit,
) {
    val availableLessons = if (section.sectionNumber in 1..5) lessons.filter { it.activityIds.isNotEmpty() } else emptyList()
    val totalActivityCount = availableLessons.sumOf { it.activityIds.size }
    val completedCount = availableLessons.sumOf { lesson -> lesson.activityIds.count { it in completedActivityIds } }
    val statusText = when {
        availableLessons.isEmpty() -> "در حال توسعه"
        completedCount == totalActivityCount && completedCount > 0 -> "همهٔ فعالیت‌های ثبت‌شده تکمیل شده‌اند"
        completedCount > 0 -> "${completedCount.toPersianDigits()} از ${totalActivityCount.toPersianDigits()} فعالیت تکمیل شده"
        else -> "محتوای پیش‌نویس · نیازمند بازبینی آموزگار"
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (availableLessons.isNotEmpty()) AdventurePalette.softOrange else AdventurePalette.cream,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (availableLessons.isNotEmpty()) AdventurePalette.orange.copy(alpha = 0.28f) else AdventurePalette.border),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(color = AdventurePalette.surface, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, AdventurePalette.border)) {
                    Text(section.sectionNumber.toPersianDigits(), modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(section.workingTitleFa, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = AdventurePalette.ink)
                    Text("صفحه ${section.printedPageStart.toPersianDigits()} تا ${section.printedPageEnd.toPersianDigits()} · ${section.skillIds.size.toPersianDigits()} مهارت", style = MaterialTheme.typography.labelSmall, color = AdventurePalette.muted)
                    Text(statusText, style = MaterialTheme.typography.labelSmall, color = if (availableLessons.isNotEmpty()) Color(0xFF8A5A18) else AdventurePalette.muted)
                }
            }
            availableLessons.forEach { lesson ->
                val lessonDone = lesson.activityIds.count { it in completedActivityIds }
                OutlinedButton(
                    onClick = { onOpenLesson(lesson.lessonId) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(13.dp),
                ) {
                    Text("${lesson.titleFa}  ·  ${lessonDone.toPersianDigits()}/${lesson.activityIds.size.toPersianDigits()}  ·  ورود به درس")
                }
            }
        }
    }
}

@Composable
private fun LessonIntroScreen(
    lesson: LessonContent?,
    onStart: () -> Unit,
    onBack: () -> Unit,
) {
    val storyStage = lesson?.stageMap?.firstOrNull { it.stageId == "story_context" }
    Scaffold(
        containerColor = AdventurePalette.cream,
        bottomBar = {
            Surface(color = AdventurePalette.surface, tonalElevation = 4.dp, shadowElevation = 5.dp) {
                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).height(58.dp),
                    shape = RoundedCornerShape(20.dp),
                ) { Text("شروع بازی!", style = MaterialTheme.typography.titleLarge) }
            }
        },
    ) { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets).padding(horizontal = 18.dp, vertical = 8.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack, modifier = Modifier.height(48.dp)) { Text("بازگشت") }
                Spacer(Modifier.weight(1f))
                Text("ماجراجویی ریاضی", style = MaterialTheme.typography.labelMedium, color = AdventurePalette.muted)
            }
            Text(
                lesson?.titleFa ?: "بیا بازی کنیم!",
                style = MaterialTheme.typography.titleLarge,
                color = AdventurePalette.tealDark,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
            if (storyStage != null && lesson != null) {
                StageStoryCard(
                    stage = storyStage,
                    lessonId = lesson.lessonId,
                    includeAudio = true,
                    imageSize = 198.dp,
                )
            } else {
                StageSceneIllustration(
                    lessonId = lesson?.lessonId.orEmpty(),
                    modifier = Modifier.size(198.dp),
                )
            }
        }
    }
}

@Composable
private fun LessonCompleteScreen(
    lessonTitle: String,
    activityCount: Int,
    evidenceLines: List<String>,
    evidenceNarrative: String,
    evidencePrompt: String,
    onContinue: () -> Unit,
    onHome: () -> Unit,
) {
    Scaffold(containerColor = AdventurePalette.cream) { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets).padding(24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            ImageArtwork(R.drawable.mascot_celebrate, "راهنمای قطب‌نما با شادی دست‌هایش را بالا برده است", Modifier.size(174.dp))
            Spacer(Modifier.height(12.dp))
            Text("آفرین! یک درس را تمام کردی", style = MaterialTheme.typography.headlineSmall, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
            Text(lessonTitle, style = MaterialTheme.typography.titleLarge, color = AdventurePalette.ink, textAlign = TextAlign.Center)
            if (evidenceNarrative.isNotBlank()) Text(evidenceNarrative, style = MaterialTheme.typography.bodyMedium, color = AdventurePalette.ink, textAlign = TextAlign.Center)
            if (evidencePrompt.isNotBlank()) {
                Surface(color = AdventurePalette.softBlue, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(evidencePrompt, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium, color = AdventurePalette.tealDark, textAlign = TextAlign.Center)
                }
            }
            Text("${activityCount.toPersianDigits()} فعالیت این درس را با پاسخ درست پشت سر گذاشتی.", style = MaterialTheme.typography.bodyLarge, color = AdventurePalette.ink, textAlign = TextAlign.Center)
            if (evidenceLines.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AdventurePalette.border),
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("شواهد ثبت‌شدهٔ مهارت‌ها", style = MaterialTheme.typography.titleSmall, color = AdventurePalette.tealDark)
                        evidenceLines.forEach { line -> Text(line, style = MaterialTheme.typography.bodySmall, color = AdventurePalette.ink) }
                        Text("این گزارش خلاصهٔ تلاش و راهنمایی است و به‌تنهایی نشان‌دهندهٔ تسلط نیست.", style = MaterialTheme.typography.labelSmall, color = AdventurePalette.muted)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(18.dp)) {
                Text("شواهد را دیدم؛ ادامهٔ ماجراجویی", style = MaterialTheme.typography.titleMedium)
            }
            TextButton(onClick = onHome, modifier = Modifier.height(48.dp)) { Text("بازگشت به خانه") }
        }
    }
}

@Composable
private fun ReviewLibraryScreen(
    activities: List<ActivityTask>,
    onBack: () -> Unit,
    onSelectActivity: (ActivityTask) -> Unit,
) {
    Scaffold(containerColor = AdventurePalette.cream) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TextButton(onClick = onBack, modifier = Modifier.height(48.dp)) { Text("بازگشت به خانه") }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ImageArtwork(R.drawable.mascot_point, "راهنمای قطب‌نما تمرین‌ها را نشان می‌دهد", Modifier.size(82.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "کدام بازی را دوباره انجام می‌دهی؟",
                        style = MaterialTheme.typography.titleLarge,
                        color = AdventurePalette.tealDark,
                    )
                    Text(
                        "هر تمرین جداگانه باز می‌شود و مسیر اصلی را جلو یا عقب نمی‌برد.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AdventurePalette.muted,
                    )
                }
            }
            if (activities.isEmpty()) {
                Surface(color = AdventurePalette.surface, shape = MaterialTheme.shapes.large, border = BorderStroke(1.dp, AdventurePalette.border)) {
                    Text("هنوز فعالیتی برای مرور آماده نیست.", modifier = Modifier.padding(18.dp), color = AdventurePalette.ink)
                }
            } else {
                activities.groupBy { it.lessonId to it.lessonTitleFa }.values.forEach { lessonActivities ->
                    val firstActivity = lessonActivities.first()
                    val sectionNumber = firstActivity.relatedSections.firstOrNull() ?: 1
                    val worldOrder = ((sectionNumber - 1) / 5 + 1).coerceIn(1, 5)
                    val worldArt = when (worldOrder) {
                        2 -> R.drawable.world_number_camp
                        3 -> R.drawable.world_symbol_city
                        4 -> R.drawable.world_tens_island
                        5 -> R.drawable.world_problem_land
                        else -> R.drawable.world_counting_garden
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, AdventurePalette.border),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ImageArtwork(worldArt, "تصویر جهان $worldOrder", Modifier.size(66.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(firstActivity.lessonTitleFa, style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
                                    Text("${lessonActivities.size.toPersianDigits()} تمرین در این درس", style = MaterialTheme.typography.labelSmall, color = AdventurePalette.muted)
                                }
                            }
                            lessonActivities.forEachIndexed { index, activity ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = AdventurePalette.cream,
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Surface(color = AdventurePalette.softGreen, shape = CircleShape) {
                                            Text(
                                                (index + 1).toPersianDigits(),
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                fontWeight = FontWeight.Bold,
                                                color = AdventurePalette.tealDark,
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text("تمرین ${index.plus(1).toPersianDigits()}", style = MaterialTheme.typography.labelSmall, color = AdventurePalette.muted)
                                            Text(
                                                activity.objectiveFa.ifBlank { activity.instructionFa },
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = AdventurePalette.ink,
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onSelectActivity(activity) },
                                            modifier = Modifier.height(48.dp),
                                            shape = RoundedCornerShape(14.dp),
                                        ) { Text("بازی") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PilotActivityScreen(
    state: PilotAppUiState,
    onTapObject: (String) -> Unit,
    onSubmitNumber: (Int) -> Unit,
    onSubmitChoice: (String) -> Unit,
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
    val lesson = state.pack?.lessons?.firstOrNull { it.lessonId == task.lessonId }
    val lessonActivities = state.activities.filter { it.lessonId == task.lessonId }
    val lessonStep = (lessonActivities.indexOfFirst { it.activityId == task.activityId } + 1).coerceAtLeast(1)
    val lessonActivityCount = lessonActivities.size.coerceAtLeast(1)
    val stage = lesson?.stageMap?.firstOrNull { it.stageId == task.stageId }
    val stageTitleFa = stage?.titleFa ?: task.stageId.toStageTitleFa()
    val isVisualFirstStage = task.stageId in setOf("hands_on", "hands_on_experience", "visual_representation")
    var isPaused by rememberSaveable(task.activityId) { mutableStateOf(false) }
    val mascotResource = when {
        state.isCurrentCorrect -> R.drawable.mascot_success
        state.currentHint != null || state.currentFeedback != null -> R.drawable.mascot_hint
        else -> R.drawable.mascot_idle
    }
    val mascotDescription = when {
        state.isCurrentCorrect -> "راهنمای قطب‌نما از پاسخ درست خوشحال است"
        state.currentHint != null || state.currentFeedback != null -> "راهنمای قطب‌نما برای فکرکردن بیشتر کمک می‌کند"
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
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (state.isCurrentCorrect) {
                            PrimaryAction(
                                labelFa = when {
                                    state.isReviewMode -> "پایان مرور"
                                    lessonStep == lessonActivityCount -> "پایان درس"
                                    else -> "فعالیت بعدی"
                                },
                                onClick = onNext,
                            )
                        } else {
                            if (state.currentEvaluation == com.mathadventure.app.core.learning.EvaluationResult.INCORRECT) {
                                OutlinedButton(
                                    onClick = onRetry,
                                    modifier = Modifier.weight(1f).height(54.dp),
                                    shape = RoundedCornerShape(16.dp),
                                ) { Text("دوباره تلاش کن") }
                            }
                            OutlinedButton(
                                onClick = onRevealHint,
                                enabled = hintsUsed < task.hintsFa.size,
                                modifier = Modifier.weight(1f).height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                            ) { Text("راهنمایی ${hintsUsed.toPersianDigits()}/${task.hintsFa.size.toPersianDigits()}") }
                        }
                    }
                }
            }
        },
    ) { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets).padding(horizontal = 14.dp, vertical = 8.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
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
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AudioInstruction(task.instructionFa, isPaused = isPaused, compact = true)
                PauseResumeControls(isPaused = isPaused, onToggle = {
                    isPaused = !isPaused
                    onPauseStateChanged(isPaused)
                })
            }
            state.adaptiveSupportTip?.let { tip -> AdaptiveSupportCard(tip, compactStudent = isVisualFirstStage) }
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
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("فعالیت مکث کرده است", style = MaterialTheme.typography.titleMedium, color = AdventurePalette.tealDark)
                        Text("پاسخ‌ها و پیشرفت ذخیره‌شده باقی می‌مانند. هر زمان آماده بودی ادامه بده.", style = MaterialTheme.typography.bodyMedium, color = AdventurePalette.ink, textAlign = TextAlign.Center)
                        PrimaryAction("ادامهٔ فعالیت", onClick = { isPaused = false; onPauseStateChanged(false) })
                    }
                }
            } else {
                // Activity-specific renderers already provide the learning stimulus.
                // Do not repeat the full lesson story scene here: it can distract from,
                // or contradict, the concrete quantities and objects in the current prompt.
                if (state.isCurrentCorrect || state.currentFeedback != null) {
                    MascotGuide(
                        messageFa = if (state.isCurrentCorrect) {
                            "آفرین! 🌟"
                        } else {
                            stage?.gentleCorrectionFa?.takeIf { it.isNotBlank() } ?: "یک‌بار دیگر نگاه کن!"
                        },
                        descriptionFa = if (state.isCurrentCorrect) {
                            "$mascotDescription. ${stage?.successFeedbackFa.orEmpty()}"
                        } else {
                            "$mascotDescription. ${stage?.gentleCorrectionFa.orEmpty()}"
                        },
                        resourceId = mascotResource,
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
                    )
                }
                state.currentHint?.let { hint -> HintPanel(hintFa = hint) }
                state.currentFeedback?.let { feedback ->
                    FeedbackPanel(
                        feedback = feedback,
                        isCorrect = state.isCurrentCorrect,
                        compactStudent = isVisualFirstStage,
                    )
                }
            }
        }
    }
}

private fun String.toStageTitleFa(): String = when (this) {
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

@Composable
private fun AdaptiveSupportCard(tip: AdaptiveSupportTip, compactStudent: Boolean = false) {
    var expanded by rememberSaveable(tip.titleFa, compactStudent) { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize().semantics {
            if (compactStudent) contentDescription = "${tip.titleFa}. ${tip.messageFa}"
        },
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.softGreen),
        shape = RoundedCornerShape(18.dp),
    ) {
        if (compactStudent) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("💡", fontSize = 23.sp)
                Text("با یک راه دیگر امتحان کن!", modifier = Modifier.weight(1f), color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { expanded = !expanded }, modifier = Modifier.height(42.dp)) {
                    Text(if (expanded) "کمتر" else "راهنما")
                }
            }
            if (expanded) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(tip.titleFa, style = MaterialTheme.typography.labelLarge, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
                    Text(tip.messageFa, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(tip.titleFa, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AdventurePalette.tealDark)
                Text(tip.messageFa, color = AdventurePalette.ink, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun LearningTrailCard(trail: LearningTrailSummary, compact: Boolean = false) {
    if (trail.lessons.isEmpty()) return
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AdventurePalette.surface),
        shape = RoundedCornerShape(22.dp),
    ) {
        Column(
            modifier = Modifier.padding(if (compact) 14.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (compact) "مسیر طی‌شده" else "نقشه مسیر یادگیری",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AdventurePalette.tealDark,
            )
            Text(
                text = "${trail.completedLessonCount.toPersianDigits()} از ${trail.totalLessonCount.toPersianDigits()} درس به پایان رسیده · ${trail.completedActivityCount.toPersianDigits()} از ${trail.totalActivityCount.toPersianDigits()} فعالیت تکمیل شده",
                style = MaterialTheme.typography.bodySmall,
                color = AdventurePalette.ink,
            )
            trail.lessons.forEachIndexed { index, lesson ->
                LessonTrailRow(index + 1, lesson)
            }
            if (!compact) {
                Text(
                    "همه درس‌ها در دسترس‌اند؛ این نقشه فقط نشان می‌دهد در کجای مسیر هستی.",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdventurePalette.tealDark,
                )
            }
        }
    }
}

@Composable
private fun LessonTrailRow(number: Int, lesson: LessonTrailItem) {
    val markerColor = when (lesson.status) {
        LessonTrailStatus.COMPLETED -> AdventurePalette.softGreen
        LessonTrailStatus.CURRENT -> AdventurePalette.orange
        LessonTrailStatus.IN_PROGRESS -> AdventurePalette.softGreen
        LessonTrailStatus.UPCOMING -> AdventurePalette.cream
    }
    val markerText = when (lesson.status) {
        LessonTrailStatus.COMPLETED -> "✓"
        else -> number.toPersianDigits()
    }
    val statusText = when (lesson.status) {
        LessonTrailStatus.COMPLETED -> "به پایان رسید"
        LessonTrailStatus.CURRENT -> "اکنون اینجایی"
        LessonTrailStatus.IN_PROGRESS -> "شروع شده"
        LessonTrailStatus.UPCOMING -> "در ادامه مسیر"
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(modifier = Modifier.size(34.dp), shape = CircleShape, color = markerColor) {
            Box(contentAlignment = Alignment.Center) {
                Text(markerText, color = AdventurePalette.tealDark, fontWeight = FontWeight.Bold)
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(lesson.titleFa, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(
                "$statusText · ${lesson.completedActivityCount.toPersianDigits()} از ${lesson.totalActivityCount.toPersianDigits()} فعالیت",
                style = MaterialTheme.typography.labelSmall,
                color = AdventurePalette.tealDark,
            )
            if (lesson.skillsWithEvidence > 0) {
                Text(
                    "برای ${lesson.skillsWithEvidence.toPersianDigits()} مهارت، نمونه پاسخ ثبت شده است.",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdventurePalette.ink,
                )
            }
        }
    }
}

@Composable
private fun CompletionScreen(
    correctCount: Int,
    activityCount: Int,
    learningTrail: LearningTrailSummary,
    evidenceNarrative: String,
    onRestart: () -> Unit,
    onReview: () -> Unit,
    onHome: () -> Unit,
) {
    Scaffold(containerColor = AdventurePalette.cream) { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets).padding(20.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            ImageArtwork(R.drawable.mascot_celebrate, "راهنمای قطب‌نما با شادی جشن می‌گیرد", Modifier.size(164.dp))
            Spacer(Modifier.height(8.dp))
            Text(
                "آفرین! مسیر نمونه را به پایان رساندی.",
                style = MaterialTheme.typography.headlineSmall,
                color = AdventurePalette.tealDark,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Surface(color = AdventurePalette.surface, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, AdventurePalette.border)) {
                Text(
                    "${correctCount.toPersianDigits()} از ${activityCount.toPersianDigits()} فعالیت با پاسخ درست تکمیل شد.",
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
                    textAlign = TextAlign.Center,
                    color = AdventurePalette.ink,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            if (evidenceNarrative.isNotBlank()) {
                Text(evidenceNarrative, style = MaterialTheme.typography.bodyMedium, color = AdventurePalette.ink, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(14.dp))
            LearningTrailCard(learningTrail, compact = true)
            Spacer(Modifier.height(20.dp))
            Button(onClick = onRestart, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(18.dp)) {
                Text("شروع دوباره از ابتدا", style = MaterialTheme.typography.titleMedium)
            }
            OutlinedButton(onClick = onReview, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(18.dp)) {
                Text("انتخاب یک فعالیت برای مرور")
            }
            TextButton(onClick = onHome, modifier = Modifier.height(48.dp)) { Text("بازگشت به خانه") }
            Spacer(Modifier.height(8.dp))
            Text(
                "این فقط خلاصهٔ پاسخ‌های همین اجرای آزمایشی است؛ وضعیت تسلط یا پیشرفت پایدار محاسبه نمی‌شود.",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = AdventurePalette.muted,
            )
        }
    }
}

@Composable
private fun LoadingOrErrorScreen(loading: Boolean, error: String?, onBack: () -> Unit) {
    Scaffold(containerColor = AdventurePalette.cream) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ImageArtwork(
                if (loading) R.drawable.mascot_idle else R.drawable.mascot_surprise,
                if (loading) "راهنمای قطب‌نما در حال آماده‌سازی است" else "راهنمای قطب‌نما از توقف مسیر شگفت‌زده شده است",
                Modifier.size(132.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(if (loading) "در حال آماده‌سازی مسیر…" else error ?: "مسیر در دسترس نیست.", textAlign = TextAlign.Center)
            TextButton(onClick = onBack, modifier = Modifier.height(48.dp)) { Text("بازگشت") }
        }
    }
}

internal fun Int.toPersianDigits(): String =
    toString().map { character ->
        if (character in '0'..'9') (character.code + ('۰'.code - '0'.code)).toChar() else character
    }.joinToString("")
