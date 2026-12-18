#!/usr/bin/env python3
"""Static accessibility source guard for the four World 2 Section 6 Compose previews.

This verifies source-level affordances only. It does not replace runtime TalkBack,
font-scale, RTL, contrast, or physical-device QA.
"""
from __future__ import annotations

from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]

SOURCES = {
    "combine_screen": ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World2CombineVerticalSliceScreen.kt",
    "remove_screen": ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World2RemoveVerticalSliceScreen.kt",
    "pattern_screen": ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World2RepeatPatternVerticalSliceScreen.kt",
    "symmetry_screen": ROOT / "android/app/src/main/java/com/mathadventure/app/ui/World2SymmetryVerticalSliceScreen.kt",
    "arithmetic_boards": ROOT / "android/app/src/main/java/com/mathadventure/app/ui/activities/ArithmeticActivityRenderers.kt",
    "pattern_boards": ROOT / "android/app/src/main/java/com/mathadventure/app/ui/activities/PatternActivityRenderers.kt",
    "geometry_boards": ROOT / "android/app/src/main/java/com/mathadventure/app/ui/activities/GeometryActivityRenderers.kt",
    "shared_tokens": ROOT / "android/app/src/main/java/com/mathadventure/app/ui/components/PlayfulLearningComponents.kt",
    "lesson_shell": ROOT / "android/app/src/main/java/com/mathadventure/app/ui/LessonExperienceComponents.kt",
    "combine_test": ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World2CombineVerticalSliceScreenTest.kt",
    "remove_test": ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World2RemoveVerticalSliceScreenTest.kt",
    "pattern_test": ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World2RepeatPatternVerticalSliceScreenTest.kt",
    "symmetry_test": ROOT / "android/app/src/androidTest/java/com/mathadventure/app/ui/World2SymmetryVerticalSliceScreenTest.kt",
}


def fail(message: str) -> None:
    print(f"FAIL: {message}", file=sys.stderr)
    raise SystemExit(1)


def read_sources() -> dict[str, str]:
    result: dict[str, str] = {}
    for name, path in SOURCES.items():
        if not path.is_file():
            fail(f"required source file is missing: {path.relative_to(ROOT)}")
        result[name] = path.read_text(encoding="utf-8")
    return result


def require(source: str, fragment: str, label: str) -> None:
    if fragment not in source:
        fail(f"accessibility/touch-target contract missing: {label}")


def main() -> int:
    src = read_sources()

    # Group-combination tokens are keyboard/screen-reader discoverable actions
    # with a 48dp minimum touch target; physical-only cards expose a useful label.
    require(src["arithmetic_boards"], "minimumTouchTarget = 48.dp", "combine token minimum touch target")
    require(src["arithmetic_boards"], "objectNameFa = ActivityAccessibilityText.objectInGroupLabel", "localized combine token name")
    require(src["shared_tokens"], "minimumTouchTarget.coerceAtLeast(48.dp)", "shared token enforces >=48dp")
    require(src["shared_tokens"], "if (onClick != null) role = Role.Button", "shared token exposes button role")
    require(src["combine_screen"], 'contentDescription = "$label، $count شیء برای دست‌ورزی واقعی"', "physical group card description")

    # Removal and restoration actions must remain individually named and at least 48dp.
    require(src["arithmetic_boards"], "Modifier.padding(3.dp).size(48.dp).clickable(enabled = enabled, role = Role.Button)", "remove object 48dp action target")
    require(src["arithmetic_boards"], "contentDescription = if (objectNameFa == \"مهره\") ActivityAccessibilityText.objectActionLabel", "localized remove/restore action description")
    require(src["arithmetic_boards"], "stateDescription = \"$objectNameFa هنوز برداشته نشده\"", "removal state description")
    require(src["remove_screen"], "modifier = Modifier.fillMaxWidth().height(50.dp)", "physical removal acknowledgement touch height")

    # Pattern answers, tiles, slots, undo and reset controls expose labels and states.
    require(src["pattern_boards"], ".fillMaxWidth().heightIn(min = 64.dp)", "pattern choice minimum height")
    require(src["pattern_boards"], "Modifier.size(58.dp).semantics", "pattern tile touch target")
    require(src["pattern_boards"], "Modifier.size(60.dp).semantics", "pattern slot geometry")
    require(src["pattern_boards"], "contentDescription = \"گزینهٔ", "pattern option accessible name")
    require(src["pattern_boards"], "contentDescription = \"قطعهٔ", "pattern tile accessible name")
    require(src["pattern_boards"], "stateDescription = if (placed)", "pattern tile placement state")
    require(src["pattern_boards"], "بازگرداندن آخرین قطعهٔ الگو", "pattern undo accessible name")
    require(src["pattern_boards"], "شروع دوبارهٔ چیدن الگو", "pattern reset accessible name")

    # Every symmetry cell carries row/column context and an explicit selection state.
    require(src["geometry_boards"], "modifier = Modifier.size(48.dp)", "symmetry cell minimum 48dp")
    require(src["geometry_boards"], "contentDescription = description", "symmetry cell accessible name")
    require(src["geometry_boards"], "سطر ${(row + 1).toPersianDigits()} ستون ${(column + 1).toPersianDigits()}", "symmetry coordinates announced to TalkBack")
    require(src["geometry_boards"], "stateDescription = when {", "symmetry cell state announced")
    require(src["geometry_boards"], 'contentDescription = "محور تقارن"', "symmetry axis accessible name")

    # Shared lesson controls retain a comfortable hit area and localized labels.
    require(src["lesson_shell"], "TextButton(onClick = onExit, modifier = Modifier.heightIn(min = 48.dp))", "lesson exit control minimum height")
    require(src["lesson_shell"], 'contentDescription = if (expanded) "بستن داستان" else "نمایش داستان"', "lesson story toggle label")
    require(src["lesson_shell"], 'contentDescription = if (showHint) "بستن راهنمای مرحله" else "نمایش راهنمای مرحله"', "lesson hint toggle label")

    # The Continue button lives in Scaffold.bottomBar, outside the scrollable body.
    # Instrumentation must click it directly rather than calling performScrollTo().
    for name in ("combine_test", "remove_test", "pattern_test", "symmetry_test"):
        require(src[name], 'onNodeWithText("ادامه ماجراجویی").performClick()', f"{name} direct footer click")
        if 'onNodeWithText("ادامه ماجراجویی").performScrollTo()' in src[name]:
            fail(f"{name} must not scroll the fixed Scaffold footer before clicking it")

    print("PASS: World 2 Section 6 source-level accessibility contracts")
    print("PASS: 48dp minimums for core action targets; 58/60/64dp pattern controls")
    print("PASS: localized labels, button roles, row/column context, and selection states")
    print("NOTE: runtime TalkBack, RTL layout, 2.0x font scale, contrast, and real-device QA remain separate gates")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
