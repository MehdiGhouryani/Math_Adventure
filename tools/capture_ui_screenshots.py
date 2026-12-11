#!/usr/bin/env python3
"""Capture genuine Math Adventure Android screens on an emulator."""
from __future__ import annotations

import json
import os
import re
import subprocess
import struct
import sys
import time
import traceback
import unicodedata
import zlib
import xml.etree.ElementTree as ET
from pathlib import Path
from typing import Callable

ROOT = Path(__file__).resolve().parents[1]
APK = ROOT / "android/app/build/outputs/apk/debug/app-debug.apk"
PACK = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
OUT = ROOT / "artifacts/ui-screenshots"
REMOTE_XML = "/sdcard/math_adventure_window.xml"
PACKAGE = "com.mathadventure.app"
ACTIVITY = "com.mathadventure.app/.MainActivity"
PERSIAN_DIGITS = "۰۱۲۳۴۵۶۷۸۹"
ADB = os.environ.get("ADB", "adb")
CAPTURES: list[tuple[str, str, int]] = []


def command(*args: str, binary: bool = False, timeout: int = 45):
    result = subprocess.run(
        [ADB, *args], check=False, capture_output=True,
        text=not binary, timeout=timeout,
    )
    if result.returncode != 0:
        stderr = result.stderr if isinstance(result.stderr, str) else result.stderr.decode("utf-8", "replace")
        raise RuntimeError(f"adb {' '.join(args)} failed ({result.returncode}): {stderr[-1200:]}")
    return result.stdout


def persian_digits(value: int) -> str:
    return "".join(PERSIAN_DIGITS[int(char)] if char.isdigit() else char for char in str(value))


def normalize(value: str) -> str:
    return " ".join(unicodedata.normalize("NFC", value or "").split())


def validate_capture_plan(data: dict) -> tuple[dict, list[dict]]:
    """Validate every activity the screenshot journey will execute before touching the emulator."""
    lessons = data.get("lessons")
    if not isinstance(lessons, list) or not lessons:
        raise ValueError("Pilot Pack contains no lessons")

    lesson = lessons[0]
    activities = lesson.get("activities", [])
    if not isinstance(activities, list) or not activities:
        raise ValueError("The first lesson contains no activities")

    activity_ids = [item.get("activityId") for item in activities]
    if any(not isinstance(item, str) or not item for item in activity_ids):
        raise ValueError("Every activity must have a non-empty activityId")
    if len(activity_ids) != len(set(activity_ids)):
        raise ValueError("The first lesson contains duplicate activity IDs")

    activity_by_id = {item["activityId"]: item for item in activities}
    stage_map = lesson.get("stageMap", [])
    if not isinstance(stage_map, list) or not stage_map:
        raise ValueError("The first lesson has no StageMap")

    ordered_ids = [
        activity_id
        for stage in stage_map
        for activity_id in stage.get("activityIds", [])
    ]
    if len(ordered_ids) != len(set(ordered_ids)):
        raise ValueError("StageMap contains duplicate activity IDs")
    if set(ordered_ids) != set(activity_by_id):
        raise ValueError("StageMap must reference every lesson activity exactly once")

    ordered_activities = [activity_by_id[item] for item in ordered_ids]
    for activity in ordered_activities:
        activity_id = activity["activityId"]
        answer_key = activity.get("answerKey", {})
        evaluation_type = answer_key.get("evaluationType")
        expected = answer_key.get("expected")
        prompt_data = activity.get("interaction", {}).get("promptData", {})

        if evaluation_type == "unique_selection":
            objects = prompt_data.get("objects", [])
            if not isinstance(expected, list) or not expected:
                raise ValueError(f"{activity_id}: unique_selection requires expected object IDs")
            object_ids = [item.get("id") for item in objects]
            if (
                not objects
                or len(object_ids) != len(set(object_ids))
                or set(object_ids) != set(expected)
                or len(object_ids) != len(expected)
            ):
                raise ValueError(f"{activity_id}: expected IDs must match countable prompt objects exactly")
            asset_ids = {item.get("assetId", "") for item in objects}
            if len(asset_ids) != 1:
                raise ValueError(f"{activity_id}: screenshot automation requires one consistent object label family")

        elif evaluation_type == "numeric_value":
            options = prompt_data.get("answerOptions", [])
            if type(expected) is not int or expected not in options:
                raise ValueError(f"{activity_id}: numeric answer must be an integer present in answerOptions")
        else:
            raise ValueError(f"{activity_id}: unsupported screenshot evaluation type {evaluation_type!r}")

    return lesson, ordered_activities


