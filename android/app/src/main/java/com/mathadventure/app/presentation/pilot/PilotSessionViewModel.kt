package com.mathadventure.app.presentation.pilot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import com.mathadventure.app.core.learning.ActivityAnswerEvaluator
import com.mathadventure.app.core.learning.AdaptiveLearningEngine
import com.mathadventure.app.core.learning.AdaptiveSupportTip
import com.mathadventure.app.core.learning.ActivityResponse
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
import com.mathadventure.app.core.learning.SkillEvidenceRecord
import com.mathadventure.app.data.content.PilotContentRepository
import com.mathadventure.app.data.content.PilotContentPack
import com.mathadventure.app.data.content.LearningTrailBuilder
import com.mathadventure.app.data.content.LearningTrailSummary
import com.mathadventure.app.data.local.PilotSessionEntity
import com.mathadventure.app.data.progress.CountSequenceDraftState
import com.mathadventure.app.data.progress.ReviewDraftState
import com.mathadventure.app.data.progress.PilotProgressRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class PilotAppUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val activities: List<ActivityTask> = emptyList(),
    val pack: PilotContentPack? = null,
    val latestSession: PilotSessionEntity? = null,
    val skillEvidence: Map<String, SkillEvidenceRecord> = emptyMap(),
    val completedActivityIds: Set<String> = emptySet(),
    val currentTappedIds: List<String> = emptyList(),
    val currentInteractionDraftJson: String? = null,
    val currentFeedback: FeedbackPresentation? = null,
    val currentHint: String? = null,
    val currentEvaluation: EvaluationResult? = null,
    val isCurrentCorrect: Boolean = false,
    val interactionStatus: ActivityInteractionStatus = ActivityInteractionStatus.INITIAL,
    val reviewActivityId: String? = null,
    val reviewHintsUsed: Int = 0,
) {
    val isReviewMode: Boolean
        get() = reviewActivityId != null

    val currentActivity: ActivityTask?
        get() = if (reviewActivityId != null) activities.firstOrNull { it.activityId == reviewActivityId }
            else latestSession?.activeActivityIndex?.let(activities::getOrNull)

    val hasActiveSession: Boolean
        get() = latestSession?.status == PilotProgressRepository.STATUS_ACTIVE

    val currentActivityNumber: Int
        get() = if (isReviewMode) activities.indexOfFirst { it.activityId == reviewActivityId } + 1
            else (latestSession?.activeActivityIndex ?: 0) + 1

    val currentHintsUsed: Int
        get() = if (isReviewMode) reviewHintsUsed else latestSession?.hintsUsedForCurrentActivity ?: 0

    /** Learner-facing lesson map derived from local completion and attempt evidence. */
    val learningTrail: LearningTrailSummary
        get() {
            val currentPack = pack ?: return LearningTrailSummary.EMPTY
            val activeIndex = latestSession
                ?.takeIf { it.status == PilotProgressRepository.STATUS_ACTIVE }
                ?.activeActivityIndex
            return LearningTrailBuilder.build(
                lessons = currentPack.lessons,
                activities = activities,
                activeActivityIndex = activeIndex,
                completedActivityIds = completedActivityIds,
                skillEvidence = skillEvidence,
            )
        }

    /** Optional warm-up cue; absent when the evidence is sparse or the graph is only a draft. */
    val adaptiveSupportTip: AdaptiveSupportTip?
        get() {
            if (isReviewMode) return null
            val task = currentActivity ?: return null
            val graph = pack?.skillGraph ?: return null
            return AdaptiveLearningEngine.supportForActivity(task, graph, skillEvidence)
        }
}

