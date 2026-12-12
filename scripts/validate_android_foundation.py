#!/usr/bin/env python3
"""Static validation for the local-first Android learning foundation."""
from __future__ import annotations
import json
import re
import tomllib
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
def read(rel: str) -> str:
    path = ROOT / rel
    if not path.is_file():
        raise SystemExit(f"FAIL: missing {rel}")
    return path.read_text(encoding="utf-8")

catalog = tomllib.loads(read("android/gradle/libs.versions.toml"))
required_versions = {"room", "navigation", "lifecycle", "ksp", "kotlin", "agp"}
missing = required_versions - catalog["versions"].keys()
if missing:
    raise SystemExit(f"FAIL: missing version keys: {sorted(missing)}")
for alias in ("androidx-room-runtime", "androidx-room-compiler", "androidx-navigation-compose", "androidx-lifecycle-viewmodel-compose"):
    if alias not in catalog["libraries"]:
        raise SystemExit(f"FAIL: missing Gradle library alias {alias}")
if "androidx-work-runtime" in catalog["libraries"]:
    raise SystemExit("FAIL: WorkManager must not be in the active local-first MVP toolchain")

pack = json.loads(read("android/app/src/main/assets/pilot_pack_01.sample.json"))
graph = json.loads(read("android/app/src/main/assets/grade1_skill_graph.v1.sample.json"))
pack_id = pack["pack"]["packId"]
release_id = pack["contentReleaseId"]
runtime_activities = [activity for lesson in pack.get("lessons", []) for activity in lesson.get("activities", [])]
runtime_renderer_types = {activity["interaction"]["type"] for activity in runtime_activities}
if len(runtime_activities) != 41 or len(pack.get("lessons", [])) != 7:
    raise SystemExit(f"FAIL: Android runtime World 1 pack must contain 41 activities in 7 lessons; found {len(runtime_activities)} / {len(pack.get('lessons', []))}")
if len(runtime_renderer_types) != 10:
    raise SystemExit(f"FAIL: Android runtime World 1 pack must exercise 10 renderer types; found {sorted(runtime_renderer_types)}")

schema = json.loads(read("contracts/activity.schema.json"))
if "unique_selection" not in schema["properties"]["answerKey"]["properties"]["evaluationType"]["enum"]:
    raise SystemExit("FAIL: JSON activity schema does not declare unique_selection")
count_sequence = next(a for a in runtime_activities if a["activityId"] == "g1-counting-001-a1")
if count_sequence["answerKey"]["evaluationType"] != "unique_selection":
    raise SystemExit("FAIL: runtime CountSequence is still bound to ordered-sequence evaluation")
if not all(isinstance(x, str) and x.strip() for x in (pack_id, release_id, pack["schemaVersion"])):
    raise SystemExit("FAIL: Pilot Pack identifiers are missing")
if len(graph.get("skills", [])) != 52 or len(graph.get("sectionSkillMap", [])) != 25:
    raise SystemExit("FAIL: grade-one Skill Graph must contain 52 skills and all 25 sections")

content_repo = read("android/app/src/main/java/com/mathadventure/app/data/content/PilotContentRepository.kt")
for token in ("getString(\"packId\")", "getString(\"contentReleaseId\")", "ActivityContentValidator.validate", "SkillGraphRepository"):
    if token not in content_repo:
        raise SystemExit(f"FAIL: content repository missing {token}")
content_validator = read("android/app/src/main/java/com/mathadventure/app/data/content/ActivityContentValidator.kt") + read("android/app/src/main/java/com/mathadventure/app/data/content/ActivityAnswerOptionsValidator.kt") + read("android/app/src/main/java/com/mathadventure/app/data/content/ActivityPromptStructureValidator.kt")
for token in (
    "activityIds.distinct()",
    "skillIds",
    "ActivityRendererRegistry",
    "ActivityAnswerOptionsValidator.validate",
    "NumberRelation.BEFORE",
    "prompt.firstCount + prompt.secondCount",
    "prompt.totalCount - prompt.removedCount",
    "containsAll(expected.acceptedValues)",
):
    if token not in content_validator:
        raise SystemExit(f"FAIL: activity content validator missing {token}")
content_models = read("android/app/src/main/java/com/mathadventure/app/data/content/ContentModels.kt")
if "data class PilotContentPack" not in content_models or "data class LessonContent" not in content_models:
    raise SystemExit("FAIL: platform-independent content models are missing")

# CountSequence correctness is set-based; visual metadata must reach the native renderer.
learning_models = read("android/app/src/main/java/com/mathadventure/app/core/learning/ActivityModels.kt")
renderer_registry = read("android/app/src/main/java/com/mathadventure/app/core/learning/ActivityRendererRegistry.kt")
if "data class UniqueIds" not in learning_models or "ExpectedAnswer.UniqueIds" not in learning_models:
    raise SystemExit("FAIL: order-independent unique-object selection semantics are missing")
if "unique_selection" not in renderer_registry:
    raise SystemExit("FAIL: count_objects renderer does not register unique_selection")
if 'ActivityRendererDefinition("symmetry_complete", setOf("tap_select"), setOf("unique_selection"))' not in renderer_registry:
    raise SystemExit("FAIL: symmetry completion renderer contract is missing")
if "expectedMirrorCellIds" not in learning_models or "tapSequenceSelectionLimit" not in learning_models:
    raise SystemExit("FAIL: symmetry mirror mapping / bounded tap selection contract is missing")
if 'ActivityRendererDefinition("trace_number", setOf("draw_trace"), setOf("number_trace"))' not in renderer_registry:
    raise SystemExit("FAIL: guided numeral tracing renderer contract is missing")
if "ActivityPromptVisualContract" not in content_validator:
    raise SystemExit("FAIL: prompt asset/layout whitelist is missing")
content_checks = read("android/app/src/test/java/com/mathadventure/app/data/content/ActivityContentValidatorLegacyRegressionTest.kt")
for token in ("14 valid prompt cases", "14 invalid-content cases", "activityContentValidatorChecks()"):
    if token not in content_checks:
        raise SystemExit(f"FAIL: content validation regression checks missing {token}")
content_junit = read("android/app/src/test/java/com/mathadventure/app/data/content/ActivityContentValidatorTest.kt")
if content_junit.count("@Test") < 4:
    raise SystemExit("FAIL: expected content validator JUnit tests are missing")

