#!/usr/bin/env python3
"""Validate and safely stage a Math Adventure local audio authoring bundle.

This command never writes into Android runtime assets. By default it validates
only. With --stage it extracts a verified bundle into a fresh build/ staging
directory for review and a later explicit release/import step.
"""
from __future__ import annotations

import argparse
import hashlib
import io
import json
import re
import shutil
import stat
import sys
import zipfile
from pathlib import Path, PurePosixPath
from typing import Any

from jsonschema import Draft202012Validator, FormatChecker

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_SCHEMA = ROOT / "contracts" / "audio-asset-manifest.schema.json"
MAX_ARCHIVE_BYTES = 100 * 1024 * 1024
MAX_ENTRIES = 203
MAX_TOTAL_UNCOMPRESSED = 70 * 1024 * 1024
MAX_AUDIO_BYTES = 10 * 1024 * 1024
MAX_PACK_BYTES = 5 * 1024 * 1024
MAX_MANIFEST_BYTES = 512 * 1024
MAX_REPORT_BYTES = 256 * 1024
MAX_COMPRESSION_RATIO = 100
EXPECTED_ROOT_FILES = {"content-pack.json", "audio-manifest.json", "bundle-report.json"}
AUDIO_PATH_RE = re.compile(r"^audio/[a-z0-9][a-z0-9._-]{2,100}\.(mp3|ogg|wav)$")
ASSET_ID_RE = re.compile(r"^aud\.[a-z0-9][a-z0-9._-]{2,90}$")
SAFE_RELEASE_RE = re.compile(r"^[a-zA-Z0-9][a-zA-Z0-9._-]{0,99}$")
MIME_BY_FORMAT = {"mp3": "audio/mpeg", "ogg": "audio/ogg", "wav": "audio/wav"}
STAGE_IDS = {
    "story_context", "hands_on", "visual_representation", "language_symbol",
    "guided_practice", "learning_transfer", "learning_evidence",
}


class BundleValidationError(ValueError):
    pass


class ValidatedBundle:
    def __init__(
        self,
        pack: dict[str, Any],
        manifest: dict[str, Any],
        report: dict[str, Any],
        files: dict[str, bytes],
        pack_id: str,
        release_id: str,
    ) -> None:
        self.pack = pack
        self.manifest = manifest
        self.report = report
        self.files = files
        self.pack_id = pack_id
        self.release_id = release_id

    @property
    def asset_count(self) -> int:
        return len(self.manifest["assets"])


def _json_file(files: dict[str, bytes], name: str) -> dict[str, Any]:
    try:
        value = json.loads(files[name].decode("utf-8-sig"))
    except UnicodeDecodeError as exc:
        raise BundleValidationError(name + " must be UTF-8 JSON") from exc
    except json.JSONDecodeError as exc:
        raise BundleValidationError(name + " is not valid JSON: " + str(exc)) from exc
    if not isinstance(value, dict):
        raise BundleValidationError(name + " must contain a JSON object")
    return value


def _safe_zip_path(name: str) -> str:
    if not name or "\x00" in name or "\\" in name:
        raise BundleValidationError("Unsafe ZIP entry path: " + repr(name))
    if name.startswith("/") or re.match(r"^[a-zA-Z]:", name):
        raise BundleValidationError("Absolute ZIP entry paths are forbidden: " + name)
    path = PurePosixPath(name)
    if path.is_absolute() or any(part in {"", ".", ".."} for part in path.parts):
        raise BundleValidationError("Path traversal is forbidden: " + name)
    normalized = path.as_posix()
    if normalized != name:
        raise BundleValidationError("Non-canonical ZIP entry path: " + name)
    return normalized


