# Component Catalog — v0.34.0

## 1. Stage Activity Coverage
- `ActivityPromptRenderer`: all 10 registered renderer families remain in use; 14 additional Activity records bind previously unlinked learning stages to existing families.
- Counting: `CountSequence` / `CountTotal` are reused for one-to-one counting, total cardinality and numeric-symbol matching.
- Pattern: `PatternChoiceBoard` now accepts optional `answerLabels: Map<String, String>` and a stage-specific `questionFa`; stable IDs remain the evaluator response.
- Comparison: `PairingBoard`, `CompareSets` and `StoryChoiceBoard` support visual/set comparison and the equality/inequality symbol bridge.
- Number path: `NumberPathBoard` supports before/after selections for three stage contexts.
- Combine: `CombineGroupsBoard` reused for transfer of quantity decomposition/composition.
- Story symbols: `StoryChoiceBoard` maps `combine`, `remove`, `equal`, `not_equal`, `greater_than` and `less_than` to visible symbols while preserving Persian labels and stable option IDs.

## 2. Stage milestones retained
- `StageStoryCard`: Hook, narrative, optional TTS, child prompt, requested hint and Draft label.
- `LessonCompleteScreen`: evidence narrative, reflection prompt, attempt/evidence summary, non-mastery disclaimer and explicit child acknowledgement.
- `PilotProgressRepository.recordLessonStageMilestone`: session-scoped Story Context and Learning Evidence acknowledgment in the existing `activity_drafts` table.

## 3. Coverage counts
- 7 lessons; 49 stage records.
- 41 registered Activity records; 35 of 35 activity-required learning stages link one or more activities.
- 7 Story Context and 7 Learning Evidence slots remain milestone-only and unscored.
- 18 pilot Skill IDs; 10 renderer families; Room v5.

## 4. Verification boundary
Contract, mapping, host/domain, local SQLite, assets and prototype checks pass. Two Compose test cases for Persian pattern labels and relation symbols were added but not executed. Android compilation, instrumentation and runtime are not verified because the official Wrapper JAR and Android SDK environment are missing. All content remains Draft for educator review.