session_entity = read("android/app/src/main/java/com/mathadventure/app/data/local/PilotSessionEntity.kt")
for token in ("contentReleaseId", "contentSchemaVersion", "activeActivityIndex", "correctCount"):
    if token not in session_entity:
        raise SystemExit(f"FAIL: session entity missing {token}")
for rel in (
    "android/app/src/main/java/com/mathadventure/app/data/local/CompletedActivityEntity.kt",
    "android/app/src/main/java/com/mathadventure/app/data/local/ActivityAttemptEntity.kt",
):
    if "ForeignKey.CASCADE" not in read(rel):
        raise SystemExit(f"FAIL: missing cascade foreign key in {rel}")

database = read("android/app/src/main/java/com/mathadventure/app/data/local/MathAdventureDatabase.kt")
for token in ("version = 5", "Migration(1, 2)", "Migration(2, 3)", "Migration(3, 4)", "Migration(4, 5)", "DROP TABLE IF EXISTS outbox_events", "activity_drafts", "review_attempts", "review_drafts", "ALL_MIGRATIONS"):
    if token not in database:
        raise SystemExit(f"FAIL: Room database migration missing {token}")
if "OutboxEventEntity" in database or "outboxDao" in database:
    raise SystemExit("FAIL: remote sync queue must be removed from the active Room model")

dao = read("android/app/src/main/java/com/mathadventure/app/data/local/PilotSessionDao.kt")
if dao.count("contentReleaseId = :contentReleaseId") < 2:
    raise SystemExit("FAIL: DAO session lookup is not release-scoped")
draft_entity = read("android/app/src/main/java/com/mathadventure/app/data/local/ActivityDraftEntity.kt")
for token in ("tableName = \"activity_drafts\"", "primaryKeys = [\"sessionId\", \"activityId\"]", "ForeignKey.CASCADE", "lastEvaluationResult"):
    if token not in draft_entity:
        raise SystemExit(f"FAIL: activity draft entity missing {token}")
dao = read("android/app/src/main/java/com/mathadventure/app/data/local/PilotSessionDao.kt")
for token in ("observeActivityDraft", "upsertActivityDraft", "deleteActivityDraft", "deleteDraftsForSession"):
    if token not in dao:
        raise SystemExit(f"FAIL: draft DAO operation missing {token}")
repository = read("android/app/src/main/java/com/mathadventure/app/data/progress/PilotProgressRepository.kt") + read("android/app/src/main/java/com/mathadventure/app/data/progress/ProgressEvidenceMapper.kt")
for token in ("database.withTransaction", "Attempt activity does not match the active session activity", "Hint count cannot move backwards", "STATUS_COMPLETED", "SkillEvidenceAggregator.aggregate", "saveCountSequenceDraft", "observeCountSequenceDraft", "getCountSequenceDraft", "DRAFT_TYPE_COUNT_SEQUENCE_TAPS", "deleteActivityDraft(sessionId, task.activityId)", "lastEvaluationResult = EvaluationResult.INCORRECT.name", "validObjectIds.toSet().containsAll(selectedObjectIds)"):
    if token not in repository:
        raise SystemExit(f"FAIL: local progress repository missing guard {token}")
if "outbox" in repository.lower():
    raise SystemExit("FAIL: local progress repository must not enqueue remote events")

# Session/evidence streams must switch with the current session; a nested collect would leak the old session flow.
view_model = read("android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotSessionViewModel.kt") + read("android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotAppUiState.kt")
session_observer = read("android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotSessionObserver.kt")
if "sessionObserver.observe(pack)" not in view_model:
    raise SystemExit("FAIL: ViewModel must delegate pack-session observation to PilotSessionObserver")
if ".flatMapLatest { session ->" not in session_observer or "observeSkillEvidenceForPack(pack.packId, pack.contentReleaseId)" not in session_observer or "observeCompletedActivityIdsForPack(pack.packId, pack.contentReleaseId)" not in session_observer:
    raise SystemExit("FAIL: pack-level progress/evidence streams must be scoped in PilotSessionObserver with flatMapLatest")

# Evidence stores per-attempt correctness but hint counts are snapshots per activity.
evidence_source = read("android/app/src/main/java/com/mathadventure/app/core/learning/SkillEvidence.kt")
if "maxHintsByActivity" not in evidence_source or "maxOf(" not in evidence_source:
    raise SystemExit("FAIL: hint snapshots must not be double-counted on retries")
domain_checks = read("android/app/src/test/java/com/mathadventure/app/core/learning/LearningEngineLegacyRegressionTest.kt")
if 'same-activity' not in domain_checks or 'hintsUsed == 2' not in domain_checks:
    raise SystemExit("FAIL: evidence retry regression check is missing")
trail_builder = read("android/app/src/main/java/com/mathadventure/app/data/content/LearningTrailBuilder.kt")
for token in ("LessonTrailStatus.COMPLETED", "LessonTrailStatus.CURRENT", "LessonTrailStatus.IN_PROGRESS", "LessonTrailStatus.UPCOMING", "skillsWithEvidence", "completedActivityCount"):
    if token not in trail_builder:
        raise SystemExit(f"FAIL: learning trail builder missing {token}")
trail_view_model = read("android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotSessionViewModel.kt") + read("android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotAppUiState.kt")
for token in ("completedActivityIds", "LearningTrailBuilder.build"):
    if token not in trail_view_model:
        raise SystemExit(f"FAIL: learning trail is not consumed by ViewModel: {token}")
if "observeCompletedActivityIdsForPack" not in session_observer:
    raise SystemExit("FAIL: Learning Trail completion stream must be scoped by PilotSessionObserver")
trail_ui = read("android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt") + read("android/app/src/main/java/com/mathadventure/app/ui/screens/HomeScreen.kt") + read("android/app/src/main/java/com/mathadventure/app/ui/screens/LearningProgressComponents.kt")
if "LearningTrailCard(learningTrail" not in trail_ui or "همه درس‌ها در دسترس‌اند" not in trail_ui:
    raise SystemExit("FAIL: learner-facing non-blocking lesson trail is not rendered")
if "نمایش همه درس‌ها" not in trail_ui or "فهرست درس‌ها بسته است" not in trail_ui:
    raise SystemExit("FAIL: compact learning trail must expose an accessible expand/collapse control")
