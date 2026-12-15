"""Run with Python Playwright and local Chromium, independently of Android."""
from os import environ
from pathlib import Path
from shutil import which
from playwright.sync_api import sync_playwright

folder = Path(__file__).resolve().parent
with sync_playwright() as driver:
    browser = driver.chromium.launch(executable_path=environ.get("CHROMIUM") or which("chromium"))
    for width, font, theme in [(320, 32, "dark"), (320, 16, "light"), (480, 16, "light")]:
        page = browser.new_page(viewport={"width": width, "height": 680}, color_scheme=theme)
        page.set_default_timeout(2000)
        errors = []
        page.on("pageerror", lambda e: errors.append(str(e)))
        page.goto((folder / "wire.html").as_uri())
        for step in ["task", "error", "hint", "task", "done"]:
            page.locator(f'section:target a[href="#{step}"]').click()
            assert page.locator("section:target").get_attribute("id") == step
        page.goto((folder / "index.html").as_uri())

        def layout():
            page.evaluate("v=>document.documentElement.style.fontSize=v+'px'", font)
            assert page.evaluate("document.documentElement.scrollWidth <= innerWidth")
            for control in page.locator("button:visible").all():
                rect = control.bounding_box()
                assert min(rect["width"], rect["height"]) >= 48, rect

        def click(selector):
            page.locator(selector).click()

        layout()
        assert page.locator("img").evaluate("img=>img.naturalWidth>0")
        click("#start")
        layout()
        beads = page.locator(".bead")
        beads.first.focus()
        page.keyboard.press("Space")
        beads.first.click()
        assert page.locator(".bead[aria-pressed=true]").count() == 1
        click("#check")
        assert "هنوز" in page.inner_text("#message")
        click("#hint")
        click("#hint")
        assert "ردیف" in page.inner_text("#message")
        click("#motion")
        click("#sound")
        click("#listen")
        if not page.evaluate("speechSynthesis.getVoices().some(v=>v.localService&&v.lang.startsWith('fa'))"):
            assert "دسترس نیست" in page.inner_text("#notice")
        click("#sound")
        assert beads.first.evaluate("b=>getComputedStyle(b,'::after').animationName") == "none"
        click("#listen")
        assert "خاموش" in page.inner_text("#notice")
        beads.nth(1).click()
        click("#exit")
        page.reload()
        click("#start")
        assert page.locator(".bead[aria-pressed=true]").count() == 2
        click("#undo")
        assert beads.nth(1).get_attribute("aria-pressed") == "false"
        for bead in beads.all()[1:]:
            bead.click()
        click("#check")
        layout()
        assert "همه" in page.inner_text("h1")
        click("#next")
        layout()
        assert beads.count() == 5
        for bead in beads.all():
            bead.click()
        click("#check")
        click("#exit")
        click("#start")
        assert page.locator("#next").is_visible()
        # An isolated bidi probe keeps symbolic arithmetic outside the lesson.
        page.set_content('<html dir="rtl" lang="fa"><p>نمونه <bdi dir="ltr">۱۲ + ۳ = ۱۵</bdi> پایان</p></html>')
        positions = page.locator("bdi").evaluate("""b => {
            const r = document.createRange()
            return [0, 1, 3, 5, 7, 9, 10].map(i => {
                r.setStart(b.firstChild, i)
                r.setEnd(b.firstChild, i+1)
                return r.getBoundingClientRect().left
            })
        }""")
        assert all(a < b for a, b in zip(positions, positions[1:])), positions
        assert not errors, errors
        print(f"PASS width={width} root={font} theme={theme} browser={browser.version}")
        page.close()
    browser.close()
