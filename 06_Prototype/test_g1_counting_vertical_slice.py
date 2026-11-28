"""Browser test for the G1 counting seven-stage design prototype.

Optional development dependency: Playwright + Chromium.
This is a design-prototype check, not an Android UI test.
"""
from __future__ import annotations

import base64
import shutil
from pathlib import Path

from playwright.sync_api import sync_playwright

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent
FLOW = HERE / "g1_counting_vertical_slice_v0.1.html"
SCREENSHOTS = HERE / "QA_Screenshots" / "G1_Counting"
SCREENSHOTS.mkdir(parents=True, exist_ok=True)


def embed_runtime_images(html: str) -> str:
    images = {
        "../android/app/src/main/res/drawable-nodpi/mascot_idle.webp": ROOT / "android/app/src/main/res/drawable-nodpi/mascot_idle.webp",
        "../android/app/src/main/res/drawable-nodpi/mascot_point.webp": ROOT / "android/app/src/main/res/drawable-nodpi/mascot_point.webp",
        "../android/app/src/main/res/drawable-nodpi/world_counting_garden.webp": ROOT / "android/app/src/main/res/drawable-nodpi/world_counting_garden.webp",
    }
    for reference, path in images.items():
        if not path.is_file():
            raise FileNotFoundError(f"Runtime art asset missing: {path}")
        encoded = base64.b64encode(path.read_bytes()).decode("ascii")
        html = html.replace(reference, f"data:image/webp;base64,{encoded}")
    return html