learning_trail_tests = read("android/app/src/androidTest/java/com/mathadventure/app/ui/DomainActivityBoardsTest.kt")
if "compactLearningTrailStartsAsSummaryAndExpandsOnDemand" not in learning_trail_tests:
    raise SystemExit("FAIL: compact learning trail expansion regression test is missing")
if "CurriculumMapScreen" not in trail_ui or "AppRoute.CURRICULUM_MAP" not in trail_ui:
    raise SystemExit("FAIL: Grade 1 curriculum map is not reachable from the learner home")
if "Grade1CurriculumMapRepository" not in trail_ui or "grade1_curriculum_map.v1.json" not in read("android/app/src/main/java/com/mathadventure/app/data/content/Grade1CurriculumMapRepository.kt"):
    raise SystemExit("FAIL: data-driven curriculum map is not loaded from the packaged asset")
trail_checks = read("android/app/src/test/java/com/mathadventure/app/data/content/LearningTrailLegacyRegressionTest.kt")
if "learningTrailChecks()" not in trail_checks or "Unknown IDs" not in trail_checks:
    raise SystemExit("FAIL: learning trail regression checks are missing")
trail_junit = read("android/app/src/test/java/com/mathadventure/app/data/content/LearningTrailBuilderTest.kt")
if trail_junit.count("@Test") < 3:
    raise SystemExit("FAIL: LearningTrailBuilder JUnit coverage is missing")
ordering_source = read("android/app/src/main/java/com/mathadventure/app/data/content/LessonActivityOrdering.kt")
ordering_checks = read("android/app/src/test/java/com/mathadventure/app/data/content/LessonActivityOrderingLegacyRegressionTest.kt")
if "LessonActivityOrdering.order" not in read("android/app/src/main/java/com/mathadventure/app/data/content/PilotContentRepository.kt"):
    raise SystemExit("FAIL: Pilot Content Repository does not apply canonical stage ordering")
if "lessonActivityOrderingChecks()" not in read("android/app/src/test/java/com/mathadventure/app/data/content/LessonActivityOrderingLegacyRegressionTest.kt") or ":app:testDebugUnitTest" not in read("android/scripts/test-domain.sh"):
    raise SystemExit("FAIL: stage ordering checks are not wired into the dependency-free Kotlin domain test runner")
if "stage map is the canonical curriculum order" not in ordering_source or "incomplete mapping rejection" not in ordering_checks:
    raise SystemExit("FAIL: canonical activity ordering contract/regression checks are missing")

app = read("android/app/src/main/java/com/mathadventure/app/MathAdventureApplication.kt")
if any(token in app for token in ("Outbox", "WorkManager", "JWT", "Backend")):
    raise SystemExit("FAIL: Application must initialize only local content and SQLite dependencies")

view_model = read("android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotSessionViewModel.kt") + read("android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotAppUiState.kt")
for token in ("pack.packId", "pack.contentReleaseId", "pack.schemaVersion", "getCountSequenceDraft", "saveCountSequenceDraft", "markRetryStarted", "tapMutex", "prerequisiteReviewSuggestionsForCurrentActivity"):
    if token not in view_model:
        raise SystemExit(f"FAIL: ViewModel missing {token}")
if "Outbox" in view_model or "WorkManager" in view_model:
    raise SystemExit("FAIL: ViewModel must not depend on sync infrastructure")
for token in ("observeSkillEvidenceForPack", "observeCountSequenceDraft", "observeActivityDraftState", "observeLatestAttempt", "val countSequenceDraft: CountSequenceDraftState", "activityDraftUpdatedAtEpochMillis", "activityDraftLastEvaluationResult"):
    if token not in session_observer:
        raise SystemExit(f"FAIL: PilotSessionObserver missing observation contract {token}")
start_resume = view_model.split("suspend fun startOrResume()", 1)[1].split("suspend fun startNewSession(", 1)[0]
if "currentFeedback = restoredFeedback" not in start_resume or "FeedbackEngine.create(activeTask, activeAttempt)" not in start_resume:
    raise SystemExit("FAIL: structured feedback must be restored from the latest non-superseded persisted attempt")
if "restoredAttemptSupersededByRetry" not in start_resume or "currentEvaluation = activeAttempt?.result" not in start_resume:
    raise SystemExit("FAIL: a newer retry draft must suppress stale attempt feedback on resume")
if "newestDraftTimestamp > restoredAttempt.submittedAtEpochMillis" not in start_resume:
    raise SystemExit("FAIL: resume must compare draft and attempt timestamps")
if start_resume.count("currentFeedback =") != 1 or start_resume.count("currentEvaluation =") != 1:
    raise SystemExit("FAIL: restored feedback/evaluation must not be overwritten in the same state update")
pilot_screen = read("android/app/src/main/java/com/mathadventure/app/ui/screens/PilotActivityScreen.kt")
strategy_panel_start = pilot_screen.index("internal fun PilotBottomFeedbackPanel(")
strategy_panel_end = pilot_screen.index("internal fun String.toStageTitleFa()", strategy_panel_start)
strategy_panel = pilot_screen[strategy_panel_start:strategy_panel_end]
if any(token not in strategy_panel for token in (
    ".clickable(",
    "role = Role.Button",
    "onClick = { strategyExpanded = !strategyExpanded }",
    ".semantics {",
    'contentDescription = "روش پیشنهادی"',
    'val strategyStateDescription = if (strategyExpanded)',
    'stateDescription = strategyStateDescription',
)):
    raise SystemExit("FAIL: Pilot feedback strategy must use one native accessible button action")
if strategy_panel.count(".clickable(") != 1 or ".toggleable(" in strategy_panel or "TextButton(" in strategy_panel or "clearAndSetSemantics" in strategy_panel:
    raise SystemExit("FAIL: Pilot feedback strategy must expose exactly one click path without nested buttons or duplicate semantics")

feedback_engine = read("android/app/src/main/java/com/mathadventure/app/core/learning/FeedbackEngine.kt")
for token in ("FeedbackKind.COUNT_SEQUENCE_REVIEW", "FeedbackKind.COUNT_TOTAL_REVIEW", "FeedbackKind.PATTERN_REVIEW", "FeedbackKind.SET_COMPARISON_REVIEW", "FeedbackKind.NUMBER_DIRECTION_REVIEW", "FeedbackKind.COMBINE_GROUPS_REVIEW", "FeedbackKind.REMAINING_OBJECTS_REVIEW", "FeedbackKind.INCOMPLETE_RESPONSE", "FeedbackKind.INVALID_RESPONSE", "FeedbackKind.NUMBER_TRACE_REVIEW", "createInputGuidance", "authoredIncorrectFeedback", "retryAllowed"):
    if token not in feedback_engine:
        raise SystemExit(f"FAIL: Feedback Engine missing {token}")
