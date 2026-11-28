from pathlib import Path
from playwright.sync_api import sync_playwright
import shutil

ROOT = Path(__file__).resolve().parent
FLOW = ROOT / "theme10_proposed_flow.html"
BASE = ROOT / "index.html"
SHOTS = ROOT / "QA_Screenshots"
SHOTS.mkdir(exist_ok=True)

flow_html = FLOW.read_text(encoding="utf-8")
base_html = BASE.read_text(encoding="utf-8")
errors = []

with sync_playwright() as p:
    try:
        browser = p.chromium.launch(headless=True)
    except Exception:
        chromium = shutil.which("chromium") or shutil.which("chromium-browser")
        if not chromium:
            raise RuntimeError("Chromium پیدا نشد؛ ابتدا مرورگر Playwright یا Chromium را نصب کنید.")
        browser = p.chromium.launch(headless=True, executable_path=chromium, args=["--no-sandbox"])

    page = browser.new_page(viewport={"width": 375, "height": 900}, device_scale_factor=1)
    page.on("pageerror", lambda error: errors.append(str(error)))
    page.set_content(flow_html, wait_until="load")

    # P09 — عدد ۶ به صورت ۵+۱
    assert "شش را با پنج و یکی می‌سازیم" in page.locator("#card").inner_text()
    assert page.locator(".bundle .counter").count() == 6
    assert page.locator(".total").first.evaluate("e => getComputedStyle(e).direction") == "ltr"
    for width in (375, 320):
        page.set_viewport_size({"width": width, "height": 820})
        dims = page.evaluate("({scroll: document.documentElement.scrollWidth, client: document.documentElement.clientWidth})")
        assert dims["scroll"] <= dims["client"], ("P09", width, dims)
    page.set_viewport_size({"width": 375, "height": 900})
    page.screenshot(path=str(SHOTS / "P09_375.png"), full_page=True)
    page.get_by_role("button", name="۷", exact=True).click()
    assert "پنج مهره و فقط یک مهره دیگر" in page.locator("#feedback").inner_text()
    page.get_by_role("button", name="۶", exact=True).click()
    assert "۵+۱" in page.locator("#feedback").inner_text()
    page.get_by_role("button", name="عدد ۷ را بسازیم").click()

    # P10 — عدد ۷ به صورت ۵+۲
    assert "هفت را با پنج و دو می‌سازیم" in page.locator("#card").inner_text()
    assert page.locator(".bundle .counter").count() == 7
    assert page.locator(".total").first.evaluate("e => getComputedStyle(e).direction") == "ltr"
    for width in (375, 320):
        page.set_viewport_size({"width": width, "height": 820})
        dims = page.evaluate("({scroll: document.documentElement.scrollWidth, client: document.documentElement.clientWidth})")
        assert dims["scroll"] <= dims["client"], ("P10", width, dims)
    page.set_viewport_size({"width": 375, "height": 900})
    page.screenshot(path=str(SHOTS / "P10_375.png"), full_page=True)
    page.get_by_role("button", name="۸", exact=True).click()
    assert "پنج مهره و دو مهره دیگر" in page.locator("#feedback").inner_text()
    page.get_by_role("button", name="۷", exact=True).click()
    assert "۵+۲" in page.locator("#feedback").inner_text()
    page.get_by_role("button", name="بریم مقایسه کنیم").click()

    # P11 — مقایسه مجموعه‌های ۶ و ۷
    assert page.locator(".group").count() == 2
    assert page.locator(".group .counter").count() == 13
    for width in (375, 320):
        page.set_viewport_size({"width": width, "height": 820})
        dims = page.evaluate("({scroll: document.documentElement.scrollWidth, client: document.documentElement.clientWidth})")
        assert dims["scroll"] <= dims["client"], ("P11", width, dims)
    page.set_viewport_size({"width": 375, "height": 900})
    page.screenshot(path=str(SHOTS / "P11_375.png"), full_page=True)
    page.get_by_role("button", name="این دسته بیشتر است").nth(0).click()
    assert "کدام دسته یک مهره اضافه" in page.locator("#feedback").inner_text()
    page.get_by_role("button", name="این دسته بیشتر است").nth(1).click()
    assert "۷ از ۶ بیشتر است" in page.locator("#feedback").inner_text()

    # نتیجه، مرور و شروع دوباره
    page.get_by_role("button", name="دیدن نتیجه").click()
    assert "۶ را با ۵+۱" in page.locator("#card").inner_text()
    page.get_by_role("button", name="مرور مقایسه").click()
    assert "کدام دسته مهره بیشتری دارد؟" in page.locator("#card").inner_text()
    page.get_by_role("button", name="این دسته بیشتر است").nth(1).click()
    page.get_by_role("button", name="دیدن نتیجه").click()
    page.get_by_role("button", name="شروع دوباره").click()
    assert "شش را با پنج و یکی می‌سازیم" in page.locator("#card").inner_text()

    # Prototype اصلی باید به وایرفریم جدید لینک داشته باشد.
    page.set_content(base_html, wait_until="load")
    assert page.locator('a[href="theme10_proposed_flow.html"]').count() == 1
    assert not errors, errors
    browser.close()

print("PASS: P09/P10/P11، پاسخ درست و نادرست، بازخورد، نتیجه/مرور/شروع مجدد، جهت LTR عبارت ریاضی، عرض‌های ۳۲۰/۳۷۵ پیکسل و لینک Prototype اصلی؛ بدون خطای JavaScript")
