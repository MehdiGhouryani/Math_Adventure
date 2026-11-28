# QA Report — Math Adventure v0.16

## PASS
- Pure Kotlin domain checks: 9 evaluator cases + hint sequence.
- Contract validation: 3 pilot activities; 2 allowed renderer types; 52 unique skill IDs; 22 OpenAPI operations with resolved local refs; 30 backlog tasks with resolved dependencies.
- TOML parse: 19 libraries, 3 plugins, 12 version keys.
- JSON parse: OpenAPI-independent JSON contracts and Pilot Pack sample.
- Static Android checks: Manifest, Gradle catalog aliases, source wiring, Room entities/DAO signatures and instrumentation test presence.
- Shell syntax: doctor/test scripts.

## NOT RUN / BLOCKED
- Android Gradle sync/build: Gradle distribution download blocked by DNS/network (`services.gradle.org` could not resolve).
- Android SDK/adb/emulator: absent from this environment.
- Room Instrumentation: 4 scenarios implemented but not executed in this authoring environment; GitHub Actions now includes an Android Emulator job for them.
- APK and device behavior: not verified.

## Known limits
- Room DB is unencrypted; no user profile or cloud identity exists yet.
- Partial taps in CountSequence are transient.
- Wrong-answer feedback is transient; the attempt is durable.
- No mastery inference.
- No backend sync or retention/deletion flow yet.

## Acceptance to proceed
Run `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:app:connectedDebugAndroidTest` on a host with JDK 17, SDK 37, Build Tools 37, and network access; inspect generated Room schemas and verify the full Pilot flow on at least one small and one standard Android screen.