if "FeedbackEngine.create" not in view_model or "observeLatestAttempt" not in session_observer:
    raise SystemExit("FAIL: persisted attempts must be observed and restored as type-aware feedback")
feedback_checks = read("android/app/src/test/java/com/mathadventure/app/core/learning/FeedbackEngineLegacyRegressionTest.kt")
if "feedbackEngineLegacyChecks()" not in read("android/app/src/test/java/com/mathadventure/app/core/learning/FeedbackEngineLegacyRegressionTest.kt") or ":app:testDebugUnitTest" not in read("android/scripts/test-domain.sh"):
    raise SystemExit("FAIL: Feedback Engine checks are not in the domain test runner")
feedback_junit = read("android/app/src/test/java/com/mathadventure/app/core/learning/FeedbackEngineTest.kt")
if feedback_junit.count("@Test") < 1:
    raise SystemExit("FAIL: Feedback Engine JUnit test is missing")
feedback_branch_types = set(re.findall(r"is ActivityPrompt\.([A-Za-z0-9_]+)", feedback_engine))
feedback_test_types = set(re.findall(r"ActivityPrompt\.([A-Za-z0-9_]+)", feedback_junit))
feedback_test_types -= {"LengthSortItem", "NumberColumnItem"}
if len(feedback_branch_types) != 22:
    raise SystemExit(
        f"FAIL: Feedback Engine prompt branch inventory changed; expected 22, found {len(feedback_branch_types)}"
    )
uncovered_feedback_branches = feedback_branch_types - feedback_test_types
if uncovered_feedback_branches:
    raise SystemExit(
        f"FAIL: Feedback Engine branches lack regression coverage: {sorted(uncovered_feedback_branches)}"
    )
feedback_dao = read("android/app/src/main/java/com/mathadventure/app/data/local/PilotSessionDao.kt")
if "fun observeLatestAttempt" not in feedback_dao or "fun getLatestAttempt" not in feedback_dao:
    raise SystemExit("FAIL: DAO latest-attempt lookups are missing")
feedback_repo = read("android/app/src/main/java/com/mathadventure/app/data/progress/PilotProgressRepository.kt")
if "internal fun ActivityAttemptEntity.toRecordedActivityAttempt()" not in read("android/app/src/main/java/com/mathadventure/app/data/progress/ProgressPersistenceMappers.kt") or "getLatestAttempt(sessionId" not in feedback_repo:
    raise SystemExit("FAIL: repository cannot decode and restore a persisted attempt")
feedback_instrumentation = read("android/app/src/androidTest/java/com/mathadventure/app/data/progress/PilotProgressPersistenceTest.kt")
if "latestAttemptAndTypeAwareFeedbackRestoreForNonCountSequenceActivity" not in feedback_instrumentation:
    raise SystemExit("FAIL: non-CountSequence persisted feedback instrumentation test is missing")
if "viewModelRestoresFeedbackForCountTotalAfterDatabaseReopen" not in feedback_instrumentation:
    raise SystemExit("FAIL: ViewModel feedback restoration instrumentation test is missing")

instrumentation = read("android/app/src/androidTest/java/com/mathadventure/app/data/progress/PilotProgressPersistenceTest.kt")
for token in (
    "completedActivityIsSkippedAfterDatabaseReopen",
    "aDifferentContentReleaseDoesNotResumeAnOlderSession",
    "staleActivityCannotBeRecordedAfterAdvancing",
    "versionOneDatabaseMigratesAndPreservesLearningEvidence",
    "versionTwoDatabaseDropsDeferredOutboxButPreservesAttempts",
    "evidenceAggregationIsAvailableFromLocalAttemptsWithoutMasteryStatus",
    "countSequenceDraftIsRestoredAfterDatabaseReopenWithoutCreatingAttempt",
    "incorrectCountSequenceAttemptKeepsDraftForReviewUntilReset",
    "viewModelRestoresIncorrectCountSequenceFeedbackAfterDatabaseReopen",
    "ActivityInteractionStatus.RETRY_AVAILABLE",
    "afterResetViewModel.startOrResume()",
    "pilot-count-total-retry-resume",
    "correctCountSequenceAttemptClearsDraftInSameTransaction",
    "draftRejectsUnknownObjectAndStaleActivity",
    "versionThreeDatabaseReceivesDraftTableAndPreservesLearningEvidence",
    "startingNewSessionClearsPreviousDraftWithoutDeletingLearningAttempts",
):
    if token not in instrumentation:
        raise SystemExit(f"FAIL: missing instrumentation scenario {token}")
prompt_renderer_ui = read("android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt")
for token in (
    "is ActivityPrompt.CountSequence",
    "is ActivityPrompt.CountTotal",
    "is ActivityPrompt.ContinuePattern",
    "is ActivityPrompt.CompareSets",
    "is ActivityPrompt.NumberNeighbor",
    "is ActivityPrompt.CombineGroups",
    "is ActivityPrompt.RemoveObjects",
):
    if token not in prompt_renderer_ui:
        raise SystemExit(f"FAIL: UI prompt renderer missing {token}")
for token in (
    "prompt.layoutVariant",
    "prompt.objectAssetId",
    "ScatteredCountObjects",
    "CountProgressTray",
    "GardenCountTotalBoard",
    "SubitizingDotsBoard",
    "FiveFrameBoard",
    "prompt.leftLabelFa",
    "prompt.rightLabelFa",
):
    if token not in prompt_renderer_ui:
        raise SystemExit(f"FAIL: prompt JSON visual metadata is not consumed by Compose: {token}")
object_token_renderer = read("android/app/src/main/java/com/mathadventure/app/ui/KidFriendlyIllustrations.kt")
if "CountingObjectToken" not in object_token_renderer:
    raise SystemExit("FAIL: whitelisted object-asset renderer is missing")
if '"grid.point" -> Canvas(modifier = modifier)' not in object_token_renderer:
    raise SystemExit("FAIL: whitelisted grid.point asset has no native visual renderer")
