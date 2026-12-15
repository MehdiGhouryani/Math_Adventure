import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

GUARD = Path(__file__).resolve().parents[2] / "android/scripts/check_instrumentation.py"
PLAN = "INSTRUMENTATION_STATUS: numtests=2\n"
START = "INSTRUMENTATION_STATUS_CODE: 1\n"
PASS = "INSTRUMENTATION_STATUS_CODE: 0\n"
EVENT = PLAN + START + PLAN + PASS
RESULT = "INSTRUMENTATION_RESULT: stream=\nTime: 1.20\n\n"
END = "INSTRUMENTATION_CODE: -1\n"
OK = EVENT * 2 + RESULT + "OK (2 tests)\n\n" + END


class InstrumentationReportTest(unittest.TestCase):
    def verify(self, report, expected):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "report.log"
            path.write_bytes(report.encode())
            result = subprocess.run([sys.executable, GUARD, path], capture_output=True, text=True)
            self.assertEqual(result.returncode, expected, result.stderr + result.stdout)
            self.assertIn("planned=", result.stdout)
            return result.stdout

    def test_success(self):
        self.verify(OK.replace("\n", "\r\n"), 0)
        self.verify(EVENT.replace("=2", "=1") + RESULT + "OK (1 test)\n" + END, 0)

    def test_failure_summary(self):
        log = EVENT + PLAN + START + PLAN + "INSTRUMENTATION_STATUS_CODE: -2\n"
        log += RESULT + "FAILURES!!!\nTests run: 2,  Failures: 1\n" + END
        self.assertIn("planned=2 run=2 failures=1", self.verify(log, 1))

    def test_incomplete_or_conflicting(self):
        for index, log in enumerate([
            "", OK.replace(PLAN, ""), OK.replace(PLAN, "", 1), OK.replace("=2", "=3"), OK.replace("=2", "=3", 1),
            OK.replace("=2", "=0"), OK.replace("=2", "=bad", 1), OK.replace(RESULT, ""),
            OK.replace(END, ""), OK.replace("-1", "0"), OK.replace("OK (2 tests)", ""),
            OK.replace("2 tests", "0 tests"), OK.replace(EVENT, "", 1), OK + OK,
            OK.replace(PASS, "INSTRUMENTATION_STATUS_CODE: -2\n", 1),
            OK.replace("OK (", "Tests run: 2, Failures: 1\nOK ("),
            "INSTRUMENTATION_FAILED: crash\n" + OK, "FAILURES!!!\n" + OK,
        ]):
            with self.subTest(case=index):
                self.verify(log, 1)
