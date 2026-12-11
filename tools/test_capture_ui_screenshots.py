#!/usr/bin/env python3
"""Regression tests for the Android emulator screenshot driver."""
from __future__ import annotations

import copy
import json
import struct
import unittest
import zlib
import xml.etree.ElementTree as ET
from pathlib import Path
from unittest.mock import patch

import capture_ui_screenshots as capture


ROOT = Path(__file__).resolve().parents[1]
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"


def png_chunk(kind: bytes, payload: bytes) -> bytes:
    return (
        struct.pack(">I", len(payload))
        + kind
        + payload
        + struct.pack(">I", zlib.crc32(kind + payload) & 0xFFFFFFFF)
    )


def make_png(width: int = 720, height: int = 1280, varied: bool = True) -> bytes:
    rows = bytearray()
    for y in range(height):
        rows.append(0)  # PNG filter: None
        for x in range(width):
            if varied:
                rows.extend((x % 256, y % 256, (x + y) % 256))
            else:
                rows.extend((240, 240, 240))
    ihdr = struct.pack(">IIBBBBB", width, height, 8, 2, 0, 0, 0)
    ancillary = png_chunk(b"tEXt", b"Comment\0" + b"x" * 12_000) if not varied else b""
    return (
        b"\x89PNG\r\n\x1a\n"
        + png_chunk(b"IHDR", ihdr)
        + ancillary
        + png_chunk(b"IDAT", zlib.compress(bytes(rows)))
        + png_chunk(b"IEND", b"")
    )


class TouchTargetTests(unittest.TestCase):
    def test_find_target_returns_enabled_clickable_ancestor(self) -> None:
        root = ET.fromstring(
            '<hierarchy><node clickable="true" enabled="true" bounds="[10,20][210,220]">'
            '<node text="نقشه یادگیری" bounds="[30,40][190,100]" /></node></hierarchy>'
        )
        target = capture.find_target(root, lambda node: node.attrib.get("text") == "نقشه یادگیری")
        self.assertIs(root[0], target)

    def test_find_target_rejects_disabled_controls(self) -> None:
        root = ET.fromstring(
            '<hierarchy><node clickable="true" enabled="false" bounds="[10,20][210,220]">'
            '<node text="ادامه" bounds="[30,40][190,100]" /></node></hierarchy>'
        )
        self.assertIsNone(capture.find_target(root, lambda node: node.attrib.get("text") == "ادامه"))

    def test_click_uses_adb_tap_at_node_center(self) -> None:
        node = ET.fromstring(
            '<node clickable="true" enabled="true" bounds="[100,200][300,400]" />'
        )
        with (
            patch.object(capture, "display_size", return_value=(1080, 1920)),
            patch.object(capture, "command") as adb_command,
            patch.object(capture.time, "sleep"),
        ):
            capture.click(node, "learning map")
        adb_command.assert_called_once_with(
            "shell", "input", "tap", "200", "300", timeout=15
        )

    def test_click_refuses_disabled_or_non_clickable_nodes(self) -> None:
        disabled = ET.fromstring(
            '<node clickable="true" enabled="false" bounds="[1,1][20,20]" />'
        )
        with self.assertRaisesRegex(RuntimeError, "disabled target"):
            capture.click(disabled, "disabled control")

        non_clickable = ET.fromstring(
            '<node clickable="false" enabled="true" bounds="[1,1][20,20]" />'
        )
        with self.assertRaisesRegex(RuntimeError, "non-clickable"):
            capture.click(non_clickable, "plain label")

    def test_click_refuses_targets_outside_display(self) -> None:
        node = ET.fromstring(
            '<node clickable="true" enabled="true" bounds="[1100,200][1200,400]" />'
        )
        with (
            patch.object(capture, "display_size", return_value=(1080, 1920)),
            patch.object(capture, "command") as adb_command,
        ):
            with self.assertRaisesRegex(RuntimeError, "outside the visible display"):
                capture.click(node, "off-screen control")
        adb_command.assert_not_called()


