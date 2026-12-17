"""Frozen P4 baseline. Android tests cover mapped copy and semantics on device."""
import json
from pathlib import Path
import re
import unittest

MAIN = Path(__file__).resolve().parents[2] / "android/app/src/main"
APP = MAIN / "java/com/mathadventure/app"
PACK = json.loads((MAIN / "assets/pilot_pack_01.sample.json").read_text(encoding="utf-8"))
LESSON = next(l for l in PACK["lessons"] if l["lessonId"] == "g1-counting-001")


class CountingReference(unittest.TestCase):
    def test_source_stage_order_answers_and_hints(self):
        stages = LESSON["stageMap"]
        self.assertEqual([s["completionMode"] for s in stages],
                         ["lesson_entry"] + ["activity_attempt"] * 5 + ["evidence_summary"])
        tasks = {a["activityId"]: a for a in LESSON["activities"]}
        ids = [key for stage in stages for key in stage["activityIds"]]
        self.assertEqual(ids, [f"g1-counting-001-a{i}" for i in (1, 2, 4, 3, 5)])
        for key, amount, skill in zip(ids, (4, 5, 5, 3, 5), (1, 2, 2, 3, 1)):
            task = tasks[key]
            self.assertEqual(task["skillIds"], [f"MA-G1-CNT-{skill:03}"])
            self.assertEqual(len(task["hints"]), 2)
            prompt = task["interaction"]["promptData"]
            answer = task["answerKey"]["expected"]
            if "objects" in prompt:
                self.assertEqual(len(set(answer)), amount)
                self.assertCountEqual(answer, [x["id"] for x in prompt["objects"]])
            else:
                self.assertEqual(prompt["objectCount"], amount)
                self.assertEqual(answer, amount)
                self.assertEqual(prompt["answerOptions"].count(answer), 1)

    def test_draft_copy_and_nonrevealing_boards(self):
        repo = (APP / "data/content/PilotContentRepository.kt").read_text(encoding="utf-8")
        self.assertIn('contentReleaseId == "' + PACK["contentReleaseId"] + '"', repo)
        copy = repo.split("private fun countingStage(", 1)[1].split("private fun mapActivity", 1)[0]
        for stage in LESSON["stageMap"]:
            self.assertIn('"' + stage["stageId"] + '" ->', copy)
        self.assertNotRegex(copy, "سه مهره|پنج برگ|[۳۵]")
        renderer = (APP / "ui/ActivityPromptRenderer.kt").read_text(encoding="utf-8")
        self.assertIn("FiveFrameBoard(prompt.objectCount, prompt.objectAssetId, revealCount = false)", renderer)
        boards = (APP / "ui/activities/CountingActivityRenderers.kt").read_text(encoding="utf-8")
        self.assertIn("if (revealCount) Row(", boards)
        self.assertNotIn("خوشهٔ دیداری؛ ${safeCount", boards)

    def test_scattered_targets_stay_separate(self):
        source = (APP / "ui/ActivityPromptRenderer.kt").read_text(encoding="utf-8")
        layout = source.split("private fun ScatteredCountObjects(", 1)[1].split("private fun CountTotalObject", 1)[0]
        thresholds = [(int(w), int(n)) for w, n in re.findall(r"maxWidth >= (\d+).dp -> (\d+)", layout)]
        self.assertEqual(thresholds, [(244, 3), (160, 2)])
        for count in (4, 5):
            row = re.search(rf"objectIds.size == {count} -> listOf\((.*?)\)", layout)
            scattered = list(map(int, row.group(1).split(", ")))
            self.assertEqual(len(scattered), count)
            for width in (120, 159, 160, 218, 243, 244, 256, 320, 420):
                cols = next((n for minimum, n in thresholds if width >= minimum), 1)
                slots = scattered if cols == 3 else range(count)
                positions = []
                for slot in slots:
                    x = (width - 76) * (slot % cols) / (cols - 1) if cols > 1 else (width - 76) / 2
                    y = (slot // cols) * 84
                    self.assertTrue(0 <= x <= width - 76)
                    for left, top in positions:
                        self.assertTrue(abs(x-left) >= 84 or abs(y-top) >= 84)
                    positions.append((x, y))

    def test_revision_two_isolated_from_active_answers(self):
        screen = (APP / "ui/CountingVerticalSliceScreen.kt").read_text(encoding="utf-8")
        candidate = screen.split("internal enum class GardenStep", 1)[1]
        stages = re.findall(r'^    ([A-Z]+)\("([^"]+)", "([^"]+)"', candidate, re.M)
        self.assertEqual([s[0] for s in stages],
                         ["STORY", "TOUCH", "MODEL", "SAY", "REPAIR", "TRANSFER", "REFLECT"])
        for _, _, cue in stages:
            self.assertNotRegex(cue, r"[۰-۹0-9]|سه برگ|پنج برگ")
        for forbidden in ("NumberChoiceRow", "PersianNumeralCard", "evaluateSelectedTotal",
                          "PilotProgressRepository", "recordAttempt", "recordLessonStageMilestone"):
            self.assertNotIn(forbidden, candidate)
        draft = (APP / "ui/GardenDraft.kt").read_text(encoding="utf-8")
        self.assertIn("if (next == GardenStep.SAY) marks else next.initialMarks", draft)
        self.assertIn("draft = draft.advance()", candidate)
        self.assertIn("AudioInstruction(instructionFa = step.cue", candidate)
        self.assertIn("rememberSaveable(stateSaver = saver)", candidate)
        self.assertIn("val pairs: List<Int> = List(GardenStep.TRANSFER.leaves)", draft)
        self.assertIn("GardenDraft.decode(it)", candidate)
        self.assertIn("noBackupFilesDir", candidate)
        self.assertIn("target.failWrite(stream)", draft)
        self.assertIn("if (load(directory) != draft)", draft)
        self.assertNotIn("PilotProgressRepository", draft)
        self.assertIn("selected in pairs", candidate)
        self.assertIn("pairs.sorted() == (1..leaves).toList()", candidate)

    def test_candidate_matching_contract(self):
        from itertools import product
        # Independent enumeration of the contract, not execution of Kotlin.
        screen = (APP / "ui/CountingVerticalSliceScreen.kt").read_text(encoding="utf-8")
        size = int(re.search(r'TRANSFER\("[^"]+", "[^"]+", (\d+)\)', screen).group(1))
        self.assertEqual(size, 5)
        ids = list(range(1, size + 1))
        complete = 0
        for slots in product(range(size + 1), repeat=size):
            accepted = sorted(slots) == ids
            self.assertEqual(accepted, 0 not in slots and len(set(slots)) == size)
            complete += accepted
        self.assertEqual(complete, 120)

    def test_candidate_checkpoint_wire_format(self):
        import zlib
        source = (APP / "ui/GardenDraft.kt").read_text(encoding="utf-8")
        version = re.search(r'const val VERSION = "([^"]+)"', source).group(1)
        self.assertNotEqual(version, PACK["contentReleaseId"])
        payload = f"{version}|TRANSFER|bead-04,bead-01,bead-03,bead-02|0|0|3|5,0,0,2,0"
        expected = f"{payload}|{zlib.crc32(payload.encode()):x}"
        unit = MAIN.parent / "test/java/com/mathadventure/app/ui/GardenStepTest.kt"
        self.assertIn(expected, unit.read_text(encoding="utf-8"))
        self.assertIn("it.valid() && it.encode() == raw", source)
