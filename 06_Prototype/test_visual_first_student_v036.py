"""Browser QA for the text-light, image-led Grade 1 prototype (not Android runtime)."""
from __future__ import annotations
from pathlib import Path
import shutil
import base64
from playwright.sync_api import sync_playwright

HERE = Path(__file__).resolve().parent
FLOW = HERE / "visual_first_student_v0.36.html"
OUT = HERE / "QA_Screenshots" / "Visual_First_v0.36"
OUT.mkdir(parents=True, exist_ok=True)


def main() -> None:
    chromium = shutil.which("chromium") or shutil.which("chromium-browser")
    errors: list[str] = []
    with sync_playwright() as p:
        launch = {"headless": True}
        if chromium:
            launch.update({"executable_path": chromium, "args": ["--no-sandbox"]})
        browser = p.chromium.launch(**launch)
        page = browser.new_page(viewport={"width": 375, "height": 812}, device_scale_factor=1)
        page.on("pageerror", lambda err: errors.append(str(err)))
        html = FLOW.read_text(encoding="utf-8")
        drawable_root = HERE.parent / "android/app/src/main/res/drawable-nodpi"
        for asset in ("stage_scene_counting", "stage_scene_five_frame"):
            raw = base64.b64encode((drawable_root / f"{asset}.webp").read_bytes()).decode("ascii")
            html = html.replace(f"../android/app/src/main/res/drawable-nodpi/{asset}.webp", f"data:image/webp;base64,{raw}")
        page.set_content(html, wait_until="load")

        assert page.get_by_role("heading", name="بشمار و پیدا کن").is_visible()
        assert page.locator("#intro .scene").evaluate("img => img.complete && img.naturalWidth === 512")
        assert page.get_by_role("button", name="شروع بازی!").is_visible()
        assert page.locator("#story-extra").is_hidden()
        page.screenshot(path=str(OUT / "01-lesson-intro.png"), full_page=True)
        page.get_by_role("button", name="نمایش داستان بیشتر").click()
        assert page.locator("#story-extra").is_visible()
        page.get_by_role("button", name="نمایش داستان بیشتر").click()

        page.get_by_role("button", name="شروع بازی!").click()
        assert page.locator("#count-stage").is_visible()
        assert page.get_by_role("button", name="همه را لمس کن").is_disabled()
        page.screenshot(path=str(OUT / "02-hands-on-start.png"), full_page=True)
        for index in (3, 0, 4, 1, 2):
            page.locator(f'.bead[data-index="{index}"]').click()
        assert page.locator(".bead.selected").count() == 5
        assert page.get_by_role("button", name="آفرین! بعدی").is_enabled()
        page.screenshot(path=str(OUT / "03-hands-on-complete.png"), full_page=True)
        page.locator("#undo").click()
        assert page.locator(".bead.selected").count() == 4
        page.locator("#reset").click()
        assert page.locator(".bead.selected").count() == 0
        for index in (0, 1, 2, 3, 4):
            page.locator(f'.bead[data-index="{index}"]').click()
        page.get_by_role("button", name="آفرین! بعدی").click()
        assert page.locator("#visual-stage").is_visible()
        page.screenshot(path=str(OUT / "04-visual-model.png"), full_page=True)
        page.locator('.num[data-value="4"]').click()
        assert "خانه‌های پر" in page.locator("#visual-feedback").inner_text()
        assert page.get_by_role("button", name="یک عدد را پیدا کن").is_disabled()
        page.locator('.num[data-value="5"]').click()
        assert page.get_by_role("button", name="پایان درس").is_enabled()

        # Responsive checks for compact first-grade phones.
        for width in (320, 340, 360, 375, 390, 411):
            page.set_viewport_size({"width": width, "height": 812})
            dims = page.evaluate("({scroll: document.documentElement.scrollWidth, client: document.documentElement.clientWidth})")
            assert dims["scroll"] <= dims["client"], (width, dims)
        assert not errors, errors
        browser.close()
    print("PASS: image load, low-text intro, optional story, touch counting, order-independent taps, Undo, Reset, visual number model, answer gating and 320–411px overflow.")


if __name__ == "__main__":
    main()
