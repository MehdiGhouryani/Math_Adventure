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
Run from app/. The bootstrap generates only missing Android/Web platform directories from the pinned SDK into a temporary project, then copies them here. Review and commit generated platform files and the real pubspec.lock after the first successful resolution. The app ID is temporary; no update of the existing installed app is implied. No APK/AAB build during routine work. Manual workflow can exercise Web smoke and archive evidence. Web is QA only. No legacy content or real child data loaded.
