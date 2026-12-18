# AI Agent Guide — Math Adventure

> **Architecture reset (2026-12-18):** The active development direction is Flutter/Dart + Flame, under [ADR-023](docs/architecture/adr/ADR-023-FLUTTER-FLAME-AI-FIRST-FA.md). Existing Kotlin runtime, data, curriculum, contracts and tests are preserved as the legacy reference. Do not extend legacy UI or author new lessons until architecture gates are passed. Use the live checkpoint at the top of IMPLEMENTATION.md. Earlier P0–P8 guidance applies to the legacy baseline, except educational/safety invariants remain binding. No APK or emulator build without explicit owner authorization.

This is the repository's single instruction guide for AI coding agents. Read it and the root `IMPLEMENTATION.md` before starting work.

## World 1 design lock
Owner-approved scope: only World 1. Read [World 1 design standard](docs/design/WORLD1_DESIGN_STANDARD_FA.md) and [baseline inventory](docs/design/WORLD1_ACTIVITY_BASELINE_FA.md) before any child-experience design. The 20-part specification and D01–D15 gates are binding. No lesson rewrite or production/bulk assets until WORLD1_DESIGN_LOCKED and owner approval. Neutral A1/A2 validation follows [Foundation gates](docs/architecture/build/FLUTTER_FOUNDATION_GATES_FA.md). Pre-production D01–D13 research and design specifications are the active work; neutral A1/A2 validation is a separate track, not a substitute. D14/D15 require technical evidence and owner acceptance before implementation. No numerical content quota: 400–500 was an example, not a target or limit. Design mockups and test assets are allowed during relevant design gates. Legacy regression repair is allowed without extending legacy content. Read [World Bible](docs/design/WORLD1_WORLD_BIBLE_FA.md) and [task map](docs/design/WORLD1_TASK_MAP_FA.md) before D04–D13; provisional design names/roles must not be treated as final assets. Read [pre-production curriculum](docs/design/WORLD1_CURRICULUM_PREPRODUCTION_FA.md) and [benchmark](docs/research/WORLD1_PREPRODUCTION_BENCHMARK_FA.md). Do not confuse approved design rules with completed individual activity specifications. Media: interactive Flame demos first, local video only where justified; passive viewing is not learning evidence.

Consult [visual design and M01 frames](docs/design/WORLD1_ART_BIBLE_FA.md) for D05–D13. Use [character sheets and speaking roles](docs/design/WORLD1_CHARACTER_BIBLE_FA.md) for D06–D13. Read [zone layouts and return states](docs/design/WORLD1_ENVIRONMENT_BIBLE_FA.md) before planning audio, mechanics or scene transitions. Mockups are design references only. Use the [D13 draft registry](docs/design/world1-d13/README.md) and its blocked release status in D14–D15. Read [D12 layouts and state paths](docs/design/world1-d12/README.md) before D13. Read [D11 unit and baseline specifications](docs/design/world1-d11/README.md) and [shared rules](docs/design/world1-d11/COMMON.md) before D12–D13. Read [stage specifications and unit order](docs/design/WORLD1_STAGE_SPEC_FA.md) before D11–D13. Read [learning path and evidence boundaries](docs/design/WORLD1_LEARNING_PATH_FA.md) before D10–D13. Read [mechanics and acceptance cases](docs/design/WORLD1_MECHANICS_BIBLE_FA.md) before D09–D13. Use [audio and media cues](docs/design/WORLD1_AUDIO_BIBLE_FA.md) for D08–D13 transitions, silent alternatives and playback boundaries. Use [interaction scenarios](docs/design/WORLD1_INTERACTIONS_FA.md) for child actions, feedback and tests, and [stage mapping](docs/design/WORLD1_STAGE_BRIDGE_FA.md) for legacy trace and gate deliverables. These proposals inform D04–D15. Do not treat example quantities, task rows or provisional mechanics as a final schema, migration or approval. Reconcile edits with the task map, World Bible and affected stage rows.

