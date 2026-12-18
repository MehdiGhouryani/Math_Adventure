# Flutter runtime — architecture bootstrap
The target is Flutter/Dart + Flame (ADR-023). This is a technical seed, not a child-facing screen or a migrated lesson. Existing Kotlin/Room runtime remains at ../android.

SDK: see .flutter-version; Flutter ships Dart. On Linux/macOS with Flutter installed:
```sh
bash ../scripts/bootstrap_flutter.sh
flutter pub get --enforce-lockfile
flutter analyze
flutter test
flutter run -d chrome
```
Run from app/. The bootstrap generates only missing Android/Web platform directories from the pinned SDK into a temporary project, then copies them here. The checked-in platform sources and lock come from run 50391290194 (Flutter 3.50.0, Dart 3.14.0). Bootstrap restores untracked Gradle launchers and JAR from the SDK template. The app ID is temporary; no update of the existing installed app is implied. No APK/AAB build during routine work. Foundation CI runs on Flutter-path changes to main or manual dispatch; it checks analyze/test/Web build and archives evidence plus generated platform scaffolds. The workflow also captures browser screenshots and console output with scripts/flutter_web_smoke.py. It does not build APKs. Web is QA only. No legacy content or real child data loaded.

Execution gates: [Flutter Foundation A1/A2](../docs/architecture/build/FLUTTER_FOUNDATION_GATES_FA.md). CI separates dependency resolution, analysis, tests and web build; the public lock and scaffold are archived even if later steps fail. The temporary smoke shell uses Flutter widgets rather than the deprecated Material import; this is not a UI design decision.