private fun ActivityTask.interactionDraftType(): String? = when (val activityPrompt = prompt) {
    is com.mathadventure.app.core.learning.ActivityPrompt.CompareSets -> PilotProgressRepository.DRAFT_TYPE_PAIRING
    is com.mathadventure.app.core.learning.ActivityPrompt.DataGrid -> PilotProgressRepository.DRAFT_TYPE_DATA_GRID
    is com.mathadventure.app.core.learning.ActivityPrompt.CombineGroups -> PilotProgressRepository.DRAFT_TYPE_COMBINE
    is com.mathadventure.app.core.learning.ActivityPrompt.RemoveObjects -> PilotProgressRepository.DRAFT_TYPE_REMOVE
    is com.mathadventure.app.core.learning.ActivityPrompt.ShapeQuestion ->
        if (activityPrompt.questionMode == "sides" || activityPrompt.questionMode == "corners")
            PilotProgressRepository.DRAFT_TYPE_SHAPE_FEATURES else null
    is com.mathadventure.app.core.learning.ActivityPrompt.CategorySort ->
        if (activityPrompt.items.isNotEmpty()) PilotProgressRepository.DRAFT_TYPE_CATEGORY_SORT else null
    else -> null
}

private data class SessionObservation(
    val session: PilotSessionEntity?,
    val evidence: Map<String, SkillEvidenceRecord>,
    val completedActivityIds: Set<String>,
    val countSequenceDraft: CountSequenceDraftState,
    val latestAttempt: RecordedActivityAttempt?,
    val interactionDraftJson: String?,
)

