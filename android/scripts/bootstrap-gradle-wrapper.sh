#!/usr/bin/env bash
# Fetches the official wrapper JAR from the matching Gradle source tag and verifies its published checksum.
# This does not generate or modify wrapper properties and refuses unverified bytes.
set -euo pipefail

ANDROID_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
WRAPPER_DIR="$ANDROID_DIR/gradle/wrapper"
DEST="$WRAPPER_DIR/gradle-wrapper.jar"
VERSION="9.8.2"
EXPECTED_SHA256="3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98"
URL="https://raw.githubusercontent.com/gradle/gradle/v${VERSION}/gradle/wrapper/gradle-wrapper.jar"

sha256_of() {
  if command -v sha256sum >/dev/null 2>&1; then sha256sum "$1" | awk '{print tolower($1)}'
  elif command -v shasum >/dev/null 2>&1; then shasum -a 256 "$1" | awk '{print tolower($1)}'
  else echo "No SHA-256 utility found" >&2; return 2
  fi
}

mkdir -p "$WRAPPER_DIR"
if [[ -f "$DEST" ]]; then
  ACTUAL="$(sha256_of "$DEST")"
  if [[ "$ACTUAL" == "$EXPECTED_SHA256" ]]; then
    echo "Official Gradle ${VERSION} Wrapper JAR already present and verified."
    exit 0
  fi
  echo "Existing wrapper JAR has unexpected SHA-256: $ACTUAL" >&2
  exit 1
fi

command -v curl >/dev/null 2>&1 || { echo "curl is required to fetch the official wrapper JAR" >&2; exit 2; }
TMP="$(mktemp "${TMPDIR:-/tmp}/gradle-wrapper-${VERSION}.XXXXXX.jar")"
trap 'rm -f "$TMP"' EXIT
curl --fail --location --retry 3 --retry-all-errors --connect-timeout 20 "$URL" -o "$TMP"
ACTUAL="$(sha256_of "$TMP")"
if [[ "$ACTUAL" != "$EXPECTED_SHA256" ]]; then
  echo "Wrapper JAR SHA-256 mismatch: expected $EXPECTED_SHA256, got $ACTUAL" >&2
  exit 1
fi
install -m 0644 "$TMP" "$DEST"
echo "Installed official Gradle ${VERSION} Wrapper JAR; SHA-256 ${ACTUAL}."
