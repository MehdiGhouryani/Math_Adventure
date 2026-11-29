#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

if [[ ! -x "./gradlew" ]]; then
  echo "Gradle Wrapper is missing or not executable. Run scripts/bootstrap-gradle-wrapper.sh first." >&2
  exit 1
fi

exec ./gradlew --no-daemon :app:testDebugUnitTest "$@"
