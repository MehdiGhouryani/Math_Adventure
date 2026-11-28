# Math Adventure — Android Native / Grade 1

**Current source release: v0.36.0** · **Scope: World 1 / 7 lessons / 41 activities / 49 stages** · **Release state: NOT READY — Android Build/Runtime blocked; lesson/visual content is still educator-review Draft**

## Baseline and scope

This release continues from the integrity-checked `MathAdventure_v0.35.0.zip`. The project remains limited to World 1: five sections, seven lessons, 41 activities, 18 pilot skills and 10 renderer families. Room v5 schema/migrations, skill IDs, activity IDs and evaluation rules are preserved. World 2–5 remain out of scope.

## v0.36 — Visual-first, low-text Grade 1 UX

The main design decision is that a first-grade learner should not need to read a paragraph to begin an activity. The first three learning stages are now image-led and rely on one short visual cue, while the complete source instruction remains available to assistive technology and optional text-to-speech.

- Lesson entry now uses one large lesson-specific scene, one short invitation and one primary action (`شروع بازی!`). The long objective card, seven-stage text outline, activity count and draft/technical status labels are removed from the child-facing entry screen.
- Seven lesson scenes plus one celebration/fallback scene were added as 512×512 WebP Android resources. The source storyboard, crop sheet, usage notes and asset register are retained under `04_Visual_Assets/Generated_Stage_Scenes_2026-11-28/`.
- Hands-on and visual-representation activity screens show the matching scene before the interactive task. The short prompt cue is visual (e.g. touch, look, continue the pattern); lengthy wording is not repeated above the task.
- The full instruction remains available through icon-only Text-to-Speech controls. Accessible names and longer semantic descriptions remain available; this is not a removal of the full instruction from the content model. Early-stage incorrect feedback and adaptive hints are compact by default, with detailed strategy opened on request.
- Repetitive story text is hidden by default and expands only when requested. Student-facing progress is a compact seven-marker journey; non-scored Story/Evidence/independent-stage states remain represented in accessibility semantics.
- Technical evidence IDs are no longer placed in the learner's activity screen. Evidence collection and persistence are unchanged.
- Early-stage incorrect feedback is reduced to a short cue; the detailed explanation/strategy opens only on request. Correct feedback is visually compact.
- Added `scripts/validate_student_text_density.py` and a standalone browser prototype `06_Prototype/visual_first_student_v0.36.html` with test/screenshots. This prototype is not Android runtime evidence.

## Prior milestones

- v0.35: compact stage navigation, pattern/number choice improvements, order-independent counting feedback and fixed CTA.
- v0.34: 14 activities added; all 35 activity-backed learning stages linked, with seven Story and seven Evidence milestones remaining unscored.
- v0.33: persistent Story Context acknowledgement and Learning Evidence review milestones in existing Room v5 session drafts.
- v0.32: authored Persian content for all 49 stage slots, all still marked Draft for educator review.
- v0.31: stage traceability, multi-item data sorting, interaction state and persistence improvements.

## Test and release status

PASS checks: contracts (41 activities / 49 stage slots / 35 required activity links), curriculum map, stage maps/content, student text-density/visual-first checks, Android foundation static checks, local SQLite migrations, visual assets (11 core illustrations + 8 stage scenes), Domain/Interaction engines, Android Doctor suite (5/5), counting prototype, v0.35 stage UX prototype and v0.36 visual-first browser prototype. Pilot Pack JSON parses successfully.

Android Build is **BLOCKED**: JDK 21 and pinned Gradle 9.8.2 distribution checksum pass, but the official Gradle Wrapper JAR is absent and `ANDROID_HOME`/`ANDROID_SDK_ROOT` is unset. SDK Platform 37 is not verified in this environment. No Android compile, `assembleDebug`, APK, installation, Emulator run, Compose/Room instrumentation or accessibility runtime test is claimed.

All 49 stage content records and the new scene art are Draft and require educator review. Browser prototype checks/screenshots do not verify Android Compose rendering or child usability. The skill graph cycle `MA-G1-CNT-006 ↔ MA-G1-NUM-008` remains flagged for specialist review rather than being silently altered.

## Build

Follow `BUILD_ON_WINDOWS_AND_LINUX_V0.31_FA.md` (toolchain instructions remain applicable; readiness is rechecked per release). Wrapper bootstrap verifies the official JAR checksum and refuses unknown bytes. Do not add machine-specific `local.properties`, SDK folders, fabricated Wrapper/APK files or secrets to source control.

## Reports

- `UI_UX_REVIEW_V0.36_FA.md`
- `STUDENT_TEXT_REDUCTION_GUIDE_V0.36_FA.md`
- `IMPLEMENTATION_STATUS_V0.36_FA.md`
- `QA_REPORT_V0.36_FA.md`
- `ANDROID_BUILD_REPORT_V0.36_FA.md`
- `ANDROID_RUNTIME_REPORT_V0.36_FA.md`
- `COMPONENT_CATALOG_V0.36_FA.md`
- `ACCESSIBILITY_REPORT_V0.36_FA.md`
- `DEVICE_RESPONSIVENESS_REPORT_V0.36_FA.md`
- `UPDATED_BACKLOG_V0.36_FA.md`
- `STAGE_SCENE_ASSET_REGISTER_V0.36_FA.csv`
- `PROJECT_STATE_FA.md`