## Resuming without chat history
Fetch main and compare the live head with the checkpoint baseline and linked outputs. Inspect intervening changes before resuming. If interrupted, continue the first unfinished item using its recorded evidence. Never infer approval from a draft, a passing CI run or an older next-action note. Reconcile stale instructions against owner decisions and current files before acting.

## How to start
1. Read `IMPLEMENTATION.md` for the current baseline, open work, evidence and next action.
2. Read `README.md` and ADR-023 for the active Flutter architecture, validation commands and migration boundaries.
3. For legacy or curriculum reference, read `docs/implementation/GRADE1_IMPLEMENTATION_PLAYBOOK_V0.1_FA.md` for the approved Grade 1 phase sequence, research protocol and acceptance gates before implementation.
4. For any approved legacy P1 task, also read `docs/implementation/P1_EXECUTION_GUIDE_V0.1_FA.md`; it defines the AI two-pass pedagogical review (teacher perspective + adversarial reviewer), P1 gates and the concise final report.
5. For any approved legacy P2 task, also read `docs/implementation/P2_EXECUTION_GUIDE_V0.1_FA.md`; it defines the Runtime/content-tooling audit, P2.0–P2.8 sequence, technical boundaries and acceptance gate.
6. Open only the relevant specialist index: `docs/architecture/README.md`, `docs/curriculum/README.md`, `docs/design/README.md`, or `docs/product/README.md`.
7. Inspect the existing code and tests before proposing or changing anything.

Only `AGENTS.md` and `IMPLEMENTATION.md` are project-level AI control documents. Do not create extra AI handoff, roadmap, status or audit files unless the owner asks. Keep specialist source documents where they belong.

## Preserved legacy product baseline
- Native Android app: Kotlin, Jetpack Compose, Room/SQLite; local-first.
- Android source baseline: 0.37.0; active content release: `world-1-0.37.0-draft-001`.
- Runtime: 7 lessons, 41 activities, 49 stage records, 18 skills with activity trace, 10 renderer types used by the active Pilot Pack (the registry supports 24 renderer definitions).
- Curriculum model: 5 worlds, 25 sections, 52 skills.
- Room schema: v5.
- All active pilot content is Draft and requires qualified educator/source review. Technical CI success is not curriculum approval.
- Candidate lessons and native QA previews are not active Pilot content.

## Repository map
- `app/`: new Flutter runtime seed; Android/Web platforms generated with pinned SDK after validation.
- `android/`: preserved Kotlin runtime, canonical legacy assets, Gradle and tests.
- `contracts/`: active JSON schemas.
- `scripts/`: repository validators and focused tests.
- `docs/product/`: product scope and source references.
- `docs/architecture/`: active architecture, ADRs, build/toolchain guidance and technical detail.
- `docs/implementation/`: owner-approved Grade 1 phased implementation plan and acceptance gates.
- `docs/design/`: UX, visual system, student-language and accessibility guidance.
- `docs/curriculum/`: source trace, active pack references, educator review and Draft candidates.
- `docs/quality/` and `docs/research/`: supporting quality and evidence references.
- `tools/content-studio/`: local content authoring utility.
- `.github/workflows/`: repository contracts CI and manual Android verification.

The canonical runtime Pilot Pack is `android/app/src/main/assets/pilot_pack_01.sample.json`. Active schemas live in `contracts/`.

## Legacy Android code navigation

Android source root: `android/app/src/main/java/com/mathadventure/app/`.

| Area | Location | Responsibility |
|---|---|---|
| App entry | `MainActivity.kt`, `MathAdventureApplication.kt` | Activity and application setup |
| Domain | `core/learning/` | Evaluators, interaction state, learning engines, skill evidence and renderer registry |
| Content data | `data/content/` | JSON models, parsing/validation, Pilot Pack and Skill Graph repositories |
| Local persistence | `data/local/` | Room database, entities, DAOs and schema/migrations |
| Progress data | `data/progress/` | Session, attempt, completion, review and evidence persistence |
| Presentation | `presentation/pilot/` | ViewModel, UI state and session observation |
| Navigation/screens | `ui/` (root), `ui/navigation/`, `ui/screens/` | `MathAdventureApp.kt` and navigation are in the root UI package; the root `ui/` folder also contains many boards and vertical-slice screens, while `ui/screens/` holds selected top-level screens |
| Activity UI | `ui/activities/`, `ui/components/`, `ui/theme/` | Renderer source files, reusable Compose components and design tokens |

