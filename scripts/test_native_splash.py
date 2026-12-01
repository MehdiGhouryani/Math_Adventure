#!/usr/bin/env python3
"""Static contract for the native Android splash screen and its startup theme."""
from __future__ import annotations

import sys
import tomllib
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ANDROID_NS = "{http://schemas.android.com/apk/res/android}"


def read(relative: str) -> str:
    path = ROOT / relative
    if not path.is_file():
        raise SystemExit(f"FAIL: required splash resource is missing: {relative}")
    return path.read_text(encoding="utf-8")


catalog = tomllib.loads(read("android/gradle/libs.versions.toml"))
assert catalog["versions"].get("coreSplashScreen") == "1.2.0", "core-splashscreen version must be pinned to 1.2.0"
assert catalog["libraries"].get("androidx-core-splashscreen", {}).get("module") == "androidx.core:core-splashscreen"
assert catalog["libraries"]["androidx-core-splashscreen"].get("version", {}).get("ref") == "coreSplashScreen"

gradle = read("android/app/build.gradle.kts")
assert "implementation(libs.androidx.core.splashscreen)" in gradle, "SplashScreen dependency is not wired to the Android app"

activity = read("android/app/src/main/java/com/mathadventure/app/MainActivity.kt")
install_index = activity.find("installSplashScreen()")
super_index = activity.find("super.onCreate(savedInstanceState)")
assert install_index >= 0 and super_index > install_index, "installSplashScreen() must run before super.onCreate()"
assert "setKeepOnScreenCondition" not in activity, "Splash screen must not be held for the full content load"

manifest = ET.fromstring(read("android/app/src/main/AndroidManifest.xml"))
application = manifest.find("application")
assert application is not None
assert application.attrib.get(ANDROID_NS + "theme") == "@style/Theme.MathAdventure"
main = application.find("activity")
assert main is not None and main.attrib.get(ANDROID_NS + "name") == ".MainActivity"
assert main.attrib.get(ANDROID_NS + "theme") == "@style/Theme.MathAdventure.Splash"

themes = ET.fromstring(read("android/app/src/main/res/values/themes.xml"))
styles = {style.attrib["name"]: style for style in themes.findall("style")}
base = styles.get("Theme.MathAdventure")
splash = styles.get("Theme.MathAdventure.Splash")
assert base is not None, "Base application theme is missing"
assert splash is not None, "Splash theme is missing"
assert splash.attrib.get("parent") == "Theme.SplashScreen.IconBackground"
items = {item.attrib["name"]: (item.text or "").strip() for item in splash.findall("item")}
assert items.get("windowSplashScreenBackground") == "@color/launcher_background"
assert items.get("windowSplashScreenAnimatedIcon") == "@drawable/ic_launcher_foreground"
assert items.get("windowSplashScreenIconBackgroundColor") == "@color/launcher_background"
assert items.get("postSplashScreenTheme") == "@style/Theme.MathAdventure"
base_items = {item.attrib["name"]: (item.text or "").strip() for item in base.findall("item")}
for name in ("android:windowBackground", "android:statusBarColor", "android:navigationBarColor"):
    assert base_items.get(name) == "@color/launcher_background", f"Base window color mismatch: {name}"
assert base_items.get("android:windowLightStatusBar") == "true"
assert "android:windowLightNavigationBar" not in base_items, "API 27 navigation-bar item must not leak into minSdk 26 resources"

api_27_themes = ET.fromstring(read("android/app/src/main/res/values-v27/themes.xml"))
api_27_styles = {style.attrib["name"]: style for style in api_27_themes.findall("style")}
api_27_base = api_27_styles.get("Theme.MathAdventure")
assert api_27_base is not None, "API 27 base theme overlay is missing"
api_27_items = {item.attrib["name"]: (item.text or "").strip() for item in api_27_base.findall("item")}
assert api_27_items.get("android:windowLightNavigationBar") == "true"

default_config = gradle.split("defaultConfig {", 1)[1].split("}", 1)[0]
assert "minSdk = 26" in default_config, "Native splash change must preserve the existing minimum SDK"

icon_path = ROOT / "android/app/src/main/res/drawable-nodpi/ic_launcher_foreground.png"
assert icon_path.is_file(), "Splash icon must reuse the existing launcher foreground asset"

print("PASS: native SplashScreen dependency, theme handoff, icon and MainActivity lifecycle are wired correctly.")
