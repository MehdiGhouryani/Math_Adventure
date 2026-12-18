"""Smoke test the packaged Flutter preview on loopback using installed Chrome."""
import functools
import http.server
import json
import pathlib
import shutil
import threading

from playwright.sync_api import sync_playwright

root = pathlib.Path("app/build/web")
output = pathlib.Path("web-evidence")
output.mkdir(exist_ok=True)
if not (root / "main.dart.js").is_file():
    raise RuntimeError("Missing Web build")
server = http.server.ThreadingHTTPServer(
    ("127.0.0.1", 0), functools.partial(http.server.SimpleHTTPRequestHandler, directory=str(root))
)
threading.Thread(target=server.serve_forever, daemon=True).start()
url = f"http://127.0.0.1:{server.server_port}/"
results = []
try:
    with sync_playwright() as pw:
        chrome = shutil.which("google-chrome") or shutil.which("chromium")
        browser = pw.chromium.launch(executable_path=chrome, args=["--enable-unsafe-swiftshader"])
        for width, height in [(320, 640), (1024, 768)]:
            log = dict(width=width, height=height, chrome=browser.version,
                       errors=[], external=[], lifecycle=[], rendered=False)
            results.append(log)
            context = browser.new_context(viewport=dict(width=width, height=height),
                                          has_touch=True, service_workers="block")
            page = context.new_page()
            page.on("pageerror", lambda err: log["errors"].append(str(err)))
            page.on("console", lambda msg: log["errors"].append(msg.text) if msg.type == "error" else None)
            page.on("request", lambda req: log["external"].append(req.url)
                    if req.url.startswith(("http:", "https:")) and not req.url.startswith(url) else None)
            page.add_init_script("""window.changes = [];
                document.addEventListener('visibilitychange', () => changes.push(document.visibilityState))""")
            try:
                page.goto(url, wait_until="domcontentloaded")
                page.wait_for_function("""() => document.querySelector('flutter-view')
                    && document.querySelector('flutter-view').getBoundingClientRect().height > 0""")
                page.wait_for_timeout(1200)
                page.screenshot(path=output / f"{width}.png")
                session = context.new_cdp_session(page)
                session.send("Page.setWebLifecycleState", {"state": "frozen"})
                session.send("Page.setWebLifecycleState", {"state": "active"})
                page.bring_to_front()
                page.wait_for_function("() => document.visibilityState === 'visible'")
                page.wait_for_timeout(500)
                log["lifecycle"] = page.evaluate("window.changes")
                log["rendered"] = page.locator("flutter-view").count() == 1
                page.screenshot(path=output / f"{width}-resumed.png")
            except Exception as error:
                log["errors"].append(str(error))
                page.screenshot(path=output / f"{width}-error.png")
            finally:
                context.close()
        browser.close()
finally:
    server.shutdown()
    server.server_close()
    report = json.dumps(results, indent=2)
    (output / "report.json").write_text(report, encoding="utf-8")
    print(report)
if len(results) != 2 or any(not item["rendered"] or item["errors"] for item in results):
    raise SystemExit("Web smoke failed")
