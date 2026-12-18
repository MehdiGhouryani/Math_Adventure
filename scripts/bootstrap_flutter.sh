#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
app="$root/app"
expected="$(tr -d '[:space:]' < "$app/.flutter-version")"
command -v flutter >/dev/null || { echo "[flutter] SDK missing: $expected" >&2; exit 1; }
actual="$(flutter --version --machine | python3 -c 'import json,sys; print(json.load(sys.stdin)["frameworkVersion"])')"
[[ "$actual" == "$expected" ]] || { echo "[flutter] expected=$expected actual=$actual" >&2; exit 1; }
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
flutter create --no-pub --platforms=android,web --org com.mathadventure --project-name math_adventure "$tmp/math_adventure"
for platform in android web; do
  if [[ ! -e "$app/$platform" ]]; then
    cp -R "$tmp/math_adventure/$platform" "$app/$platform"
    echo "[flutter] generated=$platform"
  else
    echo "[flutter] preserved=$platform"
  fi
done
# The repository excludes wrapper binaries for the new app. Restore the
# matching launchers and JAR locally without changing the reviewed platform.
for rel in gradlew gradlew.bat gradle/wrapper/gradle-wrapper.jar; do
  if [[ ! -e "$app/android/$rel" && -f "$tmp/math_adventure/android/$rel" ]]; then
    mkdir -p "$(dirname "$app/android/$rel")"
    cp -p "$tmp/math_adventure/android/$rel" "$app/android/$rel"
  fi
done
echo "[flutter] bootstrap sdk=$actual"
