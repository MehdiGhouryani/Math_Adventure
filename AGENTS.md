# AI Agent Operating Rules

This file is mandatory for every AI coding agent working in this repository. Read it before changing code.

## Mission
Complete Math Adventure as a reliable, polished, child-first Grade 1 learning app. Prefer finished, coherent product flows over isolated demos, speculative features, or long status reports.

## Build and output policy
- Do not build, package, upload, or attach APK/AAB outputs during ordinary implementation.
- Do not run Gradle `assemble*`, `bundle*`, full Emulator suites, or release packaging after every change.
- Use focused static validators and relevant lightweight tests while implementing.
- Keep `scripts/validate_android_build_policy.py` passing; it prevents accidental automatic APK or Emulator runs.
- Android build and Emulator verification are manual GitHub Actions workflows. Dispatch them only when the project owner asks, or at an explicitly approved release gate.
- Both manual workflow inputs default to false. Never change these defaults to automatic.
- A build required internally by an explicitly requested Emulator run is allowed; do not publish it as an APK artifact.
- Never commit generated build outputs, local SDK files, secrets, signing keys, or machine-specific configuration.

## Product and scope
- The active MVP is local-first Android: Kotlin, Jetpack Compose, Room/SQLite.
- Do not add backend, cloud sync, remote identity, accounts, analytics, payments, CMS, or parent portal without explicit product approval and an ADR.
- Complete the active user journey before expanding scope. Avoid speculative features and parallel prototype screens.
- Keep child-facing language Persian, short, concrete, encouraging, and appropriate for early readers.

## UX and learning experience
- Every screen has one clear learning goal and one primary action.
- Prefer visual demonstration and meaningful manipulation over long text or repeated multiple-choice screens.
- Keep story, instructions, hints, feedback, and progress visually distinct; reveal optional detail progressively.
- Feedback is brief, kind, specific, and actionable. Never shame, punish, rush, or pressure a child.
- Gamification must reinforce learning: purposeful missions, character guidance, discovery, visible progress, and restrained celebration. Decoration alone is not gameplay.
- Support RTL, correct math direction, 320dp layouts, large fonts, TalkBack semantics, minimum 48dp touch targets, reduced motion, and non-drag alternatives.

## Curriculum and content integrity
- Treat all current Pilot and Candidate curriculum as draft until an educator approves it.
- Do not invent textbook page references, learning objectives, answer keys, source claims, or educator approval.
- Keep source trace, activity objective, skill, prompt, expected answer, hints, and feedback aligned.
- Preserve the canonical 7-stage progression unless an educator-approved curriculum decision authorizes a change.
- Candidate lessons and QA previews must remain outside the active Pilot Pack and student navigation until their release gate is approved.
- Do not turn physical-only activities into fake digital scoring or evidence.

## Data and architecture safety
- Preserve existing Lesson/Activity/Skill IDs, canonical activity order, content release boundaries, Room schema v5, saved drafts, attempts, completion, progress, review isolation, and resume behavior.
- Never rewrite or delete learner data to simplify a UI or migration.
- Any schema, persistence, evaluation, content-contract, or release-boundary change requires focused regression tests and an explicit rationale; breaking changes also require an ADR and migration plan.
- Do not infer mastery from attempts or add automatic mastery labels, scores, locks, or retry caps.

## Engineering discipline
- Inspect the existing implementation and reuse established components before creating new ones.
- Make small, coherent changes with clear ownership. Split oversized files only when it improves separation of responsibilities; avoid broad rewrites.
- Do not add duplicate renderers, parallel sources of truth, dead code, placeholder behavior, or unverified assets.
- Never delete, weaken, skip, or loosen a failing test just to obtain a green result. Fix the behavior or document a justified test correction.
- Run only checks relevant to the changed area; report exactly what ran and on which SHA.
- Do not claim a test, build, device check, or educator review passed without direct evidence.

## Git and handoff
- Work on a task branch; do not push directly to `main`, force-push, or merge a PR without owner approval.
- Keep commits focused and messages descriptive.
- Before starting, read `IMPLEMENTATION.md` and the relevant plan/audit sections.
- After each meaningful batch, update the concise status, completed items, blockers, evidence, and next action in `IMPLEMENTATION.md`.
- Keep documentation concise. Do not duplicate long historical logs; link to the canonical specialist documents.
- If blocked by missing source material, educator judgment, product policy, or a destructive decision, stop that part and record the exact decision needed.
