package com.mathadventure.app.data.progress

import android.content.Context
import androidx.room.Room
import androidx.lifecycle.ViewModelStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mathadventure.app.core.learning.ActivityPrompt
import com.mathadventure.app.core.learning.ActivityAnswerEvaluator
import com.mathadventure.app.core.learning.ActivityInteractionStatus
import com.mathadventure.app.core.learning.ActivityResponse
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.core.learning.NumberTraceTemplates
import com.mathadventure.app.core.learning.NumberTraceStroke
import com.mathadventure.app.core.learning.NumberTraceDraftCodec
import com.mathadventure.app.core.learning.EvaluationResult
import com.mathadventure.app.core.learning.FeedbackKind
import com.mathadventure.app.core.learning.ExpectedAnswer
import com.mathadventure.app.data.content.PilotContentRepository
import com.mathadventure.app.data.local.MathAdventureDatabase
import com.mathadventure.app.presentation.pilot.PilotSessionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PilotProgressPersistenceTest {
    private lateinit var context: Context
    private var database: MathAdventureDatabase? = null
    @Test
    fun draftPackFromStoryThroughRetryAndReopenKeepsEvidenceScoped() = runBlocking {
        val pack = PilotContentRepository(context).loadPack()
        val ids = pack.activities.map { it.activityId }
        val first = pack.activities.first()
        val objects = (first.prompt as ActivityPrompt.CountSequence).objectIds
        val second = pack.activities[1]
        val options = (second.prompt as ActivityPrompt.CountTotal).answerOptions
        val accepted = (second.expectedAnswer as ExpectedAnswer.NumericValue).acceptedValues
        assertEquals("hands_on", first.stageId)
        assertEquals("visual_representation", second.stageId)
        val db = openDatabase()
        database = db
        val repo = PilotProgressRepository(db)
        val id = repo.startOrResume(pack.packId, pack.contentReleaseId, pack.schemaVersion, ids).sessionId
        repo.recordLessonStageMilestone(id, first.lessonId, "story_context", "acknowledged")
        for (selection in listOf(objects.take(2), objects.take(1), emptyList())) {
            repo.saveCountSequenceDraft(id, ids, first.activityId, selection, objects)
            assertEquals(selection, repo.getCountSequenceDraft(id, first.activityId, objects).selectedObjectIds)
        }
        assertEquals(0, repo.getAttemptCount(id))
        val taps = ActivityResponse.OrderedIds(objects.reversed())
        val correct = ActivityAnswerEvaluator.evaluate(first.expectedAnswer, taps)
        assertEquals(EvaluationResult.CORRECT, correct)
        repeat(2) { repo.recordAttempt(id, first, ids, taps, correct, 0) }
        assertEquals(1, repo.advance(id, ids).activeActivityIndex)
        assertEquals(0, repo.setHintsUsed(id, 1, "stale", expectedIndex = 0).hintsUsedForCurrentActivity)
        val wrong = ActivityResponse.NumericValue(options.first { it !in accepted })
        val result = ActivityAnswerEvaluator.evaluate(second.expectedAnswer, wrong)
        assertEquals(EvaluationResult.INCORRECT, result)
        repo.recordAttempt(id, second, ids, wrong, result, 0)
        repo.setHintsUsed(id, 1, second.hintsFa.first())
        db.close()

        val reopened = openDatabase()
        database = reopened
        val restored = PilotProgressRepository(reopened)
        val session = restored.startOrResume(pack.packId, pack.contentReleaseId, pack.schemaVersion, ids)
        assertEquals(id, session.sessionId)
        assertEquals(second.activityId, ids[session.activeActivityIndex])
        assertEquals(wrong, restored.getLatestAttempt(id, second.activityId)?.response)
        assertEquals(1, session.hintsUsedForCurrentActivity)
        restored.markRetryStarted(id, ids, second.activityId)
        val retry = ActivityResponse.NumericValue(accepted.first())
        val finalResult = ActivityAnswerEvaluator.evaluate(second.expectedAnswer, retry)
        restored.recordAttempt(id, second, ids, retry, finalResult, 1)
        assertEquals(3, restored.getAttemptCount(id))
        assertEquals(setOf(first.activityId, second.activityId), restored.getCompletedActivityIds(id))
        val evidence = restored.observeSkillEvidence(id).first().getValue(second.skillIds.first())
        assertTrue(second.activityId in evidence.activitiesSeen)
        assertTrue(evidence.attemptCount > evidence.correctAttemptCount)
        assertEquals(2, restored.advance(id, ids).activeActivityIndex)
    }


    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase(TEST_DATABASE_NAME)
    }

    @After
    fun tearDown() {
        database?.close()
        context.deleteDatabase(TEST_DATABASE_NAME)
    }

    @Test
    fun pilotContentInitializationCanRecoverAfterTransientLoadFailure() = runBlocking {
        val db = openDatabase()
        database = db
        val contentRepository = PilotContentRepository(context)
        var loadAttempts = 0
        val viewModel = PilotSessionViewModel(
            contentRepository = contentRepository,
            progressRepository = PilotProgressRepository(db),
            contentPackLoader = {
                loadAttempts += 1
                if (loadAttempts == 1) {
                    throw IllegalStateException("temporary content read failure")
                }
                withContext(Dispatchers.IO) { contentRepository.loadPack() }
            },
        )
        val store = ViewModelStore()
        store.put("pilot-session-retry-test", viewModel)

        try {
            val failedState = withTimeout(10_000) {
                viewModel.uiState.first { !it.isLoading }
            }
            assertEquals("temporary content read failure", failedState.errorMessage)
            assertEquals(null, failedState.pack)

            viewModel.retryInitialLoad()

            val recoveredState = withTimeout(20_000) {
                viewModel.uiState.first { !it.isLoading && it.pack != null }
            }
            assertEquals(null, recoveredState.errorMessage)
            assertTrue(recoveredState.activities.isNotEmpty())
            assertEquals(2, loadAttempts)
        } finally {
            store.clear()
        }
    }

    @Test
    fun completedActivityIsSkippedAfterDatabaseReopen() = runBlocking {
        val firstDb = openDatabase()
        database = firstDb
        val firstRepository = PilotProgressRepository(firstDb)
        val activityIds = listOf("activity-1", "activity-2")
        val initial = firstRepository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        firstRepository.recordAttempt(initial.sessionId, sampleTask("activity-1"), activityIds, ActivityResponse.NumericValue(1), EvaluationResult.CORRECT, 0)
        firstRepository.recordAttempt(initial.sessionId, sampleTask("activity-1"), activityIds, ActivityResponse.NumericValue(1), EvaluationResult.CORRECT, 0)
        firstDb.close()

        val secondDb = openDatabase()
        database = secondDb
        val resumed = PilotProgressRepository(secondDb).startOrResume("pilot-test", "release-001", "1.0", activityIds)
        assertEquals(initial.sessionId, resumed.sessionId)
        assertEquals(1, resumed.activeActivityIndex)
        assertEquals(1, resumed.correctCount)
        assertEquals(1, secondDb.pilotSessionDao().countAttempts(resumed.sessionId))
    }

    @Test
    fun completedActivityRewardSourceIsUniqueAcrossSessionsWithinOneRelease() = runBlocking {
        val db = openDatabase()
        database = db
        val repository = PilotProgressRepository(db)
        val activityIds = listOf("activity-1")
        val firstSession = repository.startNewSession(
            packId = "pilot-test",
            contentReleaseId = "reward-release",
            contentSchemaVersion = "1.0",
        )
        repository.recordAttempt(
            firstSession.sessionId,
            sampleTask("activity-1"),
            activityIds,
            ActivityResponse.NumericValue(1),
            EvaluationResult.CORRECT,
            hintsUsed = 2,
        )

        val secondSession = repository.startNewSession(
            packId = "pilot-test",
            contentReleaseId = "reward-release",
            contentSchemaVersion = "1.0",
        )
        repository.recordAttempt(
            secondSession.sessionId,
            sampleTask("activity-1"),
            activityIds,
            ActivityResponse.NumericValue(1),
            EvaluationResult.CORRECT,
            hintsUsed = 0,
        )

        assertEquals(
            listOf("activity-1"),
            db.pilotSessionDao().getCompletedActivityIdsForPack("pilot-test", "reward-release"),
        )
        assertTrue(
            db.pilotSessionDao().getCompletedActivityIdsForPack("pilot-test", "next-release").isEmpty(),
        )
    }

    @Test
    fun lessonStoryAndEvidenceMilestonesSurviveDatabaseReopenWithoutCreatingAttempts() = runBlocking {
        val firstDb = openDatabase()
        database = firstDb
        val firstRepository = PilotProgressRepository(firstDb)
        val session = firstRepository.startOrResume(
            "pilot-test", "release-stage-milestones", "1.0", listOf("activity-1", "activity-2"),
        )
        firstRepository.recordLessonStageMilestone(session.sessionId, "lesson-1", "story_context", "acknowledged")
        firstDb.close()

        val secondDb = openDatabase()
        database = secondDb
        val repository = PilotProgressRepository(secondDb)
        assertEquals("acknowledged", repository.getLessonStageMilestone(session.sessionId, "lesson-1", "story_context"))
        repository.recordLessonStageMilestone(session.sessionId, "lesson-1", "learning_evidence", "reviewed")
        assertEquals("reviewed", repository.getLessonStageMilestone(session.sessionId, "lesson-1", "learning_evidence"))
        assertEquals(0, repository.getAttemptCount(session.sessionId))
        assertTrue(runCatching { repository.recordLessonStageMilestone(session.sessionId, "lesson-1", "hands_on", "reviewed") }.isFailure)
        assertTrue(runCatching { repository.recordLessonStageMilestone(session.sessionId, "lesson-1", "story_context", "reviewed") }.isFailure)
        assertTrue(repository.getCompletedActivityIds(session.sessionId).isEmpty())
        assertEquals("acknowledged", repository.getLessonStageMilestone(session.sessionId, "lesson-1", "story_context"))
    }

    @Test
    fun numberTraceDraftAndAttemptSurviveDatabaseReopen() = runBlocking {
        val activityIds = listOf("number-trace-1", "next-activity")
        val task = sampleNumberTraceTask("number-trace-1", 1)
        val strokes = listOf(NumberTraceStroke(NumberTraceTemplates.pointsFor(1)))
        val encodedDraft = NumberTraceDraftCodec.encode(strokes)

        val firstDb = openDatabase()
        database = firstDb
        val firstRepository = PilotProgressRepository(firstDb)
        val session = firstRepository.startOrResume("pilot-test", "release-number-trace", "1.0", activityIds)
        firstRepository.saveInteractionDraft(
            sessionId = session.sessionId,
            activityIds = activityIds,
            activityId = task.activityId,
            draftType = PilotProgressRepository.DRAFT_TYPE_NUMBER_TRACE,
            compactState = encodedDraft,
        )
        assertEquals(
            encodedDraft,
            firstRepository.observeInteractionDraft(
                session.sessionId,
                task.activityId,
                PilotProgressRepository.DRAFT_TYPE_NUMBER_TRACE,
            ).first(),
        )
        assertEquals(0, firstRepository.getAttemptCount(session.sessionId))
        firstDb.close()

        val secondDb = openDatabase()
        database = secondDb
        val secondRepository = PilotProgressRepository(secondDb)
        assertEquals(
            encodedDraft,
            secondRepository.observeInteractionDraft(
                session.sessionId,
                task.activityId,
                PilotProgressRepository.DRAFT_TYPE_NUMBER_TRACE,
            ).first(),
        )
        assertEquals(0, secondRepository.getAttemptCount(session.sessionId))

        secondRepository.recordAttempt(
            session.sessionId,
            task,
            activityIds,
            ActivityResponse.NumberTrace(strokes),
            EvaluationResult.CORRECT,
            0,
        )
        assertEquals(
            null,
            secondRepository.observeInteractionDraft(
                session.sessionId,
                task.activityId,
                PilotProgressRepository.DRAFT_TYPE_NUMBER_TRACE,
            ).first(),
        )
        secondDb.close()

        val thirdDb = openDatabase()
        database = thirdDb
        val reopenedRepository = PilotProgressRepository(thirdDb)
        val restoredAttempt = reopenedRepository.getLatestAttempt(session.sessionId, task.activityId)
        assertNotNull(restoredAttempt)
        assertEquals(ActivityResponse.NumberTrace(strokes), restoredAttempt?.response)
        assertEquals(EvaluationResult.CORRECT, restoredAttempt?.result)
        assertTrue(reopenedRepository.getCompletedActivityIds(session.sessionId).contains(task.activityId))
    }

    @Test
    fun incorrectAnswerIsRecordedButDoesNotCompleteActivity() = runBlocking {
        val db = openDatabase(); database = db
        val repository = PilotProgressRepository(db)
        val activityIds = listOf("activity-1", "activity-2")
        val session = repository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        repository.recordAttempt(session.sessionId, sampleTask("activity-1"), activityIds, ActivityResponse.NumericValue(2), EvaluationResult.INCORRECT, 1)
        val latest = repository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        assertEquals(0, latest.activeActivityIndex)
        assertEquals(0, latest.correctCount)
        assertEquals(1, latest.hintsUsedForCurrentActivity)
        assertEquals(1, repository.getAttemptCount(session.sessionId))
        repository.markRetryStarted(session.sessionId, activityIds, "activity-1")
        repository.recordAttempt(session.sessionId, sampleTask("activity-1"), activityIds, ActivityResponse.NumericValue(1), EvaluationResult.CORRECT, 1)
        assertEquals(2, repository.getAttemptCount(session.sessionId))
        assertTrue(runCatching { repository.startOrResume("pilot-test", "release-001", "2.0", activityIds) }.isFailure)

    }

    @Test
    fun aDifferentContentReleaseDoesNotResumeAnOlderSession() = runBlocking {
        val db = openDatabase(); database = db
        val repository = PilotProgressRepository(db)
        val activityIds = listOf("activity-1", "activity-2")
        val oldRelease = repository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        val newRelease = repository.startOrResume("pilot-test", "release-002", "1.0", activityIds)
        assertEquals(0, newRelease.activeActivityIndex)
        assertEquals(0, newRelease.correctCount)
        assertFalse(oldRelease.sessionId == newRelease.sessionId)
    }

    @Test
    fun staleActivityCannotBeRecordedAfterAdvancing() = runBlocking {
        val db = openDatabase(); database = db
        val repository = PilotProgressRepository(db)
        val activityIds = listOf("activity-1", "activity-2")
        val session = repository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        repository.recordAttempt(session.sessionId, sampleTask("activity-1"), activityIds, ActivityResponse.NumericValue(1), EvaluationResult.CORRECT, 0)
        repository.advance(session.sessionId, activityIds)
        val staleWrite = runCatching {
            repository.recordAttempt(session.sessionId, sampleTask("activity-1"), activityIds, ActivityResponse.NumericValue(1), EvaluationResult.CORRECT, 0)
        }
        assertTrue(staleWrite.isFailure)
        repository.recordAttempt(session.sessionId, sampleTask("activity-2"), activityIds, ActivityResponse.NumericValue(1), EvaluationResult.CORRECT, 0)
        assertEquals(2, repository.getAttemptCount(session.sessionId))
    }

    @Test
    fun hintCountCannotMoveBackwards() = runBlocking {
        val db = openDatabase(); database = db
        val repository = PilotProgressRepository(db)
        val session = repository.startOrResume("pilot-test", "release-001", "1.0", listOf("activity-1"))
        repository.setHintsUsed(session.sessionId, 1, "راهنمای اول")
        assertTrue(runCatching { repository.setHintsUsed(session.sessionId, 0, "راهنمای قدیمی") }.isFailure)
        val latest = repository.startOrResume("pilot-test", "release-001", "1.0", listOf("activity-1"))
        assertEquals(1, latest.hintsUsedForCurrentActivity)
        assertEquals("راهنمای اول", latest.lastHintTextFa)
    }

    @Test
    fun versionOneDatabaseMigratesAndPreservesLearningEvidence() = runBlocking {
        createLegacyVersionOneDatabase()
        val migrated = openDatabase(); database = migrated
        assertNotNull(migrated.pilotSessionDao().getSession("legacy-session"))
        assertEquals(1, migrated.pilotSessionDao().countAttempts("legacy-session"))
        assertEquals(5, migrated.openHelper.readableDatabase.version)
        assertFalse(tableExists(migrated, "outbox_events"))
        assertTrue(tableExists(migrated, "activity_drafts"))
        assertTrue(tableExists(migrated, "review_attempts"))
        assertTrue(tableExists(migrated, "review_drafts"))
    }

    @Test
    fun versionTwoDatabaseDropsDeferredOutboxButPreservesAttempts() = runBlocking {
        createLegacyVersionTwoDatabase()
        val migrated = openDatabase(); database = migrated
        assertNotNull(migrated.pilotSessionDao().getSession("legacy-session"))
        assertEquals(1, migrated.pilotSessionDao().countAttempts("legacy-session"))
        assertEquals(5, migrated.openHelper.readableDatabase.version)
        assertFalse(tableExists(migrated, "outbox_events"))
        assertTrue(tableExists(migrated, "activity_drafts"))
        assertTrue(tableExists(migrated, "review_attempts"))
        assertTrue(tableExists(migrated, "review_drafts"))
    }


    @Test
    fun interactiveDraftIsRestoredAfterDatabaseReopenWithoutCreatingAttempt() = runBlocking {
        val firstDb = openDatabase()
        database = firstDb
        val firstRepository = PilotProgressRepository(firstDb)
        val activityIds = listOf("pairing-activity", "next-activity")
        val session = firstRepository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        val draft = "-1#0:2;1:0"
        firstRepository.saveInteractionDraft(
            sessionId = session.sessionId,
            activityIds = activityIds,
            activityId = "pairing-activity",
            draftType = PilotProgressRepository.DRAFT_TYPE_PAIRING,
            compactState = draft,
        )
        assertEquals(draft, firstRepository.observeInteractionDraft(
            session.sessionId, "pairing-activity", PilotProgressRepository.DRAFT_TYPE_PAIRING,
        ).first())
        assertEquals(0, firstRepository.getAttemptCount(session.sessionId))
        firstDb.close()

        val secondDb = openDatabase()
        database = secondDb
        val resumedRepository = PilotProgressRepository(secondDb)
        assertEquals(draft, resumedRepository.observeInteractionDraft(
            session.sessionId, "pairing-activity", PilotProgressRepository.DRAFT_TYPE_PAIRING,
        ).first())
        assertEquals(null, resumedRepository.observeInteractionDraft(
            session.sessionId, "pairing-activity", PilotProgressRepository.DRAFT_TYPE_DATA_GRID,
        ).first())
        assertEquals(0, resumedRepository.getAttemptCount(session.sessionId))
        assertTrue(runCatching {
            resumedRepository.saveInteractionDraft(
                sessionId = session.sessionId,
                activityIds = activityIds,
                activityId = "next-activity",
                draftType = PilotProgressRepository.DRAFT_TYPE_PAIRING,
                compactState = "bad",
            )
        }.isFailure)
    }

    @Test
    fun categorySortingDraftWithUndoHistoryIsRestoredAfterDatabaseReopen() = runBlocking {
        val firstDb = openDatabase(); database = firstDb
        val firstRepository = PilotProgressRepository(firstDb)
        val activityIds = listOf("category-sort-activity", "next-activity")
        val session = firstRepository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        val draft = "v2|s=|a=leaf_1:leaves,bird_1:animals|h=leaf_1:leaves~;|e=assign:leaf_1:leaves,assign:bird_1:animals"
        firstRepository.saveInteractionDraft(
            sessionId = session.sessionId,
            activityIds = activityIds,
            activityId = "category-sort-activity",
            draftType = PilotProgressRepository.DRAFT_TYPE_CATEGORY_SORT,
            compactState = draft,
        )
        assertEquals(0, firstRepository.getAttemptCount(session.sessionId))
        firstDb.close()

        val secondDb = openDatabase(); database = secondDb
        val restored = PilotProgressRepository(secondDb).observeInteractionDraft(
            session.sessionId,
            "category-sort-activity",
            PilotProgressRepository.DRAFT_TYPE_CATEGORY_SORT,
        ).first()
        assertEquals(draft, restored)
        assertEquals(0, PilotProgressRepository(secondDb).getAttemptCount(session.sessionId))
    }

    @Test
    fun interactionDraftRejectsUnknownTypesAndOversizedState() = runBlocking {
        val db = openDatabase(); database = db
        val repository = PilotProgressRepository(db)
        val activityIds = listOf("activity-1")
        val session = repository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        assertTrue(runCatching {
            repository.saveInteractionDraft(session.sessionId, activityIds, "activity-1", "unknown", "x")
        }.isFailure)
        assertTrue(runCatching {
            repository.saveInteractionDraft(
                session.sessionId, activityIds, "activity-1",
                PilotProgressRepository.DRAFT_TYPE_DATA_GRID, "x".repeat(4097),
            )
        }.isFailure)
        assertEquals(0, repository.getAttemptCount(session.sessionId))
    }

    @Test
    fun countSequenceDraftIsRestoredAfterDatabaseReopenWithoutCreatingAttempt() = runBlocking {
        val firstDb = openDatabase()
        database = firstDb
        val firstRepository = PilotProgressRepository(firstDb)
        val activityIds = listOf("count-sequence-1", "next-activity")
        val session = firstRepository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        val validIds = listOf("object-1", "object-2", "object-3", "object-4")
        firstRepository.saveCountSequenceDraft(
            sessionId = session.sessionId,
            activityIds = activityIds,
            activityId = "count-sequence-1",
            selectedObjectIds = listOf("object-3", "object-1"),
            validObjectIds = validIds,
        )
        assertEquals(listOf("object-3", "object-1"), firstRepository.getCountSequenceDraft(session.sessionId, "count-sequence-1", validIds).selectedObjectIds)
        assertEquals(0, firstRepository.getAttemptCount(session.sessionId))
        firstDb.close()

        val secondDb = openDatabase()
        database = secondDb
        val secondRepository = PilotProgressRepository(secondDb)
        val restored = secondRepository.observeCountSequenceDraft(session.sessionId, "count-sequence-1", validIds).first()
        assertEquals(listOf("object-3", "object-1"), restored.selectedObjectIds)
        assertEquals(null, restored.lastEvaluationResult)
        assertEquals(0, secondRepository.getAttemptCount(session.sessionId))
    }

    @Test
    fun sortLengthsDraftAndIncorrectAttemptRestoreAfterDatabaseReopen() = runBlocking {
        val firstDb = openDatabase()
        database = firstDb
        val firstRepository = PilotProgressRepository(firstDb)
        val activityIds = listOf("sort-lengths-1", "next-activity")
        val session = firstRepository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        val task = sampleSortLengthsTask("sort-lengths-1")
        val validIds = listOf("long", "short", "middle")
        val wrongOrder = listOf("long", "middle", "short")

        firstRepository.saveCountSequenceDraft(
            sessionId = session.sessionId,
            activityIds = activityIds,
            activityId = task.activityId,
            selectedObjectIds = wrongOrder,
            validObjectIds = validIds,
        )
        firstRepository.recordAttempt(
            session.sessionId,
            task,
            activityIds,
            ActivityResponse.OrderedIds(wrongOrder),
            EvaluationResult.INCORRECT,
            0,
        )
        firstDb.close()

        val secondDb = openDatabase()
        database = secondDb
        val secondRepository = PilotProgressRepository(secondDb)
        val restored = secondRepository.observeCountSequenceDraft(
            session.sessionId,
            task.activityId,
            validIds,
        ).first()
        assertEquals(wrongOrder, restored.selectedObjectIds)
        assertEquals(EvaluationResult.INCORRECT, restored.lastEvaluationResult)
        assertEquals(1, secondRepository.getAttemptCount(session.sessionId))
    }

    @Test
    fun incorrectCountSequenceAttemptKeepsDraftForReviewUntilReset() = runBlocking {
        val db = openDatabase(); database = db
        val repository = PilotProgressRepository(db)
        val activityIds = listOf("count-sequence-1", "next-activity")
        val session = repository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        val task = sampleCountSequenceTask("count-sequence-1", listOf("object-1", "object-2", "object-3"))
        val validIds = (task.prompt as ActivityPrompt.CountSequence).objectIds
        val wrongOrder = listOf("object-2", "object-1", "object-3")
        repository.saveCountSequenceDraft(session.sessionId, activityIds, task.activityId, wrongOrder, validIds)
        repository.recordAttempt(
            session.sessionId, task, activityIds, ActivityResponse.OrderedIds(wrongOrder), EvaluationResult.INCORRECT, 0,
        )
        db.close()

        val reopened = openDatabase(); database = reopened
        val resumedRepository = PilotProgressRepository(reopened)
        val persistedWrongAnswer = resumedRepository.observeCountSequenceDraft(session.sessionId, task.activityId, validIds).first()
        assertEquals(wrongOrder, persistedWrongAnswer.selectedObjectIds)
        assertEquals(EvaluationResult.INCORRECT, persistedWrongAnswer.lastEvaluationResult)
        resumedRepository.clearActivityDraft(session.sessionId, task.activityId)
        assertTrue(resumedRepository.observeCountSequenceDraft(session.sessionId, task.activityId, validIds).first().selectedObjectIds.isEmpty())
    }

    @Test
    fun viewModelRestoresIncorrectCountSequenceFeedbackAfterDatabaseReopen() = runBlocking {
        val firstDb = openDatabase()
        database = firstDb
        val repository = PilotProgressRepository(firstDb)
        val contentRepository = PilotContentRepository(context)
        val pack = contentRepository.loadPack()
        val task = pack.activities.first { it.prompt is ActivityPrompt.CountSequence }
        val prompt = task.prompt as ActivityPrompt.CountSequence
        val activityIds = pack.activities.map { it.activityId }
        val session = repository.startOrResume(pack.packId, pack.contentReleaseId, pack.schemaVersion, activityIds)
        val wrongOrder = prompt.objectIds.reversed()
        assertFalse("Test fixture must produce a non-empty wrong-order response", wrongOrder == prompt.objectIds)
        repository.recordAttempt(
            session.sessionId,
            task,
            activityIds,
            ActivityResponse.OrderedIds(wrongOrder),
            EvaluationResult.INCORRECT,
            0,
        )
        firstDb.close()

        val reopened = openDatabase()
        database = reopened
        val resumedRepository = PilotProgressRepository(reopened)
        val resumedViewModel = PilotSessionViewModel(contentRepository, resumedRepository)
        val resumedStore = ViewModelStore().apply { put("pilot-resume-after-reopen", resumedViewModel) }
        var retryTimestamp = 0L
        try {
            withTimeout(10_000) { resumedViewModel.uiState.first { !it.isLoading } }
            resumedViewModel.startOrResume()
            val restored = resumedViewModel.uiState.value
            assertEquals(wrongOrder, restored.currentTappedIds)
            assertEquals(EvaluationResult.INCORRECT, restored.currentEvaluation)
            assertEquals(FeedbackKind.COUNT_SEQUENCE_REVIEW, restored.currentFeedback?.kind)
            assertEquals(task.incorrectFeedbackFa, restored.currentFeedback?.messageFa)
            assertTrue(restored.currentFeedback?.retryAllowed == true)
            assertFalse(restored.isCurrentCorrect)

            val previousAttempt = requireNotNull(resumedRepository.getLatestAttempt(session.sessionId, task.activityId))
            resumedViewModel.clearCurrentFeedback()
            val retryStarted = withTimeout(10_000) {
                resumedViewModel.uiState.first {
                    (it.latestSession?.updatedAtEpochMillis ?: 0L) > previousAttempt.submittedAtEpochMillis &&
                        it.interactionStatus == ActivityInteractionStatus.RETRY_AVAILABLE &&
                        it.currentFeedback == null && it.currentEvaluation == null
                }
            }
            retryTimestamp = requireNotNull(retryStarted.latestSession).updatedAtEpochMillis

            resumedViewModel.resetCountSequence()
            val resetState = withTimeout(10_000) {
                resumedViewModel.uiState.first {
                    (it.latestSession?.updatedAtEpochMillis ?: 0L) > retryTimestamp &&
                        it.currentTappedIds.isEmpty() &&
                        it.interactionStatus == ActivityInteractionStatus.RETRY_AVAILABLE &&
                        it.currentFeedback == null && it.currentEvaluation == null
                }
            }
            retryTimestamp = requireNotNull(resetState.latestSession).updatedAtEpochMillis
        } finally {
            resumedStore.clear()
            reopened.close()
        }

        val afterResetDb = openDatabase()
        database = afterResetDb
        val afterResetViewModel = PilotSessionViewModel(contentRepository, PilotProgressRepository(afterResetDb))
        val afterResetStore = ViewModelStore().apply { put("pilot-resume-after-retry-reset", afterResetViewModel) }
        var partialRetryTimestamp = 0L
        var firstRetryObject = ""
        try {
            withTimeout(10_000) { afterResetViewModel.uiState.first { !it.isLoading } }
            afterResetViewModel.startOrResume()
            val afterReset = afterResetViewModel.uiState.value
            assertTrue(afterReset.currentTappedIds.isEmpty())
            assertEquals(null, afterReset.currentFeedback)
            assertEquals(null, afterReset.currentEvaluation)
            assertEquals(ActivityInteractionStatus.RETRY_AVAILABLE, afterReset.interactionStatus)

            firstRetryObject = prompt.objectIds.first()
            afterResetViewModel.tapCountObject(firstRetryObject)
            val retried = withTimeout(10_000) {
                afterResetViewModel.uiState.first {
                    (it.latestSession?.updatedAtEpochMillis ?: 0L) > retryTimestamp &&
                        it.currentTappedIds == listOf(firstRetryObject) &&
                        it.interactionStatus == ActivityInteractionStatus.IN_PROGRESS
                }
            }
            assertEquals(null, retried.currentFeedback)
            assertEquals(null, retried.currentEvaluation)
            partialRetryTimestamp = requireNotNull(retried.latestSession).updatedAtEpochMillis
        } finally {
            afterResetStore.clear()
            afterResetDb.close()
        }

        val partialRetryDb = openDatabase(); database = partialRetryDb
        val partialRetryViewModel = PilotSessionViewModel(contentRepository, PilotProgressRepository(partialRetryDb))
        val partialRetryStore = ViewModelStore().apply { put("pilot-resume-after-partial-retry", partialRetryViewModel) }
        try {
            withTimeout(10_000) { partialRetryViewModel.uiState.first { !it.isLoading } }
            partialRetryViewModel.startOrResume()
            val partialRetry = partialRetryViewModel.uiState.value
            assertEquals(listOf(firstRetryObject), partialRetry.currentTappedIds)
            assertEquals(null, partialRetry.currentFeedback)
            assertEquals(null, partialRetry.currentEvaluation)
            assertEquals(ActivityInteractionStatus.IN_PROGRESS, partialRetry.interactionStatus)
            assertTrue(requireNotNull(partialRetry.latestSession).updatedAtEpochMillis >= partialRetryTimestamp)
        } finally {
            partialRetryStore.clear()
        }
    }


    @Test
    fun staleInteractionDraftOwnerCannotWriteIntoTheCurrentReviewActivity() = runBlocking {
        val db = openDatabase()
        database = db
        val repository = PilotProgressRepository(db)
        val contentRepository = PilotContentRepository(context)
        val pack = contentRepository.loadPack()
        val task = pack.activities.first { it.prompt is ActivityPrompt.CompareSets }
        val viewModel = PilotSessionViewModel(contentRepository, repository)
        val store = ViewModelStore().apply { put("pilot-stale-interaction-draft-owner", viewModel) }

        try {
            withTimeout(10_000) { viewModel.uiState.first { !it.isLoading && it.pack != null } }
            viewModel.startReview(task.activityId)
            val currentTarget = requireNotNull(viewModel.uiState.value.interactionDraftTarget)
            assertEquals(task.activityId, currentTarget.activityId)
            assertTrue(currentTarget.isReviewMode)

            val staleTarget = currentTarget.copy(activityId = "previous-activity")
            viewModel.persistCurrentInteractionDraft(staleTarget, "stale-draft")
            assertEquals(
                null,
                repository.getReviewDraft(pack.packId, pack.contentReleaseId, task).interactionDraftJson,
            )

            viewModel.persistCurrentInteractionDraft(currentTarget, "current-draft")
            assertEquals(
                "current-draft",
                repository.getReviewDraft(pack.packId, pack.contentReleaseId, task).interactionDraftJson,
            )

            viewModel.persistCurrentInteractionDraft(staleTarget, "late-stale-draft")
            assertEquals(
                "current-draft",
                repository.getReviewDraft(pack.packId, pack.contentReleaseId, task).interactionDraftJson,
            )
            assertEquals(0, repository.getReviewAttemptCount(pack.packId, pack.contentReleaseId, task.activityId))
        } finally {
            store.clear()
        }
    }

    @Test
    fun latestAttemptAndTypeAwareFeedbackRestoreForNonCountSequenceActivity() = runBlocking {
        val firstDb = openDatabase(); database = firstDb
        val firstRepository = PilotProgressRepository(firstDb)
        val activityIds = listOf("activity-1", "activity-2")
        val task = sampleTask("activity-1")
        val session = firstRepository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        firstRepository.recordAttempt(
            session.sessionId, task, activityIds, ActivityResponse.NumericValue(2), EvaluationResult.INCORRECT, 1,
        )
        firstDb.close()

        val reopened = openDatabase(); database = reopened
        val resumedRepository = PilotProgressRepository(reopened)
        val restoredAttempt = resumedRepository.getLatestAttempt(session.sessionId, task.activityId)
        assertNotNull(restoredAttempt)
        assertEquals(ActivityResponse.NumericValue(2), restoredAttempt?.response)
        assertEquals(EvaluationResult.INCORRECT, restoredAttempt?.result)
        val feedback = com.mathadventure.app.core.learning.FeedbackEngine.create(task, restoredAttempt!!)
        assertEquals(FeedbackKind.COUNT_TOTAL_REVIEW, feedback.kind)
        assertEquals(task.incorrectFeedbackFa, feedback.messageFa)
        assertTrue(feedback.retryAllowed)
        assertTrue(feedback.strategyFa!!.contains("آخرین عدد"))
    }

    @Test
    fun viewModelRestoresFeedbackForCountTotalAfterDatabaseReopen() = runBlocking {
        val firstDb = openDatabase(); database = firstDb
        val repository = PilotProgressRepository(firstDb)
        val contentRepository = PilotContentRepository(context)
        val pack = contentRepository.loadPack()
        val task = pack.activities.first { it.prompt is ActivityPrompt.CountTotal }
        val prompt = task.prompt as ActivityPrompt.CountTotal
        val expected = task.expectedAnswer as ExpectedAnswer.NumericValue
        val wrongOption = prompt.answerOptions.first { it !in expected.acceptedValues }
        val activityIds = pack.activities.map { it.activityId }
        val taskIndex = activityIds.indexOf(task.activityId)
        assertTrue("CountTotal task must belong to the active content pack", taskIndex >= 0)
        val session = repository.startNewSession(
            packId = pack.packId,
            contentReleaseId = pack.contentReleaseId,
            contentSchemaVersion = pack.schemaVersion,
            startActivityIndex = taskIndex,
        )
        repository.recordAttempt(
            session.sessionId, task, activityIds, ActivityResponse.NumericValue(wrongOption), EvaluationResult.INCORRECT, 0,
        )
        firstDb.close()

        val reopened = openDatabase(); database = reopened
        val resumedRepository = PilotProgressRepository(reopened)
        val resumedViewModel = PilotSessionViewModel(contentRepository, resumedRepository)
        val resumedStore = ViewModelStore().apply { put("pilot-count-total-feedback-resume", resumedViewModel) }
        var retryTimestamp = 0L
        try {
            withTimeout(10_000) { resumedViewModel.uiState.first { !it.isLoading } }
            resumedViewModel.startOrResume()
            val restored = resumedViewModel.uiState.value
            assertEquals(task.activityId, restored.currentActivity?.activityId)
            assertEquals(FeedbackKind.COUNT_TOTAL_REVIEW, restored.currentFeedback?.kind)
            assertEquals(task.incorrectFeedbackFa, restored.currentFeedback?.messageFa)
            assertTrue(restored.currentFeedback?.strategyFa?.contains("آخرین عدد") == true)
            assertTrue(restored.currentFeedback?.retryAllowed == true)

            val previousAttempt = requireNotNull(resumedRepository.getLatestAttempt(session.sessionId, task.activityId))
            resumedViewModel.clearCurrentFeedback()
            val retryStarted = withTimeout(10_000) {
                resumedViewModel.uiState.first {
                    (it.latestSession?.updatedAtEpochMillis ?: 0L) > previousAttempt.submittedAtEpochMillis &&
                        it.interactionStatus == ActivityInteractionStatus.RETRY_AVAILABLE &&
                        it.currentFeedback == null && it.currentEvaluation == null
                }
            }
            retryTimestamp = requireNotNull(retryStarted.latestSession).updatedAtEpochMillis
        } finally {
            resumedStore.clear()
            reopened.close()
        }

        val retryDb = openDatabase(); database = retryDb
        val retryViewModel = PilotSessionViewModel(contentRepository, PilotProgressRepository(retryDb))
        val retryStore = ViewModelStore().apply { put("pilot-count-total-retry-resume", retryViewModel) }
        try {
            withTimeout(10_000) { retryViewModel.uiState.first { !it.isLoading } }
            retryViewModel.startOrResume()
            val retryState = retryViewModel.uiState.value
            assertEquals(task.activityId, retryState.currentActivity?.activityId)
            assertEquals(null, retryState.currentFeedback)
            assertEquals(null, retryState.currentEvaluation)
            assertEquals(ActivityInteractionStatus.RETRY_AVAILABLE, retryState.interactionStatus)
            assertTrue(requireNotNull(retryState.latestSession).updatedAtEpochMillis >= retryTimestamp)
        } finally {
            retryStore.clear()
        }
    }

    @Test
    fun correctCountSequenceAttemptClearsDraftInSameTransaction() = runBlocking {
        val db = openDatabase(); database = db
        val repository = PilotProgressRepository(db)
        val activityIds = listOf("count-sequence-1", "next-activity")
        val session = repository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        val ids = listOf("object-1", "object-2", "object-3")
        val task = sampleCountSequenceTask("count-sequence-1", ids)
        repository.saveCountSequenceDraft(session.sessionId, activityIds, task.activityId, ids.take(2), ids)
        repository.recordAttempt(
            session.sessionId, task, activityIds, ActivityResponse.OrderedIds(ids), EvaluationResult.CORRECT, 0,
        )
        assertTrue(repository.observeCountSequenceDraft(session.sessionId, task.activityId, ids).first().selectedObjectIds.isEmpty())
        assertTrue(db.pilotSessionDao().isActivityCompleted(session.sessionId, task.activityId))
    }

    @Test
    fun draftRejectsUnknownObjectAndStaleActivity() = runBlocking {
        val db = openDatabase(); database = db
        val repository = PilotProgressRepository(db)
        val activityIds = listOf("activity-1", "activity-2")
        val session = repository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        val validIds = listOf("object-1", "object-2")
        assertTrue(runCatching {
            repository.saveCountSequenceDraft(session.sessionId, activityIds, "activity-1", listOf("unknown"), validIds)
        }.isFailure)
        assertTrue(repository.observeCountSequenceDraft(session.sessionId, "activity-1", validIds).first().selectedObjectIds.isEmpty())

        repository.recordAttempt(
            session.sessionId, sampleTask("activity-1"), activityIds,
            ActivityResponse.NumericValue(1), EvaluationResult.CORRECT, 0,
        )
        repository.advance(session.sessionId, activityIds)
        assertTrue(runCatching {
            repository.saveCountSequenceDraft(session.sessionId, activityIds, "activity-1", listOf("object-1"), validIds)
        }.isFailure)
    }

    @Test
    fun startingNewSessionClearsPreviousDraftWithoutDeletingLearningAttempts() = runBlocking {
        val db = openDatabase(); database = db
        val repository = PilotProgressRepository(db)
        val activityIds = listOf("count-sequence-1", "next-activity")
        val first = repository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        val ids = listOf("object-1", "object-2", "object-3")
        val task = sampleCountSequenceTask("count-sequence-1", ids)
        repository.saveCountSequenceDraft(first.sessionId, activityIds, task.activityId, ids.take(1), ids)
        repository.recordAttempt(
            first.sessionId, task, activityIds,
            ActivityResponse.OrderedIds(listOf("object-2", "object-1", "object-3")),
            EvaluationResult.INCORRECT, 0,
        )

        val second = repository.startNewSession("pilot-test", "release-001", "1.0")
        assertFalse(first.sessionId == second.sessionId)
        assertTrue(repository.observeCountSequenceDraft(first.sessionId, task.activityId, ids).first().selectedObjectIds.isEmpty())
        assertEquals(1, repository.getAttemptCount(first.sessionId))
    }

    @Test
    fun versionThreeDatabaseReceivesDraftTableAndPreservesLearningEvidence() = runBlocking {
        createLegacyVersionTwoDatabase()
        context.openOrCreateDatabase(TEST_DATABASE_NAME, Context.MODE_PRIVATE, null).use { raw ->
            raw.execSQL("DROP TABLE IF EXISTS outbox_events")
            raw.version = 3
        }
        val migrated = openDatabase(); database = migrated
        assertEquals(5, migrated.openHelper.readableDatabase.version)
        assertTrue(tableExists(migrated, "activity_drafts"))
        assertNotNull(migrated.pilotSessionDao().getSession("legacy-session"))
        assertEquals(1, migrated.pilotSessionDao().countAttempts("legacy-session"))
    }

    @Test
    fun versionFourDatabaseAddsReviewTablesAndPreservesMainProgress() = runBlocking {
        createLegacyVersionFourDatabase()
        val migrated = openDatabase(); database = migrated
        assertEquals(5, migrated.openHelper.readableDatabase.version)
        assertTrue(tableExists(migrated, "review_attempts"))
        assertTrue(tableExists(migrated, "review_drafts"))
        assertTrue(tableExists(migrated, "activity_drafts"))
        assertNotNull(migrated.pilotSessionDao().getSession("legacy-session"))
        assertEquals(1, migrated.pilotSessionDao().countAttempts("legacy-session"))
        val legacyDraft = migrated.pilotSessionDao().getActivityDraft("legacy-session", "activity-1")
        assertNotNull(legacyDraft)
        assertEquals("[\"object-1\"]", legacyDraft?.stateJson)
    }

    @Test
    fun evidenceAggregationIsAvailableFromLocalAttemptsWithoutMasteryStatus() = runBlocking {
        val db = openDatabase(); database = db
        val repository = PilotProgressRepository(db)
        val activityIds = listOf("activity-1", "activity-2")
        val session = repository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        repository.recordAttempt(session.sessionId, sampleTask("activity-1"), activityIds, ActivityResponse.NumericValue(1), EvaluationResult.CORRECT, 1)
        repository.advance(session.sessionId, activityIds)
        repository.recordAttempt(session.sessionId, sampleTask("activity-2"), activityIds, ActivityResponse.NumericValue(2), EvaluationResult.INCORRECT, 2)

        val evidence = repository.observeSkillEvidence(session.sessionId).first().getValue("MA-G1-CNT-001")
        assertEquals(2, evidence.attemptCount)
        assertEquals(1, evidence.correctAttemptCount)
        assertEquals(setOf("activity-1", "activity-2"), evidence.activitiesSeen)
        assertEquals(3, evidence.hintsUsed)
    }

    @Test
    fun reviewCountSequenceDraftRestoresSeparatelyFromMainSessionDraft() = runBlocking {
        val db = openDatabase(); database = db
        val repository = PilotProgressRepository(db)
        val session = repository.startOrResume("pilot-test", "release-001", "1.0", listOf("count-review", "main-next"))
        val task = sampleCountSequenceTask("count-review", listOf("object-1", "object-2", "object-3"))
        val selected = listOf("object-2", "object-1")

        repository.saveReviewDraft(
            packId = "pilot-test",
            contentReleaseId = "release-001",
            task = task,
            selectedObjectIds = selected,
            lastEvaluationResult = EvaluationResult.INCORRECT,
            hintsUsed = 1,
            lastHintTextFa = "از سمت راست شروع کن",
        )
        val restored = repository.getReviewDraft("pilot-test", "release-001", task)
        assertEquals(selected, restored.selectedObjectIds)
        assertEquals(EvaluationResult.INCORRECT, restored.lastEvaluationResult)
        assertEquals(1, restored.hintsUsed)
        assertEquals("از سمت راست شروع کن", restored.lastHintTextFa)
        assertEquals(null, db.pilotSessionDao().getActivityDraft(session.sessionId, task.activityId))
        assertEquals(0, repository.getAttemptCount(session.sessionId))
    }

    @Test
    fun reviewInteractionDraftIsIsolatedAndPreservedWhenHintStateChanges() = runBlocking {
        val db = openDatabase(); database = db
        val repository = PilotProgressRepository(db)
        val task = sampleCompareSetsTask("pairing-review")
        val session = repository.startOrResume("pilot-test", "release-001", "1.0", listOf(task.activityId, "main-next"))
        val state = "-1#0:2;1:0"

        repository.saveReviewInteractionDraft(
            packId = "pilot-test",
            contentReleaseId = "release-001",
            task = task,
            draftType = PilotProgressRepository.DRAFT_TYPE_PAIRING,
            compactState = state,
        )
        var reviewDraft = repository.getReviewDraft("pilot-test", "release-001", task)
        assertEquals(state, reviewDraft.interactionDraftJson)
        assertEquals(0, repository.getAttemptCount(session.sessionId))
        assertEquals(null, db.pilotSessionDao().getActivityDraft(session.sessionId, task.activityId))

        repository.saveReviewDraft(
            packId = "pilot-test",
            contentReleaseId = "release-001",
            task = task,
            selectedObjectIds = emptyList(),
            lastEvaluationResult = null,
            hintsUsed = 1,
            lastHintTextFa = "ابتدا یک شیء را انتخاب کن",
        )
        reviewDraft = repository.getReviewDraft("pilot-test", "release-001", task)
        assertEquals(state, reviewDraft.interactionDraftJson)
        assertEquals(1, reviewDraft.hintsUsed)

        repository.recordReviewAttempt(
            packId = "pilot-test",
            contentReleaseId = "release-001",
            task = task,
            response = ActivityResponse.ExactChoice("left_more"),
            result = EvaluationResult.INCORRECT,
            hintsUsed = 1,
            lastHintTextFa = "ابتدا یک شیء را انتخاب کن",
        )
        val incorrectDraft = repository.getReviewDraft("pilot-test", "release-001", task)
        assertEquals(state, incorrectDraft.interactionDraftJson)
        assertEquals(EvaluationResult.INCORRECT, incorrectDraft.lastEvaluationResult)

        repository.recordReviewAttempt(
            packId = "pilot-test",
            contentReleaseId = "release-001",
            task = task,
            response = ActivityResponse.ExactChoice("equal"),
            result = EvaluationResult.CORRECT,
            hintsUsed = 1,
            lastHintTextFa = "ابتدا یک شیء را انتخاب کن",
        )
        assertEquals(ReviewDraftState(), repository.getReviewDraft("pilot-test", "release-001", task))
        assertEquals(2, repository.getReviewAttemptCount("pilot-test", "release-001", task.activityId))
        assertEquals(0, repository.getAttemptCount(session.sessionId))
        assertEquals(0, session.activeActivityIndex)
    }

    @Test
    fun reviewAttemptsAndDraftsNeverChangeMainSessionProgress() = runBlocking {
        val db = openDatabase(); database = db
        val repository = PilotProgressRepository(db)
        val activityIds = listOf("activity-1", "activity-2")
        val session = repository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        val task = sampleTask("activity-1")

        repository.saveReviewDraft(
            packId = "pilot-test",
            contentReleaseId = "release-001",
            task = task,
            selectedObjectIds = emptyList(),
            lastEvaluationResult = null,
            hintsUsed = 1,
            lastHintTextFa = "راهنمای مرور",
        )
        val restoredDraft = repository.getReviewDraft("pilot-test", "release-001", task)
        assertEquals(1, restoredDraft.hintsUsed)
        assertEquals("راهنمای مرور", restoredDraft.lastHintTextFa)

        repository.recordReviewAttempt(
            packId = "pilot-test",
            contentReleaseId = "release-001",
            task = task,
            response = ActivityResponse.NumericValue(2),
            result = EvaluationResult.INCORRECT,
            hintsUsed = 1,
            lastHintTextFa = "راهنمای مرور",
        )
        val previousReviewAttempt = requireNotNull(repository.getLatestReviewAttempt("pilot-test", "release-001", task.activityId))
        assertEquals(1, repository.getReviewAttemptCount("pilot-test", "release-001", task.activityId))
        assertEquals(EvaluationResult.INCORRECT, previousReviewAttempt.result)
        repository.saveReviewDraft(
            packId = "pilot-test",
            contentReleaseId = "release-001",
            task = task,
            selectedObjectIds = emptyList(),
            lastEvaluationResult = null,
            hintsUsed = 0,
            lastHintTextFa = null,
        )
        val retryDraft = repository.getReviewDraft("pilot-test", "release-001", task)
        assertEquals(null, retryDraft.lastEvaluationResult)
        assertTrue(requireNotNull(retryDraft.updatedAtEpochMillis) > previousReviewAttempt.submittedAtEpochMillis)

        val contentRepository = PilotContentRepository(context)
        val pack = contentRepository.loadPack()
        val reviewTask = pack.activities.first { it.prompt is ActivityPrompt.CountSequence }
        val reviewPrompt = reviewTask.prompt as ActivityPrompt.CountSequence
        repository.recordReviewAttempt(
            packId = pack.packId,
            contentReleaseId = pack.contentReleaseId,
            task = reviewTask,
            response = ActivityResponse.OrderedIds(reviewPrompt.objectIds.reversed()),
            result = EvaluationResult.INCORRECT,
            hintsUsed = 0,
            lastHintTextFa = null,
        )
        repository.saveReviewDraft(
            packId = pack.packId,
            contentReleaseId = pack.contentReleaseId,
            task = reviewTask,
            selectedObjectIds = emptyList(),
            lastEvaluationResult = null,
            hintsUsed = 0,
            lastHintTextFa = null,
        )
        val reviewViewModel = PilotSessionViewModel(contentRepository, repository)
        val reviewStore = ViewModelStore().apply { put("review-retry-restore", reviewViewModel) }
        try {
            withTimeout(10_000) { reviewViewModel.uiState.first { !it.isLoading } }
            reviewViewModel.startReview(reviewTask.activityId)
            val retryReviewState = reviewViewModel.uiState.value
            assertEquals(reviewTask.activityId, retryReviewState.currentActivity?.activityId)
            assertEquals(null, retryReviewState.currentFeedback)
            assertEquals(null, retryReviewState.currentEvaluation)
            assertEquals(ActivityInteractionStatus.RETRY_AVAILABLE, retryReviewState.interactionStatus)
        } finally {
            reviewStore.clear()
        }

        assertEquals(0, repository.getAttemptCount(session.sessionId))
        assertTrue(repository.getCompletedActivityIds(session.sessionId).isEmpty())
        val afterReview = repository.startOrResume("pilot-test", "release-001", "1.0", activityIds)
        assertEquals(session.sessionId, afterReview.sessionId)
        assertEquals(0, afterReview.activeActivityIndex)
        assertEquals(0, afterReview.correctCount)

        repository.recordReviewAttempt(
            packId = "pilot-test",
            contentReleaseId = "release-001",
            task = task,
            response = ActivityResponse.NumericValue(1),
            result = EvaluationResult.CORRECT,
            hintsUsed = 1,
            lastHintTextFa = "راهنمای مرور",
        )
        assertEquals(2, repository.getReviewAttemptCount("pilot-test", "release-001", task.activityId))
        assertEquals(0, repository.getAttemptCount(session.sessionId))
        assertTrue(repository.getCompletedActivityIds(session.sessionId).isEmpty())
        assertEquals(ReviewDraftState(), repository.getReviewDraft("pilot-test", "release-001", task))
    }

    private fun createLegacyVersionOneDatabase() {
        val raw = context.openOrCreateDatabase(TEST_DATABASE_NAME, Context.MODE_PRIVATE, null)
        raw.execSQL("PRAGMA foreign_keys = ON")
        raw.execSQL("""CREATE TABLE pilot_sessions (
            sessionId TEXT NOT NULL, packId TEXT NOT NULL, contentReleaseId TEXT NOT NULL,
            contentSchemaVersion TEXT NOT NULL, activeActivityIndex INTEGER NOT NULL,
            correctCount INTEGER NOT NULL, hintsUsedForCurrentActivity INTEGER NOT NULL,
            lastHintTextFa TEXT, status TEXT NOT NULL, startedAtEpochMillis INTEGER NOT NULL,
            updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(sessionId))""")
        raw.execSQL("CREATE INDEX index_pilot_sessions_packId_contentReleaseId_updatedAtEpochMillis ON pilot_sessions(packId, contentReleaseId, updatedAtEpochMillis)")
        raw.execSQL("""CREATE TABLE completed_activities (
            sessionId TEXT NOT NULL, activityId TEXT NOT NULL, completedAtEpochMillis INTEGER NOT NULL,
            PRIMARY KEY(sessionId, activityId),
            FOREIGN KEY(sessionId) REFERENCES pilot_sessions(sessionId) ON UPDATE NO ACTION ON DELETE CASCADE)""")
        raw.execSQL("CREATE INDEX index_completed_activities_sessionId ON completed_activities(sessionId)")
        raw.execSQL("""CREATE TABLE activity_attempts (
            attemptId TEXT NOT NULL, sessionId TEXT NOT NULL, activityId TEXT NOT NULL,
            skillIdsJson TEXT NOT NULL, responseJson TEXT NOT NULL, evaluationResult TEXT NOT NULL,
            hintsUsed INTEGER NOT NULL, submittedAtEpochMillis INTEGER NOT NULL,
            PRIMARY KEY(attemptId),
            FOREIGN KEY(sessionId) REFERENCES pilot_sessions(sessionId) ON UPDATE NO ACTION ON DELETE CASCADE)""")
        raw.execSQL("CREATE INDEX index_activity_attempts_sessionId_submittedAtEpochMillis ON activity_attempts(sessionId, submittedAtEpochMillis)")
        raw.execSQL("CREATE INDEX index_activity_attempts_activityId ON activity_attempts(activityId)")
        raw.execSQL("INSERT INTO pilot_sessions VALUES ('legacy-session','pilot-test','release-001','1.0',0,0,0,NULL,'ACTIVE',100,100)")
        raw.execSQL("""INSERT INTO activity_attempts VALUES ('legacy-attempt','legacy-session','activity-1','["MA-G1-CNT-001"]','{"type":"numeric_value","value":1}','INCORRECT',0,101)""")
        raw.version = 1
        raw.close()
    }

    private fun createLegacyVersionFourDatabase() {
        createLegacyVersionTwoDatabase()
        val raw = context.openOrCreateDatabase(TEST_DATABASE_NAME, Context.MODE_PRIVATE, null)
        raw.execSQL("PRAGMA foreign_keys = ON")
        raw.execSQL("DROP TABLE IF EXISTS outbox_events")
        raw.execSQL("""CREATE TABLE activity_drafts (
            sessionId TEXT NOT NULL, activityId TEXT NOT NULL, draftType TEXT NOT NULL,
            stateJson TEXT NOT NULL, lastEvaluationResult TEXT, updatedAtEpochMillis INTEGER NOT NULL,
            PRIMARY KEY(sessionId, activityId),
            FOREIGN KEY(sessionId) REFERENCES pilot_sessions(sessionId) ON UPDATE NO ACTION ON DELETE CASCADE)""")
        raw.execSQL("CREATE INDEX index_activity_drafts_updatedAtEpochMillis ON activity_drafts(updatedAtEpochMillis)")
        raw.execSQL("INSERT INTO activity_drafts VALUES ('legacy-session','activity-1','count_sequence_taps','[\"object-1\"]',NULL,102)")
        raw.version = 4
        raw.close()
    }

    private fun createLegacyVersionTwoDatabase() {
        createLegacyVersionOneDatabase()
        val raw = context.openOrCreateDatabase(TEST_DATABASE_NAME, Context.MODE_PRIVATE, null)
        raw.execSQL("PRAGMA foreign_keys = ON")
        raw.execSQL("""CREATE TABLE outbox_events (
            eventId TEXT NOT NULL, idempotencyKey TEXT NOT NULL, attemptId TEXT NOT NULL,
            eventType TEXT NOT NULL, payloadJson TEXT NOT NULL, status TEXT NOT NULL,
            attemptCount INTEGER NOT NULL, createdAtEpochMillis INTEGER NOT NULL,
            leaseOwner TEXT, leaseExpiresAtEpochMillis INTEGER, lastErrorCode TEXT,
            lastErrorMessage TEXT, deliveredAtEpochMillis INTEGER, PRIMARY KEY(eventId),
            FOREIGN KEY(attemptId) REFERENCES activity_attempts(attemptId) ON UPDATE NO ACTION ON DELETE CASCADE)""")
        raw.execSQL("CREATE UNIQUE INDEX index_outbox_events_idempotencyKey ON outbox_events(idempotencyKey)")
        raw.execSQL("CREATE INDEX index_outbox_events_status_createdAtEpochMillis ON outbox_events(status, createdAtEpochMillis)")
        raw.execSQL("CREATE INDEX index_outbox_events_status_leaseExpiresAtEpochMillis ON outbox_events(status, leaseExpiresAtEpochMillis)")
        raw.execSQL("CREATE UNIQUE INDEX index_outbox_events_attemptId ON outbox_events(attemptId)")
        raw.execSQL("INSERT INTO outbox_events VALUES ('legacy-event','attempt:legacy-attempt','legacy-attempt','attempt.recorded','{}','PENDING',0,102,NULL,NULL,NULL,NULL,NULL)")
        raw.version = 2
        raw.close()
    }

    private fun tableExists(db: MathAdventureDatabase, name: String): Boolean =
        db.openHelper.readableDatabase.query(
            "SELECT name FROM sqlite_master WHERE type='table' AND name=?", arrayOf(name),
        ).use { cursor -> cursor.moveToFirst() }

    private fun openDatabase(): MathAdventureDatabase =
        Room.databaseBuilder(context, MathAdventureDatabase::class.java, TEST_DATABASE_NAME)
            .allowMainThreadQueries()
            .addMigrations(*MathAdventureDatabase.ALL_MIGRATIONS)
            .build()

    private fun sampleNumberTraceTask(activityId: String, number: Int) = ActivityTask(
        activityId = activityId,
        lessonTitleFa = "ردگیری رقم",
        skillIds = listOf("MA-G1-NUM-001"),
        instructionFa = "رقم را روی مسیر دنبال کن",
        prompt = ActivityPrompt.TraceNumber(number),
        expectedAnswer = ExpectedAnswer.NumberTrace(number),
        hintsFa = listOf("از نقطهٔ سبز شروع کن"),
        correctFeedbackFa = "درست است",
        incorrectFeedbackFa = "دوباره روی مسیر حرکت کن",
        explanationFa = null,
    )

    private fun sampleTask(activityId: String) = ActivityTask(
        activityId = activityId,
        lessonTitleFa = "نمونه",
        skillIds = listOf("MA-G1-CNT-001"),
        instructionFa = "عدد را انتخاب کن",
        prompt = ActivityPrompt.CountTotal(1, "token", listOf(1)),
        expectedAnswer = ExpectedAnswer.NumericValue(setOf(1)),
        hintsFa = listOf("یک شیء را بشمار"),
        correctFeedbackFa = "درست است",
        incorrectFeedbackFa = "دوباره تلاش کن",
        explanationFa = null,
    )

    private fun sampleCompareSetsTask(activityId: String) = ActivityTask(
        activityId = activityId,
        lessonTitleFa = "مقایسهٔ مجموعه‌ها",
        skillIds = listOf("MA-G1-CNT-005"),
        instructionFa = "اشیا را جفت کن",
        prompt = ActivityPrompt.CompareSets(2, 2, "token", "گروه اول", "گروه دوم", listOf("equal", "left_more", "right_more")),
        expectedAnswer = ExpectedAnswer.ExactChoice(setOf("equal")),
        hintsFa = listOf("از یک شیء شروع کن"),
        correctFeedbackFa = "هر دو گروه برابرند",
        incorrectFeedbackFa = "جفت‌ها را دوباره بررسی کن",
        explanationFa = null,
    )

    private fun sampleSortLengthsTask(activityId: String) = ActivityTask(
        activityId = activityId,
        lessonTitleFa = "مرتب‌سازی طول",
        skillIds = listOf("MA-G1-MEA-001"),
        responseMode = "tap_sequence",
        instructionFa = "چوب‌ها را از کوتاه‌ترین به بلندترین مرتب کن",
        prompt = ActivityPrompt.SortLengths(
            items = listOf(
                ActivityPrompt.LengthSortItem("long", "چوب بلند", 4),
                ActivityPrompt.LengthSortItem("short", "چوب کوتاه", 1),
                ActivityPrompt.LengthSortItem("middle", "چوب میانه", 2),
            ),
            questionFa = "چوب‌ها را از کوتاه‌ترین به بلندترین مرتب کن؟",
        ),
        expectedAnswer = ExpectedAnswer.OrderedIds(listOf("short", "middle", "long")),
        hintsFa = listOf("خانه‌های هم‌اندازه را از یک سمت شروع و مقایسه کن"),
        correctFeedbackFa = "همه را از کوتاه‌ترین تا بلندترین مرتب کردی",
        incorrectFeedbackFa = "ترتیب را دوباره بررسی کن",
        explanationFa = "هر خانه یک واحد هم‌اندازه را نشان می‌دهد.",
    )

    private fun sampleCountSequenceTask(activityId: String, objectIds: List<String>) = ActivityTask(
        activityId = activityId,
        lessonTitleFa = "نمونه شمارش",
        skillIds = listOf("MA-G1-CNT-001"),
        instructionFa = "هر مهره را یک‌بار لمس کن",
        prompt = ActivityPrompt.CountSequence(objectIds, "token"),
        expectedAnswer = ExpectedAnswer.OrderedIds(objectIds),
        hintsFa = listOf("از اولین مهره شروع کن"),
        correctFeedbackFa = "درست است",
        incorrectFeedbackFa = "دوباره تلاش کن",
        explanationFa = null,
    )

    companion object {
        private const val TEST_DATABASE_NAME = "pilot_progress_persistence_test.db"
    }
}
