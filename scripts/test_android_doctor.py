#!/usr/bin/env python3
"""Deterministic tests for android/scripts/doctor.sh using a temporary SDK fixture."""
from __future__ import annotations

import os
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DOCTOR = ROOT / "android" / "scripts" / "doctor.sh"


class AndroidDoctorTests(unittest.TestCase):
    def setUp(self) -> None:
        self.temp = tempfile.TemporaryDirectory(prefix="math-adventure-doctor-")
        self.tmp = Path(self.temp.name)
        self.sdk = self.tmp / "sdk"
        self._touch(self.sdk / "platforms/android-37.0/android.jar")
        self._touch(self.sdk / "build-tools/36.0.0/aapt2", executable=True)
        self._touch(self.sdk / "platform-tools/adb", executable=True)
        self._touch(self.sdk / "emulator/emulator", executable=True)
        self._touch(self.sdk / "system-images/android-36/google_apis/x86_64/package.xml")
        self._touch(self.sdk / "system-images/android-30/default/x86_64/package.xml")

    def tearDown(self) -> None:
        self.temp.cleanup()

    @staticmethod
    def _touch(path: Path, executable: bool = False) -> None:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text("fixture\n", encoding="utf-8")
        if executable:
            path.chmod(0o755)

    def _run(
        self,
        *args: str,
        path: str | None = None,
        sdk: Path | None = None,
        extra_env: dict[str, str] | None = None,
    ) -> subprocess.CompletedProcess[str]:
        env = os.environ.copy()
        env.pop("JAVA_HOME", None)
        if path is not None:
            env["PATH"] = path
        if sdk is None:
            env.pop("ANDROID_SDK_ROOT", None)
            env.pop("ANDROID_HOME", None)
        else:
            env["ANDROID_SDK_ROOT"] = str(sdk)
            env.pop("ANDROID_HOME", None)
        if extra_env:
            env.update(extra_env)
        return subprocess.run(
            ["bash", str(DOCTOR), *args],
            cwd=ROOT / "android",
            env=env,
            text=True,
            capture_output=True,
            check=False,
        )

    def test_current_jdk_and_sdk_37_pass_build_preflight(self) -> None:
        result = self._run("--require-sdk", sdk=self.sdk)
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertRegex(result.stdout, r"JDK (1[7-9]|[2-9][0-9]) ")  # Any current supported JDK >=17 is accepted.
        self.assertIn("Android SDK Platform 37 is installed", result.stdout)
        self.assertIn("ENVIRONMENT CHECK: PASS", result.stdout)

    def test_missing_sdk_is_reported_as_partial_only_when_requested(self) -> None:
        required = self._run("--require-sdk")
        self.assertNotEqual(required.returncode, 0)
        self.assertIn("Android SDK not found", required.stdout)
        optional = self._run("--allow-missing-sdk")
        self.assertEqual(optional.returncode, 0, optional.stdout + optional.stderr)
        self.assertIn("ENVIRONMENT CHECK: PARTIAL", optional.stdout)

    def test_emulator_mode_requires_emulator_and_system_image(self) -> None:
        result = self._run("--require-emulator", sdk=self.sdk)
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn("Android Emulator binary is installed", result.stdout)
        self.assertIn("API 36, google_apis/x86_64", result.stdout)

    def test_emulator_mode_accepts_a_lightweight_api_30_default_image_override(self) -> None:
        result = self._run(
            "--require-emulator",
            sdk=self.sdk,
            extra_env={
                "ANDROID_EMULATOR_API_LEVEL": "30",
                "ANDROID_EMULATOR_TARGET": "default",
                "ANDROID_EMULATOR_ARCH": "x86_64",
            },
        )
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn("API 30, default/x86_64", result.stdout)

    def test_emulator_mode_fails_when_the_selected_system_image_is_missing(self) -> None:
        result = self._run(
            "--require-emulator",
            sdk=self.sdk,
            extra_env={
                "ANDROID_EMULATOR_API_LEVEL": "29",
                "ANDROID_EMULATOR_TARGET": "default",
                "ANDROID_EMULATOR_ARCH": "x86_64",
            },
        )
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("system image (API 29, default/x86_64) is missing", result.stdout)

    def test_emulator_mode_fails_when_emulator_is_absent(self) -> None:
        (self.sdk / "emulator/emulator").unlink()
        result = self._run("--require-emulator", sdk=self.sdk)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("Android Emulator package is missing", result.stdout)

    def test_jdk_older_than_17_is_rejected(self) -> None:
        fake_bin = self.tmp / "fake-bin"
        fake_bin.mkdir()
        java = fake_bin / "java"
        java.write_text('#!/bin/sh\necho \'openjdk version "11.0.23"\' >&2\n', encoding="utf-8")
        java.chmod(0o755)
        javac = fake_bin / "javac"
        javac.write_text("#!/bin/sh\necho 'javac 11.0.23' >&2\n", encoding="utf-8")
        javac.chmod(0o755)
        real_path = os.environ.get("PATH", "/usr/bin:/bin")
        result = self._run("--allow-missing-sdk", path=f"{fake_bin}:{real_path}")
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("JDK 17 or newer is required; found Java 11", result.stdout)


if __name__ == "__main__":
    unittest.main(verbosity=2)
