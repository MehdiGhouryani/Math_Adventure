"""Cross-check P3 decisions against the live Pilot, artwork and UI."""
import csv
import struct
import wave
import hashlib
import json
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
MAIN = ROOT / "android/app/src/main"
UI = MAIN / "java/com/mathadventure/app/ui"
DESIGN = ROOT / "docs/design"


class GuideContract(unittest.TestCase):
    def test_artwork_is_versioned(self):
        with (DESIGN / "assets/P3_INVENTORY.csv").open(encoding="utf-8") as source:
            rows = list(csv.DictReader(source))
        files = {ROOT / row["path"] for row in rows}
        self.assertEqual(len(files), len(rows))
        self.assertEqual(set((MAIN / "res/drawable-nodpi").iterdir()),
                         {p for p in files if MAIN in p.parents})
        for row in rows:
            path = ROOT / row["path"]
            data = path.read_bytes()
            blob = f"blob {len(data)}\0".encode() + data
            self.assertEqual(hashlib.sha1(blob).hexdigest(), row["git_blob_sha1"], path)
            if row["rights_evidence"] == "pending":
                self.assertEqual(row["release"], "blocked")

    def test_game_rows_cover_active_renderers(self):
        pack = json.loads((MAIN / "assets/pilot_pack_01.sample.json").read_text(encoding="utf-8"))
        types = {a["interaction"]["type"] for lesson in pack["lessons"]
                 for a in lesson["activities"]}
        guide = (DESIGN / "P3_GUIDE_FA.md").read_text(encoding="utf-8")
        for renderer in types:
            self.assertEqual(guide.count("|" + renderer + " ·"), 1, renderer)

    def test_no_idle_loop_or_shock_on_retry(self):
        source = (UI / "components/PlayfulLearningComponents.kt").read_text(encoding="utf-8")
        body = source.split("fun AnimatedMascotView(", 1)[1].split("private val MascotMood.drawable")[0]
        for token in ("rememberInfiniteTransition", "infiniteRepeatable", "while (true)"):
            self.assertNotIn(token, body)
        self.assertRegex(body, r"if \(reduceMotion\)\s*\{\s*MascotPose\(mood\)\s*\} else \{\s*Crossfade")
        self.assertIn("contentDescription = null", body)
        states = (UI / "components/PlayfulStateComponents.kt").read_text(encoding="utf-8")
        error = states.split("fun PlayfulErrorState(", 1)[1].split("\n}", 1)[0]
        self.assertIn("MascotMood.HINT", error)
        self.assertNotIn("MascotMood.SURPRISE", error)
        policy = (UI / "PilotMascotReactionPolicy.kt").read_text(encoding="utf-8")
        self.assertNotIn("MascotMood.SURPRISE", policy)

    def test_activity_guide_does_not_read_correction_for_a_hint(self):
        screen = (UI / "screens/PilotActivityScreen.kt").read_text(encoding="utf-8")
        binding = screen.split("PilotBottomFeedbackPanel(", 1)[1].split("feedbackMessageFa =", 1)[0]
        self.assertIn("state.currentHint.takeUnless { state.isCurrentCorrect }", binding)
        self.assertIn("!isIncorrect || !state.currentHint.isNullOrBlank() -> null", binding)
        self.assertNotIn("gentleCorrectionFa", binding.split("feedbackTitleFa =", 1)[0])
        self.assertNotIn("g1-counting-001-a5", binding)
        self.assertIn("guideMood = mascotMood", binding)
        self.assertIn("guideCue = guideCue", binding)
        board, panel = screen.split("internal fun PilotBottomFeedbackPanel(", 1)
        self.assertNotIn("MascotGuide(", board)
        self.assertEqual(panel.count("AnimatedMascotView("), 1)
        self.assertIn("mood = guideMood", panel)
        self.assertIn("guideAccent(guideCue)", panel)
        self.assertNotIn("resourceId =", panel)

    def test_activity_change_resets_scroll_and_feedback(self):
        screen = (UI / "screens/PilotActivityScreen.kt").read_text(encoding="utf-8")
        self.assertIn("key(draftTarget) { rememberScrollState() }", screen)
        self.assertIn(".verticalScroll(canvasScroll)", screen)
        self.assertRegex(screen, r"key\(draftTarget\)\s*\{\s*PilotBottomFeedbackPanel\(")
        components = (UI / "LessonExperienceComponents.kt").read_text(encoding="utf-8")
        guide = components.split("internal fun MascotGuide(", 1)[1].split("internal fun AudioInstruction(", 1)[0]
        self.assertNotIn("maxLines", guide)

    def test_chimes_are_short_quiet_and_fade_to_zero(self):
        for name, duration in (("discovery", 232), ("milestone", 298)):
            path = MAIN / f"res/raw/guide_{name}.wav"
            with wave.open(str(path), "rb") as wav:
                self.assertEqual((wav.getnchannels(), wav.getsampwidth(), wav.getframerate()), (1, 2, 24000))
                self.assertEqual(wav.getnframes(), 24 * duration)
                samples = struct.unpack(f"<{wav.getnframes()}h", wav.readframes(wav.getnframes()))
            self.assertEqual((samples[0], samples[-1]), (0, 0))
            peak = max(map(abs, samples))
            self.assertGreater(peak, 1000)
            self.assertLess(peak, 6000)

    def test_effects_respect_speech_and_accessibility(self):
        effects = (UI / "GuideFeedback.kt").read_text(encoding="utf-8")
        self.assertIn("cue == null || LocalReduceMotion.current", effects)
        self.assertIn("!accessibility.isTouchExplorationEnabled", effects)
        self.assertIn("setMaxStreams(1)", effects)
        self.assertIn("if (id !in ready) return false", effects)
        audio = (UI / "LessonExperienceComponents.kt").read_text(encoding="utf-8")
        cue = audio.split("LaunchedEffect(cue)", 1)[1].split("val speakFallback", 1)[0]
        for guard in ("isPaused", "!isEnabled", "requestId != null", "Lifecycle.State.RESUMED",
                      "focus.acquire", "player.stop()", "focus.release()"):
            self.assertIn(guard, cue)
        self.assertIn("chimes?.stop()", audio.split("fun stopAudio()", 1)[1].split("}", 1)[0])
