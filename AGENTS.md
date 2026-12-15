# AI Agent Guide — Math Adventure

This is the repository's single instruction guide for AI coding agents. Read it and the root `IMPLEMENTATION.md` before starting work.

## How to start
1. Read `IMPLEMENTATION.md` for the current baseline, open work, evidence and next action.
2. Read `README.md` for the project overview and validation commands.
3. Open only the relevant specialist index: `docs/architecture/README.md`, `docs/curriculum/README.md`, `docs/design/README.md`, or `docs/product/README.md`.
4. Inspect the existing code and tests before proposing or changing anything.

Only `AGENTS.md` and `IMPLEMENTATION.md` are project-level AI control documents. Do not create extra AI handoff, roadmap, status or audit files unless the owner asks. Keep specialist source documents where they belong.

## Product baseline
- Native Android app: Kotlin, Jetpack Compose, Room/SQLite; local-first.
- Android source baseline: 0.37.0; active content release: `world-1-0.37.0-draft-001`.
- Runtime: 7 lessons, 41 activities, 49 stage records, 18 skills with activity trace, 10 renderer families.
- Curriculum model: 5 worlds, 25 sections, 52 skills.
- Room schema: v5.
- All active pilot content is Draft and requires qualified educator/source review. Technical CI success is not curriculum approval.
- Candidate lessons and native QA previews are not active Pilot content.

## Repository map
- `android/`: Android app, runtime assets, Gradle and Android scripts.
- `contracts/`: active JSON schemas.
- `scripts/`: repository validators and focused tests.
- `docs/product/`: product scope and source references.
- `docs/architecture/`: active architecture, ADRs, build/toolchain guidance and technical detail.
- `docs/design/`: UX, visual system, student-language and accessibility guidance.
- `docs/curriculum/`: source trace, active pack references, educator review and Draft candidates.
- `docs/quality/` and `docs/research/`: supporting quality and evidence references.
- `tools/content-studio/`: local content authoring utility.
- `.github/workflows/`: repository contracts CI and manual Android verification.

The canonical runtime Pilot Pack is `android/app/src/main/assets/pilot_pack_01.sample.json`. Active schemas live in `contracts/`.

## Scope and architecture
- Keep the MVP local-first. Do not add backend, cloud sync, remote identity, accounts, analytics, payments, CMS or parent portal without explicit product approval and an ADR.
- Reuse the current architecture and components. Avoid parallel implementations, speculative features, placeholder flows and unnecessary dependencies.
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
- Preserve existing Lesson/Activity/Skill IDs, canonical activity order, content release boundaries, Room schema v5, drafts, attempts, completion, progress, review isolation and resume behavior.
- Never delete or rewrite learner data to simplify UI or migrations.
- Any schema, persistence, evaluator, content-contract or release-boundary change needs a focused rationale and regression tests. Breaking changes also need an ADR and migration plan.
- Minimize child data. Never log personal data, raw learner content, credentials or secrets.

## Build and validation policy
- Routine implementation must not build, package, upload or attach APK/AAB files.
- Do not run Gradle `assemble*`, `bundle*`, full Emulator suites or release packaging until the owner explicitly requests final verification.
- Use focused static validators and relevant lightweight tests during implementation. Run only checks relevant to changed files.
- Android APK build and Emulator verification are manual GitHub Actions workflows. Both inputs default to `false`; never make them automatic.
- The repository contracts workflow may run on relevant source/content changes. It is not a substitute for Android runtime verification.
- Never delete, skip, weaken or loosen a failing test just to obtain a green result. Fix the behavior or justify a test correction.
- Report exactly what ran, the result and the commit SHA. Never claim a build, device test or educator review passed without evidence.

## Git and change hygiene
- Work on a task branch. Do not push directly to `main`, force-push or merge a PR without explicit owner approval.
- Keep commits focused and messages descriptive.
- Check references before deleting files. Remove confirmed obsolete/duplicate files; do not delete unique curriculum, source or design material merely because it is old.
- Keep comments short and logs concise, diagnostic and free of private data.
- Keep the root `IMPLEMENTATION.md` current. Do not duplicate its status in other files.

## Handoff format
After a meaningful task, update `IMPLEMENTATION.md` with only: baseline SHA, concise changes, relevant files, checks actually run, open risks and the next action.
