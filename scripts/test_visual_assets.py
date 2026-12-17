#!/usr/bin/env python3
"""Validate the Android runtime illustration pack and its Compose references."""
from copy import deepcopy
import json
import re
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
DRAWABLES = ROOT / "android/app/src/main/res/drawable-nodpi"
UI = ROOT / "android/app/src/main/java/com/mathadventure/app/ui"
APP = "\\n".join(path.read_text(encoding="utf-8") for path in UI.rglob("*.kt"))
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
def asset_ids(value):
    if isinstance(value, list):
        for child in value:
            yield from asset_ids(child)
    elif isinstance(value, dict):
        for key, child in value.items():
            if key in {"assetId", "itemAssetId", "objectAssetId"}:
                yield child
            else:
                yield from asset_ids(child)


# Only the immutable draft may carry these known missing declarations.
# Never exempt missing alt text or incomplete rights metadata.
KNOWN_MISSING = {
    "world-1-0.37.0-draft-001": {
        "g1-shapes-data-001-a6": {"token.default", "bead.teal"},
        "g1-combine-remove-001-a6": {"token.default"},
    }
}


def check_references(pack, artwork):
    token_map = artwork.split("internal fun CountingObjectToken(", 1)[1].split("else -> error", 1)[0]
    tokens = re.findall(r'"([a-z]+\.[a-z]+)"', token_map)
    scenes = re.findall(r'"(g1-[a-z0-9-]+)"\s*-> LessonSceneArtwork', artwork)
    if len(tokens) != len(set(tokens)) or len(scenes) != len(set(scenes)):
        raise ValueError("Duplicate illustration key")
    gaps = {}
    allowed = KNOWN_MISSING.get(pack["contentReleaseId"], {})
    token_set = set(tokens)
    for lesson in pack["lessons"]:
        if lesson["lessonId"] not in scenes:
            raise ValueError("Missing explicit scene: " + lesson["lessonId"])
        for task in lesson["activities"]:
            declared = [a["assetId"] for a in task["assets"]]
            used = set(asset_ids(task["interaction"]["promptData"]))
            if len(set(declared)) != len(declared) or (used | set(declared)) - token_set:
                raise ValueError("Unknown or duplicate token: " + task["activityId"])
            activity_id = task["activityId"]
            missing = used - set(declared)
            unexpected = missing - allowed.get(activity_id, set())
            if unexpected:
                raise ValueError(f"Undeclared illustration in {activity_id}: {sorted(unexpected)}")
            for asset in task["assets"]:
                if asset.get("rightsStatus") != "owned" or not (asset.get("altTextFa") or "").strip():
                    raise ValueError(f"Incomplete illustration metadata in {activity_id}: {asset['assetId']}")
            if missing:
                gaps[activity_id] = sorted(missing)
    if not pack["pack"]["status"].startswith("draft"):
        raise ValueError("Visual release requires independent rights and approval evidence")
    return gaps


pack = json.loads((DRAWABLES.parents[1] / "assets/pilot_pack_01.sample.json").read_text(encoding="utf-8"))
gaps = check_references(pack, ILLUSTRATIONS)
print(f"Visual draft release={pack['contentReleaseId']} approval=pending metadata_gaps={gaps}")
def expect_rejection(candidate, reason):
    try:
        check_references(candidate, ILLUSTRATIONS)
    except ValueError as exc:
        if str(exc).startswith(reason):
            return
        raise
    raise AssertionError(f"Expected rejection: {reason}")


# Exercise isolated mutations without writing to the installed pack.
for field, value in (("rightsStatus", "unknown"), ("altTextFa", "  ")):
    candidate = deepcopy(pack)
    candidate["lessons"][0]["activities"][0]["assets"][0][field] = value
    expect_rejection(candidate, "Incomplete illustration metadata")

candidate = deepcopy(pack)
candidate["lessons"][0]["activities"][0]["assets"].clear()
expect_rejection(candidate, "Undeclared illustration")

if gaps:
    candidate = deepcopy(pack)
    candidate["contentReleaseId"] += "-next"
    expect_rejection(candidate, "Undeclared illustration")

    # Rehearse the next release in memory. Reuse existing declarations only.
    defaults = {"token.default": "نشانگر ساده برای نمایش واحد", "bead.teal": "مهرهٔ گرد فیروزه‌ای"}
    catalog = {
        asset["assetId"]: asset
        for lesson in pack["lessons"]
        for task in lesson["activities"]
        for asset in task["assets"]
        if asset["altTextFa"] == defaults.get(asset["assetId"])
    }
    for lesson in candidate["lessons"]:
        for task in lesson["activities"]:
            for token in gaps.get(task["activityId"], []):
                task["assets"].append(deepcopy(catalog[token]))
    if check_references(candidate, ILLUSTRATIONS):
        raise AssertionError("Candidate still has undeclared illustrations")
    print("PASS: next-draft illustration declarations verified in memory only")

inventory = {name + ".webp" for name in EXPECTED + SCENE_ASSETS} | {"ic_launcher_foreground.png"}
if DRAWABLES.is_symlink() or {p.name for p in DRAWABLES.iterdir()} != inventory:
    errors.append("Unexpected or missing illustration files")
for path in DRAWABLES.iterdir():
    if path.is_symlink() or path.resolve().parent != DRAWABLES.resolve():
        raise ValueError(f"Unsafe drawable: {path.name}")
    with Image.open(path) as image:
        image.load()
        if image.format != path.suffix[1:].upper() or getattr(image, "is_animated", False):
            errors.append(f"Invalid static image: {path.name}")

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
    if (ROOT / "docs/design/assets/runtime_previews" / f"{name}.png").exists():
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
if (ROOT / "docs/design/assets/runtime_previews" / "ic_launcher_foreground.png").exists():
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