tactile_components = read("android/app/src/main/java/com/mathadventure/app/ui/components/PlayfulLearningComponents.kt")
for token in ("bounceTrigger", "Spring.DampingRatioMediumBouncy", "LocalReduceMotion"):
    if token not in tactile_components:
        raise SystemExit(f"FAIL: tactile counting token is missing motion policy {token}")
if "when (val prompt = task.prompt)" in read("android/app/src/main/java/com/mathadventure/app/ui/MathAdventureApp.kt"):
    raise SystemExit("FAIL: activity-specific rendering must stay outside the screen/navigation shell")
asset_test = read("android/app/src/androidTest/java/com/mathadventure/app/data/content/LearningCatalogAssetTest.kt")
for token in ("draftPackLoadsWorldOneActivitiesAndValidatesAgainstSourceSkillGraph", "sourcePrerequisiteCycleIsReportedButUnrelatedPilotSkillsRemainPlanable"):
    if token not in asset_test:
        raise SystemExit(f"FAIL: missing content/graph instrumentation scenario {token}")

app_gradle = read("android/app/build.gradle.kts")
if "work-runtime" in app_gradle or "androidx.work" in app_gradle:
    raise SystemExit("FAIL: WorkManager dependency remains in the active app")
product_version = read("VERSION.txt").strip()
if f'versionName = "{product_version}"' not in app_gradle:
    raise SystemExit(f"FAIL: Android app versionName does not match VERSION.txt ({product_version})")

# The custom launcher is the executable entry point; keep it aligned with wrapper properties.
gradle_wrapper = read("android/gradle/wrapper/gradle-wrapper.properties")
gradle_launcher = read("android/gradlew")
gradle_tree_entry = __import__("subprocess").check_output(
    ["git", "ls-tree", "HEAD", "android/gradlew"], text=True
)
if not gradle_tree_entry.startswith("100755 "):
    raise SystemExit("FAIL: android/gradlew must retain its executable Git mode (100755)")
gradle_windows_launcher = read("android/gradlew.bat")
if "set VERSION=9.7.0" not in gradle_windows_launcher or "set EXPECTED_SHA256=84fbba45c7f4c64abc77460e1c00f541e9f960e3c7ed2538f1ede19eacd873ae" not in gradle_windows_launcher:
    raise SystemExit("FAIL: Windows Gradle launcher must use the pinned 9.7.0 distribution and SHA-256")
if "gradle-9.7.0-bin.zip" not in gradle_wrapper or 'VERSION="9.7.0"' not in gradle_launcher:
    raise SystemExit("FAIL: Gradle launcher and wrapper distribution must both pin Gradle 9.7.0")
if "84fbba45c7f4c64abc77460e1c00f541e9f960e3c7ed2538f1ede19eacd873ae" not in gradle_wrapper or 'EXPECTED_SHA256="84fbba45c7f4c64abc77460e1c00f541e9f960e3c7ed2538f1ede19eacd873ae"' not in gradle_launcher:
    raise SystemExit("FAIL: Gradle launcher and wrapper must use the same official distribution SHA-256")

doctor = read("android/scripts/doctor.sh")
for token in ("JAVA_MAJOR < 17", "--require-sdk", "--require-emulator", "ANDROID_EMULATOR_API_LEVEL", "ANDROID_EMULATOR_TARGET", "ANDROID_EMULATOR_ARCH", "platforms/android-37.0/android.jar", "build-tools/36.0.0"):
    if token not in doctor:
        raise SystemExit(f"FAIL: Android environment doctor is missing {token}")
doctor_tests = read("scripts/test_android_doctor.py")
if "test_jdk_older_than_17_is_rejected" not in doctor_tests or "test_current_jdk_and_sdk_37_pass_build_preflight" not in doctor_tests:
    raise SystemExit("FAIL: Android environment doctor regression tests are missing")

if (ROOT / "backend").exists() or (ROOT / "ops").exists() or (ROOT / "contracts/openapi.yaml").exists():
    raise SystemExit("FAIL: deferred backend workspaces/contracts must not be in the active root")
adaptive_engine = read("android/app/src/main/java/com/mathadventure/app/core/learning/AdaptiveLearningEngine.kt")
if "MIN_DISTINCT_INCORRECT_ACTIVITIES" not in adaptive_engine or "MIN_ATTEMPTS" not in adaptive_engine:
    raise SystemExit("FAIL: conservative adaptive evidence thresholds are missing")
view_model = read("android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotSessionViewModel.kt") + read("android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotAppUiState.kt")
if "AdaptiveLearningEngine.supportForActivity" not in view_model:
    raise SystemExit("FAIL: adaptive support is not connected to the active activity state")
ui_source = read("android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt") + read("android/app/src/main/java/com/mathadventure/app/ui/screens/HomeScreen.kt") + read("android/app/src/main/java/com/mathadventure/app/ui/screens/CurriculumMapScreen.kt") + read("android/app/src/main/java/com/mathadventure/app/ui/screens/LessonScreens.kt") + read("android/app/src/main/java/com/mathadventure/app/ui/screens/ReviewLibraryScreen.kt") + read("android/app/src/main/java/com/mathadventure/app/ui/screens/PilotActivityScreen.kt") + read("android/app/src/main/java/com/mathadventure/app/ui/screens/LearningProgressComponents.kt")
if "AdaptiveSupportCard" not in ui_source:
    raise SystemExit("FAIL: adaptive support card is not rendered")
lesson_ui = read("android/app/src/main/java/com/mathadventure/app/ui/LessonExperienceComponents.kt")
playful_ui = read("android/app/src/main/java/com/mathadventure/app/ui/components/PlayfulLearningComponents.kt")
if "fun LessonStageProgress" not in lesson_ui or "WorldStageProgressBar(" not in lesson_ui:
    raise SystemExit("FAIL: production Pilot is not connected to the shared world-stage progress component")
if any(token not in playful_ui for token in (
    "این گام بازی جداگانه ندارد",
    "آشنایی با درس",
    "همهٔ بازی‌های این گام کامل شدند",
    "مرور یادگیری",
    "گام کار با ابزار واقعی؛ بدون ثبت پاسخ در برنامه",
    "از این گام عبور شد؛ بدون بازی امتیازدار",
    "passedWithoutAssessment",
)):
    raise SystemExit("FAIL: shared stage progress must distinguish scored completion from unscored story, physical and evidence stages")
