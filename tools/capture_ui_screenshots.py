#!/usr/bin/env python3
"""Capture genuine Math Adventure Android screens on an emulator."""
from __future__ import annotations

import json
import os
import re
import subprocess
import sys
import time
import unicodedata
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


def find_target(root: ET.Element, predicate: Callable[[ET.Element], bool], clickable: bool = True):
    parents = {child: parent for parent in root.iter() for child in list(parent)}
    for candidate in root.iter():
        if not predicate(candidate):
            continue
        target = candidate
        if clickable:
            current: ET.Element | None = candidate
            target = candidate
            while current is not None:
                if current.attrib.get("clickable") == "true" and center(current):
                    target = current
                    break
                current = parents.get(current)
        if center(target):
            return target
    return None


def wait_target(predicate, description: str, clickable: bool = True, timeout: float = 30):
    deadline = time.time() + timeout
    last_seen: list[str] = []
    while time.time() < deadline:
        root = hierarchy()
        last_seen = visible_texts(root)
        target = find_target(root, predicate, clickable)
        if target is not None:
            return root, target
        time.sleep(0.6)
    raise RuntimeError(
        f"Timed out waiting for {description}. Visible UI: {' | '.join(last_seen[:45])}"
    )


def display_size() -> tuple[int, int]:
    output = command("shell", "wm", "size")
    match = re.search(r"(?:Physical|Override) size:\\s*(\\d+)x(\\d+)", output)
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
    path = OUT / name
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(data)
    if len(data) < 10_000 or not data.startswith(b"\x89PNG\r\n\x1a\n"):
        raise RuntimeError(f"Screenshot {name} is missing or invalid")
    CAPTURES.append((name, note, len(data)))


def main() -> None:
    if not APK.exists():
        raise FileNotFoundError(f"Debug APK not found: {APK}")
    data = json.loads(PACK.read_text(encoding="utf-8"))
    lesson = data["lessons"][0]
    lesson_title = lesson["titleFa"]
    activities = {item["activityId"]: item for item in lesson["activities"]}
    ordered_ids = [
        activity_id
        for stage in lesson["stageMap"]
        for activity_id in stage.get("activityIds", [])
    ]
    ordered_activities = [activities[item] for item in ordered_ids]
    if not ordered_activities:
        raise RuntimeError("The first lesson StageMap contains no activity IDs")

    OUT.mkdir(parents=True, exist_ok=True)
    for old_file in OUT.glob("*.png"):
        old_file.unlink()

    command("shell", "settings", "put", "system", "font_scale", "1.0")
    command("shell", "settings", "put", "global", "animator_duration_scale", "0")
    command("shell", "settings", "put", "global", "transition_animation_scale", "0")
    command("shell", "settings", "put", "global", "window_animation_scale", "0")
    command("install", "-r", str(APK), timeout=180)
    command("shell", "pm", "clear", PACKAGE, timeout=60)
    command("shell", "am", "force-stop", PACKAGE)
    command("shell", "am", "start", "-n", ACTIVITY)
    wait_target(
        lambda node: normalize(node.attrib.get("text", "")) in {"شروع ماجراجویی", "ادامهٔ ماجراجویی"},
        "Home screen", timeout=60,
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


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"SCREENSHOT CAPTURE FAILED: {exc}", file=sys.stderr)
        try:
            print("Visible UI at failure:", " | ".join(visible_texts(hierarchy())[:80]), file=sys.stderr)
        except Exception:
            pass
        raise
