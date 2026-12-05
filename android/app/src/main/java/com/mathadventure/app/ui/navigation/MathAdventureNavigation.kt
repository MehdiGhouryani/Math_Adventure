package com.mathadventure.app.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import com.mathadventure.app.data.content.LearningEngagementBuilder
import com.mathadventure.app.data.content.GradeCatalogEntry
import com.mathadventure.app.data.content.CurriculumWorld
import com.mathadventure.app.data.content.CurriculumSection
import com.mathadventure.app.data.content.LessonTrailItem
import com.mathadventure.app.data.content.LessonTrailStatus
import com.mathadventure.app.data.content.LessonContent
import com.mathadventure.app.presentation.pilot.PilotAppUiState
import com.mathadventure.app.presentation.pilot.PilotSessionViewModel
import com.mathadventure.app.presentation.pilot.PilotSessionViewModelFactory
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.theme.LocalReduceMotion
import com.mathadventure.app.ui.theme.animateContentSizeForMotion
import kotlinx.coroutines.launch

internal object AppRoute {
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
internal fun MathAdventureNavigation() {
    val application = LocalContext.current.applicationContext as MathAdventureApplication
    val catalog = remember(application) { application.container.gradeCatalogRepository.load() }
    val selectionStore = remember(application) { application.container.selectedGradeStore }
    var selectedGradeId by rememberSaveable {
        mutableStateOf(selectionStore.getSelectedGradeId()?.takeIf { catalog.grade(it) != null })
    }
    val selectedGrade = selectedGradeId?.let(catalog::grade)

    when {
        selectedGrade == null -> GradeSelectionScreen(
            catalog = catalog,
            selectedGradeId = null,
            onSelectGrade = { grade ->
                selectionStore.selectGrade(grade.gradeId)
                selectedGradeId = grade.gradeId
            },
        )

        !selectedGrade.isRuntimeAvailable -> GradeComingSoonScreen(
            grade = selectedGrade,
            onChooseAnotherGrade = {
                selectionStore.clearSelection()
                selectedGradeId = null
            },
        )

        else -> {
            val runtimeResult = remember(selectedGrade.gradeId) {
                runCatching { application.container.gradeRuntimeRepository.load(selectedGrade) }
            }
            val onChangeGrade = {
                selectionStore.clearSelection()
                selectedGradeId = null
            }
            val runtime = runtimeResult.getOrNull()
            if (runtime == null) {
                GradeRuntimeErrorScreen(grade = selectedGrade, onChooseAnotherGrade = onChangeGrade)
            } else {
                ActiveGradeNavigation(
                    application = application,
                    grade = selectedGrade,
                    runtime = runtime,
                    onChangeGrade = onChangeGrade,
                )
            }
        }
    }
}

@Composable
private fun ActiveGradeNavigation(
    application: MathAdventureApplication,
    grade: GradeCatalogEntry,
    runtime: com.mathadventure.app.data.content.GradeRuntimeConfiguration,
    onChangeGrade: () -> Unit,
) {
    val factory = remember(application, grade.gradeId, runtime.subject.expectedPackId, runtime.subject.expectedContentReleaseId) {
        PilotSessionViewModelFactory(
            contentRepository = runtime.contentRepository,
            progressRepository = application.container.progressRepository,
        )
    }
    val viewModel: PilotSessionViewModel = viewModel(
        key = "${grade.gradeId}:${runtime.subject.expectedPackId}:${runtime.subject.expectedContentReleaseId}",
        factory = factory,
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val curriculumMap = runtime.curriculumMap
    var completedLessonTitle by rememberSaveable { mutableStateOf("") }
    var completedLessonActivityCount by rememberSaveable { mutableStateOf(0) }
    var completedEvidenceNarrative by rememberSaveable { mutableStateOf("") }
    var completedEvidencePrompt by rememberSaveable { mutableStateOf("") }
    var introLessonId by rememberSaveable { mutableStateOf("") }
    val reduceMotion = LocalReduceMotion.current

    var completedLessonTitle by rememberSaveable { mutableStateOf("") }
    var completedLessonActivityCount by rememberSaveable { mutableStateOf(0) }
    var completedEvidenceNarrative by rememberSaveable { mutableStateOf("") }
    var completedEvidencePrompt by rememberSaveable { mutableStateOf("") }
    var introLessonId by rememberSaveable { mutableStateOf("") }
    val reduceMotion = LocalReduceMotion.current

    NavHost(
        navController = navController,
        startDestination = AppRoute.HOME,
        enterTransition = {
            if (reduceMotion) {
                EnterTransition.None
            } else {
                fadeIn(animationSpec = tween(durationMillis = 170)) +
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(durationMillis = 220),
                    )
            }
        },
        exitTransition = {
            if (reduceMotion) {
                ExitTransition.None
            } else {
                fadeOut(animationSpec = tween(durationMillis = 130)) +
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(durationMillis = 220),
                    )
            }
        },
        popEnterTransition = {
            if (reduceMotion) {
                EnterTransition.None
            } else {
                fadeIn(animationSpec = tween(durationMillis = 170)) +
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(durationMillis = 220),
                    )
            }
        },
        popExitTransition = {
            if (reduceMotion) {
                ExitTransition.None
            } else {
                fadeOut(animationSpec = tween(durationMillis = 130)) +
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(durationMillis = 220),
                    )
            }
        },
    ) {
        composable(AppRoute.HOME) {
            HomeScreen(
                state = uiState,
                gradeTitleFa = grade.titleFa,
                onChangeGrade = onChangeGrade,
                onRetryLoad = viewModel::retryInitialLoad,
                onStartOrResume = {
                    scope.launch {
                        val session = viewModel.startOrResume()
                        navController.navigate(if (session.status == PilotProgressRepository.STATUS_COMPLETED) AppRoute.COMPLETE else AppRoute.PILOT) {
                            launchSingleTop = true
                        }
                    }
                },
                onStartNew = { recommendedLessonId ->
                    introLessonId = recommendedLessonId
                        ?: uiState.pack?.lessons?.firstOrNull()?.lessonId.orEmpty()
                    navController.navigate(AppRoute.LESSON_INTRO) { launchSingleTop = true }
                },
                onOpenReview = {
                    if (uiState.isReviewMode) viewModel.finishReview()
                    navController.navigate(AppRoute.REVIEW_LIBRARY) { launchSingleTop = true }
                },
                onOpenCurriculum = {
                    navController.navigate(AppRoute.CURRICULUM_MAP) { launchSingleTop = true }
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
            val completedLessonForScreen = uiState.pack?.lessons?.firstOrNull { it.titleFa == completedLessonTitle }
            val completedActivitiesForScreen = uiState.activities.filter { it.lessonId == completedLessonForScreen?.lessonId }
            LessonCompleteScreen(
                lessonTitle = completedLessonTitle,
                activityCount = completedLessonActivityCount,
                stages = completedLessonForScreen?.stageMap.orEmpty(),
                activities = completedActivitiesForScreen,
                completedActivityIds = uiState.completedActivityIds,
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
            val engagementSummary = remember(uiState.learningTrail) {
                LearningEngagementBuilder.build(uiState.learningTrail)
            }
            CurriculumMapScreen(
                curriculum = curriculumMap,
                lessons = uiState.pack?.lessons.orEmpty(),
                completedActivityIds = uiState.completedActivityIds,
                collectedBadgeLessonIds = engagementSummary.collectedBadges.map { it.lessonId }.toSet(),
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
                    onRetry = viewModel::retryInitialLoad,
                )
            } else if (!uiState.isReviewMode && session?.status == PilotProgressRepository.STATUS_COMPLETED) {
                val lastLessonForCompletion = uiState.pack?.lessons?.lastOrNull()
                CompletionScreen(
                    correctCount = session.correctCount,
                    activityCount = uiState.activities.size,
                    learningTrail = uiState.learningTrail,
                    stages = lastLessonForCompletion?.stageMap.orEmpty(),
                    activities = uiState.activities.filter { it.lessonId == lastLessonForCompletion?.lessonId },
                    completedActivityIds = uiState.completedActivityIds,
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
                    onSubmitTrace = { strokes -> scope.launch { viewModel.submitNumberTrace(strokes) } },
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
                    onSubmitTrace = { strokes -> scope.launch { viewModel.submitNumberTrace(strokes) } },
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
