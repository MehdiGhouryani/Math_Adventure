#!/usr/bin/env python3
"""Guard the policy that APK packaging and Emulator runs are manual-only."""

from pathlib import Path
import re
import sys


def require(condition: bool, message: str) -> None:
    if not condition:
        print(f"FAIL: {message}", file=sys.stderr)
        raise SystemExit(1)


root = Path(__file__).resolve().parents[1]
workflow = (root / ".github/workflows/android.yml").read_text(encoding="utf-8")
trigger = workflow.split("\npermissions:", 1)[0]

require(
    re.search(r"(?m)^  workflow_dispatch:\s*$", trigger) is not None,
    "workflow_dispatch must be the only Android workflow trigger",
)
require(
    re.search(r"(?m)^  (push|pull_request|schedule):", trigger) is None,
    "push, pull_request, and schedule triggers are forbidden",
)

for input_name in ("build_apk", "run_instrumentation"):
    match = re.search(
        rf"(?ms)^      {input_name}:\n(.*?)(?=^      [A-Za-z0-9_-]+:\n|\Z)",
        trigger,
    )
    require(match is not None, f"missing workflow input: {input_name}")
    block = match.group(1)
    require(re.search(r"(?m)^        type: boolean$", block) is not None,
            f"{input_name} must be boolean")
    require(re.search(r"(?m)^        default: false$", block) is not None,
            f"{input_name} must default to false")

permissions = workflow.split("\njobs:", 1)[0]
require(re.search(r"(?m)^  contents: read$", permissions) is not None,
        "workflow must use read-only contents permission")
require("contents: write" not in workflow,
        "Android workflow must not write to the repository")
require("git push origin" not in workflow,
        "Android workflow must not push generated files to main")

jobs = workflow.split("\njobs:\n", 1)[1]
for job_name, input_name in (
    ("android", "build_apk"),
    ("room-instrumentation", "run_instrumentation"),
):
    match = re.search(
        rf"(?ms)^  {re.escape(job_name)}:\n(.*?)(?=^  [A-Za-z0-9_-]+:\n|\Z)",
        jobs,
    )
    require(match is not None, f"missing job: {job_name}")
    block = match.group(1)
    require(
        re.search(rf"(?m)^    if: \$\{{\{{ inputs\.{input_name} \}}\}}$", block)
        is not None,
        f"{job_name} must be gated by inputs.{input_name}",
    )

print("PASS: Android APK packaging and Emulator instrumentation are manual-only.")
