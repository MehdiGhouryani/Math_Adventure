package com.mathadventure.app.presentation.pilot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mathadventure.app.core.learning.ActivityAnswerEvaluator
import com.mathadventure.app.core.learning.AdaptiveLearningEngine
import com.mathadventure.app.core.learning.AdaptiveSupportTip
import com.mathadventure.app.core.learning.ActivityResponse
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.tapSequenceObjectIds
import com.mathadventure.app.core.learning.tapSequenceSelectionLimit
import com.mathadventure.app.core.learning.NumberTraceStroke
import com.mathadventure.app.core.learning.DataSortingEngine
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.ActivityInteractionEvent
import com.mathadventure.app.core.learning.ActivityInteractionStatus
import com.mathadventure.app.core.learning.ActivityInteractionStateMachine
import com.mathadventure.app.core.learning.EvaluationResult
import com.mathadventure.app.core.learning.FeedbackEngine
import com.mathadventure.app.core.learning.FeedbackPresentation
import com.mathadventure.app.core.learning.RecordedActivityAttempt
import com.mathadventure.app.core.learning.LearningGraphAnalyzer
import com.mathadventure.app.core.learning.SkillDefinition
import com.mathadventure.app.data.content.PilotContentRepository
import com.mathadventure.app.data.content.PilotContentPack
import com.mathadventure.app.data.content.LearningTrailBuilder
import com.mathadventure.app.data.content.LearningTrailSummary
import com.mathadventure.app.data.local.PilotSessionEntity
import com.mathadventure.app.data.progress.CountSequenceDraftState
import com.mathadventure.app.data.progress.ReviewDraftState
import com.mathadventure.app.data.progress.PilotProgressRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext



