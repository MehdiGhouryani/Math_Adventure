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

capture_emulator_diagnostics() {
  local label="$1" property value service service_output settings_value
  echo "--- Emulator diagnostics: $label ---" | tee -a "$REPORT_FILE"
  for property in ro.build.version.sdk sys.boot_completed init.svc.system_server; do
    value="$(read_property "$property")"
    echo "$property=$value" | tee -a "$REPORT_FILE"
  done
  for service in activity package mount; do
    service_output="$(timeout 10s "$ADB" -s "$DEVICE" shell service check "$service" 2>/dev/null | tr -d '\r' || true)"
    echo "service[$service]=$service_output" | tee -a "$REPORT_FILE"
  done
  settings_value="$(timeout 10s "$ADB" -s "$DEVICE" shell settings get global device_provisioned 2>/dev/null | tr -d '\r' || true)"
  echo "settings.device_provisioned=$settings_value" | tee -a "$REPORT_FILE"
  echo "Recent system_server/provider failures:" | tee -a "$REPORT_FILE"
  timeout 15s "$ADB" -s "$DEVICE" logcat -d -t 250 -v brief 2>/dev/null |
    grep -Ei 'FATAL EXCEPTION IN SYSTEM PROCESS|system_server.*(crash|died)|Cannot access system provider|StorageManager.*null|PackageManager.*(crash|died)' |
    tail -n 40 | tee -a "$REPORT_FILE" || true
  echo "--- End emulator diagnostics ---" | tee -a "$REPORT_FILE"
}

wait_for_install_services() {
  local attempt package_line settings_value activity_service package_service mount_service
  for attempt in 1 2 3 4 5 6 7 8; do
    package_line="$(timeout 10s "$ADB" -s "$DEVICE" shell cmd package list packages 2>/dev/null | sed -n '1p' | tr -d '\r' || true)"
    settings_value="$(timeout 10s "$ADB" -s "$DEVICE" shell settings get global device_provisioned 2>/dev/null | tr -d '\r' || true)"
    activity_service="$(timeout 10s "$ADB" -s "$DEVICE" shell service check activity 2>/dev/null | tr -d '\r' || true)"
    package_service="$(timeout 10s "$ADB" -s "$DEVICE" shell service check package 2>/dev/null | tr -d '\r' || true)"
    mount_service="$(timeout 10s "$ADB" -s "$DEVICE" shell service check mount 2>/dev/null | tr -d '\r' || true)"
    if [[ "$package_line" == package:* && "$settings_value" =~ ^[0-9]+$ && \
          "$activity_service" == *found* && "$package_service" == *found* && "$mount_service" == *found* ]]; then
      echo "Android install services are ready (probe $attempt): PackageManager, Settings provider, ActivityManager and StorageManager." | tee -a "$REPORT_FILE"
      return 0
    fi
    echo "Android install services not ready (probe $attempt/8): package=${package_line:+ready} settings=${settings_value:-unavailable} activity=${activity_service:-missing} package_service=${package_service:-missing} mount=${mount_service:-missing}." | tee -a "$REPORT_FILE"
    sleep 5
  done
  capture_emulator_diagnostics "install services did not become ready"
  return 1
}

wait_for_emulator_ready() {
  local attempt
  for attempt in {1..36}; do
    SDK_VERSION="$(read_property ro.build.version.sdk)"
    BOOT_COMPLETED="$(read_property sys.boot_completed)"
    printf 'Emulator recovery boot attempt %s/36: API=%s boot_completed=%s expected_api=%s\n' \
      "$attempt" "$SDK_VERSION" "$BOOT_COMPLETED" "$ANDROID_EMULATOR_API_LEVEL" | tee -a "$REPORT_FILE"
    if [[ "$SDK_VERSION" == "$ANDROID_EMULATOR_API_LEVEL" && "$BOOT_COMPLETED" == "1" ]] && wait_for_install_services; then
      echo "Emulator recovered and system providers are ready." | tee -a "$REPORT_FILE"
      return 0
    fi
    sleep 5
  done
  capture_emulator_diagnostics "emulator reboot recovery timed out"
  return 1
}

recover_emulator() {
  echo "Attempting a clean emulator reboot after install-service failure..." | tee -a "$REPORT_FILE"
  timeout 20s "$ADB" -s "$DEVICE" reboot >/dev/null 2>&1 || true
  "$ADB" kill-server >/dev/null 2>&1 || true
  "$ADB" start-server >/dev/null 2>&1 || true
  if ! timeout 180s "$ADB" -s "$DEVICE" wait-for-device; then
    capture_emulator_diagnostics "ADB did not reconnect after emulator reboot"
    return 1
  fi
  wait_for_emulator_ready
}
install_apk_with_retry() {
  local label="$1"
  shift
  local attempt install_status
  for attempt in 1 2 3; do
    echo "Installing $label APK (attempt $attempt/3)..." | tee -a "$REPORT_FILE"

    if ! timeout 60s "$ADB" -s "$DEVICE" wait-for-device; then
      echo "ADB device wait failed before $label installation." | tee -a "$REPORT_FILE"
    elif wait_for_install_services; then
      if timeout 180s "$ADB" -s "$DEVICE" install "$@" 2>&1 | tee -a "$REPORT_FILE"; then
        echo "$label APK installed successfully." | tee -a "$REPORT_FILE"
        return 0
      else
        install_status="${PIPESTATUS[0]}"
        echo "$label APK installation failed on attempt $attempt (exit $install_status)." | tee -a "$REPORT_FILE"
        capture_emulator_diagnostics "$label install attempt $attempt failed"
      fi
    else
      echo "Package Manager did not become responsive before $label installation." | tee -a "$REPORT_FILE"
    fi

    if [[ "$attempt" -lt 3 ]]; then
      echo "Checking system-provider health before retrying $label installation..." | tee -a "$REPORT_FILE"
      if wait_for_install_services; then
        echo "Reconnecting ADB while the emulator services remain healthy..." | tee -a "$REPORT_FILE"
        "$ADB" kill-server >/dev/null 2>&1 || true
        "$ADB" start-server >/dev/null 2>&1 || true
        sleep 5
      else
        recover_emulator
      fi
    fi
  done

  echo "FAIL: unable to install $label APK after 3 attempts." | tee -a "$REPORT_FILE" >&2
  return 1
}

install_apk_with_retry "debug application" -r "$APP_APK"
install_apk_with_retry "AndroidTest" -r -t "$TEST_APK"

echo "Running AndroidJUnitRunner component $TEST_COMPONENT ..." | tee -a "$REPORT_FILE"
set +e
# The Compose/Room suite contains 197 tests after adding 320dp/2.0x Home accessibility and the three seven-stage World 2 Section 6 QA previews; the earlier 1800s run ended at test 175 of 193.
timeout 2400s "$ADB" -s "$DEVICE" shell am instrument -w -r -e clearPackageData true "$TEST_COMPONENT" 2>&1 | tee -a "$REPORT_FILE"
INSTRUMENTATION_STATUS="${PIPESTATUS[0]}"
set -e
echo "--- Last 80 lines of instrumentation report ---"
tail -n 80 "$REPORT_FILE"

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

EXPECTED_TEST_COUNT=197
if [[ "$TEST_COUNT" != "$EXPECTED_TEST_COUNT" ]]; then
  echo "FAIL: expected exactly $EXPECTED_TEST_COUNT instrumentation tests; got $TEST_COUNT." >&2
  exit 1
fi

echo "ANDROID INSTRUMENTATION SUMMARY: $TEST_SUMMARY" | tee -a "$REPORT_FILE"