if "val complete = hasActivities && stageActivities.all" not in playful_ui:
    raise SystemExit("FAIL: unscored stages must not be marked as digitally completed")
if "LessonStageProgress(" not in ui_source:
    raise SystemExit("FAIL: per-stage runtime status is not connected to the activity screen")
ui_digit_declarations = sum(
    read(rel).count("fun Int.toPersianDigits")
    for rel in (
        "android/app/src/main/java/com/mathadventure/app/ui/screens/LearningProgressComponents.kt",
        "android/app/src/main/java/com/mathadventure/app/ui/activities/CountingActivityRenderers.kt",
        "android/app/src/main/java/com/mathadventure/app/ui/activities/PatternActivityRenderers.kt",
        "android/app/src/main/java/com/mathadventure/app/ui/activities/ArithmeticActivityRenderers.kt",
        "android/app/src/main/java/com/mathadventure/app/ui/activities/GeometryActivityRenderers.kt",
        "android/app/src/main/java/com/mathadventure/app/ui/activities/StoryChoiceActivityRenderer.kt",
        "android/app/src/main/java/com/mathadventure/app/ui/activities/DataSortingActivityRenderer.kt",
        "android/app/src/main/java/com/mathadventure/app/ui/LessonExperienceComponents.kt",
    )
)
if ui_digit_declarations != 1:
    raise SystemExit(f"FAIL: UI Persian digit formatter must have one shared declaration; found {ui_digit_declarations}")

review_attempt_entity = read("android/app/src/main/java/com/mathadventure/app/data/local/ReviewAttemptEntity.kt")
review_draft_entity = read("android/app/src/main/java/com/mathadventure/app/data/local/ReviewDraftEntity.kt")
if 'tableName = "review_attempts"' not in review_attempt_entity or 'tableName = "review_drafts"' not in review_draft_entity:
    raise SystemExit("FAIL: independent review persistence entities are missing")
if "ForeignKey" in review_attempt_entity or "ForeignKey" in review_draft_entity:
    raise SystemExit("FAIL: review storage must not depend on a main learning session")
for token in ("recordReviewAttempt", "saveReviewDraft", "getReviewDraft", "getReviewAttemptCount"):
    if token not in repository:
        raise SystemExit(f"FAIL: independent review repository is missing {token}")
review_repository = read("android/app/src/main/java/com/mathadventure/app/data/progress/PilotReviewRepository.kt")
for token in ("updatedAtEpochMillis = timestamp", "hasUnresolvedIncorrectAttempt", "lastEvaluationResult = null"):
    if token not in review_repository:
        raise SystemExit(f"FAIL: review retry persistence is missing {token}")
if "retryStartedAfterPreviousAttempt" not in view_model or "draft.updatedAtEpochMillis > previousAttempt.submittedAtEpochMillis" not in view_model:
    raise SystemExit("FAIL: review feedback restoration must honor a newer retry draft")
for token in ("saveInteractionDraft", "observeInteractionDraft", "saveReviewInteractionDraft", "DRAFT_TYPE_PAIRING", "DRAFT_TYPE_DATA_GRID", "DRAFT_TYPE_COMBINE", "DRAFT_TYPE_REMOVE", "DRAFT_TYPE_SHAPE_FEATURES", "DRAFT_TYPE_CATEGORY_SORT", "DRAFT_TYPE_NUMBER_TRACE"):
    if token not in repository:
        raise SystemExit(f"FAIL: interactive Draft persistence is missing {token}")
interactive_engine = read("android/app/src/main/java/com/mathadventure/app/core/learning/InteractiveActivityEngines.kt")
for token in ("PairingEngine", "TallyEngine", "moveBetweenGroups", "moveToCombined", "restoreRemoved", "resetRemoval", "ShapeConstructionEngine"):
    if token not in interactive_engine:
        raise SystemExit(f"FAIL: interactive Domain engine is missing {token}")
ui_boards_test = read("android/app/src/androidTest/java/com/mathadventure/app/ui/DomainActivityBoardsTest.kt")
for token in ("pauseResumeControlUsesChildFriendlyGameLanguageForTalkBack", "pairingBoardCreatesUniquePairs", "tallyGridAllowsCountEditing", "combineBoardSupportsMoving", "removalBoardSupportsUndoRestoreAndReset", "geometryFeatureSelectionIsTapAccessible", "multiItemDataSortingBoardMovesItemsByTap"):
    if token not in ui_boards_test:
        raise SystemExit(f"FAIL: Compose interaction test is missing {token}")
pause_controls = read("android/app/src/main/java/com/mathadventure/app/ui/LessonExperienceComponents.kt")
if 'contentDescription = if (isPaused) "ادامهٔ بازی" else "مکث بازی"' not in pause_controls:
    raise SystemExit("FAIL: pause/resume TalkBack labels must use the same child-facing game wording")
lesson_screens = read("android/app/src/main/java/com/mathadventure/app/ui/screens/LessonScreens.kt")
for token in (
    "می‌توانی بازی‌هایی را که انجام دادی اینجا ببینی.",
    "در ردّ بازی‌هایت ثبت شده.",
    "در ردّ بازی‌هایت ثبت نشده.",
):
    if token not in lesson_screens:
        raise SystemExit(f"FAIL: child-facing lesson recap copy is missing {token}")
for token in ("جزئیات تمرینت", "ردّ تمرینت"):
    if token in lesson_screens:
        raise SystemExit(f"FAIL: technical exercise wording remains in lesson recap: {token}")
navigation_ui = read("android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt")
for token in ('"بازی مرور در دسترس نیست."', '"بازی فعلی در دسترس نیست."'):
    if token not in navigation_ui:
        raise SystemExit(f"FAIL: child-facing navigation fallback is missing {token}")
for token in ('"تمرین مرور در دسترس نیست."', '"فعالیت جاری پیدا نشد."'):
    if token in navigation_ui:
        raise SystemExit(f"FAIL: technical fallback wording remains in navigation: {token}")
pilot_view_model = read("android/app/src/main/java/com/mathadventure/app/presentation/pilot/PilotSessionViewModel.kt")
for token in ('"بارگذاری بازی‌ها با مشکل روبه‌رو شد."', '"ذخیرهٔ وضعیت بازی انجام نشد."'):
    if token not in pilot_view_model:
        raise SystemExit(f"FAIL: child-facing activity error copy is missing {token}")