class PilotSessionViewModel(
    private val contentRepository: PilotContentRepository,
    private val progressRepository: PilotProgressRepository,
    private val contentPackLoader: suspend () -> PilotContentPack = {
        withContext(Dispatchers.IO) { contentRepository.loadPack() }
    },
) : ViewModel() {
    private val _uiState = MutableStateFlow(PilotAppUiState())
    val uiState: StateFlow<PilotAppUiState> = _uiState.asStateFlow()
    @Volatile private var submissionGeneration = 0L
    private val submissionMutex = Mutex()
    private val tapMutex = Mutex()
    private val interactionDraftMutex = Mutex()
    private val hintMutex = Mutex()
    private val advanceMutex = Mutex()
    private val initializationMutex = Mutex()
    private var sessionObservationJob: Job? = null
    private val sessionObserver = PilotSessionObserver(progressRepository)

    init {
        retryInitialLoad()
    }

    /**
     * Reloads the local content pack and starts a fresh Room observation.
     * Concurrent taps are ignored while the same initialization attempt is running.
     */
    fun retryInitialLoad() {
        viewModelScope.launch {
            if (!initializationMutex.tryLock()) return@launch
            try {
                sessionObservationJob?.cancelAndJoin()
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }

                try {
                    val pack = contentPackLoader()
                    val normalizedSession = withContext(Dispatchers.IO) {
                        progressRepository.normalizeLatestSession(
                            packId = pack.packId,
                            contentReleaseId = pack.contentReleaseId,
                            contentSchemaVersion = pack.schemaVersion,
                            activityIds = pack.activities.map { it.activityId },
                        )
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            activities = pack.activities,
                            pack = pack,
                            latestSession = normalizedSession,
                            currentHint = normalizedSession?.lastHintTextFa,
                            errorMessage = null,
                        )
                    }
                    sessionObservationJob = viewModelScope.launch {
                        observePackSession(pack)
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "بارگذاری بازی‌ها با مشکل روبه‌رو شد.",
                        )
                    }
                }
            } finally {
                initializationMutex.unlock()
            }
        }
    }

    private suspend fun observePackSession(pack: PilotContentPack) {
        try {
            sessionObserver.observe(pack)
                .collect { observation ->
                    _uiState.update { current ->
                        val session = observation.session
                        if (current.isReviewMode) {
                            // Main-session observations must never overwrite an in-progress review.
                            current.copy(
                                latestSession = session,
                                skillEvidence = observation.evidence,
                                completedActivityIds = observation.completedActivityIds,
                            )
                        } else {
                            val isSameActivity = current.latestSession?.sessionId == session?.sessionId &&
                                current.latestSession?.activeActivityIndex == session?.activeActivityIndex
                            val observedTask = session?.activeActivityIndex?.let(current.activities::getOrNull)
                            val attempt = observation.latestAttempt
                            val newestDraftTimestamp = listOfNotNull(
                                observation.countSequenceDraft.updatedAtEpochMillis,
                                observation.activityDraftUpdatedAtEpochMillis,
                            ).maxOrNull()
                            val attemptSupersededByRetry = attempt != null &&
                                newestDraftTimestamp != null &&
                                newestDraftTimestamp > attempt.submittedAtEpochMillis &&
                                observation.activityDraftLastEvaluationResult == null
                            val retryAlreadyStarted = isSameActivity &&
                                current.currentEvaluation == null &&
                                current.interactionStatus in setOf(
                                    ActivityInteractionStatus.RETRY_AVAILABLE,
                                    ActivityInteractionStatus.IN_PROGRESS,
                                )
                            val ignorePreviousAttempt = attemptSupersededByRetry || retryAlreadyStarted
                            val activeAttempt = attempt?.takeUnless { ignorePreviousAttempt }
                            val restoredFeedback = if (observedTask != null && activeAttempt != null) {
                                FeedbackEngine.create(observedTask, activeAttempt)
                            } else null
                            current.copy(
                                latestSession = session,
                                skillEvidence = observation.evidence,
                                completedActivityIds = observation.completedActivityIds,
                                currentTappedIds = observation.countSequenceDraft.selectedObjectIds,
                                currentInteractionDraftJson = observation.interactionDraftJson,
                                currentFeedback = if (ignorePreviousAttempt) null
                                    else restoredFeedback ?: if (isSameActivity) current.currentFeedback else null,
                                currentHint = if (isSameActivity) current.currentHint else session?.lastHintTextFa,
                                currentEvaluation = activeAttempt?.result
                                    ?: if (ignorePreviousAttempt) null
                                    else observation.countSequenceDraft.lastEvaluationResult
                                        ?: if (isSameActivity) current.currentEvaluation else null,
                                isCurrentCorrect = activeAttempt?.result == EvaluationResult.CORRECT
                                    || (activeAttempt == null && !ignorePreviousAttempt && isSameActivity && current.isCurrentCorrect),
                                interactionStatus = when (activeAttempt?.result) {
                                    EvaluationResult.CORRECT -> ActivityInteractionStatus.COMPLETED
                                    EvaluationResult.INCORRECT -> ActivityInteractionStatus.INCORRECT
                                    else -> when {
                                        retryAlreadyStarted -> current.interactionStatus
                                        attemptSupersededByRetry && observation.countSequenceDraft.selectedObjectIds.isEmpty() &&
                                            observation.interactionDraftJson.isNullOrBlank() -> ActivityInteractionStatus.RETRY_AVAILABLE
                                        attemptSupersededByRetry || !observation.interactionDraftJson.isNullOrBlank() ||
                                            observation.countSequenceDraft.selectedObjectIds.isNotEmpty() -> ActivityInteractionStatus.IN_PROGRESS
                                        isSameActivity -> current.interactionStatus
                                        else -> ActivityInteractionStatus.INITIAL
                                    }
                                },
                            )
                        }
                    }
                }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = error.message ?: "همگام‌سازی وضعیت ماجراجویی با مشکل روبه‌رو شد.",
                )
            }
        }
    }

    suspend fun startOrResume(): PilotSessionEntity {
        val ready = _uiState.first { !it.isLoading }
        check(ready.errorMessage == null) { ready.errorMessage ?: "Content is unavailable" }
        val pack = ready.pack ?: error("Pilot pack metadata is unavailable")
        val session = progressRepository.startOrResume(
            packId = pack.packId,
            contentReleaseId = pack.contentReleaseId,
            contentSchemaVersion = pack.schemaVersion,
            activityIds = ready.activities.map { it.activityId },
        )
        val completedActivityIds = withContext(Dispatchers.IO) {
            progressRepository.getCompletedActivityIdsForPack(pack.packId, pack.contentReleaseId)
        }
        val activeTask = ready.activities.getOrNull(session.activeActivityIndex)
        val restoredAttempt = activeTask?.let { task ->
            withContext(Dispatchers.IO) { progressRepository.getLatestAttempt(session.sessionId, task.activityId) }
        }
        val restoredActivityDraft = activeTask?.let { task ->
            withContext(Dispatchers.IO) { progressRepository.getActivityDraftState(session.sessionId, task.activityId) }
        }
        val restoredInteractionDraftJson = restoredActivityDraft
            ?.takeIf { it.draftType == activeTask?.interactionDraftType() }
            ?.stateJson
        val restoredTapSequenceIds = activeTask?.prompt?.tapSequenceObjectIds()
        val restoredDraft = if (restoredTapSequenceIds != null) {
            withContext(Dispatchers.IO) {
                progressRepository.getCountSequenceDraft(
                    session.sessionId,
                    activeTask.activityId,
                    restoredTapSequenceIds,
                )
            }
        } else CountSequenceDraftState()
        val newestDraftTimestamp = listOfNotNull(
            restoredDraft.updatedAtEpochMillis,
            restoredActivityDraft?.updatedAtEpochMillis,
        ).maxOrNull()
        val restoredAttemptSupersededByRetry = restoredAttempt != null &&
            newestDraftTimestamp != null &&
            newestDraftTimestamp > restoredAttempt.submittedAtEpochMillis &&
            restoredActivityDraft?.lastEvaluationResult == null
        val activeAttempt = restoredAttempt?.takeUnless { restoredAttemptSupersededByRetry }
        val restoredFeedback = if (activeTask != null && activeAttempt != null) {
            FeedbackEngine.create(activeTask, activeAttempt)
        } else null
        _uiState.update { current ->
            current.copy(
                latestSession = session,
                skillEvidence = if (current.latestSession?.sessionId == session.sessionId) current.skillEvidence else emptyMap(),
                completedActivityIds = completedActivityIds,
                currentTappedIds = restoredDraft.selectedObjectIds,
                currentInteractionDraftJson = restoredInteractionDraftJson,
                currentFeedback = restoredFeedback,
                currentHint = session.lastHintTextFa,
                currentEvaluation = activeAttempt?.result ?: if (restoredAttemptSupersededByRetry) null else restoredDraft.lastEvaluationResult,
                isCurrentCorrect = activeAttempt?.result == EvaluationResult.CORRECT,
                interactionStatus = when (activeAttempt?.result) {
                    EvaluationResult.CORRECT -> ActivityInteractionStatus.COMPLETED
                    EvaluationResult.INCORRECT -> ActivityInteractionStatus.INCORRECT
                    else -> when {
                        restoredAttemptSupersededByRetry && restoredDraft.selectedObjectIds.isEmpty() && restoredInteractionDraftJson.isNullOrBlank() ->
                            ActivityInteractionStatus.RETRY_AVAILABLE
                        restoredAttemptSupersededByRetry || restoredDraft.selectedObjectIds.isNotEmpty() || !restoredInteractionDraftJson.isNullOrBlank() ->
                            ActivityInteractionStatus.IN_PROGRESS
                        else -> ActivityInteractionStatus.INITIAL
                    }
                },
                reviewActivityId = null,
                reviewHintsUsed = 0,
            )
        }
        return session
    }

    suspend fun recordLessonStageMilestone(lessonId: String, stageId: String, milestone: String) {
        val session = _uiState.value.latestSession ?: error("No active lesson session")
        progressRepository.recordLessonStageMilestone(session.sessionId, lessonId, stageId, milestone)
    }

    suspend fun startNewSession(lessonId: String? = null): PilotSessionEntity {
        val ready = _uiState.first { !it.isLoading }
        check(ready.errorMessage == null)
        val pack = ready.pack ?: error("Pilot pack metadata is unavailable")
        val startIndex = if (lessonId == null) 0 else {
            ready.activities.indexOfFirst { it.lessonId == lessonId }.also { index ->
                require(index >= 0) { "Lesson $lessonId has no executable activity in this content release" }
            }
        }
        val session = progressRepository.startNewSession(
            packId = pack.packId,
            contentReleaseId = pack.contentReleaseId,
            contentSchemaVersion = pack.schemaVersion,
            startActivityIndex = startIndex,
        )
        _uiState.update {
            it.copy(
                latestSession = session,
                skillEvidence = emptyMap(),
                completedActivityIds = emptySet(),
                currentTappedIds = emptyList(),
                currentInteractionDraftJson = null,
                currentFeedback = null,
                currentHint = null,
                currentEvaluation = null,
                isCurrentCorrect = false,
                interactionStatus = ActivityInteractionStatus.INITIAL,
                reviewActivityId = null,
                reviewHintsUsed = 0,
            )
        }
        return session
    }

    suspend fun startReview(activityId: String) {
        val ready = _uiState.first { !it.isLoading }
        check(ready.errorMessage == null) { ready.errorMessage ?: "Content is unavailable" }
        val pack = ready.pack ?: error("Pilot pack metadata is unavailable")
        val task = ready.activities.firstOrNull { it.activityId == activityId }
            ?: error("Review activity is not part of the active content release")
        val (draft, previousAttempt) = withContext(Dispatchers.IO) {
            progressRepository.getReviewDraft(pack.packId, pack.contentReleaseId, task) to
                progressRepository.getLatestReviewAttempt(pack.packId, pack.contentReleaseId, task.activityId)
        }
        val retryStartedAfterPreviousAttempt = previousAttempt != null &&
            draft.updatedAtEpochMillis != null &&
            draft.updatedAtEpochMillis > previousAttempt.submittedAtEpochMillis &&
            draft.lastEvaluationResult == null
        val activeAttempt = previousAttempt?.takeUnless { retryStartedAfterPreviousAttempt }
        val previousFeedback = activeAttempt
            ?.takeIf { it.result == EvaluationResult.INCORRECT }
            ?.let { FeedbackEngine.create(task, it) }
        _uiState.update {
            it.copy(
                reviewActivityId = activityId,
                reviewHintsUsed = draft.hintsUsed,
                currentTappedIds = draft.selectedObjectIds,
                currentHint = draft.lastHintTextFa,
                currentInteractionDraftJson = draft.interactionDraftJson,
                currentFeedback = previousFeedback,
                currentEvaluation = if (retryStartedAfterPreviousAttempt) null
                    else draft.lastEvaluationResult ?: activeAttempt?.result?.takeIf { result -> result == EvaluationResult.INCORRECT },
                // A stored correct answer never auto-completes a new, child-started review.
                isCurrentCorrect = false,
                interactionStatus = when {
                    draft.lastEvaluationResult == EvaluationResult.INCORRECT && !retryStartedAfterPreviousAttempt ->
                        ActivityInteractionStatus.INCORRECT
                    retryStartedAfterPreviousAttempt && draft.interactionDraftJson.isNullOrBlank() && draft.selectedObjectIds.isEmpty() ->
                        ActivityInteractionStatus.RETRY_AVAILABLE
                    retryStartedAfterPreviousAttempt || !draft.interactionDraftJson.isNullOrBlank() || draft.selectedObjectIds.isNotEmpty() ->
                        ActivityInteractionStatus.IN_PROGRESS
                    else -> ActivityInteractionStatus.INITIAL
                },
                errorMessage = null,
            )
        }
    }

    fun finishReview() {
        _uiState.update {
            it.copy(
                reviewActivityId = null,
                reviewHintsUsed = 0,
                currentTappedIds = emptyList(),
                currentFeedback = null,
                currentHint = null,
                currentEvaluation = null,
                currentInteractionDraftJson = null,
                isCurrentCorrect = false,
                interactionStatus = if (it.latestSession?.status == PilotProgressRepository.STATUS_ACTIVE) ActivityInteractionStatus.INITIAL else it.interactionStatus,
                errorMessage = null,
            )
        }
    }

    fun tapCountObject(objectId: String, owner: InteractionDraftTarget? = _uiState.value.interactionDraftTarget) {
        viewModelScope.launch {
            tapMutex.withLock {
                val current = _uiState.value
                if (current.interactionDraftTarget != owner || current.interactionStatus == ActivityInteractionStatus.PAUSED) return@withLock
                val task = current.currentActivity ?: return@withLock
                val session = current.latestSession
                val pack = current.pack
                val objectIds = task.prompt.tapSequenceObjectIds() ?: return@withLock
                val selectionLimit = task.prompt.tapSequenceSelectionLimit() ?: objectIds.size
                if (selectionLimit !in 1..objectIds.size) return@withLock
                if (current.isCurrentCorrect || current.currentTappedIds.size >= selectionLimit ||
                    objectId !in objectIds || objectId in current.currentTappedIds
                ) return@withLock
                if (current.isReviewMode && pack == null) return@withLock
                if (!current.isReviewMode && session == null) return@withLock

                val nextTaps = current.currentTappedIds + objectId
                _uiState.update {
                    it.copy(
                        currentTappedIds = nextTaps,
                        currentFeedback = null,
                        currentEvaluation = null,
                        interactionStatus = ActivityInteractionStateMachine.transition(it.interactionStatus, ActivityInteractionEvent.ActionRecorded),
                    )
                }

                val saved = runCatching {
                    withContext(Dispatchers.IO) {
                        if (current.isReviewMode) {
                            progressRepository.saveReviewDraft(
                                packId = pack!!.packId,
                                contentReleaseId = pack.contentReleaseId,
                                task = task,
                                selectedObjectIds = nextTaps,
                                lastEvaluationResult = null,
                                hintsUsed = current.currentHintsUsed,
                                lastHintTextFa = current.currentHint,
                            )
                        } else {
                            progressRepository.saveCountSequenceDraft(
                                sessionId = session!!.sessionId,
                                activityIds = current.activities.map { it.activityId },
                                activityId = task.activityId,
                                selectedObjectIds = nextTaps,
                                validObjectIds = objectIds,
                            )
                        }
                    }
                }
                saved.onFailure { error ->
                    _uiState.update { latest ->
                        if (latest.currentActivity?.activityId == task.activityId) {
                            latest.copy(
                                currentTappedIds = current.currentTappedIds,
                                errorMessage = error.message ?: "ذخیرهٔ وضعیت بازی انجام نشد.",
                            )
                        } else latest
                    }
                    return@withLock
                }

                if (nextTaps.size == selectionLimit) {
                    submitResponse(
                        owner,
                        ActivityResponse.OrderedIds(nextTaps),
                        sessionId = if (current.isReviewMode) null else session?.sessionId,
                        task = task,
                        hintsUsed = current.currentHintsUsed,
                    )
                }
            }
        }
    }

    suspend fun submitNumeric(value: Int, owner: InteractionDraftTarget? = _uiState.value.interactionDraftTarget) {
        submitResponse(owner, ActivityResponse.NumericValue(value))
    }

    suspend fun submitNumberTrace(strokes: List<NumberTraceStroke>, owner: InteractionDraftTarget? = _uiState.value.interactionDraftTarget) {
        val currentTask = _uiState.value.currentActivity ?: return
        if (currentTask.prompt !is ActivityPrompt.TraceNumber) return
        submitResponse(owner, ActivityResponse.NumberTrace(strokes), task = currentTask)
    }

    suspend fun submitChoice(value: String, owner: InteractionDraftTarget? = _uiState.value.interactionDraftTarget) {
        val task = _uiState.value.currentActivity
        val sortPrompt = task?.prompt as? com.mathadventure.app.core.learning.ActivityPrompt.CategorySort
        if (sortPrompt != null && sortPrompt.items.isNotEmpty()) {
            val response = DataSortingEngine.decodeResponse(value, sortPrompt.items, sortPrompt.categories)
            submitResponse(owner, response, task = task)
        } else {
            submitResponse(owner, ActivityResponse.ExactChoice(value), task = task)
        }
    }

    private suspend fun submitResponse(
        owner: InteractionDraftTarget?,
        response: ActivityResponse,
        sessionId: String? = _uiState.value.latestSession?.sessionId,
        task: ActivityTask? = _uiState.value.currentActivity,
        hintsUsed: Int = _uiState.value.currentHintsUsed,
        generation: Long = submissionGeneration,
    ) = submissionMutex.withLock {
        val snapshot = _uiState.value
        if (owner == null || snapshot.interactionDraftTarget != owner || snapshot.isCurrentCorrect ||
            snapshot.interactionStatus == ActivityInteractionStatus.PAUSED || generation != submissionGeneration
        ) return@withLock
        val currentTask = task ?: return@withLock
        if (snapshot.currentActivity?.activityId != currentTask.activityId) return@withLock
        val reviewPack = snapshot.pack
        val currentSessionId = sessionId ?: snapshot.latestSession?.sessionId
        if (snapshot.isReviewMode) {
            if (snapshot.reviewActivityId != currentTask.activityId || reviewPack == null) return@withLock
        } else {
            if (currentSessionId == null || snapshot.latestSession?.sessionId != currentSessionId) return@withLock
        }
        val result = ActivityAnswerEvaluator.evaluate(currentTask.expectedAnswer, response)
        if (result == EvaluationResult.CORRECT || result == EvaluationResult.INCORRECT) {
            runCatching {
                withContext(Dispatchers.IO) {
                    if (snapshot.isReviewMode) {
                        progressRepository.recordReviewAttempt(
                            packId = reviewPack!!.packId,
                            contentReleaseId = reviewPack.contentReleaseId,
                            task = currentTask,
                            response = response,
                            result = result,
                            hintsUsed = hintsUsed,
                            lastHintTextFa = snapshot.currentHint,
                        )
                    } else {
                        progressRepository.recordAttempt(
                            sessionId = currentSessionId!!,
                            task = currentTask,
                            activityIds = snapshot.activities.map { it.activityId },
                            response = response,
                            result = result,
                            hintsUsed = hintsUsed,
                        )
                    }
                }
            }.onFailure { error ->
                _uiState.update {
                    if (it.interactionDraftTarget == owner) it.copy(errorMessage = "ذخیره پاسخ انجام نشد.") else it
                }
                return@withLock
            }
        }

        submissionGeneration++
        val feedbackPresentation = if (result == EvaluationResult.CORRECT || result == EvaluationResult.INCORRECT) {
            FeedbackEngine.create(
                currentTask,
                RecordedActivityAttempt(
                    response = response,
                    result = result,
                    hintsUsed = hintsUsed,
                    submittedAtEpochMillis = System.currentTimeMillis(),
                ),
            )
        } else {
            FeedbackEngine.createInputGuidance(currentTask, result)
        }
        _uiState.update {
            if (it.interactionDraftTarget != owner) return@update it
            it.copy(
                currentFeedback = feedbackPresentation,
                currentEvaluation = result,
                isCurrentCorrect = result == EvaluationResult.CORRECT,
                interactionStatus = run {
                    val evaluated = ActivityInteractionStateMachine.transition(
                        ActivityInteractionStateMachine.transition(snapshot.interactionStatus, ActivityInteractionEvent.Validate),
                        ActivityInteractionEvent.Evaluated(result),
                    )
                    if (result == EvaluationResult.CORRECT) {
                        ActivityInteractionStateMachine.transition(evaluated, ActivityInteractionEvent.Complete)
                    } else evaluated
                },
            )
        }
    }

    suspend fun revealNextHint(): String? = hintMutex.withLock {
        val current = _uiState.value
        val task = current.currentActivity ?: return@withLock null
        if (current.isCurrentCorrect) return@withLock null
        val nextHint = task.hintsFa.getOrNull(current.currentHintsUsed) ?: return@withLock null
        if (current.isReviewMode) {
            val pack = current.pack ?: return@withLock null
            val nextCount = current.reviewHintsUsed + 1
            withContext(Dispatchers.IO) {
                progressRepository.saveReviewDraft(
                    packId = pack.packId,
                    contentReleaseId = pack.contentReleaseId,
                    task = task,
                    selectedObjectIds = current.currentTappedIds,
                    lastEvaluationResult = current.currentEvaluation?.takeIf { it == EvaluationResult.INCORRECT },
                    hintsUsed = nextCount,
                    lastHintTextFa = nextHint,
                )
            }
            _uiState.update {
                if (it.interactionDraftTarget != current.interactionDraftTarget || it.isCurrentCorrect) return@update it
                it.copy(
                    reviewHintsUsed = nextCount,
                    currentHint = nextHint,
                    interactionStatus = ActivityInteractionStateMachine.transition(it.interactionStatus, ActivityInteractionEvent.HintRequested),
                )
            }
        } else {
            val session = current.latestSession ?: return@withLock null
            val updated = withContext(Dispatchers.IO) {
                progressRepository.setHintsUsed(
                    session.sessionId,
                    session.hintsUsedForCurrentActivity + 1,
                    nextHint,
                    expectedIndex = session.activeActivityIndex,
                )
            }
            if (updated.activeActivityIndex != session.activeActivityIndex) return@withLock null
            _uiState.update {
                if (it.interactionDraftTarget != current.interactionDraftTarget || it.isCurrentCorrect) return@update it
                it.copy(
                    latestSession = updated,
                    currentHint = nextHint,
                    interactionStatus = ActivityInteractionStateMachine.transition(it.interactionStatus, ActivityInteractionEvent.HintRequested),
                )
            }
        }
        nextHint
    }

    /** Launches a renderer draft save bound to the activity/session that created the callback. */
    fun saveCurrentInteractionDraft(target: InteractionDraftTarget, compactState: String) {
        viewModelScope.launch {
            persistCurrentInteractionDraft(target, compactState)
        }
    }

    /**
     * Persists a renderer draft only while its captured owner still matches the active screen.
     * Kept suspendable so persistence ordering and stale-callback rejection can be tested directly.
     */
    internal suspend fun persistCurrentInteractionDraft(
        target: InteractionDraftTarget,
        compactState: String,
    ) {
        interactionDraftMutex.withLock {
            val current = _uiState.value
            if (current.interactionDraftTarget != target || current.isCurrentCorrect) return@withLock
            val task = current.currentActivity ?: return@withLock
            val draftType = task.interactionDraftType() ?: return@withLock
            runCatching {
                withContext(Dispatchers.IO) {
                    if (current.isReviewMode) {
                        val pack = current.pack ?: error("Review content is unavailable")
                        progressRepository.saveReviewInteractionDraft(
                            packId = pack.packId,
                            contentReleaseId = pack.contentReleaseId,
                            task = task,
                            draftType = draftType,
                            compactState = compactState,
                        )
                    } else {
                        val session = current.latestSession ?: error("No active learning session")
                        progressRepository.saveInteractionDraft(
                            sessionId = session.sessionId,
                            activityIds = current.activities.map { it.activityId },
                            activityId = task.activityId,
                            draftType = draftType,
                            compactState = compactState,
                        )
                    }
                }
            }.onSuccess {
                _uiState.update { latest ->
                    if (latest.interactionDraftTarget == target) {
                        latest.copy(
                            currentInteractionDraftJson = compactState.takeIf(String::isNotBlank),
                            interactionStatus = ActivityInteractionStateMachine.transition(latest.interactionStatus, ActivityInteractionEvent.ActionRecorded),
                            errorMessage = null,
                        )
                    } else latest
                }
            }.onFailure { error ->
                _uiState.update { latest ->
                    if (latest.interactionDraftTarget == target) {
                        latest.copy(errorMessage = error.message ?: "ذخیره وضعیت دست‌ورزی انجام نشد.")
                    } else latest
                }
            }
        }
    }

    fun undoLastCountObject() {
        viewModelScope.launch {
            tapMutex.withLock {
                val current = _uiState.value
                if (current.isCurrentCorrect) return@withLock
                val task = current.currentActivity ?: return@withLock
                val validIds = task.prompt.tapSequenceObjectIds() ?: return@withLock
                if (current.currentTappedIds.isEmpty()) return@withLock
                val nextTaps = current.currentTappedIds.dropLast(1)
                _uiState.update {
                    it.copy(
                        currentTappedIds = nextTaps,
                        currentFeedback = null,
                        currentEvaluation = null,
                        interactionStatus = ActivityInteractionStateMachine.transition(it.interactionStatus, ActivityInteractionEvent.ActionRecorded),
                    )
                }
                runCatching {
                    withContext(Dispatchers.IO) {
                        if (current.isReviewMode) {
                            val pack = current.pack ?: error("Review content is unavailable")
                            progressRepository.saveReviewDraft(
                                packId = pack.packId,
                                contentReleaseId = pack.contentReleaseId,
                                task = task,
                                selectedObjectIds = nextTaps,
                                lastEvaluationResult = null,
                                hintsUsed = current.currentHintsUsed,
                                lastHintTextFa = current.currentHint,
                            )
                        } else {
                            val session = current.latestSession ?: error("No active session")
                            progressRepository.saveCountSequenceDraft(
                                sessionId = session.sessionId,
                                activityIds = current.activities.map { it.activityId },
                                activityId = task.activityId,
                                selectedObjectIds = nextTaps,
                                validObjectIds = validIds,
                            )
                        }
                    }
                }.onFailure { error ->
                    _uiState.update {
                        if (it.currentActivity?.activityId == task.activityId) it.copy(
                            currentTappedIds = current.currentTappedIds,
                            errorMessage = error.message ?: "بازگرداندن آخرین انتخاب انجام نشد.",
                        ) else it
                    }
                }
            }
        }
    }

    fun resetCountSequence() {
        viewModelScope.launch {
            tapMutex.withLock {
                val current = _uiState.value
                if (current.isCurrentCorrect) return@withLock
                val task = current.currentActivity ?: return@withLock
                if (task.prompt.tapSequenceObjectIds() == null) return@withLock
                _uiState.update {
                    it.copy(
                        currentTappedIds = emptyList(),
                        currentFeedback = null,
                        currentEvaluation = null,
                        interactionStatus = if (current.interactionStatus == ActivityInteractionStatus.RETRY_AVAILABLE) {
                            ActivityInteractionStatus.RETRY_AVAILABLE
                        } else {
                            ActivityInteractionStateMachine.transition(it.interactionStatus, ActivityInteractionEvent.Reset)
                        },
                    )
                }
                runCatching {
                    withContext(Dispatchers.IO) {
                        if (current.isReviewMode) {
                            val pack = current.pack ?: error("Review content is unavailable")
                            progressRepository.saveReviewDraft(
                                packId = pack.packId,
                                contentReleaseId = pack.contentReleaseId,
                                task = task,
                                selectedObjectIds = emptyList(),
                                lastEvaluationResult = null,
                                hintsUsed = current.currentHintsUsed,
                                lastHintTextFa = current.currentHint,
                            )
                        } else {
                            val session = current.latestSession ?: error("No active session")
                            val validIds = task.prompt.tapSequenceObjectIds() ?: error("Count-sequence IDs are unavailable")
                            progressRepository.saveCountSequenceDraft(
                                sessionId = session.sessionId,
                                activityIds = current.activities.map { it.activityId },
                                activityId = task.activityId,
                                selectedObjectIds = emptyList(),
                                validObjectIds = validIds,
                            )
                        }
                    }
                }.onFailure { error ->
                    _uiState.update {
                        if (it.currentActivity?.activityId == task.activityId) {
                            it.copy(
                                currentTappedIds = current.currentTappedIds,
                                errorMessage = error.message ?: "پاک‌کردن وضعیت شمارش انجام نشد.",
                            )
                        } else it
                    }
                }
            }
        }
    }

    suspend fun advance(): PilotSessionEntity = advanceMutex.withLock {
        val current = _uiState.value
        check(!current.isReviewMode) { "Review mode does not advance the main learning session" }
        check(current.isCurrentCorrect) { "Current activity has not been completed" }
        val session = current.latestSession ?: error("No active session")
        val contentPack = current.pack ?: error("Pilot content pack is unavailable")
        val activityIds = current.activities.map { it.activityId }
        val updated = withContext(Dispatchers.IO) { progressRepository.advance(session.sessionId, activityIds) }
        val completedActivityIds = withContext(Dispatchers.IO) {
            progressRepository.getCompletedActivityIdsForPack(contentPack.packId, contentPack.contentReleaseId)
        }
        _uiState.update {
            it.copy(
                latestSession = updated,
                completedActivityIds = completedActivityIds,
                currentTappedIds = emptyList(),
                currentFeedback = null,
                currentHint = null,
                currentEvaluation = null,
                isCurrentCorrect = false,
                interactionStatus = ActivityInteractionStatus.INITIAL,
                errorMessage = null,
            )
        }
        updated
    }

    /** Optional review suggestions. These never block an activity or claim mastery. */
    fun prerequisiteReviewSuggestionsForCurrentActivity(): List<SkillDefinition> {
        val state = _uiState.value
        val graph = state.pack?.skillGraph ?: return emptyList()
        val task = state.currentActivity ?: return emptyList()
        val suggestionIds = task.skillIds.flatMap { skillId ->
            val plan = LearningGraphAnalyzer.prerequisiteReviewSuggestions(graph, skillId, state.skillEvidence)
            if (!plan.isUsable) emptyList() else plan.recommendedSkillIds.dropLast(1)
        }.distinct()
        val byId = graph.skills.associateBy { it.skillId }
        return suggestionIds.mapNotNull(byId::get)
    }

    fun clearCurrentFeedback() {
        val current = _uiState.value
        if (current.currentEvaluation != EvaluationResult.INCORRECT) return
        _uiState.update {
            it.copy(
                currentFeedback = null,
                currentEvaluation = null,
                interactionStatus = ActivityInteractionStateMachine.transition(it.interactionStatus, ActivityInteractionEvent.Retry),
            )
        }

        // Persist the retry boundary with the existing draft row. This makes the dismissal
        // survive Room observation and process recreation without adding a schema column.
        val task = current.currentActivity ?: return
        if (current.isReviewMode) {
            val pack = current.pack ?: return
            val reviewLock = if (task.prompt.tapSequenceObjectIds() != null) tapMutex else interactionDraftMutex
            viewModelScope.launch {
                reviewLock.withLock {
                    val latest = _uiState.value
                    if (latest.reviewActivityId != task.activityId) return@withLock
                    runCatching {
                        withContext(Dispatchers.IO) {
                            progressRepository.saveReviewDraft(
                                packId = pack.packId,
                                contentReleaseId = pack.contentReleaseId,
                                task = task,
                                selectedObjectIds = latest.currentTappedIds,
                                lastEvaluationResult = null,
                                hintsUsed = latest.currentHintsUsed,
                                lastHintTextFa = latest.currentHint,
                            )
                        }
                    }.onFailure { error ->
                        _uiState.update { state ->
                            if (state.reviewActivityId == task.activityId) {
                                state.copy(errorMessage = error.message ?: "ذخیرهٔ شروع دوباره انجام نشد.")
                            } else state
                        }
                    }
                }
            }
            return
        }
        val session = current.latestSession ?: return
        val tapSequenceIds = task.prompt.tapSequenceObjectIds()
        if (tapSequenceIds != null) {
            viewModelScope.launch {
                tapMutex.withLock {
                    val latest = _uiState.value
                    if (latest.latestSession?.sessionId != session.sessionId ||
                        latest.currentActivity?.activityId != task.activityId
                    ) return@withLock
                    runCatching {
                        withContext(Dispatchers.IO) {
                            progressRepository.saveCountSequenceDraft(
                                sessionId = session.sessionId,
                                activityIds = latest.activities.map { it.activityId },
                                activityId = task.activityId,
                                selectedObjectIds = latest.currentTappedIds,
                                validObjectIds = tapSequenceIds,
                            )
                        }
                    }.onFailure { error ->
                        _uiState.update { state ->
                            if (state.currentActivity?.activityId == task.activityId) {
                                state.copy(errorMessage = error.message ?: "ذخیرهٔ شروع دوباره انجام نشد.")
                            } else state
                        }
                    }
                }
            }
        } else {
            viewModelScope.launch {
                interactionDraftMutex.withLock {
                    val latest = _uiState.value
                    if (latest.latestSession?.sessionId != session.sessionId ||
                        latest.currentActivity?.activityId != task.activityId
                    ) return@withLock
                    runCatching {
                        withContext(Dispatchers.IO) {
                            progressRepository.markRetryStarted(
                                sessionId = session.sessionId,
                                activityIds = latest.activities.map { it.activityId },
                                activityId = task.activityId,
                            )
                        }
                    }.onFailure { error ->
                        _uiState.update { state ->
                            if (state.currentActivity?.activityId == task.activityId) {
                                state.copy(errorMessage = error.message ?: "ذخیرهٔ شروع دوباره انجام نشد.")
                            } else state
                        }
                    }
                }
            }
        }
    }

    fun setPaused(paused: Boolean) {
        _uiState.update {
            it.copy(
                interactionStatus = ActivityInteractionStateMachine.transition(
                    it.interactionStatus,
                    if (paused) ActivityInteractionEvent.Pause else ActivityInteractionEvent.Resume,
                ),
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

class PilotSessionViewModelFactory(
    private val contentRepository: PilotContentRepository,
    private val progressRepository: PilotProgressRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(PilotSessionViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return PilotSessionViewModel(contentRepository, progressRepository) as T
    }
}
