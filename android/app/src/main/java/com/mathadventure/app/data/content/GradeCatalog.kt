package com.mathadventure.app.data.content

import android.content.Context
import org.json.JSONObject

enum class GradeAvailability(val wireValue: String) {
    AVAILABLE_FOR_PREVIEW("available_for_preview"),
    COMING_SOON("coming_soon");

    companion object {
        fun fromWire(value: String): GradeAvailability =
            entries.firstOrNull { it.wireValue == value }
                ?: error("Unsupported grade availability: $value")
    }
}

data class GradeCatalogEntry(
    val gradeId: String,
    val gradeLevel: Int,
    val titleFa: String,
    val subtitleFa: String,
    val availability: GradeAvailability,
    val contentManifestAssetName: String?,
) {
    val isRuntimeAvailable: Boolean
        get() = availability == GradeAvailability.AVAILABLE_FOR_PREVIEW &&
            !contentManifestAssetName.isNullOrBlank()
}

data class GradeCatalog(
    val schemaVersion: String,
    val catalogVersion: String,
    val grades: List<GradeCatalogEntry>,
) {
    fun grade(gradeId: String): GradeCatalogEntry? = grades.firstOrNull { it.gradeId == gradeId }
}

/** Pure parser so the registry contract can be tested without Android or Room. */
object GradeCatalogParser {
    fun parse(raw: String): GradeCatalog {
        val root = JSONObject(raw)
        val schemaVersion = root.getString("schemaVersion")
        require(schemaVersion == "1.0") { "Unsupported grade catalog schema: $schemaVersion" }

        val gradesJson = root.getJSONArray("grades")
        val grades = (0 until gradesJson.length()).map { index ->
            val item = gradesJson.getJSONObject(index)
            val level = item.getInt("gradeLevel")
            val gradeId = item.getString("gradeId")
            val availability = GradeAvailability.fromWire(item.getString("availability"))
            val manifestAsset = item.optString("contentManifestAssetName")
                .takeIf { it.isNotBlank() && it != "null" }

            require(level in 1..6) { "Grade level must be between 1 and 6" }
            require(gradeId == "grade-$level") { "Grade ID must be stable and derived from its level" }
            require(item.getString("titleFa").isNotBlank()) { "Grade title must not be blank" }
            require(
                (availability == GradeAvailability.AVAILABLE_FOR_PREVIEW && !manifestAsset.isNullOrBlank()) ||
                    (availability == GradeAvailability.COMING_SOON && manifestAsset == null),
            ) {
                "Grade availability and content manifest reference are inconsistent for $gradeId"
            }

            GradeCatalogEntry(
                gradeId = gradeId,
                gradeLevel = level,
                titleFa = item.getString("titleFa"),
                subtitleFa = item.optString("subtitleFa"),
                availability = availability,
                contentManifestAssetName = manifestAsset,
            )
        }

        require(grades.size == 6) { "Grade catalog must declare exactly six primary-school grades" }
        require(grades.map { it.gradeLevel }.sorted() == (1..6).toList()) {
            "Grade catalog must contain each grade from 1 to 6 exactly once"
        }
        require(grades.map { it.gradeId }.distinct().size == grades.size) { "Duplicate grade ID" }
        require(grades.mapNotNull { it.contentManifestAssetName }.distinct().size ==
            grades.count { it.contentManifestAssetName != null }) {
            "Two grades must not point at the same content manifest"
        }
        require(grades.count { it.availability == GradeAvailability.AVAILABLE_FOR_PREVIEW } >= 1) {
            "At least one grade must have a runtime content manifest"
        }

        return GradeCatalog(
            schemaVersion = schemaVersion,
            catalogVersion = root.getString("catalogVersion"),
            grades = grades.sortedBy { it.gradeLevel },
        )
    }
}

class GradeCatalogRepository(
    private val context: Context,
    private val assetName: String = DEFAULT_ASSET_NAME,
) {
    @Volatile
    private var cachedCatalog: GradeCatalog? = null

    fun load(): GradeCatalog {
        cachedCatalog?.let { return it }
        return synchronized(this) {
            cachedCatalog ?: context.assets.open(assetName)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
                .let(GradeCatalogParser::parse)
                .also { cachedCatalog = it }
        }
    }

    companion object {
        const val DEFAULT_ASSET_NAME = "grade_catalog.v1.json"
    }
}
