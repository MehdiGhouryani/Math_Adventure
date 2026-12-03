# Math Adventure

**Android source:** 0.37.0 · **Content release:** world-1-0.37.0-draft-001  
**Scope:** World 1 · 7 lessons · 41 activities · 18 pilot skills · 10 renderer families · 49 stage records  
**Release status:** MVP release candidate validation in progress. Curriculum content remains draft and requires educator review; Android release hardening and Emulator validation are enforced in CI.

Math Adventure is a local-first, child-first Android learning experience. The MVP uses Kotlin, Jetpack Compose and Room/SQLite. The active product scope prioritizes the learning and activity engines; parent identity, authentication, remote APIs, PostgreSQL and sync are deferred.

## Current state

- StageMap is the canonical source for activity order within each lesson. The v0.37 repository resolves activities by the seven-stage map rather than relying on raw JSON array order.
- Room schema v5, existing skill/activity identifiers and evaluation rules are preserved.
- The student experience uses short, visual-first cues. Full instructions and accessible descriptions remain available through semantics and optional speech.
- All 49 authored stage records and the pilot learning content remain draft_requires_educator_review; they are not approved curriculum.
- The source Skill Graph cycle MA-G1-CNT-006 ↔ MA-G1-NUM-008 is deliberately retained for specialist review.
- Android SDK setup, the official Gradle Wrapper JAR checksum, and the CI environment doctor now pass. Toolchain resolution is now pinned to the published AGP 9.3.3 / Gradle 9.7.0 combination. The Android GitHub Actions workflow runs JUnit, Android Lint, Debug APK, minified/shrunk unsigned Release APK, and Room/Compose instrumentation on an Android Emulator. A successful build does not imply curriculum approval or Play signing readiness.

See [Project state](docs/status/PROJECT_STATE.md), [Current backlog](docs/status/CURRENT_BACKLOG.md), and [Latest QA/build report](docs/status/LATEST_QA_AND_BUILD_REPORT.md).

### Project tracking and phase authority

- `docs/status/CURRENT_BACKLOG.md` is the single prioritized queue for active work.
- `docs/architecture/implementation/LOCAL_FIRST_ROADMAP.md` tracks technical gates M0–M7.
- `docs/curriculum/production/GRADE1_EXECUTION_ROADMAP_V0.1_FA.md` tracks curriculum phases 0–8; its section/skill CSVs record authoring status.
- `docs/status/PROJECT_STATE.md` records implemented product state; `LATEST_QA_AND_BUILD_REPORT.md` records evidence tied to exact commits and CI runs.
- The architecture implementation CSV is a detailed legacy task catalog; use CURRENT_BACKLOG for current priority and status. Engagement tasks remain a subordinate feature backlog.


## Repository layout

| Path | Purpose |
|---|---|
| android/ | Native Android application, Gradle configuration, runtime assets and Android-specific scripts |
| contracts/ | Active JSON schemas: activity and lesson-stage-map |
| docs/product/ | MA-00, MA-01, MA-02, source coverage and product references |
| docs/design/ | MA-03/MA-04, student text guidance, design references and required visual source assets |
| docs/architecture/ | MA-05, ADRs, active policies, build guidance and implementation planning |
| docs/curriculum/ | World 1 content book, stage maps, traceability matrices and content production; Grade 2 reference is future-only |
| docs/status/ | Current backlog, factual project state and latest QA/build evidence |
| docs/quality/ | Product-quality remediation plan and quality gates |
| docs/research/ | Learning-science evidence register and research decisions |
| scripts/ | Repository contract, curriculum, Android static and asset validation tools |
| .github/workflows/ | Android build and repository contract CI |

The Android runtime Pilot Pack is stored once at android/app/src/main/assets/pilot_pack_01.sample.json. This is the canonical data file packaged by the app; it is not duplicated under contracts/ or documentation snapshots.

## Validation

Install development dependencies:

```bash
python -m pip install -r requirements-dev.txt
```

Run the repository checks from the repository root:

```bash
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
```

The canonical Android Pilot Pack and curriculum JSON assets are under android/app/src/main/assets/. The active schemas are under contracts/.

## Android build

See [Android build guide](docs/architecture/build/BUILD_GUIDE_FA.md) and [toolchain baseline](docs/architecture/build/TOOLCHAIN_BASELINE.md).

Expected toolchain: JDK 17+, Android SDK Platform 37, Build Tools 36.0.0, AGP 9.3.3 and the pinned Gradle 9.7.0 distribution. The wrapper bootstrap script downloads only the official JAR and verifies its SHA-256 before installing it.

From the repository root:

```bash
cd android
bash scripts/bootstrap-gradle-wrapper.sh
bash scripts/doctor.sh --require-sdk
./gradlew --no-daemon :app:testDebugUnitTest :app:lintDebug :app:lintRelease :app:compileDebugAndroidTestKotlin :app:assembleDebug :app:assembleRelease
```

Room and Compose instrumentation is executed in CI on an API 30, x86_64 Android Emulator using the `default` system-image target. For a local run, start a compatible emulator, then execute:

```bash
./gradlew --no-daemon :app:connectedDebugAndroidTest
```

Do not commit machine-specific local.properties, SDK directories, secrets, fabricated wrapper artifacts or generated APKs. A static Python/domain check is not a substitute for a full Gradle/Compose build or device runtime verification.

## Contribution and project decisions

Read [CONTRIBUTING.md](CONTRIBUTING.md), the [architecture decision register](docs/architecture/adr/ADR_REGISTER_FA.md), and [technical decision sign-off](docs/architecture/TECHNICAL_DECISION_SIGNOFF_FA.md) before changing product architecture. The [implementation backlog](docs/architecture/implementation/backlog/IMPLEMENTATION_BACKLOG.csv) is the detailed execution source; the short, prioritized view is maintained in [CURRENT_BACKLOG.md](docs/status/CURRENT_BACKLOG.md).