def _read_zip(data: bytes) -> dict[str, bytes]:
    if len(data) > MAX_ARCHIVE_BYTES:
        raise BundleValidationError("Archive exceeds the 100 MiB safety limit")
    try:
        archive = zipfile.ZipFile(io.BytesIO(data), "r")
    except (zipfile.BadZipFile, OSError) as exc:
        raise BundleValidationError("Input is not a valid ZIP archive") from exc

    with archive:
        infos = archive.infolist()
        if not infos or len(infos) > MAX_ENTRIES:
            raise BundleValidationError("ZIP entry count is empty or exceeds the safety limit")
        output: dict[str, bytes] = {}
        seen_casefold: set[str] = set()
        total_size = 0
        for info in infos:
            name = _safe_zip_path(info.filename)
            if info.is_dir():
                raise BundleValidationError("Directory entries are not accepted: " + name)
            folded = name.casefold()
            if name in output or folded in seen_casefold:
                raise BundleValidationError("Duplicate ZIP entry: " + name)
            seen_casefold.add(folded)

            mode = (info.external_attr >> 16) & 0xFFFF
            if stat.S_ISLNK(mode):
                raise BundleValidationError("Symbolic links are forbidden: " + name)
            if info.flag_bits & 0x1:
                raise BundleValidationError("Encrypted ZIP entries are forbidden: " + name)
            if info.compress_type not in {zipfile.ZIP_STORED, zipfile.ZIP_DEFLATED}:
                raise BundleValidationError("Unsupported ZIP compression method: " + name)
            if info.file_size < 0 or info.compress_size < 0:
                raise BundleValidationError("Invalid ZIP entry size: " + name)
            if info.file_size > MAX_AUDIO_BYTES and name.startswith("audio/"):
                raise BundleValidationError("Audio file exceeds 10 MiB: " + name)
            if name == "content-pack.json" and info.file_size > MAX_PACK_BYTES:
                raise BundleValidationError("content-pack.json exceeds the size limit")
            if name == "audio-manifest.json" and info.file_size > MAX_MANIFEST_BYTES:
                raise BundleValidationError("audio-manifest.json exceeds the size limit")
            if name == "bundle-report.json" and info.file_size > MAX_REPORT_BYTES:
                raise BundleValidationError("bundle-report.json exceeds the size limit")
            if info.file_size and info.compress_size == 0:
                raise BundleValidationError("Suspicious zero-size compressed entry: " + name)
            if info.compress_size and info.file_size / info.compress_size > MAX_COMPRESSION_RATIO:
                raise BundleValidationError("Suspicious compression ratio: " + name)
            total_size += info.file_size
            if total_size > MAX_TOTAL_UNCOMPRESSED:
                raise BundleValidationError("Uncompressed bundle exceeds 70 MiB")

            try:
                output[name] = archive.read(info)
            except (zipfile.BadZipFile, RuntimeError, OSError) as exc:
                raise BundleValidationError("Unable to read ZIP entry: " + name) from exc

    if not EXPECTED_ROOT_FILES.issubset(output):
        missing = sorted(EXPECTED_ROOT_FILES - set(output))
        raise BundleValidationError("Bundle is missing required root files: " + ", ".join(missing))
    allowed = EXPECTED_ROOT_FILES | {name for name in output if name.startswith("audio/")}
    unexpected = sorted(set(output) - allowed)
    if unexpected:
        raise BundleValidationError("Unexpected ZIP entries: " + ", ".join(unexpected))
    for name in output:
        if name.startswith("audio/") and not AUDIO_PATH_RE.fullmatch(name):
            raise BundleValidationError("Audio entry path does not match the audio asset contract: " + name)
    return output


def _pack_identity(pack: dict[str, Any]) -> tuple[str, str]:
    pack_info = pack.get("pack")
    if not isinstance(pack_info, dict):
        raise BundleValidationError("content-pack.json has no pack object")
    pack_id = pack_info.get("packId")
    release_id = pack.get("contentReleaseId")
    if not isinstance(pack_id, str) or not pack_id.strip():
        raise BundleValidationError("Content Pack packId is missing")
    if not isinstance(release_id, str) or not release_id.strip():
        raise BundleValidationError("Content Pack contentReleaseId is missing")
    if not SAFE_RELEASE_RE.fullmatch(release_id):
        raise BundleValidationError("Unsafe release ID")
    if pack_info.get("status") not in {"draft", "draft_requires_educator_review"}:
        raise BundleValidationError("This tool accepts authoring Drafts only; a production Pack cannot be overwritten")
    return pack_id, release_id


