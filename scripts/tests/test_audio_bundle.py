import hashlib
import importlib.util
import io
import json
import tempfile
import unittest
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SCRIPT = ROOT / "validate_audio_bundle.py"
SCHEMA_PATH = ROOT.parent / "contracts" / "audio-asset-manifest.schema.json"
spec = importlib.util.spec_from_file_location("audio_bundle_importer", SCRIPT)
module = importlib.util.module_from_spec(spec)
sys.modules[spec.name] = module
spec.loader.exec_module(module)


def valid_fixture():
    audio = (bytes.fromhex("fffb9400") + bytes(380)) * 50
    digest = hashlib.sha256(audio).hexdigest()
    pack = {
        "contentReleaseId": "test-release-draft-01",
        "pack": {"packId": "test-pack", "status": "draft_requires_educator_review"},
        "lessons": [{
            "lessonId": "lesson-one",
            "stageMap": [{
                "stageId": "story_context",
                "audioScriptFa": "داستان کوتاه برای آزمایش صوت.",
                "audioAssetId": "aud.lesson.stage.story.v1"
            }],
            "activities": [{
                "activityId": "activity-one",
                "instruction": {"textFa": "دستور کوتاه برای آزمایش صوت.", "audioAssetId": "aud.lesson.act.one.v1"}
            }]
        }]
    }
    assets = [
        {
            "assetId": "aud.lesson.stage.story.v1", "locale": "fa-IR", "role": "stage_narration",
            "speakerId": "narrator-default", "textFa": "داستان کوتاه برای آزمایش صوت.",
            "filePath": "audio/aud.lesson.stage.story.v1.mp3", "format": "mp3", "mimeType": "audio/mpeg",
            "sizeBytes": len(audio), "durationMs": 1200, "sha256": digest, "version": 1,
            "reviewStatus": "draft",
            "target": {"type": "stage", "lessonId": "lesson-one", "stageId": "story_context"}
        },
        {
            "assetId": "aud.lesson.act.one.v1", "locale": "fa-IR", "role": "activity_instruction",
            "speakerId": "narrator-default", "textFa": "دستور کوتاه برای آزمایش صوت.",
            "filePath": "audio/aud.lesson.act.one.v1.mp3", "format": "mp3", "mimeType": "audio/mpeg",
            "sizeBytes": len(audio), "durationMs": 1200, "sha256": digest, "version": 1,
            "reviewStatus": "draft",
            "target": {"type": "activity", "lessonId": "lesson-one", "activityId": "activity-one"}
        }
    ]
    manifest = {"schemaVersion": "1.0.0", "packId": "test-pack",
                "contentReleaseId": "test-release-draft-01", "assets": assets}
    report = {"bundleType": "local-audio-authoring-draft", "createdAt": "2026-12-02T10:00:00Z",
              "packId": "test-pack", "contentReleaseId": "test-release-draft-01",
              "linkedAudioCount": 2, "releaseReady": False}
    files = {
        "content-pack.json": json.dumps(pack).encode(),
        "audio-manifest.json": json.dumps(manifest).encode(),
        "bundle-report.json": json.dumps(report).encode(),
        assets[0]["filePath"]: audio,
        assets[1]["filePath"]: audio,
    }
    return files


def make_zip(files):
    buffer = io.BytesIO()
    with zipfile.ZipFile(buffer, "w", compression=zipfile.ZIP_STORED) as zf:
        for name, payload in files.items():
            zf.writestr(name, payload)
    return buffer.getvalue()


class AudioBundleImporterTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.schema = json.loads(SCHEMA_PATH.read_text(encoding="utf-8"))

    def test_reject_false_duration_and_runtime_destination(self):
        files = valid_fixture()
        manifest = json.loads(files["audio-manifest.json"])
        manifest["assets"][0]["durationMs"] = 4000
        files["audio-manifest.json"] = json.dumps(manifest).encode()
        with self.assertRaisesRegex(module.BundleValidationError, "duration"):
            module.validate_bundle_bytes(make_zip(files), self.schema)
        bundle = module.validate_bundle_bytes(make_zip(valid_fixture()), self.schema)
        with self.assertRaisesRegex(module.BundleValidationError, "Runtime"):
            module.stage_bundle(bundle, ROOT.parent / "android/app/src/main/assets")

    def test_retired_asset_and_false_approval_report_are_rejected(self):
        for name in ("audio-manifest.json", "bundle-report.json"):
            files = valid_fixture()
            data = json.loads(files[name])
            if name == "audio-manifest.json":
                data["assets"][0]["reviewStatus"] = "retired"
            else:
                data["pendingApproval"] = []
            files[name] = json.dumps(data).encode()
            with self.assertRaisesRegex(module.BundleValidationError, "Retired|approval list"):
                module.validate_bundle_bytes(make_zip(files), self.schema)

    def test_duplicate_symlink_and_high_ratio_are_rejected(self):
        files = valid_fixture()
        files["CONTENT-PACK.JSON"] = b"{}"
        with self.assertRaisesRegex(module.BundleValidationError, "Duplicate"):
            module.validate_bundle_bytes(make_zip(files), self.schema)
        for link in (True, False):
            data = io.BytesIO()
            with zipfile.ZipFile(data, "w", compression=zipfile.ZIP_DEFLATED) as archive:
                if link:
                    item = zipfile.ZipInfo("audio/link.mp3")
                    item.create_system = 3
                    item.external_attr = 0o120777 << 16
                    archive.writestr(item, "target")
                else:
                    archive.writestr("audio/large.mp3", bytes(200000))
            with self.assertRaisesRegex(module.BundleValidationError, "Symbolic|compression ratio"):
                module.validate_bundle_bytes(data.getvalue(), self.schema)

    def test_valid_bundle_passes_and_remains_a_draft(self):
        bundle = module.validate_bundle_bytes(make_zip(valid_fixture()), self.schema)
        self.assertEqual(bundle.pack_id, "test-pack")
        self.assertEqual(bundle.release_id, "test-release-draft-01")
        self.assertEqual(bundle.asset_count, 2)
        self.assertFalse(bundle.report["releaseReady"])

    def test_path_traversal_is_rejected(self):
        files = valid_fixture()
        files["../escape.mp3"] = b"bad"
        with self.assertRaisesRegex(module.BundleValidationError, "Path traversal|Unsafe ZIP"):
            module.validate_bundle_bytes(make_zip(files), self.schema)

    def test_hash_mismatch_is_rejected(self):
        files = valid_fixture()
        files["audio/aud.lesson.stage.story.v1.mp3"] = b"ID3-corrupted"
        with self.assertRaisesRegex(module.BundleValidationError, "sizeBytes|SHA-256"):
            module.validate_bundle_bytes(make_zip(files), self.schema)

    def test_orphan_audio_file_is_rejected(self):
        files = valid_fixture()
        files["audio/aud.orphan.v1.mp3"] = b"ID3" + bytes([0, 0, 0, 0, 0, 0])
        with self.assertRaisesRegex(module.BundleValidationError, "ZIP entries do not match manifest"):
            module.validate_bundle_bytes(make_zip(files), self.schema)

    def test_target_script_mismatch_is_rejected(self):
        files = valid_fixture()
        manifest = json.loads(files["audio-manifest.json"])
        manifest["assets"][0]["textFa"] = "متن متفاوت."
        files["audio-manifest.json"] = json.dumps(manifest).encode()
        with self.assertRaisesRegex(module.BundleValidationError, "exact approved text"):
            module.validate_bundle_bytes(make_zip(files), self.schema)

    def test_release_pack_is_rejected(self):
        files = valid_fixture()
        pack = json.loads(files["content-pack.json"])
        pack["pack"]["status"] = "released"
        files["content-pack.json"] = json.dumps(pack).encode()
        with self.assertRaisesRegex(module.BundleValidationError, "Drafts only"):
            module.validate_bundle_bytes(make_zip(files), self.schema)

    def test_staging_never_overwrites_existing_release_folder(self):
        bundle = module.validate_bundle_bytes(make_zip(valid_fixture()), self.schema)
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            existing = root / bundle.release_id
            existing.mkdir()
            with self.assertRaisesRegex(module.BundleValidationError, "refusing to overwrite"):
                module.stage_bundle(bundle, root)

    def test_staging_writes_only_to_new_review_folder(self):
        bundle = module.validate_bundle_bytes(make_zip(valid_fixture()), self.schema)
        with tempfile.TemporaryDirectory() as temp:
            destination = module.stage_bundle(bundle, Path(temp))
            self.assertTrue((destination / "content-pack.json").is_file())
            self.assertTrue((destination / "pilot_pack_01.sample.json").is_file())
            self.assertEqual(
                (destination / "content-pack.json").read_bytes(),
                (destination / "pilot_pack_01.sample.json").read_bytes(),
            )
            self.assertTrue((destination / "audio-manifest.v1.json").is_file())
            self.assertTrue((destination / "audio" / "aud.lesson.stage.story.v1.mp3").is_file())
            self.assertFalse((ROOT.parent / "android" / "app" / "src" / "main" / "assets" / "audio").exists())


if __name__ == "__main__":
    unittest.main()