def hierarchy() -> ET.Element:
    last_error = ""
    for _ in range(4):
        try:
            command("shell", "uiautomator", "dump", "--compressed", REMOTE_XML, timeout=30)
            return ET.fromstring(command("shell", "cat", REMOTE_XML, timeout=15))
        except Exception as exc:
            last_error = str(exc)
            time.sleep(0.7)
    raise RuntimeError(f"Could not read Android accessibility hierarchy: {last_error}")


def visible_texts(root: ET.Element) -> list[str]:
    values: list[str] = []
    for node in root.iter():
        for key in ("text", "content-desc"):
            value = normalize(node.attrib.get(key, ""))
            if value and value not in values:
                values.append(value)
    return values


def center(node: ET.Element) -> tuple[int, int] | None:
    match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.attrib.get("bounds", ""))
    if not match:
        return None
    left, top, right, bottom = map(int, match.groups())
    if right <= left or bottom <= top:
        return None
    return (left + right) // 2, (top + bottom) // 2


def click(node: ET.Element, description: str) -> None:
    """Tap the center of a verified, enabled Android accessibility node through adb."""
    if node.attrib.get("clickable") != "true":
        raise RuntimeError(f"Refusing to tap non-clickable target: {description}")
    if node.attrib.get("enabled", "true") != "true":
        raise RuntimeError(f"Refusing to tap disabled target: {description}")

    point = center(node)
    if point is None:
        raise RuntimeError(f"Target has no usable accessibility bounds: {description}")

    width, height = display_size()
    x, y = point
    if not (0 <= x < width and 0 <= y < height):
        raise RuntimeError(
            f"Target is outside the visible display ({x}, {y} not within {width}x{height}): {description}"
        )

    command("shell", "input", "tap", str(x), str(y), timeout=15)
    print(f"TAPPED: {description} at ({x}, {y})", flush=True)
    time.sleep(0.35)


