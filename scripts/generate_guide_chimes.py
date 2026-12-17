"""Render the compass signature as two quiet, mono, one-shot Android UI sounds."""
from pathlib import Path
from math import exp, sin, pi
import struct
import wave

ROOT = Path(__file__).resolve().parents[1]
RAW = ROOT / "android/app/src/main/res/raw"
RATE = 24000
# Start (ms), fundamental (Hz), amplitude. A wooden attack and a soft bell tail.
SCORES = {
    "guide_discovery": (232, [(0, 587.33, .115), (82, 739.99, .086)]),
    "guide_milestone": (298, [(0, 587.33, .100), (73, 739.99, .090), (150, 880, .084)]),
}


def render(duration, notes):
    frames = bytearray()
    for i in range(RATE * duration // 1000):
        sample = 0.
        for start, hz, gain in notes:
            t = i / RATE - start / 1000
            if t < 0:
                continue
            phase = 2 * pi * hz * t
            envelope = min(1., t / .006) * exp(-16 * t)
            sample += gain * envelope * (sin(phase) + .21 * sin(phase * 2.01) * exp(-32 * t))
        tail = min(1., (RATE * duration // 1000 - 1 - i) / (.025 * RATE))
        frames.extend(struct.pack("<h", round(32767 * sample * tail ** 2)))
    return bytes(frames)


if __name__ == "__main__":
    RAW.mkdir(exist_ok=True, parents=True)
    for name, (duration, notes) in SCORES.items():
        with wave.open(str(RAW / (name + ".wav")), "wb") as out:
            out.setparams((1, 2, RATE, 0, "NONE", "not compressed"))
            out.writeframes(render(duration, notes))
