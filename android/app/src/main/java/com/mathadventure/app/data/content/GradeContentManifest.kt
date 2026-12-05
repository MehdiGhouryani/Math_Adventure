package com.mathadventure.app.data.content

import android.content.Context
import org.json.JSONObject

data class GradeSubjectManifest(
    val subjectId: String,
    val titleFa: String,
    val contentPackAssetName: String,
    val skillGraphAssetName: String,
    val expectedPackId: String,
    val expectedContentReleaseId: String,
    val expectedContentSchemaVersion: String,
    val expectedSkillGraphId: String,
    val expectedSkillGraphSchemaVersion: String,
    val curriculumVersionId: String,
    val contentStatus: String,
)

data class GradeContentManifest(
    val schemaVersion: String,
    val gradeId: String,
    val gradeLevel: Int,
    val curriculumMapAssetName: String,
    val curriculumVersionId: String,
    val subjects: List<GradeSubjectManifest>,
) {
    fun subject(subjectId: String): GradeSubjectManifest? =
        subjects.firstOrNull { it.subjectId == subjectId }
}

/** Pure manifest parser; all file references are relative Android asset names, never URLs. */
object GradeContentManifestParser {
    fun parse(raw: String): GradeContentManifest {
        val root = JSONObject(raw)
        val schemaVersion = root.getString("schemaVersion")
        require(schemaVersion == "1.0") { "Unsupported grade manifest schema: $schemaVersion" }

        val gradeId = root.getString("gradeId")
        val gradeLevel = root.getInt("gradeLevel")
        require(gradeLevel in 1..6 && gradeId == "grade-$gradeLevel") {
            "Grade manifest identity is invalid"
        }

        val curriculum = root.getJSONObject("curriculum")
        val curriculumAsset = curriculum.getString("assetName")
        val curriculumVersionId = curriculum.getString("curriculumVersionId")
        require(curriculumAsset.isNotBlank() && curriculumVersionId.isNotBlank()) {
            "Curriculum asset and version references must not be blank"
        }

        val subjectsJson = root.getJSONArray("subjects")
        val subjects = (0 until subjectsJson.length()).map { index ->
            val item = subjectsJson.getJSONObject(index)
            val subjectId = item.getString("subjectId")
            val packId = item.getString("expectedPackId")
            require(subjectId.matches(Regex("[a-z][a-z0-9_-]{1,39}"))) { "Invalid subject ID" }
            require(packId.startsWith("g$gradeLevel-")) {
                "Pack IDs must be grade-scoped to keep progress isolated"
            }
            GradeSubjectManifest(
                subjectId = subjectId,
                titleFa = item.getString("titleFa"),
                contentPackAssetName = item.getString("contentPackAssetName"),
                skillGraphAssetName = item.getString("skillGraphAssetName"),
                expectedPackId = packId,
                expectedContentReleaseId = item.getString("expectedContentReleaseId"),
                expectedContentSchemaVersion = item.getString("expectedContentSchemaVersion"),
                expectedSkillGraphId = item.getString("expectedSkillGraphId"),
                expectedSkillGraphSchemaVersion = item.getString("expectedSkillGraphSchemaVersion"),
                curriculumVersionId = item.getString("curriculumVersionId"),
                contentStatus = item.getString("contentStatus"),
            )
        }

        require(subjects.isNotEmpty()) { "A grade manifest must declare at least one subject" }
        require(subjects.map { it.subjectId }.distinct().size == subjects.size) { "Duplicate subject ID" }
        require(subjects.map { it.expectedPackId }.distinct().size == subjects.size) { "Pack IDs must be unique within a grade" }
        require(subjects.all {
            it.titleFa.isNotBlank() && it.contentPackAssetName.isNotBlank() &&
                it.skillGraphAssetName.isNotBlank() && it.expectedContentReleaseId.isNotBlank() &&
                it.expectedContentSchemaVersion.isNotBlank() &&
                it.expectedSkillGraphId.isNotBlank() &&
                it.expectedSkillGraphSchemaVersion.isNotBlank() &&
                it.curriculumVersionId == curriculumVersionId
        }) { "Subject manifest contains an incomplete or mismatched curriculum reference" }

        return GradeContentManifest(
            schemaVersion = schemaVersion,
            gradeId = gradeId,
            gradeLevel = gradeLevel,
            curriculumMapAssetName = curriculumAsset,
            curriculumVersionId = curriculumVersionId,
            subjects = subjects,
        )
    }
}

class GradeContentManifestRepository(
    private val context: Context,
) {
    fun load(assetName: String): GradeContentManifest =
        context.assets.open(assetName).bufferedReader(Charsets.UTF_8).use { it.readText() }
            .let(GradeContentManifestParser::parse)
}

data class GradeRuntimeConfiguration(
    val grade: GradeCatalogEntry,
    val manifest: GradeContentManifest,
    val subject: GradeSubjectManifest,
    val curriculumMap: GradeCurriculumMap,
    val contentRepository: PilotContentRepository,
)

/**
 * Resolves the selected grade into one immutable content boundary.
 * Grade selection never silently falls back to another grade's content.
 */
class GradeRuntimeRepository(
    private val context: Context,
    private val manifestRepository: GradeContentManifestRepository = GradeContentManifestRepository(context),
) {
    fun load(
        grade: GradeCatalogEntry,
        subjectId: String = DEFAULT_SUBJECT_ID,
    ): GradeRuntimeConfiguration {
        require(grade.isRuntimeAvailable) { "Selected grade does not have a runtime content manifest" }
        val manifestAsset = requireNotNull(grade.contentManifestAssetName)
        val manifest = manifestRepository.load(manifestAsset)

        require(manifest.gradeId == grade.gradeId && manifest.gradeLevel == grade.gradeLevel) {
            "Grade manifest does not match the selected grade"
        }

        val subject = manifest.subject(subjectId)
            ?: error("Subject $subjectId is not available for ${grade.gradeId}")

        val curriculumMap = CurriculumMapRepository(
            context = context,
            assetName = manifest.curriculumMapAssetName,
            expectedGradeId = grade.gradeId,
            expectedGradeLevel = grade.gradeLevel,
        ).load()

        val skillGraphRepository = SkillGraphRepository(context, subject.skillGraphAssetName)
        val skillGraph = skillGraphRepository.load()
        require(skillGraph.graphId == subject.expectedSkillGraphId) {
            "Skill graph ID does not match the selected grade manifest"
        }
        require(skillGraph.schemaVersion == subject.expectedSkillGraphSchemaVersion) {
            "Skill graph schema version does not match the selected grade manifest"
        }
        require(skillGraph.curriculumVersionId == manifest.curriculumVersionId) {
            "Skill graph curriculum version does not match the selected grade manifest"
        }
        val contentRepository = PilotContentRepository(
            context = context,
            skillGraphRepository = skillGraphRepository,
            contentPackAssetName = subject.contentPackAssetName,
            expectedGrade = grade.gradeLevel,
            expectedPackId = subject.expectedPackId,
            expectedContentReleaseId = subject.expectedContentReleaseId,
            expectedContentSchemaVersion = subject.expectedContentSchemaVersion,
            expectedCurriculumVersionId = subject.curriculumVersionId,
        )

        return GradeRuntimeConfiguration(
            grade = grade,
            manifest = manifest,
            subject = subject,
            curriculumMap = curriculumMap,
            contentRepository = contentRepository,
        )
    }

    companion object {
        const val DEFAULT_SUBJECT_ID = "mathematics"
    }
}