def main() -> None:
    html = embed_runtime_images(FLOW.read_text(encoding="utf-8"))
    chromium = shutil.which("chromium") or shutil.which("chromium-browser")
    errors: list[str] = []

    with sync_playwright() as playwright:
        launch = {"headless": True}
        if chromium:
            launch.update({"executable_path": chromium, "args": ["--no-sandbox"]})
        browser = playwright.chromium.launch(**launch)

        page = browser.new_page(viewport={"width": 1280, "height": 900}, device_scale_factor=1)
        page.on("pageerror", lambda error: errors.append(str(error)))
        page.set_content(html, wait_until="domcontentloaded")

        assert page.locator("h1").inner_text() == "بشمار و پیدا کن"
        image_state = page.locator(".hero-art img").evaluate("img => ({complete: img.complete, width: img.naturalWidth})")
        assert image_state["complete"] and image_state["width"] > 0, image_state
        page.screenshot(path=str(SCREENSHOTS / "stage-01-story.png"), full_page=True)

        page.get_by_role("button", name="شروع ماجرا").click()
        assert page.locator("h2").inner_text() == "هر مهره را یک‌بار لمس کن"
        assert page.get_by_role("button", name="همه را شمردم").count() == 0
        page.screenshot(path=str(SCREENSHOTS / "stage-02-hands-on.png"), full_page=True)

        # Any order is accepted; the expected set must be complete and unique.
        for index in [3, 0, 2, 1]:
            number = ["۱", "۲", "۳", "۴"][index]
            page.get_by_role("button", name=f"مهره {number}").click()
        assert page.get_by_role("button", name="همه را شمردم").is_enabled()
        assert "از ۴" not in page.locator(".counter").inner_text()
        page.get_by_role("button", name="همه را شمردم").click()
        assert page.locator(".cell.filled").count() == 4
        assert page.locator(".cell").count() == 5
        page.screenshot(path=str(SCREENSHOTS / "stage-03-visual-model.png"), full_page=True)

        page.get_by_role("button", name="ادامه").click()
        assert page.locator("h2").inner_text() == "عدد آخر چه می‌گوید؟"
        page.screenshot(path=str(SCREENSHOTS / "stage-04-symbol.png"), full_page=True)

        # Symbol stage is instruction, not a quiz that gives away its own answer.
        assert page.get_by_role("button", name="حالا تمرین کنیم").is_enabled()
        assert page.get_by_role("button", name="۴", exact=True).count() == 0
        page.get_by_role("button", name="حالا تمرین کنیم").click()
        assert page.locator("h2").inner_text() == "این سه مهره چندتا هستند؟"
        page.screenshot(path=str(SCREENSHOTS / "stage-05-guided-practice.png"), full_page=True)

        # Hint levels are progressive and non-punitive.
        page.get_by_role("button", name="راهنمایی می‌خواهم").click()
        assert "از یک شیء شروع کن" in page.locator("#hint").inner_text()
        page.get_by_role("button", name="راهنمایی می‌خواهم").click()
        assert "علامت بزن" in page.locator("#hint").inner_text()

        for index in [2, 0, 1]:
            number = ["۱", "۲", "۳"][index]
            page.get_by_role("button", name=f"مهره {number}").click()
        assert page.get_by_role("button", name="۳", exact=True).is_visible()
        page.get_by_role("button", name="۲", exact=True).click()
        assert page.get_by_role("button", name="انتقال به برگ‌ها").count() == 0
        page.get_by_role("button", name="۳", exact=True).click()
        assert page.get_by_role("button", name="انتقال به برگ‌ها").is_enabled()
        page.get_by_role("button", name="انتقال به برگ‌ها").click()
        assert page.locator("h2").inner_text() == "این بار برگ‌ها را بشمار"

        for index in [4, 2, 0, 3, 1]:
            number = ["۱", "۲", "۳", "۴", "۵"][index]
            page.get_by_role("button", name=f"برگ {number}").click()
        assert page.get_by_role("button", name="۵", exact=True).is_visible()
        page.get_by_role("button", name="۵", exact=True).click()
        assert page.get_by_role("button", name="دیدن شواهد").is_enabled()
        page.screenshot(path=str(SCREENSHOTS / "stage-06-transfer.png"), full_page=True)
        page.get_by_role("button", name="دیدن شواهد").click()
        assert page.locator("h2").inner_text() == "چه چیزهایی را با هم دیدیم؟"
        assert "آستانهٔ تسلط" in page.locator(".feedback").inner_text()
        page.screenshot(path=str(SCREENSHOTS / "stage-07-evidence.png"), full_page=True)

        if errors:
            raise AssertionError(f"Browser JavaScript errors: {errors}")

        # Responsive/mobile viewport check across all interactive stages.
        mobile = browser.new_page(viewport={"width": 390, "height": 844}, device_scale_factor=1)
        mobile.set_content(html, wait_until="domcontentloaded")

        def assert_mobile_fit(label: str) -> None:
            for width in (390, 360, 320):
                mobile.set_viewport_size({"width": width, "height": 844})
                dimensions = mobile.evaluate("({scroll: document.documentElement.scrollWidth, client: document.documentElement.clientWidth})")
                assert dimensions["scroll"] <= dimensions["client"], (label, width, dimensions)
            mobile.set_viewport_size({"width": 390, "height": 844})

        assert_mobile_fit("story")
        mobile.screenshot(path=str(SCREENSHOTS / "mobile-stage-01.png"), full_page=True)
        mobile.get_by_role("button", name="شروع ماجرا").click()
        assert_mobile_fit("hands_on")
        for number in ["۱", "۲", "۳", "۴"]:
            mobile.get_by_role("button", name=f"مهره {number}").click()
        mobile.get_by_role("button", name="همه را شمردم").click()
        assert_mobile_fit("visual_model")
        mobile.get_by_role("button", name="ادامه").click()
        assert_mobile_fit("math_symbol")
        mobile.get_by_role("button", name="حالا تمرین کنیم").click()
        assert_mobile_fit("guided_practice")
        for number in ["۱", "۲", "۳"]:
            mobile.get_by_role("button", name=f"مهره {number}").click()
        mobile.get_by_role("button", name="۳", exact=True).click()
        mobile.get_by_role("button", name="انتقال به برگ‌ها").click()
        assert_mobile_fit("transfer")
        for number in ["۱", "۲", "۳", "۴", "۵"]:
            mobile.get_by_role("button", name=f"برگ {number}").click()
        mobile.get_by_role("button", name="۵", exact=True).click()
        mobile.get_by_role("button", name="دیدن شواهد").click()
        assert_mobile_fit("evidence")

        browser.close()

    print("PASS: seven-stage navigation, order-independent counting, unique tap state, total selection gates, progressive hints, transfer, evidence screen, image loading, and 320/360/390px layout.")


if __name__ == "__main__":
    main()