def validate_png(data: bytes, name: str) -> tuple[int, int]:
    """Validate PNG chunk integrity, decoded dimensions and non-trivial visible image content."""
    signature = b"\x89PNG\r\n\x1a\n"
    if len(data) < 10_000 or not data.startswith(signature):
        raise RuntimeError(f"Screenshot {name} is missing, too small or not a PNG")

    offset = len(signature)
    ihdr = None
    idat = bytearray()
    saw_iend = False
    while offset + 12 <= len(data):
        chunk_length = struct.unpack_from(">I", data, offset)[0]
        chunk_type = data[offset + 4:offset + 8]
        payload_start = offset + 8
        payload_end = payload_start + chunk_length
        chunk_end = payload_end + 4
        if chunk_end > len(data):
            raise RuntimeError(f"Screenshot {name} contains a truncated PNG chunk")

        payload = data[payload_start:payload_end]
        expected_crc = struct.unpack_from(">I", data, payload_end)[0]
        actual_crc = zlib.crc32(chunk_type + payload) & 0xFFFFFFFF
        if expected_crc != actual_crc:
            raise RuntimeError(f"Screenshot {name} failed PNG CRC validation in {chunk_type!r}")

        if chunk_type == b"IHDR":
            if ihdr is not None or offset != len(signature) or len(payload) != 13:
                raise RuntimeError(f"Screenshot {name} has an invalid PNG header")
            ihdr = struct.unpack(">IIBBBBB", payload)
        elif chunk_type == b"IDAT":
            idat.extend(payload)
        elif chunk_type == b"IEND":
            if chunk_length != 0:
                raise RuntimeError(f"Screenshot {name} has an invalid IEND chunk")
            saw_iend = True
            offset = chunk_end
            break

        offset = chunk_end

    if ihdr is None or not idat or not saw_iend or offset != len(data):
        raise RuntimeError(f"Screenshot {name} is incomplete or has trailing data")

    width, height, bit_depth, color_type, compression, filter_method, interlace = ihdr
    if width < 720 or height < 1280:
        raise RuntimeError(f"Screenshot {name} resolution is too small: {width}x{height}")
    if bit_depth != 8 or color_type not in (2, 6) or compression != 0 or filter_method != 0 or interlace != 0:
        raise RuntimeError(f"Screenshot {name} uses an unsupported PNG pixel format")

    channels = 3 if color_type == 2 else 4
    try:
        decoded = zlib.decompress(bytes(idat))
    except zlib.error as exc:
        raise RuntimeError(f"Screenshot {name} has invalid compressed pixel data: {exc}") from exc

    row_bytes = width * channels
    if len(decoded) != height * (row_bytes + 1):
        raise RuntimeError(f"Screenshot {name} pixel data does not match its declared dimensions")

    sampled_values: set[int] = set()
    y_step = max(1, height // 32)
    x_step = max(1, width // 32)
    for y in range(0, height, y_step):
        row_start = y * (row_bytes + 1) + 1
        for x in range(0, width, x_step):
            pixel_start = row_start + x * channels
            sampled_values.update(decoded[pixel_start:pixel_start + min(3, channels)])
    if len(sampled_values) < 16:
        raise RuntimeError(f"Screenshot {name} appears blank or visually uniform")

    return width, height


def find_target(root: ET.Element, predicate: Callable[[ET.Element], bool], clickable: bool = True):
    parents = {child: parent for parent in root.iter() for child in list(parent)}
    for candidate in root.iter():
        if not predicate(candidate):
            continue
        target = candidate
        if clickable:
            current: ET.Element | None = candidate
            target = None
            while current is not None:
                if (
                    current.attrib.get("clickable") == "true"
                    and current.attrib.get("enabled", "true") == "true"
                    and center(current)
                ):
                    target = current
                    break
                current = parents.get(current)
            if target is None:
                continue
        if center(target):
            return target
    return None

def recover_system_ui_anr(root: ET.Element) -> bool:
    """Dismiss only Android's System UI ANR dialog; never hide an app's own ANR."""
    texts = visible_texts(root)
    if "System UI isn't responding" not in texts:
        return False

    wait_target_node = find_target(
        root,
        lambda node: (
            normalize(node.attrib.get("resource-id", "")) == "android:id/aerr_wait"
            or normalize(node.attrib.get("text", "")) == "Wait"
        ),
    )
    if wait_target_node is None:
        raise RuntimeError(
            "System UI ANR dialog is visible, but its enabled 'Wait' action could not be found"
        )

    click(wait_target_node, "System UI recovery — Wait")
    print("RECOVERED: dismissed the Android System UI ANR dialog with Wait", flush=True)
    time.sleep(2.0)
    return True


def wait_target(predicate, description: str, clickable: bool = True, timeout: float = 30):
    deadline = time.time() + timeout
    last_seen: list[str] = []
    while time.time() < deadline:
        root = hierarchy()
        last_seen = visible_texts(root)
        if recover_system_ui_anr(root):
            continue
        target = find_target(root, predicate, clickable)
        if target is not None:
            return root, target
        time.sleep(0.6)
    raise RuntimeError(
        f"Timed out waiting for {description}. Visible UI: {' | '.join(last_seen[:45])}"
    )


def display_size() -> tuple[int, int]:
    output = command("shell", "wm", "size")
    match = re.search(r"(?:Physical|Override) size:\s*(\d+)x(\d+)", output)
    return (int(match.group(1)), int(match.group(2))) if match else (1080, 1920)


def scroll_for_target(width: int, height: int, point: tuple[int, int] | None = None) -> None:
    x = width // 2
    if point and point[1] < 0:
        start, end = height // 4, height * 4 // 5
    else:
        start, end = height * 4 // 5, height // 3
    command("shell", "input", "swipe", str(x), str(start), str(x), str(end), "450")
    time.sleep(0.7)


def tap_matching(predicate, description: str, timeout: float = 35) -> None:
    width, height = display_size()
    deadline = time.time() + timeout
    last_scroll = 0.0
    while time.time() < deadline:
        root = hierarchy()
        if recover_system_ui_anr(root):
            continue
        target = find_target(root, predicate)
        point = center(target) if target is not None else None
        if point and 0 <= point[0] < width and 0 <= point[1] < height:
            click(target, description)
            return
        now = time.time()
        if now - last_scroll >= 1.5:
            scroll_for_target(width, height, point)
            last_scroll = time.time()
        else:
            time.sleep(0.4)
    raise RuntimeError(f"Could not tap {description} after scrolling the screen")


def tap_text(label: str) -> None:
    expected = normalize(label)
    def predicate(node: ET.Element) -> bool:
        return expected in {
            normalize(node.attrib.get("text", "")),
            normalize(node.attrib.get("content-desc", "")),
        }
    tap_matching(predicate, f"text '{label}'")


def tap_lesson(title: str) -> None:
    expected_desc = normalize("درس " + title)
    expected_text = normalize(title)
    def predicate(node: ET.Element) -> bool:
        return (
            normalize(node.attrib.get("content-desc", "")) == expected_desc
            or normalize(node.attrib.get("text", "")) == expected_text
        )
    tap_matching(predicate, f"lesson '{title}'", timeout=45)


def tap_numeric_answer(value: int) -> None:
    candidates = {
        persian_digits(value), str(value),
        str(value).translate(str.maketrans("0123456789", "٠١٢٣٤٥٦٧٨٩")),
    }
    def predicate(node: ET.Element) -> bool:
        return normalize(node.attrib.get("text", "")) in candidates
    _, target = wait_target(predicate, f"numeric answer {value}", timeout=30)
    click(target, f"answer {value}")


def tap_countable_objects(activity: dict) -> None:
    expected = activity.get("answerKey", {}).get("expected", [])
    prompt_data = activity.get("interaction", {}).get("promptData", {})
    objects = prompt_data.get("objects", [])
    if not objects:
        raise RuntimeError(f"{activity.get('activityId')} has no countable objects")
    asset_id = objects[0].get("assetId", "")
    object_name = "برگ" if asset_id.startswith("leaf") else "مهره"
    count = len(expected) if isinstance(expected, list) and expected else len(objects)
    for index in range(1, count + 1):
        label = f"{object_name} شماره {persian_digits(index)}"
        def predicate(node: ET.Element, wanted: str = label) -> bool:
            return normalize(node.attrib.get("content-desc", "")) == wanted
        _, target = wait_target(predicate, f"object '{label}'", timeout=25)
        click(target, label)
    wait_target(
        lambda node: normalize(node.attrib.get("text", "")) in {"بازی بعدی", "پایان درس"},
        "feedback after count selection", timeout=25,
    )


def capture(name: str, note: str) -> None:
    time.sleep(1.2)
    data = command("exec-out", "screencap", "-p", binary=True, timeout=30)
    width, height = validate_png(data, name)
    path = OUT / name
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(data)
    CAPTURES.append((name, note, len(data)))
    print(f"CAPTURED: {name} ({width}x{height}, {len(data):,} bytes)", flush=True)

def main() -> None:
    if not APK.exists():
        raise FileNotFoundError(f"Debug APK not found: {APK}")
    data = json.loads(PACK.read_text(encoding="utf-8"))
    lesson, ordered_activities = validate_capture_plan(data)
    lesson_title = lesson["titleFa"]

    OUT.mkdir(parents=True, exist_ok=True)
    for old_file in OUT.glob("*.png"):
        old_file.unlink()

    command("shell", "settings", "put", "system", "font_scale", "1.0")
    command("shell", "settings", "put", "global", "animator_duration_scale", "0")
    command("shell", "settings", "put", "global", "transition_animation_scale", "0")
    command("shell", "settings", "put", "global", "window_animation_scale", "0")
    # Each GitHub-hosted job provisions a brand-new AVD. Re-clearing package data
    # after install only adds PackageManager broadcasts during the fragile first boot.
    command("install", "-r", str(APK), timeout=180)
    command("shell", "am", "start", "-n", ACTIVITY)
    wait_target(
        lambda node: normalize(node.attrib.get("text", "")) in {"شروع ماجراجویی", "ادامهٔ ماجراجویی"},
        "Home screen", timeout=150,
    )
    capture("01-home.png", "Home screen after fresh install")

    tap_text("نقشه یادگیری")
    wait_target(
        lambda node: normalize(node.attrib.get("text", "")) == "نقشهٔ پایه اول",
        "learning map title", clickable=False, timeout=35,
    )
    capture("02-learning-map.png", "Learning map and first world")
    tap_lesson(lesson_title)
    wait_target(
        lambda node: normalize(node.attrib.get("text", "")) == "شروع بازی!",
        "Lesson Intro primary action", timeout=35,
    )
    capture("03-lesson-intro.png", "Lesson introduction before starting the game")
    tap_text("شروع بازی!")
    wait_target(
        lambda node: normalize(node.attrib.get("text", "")) == "راهنمایی ۰/۲",
        "first Pilot activity", clickable=False, timeout=50,
    )
    capture("04-activity.png", "First live activity before interaction")

    first = ordered_activities[0]
    if first.get("answerKey", {}).get("evaluationType") == "unique_selection":
        tap_countable_objects(first)
    else:
        expected = first.get("answerKey", {}).get("expected")
        if not isinstance(expected, int):
            raise RuntimeError("Unsupported first activity answer type")
        tap_numeric_answer(expected)
    wait_target(
        lambda node: normalize(node.attrib.get("text", "")) in {"بازی بعدی", "پایان درس"},
        "first activity feedback", timeout=30,
    )
    capture("05-activity-feedback.png", "Friendly feedback following a correct answer")
    tap_text("بازی بعدی")

    for index, activity in enumerate(ordered_activities[1:], start=2):
        answer = activity.get("answerKey", {}).get("expected")
        evaluation_type = activity.get("answerKey", {}).get("evaluationType")
        if evaluation_type == "unique_selection":
            tap_countable_objects(activity)
        elif isinstance(answer, int):
            tap_numeric_answer(answer)
        else:
            raise RuntimeError(f"Unsupported activity answer type: {activity.get('activityId')}")
        next_label = "پایان درس" if index == len(ordered_activities) else "بازی بعدی"
        wait_target(
            lambda node, wanted=next_label: normalize(node.attrib.get("text", "")) == wanted,
            f"activity {index} completion action", timeout=30,
        )
        tap_text(next_label)

    wait_target(
        lambda node: normalize(node.attrib.get("text", "")) == "بریم بازی بعدی!",
        "Lesson Complete screen", timeout=45,
    )
    capture("06-lesson-complete.png", "Lesson Complete after the complete lesson flow")
    tap_text("بازگشت به خانه")
    tap_text("انتخاب بازی")
    wait_target(
        lambda node: normalize(node.attrib.get("text", "")) == "کدام بازی را انتخاب می‌کنی؟",
        "Review Library", clickable=False, timeout=35,
    )
    capture("07-review-library.png", "Review Library")

    lines = [
        "# Android UI screenshot capture",
        "",
        f"- Package: {PACKAGE}",
        f"- Git commit: {os.environ.get('GITHUB_SHA', 'local')}",
        "- Emulator profile: Pixel 2, Android API 30, x86_64",
        f"- Lesson: {lesson_title}",
        f"- Activities completed in StageMap order: {len(ordered_activities)}",
        "- Progress exists only on the disposable CI emulator; app data is cleared before each capture.",
        "- Images are genuine emulator screenshots, not design mockups.",
        "",
        "| File | Screen | Size |",
        "|---|---|---:|",
    ]
    lines.extend(f"| {name} | {note} | {size:,} bytes |" for name, note, size in CAPTURES)
    (OUT / "README.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("\n".join(lines))


def save_failure_diagnostics(exc: Exception) -> None:
    """Persist the current screen, UI hierarchy and logcat before the emulator is shut down."""
    OUT.mkdir(parents=True, exist_ok=True)
    (OUT / "failure.txt").write_text(
        f"{type(exc).__name__}: {exc}\n\n{traceback.format_exc()}",
        encoding="utf-8",
    )

    try:
        root = hierarchy()
        (OUT / "failure-ui.xml").write_bytes(ET.tostring(root, encoding="utf-8"))
        (OUT / "failure-visible-ui.txt").write_text(
            "\n".join(visible_texts(root)) + "\n",
            encoding="utf-8",
        )
    except Exception as diagnostic_error:
        (OUT / "failure-ui-error.txt").write_text(str(diagnostic_error), encoding="utf-8")

    try:
        screenshot = command("exec-out", "screencap", "-p", binary=True, timeout=30)
        if screenshot.startswith(b"\x89PNG\r\n\x1a\n"):
            (OUT / "failure-screen.png").write_bytes(screenshot)
    except Exception as diagnostic_error:
        (OUT / "failure-screenshot-error.txt").write_text(str(diagnostic_error), encoding="utf-8")

    try:
        logcat = command("logcat", "-d", "-t", "5000", timeout=45)
        (OUT / "logcat.txt").write_text(logcat, encoding="utf-8", errors="replace")
    except Exception as diagnostic_error:
        (OUT / "logcat-error.txt").write_text(str(diagnostic_error), encoding="utf-8")


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"SCREENSHOT CAPTURE FAILED: {exc}", file=sys.stderr)
        traceback.print_exc()
        try:
            save_failure_diagnostics(exc)
            print(f"Failure diagnostics saved under {OUT}", file=sys.stderr)
        except Exception as diagnostic_error:
            print(f"Could not persist failure diagnostics: {diagnostic_error}", file=sys.stderr)
        raise
