# Component Catalog — v0.33.0

## Lesson stage experience
- `StageStoryCard`: Hook, narrative, optional TTS, child prompt, requested hint and explicit Draft label. Used on lesson intro for Story Context and on activity screens for linked stages.
- `LessonCompleteScreen`: evidence narrative, reflection prompt, real attempt/evidence summary, non-mastery disclaimer and explicit child acknowledgement.
- `PilotProgressRepository.recordLessonStageMilestone`: persists only `story_context/acknowledged` and `learning_evidence/reviewed` using a reserved synthetic key in the existing session-scoped `activity_drafts` table.

## Persistence semantics
- No new Room entity, schema, version or migration.
- Synthetic key format: `__lesson_stage__:<lessonId>:<stageId>`.
- Draft type: `lesson_stage_milestone`; payload stores lesson, stage, milestone and timestamp.
- Does not create ActivityAttempt, CompletedActivity or mastery evidence.
- Session reset removes stage milestones with other session-scoped drafts.

## Existing learning components retained
- 10 renderer families, activity evaluator, feedback engine, adaptive support, skill evidence and local-first Room v5.
- 49 authored stage content records remain Draft; 14 slots still have no independent Activity.

## Verification boundary
Host/Domain/static checks are separate from Android compilation and runtime. The added Room instrumentation scenario is source-only until executed on an Android Runner.
