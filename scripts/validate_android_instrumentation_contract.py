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
    runner_timeout = re.search(r"^timeout (\d+)s \"\$ADB\" -s \"\$DEVICE\" shell am instrument", runner, re.MULTILINE)

    if not job_timeout or not boot_timeout or not runner_timeout:
        fail("job, emulator boot and AndroidJUnitRunner timeouts must be explicit")
    job_seconds = int(job_timeout.group(1)) * 60
    boot_seconds = int(boot_timeout.group(1))
    instrumentation_seconds = int(runner_timeout.group(1))

    # Keep five minutes for setup/reporting after the maximum boot + test budget.
    required_seconds = boot_seconds + instrumentation_seconds + 300
    if job_seconds < required_seconds:
        fail(
            f"room-instrumentation timeout is {job_seconds}s; "
            f"needs at least {required_seconds}s for boot, tests and reporting"
        )

    live_pipeline = re.search(
        r"timeout \d+s \"\$ADB\" -s \"\$DEVICE\" shell am instrument[^\n]*"
        r"\\s+2>&1 \\| tee -a \"\$REPORT_FILE\"",
        runner,
    )
    if live_pipeline is None:
        fail("AndroidJUnitRunner output must stream live through tee into the report file")

    if 'INSTRUMENTATION_STATUS="${PIPESTATUS[0]}"' not in runner:
        fail("pipeline must preserve the AndroidJUnitRunner exit code, not tee's exit code")
    if 'tail -n 80 "$REPORT_FILE"' not in runner:
        fail("final output should show the last report lines without replaying the full log")

    print(
        "PASS: Android instrumentation timeout budget and live logging | "
        f"job={job_seconds}s boot={boot_seconds}s tests={instrumentation_seconds}s"
    )


if __name__ == "__main__":
    main()
