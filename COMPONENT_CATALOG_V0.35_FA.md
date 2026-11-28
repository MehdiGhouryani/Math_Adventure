# Component Catalog — v0.35.0

## Lesson journey and stage navigation
- `LessonStageProgress`: replaces the separate activity progress + seven-stage strip on the activity page. Shows seven semantic markers, current stage title, unscored Story/Evidence states, current stage activity ordinal and whole-lesson progress.
- Marker state distinguishes completed activity-backed stages, the current stage, and remaining stages; entry/evidence remain Milestone labels and do not create mastery or attempts.
- Story/Evidence and future unimplemented fallback states remain explicit in the status mapping.

## Guidance and focus
- `StageStoryCard`: collapsed by default on activity pages, with one-line prompt preview; full narrative, child prompt, TTS (where included) and optional stage hint open on demand. Story Context remains expanded on lesson introduction.
- `MascotGuide`: shorter guide panel with 52dp mascot artwork and concise contextual feedback.
- `AudioInstruction(compact=true)`: inline play/mute controls for activity pages; existing lifecycle cleanup, pause behavior and Persian TTS availability fallback are preserved.
- Fixed `Scaffold.bottomBar` remains the primary next/retry/hint action surface.

## Activity interaction affordances
- Counting objects: selected objects show tap-order numerals; semantics report the selected ordinal. Out-of-order unique selection, undo and reset remain unchanged.
- Number options: up to three answers use equal-width buttons at 60dp height. Larger option sets keep wrapped layout.
- Pattern choice: 64dp minimum visual cards, original leaf/star/heart vector glyphs for atomic shapes and numbered icon wells for composite answer IDs; answer IDs and evaluator response remain stable.
- `StoryChoiceBoard`: relation/operation symbols and visual selection states preserved.
- Activity Prompt content padding reduced to 14dp / 13dp vertical with 12dp spacing.

## QA prototype
- `06_Prototype/stage_ux_refresh_v0.35.html`: standalone demo of the compact journey, collapsible story, guide, count-order markers, Undo, answer gating, visual pattern choices and fixed bottom CTA.
- `06_Prototype/test_stage_ux_refresh_v035.py`: Playwright smoke/regression test; it does not represent Android Compose instrumentation.

## Coverage and release status
- 7 lessons; 49 stage records; 41 activities; 18 Skill IDs; 10 renderer families; Room v5.
- No new learning IDs, answer evaluator semantics or database migrations were introduced.
- Compose UI, Android compile, APK and device accessibility runtime remain unverified because Wrapper JAR and Android SDK are unavailable in the current environment.
