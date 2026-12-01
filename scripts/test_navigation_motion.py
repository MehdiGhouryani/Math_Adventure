#!/usr/bin/env python3
"""Contract for RTL-aware Navigation Compose transitions and Reduce Motion."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
NAVIGATION = ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt"
source = NAVIGATION.read_text(encoding="utf-8")

required = (
    "val reduceMotion = LocalReduceMotion.current",
    "enterTransition = {",
    "exitTransition = {",
    "popEnterTransition = {",
    "popExitTransition = {",
    "AnimatedContentTransitionScope.SlideDirection.Start",
    "AnimatedContentTransitionScope.SlideDirection.End",
    "fadeIn(animationSpec = tween(durationMillis = 170))",
    "fadeOut(animationSpec = tween(durationMillis = 130))",
    "slideIntoContainer(",
    "slideOutOfContainer(",
)

for token in required:
    if token not in source:
        raise SystemExit(f"FAIL: Navigation Compose motion contract is missing {token}")

sections = {
    "enterTransition": source.split("enterTransition = {", 1)[1].split("exitTransition = {", 1)[0],
    "exitTransition": source.split("exitTransition = {", 1)[1].split("popEnterTransition = {", 1)[0],
    "popEnterTransition": source.split("popEnterTransition = {", 1)[1].split("popExitTransition = {", 1)[0],
    "popExitTransition": source.split("popExitTransition = {", 1)[1].split("\\n    ) {\\n        composable", 1)[0],
}

for name, section in sections.items():
    is_enter_transition = name in ("enterTransition", "popEnterTransition")
    expected_none = "EnterTransition.None" if is_enter_transition else "ExitTransition.None"
    if "if (reduceMotion)" not in section or expected_none not in section:
        raise SystemExit(f"FAIL: {name} must disable motion when Reduce Motion is enabled")

for name in ("enterTransition", "exitTransition"):
    if "SlideDirection.Start" not in sections[name]:
        raise SystemExit(f"FAIL: forward {name} must follow logical Start in RTL/LTR")

for name in ("popEnterTransition", "popExitTransition"):
    if "SlideDirection.End" not in sections[name]:
        raise SystemExit(f"FAIL: back-stack {name} must follow logical End in RTL/LTR")

if "SlideDirection.Left" in source or "SlideDirection.Right" in source:
    raise SystemExit("FAIL: navigation must use logical Start/End, not hard-coded physical directions")

print("PASS: forward/back transitions use logical RTL-aware directions and become motionless under Reduce Motion.")
