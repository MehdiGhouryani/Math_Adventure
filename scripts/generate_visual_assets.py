#!/usr/bin/env python3
"""Create Android-ready Math Adventure visual assets from the approved working mascot sheet and original vector-style art."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter
import math

ROOT = Path(__file__).resolve().parents[1]
CONCEPT = ROOT / "04_Visual_Assets" / "Generated_Concepts_2026-11-27" / "compass_mascot_pose_sheet_concept.webp"
OUTPUT = ROOT / "android" / "app" / "src" / "main" / "res" / "drawable-nodpi"
DOC_OUTPUT = ROOT / "04_Visual_Assets" / "Generated_Runtime_Assets_2026-11-27"
OUTPUT.mkdir(parents=True, exist_ok=True)
DOC_OUTPUT.mkdir(parents=True, exist_ok=True)

# WebP is lossless and preserves the 512px RGBA resource names used by Compose.


def extract_mascots():
    sheet = Image.open(CONCEPT).convert("RGBA")
    cells = {
        "mascot_idle": (0, 0, 512, 512),
        "mascot_hint": (512, 0, 1024, 512),
        "mascot_celebrate": (1024, 0, 1536, 512),
        "mascot_point": (0, 512, 512, 1024),
        "mascot_success": (512, 512, 1024, 1024),
        "mascot_surprise": (1024, 512, 1536, 1024),
    }
    preview = Image.new("RGBA", (3 * 320, 2 * 320), (245, 242, 231, 255))
    for index, (name, bounds) in enumerate(cells.items()):
        cell = sheet.crop(bounds)
        alpha = cell.getchannel("A")
        # Exclude very faint glow pixels when measuring bounds; keep the original antialiased edge.
        measured = alpha.point(lambda value: 255 if value > 24 else 0)
        bbox = measured.getbbox()
        if bbox is None:
            raise RuntimeError(f"Mascot crop is empty: {name}")
        left, top, right, bottom = bbox
        pad = 14
        left = max(0, left - pad)
        top = max(0, top - pad)
        right = min(cell.width, right + pad)
        bottom = min(cell.height, bottom + pad)
        crop = cell.crop((left, top, right, bottom))
        canvas = Image.new("RGBA", (512, 512), (0, 0, 0, 0))
        target = crop.copy()
        target.thumbnail((470, 470), Image.Resampling.LANCZOS)
        canvas.alpha_composite(target, ((512 - target.width) // 2, (512 - target.height) // 2))
        canvas.save(OUTPUT / f"{name}.webp", format="WEBP", lossless=True, method=6, exact=True)
        # A small contact sheet to review crop quality.
        thumb = canvas.copy()
        thumb.thumbnail((300, 300), Image.Resampling.LANCZOS)
        x = (index % 3) * 320 + (320 - thumb.width) // 2
        y = (index // 3) * 320 + (320 - thumb.height) // 2
        preview.alpha_composite(thumb, (x, y))
    preview.convert("RGB").save(DOC_OUTPUT / "mascot_pose_preview.jpg", quality=92)


def rounded_gradient(size, top, bottom, radius=72):
    w, h = size
    base = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    pixels = base.load()
    for y in range(h):
        t = y / max(1, h - 1)
        color = tuple(int(top[i] * (1 - t) + bottom[i] * t) for i in range(3)) + (255,)
        for x in range(w):
            pixels[x, y] = color
    mask = Image.new("L", size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, w - 1, h - 1), radius=radius, fill=255)
    base.putalpha(mask)
    return base


def make_world_art():
    # Draw at 3x size for crisp scaling on a range of Android densities.
    S = 3
    W = H = 512
    def px(v): return int(round(v * S))
    def box(coords): return tuple(px(v) for v in coords)
    worlds = [
        ("world_counting_garden", (220, 246, 224), (170, 224, 203), "garden"),
        ("world_number_camp", (221, 239, 251), (174, 211, 240), "camp"),
        ("world_symbol_city", (245, 232, 255), (214, 203, 249), "city"),
        ("world_tens_island", (255, 239, 207), (248, 202, 133), "tens"),
        ("world_problem_land", (225, 237, 255), (193, 214, 246), "problem"),
    ]
    for filename, top, bottom, kind in worlds:
        im = rounded_gradient((px(W), px(H)), top, bottom, radius=px(76))
        d = ImageDraw.Draw(im, "RGBA")
        # Decorative sky and clouds.
        d.ellipse(box((28, 48, 150, 104)), fill=(255, 255, 255, 115))
        d.ellipse(box((78, 35, 182, 98)), fill=(255, 255, 255, 145))
        d.ellipse(box((348, 56, 475, 112)), fill=(255, 255, 255, 110))
        d.ellipse(box((380, 40, 470, 98)), fill=(255, 255, 255, 135))
        # Small floating sparkle dots.
        for x, y, r, c in [(65, 165, 5, (255,255,255,190)), (440, 180, 6, (255,255,255,190)), (370, 135, 4, (255,255,255,180))]:
            d.ellipse(box((x-r, y-r, x+r, y+r)), fill=c)
        # Shadow under the island.
        shadow = Image.new("RGBA", im.size, (0, 0, 0, 0))
        sd = ImageDraw.Draw(shadow)
        sd.ellipse(box((65, 353, 455, 446)), fill=(43, 74, 66, 75))
        shadow = shadow.filter(ImageFilter.GaussianBlur(px(14)))
        im.alpha_composite(shadow)
        d = ImageDraw.Draw(im, "RGBA")
        # Floating earth body.
        d.polygon([tuple(map(px, p)) for p in [(80,300),(130,365),(205,405),(305,405),(390,366),(436,298),(365,329),(156,329)]], fill=(151, 105, 74, 255))
        d.polygon([tuple(map(px, p)) for p in [(130,350),(205,388),(310,388),(392,350),(405,317),(103,317)]], fill=(184, 133, 87, 255))
        d.ellipse(box((83, 267, 430, 365)), fill=(104, 183, 103, 255))
        d.ellipse(box((104, 270, 411, 340)), fill=(137, 207, 123, 255))
        # Ground patches.
        d.ellipse(box((145, 300, 245, 331)), fill=(162, 218, 129, 210))
        d.ellipse(box((286, 302, 383, 334)), fill=(161, 216, 129, 210))
        if kind == "garden":
            # Two rounded trees and apples.
            for x, y in [(160, 240), (355, 245)]:
                d.rounded_rectangle(box((x-8, y+18, x+8, y+88)), radius=px(7), fill=(133, 89, 58, 255))
                d.ellipse(box((x-40, y-18, x+40, y+54)), fill=(51, 151, 93, 255))
                d.ellipse(box((x-28, y-35, x+33, y+25)), fill=(78, 181, 104, 255))
            d.ellipse(box((225, 243, 269, 287)), fill=(236, 89, 75, 255))
            d.polygon([tuple(map(px,p)) for p in [(247,241),(260,230),(267,244)]], fill=(66,151,82,255))
            # Counting beads in a short row.
            for i, c in enumerate([(31,158,160,255),(255,167,70,255),(101,128,220,255),(243,117,131,255)]):
                x = 170 + i*47
                d.ellipse(box((x, 310, x+30, 340)), fill=c, outline=(255,255,255,210), width=px(3))
                d.ellipse(box((x+6, 315, x+13, 322)), fill=(255,255,255,170))
        elif kind == "camp":
            # Mountain ridges behind a warm orange tent.
            d.polygon([tuple(map(px,p)) for p in [(90,270),(172,130),(255,270)]], fill=(102,159,197,255))
            d.polygon([tuple(map(px,p)) for p in [(180,270),(286,108),(390,270)]], fill=(77,139,184,255))
            d.polygon([tuple(map(px,p)) for p in [(245,171),(286,108),(325,171),(290,159)]], fill=(255,255,255,230))
            d.polygon([tuple(map(px,p)) for p in [(168,312),(250,204),(337,312)]], fill=(242,159,68,255))
            d.polygon([tuple(map(px,p)) for p in [(250,204),(337,312),(253,312)]], fill=(221,119,51,255))
            d.line([tuple(map(px,p)) for p in [(250,204),(250,311)]], fill=(255,231,174,255), width=px(5))
            # Tent opening.
            d.polygon([tuple(map(px,p)) for p in [(250,259),(282,312),(250,312)]], fill=(117,78,59,255))
            # Campfire.
            d.ellipse(box((112, 302, 160, 321)), fill=(112,75,56,255))
            d.polygon([tuple(map(px,p)) for p in [(135,302),(116,271),(136,285),(145,260),(154,290)]], fill=(249,159,53,255))
            d.polygon([tuple(map(px,p)) for p in [(136,298),(128,279),(139,287),(144,275),(147,295)]], fill=(255,224,111,255))
            # Small pennant.
            d.line([tuple(map(px,p)) for p in [(350,185),(350,258)]], fill=(91,91,107,255), width=px(5))
            d.polygon([tuple(map(px,p)) for p in [(352,186),(395,197),(352,211)]], fill=(240,112,96,255))
        elif kind == "city":
            # Three toy buildings with rounded rooftops.
            buildings = [((110,211,197,313),(108,170,219,255)),((193,166,286,313),(246,169,93,255)),((289,198,386,313),(129,118,211,255))]
            for (x1,y1,x2,y2), color in buildings:
                d.rounded_rectangle(box((x1,y1,x2,y2)), radius=px(16), fill=color)
                d.polygon([tuple(map(px,p)) for p in [(x1-5,y1+4),((x1+x2)//2,y1-33),(x2+5,y1+4)]], fill=tuple(color[:3])+(255,))
                for wx in range(x1+18,x2-5,28):
                    for wy in range(y1+25,y2-12,31):
                        d.rounded_rectangle(box((wx,wy,wx+12,wy+17)), radius=px(4), fill=(255,248,213,235))
            # A road-like ribbon with +, minus, equals sign motifs.
            d.rounded_rectangle(box((135, 321, 374, 346)), radius=px(12), fill=(255,255,255,195))
            d.line([tuple(map(px,p)) for p in [(186,333),(207,333)]], fill=(39,151,140,255), width=px(6))
            d.line([tuple(map(px,p)) for p in [(196,323),(196,343)]], fill=(39,151,140,255), width=px(6))
            d.line([tuple(map(px,p)) for p in [(242,327),(265,327)]], fill=(235,143,65,255), width=px(6))
            d.line([tuple(map(px,p)) for p in [(297,325),(320,325)]], fill=(121,112,195,255), width=px(6))
            d.line([tuple(map(px,p)) for p in [(297,337),(320,337)]], fill=(121,112,195,255), width=px(6))
        elif kind == "tens":
            # Stacked ten-bead towers with a golden bridge.
            for x, c in [(164,(42,164,168,255)), (254,(237,157,63,255)), (344,(111,130,207,255))]:
                for j in range(5):
                    yy = 285 - j*29
                    d.ellipse(box((x-25, yy-25, x+25, yy+25)), fill=c, outline=(255,255,255,220), width=px(3))
                    d.ellipse(box((x-12, yy-13, x-2, yy-3)), fill=(255,255,255,175))
            d.rounded_rectangle(box((125, 245, 383, 268)), radius=px(11), fill=(248,198,100,255))
            d.ellipse(box((215, 205, 295, 251)), fill=(255,223,150,255), outline=(222,145,67,255), width=px(4))
            d.ellipse(box((235, 220, 275, 242)), fill=(255,248,221,255))
        else:  # problem-solving land
            # Hills, bridge, clock and ruler symbols.
            d.polygon([tuple(map(px,p)) for p in [(82,281),(154,150),(218,280)]], fill=(105,155,204,255))
            d.polygon([tuple(map(px,p)) for p in [(240,280),(331,128),(423,281)]], fill=(83,132,185,255))
            d.polygon([tuple(map(px,p)) for p in [(299,182),(331,128),(364,183)]], fill=(255,255,255,225))
            # Bridge arch.
            d.rounded_rectangle(box((128, 267, 389, 307)), radius=px(17), fill=(191,127,81,255))
            d.rectangle(box((128, 285, 389, 309)), fill=(151,96,67,255))
            d.arc(box((194, 265, 322, 351)), start=180, end=360, fill=(255,225,182,255), width=px(11))
            # Clock.
            d.ellipse(box((115, 93, 209, 187)), fill=(255,255,255,245), outline=(70,136,157,255), width=px(7))
            d.line([tuple(map(px,p)) for p in [(162,113),(162,141),(184,153)]], fill=(47,104,121,255), width=px(7))
            # Ruler.
            d.rounded_rectangle(box((308, 202, 396, 231)), radius=px(8), fill=(248,195,89,255), outline=(217,148,60,255), width=px(3))
            for xx in range(321,390,14):
                d.line([tuple(map(px,p)) for p in [(xx,204),(xx,214)]], fill=(126,83,49,255), width=px(2))
            # Puzzle diamond.
            d.polygon([tuple(map(px,p)) for p in [(252,232),(275,251),(252,270),(229,251)]], fill=(232,129,130,255), outline=(255,255,255,255))
        # Small flowers/grass marks for a friendly finish.
        for x, y in [(92,328),(420,326),(224,353),(300,353)]:
            d.ellipse(box((x-7,y-7,x+7,y+7)), fill=(255,223,114,245))
        out = im.resize((W, H), Image.Resampling.LANCZOS)
        out.save(OUTPUT / f"{filename}.webp", format="WEBP", lossless=True, method=6, exact=True)

    # Build an adaptive-icon foreground from the mascot. Keep all artwork inside Android's safe area.
    mascot = Image.open(OUTPUT / "mascot_idle.webp").convert("RGBA")
    mascot.thumbnail((284, 284), Image.Resampling.LANCZOS)
    foreground = Image.new("RGBA", (432, 432), (0, 0, 0, 0))
    foreground.alpha_composite(mascot, ((432 - mascot.width) // 2, (432 - mascot.height) // 2 + 5))
    fd = ImageDraw.Draw(foreground, "RGBA")
    fd.ellipse((328, 67, 372, 111), fill=(255, 190, 68, 255), outline=(255, 248, 220, 255), width=4)
    fd.ellipse((341, 80, 359, 98), fill=(255, 237, 177, 255))
    foreground.save(OUTPUT / "ic_launcher_foreground.png", optimize=True)

    # Keep an ordinary icon preview available for the asset handoff.
    icon = Image.new("RGBA", (512, 512), (218, 243, 235, 255))
    idraw = ImageDraw.Draw(icon, "RGBA")
    idraw.ellipse((18, 18, 494, 494), fill=(232, 249, 238, 255), outline=(255, 255, 255, 255), width=12)
    mascot_icon = Image.open(OUTPUT / "mascot_idle.webp").convert("RGBA")
    mascot_icon.thumbnail((390, 390), Image.Resampling.LANCZOS)
    icon.alpha_composite(mascot_icon, ((512 - mascot_icon.width) // 2, (512 - mascot_icon.height) // 2))
    icon.convert("RGB").save(DOC_OUTPUT / "launcher_icon_preview.jpg", quality=94, optimize=True, progressive=True)

    # Android drawable-nodpi is the single source of truth; remove stale legacy PNGs.
    for name in ("mascot_idle", "mascot_hint", "mascot_celebrate", "mascot_point", "mascot_success", "mascot_surprise",
                 "world_counting_garden", "world_number_camp", "world_symbol_city", "world_tens_island", "world_problem_land"):
        legacy = OUTPUT / f"{name}.png"
        if legacy.exists():
            legacy.unlink()


if __name__ == "__main__":
    extract_mascots()
    make_world_art()
    print("Created 6 mascot poses, 5 world illustrations and launcher foreground.")
