#!/usr/bin/env bash
# Called by ReactiveCircus/android-emulator-runner after its boot check.
# Keep the action's "script" input a single shell command: embedded multiline
# shell is re-parsed by the action and can be truncated by nested quoting.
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

DEVICE="emulator-${EMULATOR_PORT:-5554}"
if ! timeout 60s "$ADB" -s "$DEVICE" wait-for-device; then
  echo "FAIL: adb did not make $DEVICE available within 60 seconds." >&2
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
    "$attempt" "$SDK_VERSION" "$BOOT_COMPLETED" "$ANDROID_EMULATOR_API_LEVEL"
  if [[ "$SDK_VERSION" == "$ANDROID_EMULATOR_API_LEVEL" && "$BOOT_COMPLETED" == "1" ]]; then
    break
  fi
  sleep 5
done

if [[ "$SDK_VERSION" != "$ANDROID_EMULATOR_API_LEVEL" || "$BOOT_COMPLETED" != "1" ]]; then
  echo "FAIL: emulator properties did not become readable with the expected API and boot state." >&2
  exit 1
fi

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$REPO_ROOT/android"
exec ./gradlew --no-daemon --max-workers=1 :app:connectedDebugAndroidTest
