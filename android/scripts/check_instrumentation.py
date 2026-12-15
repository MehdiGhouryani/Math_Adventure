"""Validate raw am instrument -w -r output, including per-test events."""
import re
import sys
from pathlib import Path


def check(report: str) -> tuple[bool, str]:
    lines = [line.strip() for line in report.splitlines() if line.strip()]
    plans = set()
    events = []
    summaries = []
    results = codes = 0
    invalid = False
    pending_plan = False
    for line in lines:
        if line.startswith("INSTRUMENTATION_STATUS: numtests"):
            match = re.fullmatch(r"INSTRUMENTATION_STATUS: numtests=([1-9][0-9]*)", line)
            invalid |= pending_plan
            pending_plan = True
            plans.add(match[1] if match else "invalid")
            invalid |= results != 0
        elif line.startswith("INSTRUMENTATION_STATUS_CODE"):
            invalid |= not pending_plan
            pending_plan = False
            events.append(line.removeprefix("INSTRUMENTATION_STATUS_CODE: "))
            invalid |= results != 0
        elif line.startswith("INSTRUMENTATION_RESULT: stream="):
            results += 1
        elif line.startswith("INSTRUMENTATION_CODE"):
            codes += 1
        elif line.startswith(("OK (", "Tests run:")):
            ok = re.fullmatch(r"OK \(([1-9][0-9]*) tests?\)", line)
            failed = re.fullmatch(r"Tests run: (\d+),\s*Failures: (\d+)", line)
            summaries.append((ok[1], "0") if ok else failed.groups() if failed else ("?", "?"))
            invalid |= results != 1 or not ok
        if any(marker in line for marker in ("FAILURES!!!", "INSTRUMENTATION_FAILED",
                                             "INSTRUMENTATION_ABORTED", "INSTRUMENTATION_RESULT: shortMsg=")):
            invalid = True

    run, failures = summaries[0] if len(summaries) == 1 else ("?", "?")
    valid = (
        not invalid and not pending_plan and plans == {run} and failures == "0"
        and results == codes == 1 and lines[-1] == "INSTRUMENTATION_CODE: -1"
        and str(len(events) // 2) == run and events == ["1", "0"] * (len(events) // 2)
    )
    details = (f"planned={','.join(sorted(plans)) or '?'} run={run} failures={failures} "
               f"started={events.count('1')} passed={events.count('0')} "
               f"summaries={len(summaries)} results={results} codes={codes}")
    return valid, details


if __name__ == "__main__":
    success, details = check(Path(sys.argv[1]).read_text(encoding="utf-8"))
    print(f"{'PASS' if success else 'FAIL'}: instrumentation {details}")
    sys.exit(0 if success else 1)
