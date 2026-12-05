#!/usr/bin/env python3
"""Validate the multi-grade registry, manifests, and grade-scoped progress contract."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "android/app/src/main/assets"
CATALOG_PATH = ASSETS / "grade_catalog.v1.json"


def read_json(path: Path) -> dict:
    with path.open(encoding="utf-8") as handle:
        return json.load(handle)


def main() -> None:
    catalog = read_json(CATALOG_PATH)
    assert catalog["schemaVersion"] == "1.0"
    grades = catalog["grades"]
    assert [item["gradeLevel"] for item in grades] == list(range(1, 7))
    assert len({item["gradeId"] for item in grades}) == 6
    assert [item["gradeId"] for item in grades] == [f"grade-{level}" for level in range(1, 7)]

    ready = [item for item in grades if item["availability"] == "available_for_preview"]
    upcoming = [item for item in grades if item["availability"] == "coming_soon"]
    assert [item["gradeLevel"] for item in ready] == [1]
    assert [item["gradeLevel"] for item in upcoming] == [2, 3, 4, 5, 6]
    assert all(item.get("contentManifestAssetName") is None for item in upcoming)

    manifest_assets = [item["contentManifestAssetName"] for item in ready]
    assert len(manifest_assets) == len(set(manifest_assets))
    seen_pack_ids: set[str] = set()
    seen_releases: set[tuple[str, str, str]] = set()
    for grade in ready:
        manifest_path = ASSETS / grade["contentManifestAssetName"]
        assert manifest_path.is_file(), f"Missing manifest asset: {manifest_path.name}"
        manifest = read_json(manifest_path)
        assert manifest["schemaVersion"] == "1.0"
        assert manifest["gradeId"] == grade["gradeId"]
        assert manifest["gradeLevel"] == grade["gradeLevel"]
        curriculum_asset = ASSETS / manifest["curriculum"]["assetName"]
        assert curriculum_asset.is_file(), f"Missing curriculum asset for {grade['gradeId']}"
        curriculum = read_json(curriculum_asset)
        assert curriculum["gradeId"] == grade["gradeId"]
        assert curriculum["gradeLevel"] == grade["gradeLevel"]
        sections = curriculum["sections"]
        worlds = curriculum["worlds"]
        assert sections, f"Curriculum has no sections for {grade['gradeId']}"
        assert worlds and len({world["worldId"] for world in worlds}) == len(worlds)
        assert sorted(world["order"] for world in worlds) == list(range(1, len(worlds) + 1))
        assert len({section["sectionNumber"] for section in sections}) == len(sections)
        world_ids = {world["worldId"] for world in worlds}
        assert all(section["worldId"] in world_ids for section in sections)
        declared_sections = []
        for world in worlds:
            start, end = world["sectionRange"]
            assert start > 0 and end >= start
            declared_sections.extend(range(start, end + 1))
        actual_sections = {section["sectionNumber"] for section in sections}
        assert len(declared_sections) == len(set(declared_sections)), "World section ranges overlap"
        assert set(declared_sections) == actual_sections, "World ranges must cover all sections exactly once"
        world_by_id = {world["worldId"]: world for world in worlds}
        assert all(
            world_by_id[section["worldId"]]["sectionRange"][0]
            <= section["sectionNumber"]
            <= world_by_id[section["worldId"]]["sectionRange"][1]
            for section in sections
        ), "Section is outside its owning world range"

        subjects = manifest["subjects"]
        assert subjects and len({subject["subjectId"] for subject in subjects}) == len(subjects)
        for subject in subjects:
            pack_path = ASSETS / subject["contentPackAssetName"]
            graph_path = ASSETS / subject["skillGraphAssetName"]
            assert pack_path.is_file(), f"Missing content pack: {pack_path.name}"
            assert graph_path.is_file(), f"Missing skill graph: {graph_path.name}"
            pack = read_json(pack_path)
            graph = read_json(graph_path)
            pack_id = pack["pack"]["packId"]
            release_id = pack["contentReleaseId"]
            assert pack["grade"] == grade["gradeLevel"]
            assert pack_id == subject["expectedPackId"]
            assert pack_id.startswith(f"g{grade['gradeLevel']}-")
            assert release_id == subject["expectedContentReleaseId"]
            assert pack["schemaVersion"] == subject["expectedContentSchemaVersion"]
            assert pack["curriculumVersion"]["id"] == subject["curriculumVersionId"]
            assert manifest["curriculum"]["curriculumVersionId"] == subject["curriculumVersionId"]
            assert graph["curriculumVersionId"] == subject["curriculumVersionId"]
            assert graph["graphId"] == subject["expectedSkillGraphId"]
            assert graph["schemaVersion"] == subject["expectedSkillGraphSchemaVersion"]
            assert subject["curriculumVersionId"] == manifest["curriculum"]["curriculumVersionId"]
            assert pack_id not in seen_pack_ids, f"Pack ID reused across grades: {pack_id}"
            seen_pack_ids.add(pack_id)
            scope = (grade["gradeId"], subject["subjectId"], release_id)
            assert scope not in seen_releases, f"Duplicate release scope: {scope}"
            seen_releases.add(scope)

    # This release keeps the existing local database schema and isolates progress by pack/release.
    database = (ROOT / "android/app/src/main/java/com/mathadventure/app/data/local/MathAdventureDatabase.kt").read_text(encoding="utf-8")
    session_entity = (ROOT / "android/app/src/main/java/com/mathadventure/app/data/local/PilotSessionEntity.kt").read_text(encoding="utf-8")
    dao = (ROOT / "android/app/src/main/java/com/mathadventure/app/data/local/PilotSessionDao.kt").read_text(encoding="utf-8")
    runtime = (ROOT / "android/app/src/main/java/com/mathadventure/app/data/content/GradeContentManifest.kt").read_text(encoding="utf-8")
    navigation = (ROOT / "android/app/src/main/java/com/mathadventure/app/ui/navigation/MathAdventureNavigation.kt").read_text(encoding="utf-8")
    assert "version = 5" in database
    assert "val packId: String" in session_entity and "val contentReleaseId: String" in session_entity
    assert "WHERE packId = :packId AND contentReleaseId = :contentReleaseId" in dao
    assert "expectedGrade = grade.gradeLevel" in runtime
    assert "expectedPackId = subject.expectedPackId" in runtime
    assert "viewModel(" in navigation and "runtime.subject.expectedPackId" in navigation
    assert "GradeComingSoonScreen" in navigation

    print("PASS: six grade IDs, grade-owned manifests, asset references and grade-scoped pack identity.")
    print("PASS: grades 2-6 are selectable placeholders and cannot fall back to Grade 1 content.")
    print("PASS: Room v5 remains unchanged; sessions remain isolated by packId and contentReleaseId.")


if __name__ == "__main__":
    main()