def _get_targets(pack: dict[str, Any]) -> dict[str, dict[str, Any]]:
    lessons = pack.get("lessons")
    if not isinstance(lessons, list):
        raise BundleValidationError("Content Pack lessons must be an array")
    targets: dict[str, dict[str, Any]] = {}
    owners = set()

    def unique(key):
        if key in owners:
            raise BundleValidationError("Duplicate audio target: " + str(key))
        owners.add(key)

    for lesson in lessons:
        if not isinstance(lesson, dict):
            raise BundleValidationError("Lesson entries must be objects")
        lesson_id = lesson.get("lessonId")
        if not isinstance(lesson_id, str) or not lesson_id:
            raise BundleValidationError("Every lesson must have a lessonId")
        unique(("lesson", lesson_id))
        stages = lesson.get("stageMap", [])
        if not isinstance(stages, list):
            raise BundleValidationError("Lesson stageMap must be an array: " + lesson_id)
        for stage in stages:
            if not isinstance(stage, dict):
                raise BundleValidationError("Stage entries must be objects")
            unique(("stage", lesson_id, stage.get("stageId")))
            asset_id = stage.get("audioAssetId")
            if asset_id is None:
                continue
            if not isinstance(asset_id, str) or not ASSET_ID_RE.fullmatch(asset_id):
                raise BundleValidationError("Invalid Stage audioAssetId: " + repr(asset_id))
            stage_id = stage.get("stageId")
            if stage_id not in STAGE_IDS:
                raise BundleValidationError("Unknown Stage ID for audio target: " + repr(stage_id))
            if asset_id in targets:
                raise BundleValidationError("One audio asset ID is linked to multiple targets: " + asset_id)
            targets[asset_id] = {
                "type": "stage", "lessonId": lesson_id, "stageId": stage_id,
                "role": "stage_narration", "textFa": stage.get("audioScriptFa", ""),
            }
        activities = lesson.get("activities", [])
        if not isinstance(activities, list):
            raise BundleValidationError("Lesson activities must be an array: " + lesson_id)
        for activity in activities:
            if not isinstance(activity, dict):
                raise BundleValidationError("Activity entries must be objects")
            unique(("activity", activity.get("activityId")))
            instruction = activity.get("instruction") or {}
            if not isinstance(instruction, dict):
                raise BundleValidationError("Activity instruction must be an object")
            asset_id = instruction.get("audioAssetId")
            if asset_id is None:
                continue
            if not isinstance(asset_id, str) or not ASSET_ID_RE.fullmatch(asset_id):
                raise BundleValidationError("Invalid Activity audioAssetId: " + repr(asset_id))
            activity_id = activity.get("activityId")
            if not isinstance(activity_id, str) or not activity_id:
                raise BundleValidationError("Activity audio target has no activityId")
            if asset_id in targets:
                raise BundleValidationError("One audio asset ID is linked to multiple targets: " + asset_id)
            targets[asset_id] = {
                "type": "activity", "lessonId": lesson_id, "activityId": activity_id,
                "role": "activity_instruction", "textFa": instruction.get("textFa", ""),
            }
    return targets


def _duration_ms(fmt: str, payload: bytes) -> float:
    """Measure container timing without decoding or playing speech."""
    if fmt == "wav":
        import wave
        try:
            with wave.open(io.BytesIO(payload), "rb") as audio:
                frames = audio.getnframes()
                if len(audio.readframes(frames)) != frames * audio.getsampwidth() * audio.getnchannels():
                    raise BundleValidationError("Truncated WAV")
                return 1000 * frames / audio.getframerate()
        except (EOFError, wave.Error, ZeroDivisionError) as exc:
            raise BundleValidationError("Invalid PCM WAV") from exc
    if fmt == "ogg":
        pos = 0
        rate = skip = 0
        while pos + 27 <= len(payload):
            header = payload[pos:pos + 27]
            start = pos + 27 + header[26]
            end = start + sum(payload[pos + 27:start])
            if header[:5] != b"OggS\x00" or end > len(payload) or header[14:18] != payload[14:18]:
                break
            if pos == 0:
                packet = payload[start:end]
                if packet.startswith(b"OpusHead"):
                    rate, skip = 48000, int.from_bytes(packet[10:12], "little")
                elif packet.startswith(b"\x01vorbis"):
                    rate = int.from_bytes(packet[12:16], "little")
            if header[5] & 4 and end == len(payload) and rate:
                return 1000 * (int.from_bytes(header[6:14], "little") - skip) / rate
            pos = end
        raise BundleValidationError("Invalid or unsupported Ogg audio")
    pos = 0
    if payload.startswith(b"ID3"):
        pos = 10
        for value in payload[6:10]:
            pos = (pos - 10) * 128 + value + 10
    seconds = 0.0
    while pos < len(payload):
        if len(payload) - pos == 128 and payload[pos:pos + 3] == b"TAG":
            break
        header = int.from_bytes(payload[pos:pos + 4], "big")
        version, layer = (header >> 19) & 3, (header >> 17) & 3
        index, frequency = (header >> 12) & 15, (header >> 10) & 3
        if header >> 21 != 2047 or version == 1 or layer != 1 or index in (0, 15) or frequency == 3:
            raise BundleValidationError("Invalid MP3 frame")
        rate = (44100, 48000, 32000)[frequency] // {3: 1, 2: 2, 0: 4}[version]
        rates = (32,40,48,56,64,80,96,112,128,160,192,224,256,320) if version == 3 else (
            8,16,24,32,40,48,56,64,80,96,112,128,144,160)
        samples = 1152 if version == 3 else 576
        pos += samples * 125 * rates[index - 1] // rate + ((header >> 9) & 1)
        if pos > len(payload):
            raise BundleValidationError("Truncated MP3 frame")
        seconds += samples / rate
    return seconds * 1000


