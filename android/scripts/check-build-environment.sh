#!/usr/bin/env bash
# Read-only readiness check for the pinned Math Adventure Android toolchain.
# This script never downloads packages, accepts SDK licences, or mutates project files.
set -u

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
ANDROID_DIR="$PROJECT_ROOT/android"
EXPECTED_GRADLE_VERSION="9.8.2"
EXPECTED_WRAPPER_SHA256="3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98"
EXPECTED_DISTRIBUTION_SHA256="21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607"
EXPECTED_PLATFORM="android-37.0"
EXPECTED_BUILD_TOOLS="37.0.0"

PASS_COUNT=0
FAIL_COUNT=0
WARN_COUNT=0

pass() { printf 'PASS  %s\n' "$1"; PASS_COUNT=$((PASS_COUNT + 1)); }
fail() { printf 'FAIL  %s\n' "$1"; FAIL_COUNT=$((FAIL_COUNT + 1)); }
warn() { printf 'WARN  %s\n' "$1"; WARN_COUNT=$((WARN_COUNT + 1)); }

printf 'Math Adventure Android Build Environment Check\n'
printf 'Project: %s\n\n' "$PROJECT_ROOT"

# Java / JDK
if ! command -v java >/dev/null 2>&1; then
  fail "Java is not on PATH (AGP 9.6.0 requires JDK 17+)."
else
  JAVA_LINE="$(java -version 2>&1 | sed -n '1p')"
  JAVA_MAJOR="$(printf '%s' "$JAVA_LINE" | sed -nE 's/.*version "([0-9]+)(\.[0-9]+)?.*/\1/p')"
  if [[ -z "$JAVA_MAJOR" ]]; then
    fail "Could not parse Java version: $JAVA_LINE"
  elif (( JAVA_MAJOR >= 17 )); then
    pass "JDK $JAVA_MAJOR detected ($JAVA_LINE)"
  else
    fail "JDK $JAVA_MAJOR detected; JDK 17+ is required."
  fi
fi

# Pinned Gradle distribution metadata
WRAPPER_PROPERTIES="$ANDROID_DIR/gradle/wrapper/gradle-wrapper.properties"
if [[ ! -f "$WRAPPER_PROPERTIES" ]]; then
  fail "Missing $WRAPPER_PROPERTIES"
else
  DIST_URL="$(sed -n 's/^distributionUrl=//p' "$WRAPPER_PROPERTIES" | sed 's#\\:#:#g')"
  DIST_SHA="$(sed -n 's/^distributionSha256Sum=//p' "$WRAPPER_PROPERTIES" | tr '[:upper:]' '[:lower:]')"
  if [[ "$DIST_URL" == *"gradle-$EXPECTED_GRADLE_VERSION-bin.zip" && "$DIST_SHA" == "$EXPECTED_DISTRIBUTION_SHA256" ]]; then
    pass "Gradle distribution is pinned to $EXPECTED_GRADLE_VERSION with the expected SHA-256"
  else
    fail "Unexpected Gradle distribution pin (URL=$DIST_URL, SHA=$DIST_SHA)"
  fi
fi

WRAPPER_JAR="$ANDROID_DIR/gradle/wrapper/gradle-wrapper.jar"
if [[ ! -f "$WRAPPER_JAR" ]]; then
  fail "Missing Gradle Wrapper JAR; expected official Gradle $EXPECTED_GRADLE_VERSION JAR"
else
  if command -v sha256sum >/dev/null 2>&1; then
    WRAPPER_SHA="$(sha256sum "$WRAPPER_JAR" | awk '{print tolower($1)}')"
  elif command -v shasum >/dev/null 2>&1; then
    WRAPPER_SHA="$(shasum -a 256 "$WRAPPER_JAR" | awk '{print tolower($1)}')"
  else
    WRAPPER_SHA="unavailable"
  fi
  if [[ "$WRAPPER_SHA" == "$EXPECTED_WRAPPER_SHA256" ]]; then
    pass "Gradle Wrapper JAR SHA-256 matches the official $EXPECTED_GRADLE_VERSION checksum"
  else
    fail "Gradle Wrapper JAR checksum mismatch or hash tool unavailable (actual=$WRAPPER_SHA)"
  fi
fi

# Android SDK location
SDK_ROOT="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$SDK_ROOT" ]]; then
  fail "ANDROID_HOME/ANDROID_SDK_ROOT is unset"
else
  SDK_ROOT="$(cd "$SDK_ROOT" 2>/dev/null && pwd || printf '%s' "$SDK_ROOT")"
  pass "Android SDK root configured: $SDK_ROOT"
  if [[ -f "$SDK_ROOT/platforms/$EXPECTED_PLATFORM/android.jar" ]]; then
    pass "Android SDK Platform $EXPECTED_PLATFORM installed"
  else
    fail "Android SDK Platform $EXPECTED_PLATFORM not found"
  fi
  if [[ -d "$SDK_ROOT/build-tools/$EXPECTED_BUILD_TOOLS" ]]; then
    pass "Android SDK Build Tools $EXPECTED_BUILD_TOOLS installed"
  else
    fail "Android SDK Build Tools $EXPECTED_BUILD_TOOLS not found"
  fi
  if [[ -x "$SDK_ROOT/platform-tools/adb" || -x "$SDK_ROOT/platform-tools/adb.exe" ]]; then
    pass "Android Platform-Tools (adb) installed"
  else
    warn "Platform-Tools/adb not found; required for device/emulator QA, not basic Kotlin compilation"
  fi
  if [[ -x "$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager" || -x "$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager.bat" ]]; then
    pass "Android SDK Command-line Tools (sdkmanager) detected"
  else
    warn "sdkmanager not found at cmdline-tools/latest; SDK package management may require Android Studio"
  fi
fi

printf '\nSummary: %d PASS, %d FAIL, %d WARN\n' "$PASS_COUNT" "$FAIL_COUNT" "$WARN_COUNT"
if (( FAIL_COUNT > 0 )); then
  printf 'BUILD ENVIRONMENT: BLOCKED\n'
  exit 1
fi
printf 'BUILD ENVIRONMENT: READY FOR GRADLE BUILD (device QA may still need adb/emulator)\n'