@OptIn(ExperimentalCoroutinesApi::class)
class PilotSessionViewModel(
    private val contentRepository: PilotContentRepository,
    private val progressRepository: PilotProgressRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(PilotAppUiState())
    val uiState: StateFlow<PilotAppUiState> = _uiState.asStateFlow()
    private val submissionMutex = Mutex()
    private val tapMutex = Mutex()
    private val interactionDraftMutex = Mutex()
    private val hintMutex = Mutex()
    private val advanceMutex = Mutex()

    init {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) { contentRepository.loadPack() }
            }.onSuccess { pack ->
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
                progressRepository.observeLatestSession(pack.packId, pack.contentReleaseId)
                    .flatMapLatest { session ->
                        if (session == null) {
                            flowOf(SessionObservation(null, emptyMap(), emptySet(), CountSequenceDraftState(), null, null))
                        } else {
                            val evidenceFlow = progressRepository.observeSkillEvidenceForPack(pack.packId, pack.contentReleaseId)
                            val completedFlow = progressRepository.observeCompletedActivityIdsForPack(pack.packId, pack.contentReleaseId)
                            val activeTask = pack.activities.getOrNull(session.activeActivityIndex)
                            if (activeTask == null) {
                                combine(evidenceFlow, completedFlow) { evidence, completed ->
                                    SessionObservation(session, evidence, completed.toSet(), CountSequenceDraftState(), null, null)
                                }
                            } else {
                                val attemptFlow = progressRepository.observeLatestAttempt(session.sessionId, activeTask.activityId)
                                if (activeTask.prompt is com.mathadventure.app.core.learning.ActivityPrompt.CountSequence) {
                                    combine(
                                        evidenceFlow,
                                        completedFlow,
                                        progressRepository.observeCountSequenceDraft(
                                            session.sessionId,
                                            activeTask.activityId,
                                            activeTask.prompt.objectIds,
                                        ),
                                        attemptFlow,
                                    ) { evidence, completed, draft, attempt ->
                                        SessionObservation(session, evidence, completed.toSet(), draft, attempt, null)
                                    }
                                } else {
                                    val draftType = activeTask.interactionDraftType()
                                    val interactionDraftFlow = draftType?.let { type ->
                                        progressRepository.observeInteractionDraft(session.sessionId, activeTask.activityId, type)
                                    } ?: flowOf(null)
                                    combine(evidenceFlow, completedFlow, attemptFlow, interactionDraftFlow) { evidence, completed, attempt, draft ->
                                        SessionObservation(session, evidence, completed.toSet(), CountSequenceDraftState(), attempt, draft)
                                    }
                                }
                            }
                        }
                    }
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
                                val restoredFeedback = if (observedTask != null && attempt != null) {
                                    FeedbackEngine.create(observedTask, attempt)
                                } else null
                                current.copy(
                                    latestSession = session,
                                    skillEvidence = observation.evidence,
                                    completedActivityIds = observation.completedActivityIds,
                                    currentTappedIds = observation.countSequenceDraft.selectedObjectIds,
                                    currentInteractionDraftJson = observation.interactionDraftJson,
                                    currentFeedback = restoredFeedback ?: if (isSameActivity) current.currentFeedback else null,
                                    currentHint = if (isSameActivity) current.currentHint else session?.lastHintTextFa,
                                    currentEvaluation = attempt?.result
                                        ?: observation.countSequenceDraft.lastEvaluationResult
                                        ?: if (isSameActivity) current.currentEvaluation else null,
                                    isCurrentCorrect = attempt?.result == EvaluationResult.CORRECT
                                        || (attempt == null && isSameActivity && current.isCurrentCorrect),
                                    interactionStatus = when (attempt?.result) {
                                        EvaluationResult.CORRECT -> ActivityInteractionStatus.COMPLETED
                                        EvaluationResult.INCORRECT -> ActivityInteractionStatus.INCORRECT
                                        else -> if (!observation.interactionDraftJson.isNullOrBlank() || observation.countSequenceDraft.selectedObjectIds.isNotEmpty())
                                            ActivityInteractionStatus.IN_PROGRESS
                                        else if (isSameActivity) current.interactionStatus else ActivityInteractionStatus.INITIAL
                                    },
                                )
                            }
                        }
                    }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "بارگذاری فعالیت‌ها با مشکل روبه‌رو شد.",
                    )
                }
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
        val restoredFeedback = if (activeTask != null && restoredAttempt != null) {
            FeedbackEngine.create(activeTask, restoredAttempt)
        } else null
        val restoredDraft = if (activeTask?.prompt is com.mathadventure.app.core.learning.ActivityPrompt.CountSequence) {
            withContext(Dispatchers.IO) {
                progressRepository.getCountSequenceDraft(
                    session.sessionId,
                    activeTask.activityId,
                    (activeTask.prompt as com.mathadventure.app.core.learning.ActivityPrompt.CountSequence).objectIds,
                )
            }
        } else CountSequenceDraftState()
        _uiState.update { current ->
            current.copy(
                latestSession = session,
                skillEvidence = if (current.latestSession?.sessionId == session.sessionId) current.skillEvidence else emptyMap(),
                completedActivityIds = completedActivityIds,
                currentTappedIds = restoredDraft.selectedObjectIds,
                currentFeedback = restoredFeedback,
                currentHint = session.lastHintTextFa,
                currentEvaluation = restoredAttempt?.result ?: restoredDraft.lastEvaluationResult,
                isCurrentCorrect = restoredAttempt?.result == EvaluationResult.CORRECT,
                interactionStatus = when (restoredAttempt?.result) {
                    EvaluationResult.CORRECT -> ActivityInteractionStatus.COMPLETED
                    EvaluationResult.INCORRECT -> ActivityInteractionStatus.INCORRECT
                    else -> if (restoredDraft.selectedObjectIds.isNotEmpty()) ActivityInteractionStatus.IN_PROGRESS else ActivityInteractionStatus.INITIAL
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
        val previousFeedback = previousAttempt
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
                currentEvaluation = draft.lastEvaluationResult ?: previousAttempt?.result?.takeIf { result -> result == EvaluationResult.INCORRECT },
                // A stored correct answer never auto-completes a new, child-started review.
                isCurrentCorrect = false,
                interactionStatus = when (draft.lastEvaluationResult) {
                    EvaluationResult.INCORRECT -> ActivityInteractionStatus.INCORRECT
                    else -> if (draft.interactionDraftJson.isNullOrBlank() && draft.selectedObjectIds.isEmpty()) ActivityInteractionStatus.INITIAL else ActivityInteractionStatus.IN_PROGRESS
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

    fun tapCountObject(objectId: String) {
        viewModelScope.launch {
            tapMutex.withLock {
                val current = _uiState.value
                val task = current.currentActivity ?: return@withLock
                val session = current.latestSession
                val pack = current.pack
                val objectIds = (task.prompt as? com.mathadventure.app.core.learning.ActivityPrompt.CountSequence)
                    ?.objectIds ?: return@withLock
                if (current.isCurrentCorrect || objectId !in objectIds || objectId in current.currentTappedIds) return@withLock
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
                                errorMessage = error.message ?: "ذخیره وضعیت فعالیت انجام نشد.",
                            )
                        } else latest
                    }
                    return@withLock
                }

                if (nextTaps.size == objectIds.size) {
                    submitResponse(
                        ActivityResponse.OrderedIds(nextTaps),
                        sessionId = if (current.isReviewMode) null else session?.sessionId,
                        task = task,
                        hintsUsed = current.currentHintsUsed,
                    )
                }
            }
        }
    }

    suspend fun submitNumeric(value: Int) {
        submitResponse(ActivityResponse.NumericValue(value))
    }

    suspend fun submitChoice(value: String) {
        val task = _uiState.value.currentActivity
        val sortPrompt = task?.prompt as? com.mathadventure.app.core.learning.ActivityPrompt.CategorySort
        if (sortPrompt != null && sortPrompt.items.isNotEmpty()) {
            val response = DataSortingEngine.decodeResponse(value, sortPrompt.items, sortPrompt.categories)
            submitResponse(response, task = task)
        } else {
            submitResponse(ActivityResponse.ExactChoice(value), task = task)
        }
    }

    private suspend fun submitResponse(
        response: ActivityResponse,
        sessionId: String? = _uiState.value.latestSession?.sessionId,
        task: ActivityTask? = _uiState.value.currentActivity,
        hintsUsed: Int = _uiState.value.currentHintsUsed,
    ) = submissionMutex.withLock {
        val snapshot = _uiState.value
        if (snapshot.isCurrentCorrect) return@withLock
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
                _uiState.update { it.copy(errorMessage = error.message ?: "ذخیره پاسخ انجام نشد.") }
                return@withLock
            }
        }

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
                )
            }
            _uiState.update {
                it.copy(
                    latestSession = updated,
                    currentHint = nextHint,
                    interactionStatus = ActivityInteractionStateMachine.transition(it.interactionStatus, ActivityInteractionEvent.HintRequested),
                )
            }
        }
        nextHint
    }

    /** Saves a compact renderer state as a draft, not as an answer attempt or mastery signal. */
    fun saveCurrentInteractionDraft(compactState: String) {
        viewModelScope.launch {
            interactionDraftMutex.withLock {
                val current = _uiState.value
                if (current.isCurrentCorrect) return@withLock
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
                        if (latest.currentActivity?.activityId == task.activityId) {
                            latest.copy(
                                currentInteractionDraftJson = compactState.takeIf(String::isNotBlank),
                                interactionStatus = ActivityInteractionStateMachine.transition(latest.interactionStatus, ActivityInteractionEvent.ActionRecorded),
                                errorMessage = null,
                            )
                        } else latest
                    }
                }.onFailure { error ->
                    _uiState.update { latest ->
                        if (latest.currentActivity?.activityId == task.activityId) {
                            latest.copy(errorMessage = error.message ?: "ذخیره وضعیت دست‌ورزی انجام نشد.")
                        } else latest
                    }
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
                val validIds = (task.prompt as? com.mathadventure.app.core.learning.ActivityPrompt.CountSequence)
                    ?.objectIds ?: return@withLock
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
                if (task.prompt !is com.mathadventure.app.core.learning.ActivityPrompt.CountSequence) return@withLock
                _uiState.update {
                    it.copy(
                        currentTappedIds = emptyList(),
                        currentFeedback = null,
                        currentEvaluation = null,
                        interactionStatus = ActivityInteractionStateMachine.transition(it.interactionStatus, ActivityInteractionEvent.Reset),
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
                            progressRepository.clearActivityDraft(session.sessionId, task.activityId)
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
        _uiState.update {
            it.copy(
                currentFeedback = null,
                currentEvaluation = null,
                interactionStatus = ActivityInteractionStateMachine.transition(it.interactionStatus, ActivityInteractionEvent.Retry),
            )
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
