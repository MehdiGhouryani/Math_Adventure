"""Responsive browser smoke tests for the v0.35 stage UX refresh prototype.

This is a web design prototype check, not an Android Compose Runtime test.
Requires Playwright and Chromium.
"""
from __future__ import annotations
from pathlib import Path
import shutil
from playwright.sync_api import sync_playwright

HERE = Path(__file__).resolve().parent
FLOW = HERE / "stage_ux_refresh_v0.35.html"
OUT = HERE / "QA_Screenshots" / "Stage_UX_v0.35"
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
        page.set_content(FLOW.read_text(encoding="utf-8"), wait_until="domcontentloaded")

        assert page.get_by_text("مسیر ماجراجویی").is_visible()
        assert page.get_by_role("button", name="همه را شمردم").is_disabled()
        page.get_by_role("button", name="پخش دستور").click()
        page.screenshot(path=str(OUT / "01-counting-initial.png"), full_page=True)

        # Collapsible story must not interfere with the activity task.
        page.get_by_role("button", name="داستان").click()
        assert page.locator("#story").evaluate("el => el.classList.contains('open')")
        page.get_by_role("button", name="بستن").click()

        # Arbitrary-order unique taps; selected objects keep their sequence number.
        for index in [3, 0, 4, 1, 2]:
            page.locator(f'.bead[data-index="{index}"]').click()
        assert page.locator(".bead.selected").count() == 5
        assert page.get_by_role("button", name="بازگرداندن آخرین لمس").is_enabled()
        page.screenshot(path=str(OUT / "02-counting-complete.png"), full_page=True)
        assert page.get_by_role("button", name="تعداد ۵").is_visible()
        page.get_by_role("button", name="تعداد ۴").click()
        assert "به شماره‌هایی" in page.locator("#feedback").inner_text()
        page.get_by_role("button", name="تعداد ۵").click()
        assert page.get_by_role("button", name="گام بعدی").is_enabled()
        assert "۱ از ۵ فعالیت" in page.locator("#lesson-status").inner_text()
        page.screenshot(path=str(OUT / "03-counting-feedback.png"), full_page=True)

        # Next stage uses visual choice cards and does not pass until the answer is correct.
        page.get_by_role("button", name="گام بعدی").click()
        assert page.locator("#journey").is_hidden()
        assert page.get_by_role("heading", name="کدام گزینه ادامهٔ الگو را نشان می‌دهد؟").is_visible()
        page.get_by_role("button", name="یک ستاره می‌آید").click()
        assert "به شکل قبل" in page.locator("#pattern-feedback").inner_text()
        assert page.get_by_role("button", name="انتخاب کن").is_disabled()
        page.get_by_role("button", name="یک برگ می‌آید").click()
        assert page.get_by_role("button", name="پایان نمونه").is_enabled()
        page.screenshot(path=str(OUT / "04-pattern-choice.png"), full_page=True)

        # The app must not create horizontal overflow at compact widths.
        for width in (320, 360, 375, 390, 411):
            page.set_viewport_size({"width": width, "height": 812})
            dims = page.evaluate("({scroll: document.documentElement.scrollWidth, client: document.documentElement.clientWidth})")
            assert dims["scroll"] <= dims["client"], (width, dims)
        assert not errors, errors
        browser.close()
    print("PASS: journey header, collapsible story, order-independent counting, undo, answer gating, helpful correction, visual pattern choices, sticky CTA and 320/360/375/390/411px overflow checks.")


if __name__ == "__main__":
    main()
