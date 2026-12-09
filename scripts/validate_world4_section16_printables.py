#!/usr/bin/env python3
"""Validate structure and arithmetic invariants of World 4 Section 16 printables.

These checks do not claim official textbook source trace, teacher approval or release readiness.
"""
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / "docs/curriculum/vertical_slices/world-4-section-16/printables/draft-independent"
DIGIT_TRANSLATION = str.maketrans("۰۱۲۳۴۵۶۷۸۹", "0123456789")


def fail(message: str) -> None:
    raise SystemExit("FAIL: " + message)


def read(name: str) -> str:
    path = BASE / name
    if not path.is_file():
        fail(f"missing printable: {path.relative_to(ROOT)}")
    return path.read_text(encoding="utf-8")


def number(value: str) -> int:
    try:
        return int(value.translate(DIGIT_TRANSLATION))
    except ValueError:
        fail(f"not a Persian/ASCII integer: {value!r}")
        raise AssertionError("unreachable")


def count(pattern: str, text: str) -> int:
    return len(re.findall(pattern, text))


def require_draft(name: str, html: str) -> None:
    if "Draft مستقل" not in html:
        fail(f"{name} must remain visibly Draft-only")


def validate_p107() -> None:
    name = "p107-tally-to-ten-independent.html"
    html = read(name)
    require_draft(name, html)
    if count(r'<div class="group">', html) != 2:
        fail("p107 must provide exactly two five-tally groups")
    if count(r'<div class="slot"></div>', html) != 10:
        fail("p107 must provide exactly ten tally slots in the two groups")
    if count(r'<div class="one"></div>', html) != 9:
        fail("p107 must provide nine possible leftover-one slots")
    if "۱۱ تا ۱۹" not in html:
        fail("p107 independent practice scope must remain 11–19")


def validate_p108() -> None:
    name = "p108-number-line-0-19-independent.html"
    html = read(name)
    require_draft(name, html)
    values = [number(x) for x in re.findall(r'<span class="number">([^<]+)</span>', html)]
    expected = list(range(20))
    if len(values) != 40 or values[:20] != expected or values[20:] != expected:
        fail("p108 must contain two complete, sequential 0–19 tracks")
    if "grid-template-columns:repeat(20,minmax(0,1fr))" not in html:
        fail("p108 number line must retain twenty equal-position cells")


def validate_p109() -> None:
    name = "p109-mirror-symmetry-independent.html"
    html = read(name)
    require_draft(name, html)
    if "grid-template-columns:repeat(11,11mm)" not in html:
        fail("p109 must use the corrected eleven-column grid")
    if "background:linear-gradient(90deg,transparent calc(50% - 1.5px)" not in html:
        fail("p109 symmetry axis must run through the center of the sixth grid column")
    match = re.search(r'<div class="grid">(.*?)</div>', html, re.DOTALL)
    if match is None:
        fail("p109 grid container not found")
    rows = [line for line in match.group(1).splitlines() if '<span class="cell' in line]
    if len(rows) != 10:
        fail(f"p109 must have ten rows, found {len(rows)}")
    for row_index, row in enumerate(rows, start=1):
        classes = re.findall(r'<span class="cell([^"]*)">', row)
        if len(classes) != 11:
            fail(f"p109 row {row_index} must have eleven cells")
        normalized = [set(value.split()) for value in classes]
        axes = [index for index, value in enumerate(normalized) if "axis" in value]
        if axes != [5]:
            fail(f"p109 row {row_index} must have one centered axis cell at column six")
        if any("given" in value for value in normalized[6:]):
            fail(f"p109 row {row_index} has a given shape on the answer side")
        if any("blank" not in value for value in normalized[6:]):
            fail(f"p109 row {row_index} answer-side cells must be blank")
        if any("axis" in value for value in normalized[:5]):
            fail(f"p109 row {row_index} contains an off-center axis cell")


def validate_p110() -> None:
    name = "p110-five-on-shoulder-independent.html"
    html = read(name)
    require_draft(name, html)
    if count(r'<div class="shoulder">', html) != 2:
        fail("p110 must show two five-on-shoulder anchors")
    hands = re.findall(r'<div class="fingers">([\s\S]*?)</div>', html)
    if len(hands) != 2 or any(count(r'<span class="finger[^"]*">', hand) != 4 for hand in hands):
        fail("p110 must provide four leftover-finger slots for each addend")
    if "۵ + ۵ = ۱۰" not in html or "۱۱ تا ۱۴" not in html:
        fail("p110 must preserve two five-anchors and the 11–14 target-sum range")