for token in ('"بارگذاری فعالیت‌ها با مشکل روبه‌رو شد."', '"ذخیره وضعیت فعالیت انجام نشد."'):
    if token in pilot_view_model:
        raise SystemExit(f"FAIL: technical activity error wording remains: {token}")
pilot_ui = read("android/app/src/main/java/com/mathadventure/app/ui/screens/PilotActivityScreen.kt")
pause_screen = pilot_ui
if 'PrimaryAction("ادامهٔ بازی", onClick = { isPaused = false; onPauseStateChanged(false) })' not in pause_screen:
    raise SystemExit("FAIL: resume control must synchronize the Compose pause state with the ViewModel")
for token in ('"بازی بعدی"', '"بازی متوقف شده است"', '"مرور بازی · $stageTitleFa"', '"مرور یادگیری"', 'stage?.completionMode == "evidence_summary" -> "مرور یادگیری"'):
    if token not in pilot_ui:
        raise SystemExit(f"FAIL: child-facing game copy is missing {token}")
review_library_ui = read("android/app/src/main/java/com/mathadventure/app/ui/screens/ReviewLibraryScreen.kt")
for token in ("بازی‌ها آماده باشند", "بازی در این درس", "بازی ${index.plus(1).toPersianDigits()}"):
    if token not in review_library_ui:
        raise SystemExit(f"FAIL: child-facing review copy is missing {token}")
for token in ("تمرین‌ها را نشان می‌دهد", "هر تمرین را جداگانه", "تمرین در این درس", "تمرین ${index.plus(1).toPersianDigits()}"):
    if token in review_library_ui:
        raise SystemExit(f"FAIL: technical exercise wording remains in the review library: {token}")
home_ui = read("android/app/src/main/java/com/mathadventure/app/ui/screens/HomeScreen.kt")
for token in ('"راهنمای قطب‌نما از پیشرفت بازی‌های تو خوشحال است"', '"به‌زودی بازی‌های باغ شمارش اینجا قرار می‌گیرند."', '"بازی دوباره"', '"انتخاب بازی"'):
    if token not in home_ui:
        raise SystemExit(f"FAIL: child-facing Home copy is missing {token}")
for token in ('"راهنمای قطب‌نما از پیشرفت فعالیت‌های تو خوشحال است"', '"تمرین‌های باغ شمارش اینجا قرار می‌گیرند."', '"تمرین دوباره"', '"انتخاب تمرین"'):
    if token in home_ui:
        raise SystemExit(f"FAIL: technical exercise wording remains in Home: {token}")
engagement_copy = read("android/app/src/main/java/com/mathadventure/app/data/content/LearningEngagementBuilder.kt")
for token in ('"سه بازی متفاوت را کامل کن."', '"نشان پایان درس؛ همهٔ بازی‌های این درس تکمیل شده‌اند."'):
    if token not in engagement_copy:
        raise SystemExit(f"FAIL: child-facing engagement copy is missing {token}")
for token in ('"سه فعالیت متفاوت را کامل کن."', '"نشان پایان درس؛ همهٔ فعالیت‌های این درس تکمیل شده‌اند."'):
    if token in engagement_copy:
        raise SystemExit(f"FAIL: technical activity wording remains in engagement copy: {token}")
progress_copy = read("android/app/src/main/java/com/mathadventure/app/ui/screens/LearningProgressComponents.kt")
if '"با پایان همهٔ بازی‌های یک درس، نشان آن به مجموعه‌ات اضافه می‌شود."' not in progress_copy:
    raise SystemExit("FAIL: child-facing badge explanation must use game language")
stage_progress_ui = read("android/app/src/main/java/com/mathadventure/app/ui/components/PlayfulLearningComponents.kt")
for token in (
    "بازی ${(currentActivityIndex + 1).toPersianDigits()} از ${currentActivities.size.toPersianDigits()}",
    "این گام بازی جداگانه ندارد",
    "بازی‌های این گام کامل شدند",
    "بازی مستقلی ندارد",
):
    if token not in stage_progress_ui:
        raise SystemExit(f"FAIL: child-facing stage progress semantics is missing {token}")
for token in (
    "فعالیت ${(currentActivityIndex + 1).toPersianDigits()}",
    "فعالیت اجرایی هنوز ندارد",
    "فعالیت‌های این گام تکمیل‌شده",
    "فعالیت مستقل هنوز ندارد",
    "مرور شواهد یادگیری",
    "مرور شواهد؛ بدون ارزیابی مستقل",
    "Attempt دیجیتال",
    "بدون ارزیابی مستقل",
):
    if token in stage_progress_ui:
        raise SystemExit(f"FAIL: technical wording remains in stage progress semantics: {token}")
for token in (
    'val currentStageTitleFa = if (currentStage.completionMode == "evidence_summary") "مرور یادگیری" else currentStage.titleFa',
    "Text(currentStageTitleFa",
    "مرور یادگیری",
    "بدون ثبت پاسخ در برنامه",
    "گام آشنایی با درس؛ بدون امتیاز",
"گام کار با ابزار واقعی؛ بدون ثبت پاسخ در برنامه",
"از این گام عبور شد؛ بدون بازی امتیازدار",
"گام فعلی؛ آشنایی با درس",
):
    if token not in stage_progress_ui:
        raise SystemExit(f"FAIL: simplified stage progress copy is missing {token}")
completion_copy = read("android/app/src/main/java/com/mathadventure/app/ui/screens/LessonScreens.kt")
for token in ('بازی را درست انجام دادی.', '"انتخاب یک بازی برای مرور"', '"این خلاصه فقط پاسخ‌های همین بار را نشان می‌دهد."'):
    if token not in completion_copy:
        raise SystemExit(f"FAIL: simplified completion copy is missing {token}")
for token in ('" فعالیت با پاسخ درست تکمیل شد."', '"انتخاب یک فعالیت برای مرور"', '"این فقط خلاصهٔ پاسخ‌های همین اجرای آزمایشی است؛'):
    if token in completion_copy:
        raise SystemExit(f"FAIL: technical completion wording remains: {token}")
