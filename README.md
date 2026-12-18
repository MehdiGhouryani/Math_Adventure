# Math Adventure

> **Architecture reset (2026-12-18):** The active development direction is Flutter/Dart + Flame, under [ADR-023](docs/architecture/adr/ADR-023-FLUTTER-FLAME-AI-FIRST-FA.md). Existing Kotlin runtime, data, curriculum, contracts and tests are preserved as the legacy reference. Do not extend legacy UI or author new lessons until architecture gates are passed. Start with [AGENTS.md](AGENTS.md) and the live checkpoint at the top of [IMPLEMENTATION.md](IMPLEMENTATION.md). Earlier P0–P8 guidance applies to the legacy baseline, except educational/safety invariants remain binding. No APK or emulator build without explicit owner authorization.

**Android source:** 0.37.0 · **Content release:** `world-1-0.37.0-draft-001`  
**Runtime:** 7 lessons · 41 activities · 49 stage records · 18 traced skills · 10 active renderer types (24 registered)  
**Preserved runtime:** Kotlin · Jetpack Compose · Room/SQLite · local-first  
**Target runtime:** Flutter · Dart · Flame · local-first (foundation seed)

Math Adventure is a child-first Grade 1 Android learning app. The active Pilot Pack is a development baseline, not an approved curriculum release.

## Current state
- Room schema is v5; preserve existing learner data and identifiers.
- Curriculum map contains 5 worlds, 25 sections and 52 skills.
- All active Pilot content remains Draft and requires source verification and educator review.
- Candidate lessons and Native QA previews are not part of the active Pilot Pack.
- Parent identity, authentication, backend, CMS and remote sync are outside the active MVP.

## AI handoff
AI coding agents must read [AGENTS.md](AGENTS.md) first, then [IMPLEMENTATION.md](IMPLEMENTATION.md) for current status and next action, and ADR-023 before foundation work. The [Grade 1 Implementation Playbook](docs/implementation/GRADE1_IMPLEMENTATION_PLAYBOOK_V0.1_FA.md) and P1/P2 guides are legacy/educational references, not the current implementation queue. The Playbook defines phase order and gates; it does not duplicate status. Do not create parallel handoff or status files.

## Flutter foundation
See [app/README.md](app/README.md), [ADR-023](docs/architecture/adr/ADR-023-FLUTTER-FLAME-AI-FIRST-FA.md) and the [foundation workflow](.github/workflows/flutter-foundation.yml). This is not the migrated product. See the live checkpoint for verified CI runs and outstanding browser and device checks.

## Repository map
| Path | Purpose |
|---|---|
| `app/` | Target Flutter runtime seed and test |
| `android/` | Preserved Kotlin runtime, canonical assets, Gradle and Android scripts |
| `contracts/` | Active JSON schemas |
| `scripts/` | Repository validators and focused tests |
| `docs/product/` | Product scope and source references |
| `docs/architecture/` | Architecture, ADRs, build guidance and technical detail |
| `docs/implementation/` | Grade 1 phased implementation plan and acceptance gates |
| `docs/design/` | UX, visual system, student language and accessibility |
| `docs/curriculum/` | Curriculum source trace, educator review and Draft candidates |
| `docs/quality/`, `docs/research/` | Quality gates and supporting evidence |
| `tools/content-studio/` | Local content authoring utility |
| `.github/workflows/` | Contracts CI and manual Android verification |

The canonical runtime Pilot Pack is `android/app/src/main/assets/pilot_pack_01.sample.json`; active schemas are in `contracts/`.

## Static validation
Install development dependencies:

```bash
python -m pip install -r requirements-dev.txt
```

Run relevant checks from the repository root:

```bash
python scripts/validate_android_build_policy.py
python scripts/validate_contracts.py
python scripts/validate_world1_stage_content.py
python scripts/test_stage_activity_order.py
python scripts/validate_student_text_density.py
python scripts/validate_grade1_curriculum_map.py
python scripts/test_android_doctor.py
python scripts/validate_android_foundation.py
python scripts/test_local_sqlite_migrations.py
python scripts/test_visual_assets.py
python scripts/validate_lesson_stage_maps.py
python scripts/validate_native_counting_preview.py
python -m unittest discover -s scripts/tests -p 'test_*.py' -v
(cd tools/content-studio && node --check app.js && node --test tests/*.test.js)
```

CI also runs additional focused content and accessibility validators; see [contracts.yml](.github/workflows/contracts.yml) for the complete current matrix. Run only the checks relevant to changed files during routine work.

## Android build and Emulator
**Manual verification only.** Do not build APK/AAB files or run the full Emulator suite during routine implementation. The Android workflow is dispatched manually; both build and instrumentation inputs default to `false`. Run these checks only when the project owner explicitly requests final verification.

Expected toolchain: JDK 17+, Android SDK Platform 37, Build Tools 36.0.0, AGP 9.3.3 and the pinned Gradle 9.7.0 distribution.

Owner-approved local build:

```bash
cd android
bash scripts/bootstrap-gradle-wrapper.sh
bash scripts/doctor.sh --require-sdk
./gradlew --no-daemon :app:testDebugUnitTest :app:lintDebug :app:lintRelease :app:compileDebugAndroidTestKotlin :app:assembleDebug :app:assembleRelease
```

Owner-approved Emulator test, with a compatible emulator running:

```bash
./gradlew --no-daemon :app:connectedDebugAndroidTest
```

Never commit machine-specific `local.properties`, SDK directories, secrets, signing keys or generated APK/AAB files.

## Project references
- [Architecture index](docs/architecture/README.md)
- [Design index](docs/design/README.md)
- [Curriculum index](docs/curriculum/README.md)
- [Product index](docs/product/README.md)
- [Contribution guidance](CONTRIBUTING.md)
