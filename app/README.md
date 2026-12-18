# Flutter runtime — architecture bootstrap
The target is Flutter/Dart + Flame (ADR-023). This is a technical seed, not a child-facing screen or a migrated lesson. Existing Kotlin/Room runtime remains at ../android.

SDK: see .flutter-version; Flutter ships Dart. On Linux/macOS with Flutter installed:
```sh
bash ../scripts/bootstrap_flutter.sh
flutter pub get
flutter analyze
flutter test
flutter run -d chrome
```
Run from app/. The bootstrap generates only missing Android/Web platform directories from the pinned SDK into a temporary project, then copies them here. Review and commit generated platform files and the real pubspec.lock after the first successful resolution. The app ID is temporary; no update of the existing installed app is implied. No APK/AAB build during routine work. Foundation CI runs on Flutter-path changes to main or manual dispatch; it checks analyze/test/Web smoke and archives evidence plus generated platform scaffolds. It does not build APKs. Web is QA only. No legacy content or real child data loaded.

Execution gates: [Flutter Foundation A1/A2](../docs/architecture/build/FLUTTER_FOUNDATION_GATES_FA.md). CI separates dependency resolution, analysis, tests and web build; the public lock and scaffold are archived even if later steps fail. The temporary smoke shell uses Flutter widgets rather than the deprecated Material import; this is not a UI design decision.
