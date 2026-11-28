# Component Catalog — v0.32.0

## Shared Lesson Experience حفظ‌شده

`LessonStageScaffold`, `LessonHeader`, `LessonProgress`, `MascotGuide`, `AudioInstruction`, `ReplayAudioButton`, `HintPanel`, `FeedbackPanel`, `AccessibleChoice`, `PrimaryAction`, `RetryAction`, `PauseResumeControls`, `StageResult`, `SkillEvidenceCard`, `EvidenceCapture`.

## خانواده‌های فعالیت

- Counting: `CountingBoard`, `CountableToken`, `CountedTray`, `FiveFrame`, `FingerModel`, `QuantitySymbolMatcher`.
- Pairing: `PairingBoard`, `PairItem`, `PairConnector`.
- Tally/Data: `TallyBoard`, `DataGrid`, `CategorySortingBoard`.
- Combine/Remove: `ObjectManipulationBoard`, `ObjectGroup`, `MovableToken`, `CombineGroupsBoard`, `RemoveObjectsBoard`, `UndoAction`, `ResetAction`.
- Geometry: `ShapeSorter`, `ShapeBuilderGrid`, `ShapeFeatureHighlighter`, `ShapeComponentCounter`.
- Pattern: `PatternStrip`, `PatternChoiceBoard`, `RepeatUnitHighlighter`.
- Number: `NumberPath`, `NumberNeighborBoard`, `OneMoreOneLessBoard`.

## v0.31 additions

- `DataSortingEngine` + `DataSortingState` + `DataSortingSnapshot`: Domain state for multi-item sorting and undo history.
- Multi-item `CategorySortingBoard`: Tap-to-select item, tap-to-target category, reassign, counters, undo/reset, final submit.
- `CategoryAssignments`: domain response/expected-answer type persisted with attempts.
- `ActivityInteractionStateMachine`: explicit lifecycle states for active interaction.
- Stage metadata: activity/skill links, interaction/completion mode, evidence note, runtime status.
- Lesson completion Evidence summary: counts existing attempts/correct responses/hints per Skill ID; explicitly not Mastery.

وجود کامپوننت در Catalog به معنی اجرای Runtime یا تأیید آموزگار نیست؛ وضعیت هر Stage در ماتریس جداگانه آمده است.

## StageStoryCard (v0.32)

- نمایش Hook، روایت، دعوت به عمل و Hint درخواستی از LessonStageContent.
- متن صوتی اختیاری از AudioInstruction موجود استفاده می‌کند.
- برچسب Draft/نیازمند بازبینی آموزگار در UI نمایش داده می‌شود.
- محتوای هر هفت Stage در Lesson Intro پیش‌نمایش می‌شود؛ وضعیت Activity مستقل همچنان جداگانه و صریح نشان داده می‌شود.