def _verify_audio_signature(asset: dict[str, Any], payload: bytes) -> None:
    fmt = asset["format"]
    if not asset["filePath"].endswith("." + fmt) or ".." in asset["filePath"]:
        raise BundleValidationError("Audio path/format mismatch")
    measured = _duration_ms(fmt, payload)
    if not 250 <= measured <= 30000 or abs(asset["durationMs"] - measured) > (100 if fmt == "mp3" else 2):
        raise BundleValidationError("Audio duration mismatch: " + asset["assetId"])
    if fmt == "ogg" and not payload.startswith(b"OggS"):
        raise BundleValidationError("Audio payload does not have an OGG container signature: " + asset["assetId"])
    if fmt == "wav" and not (payload.startswith(b"RIFF") and payload[8:12] == b"WAVE"):
        raise BundleValidationError("Audio payload does not have a WAV/RIFF signature: " + asset["assetId"])
    if fmt == "mp3":
        has_id3 = payload.startswith(b"ID3")
        has_frame_sync = len(payload) >= 2 and payload[0] == 0xFF and (payload[1] & 0xE0) == 0xE0
        if not (has_id3 or has_frame_sync):
            raise BundleValidationError("Audio payload does not have an MP3 signature: " + asset["assetId"])


def validate_bundle_bytes(data: bytes, schema: dict[str, Any]) -> ValidatedBundle:
    files = _read_zip(data)
    pack = _json_file(files, "content-pack.json")
    manifest = _json_file(files, "audio-manifest.json")
    report = _json_file(files, "bundle-report.json")

    errors = list(Draft202012Validator(schema, format_checker=FormatChecker()).iter_errors(manifest))
    if errors:
        details = "; ".join(error.message for error in errors[:8])
        raise BundleValidationError("Audio manifest schema validation failed: " + details)

    pack_id, release_id = _pack_identity(pack)
    if manifest.get("packId") != pack_id:
        raise BundleValidationError("Audio manifest packId does not match the Content Pack")
    if manifest.get("contentReleaseId") != release_id:
        raise BundleValidationError("Audio manifest contentReleaseId does not match the Content Pack")

    if report.get("bundleType") != "local-audio-authoring-draft" or report.get("releaseReady") is not False:
        raise BundleValidationError("Bundle report must explicitly identify a non-release authoring Draft")
    if report.get("packId") != pack_id or report.get("contentReleaseId") != release_id:
        raise BundleValidationError("Bundle report identity does not match the Content Pack")
    if report.get("linkedAudioCount") != len(manifest.get("assets", [])):
        raise BundleValidationError("Bundle report audio count does not match the manifest")

    references = _get_targets(pack)
    assets = manifest.get("assets", [])
    asset_ids = [asset["assetId"] for asset in assets]
    if len(asset_ids) != len(set(asset_ids)):
        raise BundleValidationError("Audio manifest contains duplicate assetId values")
    if set(asset_ids) != set(references):
        missing = sorted(set(references) - set(asset_ids))
        unreferenced = sorted(set(asset_ids) - set(references))
        raise BundleValidationError("Audio references and manifest assets differ; missing=" +
                                    repr(missing) + ", unreferenced=" + repr(unreferenced))

    pending = [a["assetId"] for a in assets if a["reviewStatus"] not in {"approved", "published"}]
    if report.get("pendingApproval", pending) != pending:
        raise BundleValidationError("Draft approval list differs from manifest")
    expected_files = set(EXPECTED_ROOT_FILES)
    for asset in assets:
        asset_id = asset["assetId"]
        if asset["reviewStatus"] == "retired":
            raise BundleValidationError("Retired audio cannot remain linked")
        target = references[asset_id]
        if asset["target"] != {key: target[key] for key in ("type", "lessonId", "stageId", "activityId") if key in target}:
            raise BundleValidationError("Audio target metadata does not match Content Pack reference: " + asset_id)
        if asset["role"] != target["role"]:
            raise BundleValidationError("Audio role does not match target type: " + asset_id)
        if asset["textFa"] != target["textFa"]:
            raise BundleValidationError("Audio script does not match the exact approved text field: " + asset_id)
        if asset["mimeType"] != MIME_BY_FORMAT[asset["format"]]:
            raise BundleValidationError("Audio MIME type does not match file extension: " + asset_id)
        path = asset["filePath"]
        if not AUDIO_PATH_RE.fullmatch(path):
            raise BundleValidationError("Unsafe or invalid audio path: " + path)
        if path in expected_files:
            raise BundleValidationError("Audio file path is duplicated: " + path)
        expected_files.add(path)
        payload = files.get(path)
        if payload is None:
            raise BundleValidationError("Audio file is missing from ZIP: " + path)
        if len(payload) != asset["sizeBytes"]:
            raise BundleValidationError("Audio sizeBytes does not match payload: " + asset_id)
        if hashlib.sha256(payload).hexdigest() != asset["sha256"]:
            raise BundleValidationError("Audio SHA-256 does not match payload: " + asset_id)
        _verify_audio_signature(asset, payload)

    if set(files) != expected_files:
        extras = sorted(set(files) - expected_files)
        missing = sorted(expected_files - set(files))
        raise BundleValidationError("ZIP entries do not match manifest; extra=" + repr(extras) + ", missing=" + repr(missing))

    return ValidatedBundle(pack, manifest, report, files, pack_id, release_id)


