#!/usr/bin/env python3
"""Validate the Android runtime illustration pack and its Compose references."""
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
DRAWABLES = ROOT / "android/app/src/main/res/drawable-nodpi"
UI = ROOT / "android/app/src/main/java/com/mathadventure/app/ui"
APP = (UI / "MathAdventureApp.kt").read_text(encoding="utf-8")
EXPECTED = [
    "mascot_idle", "mascot_hint", "mascot_celebrate", "mascot_point", "mascot_success", "mascot_surprise",
    "world_counting_garden", "world_number_camp", "world_symbol_city", "world_tens_island", "world_problem_land",
]
SCENE_ASSETS = [
    "stage_scene_counting", "stage_scene_pattern", "stage_scene_compare", "stage_scene_number_path",
    "stage_scene_five_frame", "stage_scene_shapes_data", "stage_scene_combine_remove", "stage_scene_celebration",
]
ILLUSTRATIONS = (UI / "KidFriendlyIllustrations.kt").read_text(encoding="utf-8")
errors = []
for name in EXPECTED:
    path = DRAWABLES / f"{name}.webp"
    if not path.exists():
        errors.append(f"missing: {name}.webp")
        continue
    with Image.open(path) as image:
        if image.format != "WEBP":
            errors.append(f"not lossless WebP: {name}")
        if image.size != (512, 512):
            errors.append(f"unexpected dimensions: {name} {image.size}")
        if image.mode != "RGBA":
            errors.append(f"missing alpha channel: {name} mode={image.mode}")
        if name.startswith("mascot_") and image.getchannel("A").getextrema()[0] != 0:
            errors.append(f"mascot background is not transparent: {name}")
    if name not in APP and name not in (UI / "ActivityPromptRenderer.kt").read_text(encoding="utf-8"):
        errors.append(f"asset not referenced by Compose source: {name}")
    if (DRAWABLES / f"{name}.png").exists():
        errors.append(f"legacy duplicate PNG remains beside WebP: {name}")
    if (ROOT / "04_Visual_Assets/Generated_Runtime_Assets_2026-11-27" / f"{name}.png").exists():
        errors.append(f"duplicated runtime asset remains in visual handoff folder: {name}")

for name in SCENE_ASSETS:
    path = DRAWABLES / f"{name}.webp"
    if not path.exists():
        errors.append(f"missing stage scene: {name}.webp")
        continue
    with Image.open(path) as image:
        if image.format != "WEBP" or image.size != (512, 512) or image.mode not in ("RGB", "RGBA"):
            errors.append(f"stage scene must be 512x512 opaque WebP: {name} {image.size} {image.mode}")
    if name not in ILLUSTRATIONS:
        errors.append(f"stage scene is not mapped in Compose illustrations: {name}")

launcher = Image.open(DRAWABLES / "ic_launcher_foreground.png")
if launcher.size != (432, 432) or launcher.mode != "RGBA":
    errors.append(f"launcher foreground must be transparent 432x432; found {launcher.size} {launcher.mode}")
if (ROOT / "04_Visual_Assets/Generated_Runtime_Assets_2026-11-27" / "ic_launcher_foreground.png").exists():
    errors.append("duplicated launcher foreground remains in visual handoff folder")
manifest = (ROOT / "android/app/src/main/AndroidManifest.xml").read_text(encoding="utf-8")
icon_xml = ROOT / "android/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml"
colors_xml = ROOT / "android/app/src/main/res/values/colors.xml"
if 'android:icon="@mipmap/ic_launcher"' not in manifest or not icon_xml.is_file() or not colors_xml.is_file():
    errors.append("adaptive launcher icon is not fully wired into Android resources/manifest")

for route in ("LESSON_INTRO", "LESSON_COMPLETE"):
    if route not in APP:
        errors.append(f"missing vertical-slice route: {route}")

if errors:
    for error in errors:
        print(f"FAIL: {error}")
    raise SystemExit(1)

print(f"PASS: {len(EXPECTED)} core WebP + {len(SCENE_ASSETS)} 512x512 scene illustrations + PNG adaptive launcher icon validated; lesson intro/completion routes present.")
