package com.mathadventure.app.data.content

import android.content.Context
import org.json.JSONObject

/** Source-traceable Grade 1 roadmap. The source blueprint and content remain draft until educator review. */
data class Grade1CurriculumMap(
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
)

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

class Grade1CurriculumMapRepository(private val context: Context) {
    fun load(): Grade1CurriculumMap {
        val raw = context.assets.open(ASSET_NAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(raw)
        val summary = root.getJSONObject("coverageSummary")
        val worldsJson = root.getJSONArray("worlds")
        val worlds = (0 until worldsJson.length()).map { index ->
            val item = worldsJson.getJSONObject(index)
            val range = item.getJSONArray("sectionRange")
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

        require(worlds.size == 5) { "Grade 1 curriculum map must contain five worlds" }
        require(sections.size == summary.getInt("sectionCount")) { "Section count does not match coverage summary" }
        require(sections.map { it.sectionNumber }.distinct().size == sections.size) { "Duplicate section number" }

        return Grade1CurriculumMap(
            sourceVersion = root.getString("sourceVersion"),
            status = root.getString("status"),
            importantNoteFa = root.getString("importantNoteFa"),
            sectionCount = summary.getInt("sectionCount"),
            skillCount = summary.getInt("skillCount"),
            pilotLessonCount = summary.getInt("pilotLessonCount"),
            pilotActivityCount = summary.getInt("pilotActivityCount"),
            skillsWithDraftActivities = summary.getInt("skillsWithDraftActivities"),
            skillsWithoutActivities = summary.getInt("skillsWithoutActivities"),
            worlds = worlds,
            sections = sections,
        )
    }

    private fun org.json.JSONArray.stringList(): List<String> =
        (0 until length()).map { getString(it) }

    companion object {
        private const val ASSET_NAME = "grade1_curriculum_map.v1.json"
    }
}