def stage_bundle(bundle: ValidatedBundle, staging_root: Path) -> Path:
    """Write only to a new staging folder. Never update Android active assets."""
    if not SAFE_RELEASE_RE.fullmatch(bundle.release_id):
        raise BundleValidationError("Release ID contains unsafe path characters")
    staging_root = staging_root.resolve()
    runtime = (ROOT / "android/app/src/main/assets").resolve()
    target = staging_root / bundle.release_id
    if target == runtime or runtime in target.parents:
        raise BundleValidationError("Staging inside Android Runtime is forbidden")
    if target.exists():
        raise BundleValidationError("Staging destination already exists; refusing to overwrite: " + str(target))
    staging_root.mkdir(parents=True, exist_ok=True)
    temporary = staging_root / (bundle.release_id + ".tmp")
    if temporary.exists():
        raise BundleValidationError("Temporary staging directory already exists: " + str(temporary))
    temporary.mkdir()
    try:
        (temporary / "content-pack.json").write_bytes(bundle.files["content-pack.json"])
        # Mirror the same canonical Pack filename used by the Android content repository.
        # The staging directory is still separate from Runtime assets and is never auto-published.
        (temporary / "pilot_pack_01.sample.json").write_bytes(bundle.files["content-pack.json"])
        (temporary / "audio-manifest.v1.json").write_bytes(bundle.files["audio-manifest.json"])
        (temporary / "bundle-report.json").write_bytes(bundle.files["bundle-report.json"])
        audio_dir = temporary / "audio"
        audio_dir.mkdir()
        for asset in bundle.manifest["assets"]:
            relative = PurePosixPath(asset["filePath"])
            destination = temporary.joinpath(*relative.parts)
            destination.write_bytes(bundle.files[asset["filePath"]])
        if target.exists() or target.is_symlink():
            raise BundleValidationError("Staging destination already exists")
        temporary.rename(target)
    except Exception:
        shutil.rmtree(temporary, ignore_errors=True)
        raise
    return target


def _load_schema(path: Path) -> dict[str, Any]:
    try:
        value = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        raise BundleValidationError("Unable to load Audio Asset Manifest schema: " + str(exc)) from exc
    if not isinstance(value, dict):
        raise BundleValidationError("Audio Asset Manifest schema must be a JSON object")
    return value


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("bundle", type=Path, help="Local Studio ZIP bundle")
    parser.add_argument("--schema", type=Path, default=DEFAULT_SCHEMA, help="Audio manifest JSON schema")
    parser.add_argument("--stage", action="store_true", help="Write validated bundle to a new staging folder")
    parser.add_argument("--staging-root", type=Path, default=ROOT / "build" / "audio-import-staging")
    args = parser.parse_args(argv)
    try:
        data = args.bundle.read_bytes()
        bundle = validate_bundle_bytes(data, _load_schema(args.schema))
        print("AUDIO BUNDLE VALIDATION: PASS")
        print("- Pack ID: " + bundle.pack_id)
        print("- Content Release: " + bundle.release_id)
        print("- Audio assets: " + str(bundle.asset_count))
        print("- Runtime publication: NOT performed")
        if args.stage:
            destination = stage_bundle(bundle, args.staging_root)
            print("- Staged for review: " + str(destination))
        else:
            print("- Stage mode: not requested; archive was not extracted")
        return 0
    except (OSError, BundleValidationError) as exc:
        print("AUDIO BUNDLE VALIDATION: FAIL")
        print("- " + str(exc))
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