def validate_p111() -> None:
    name = "p111-tens-ones-ruler-match-independent.html"
    key_name = "p111-tens-ones-ruler-match-teacher-key.html"
    html = read(name)
    key_html = read(key_name)
    require_draft(name, html)
    models = re.findall(
        r'<div class="model" role="img" aria-label="یک میلهٔ ده‌تایی و ([۰-۹]+) یکی">'
        r'([\s\S]*?)</div>\s*<div class="connect"></div>',
        html,
    )
    if len(models) != 10:
        fail(f"p111 must have ten models, found {len(models)}")
    model_ones: list[int] = []
    for index, (label, body) in enumerate(models, start=1):
        ones = number(label)
        ten_rods = re.findall(r'<div class="tenrod">([\s\S]*?)</div>', body)
        ones_rods = re.findall(r'<div class="ones">([\s\S]*?)</div>', body)
        if len(ten_rods) != 1 or count(r'<span></span>', ten_rods[0]) != 10:
            fail(f"p111 model row {index} must contain exactly one ten-rod with ten units")
        if len(ones_rods) != 1 or count(r'<span></span>', ones_rods[0]) != ones:
            fail(f"p111 model row {index} one-count does not match its accessible label")
        model_ones.append(ones)
    if sorted(model_ones) != list(range(10)):
        fail("p111 models must represent exactly 0–9 ones once each")
    cards = [number(x) for x in re.findall(r'<div class="numcard">([^<]+)</div>', html)]
    if sorted(cards) != list(range(10, 20)):
        fail("p111 number cards must be exactly 10–19")
    key_rows = [
        (number(value), number(row))
        for value, row in re.findall(
            r'<tr><td>([۰-۹]+)</td><td>([۰-۹]+)</td><td>[^<]+</td></tr>',
            key_html,
        )
    ]
    expected = {10 + ones: index for index, ones in enumerate(model_ones, start=1)}
    if len(key_rows) != 10 or len({value for value, _ in key_rows}) != 10:
        fail("p111 teacher key must map each of the ten numbers once")
    if {value: row for value, row in key_rows} != expected:
        fail("p111 teacher key does not match the worksheet model rows")
    if "این فایل جدا از کاربرگ کودک نگهداری شود" not in key_html:
        fail("p111 teacher key must remain clearly separate from the child worksheet")


def validate_p112_a() -> None:
    name = "p112-clock-numeral-sequence-independent.html"
    html = read(name)
    require_draft(name, html)
    cards = [number(x) for x in re.findall(r'<span class="card">([^<]+)</span>', html)]
    if sorted(cards) != list(range(1, 12)):
        fail("p112-A must provide loose numeral cards 1–11 with 12 fixed at the top")
    if count(r'<circle class="slot"', html) != 11 or ">۱۲</text>" not in html:
        fail("p112-A must have eleven empty clock positions and a fixed 12")
    line = [
        number(x)
        for x in re.findall(r'<span class="linecell"><b>([^<]+)</b><small></small></span>', html)
    ]
    if line != list(range(13)):
        fail("p112-A comparison number line must run linearly from 0 to 12")


def validate_p112_b() -> None:
    name = "p112-shorter-than-units-independent.html"
    html = read(name)
    require_draft(name, html)
    if count(r'<svg class="measure"', html) != 2:
        fail("p112-B must have two independent measurement examples")
    unit_rects = count(r'<rect x="[0-9]+" y="48" width="60" height="42"/>', html)
    if unit_rects != 12:
        fail("p112-B must use six equal 60-unit cells in each example")
    widths = [
        int(x)
        for x in re.findall(r'<rect x="0" y="24" width="([0-9]+)" height="16"', html)
    ]
    if widths != [210, 315]:
        fail("p112-B bar lengths must retain the intended partial final units")
    counted_units = [(width + 59) // 60 for width in widths]
    if counted_units != [4, 6]:
        fail("p112-B partial endpoint must fall in the fourth and sixth unit respectively")
    if "خانه‌ای را هم که فقط بخشی از آن زیر وسیله است بشمار" not in html:
        fail("p112-B must explicitly teach counting the partially covered final unit")


def main() -> None:
    validate_p107()
    validate_p108()
    validate_p109()
    validate_p110()
    validate_p111()
    validate_p112_a()
    validate_p112_b()
    print(
        "PASS: World 4 Section 16 independent printables | "
        "p107–p112 structure/math checks | Draft-only; no source approval implied."
    )


if __name__ == "__main__":
    main()
