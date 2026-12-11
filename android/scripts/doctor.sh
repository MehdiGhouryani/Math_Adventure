#!/usr/bin/env bash
# Validate the minimum local toolchain required by this Android project.
# AGP 9.3.3 requires JDK 17 or newer; Java bytecode remains targeted at Java 17.
set -euo pipefail

REQUIRE_SDK=1
REQUIRE_EMULATOR=0
EMULATOR_API_LEVEL="${ANDROID_EMULATOR_API_LEVEL:-36}"
EMULATOR_TARGET="${ANDROID_EMULATOR_TARGET:-google_apis}"
EMULATOR_ARCH="${ANDROID_EMULATOR_ARCH:-x86_64}"
for arg in "$@"; do
  case "$arg" in
    --require-sdk) REQUIRE_SDK=1 ;;
    --allow-missing-sdk) REQUIRE_SDK=0 ;;
    --require-emulator) REQUIRE_SDK=1; REQUIRE_EMULATOR=1 ;;
    -h|--help)
      cat <<'HELP'
Usage: doctor.sh [--require-sdk|--allow-missing-sdk] [--require-emulator]

  --require-sdk       Fail unless Android SDK Platform 37 and Build Tools 36.0.0 exist (default).
  --allow-missing-sdk Check JDK and report missing SDK components without failing.
  --require-emulator  Also require adb, the Android Emulator binary and the configured system image.
  Set ANDROID_EMULATOR_API_LEVEL, ANDROID_EMULATOR_TARGET and ANDROID_EMULATOR_ARCH to override defaults (36/google_apis/x86_64).
HELP
      exit 0
      ;;
    *) echo "Unknown option: $arg" >&2; exit 2 ;;
  esac
done

FAIL=0
WARN=0
pass() { printf 'PASS: %s\n' "$1"; }
warn() { printf 'WARN: %s\n' "$1"; WARN=$((WARN + 1)); }
fail() { printf 'FAIL: %s\n' "$1"; FAIL=$((FAIL + 1)); }

JAVA_BIN="$(command -v java || true)"
if [[ -n "${JAVA_HOME:-}" && -x "${JAVA_HOME}/bin/java" ]]; then
  JAVA_BIN="${JAVA_HOME}/bin/java"
fi
if [[ -z "$JAVA_BIN" ]]; then
  fail "Java 17 or newer JDK is required."
else
  JAVA_VERSION_LINE="$("$JAVA_BIN" -version 2>&1 | sed -n '1p')"
  JAVA_MAJOR="$(printf '%s\n' "$JAVA_VERSION_LINE" | awk -F '"' '
    /version/ {
      split($2, parts, ".")
      print parts[1]
      exit
    }
    /javac/ {
      value = $0
      sub(/^.*javac[[:space:]]+/, "", value)
      split(value, parts, ".")
      print parts[1]
      exit
    }
  ')"
  if [[ ! "$JAVA_MAJOR" =~ ^[0-9]+$ ]]; then
    fail "Could not parse Java version from: ${JAVA_VERSION_LINE}"
  elif (( JAVA_MAJOR < 17 )); then
    fail "JDK 17 or newer is required; found Java ${JAVA_MAJOR}."
  else
    pass "JDK ${JAVA_MAJOR} (${JAVA_VERSION_LINE}); Java 17 bytecode target is configured separately."
  fi
  JAVAC_BIN="$(command -v javac || true)"
  if [[ -n "${JAVA_HOME:-}" && -x "${JAVA_HOME}/bin/javac" ]]; then JAVAC_BIN="${JAVA_HOME}/bin/javac"; fi
  if [[ -z "$JAVAC_BIN" ]]; then
    fail "javac is missing; install a full JDK, not a JRE-only runtime."
  else
    pass "javac is available (${JAVAC_BIN})."
  fi
fi

SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [[ -z "$SDK" || ! -d "$SDK" ]]; then
  if (( REQUIRE_SDK )); then
    fail "Android SDK not found; set ANDROID_SDK_ROOT or ANDROID_HOME."
  else
    warn "Android SDK not found; SDK checks were skipped (--allow-missing-sdk)."
  fi
else
  SDK="$(cd "$SDK" && pwd)"
  pass "Android SDK root: ${SDK}"
  if [[ -f "$SDK/platforms/android-37.0/android.jar" ]]; then
    pass "Android SDK Platform 37 is installed."
  elif (( REQUIRE_SDK )); then
    fail "Android SDK Platform 37 is missing (platforms;android-37.0)."
  else
    warn "Android SDK Platform 37 is missing."
  fi

  if [[ -x "$SDK/build-tools/36.0.0/aapt2" || -x "$SDK/build-tools/36.0.0/aapt" ]]; then
    pass "Android Build Tools 36.0.0 are installed."
  elif (( REQUIRE_SDK )); then
    fail "Android Build Tools 36.0.0 are missing (build-tools;36.0.0)."
  else
    warn "Android Build Tools 36.0.0 are missing."
  fi

  if [[ -x "$SDK/platform-tools/adb" ]]; then
    pass "Android platform-tools/adb is installed."
  elif (( REQUIRE_EMULATOR )); then
    fail "adb is required for emulator/instrumentation tests."
  else
    warn "adb is absent; device and instrumentation tests cannot run."
  fi

  if (( REQUIRE_EMULATOR )); then
    if [[ -x "$SDK/emulator/emulator" ]]; then
      pass "Android Emulator binary is installed."
    else
      fail "Android Emulator package is missing (emulator)."
    fi
    if [[ ! "$EMULATOR_API_LEVEL" =~ ^[0-9]+$ || ! "$EMULATOR_TARGET" =~ ^[A-Za-z0-9_-]+$ || ! "$EMULATOR_ARCH" =~ ^[A-Za-z0-9_-]+$ ]]; then
      fail "Invalid emulator system image selection; check ANDROID_EMULATOR_API_LEVEL, ANDROID_EMULATOR_TARGET and ANDROID_EMULATOR_ARCH."
    else
      EMULATOR_IMAGE="$SDK/system-images/android-${EMULATOR_API_LEVEL}/${EMULATOR_TARGET}/${EMULATOR_ARCH}"
      if [[ -d "$EMULATOR_IMAGE" ]]; then
        pass "Android Emulator system image (API ${EMULATOR_API_LEVEL}, ${EMULATOR_TARGET}/${EMULATOR_ARCH}) is installed."
      else
        fail "Android Emulator system image (API ${EMULATOR_API_LEVEL}, ${EMULATOR_TARGET}/${EMULATOR_ARCH}) is missing."
      fi
    fi
  elif [[ -x "$SDK/emulator/emulator" ]]; then
    pass "Android Emulator binary is present."
  else
    warn "Android Emulator is absent; install it for device QA."
  fi
fi

if command -v kotlinc >/dev/null 2>&1; then
  KOTLIN_VERSION="$(kotlinc -version 2>&1 | sed -n '1p')"
  pass "Kotlin CLI is available (${KOTLIN_VERSION}); Gradle remains the authoritative Android compiler."
else
  warn "kotlinc CLI is absent; pure-domain smoke tests cannot run locally."
fi

if (( FAIL > 0 )); then
  printf 'ENVIRONMENT CHECK: FAIL (%d failure(s), %d warning(s))\n' "$FAIL" "$WARN"
  exit 1
fi
if (( WARN > 0 )); then
  printf 'ENVIRONMENT CHECK: PARTIAL (%d warning(s)); Android Build readiness depends on required checks above.\n' "$WARN"
else
  echo "ENVIRONMENT CHECK: PASS"
fi