Important layout note: source directories and Kotlin package declarations are not always identical. Some files under `ui/activities/`, `ui/navigation/` and `ui/screens/` declare `com.mathadventure.app.ui`; follow the actual package declaration and imports rather than assuming the directory determines the package. Many Native QA vertical-slice screens are in the root `ui/` directory and are not automatically part of the active Pilot Pack.

Runtime assets:
- `android/app/src/main/assets/pilot_pack_01.sample.json` — active Pilot Pack.
- `android/app/src/main/assets/grade1_curriculum_map.v1.json` — curriculum map.
- `android/app/src/main/assets/grade1_skill_graph.v1.sample.json` — Skill Graph.

Contracts are under `contracts/`. JVM tests are under `android/app/src/test/`; device/instrumentation tests are under `android/app/src/androidTest/`. Repository and content validators are under `scripts/`.

For an implementation task, trace the existing flow end-to-end before editing: asset/contract → repository/validator → domain or ViewModel → navigation/screen/renderer → progress repository/Room → relevant unit or instrumentation tests. Prefer extending the existing owner of a behavior over adding a parallel class or renderer.

## Scope and architecture
- Keep the MVP local-first. Do not add backend, cloud sync, remote identity, accounts, analytics, payments, CMS or parent portal without explicit product approval and an ADR.
- For active work follow ADR-023; reuse domain semantics, contracts and fixtures rather than duplicate production paths. Avoid speculative features, unnecessary dependencies and parallel active runtimes.
- Do not expand Runtime content just because a Candidate or QA preview exists.
- Keep changes small, coherent and traceable to a concrete task.

## UX and child safety
- One clear learning goal and one primary action per screen.
- Prefer visual demonstration and meaningful interaction over long instructions or repeated multiple-choice screens.
- Child-facing Persian must be short, concrete, calm and age-appropriate.
- Feedback is kind, specific and actionable. No shame, punishment, timers, pressure, forced streaks or manipulative rewards.
- Preserve RTL, correct math direction, 320dp layouts, large fonts, TalkBack semantics, minimum 48dp touch targets, reduced motion and non-drag alternatives.
- Physical-only textbook activities must not be replaced by fake digital scoring or evidence.

## Curriculum and source integrity
- Never invent textbook pages, learning objectives, answer keys, source claims, licenses or educator approval.
- Keep source trace, objective, skill, prompt, expected answer, hints and feedback aligned.
- Preserve the canonical seven-stage progression unless an educator-approved decision authorizes a change.
- Keep Candidate lessons and QA previews outside the active Pilot Pack, student navigation, progress and review flows until their release gate is approved.
- Do not infer mastery from attempts or add automatic mastery labels, percentages, scores, locks or retry caps.

## Data and architecture safety
- Preserve existing Lesson/Activity/Skill IDs, canonical activity order, content release boundaries, legacy Room schema v5 (until approved migration), drafts, attempts, completion, progress, review isolation and resume behavior.
- Never delete or rewrite learner data to simplify UI or migrations.
- Any schema, persistence, evaluator, content-contract or release-boundary change needs a focused rationale and regression tests. Breaking changes also need an ADR and migration plan.
- Minimize child data. Never log personal data, raw learner content, credentials or secrets.

