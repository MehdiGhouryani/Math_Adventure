#!/usr/bin/env bash
# Install and run the compiled AndroidJUnitRunner APKs directly over ADB.
# This avoids AGP/ddmlib device discovery on TCG-only GitHub-hosted runners.
set -Eeuo pipefail

: "\${ANDROID_EMULATOR_API_LEVEL:?ANDROID_EMULATOR_API_LEVEL must be set}"
: "\${ANDROID_EMULATOR_TARGET:?ANDROID_EMULATOR_TARGET must be set}"
: "\${ANDROID_EMULATOR_ARCH:?ANDROID_EMULATOR_ARCH must be set}"

ADB="\${ANDROID_HOME:-\${ANDROID_SDK_ROOT:-}}/platform-tools/adb"
if [[ ! -x "$ADB" ]]; then
  ADB="$(command -v adb || true)"
fi
if [[ -z "$ADB" || ! -x "$ADB" ]]; then
  echo "FAIL: adb executable is unavailable." >&2
  exit 1
fi

SCRIPT_DIR="$(cd "$(dirname "\${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
ANDROID_DIR="$REPO_ROOT/android"
APP_APK="$ANDROID_DIR/app/build/outputs/apk/debug/app-debug.apk"
TEST_APK="$ANDROID_DIR/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
REPORT_DIR="$ANDROID_DIR/app/build/reports/androidTests/manual"
REPORT_FILE="$REPORT_DIR/room-instrumentation.log"
TEST_COMPONENT="com.mathadventure.app.test/androidx.test.runner.AndroidJUnitRunner"
DEVICE="emulator-\${EMULATOR_PORT:-5554}"

mkdir -p "$REPORT_DIR"
: > "$REPORT_FILE"

if [[ ! -f "$APP_APK" || ! -f "$TEST_APK" ]]; then
  echo "FAIL: instrumentation APKs were not assembled before emulator startup." | tee -a "$REPORT_FILE" >&2
  echo "Expected: $APP_APK and $TEST_APK" | tee -a "$REPORT_FILE" >&2
  exit 1
fi

if ! timeout 60s "$ADB" -s "$DEVICE" wait-for-device; then
  echo "FAIL: adb did not make $DEVICE available within 60 seconds." | tee -a "$REPORT_FILE" >&2
  exit 1
fi

read_property() {
  local property="$1"
  timeout 20s "$ADB" -s "$DEVICE" shell getprop "$property" 2>/dev/null | tr -d '\r' || true
}

SDK_VERSION=""
BOOT_COMPLETED=""
for attempt in 1 2 3 4 5; do
  SDK_VERSION="$(read_property ro.build.version.sdk)"
  BOOT_COMPLETED="$(read_property sys.boot_completed)"
  printf 'Emulator preflight attempt %s: API=%s boot_completed=%s expected_api=%s\n' \
    "$attempt" "$SDK_VERSION" "$BOOT_COMPLETED" "$ANDROID_EMULATOR_API_LEVEL" | tee -a "$REPORT_FILE"
  if [[ "$SDK_VERSION" == "$ANDROID_EMULATOR_API_LEVEL" && "$BOOT_COMPLETED" == "1" ]]; then
    break
  fi
  sleep 5
done

if [[ "$SDK_VERSION" != "$ANDROID_EMULATOR_API_LEVEL" || "$BOOT_COMPLETED" != "1" ]]; then
  echo "FAIL: emulator properties did not become readable with the expected API and boot state." | tee -a "$REPORT_FILE" >&2
  exit 1
fi

echo "Installing debug application APK..." | tee -a "$REPORT_FILE"
"$ADB" -s "$DEVICE" install -r "$APP_APK" 2>&1 | tee -a "$REPORT_FILE"
echo "Installing AndroidTest APK..." | tee -a "$REPORT_FILE"
"$ADB" -s "$DEVICE" install -r -t "$TEST_APK" 2>&1 | tee -a "$REPORT_FILE"

echo "Running AndroidJUnitRunner component $TEST_COMPONENT ..." | tee -a "$REPORT_FILE"
set +e
timeout 1200s "$ADB" -s "$DEVICE" shell am instrument -w -r -e clearPackageData true "$TEST_COMPONENT" >> "$REPORT_FILE" 2>&1
INSTRUMENTATION_STATUS=$?
set -e
cat "$REPORT_FILE"

if [[ "$INSTRUMENTATION_STATUS" -ne 0 ]]; then
  echo "FAIL: adb instrumentation returned exit code $INSTRUMENTATION_STATUS." >&2
  exit "$INSTRUMENTATION_STATUS"
fi
if grep -q "FAILURES!!!" "$REPORT_FILE" || grep -q "INSTRUMENTATION_FAILED" "$REPORT_FILE"; then
  echo "FAIL: AndroidJUnitRunner reported failing instrumentation tests." >&2
  exit 1
fi

TEST_SUMMARY="$(grep -Eo 'OK \([0-9]+ tests?\)' "$REPORT_FILE" | tail -n 1 || true)"
if [[ -z "$TEST_SUMMARY" ]]; then
  echo "FAIL: AndroidJUnitRunner did not emit a successful test summary." >&2
  exit 1
fi

echo "ANDROID INSTRUMENTATION SUMMARY: $TEST_SUMMARY" | tee -a "$REPORT_FILE"