class SystemUiRecoveryTests(unittest.TestCase):
    def system_ui_anr_tree(self) -> ET.Element:
        return ET.fromstring(
            '<hierarchy><node class="android.widget.FrameLayout" bounds="[28,671][1052,1185]">'
            '<node text="System UI isn\'t responding" bounds="[133,760][947,831]" />'
            '<node text="Close app" resource-id="android:id/aerr_close" clickable="true" '
            'enabled="true" bounds="[70,870][1010,996]" />'
            '<node text="Wait" resource-id="android:id/aerr_wait" clickable="true" '
            'enabled="true" bounds="[70,996][1010,1122]" />'
            '</node></hierarchy>'
        )

    def test_system_ui_anr_is_recovered_using_wait_not_close_app(self) -> None:
        root = self.system_ui_anr_tree()
        with (
            patch.object(capture, "click") as click,
            patch.object(capture.time, "sleep"),
        ):
            self.assertTrue(capture.recover_system_ui_anr(root))
        click.assert_called_once()
        clicked_node, description = click.call_args.args
        self.assertEqual(clicked_node.attrib.get("resource-id"), "android:id/aerr_wait")
        self.assertEqual(description, "System UI recovery — Wait")

    def test_recovery_does_not_touch_normal_home_screen(self) -> None:
        root = ET.fromstring(
            '<hierarchy><node clickable="true" bounds="[0,0][300,100]">'
            '<node text="شروع ماجراجویی" bounds="[10,10][290,90]" />'
            '</node></hierarchy>'
        )
        with patch.object(capture, "click") as click:
            self.assertFalse(capture.recover_system_ui_anr(root))
        click.assert_not_called()

    def test_recovery_fails_closed_when_wait_action_is_missing(self) -> None:
        root = ET.fromstring(
            '<hierarchy><node text="System UI isn\'t responding" '
            'bounds="[28,671][1052,1185]" /></hierarchy>'
        )
        with self.assertRaisesRegex(RuntimeError, "enabled 'Wait' action"):
            capture.recover_system_ui_anr(root)

    def test_wait_target_dismisses_system_ui_anr_then_finds_home(self) -> None:
        anr = self.system_ui_anr_tree()
        home = ET.fromstring(
            '<hierarchy><node clickable="true" enabled="true" bounds="[10,10][300,100]">'
            '<node text="شروع ماجراجویی" bounds="[20,20][290,90]" />'
            '</node></hierarchy>'
        )

        def fake_adb(*args, **kwargs):
            if args == ("shell", "wm", "size"):
                return "Physical size: 1080x1920"
            return ""

        with (
            patch.object(capture, "hierarchy", side_effect=[anr, home]),
            patch.object(capture, "command", side_effect=fake_adb) as adb_command,
            patch.object(capture.time, "sleep"),
        ):
            returned_root, target = capture.wait_target(
                lambda node: node.attrib.get("text") == "شروع ماجراجویی",
                "Home screen",
                timeout=1,
            )

        self.assertIs(home, returned_root)
        self.assertEqual(target.attrib.get("clickable"), "true")
        self.assertTrue(
            any(
                call.args[:4] == ("shell", "input", "tap", "540")
                for call in adb_command.call_args_list
            ),
            "the System UI Wait control must be dismissed via adb",
        )


class CapturePlanTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.pack = json.loads(PACK.read_text(encoding="utf-8"))

    def test_first_lesson_stage_map_produces_a_supported_capture_plan(self) -> None:
        lesson, activities = capture.validate_capture_plan(self.pack)
        self.assertEqual(lesson["titleFa"], "بشمار و تعداد کل را پیدا کن")
        self.assertEqual(
            [item["activityId"] for item in activities],
            [
                "g1-counting-001-a1",
                "g1-counting-001-a2",
                "g1-counting-001-a4",
                "g1-counting-001-a3",
                "g1-counting-001-a5",
            ],
        )
        self.assertEqual(
            {item["answerKey"]["evaluationType"] for item in activities},
            {"unique_selection", "numeric_value"},
        )

    def test_duplicate_stage_activity_is_rejected_before_emulator_start(self) -> None:
        pack = copy.deepcopy(self.pack)
        pack["lessons"][0]["stageMap"][1]["activityIds"].append("g1-counting-001-a1")
        with self.assertRaisesRegex(ValueError, "duplicate activity IDs"):
            capture.validate_capture_plan(pack)

    def test_unsupported_answer_type_is_rejected_before_emulator_start(self) -> None:
        pack = copy.deepcopy(self.pack)
        pack["lessons"][0]["activities"][0]["answerKey"]["evaluationType"] = "unknown"
        with self.assertRaisesRegex(ValueError, "unsupported screenshot evaluation type"):
            capture.validate_capture_plan(pack)


class PngValidationTests(unittest.TestCase):
    def test_valid_realistic_png_passes_integrity_and_resolution_checks(self) -> None:
        self.assertEqual(capture.validate_png(make_png(), "test.png"), (720, 1280))

    def test_png_with_corrupt_crc_is_rejected(self) -> None:
        data = bytearray(make_png())
        data[29] ^= 0x01
        with self.assertRaisesRegex(RuntimeError, "CRC validation"):
            capture.validate_png(bytes(data), "corrupt.png")

    def test_uniform_png_is_rejected_as_blank(self) -> None:
        with self.assertRaisesRegex(RuntimeError, "visually uniform"):
            capture.validate_png(make_png(varied=False), "blank.png")


if __name__ == "__main__":
    unittest.main(verbosity=2)