## Build and validation policy
- Flutter foundation: run focused analyze/unit/widget tests and Web preview smoke (path-filtered push CI or manual dispatch); no APK/AAB or full emulator before owner approval. Do not report a resolved toolchain or lockfile until observed.
- Routine implementation must not build, package, upload or attach APK/AAB files.
- Owner decision (2026-12-16): P0 implementation work is complete for continued development; full Android Build/Lint/Domain JUnit, Emulator instrumentation and APK generation are deferred to P8 final release verification. Do not run Gradle `assemble*`, `bundle*`, full Emulator suites or release packaging before P8 unless the owner explicitly asks earlier.
- Use focused static validators and relevant lightweight tests during implementation. Run only checks relevant to changed files.
- Android APK build and Emulator verification are manual GitHub Actions workflows. Both inputs default to `false`; never make them automatic.
- The repository contracts workflow may run on relevant source/content changes. It is not a substitute for Android runtime verification.
- Never delete, skip, weaken or loosen a failing test just to obtain a green result. Fix the behavior or justify a test correction.
- Report exactly what ran, the result and the commit SHA. Never claim a build, device test or human educator review passed without evidence. An AI pedagogical review must be labeled `AI_PEDAGOGICAL_REVIEW`, not human educator approval.

## Git and change hygiene
- Work directly on `main` for all implementation and documentation tasks. Do not create task branches or PRs unless the owner explicitly requests an exception.
- Before each task and before each commit, fetch and verify the latest `main` HEAD. Preserve concurrent work; if `main` moves, reconcile the new commits before continuing.
- Make small, focused, descriptive commits directly on `main`.
- Never force-push, rewrite shared history, reset or delete the shared `main` branch. Do not merge PRs unless the owner explicitly approves.
- If direct writes to `main` are blocked by permissions or repository rules, stop and report the blocker; do not silently switch to a task branch or PR.
- Check references before deleting files. Remove confirmed obsolete/duplicate files; do not delete unique curriculum, source or design material merely because it is old.
- Keep comments short and logs concise, diagnostic and free of private data.
- Keep the root `IMPLEMENTATION.md` current. Do not duplicate its status in other files.

## Document authority

- ADR-023 supersedes legacy platform decisions for new development; earlier P-phase documents remain educational and historical reference, not an active task queue during A0–A2.

- Root `IMPLEMENTATION.md` is the only current project-status and next-action record.
- `docs/implementation/GRADE1_IMPLEMENTATION_PLAYBOOK_V0.1_FA.md` is the owner-requested, phased Grade 1 implementation plan; it is not a status dashboard or permission to skip phase gates.
- `docs/implementation/P1_EXECUTION_GUIDE_V0.1_FA.md` is the detailed execution contract for P1. The owner approved `docs/product/references/C105_PAGE_GUIDE_FA.md` as the working textbook reference. P0 implementation is accepted as complete for continued development; full Android verification is deferred to P8 and is not a blocker for P2. P1 must complete the AI two-pass pedagogical review and concise `docs/implementation/P1_FINAL_REPORT_FA.md` before P2 starts.
- `docs/implementation/P2_EXECUTION_GUIDE_V0.1_FA.md` is the detailed execution contract for P2. Consult the P2 final report for prior execution and remaining verification. It is infrastructure work, not bulk lesson production. Preserve Room v5, local-first scope and the P8 Android Build/Emulator/APK deferral.
- `docs/research/LEARNING_SCIENCE_EVIDENCE_REGISTER_FA.md` stores research evidence and limitations; do not present vendor claims as independent efficacy evidence.
- `docs/curriculum/production/GRADE1_COMPLETION_READINESS_V0.4_FA.md` is the current curriculum/source-readiness baseline; older versioned audits are supporting evidence, not automatically current truth.
- `CHANGELOG.md` and Git history are historical records, not active task queues. Do not read the full changelog unless historical context is required.
- `docs/architecture/implementation/backlog/IMPLEMENTATION_BACKLOG.csv` is a detailed task catalogue, not the current priority order.

## Handoff format
Replace the live checkpoint in place after each meaningful task, including partial work. Record the last completed item, first unfinished item and its exit criteria. Keep independent checks separate from the single next action. Update `IMPLEMENTATION.md` with only: baseline SHA, concise changes, relevant files, checks actually run, open risks and the next action.
