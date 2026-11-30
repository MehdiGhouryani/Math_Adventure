#!/usr/bin/env bash
# Install and run the compiled AndroidJUnitRunner APKs directly over ADB.
# This avoids AGP/ddmlib device discovery on TCG-only GitHub-hosted runners.
set -Eeuo pipefail

: "${ANDROID_EMULATOR_API_LEVEL:?ANDROID_EMULATOR_API_LEVEL must be set}"
: "${ANDROID_EMULATOR_TARGET:?ANDROID_EMULATOR_TARGET must be set}"
: "${ANDROID_EMULATOR_ARCH:?ANDROID_EMULATOR_ARCH must be set}"

ADB="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}/platform-tools/adb"
if [[ ! -x "$ADB" ]]; then
  ADB="$(command -v adb || true)"
fi
if [[ -z "$ADB" || ! -x "$ADB" ]]; then
  echo "FAIL: adb executable is unavailable." >&2
  exit 1
fi

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
ANDROID_DIR="$REPO_ROOT/android"
APP_APK="$ANDROID_DIR/app/build/outputs/apk/debug/app-debug.apk"
TEST_APK="$ANDROID_DIR/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
REPORT_DIR="$ANDROID_DIR/app/build/reports/androidTests/manual"
REPORT_FILE="$REPORT_DIR/room-instrumentation.log"
TEST_COMPONENT="com.mathadventure.app.test/androidx.test.runner.AndroidJUnitRunner"
DEVICE="emulator-${EMULATOR_PORT:-5554}"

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

wait_for_package_manager() {
  local attempt
  for attempt in 1 2 3 4 5 6 7 8; do
    if timeout 15s "$ADB" -s "$DEVICE" shell cmd package list packages >/dev/null 2>&1; then
      echo "Android Package Manager is responsive (probe $attempt)." | tee -a "$REPORT_FILE"
      return 0
    fi
    echo "Package Manager is not ready yet (probe $attempt/8)." | tee -a "$REPORT_FILE"
    sleep 5
  done
  return 1
}

install_apk_with_retry() {
  local label="$1"
  shift
  local attempt install_status
  for attempt in 1 2 3; do
    echo "Installing $label APK (attempt $attempt/3)..." | tee -a "$REPORT_FILE"

    if ! timeout 60s "$ADB" -s "$DEVICE" wait-for-device; then
      echo "ADB device wait failed before $label installation." | tee -a "$REPORT_FILE"
    elif wait_for_package_manager; then
      if timeout 180s "$ADB" -s "$DEVICE" install "$@" 2>&1 | tee -a "$REPORT_FILE"; then
        echo "$label APK installed successfully." | tee -a "$REPORT_FILE"
        return 0
      else
        install_status="${PIPESTATUS[0]}"
        echo "$label APK installation failed on attempt $attempt (exit $install_status)." | tee -a "$REPORT_FILE"
      fi
    else
      echo "Package Manager did not become responsive before $label installation." | tee -a "$REPORT_FILE"
    fi

    if [[ "$attempt" -lt 3 ]]; then
      echo "Reconnecting ADB before retrying $label installation..." | tee -a "$REPORT_FILE"
      "$ADB" kill-server >/dev/null 2>&1 || true
      "$ADB" start-server >/dev/null 2>&1 || true
      sleep 5
    fi
  done

  echo "FAIL: unable to install $label APK after 3 attempts." | tee -a "$REPORT_FILE" >&2
  return 1
}

install_apk_with_retry "debug application" -r "$APP_APK"
install_apk_with_retry "AndroidTest" -r -t "$TEST_APK"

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

TEST_COUNT="$(sed -E 's/^OK \(([0-9]+) tests?\)$/\1/' <<< "$TEST_SUMMARY")"
if [[ ! "$TEST_COUNT" =~ ^[1-9][0-9]*$ ]]; then
  echo "FAIL: AndroidJUnitRunner reported zero tests; refusing a false-green instrumentation result." >&2
  exit 1
fi

echo "ANDROID INSTRUMENTATION SUMMARY: $TEST_SUMMARY" | tee -a "$REPORT_FILE"