emulator_test_script = read("android/scripts/run-instrumentation-on-emulator.sh")
for token in (
    "ro.build.version.sdk",
    "sys.boot_completed",
    "ANDROID_EMULATOR_API_LEVEL",
    "wait_for_install_services",
    "settings get global device_provisioned",
    "service check mount",
    "capture_emulator_diagnostics",
    "recover_emulator",
    "app-debug.apk",
    "app-debug-androidTest.apk",
    "androidx.test.runner.AndroidJUnitRunner",
    "am instrument",
    "ANDROID INSTRUMENTATION SUMMARY",
):
    if token not in emulator_test_script:
        raise SystemExit(f"FAIL: direct ADB instrumentation runner is missing {token}")
if r"\${" in emulator_test_script:
    raise SystemExit("FAIL: emulator instrumentation script contains escaped shell variable placeholders")
__import__("subprocess").run(["bash", "-n", str(ROOT / "android/scripts/run-instrumentation-on-emulator.sh")], check=True)
workflow = read(".github/workflows/android.yml")
for token in ("cores: 2", "ram-size: 3072M", "heap-size: 768M"):
    if token not in workflow:
        raise SystemExit(f"FAIL: emulator hosted-runner resources must include {token}")
if "script: bash android/scripts/run-instrumentation-on-emulator.sh" not in workflow:
    raise SystemExit("FAIL: emulator action must call the standalone preflight script without nested shell quoting")
if "bootstrap-gradle-wrapper.sh" not in workflow:
    raise SystemExit("FAIL: CI must download and validate the official Gradle Wrapper JAR")
contracts_workflow = read(".github/workflows/contracts.yml")
all_workflows = workflow + "\n" + contracts_workflow
# Require action majors that run on Node 24; allow future major upgrades without pinning a deprecated tag.
node24_action_minimums = {
    "actions/checkout": 7,
    "actions/setup-java": 6,
    "actions/setup-python": 6,
    "actions/upload-artifact": 6,
    "gradle/actions/setup-gradle": 6,
}
for action, minimum_major in node24_action_minimums.items():
    versions = re.findall(re.escape(action) + "@v([0-9]+)", all_workflows)
    if not versions or any(int(version) < minimum_major for version in versions):
        raise SystemExit(f"FAIL: {action} must use a Node 24-compatible major version (v{minimum_major} or newer)")
if "recordReviewAttempt" not in view_model or "finishReview" not in view_model or "reviewActivityId" not in view_model:
    raise SystemExit("FAIL: ViewModel review mode is not fully wired")
if "REVIEW_LIBRARY" not in ui_source or "ReviewLibraryScreen" not in ui_source or "کدام بازی را انتخاب می‌کنی؟" not in ui_source:
    raise SystemExit("FAIL: child-facing review selection UI is missing")
if "does not advance the main learning session" not in view_model:
    raise SystemExit("FAIL: review mode must be prevented from advancing the main session")
accessibility_text = read("android/app/src/main/java/com/mathadventure/app/core/learning/ActivityAccessibilityText.kt")
renderer_source = read("android/app/src/main/java/com/mathadventure/app/ui/ActivityPromptRenderer.kt")
for token in ("countTokens", "objectSet", "countSequenceObjectLabel", "countSequenceObjectState", "removedObjects"):
    if token not in accessibility_text:
        raise SystemExit(f"FAIL: accessibility description helper is missing {token}")
for token in ("clearAndSetSemantics", "ActivityAccessibilityText.countableObjectLabel", "ActivityAccessibilityText.objectSet", "ActivityAccessibilityText.removedObjects", "ActivityAccessibilityText.countSequenceObjectState", "ActivityAccessibilityText.countSequenceObjectLabel"):
    if token not in renderer_source:
        raise SystemExit(f"FAIL: activity renderer semantics are missing {token}")
accessibility_checks = read("android/app/src/test/java/com/mathadventure/app/core/learning/ActivityAccessibilityTextLegacyRegressionTest.kt")
if "runActivityAccessibilityTextLegacyChecks" not in accessibility_checks:
    raise SystemExit("FAIL: accessibility text checks are missing")

review_instrumentation = read("android/app/src/androidTest/java/com/mathadventure/app/data/progress/PilotProgressPersistenceTest.kt")
for token in ("reviewAttemptsAndDraftsNeverChangeMainSessionProgress", "reviewCountSequenceDraftRestoresSeparatelyFromMainSessionDraft", "versionFourDatabaseAddsReviewTablesAndPreservesMainProgress", "versionOneDatabaseMigratesAndPreservesLearningEvidence"):
    if token not in review_instrumentation:
        raise SystemExit(f"FAIL: review persistence/isolation instrumentation scenario missing: {token}")
stage_progress = read("android/app/src/main/java/com/mathadventure/app/data/progress/PilotProgressRepository.kt")
for token in ("recordLessonStageMilestone", "getLessonStageMilestone", "lesson_stage_milestone", "story_context", "learning_evidence"):
    if token not in stage_progress:
        raise SystemExit(f"FAIL: lesson stage milestone persistence missing {token}")
if "lessonStoryAndEvidenceMilestonesSurviveDatabaseReopenWithoutCreatingAttempts" not in review_instrumentation:
    raise SystemExit("FAIL: lesson-stage milestone persistence regression test is missing")
app_ui = read("android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt") + read("android/app/src/main/java/com/mathadventure/app/ui/screens/LessonScreens.kt")
for token in ("شروع بازی!", "بریم بازی بعدی!", "recordLessonStageMilestone"):
    if token not in app_ui:
        raise SystemExit(f"FAIL: lesson stage milestone UI wiring missing {token}")

print("ANDROID LOCAL-FIRST STATIC VALIDATION: PASS")
print(f"- Pack binding: {pack_id} / {release_id}")
print(f"- Runtime Pilot: {len(runtime_activities)} activities / {len(pack.get('lessons', []))} lessons / {len(runtime_renderer_types)} renderer types")
print(f"- Skill Graph: {len(graph['skills'])} skills / {len(graph['sectionSkillMap'])} sections")
print("- Room v5: main learning sessions, review history/drafts and session-scoped Story/Evidence milestones; legacy Outbox removed")
print("- Local attempt evidence, Feedback persistence, Learning Trail and conservative Adaptive Support cue: present")
print("- Persian semantic labels for grouped activity visuals: present; TalkBack execution remains manual/device QA")
print(f"- Instrumentation scenarios declared: {instrumentation.count('@Test') + asset_test.count('@Test')}")
print("NOTE: static checks do not compile Android sources or execute Room instrumentation")
