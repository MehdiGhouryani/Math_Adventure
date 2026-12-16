"""Run the Studio exporter against a disposable copy of the real Draft."""
import json
import subprocess
import tempfile
import unittest
import wave
from pathlib import Path

import sys
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from validate_audio_bundle import DEFAULT_SCHEMA, ROOT, stage_bundle, validate_bundle_bytes


class StudioPipelineTest(unittest.TestCase):
    def test_studio_to_fresh_staging(self):
        runtime = ROOT / "android/app/src/main/assets/pilot_pack_01.sample.json"
        original = runtime.read_bytes()
        with tempfile.TemporaryDirectory() as folder:
            audio = Path(folder) / "tone.wav"
            with wave.open(str(audio), "wb") as f:
                f.setparams((1, 2, 8000, 0, "NONE", ""))
                f.writeframes(bytes(16000))
            exported = subprocess.run(
                ["node", "--input-type=module", "-e", """
import {readFileSync} from "node:fs";
import {exportDraft,digest} from "./bundle.js";
const pack=JSON.parse(readFileSync(process.argv[1]));
const lesson=pack.lessons[0], task=lesson.activities[0];
const blob=new Blob([readFileSync(process.argv[2])]);
const assetId="aud.fixture.wav.v1";
task.instruction.audioAssetId=assetId;
const asset={assetId,locale:"fa-IR",role:"activity_instruction",speakerId:"fixture",
  target:{type:"activity",lessonId:lesson.lessonId,activityId:task.activityId},
  textFa:task.instruction.textFa,version:1,reviewStatus:"draft",sha256:await digest(blob),
  filePath:"audio/"+assetId+".wav",format:"wav",mimeType:"audio/wav",sizeBytes:blob.size,durationMs:1000};
const manifest={schemaVersion:"1.0.0",packId:pack.pack.packId,
  contentReleaseId:pack.contentReleaseId,assets:[asset]};
process.stdout.write(await exportDraft(pack,manifest,new Map([[assetId,blob]]),async()=>1000));
""", str(runtime), str(audio)], cwd=ROOT / "tools/content-studio", check=True, stdout=subprocess.PIPE)
            bundle = validate_bundle_bytes(exported.stdout, json.loads(DEFAULT_SCHEMA.read_text()))
            destination = stage_bundle(bundle, Path(folder) / "staging")
            self.assertFalse(bundle.report["releaseReady"])
            self.assertEqual((destination / "audio/aud.fixture.wav.v1.wav").read_bytes(), audio.read_bytes())
            self.assertEqual(runtime.read_bytes(), original)
