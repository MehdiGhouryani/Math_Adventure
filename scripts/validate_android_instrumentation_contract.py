#!/usr/bin/env python3
"""Guard the Android Emulator/instrumentation timeout and live-log contract."""
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
WORKFLOW = ROOT / ".github/workflows/android.yml"
RUNNER = ROOT / "android/scripts/run-instrumentation-on-emulator.sh"


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def main() -> None:
    workflow = WORKFLOW.read_text(encoding="utf-8")
    runner = RUNNER.read_text(encoding="utf-8")

    if "  room-instrumentation:" not in workflow:
        fail("Android workflow must retain a dedicated room-instrumentation job")
    emulator_job = workflow.split("  room-instrumentation:", 1)[1]

    job_timeout = re.search(r"^    timeout-minutes:\s*(\d+)\s*$", emulator_job, re.MULTILINE)
    boot_timeout = re.search(r"^          emulator-boot-timeout:\s*(\d+)\s*$", emulator_job, re.MULTILINE)
    instrumentation_line = next(
        (line.strip() for line in runner.splitlines()
         if line.strip().startswith("timeout ") and "shell am instrument" in line),
        None,
    )
    runner_timeout = re.match(r"^timeout (\d+)s ", instrumentation_line or "")

    if not job_timeout or not boot_timeout or not runner_timeout:
        fail("job, emulator boot and AndroidJUnitRunner timeouts must be explicit")
    job_seconds = int(job_timeout.group(1)) * 60
    boot_seconds = int(boot_timeout.group(1))
    instrumentation_seconds = int(runner_timeout.group(1))

    # Preserve twenty minutes for SDK/setup, APK install, report upload and cleanup.
    required_seconds = boot_seconds + instrumentation_seconds + 1200
    if job_seconds < required_seconds:
        fail(
            f"room-instrumentation timeout is {job_seconds}s; "
            f"needs at least {required_seconds}s for boot, tests and setup/reporting"
        )

    if instrumentation_line is None or '2>&1 | tee -a "$REPORT_FILE"' not in instrumentation_line:
        fail("AndroidJUnitRunner output must stream live through tee into the report file")
    if 'PIPE_RESULTS=("${PIPESTATUS[@]}")' not in runner or 'INSTRUMENTATION_STATUS="${PIPE_RESULTS[0]}"' not in runner:
        fail("pipeline must preserve the AndroidJUnitRunner exit code, not tee's exit code")
    if 'tail -n 80 "$REPORT_FILE"' not in runner:
        fail("final output should show the last report lines without replaying the full log")
    if 'python3 "$SCRIPT_DIR/check_instrumentation.py" "$REPORT_FILE"' not in runner or "EXPECTED_TEST_COUNT" in runner:
        fail("validate the full suite against runner events and summary without a fixed count")
    if 'shell am instrument -w -r -e clearPackageData true "$TEST_COMPONENT" 2>&1' not in runner:
        fail("run all instrumentation regressions without class or method filters")
    if '>> "$REPORT_FILE" 2>&1' in runner:
        fail("AndroidJUnitRunner output must not be silently redirected away from Actions logs")

    print(
        "PASS: Android instrumentation timeout budget and live logging | "
        f"job={job_seconds}s boot={boot_seconds}s tests={instrumentation_seconds}s"
    )


if __name__ == "__main__":
    main()
