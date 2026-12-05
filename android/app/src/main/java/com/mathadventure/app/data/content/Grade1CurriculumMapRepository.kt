package com.mathadventure.app.data.content

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Grade-neutral curriculum roadmap.
 *
 * The data shape deliberately avoids assumptions about a fixed number of worlds or sections.
 * Individual grade manifests choose the curriculum asset for their grade.
 */
data class GradeCurriculumMap(
    val sourceVersion: String,
    val status: String,
    val importantNoteFa: String,
    val sectionCount: Int,
    val skillCount: Int,
    val pilotLessonCount: Int,
    val pilotActivityCount: Int,
    val skillsWithDraftActivities: Int,
    val skillsWithoutActivities: Int,
    val worlds: List<CurriculumWorld>,
    val sections: List<CurriculumSection>,
    val gradeId: String = "grade-1",
    val gradeLevel: Int = 1,
)

typealias Grade1CurriculumMap = GradeCurriculumMap

data class CurriculumWorld(
    val worldId: String,
    val order: Int,
    val titleFa: String,
    val sectionStart: Int,
    val sectionEnd: Int,
    val descriptionFa: String,
    val statusLabelFa: String,
)

data class CurriculumSection(
    val sectionNumber: Int,
    val printedPageStart: Int,
    val printedPageEnd: Int,
    val workingTitleFa: String,
    val focusSummaryFa: String,
    val worldId: String,
    val skillIds: List<String>,
    val pilotActivityIds: List<String>,
    val pilotSkillIds: List<String>,
    val statusLabelFa: String,
)

class CurriculumMapRepository(
    private val context: Context,
    private val assetName: String,
    private val expectedGradeId: String,
    private val expectedGradeLevel: Int,
) {
    fun load(): GradeCurriculumMap {
        require(assetName.isNotBlank()) { "Curriculum asset name must not be blank" }
        require(expectedGradeId.matches(Regex("grade-[1-6]"))) { "Invalid expected grade ID" }
        require(expectedGradeLevel in 1..6) { "Invalid expected grade level" }

        val raw = context.assets.open(assetName).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(raw)
        val gradeId = root.getString("gradeId")
        val gradeLevel = root.getInt("gradeLevel")
        val summary = root.getJSONObject("coverageSummary")
        val worldsJson = root.getJSONArray("worlds")
        val worlds = (0 until worldsJson.length()).map { index ->
            val item = worldsJson.getJSONObject(index)
            val range = item.getJSONArray("sectionRange")
            require(range.length() == 2) { "World sectionRange must contain exactly two values" }
            CurriculumWorld(
                worldId = item.getString("worldId"),
                order = item.getInt("order"),
                titleFa = item.getString("titleFa"),
                sectionStart = range.getInt(0),
                sectionEnd = range.getInt(1),
                descriptionFa = item.getString("descriptionFa"),
                statusLabelFa = item.getString("statusLabelFa"),
            )
        }
        val sectionsJson = root.getJSONArray("sections")
        val sections = (0 until sectionsJson.length()).map { index ->
            val item = sectionsJson.getJSONObject(index)
            val pages = item.getJSONArray("printedPages")
            require(pages.length() == 2) { "Section printedPages must contain exactly two values" }
            CurriculumSection(
                sectionNumber = item.getInt("sectionNumber"),
                printedPageStart = pages.getInt(0),
                printedPageEnd = pages.getInt(1),
                workingTitleFa = item.getString("workingTitleFa"),
                focusSummaryFa = item.getString("focusSummaryFa"),
                worldId = item.getString("worldId"),
                skillIds = item.getJSONArray("skillIds").stringList(),
                pilotActivityIds = item.getJSONArray("pilotActivityIds").stringList(),
                pilotSkillIds = item.getJSONArray("pilotSkillIds").stringList(),
                statusLabelFa = item.getString("statusLabelFa"),
            )
        }

        require(worlds.isNotEmpty()) { "Curriculum must contain at least one world" }
        require(sections.size == summary.getInt("sectionCount")) { "Section count does not match coverage summary" }
        require(worlds.map { it.worldId }.distinct().size == worlds.size) { "Duplicate world ID" }
        require(worlds.map { it.order }.distinct().size == worlds.size) { "Duplicate world order" }
        require(sections.isNotEmpty()) { "Curriculum must contain at least one section" }
        require(sections.map { it.sectionNumber }.distinct().size == sections.size) { "Duplicate section number" }
        require(worlds.map { it.order }.sorted() == (1..worlds.size).toList()) {
            "World order must be contiguous and start at one"
        }
        require(worlds.all { it.sectionStart > 0 && it.sectionEnd >= it.sectionStart }) {
            "Invalid world section range"
        }
        val worldIds = worlds.map { it.worldId }.toSet()
        require(sections.all { it.worldId in worldIds }) { "A section references an unknown world" }
        val declaredSectionNumbers = worlds.flatMap { it.sectionStart..it.sectionEnd }
        val actualSectionNumbers = sections.map { it.sectionNumber }
        require(declaredSectionNumbers.distinct().size == declaredSectionNumbers.size) {
            "World section ranges must not overlap"
        }
        require(declaredSectionNumbers.toSet() == actualSectionNumbers.toSet()) {
            "World section ranges must cover every section exactly once"
        }
        val worldById = worlds.associateBy { it.worldId }
        require(sections.all { section ->
            val world = worldById.getValue(section.worldId)
            section.sectionNumber in world.sectionStart..world.sectionEnd
        }) { "Section is outside its owning world range" }
        require(sections.all { it.printedPageStart > 0 && it.printedPageEnd >= it.printedPageStart }) {
            "Invalid printed page range"
        }

        require(gradeId == expectedGradeId) { "Curriculum gradeId does not match its manifest" }
        require(gradeLevel == expectedGradeLevel) { "Curriculum gradeLevel does not match its manifest" }

        return GradeCurriculumMap(
            sourceVersion = root.getString("sourceVersion"),
            status = root.getString("status"),
            importantNoteFa = root.optString("importantNoteFa"),
            sectionCount = summary.getInt("sectionCount"),
            skillCount = summary.optInt("skillCount", 0),
            pilotLessonCount = summary.optInt("pilotLessonCount", 0),
            pilotActivityCount = summary.optInt("pilotActivityCount", 0),
            skillsWithDraftActivities = summary.optInt("skillsWithDraftActivities", 0),
            skillsWithoutActivities = summary.optInt("skillsWithoutActivities", 0),
            worlds = worlds.sortedBy { it.order },
            sections = sections.sortedBy { it.sectionNumber },
            gradeId = gradeId,
            gradeLevel = gradeLevel,
        )
    }

    private fun JSONArray.stringList(): List<String> =
        (0 until length()).map { getString(it) }
}

/** Backward-compatible Grade 1 facade; newer grades use CurriculumMapRepository via their manifest. */
class Grade1CurriculumMapRepository(private val context: Context) {
    fun load(): Grade1CurriculumMap = CurriculumMapRepository(
        context = context,
        assetName = ASSET_NAME,
        expectedGradeId = "grade-1",
        expectedGradeLevel = 1,
    ).load()

    companion object {
        private const val ASSET_NAME = "grade1_curriculum_map.v1.json"
    }
}
