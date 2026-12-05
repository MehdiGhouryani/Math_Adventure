package com.mathadventure.app.data.content

import android.content.Context
import com.mathadventure.app.core.learning.SectionSkillMap
import com.mathadventure.app.core.learning.SkillDefinition
import com.mathadventure.app.core.learning.SkillGraph
import org.json.JSONArray
import org.json.JSONObject

/** Loads the source-derived draft graph. It intentionally does not repair source dependencies. */
class SkillGraphRepository(
    private val context: Context,
    private val assetName: String = ASSET_NAME,
) {
    @Volatile
    private var cachedGraph: SkillGraph? = null
    private val cacheLock = Any()

    fun load(): SkillGraph {
        cachedGraph?.let { return it }
        return synchronized(cacheLock) {
            cachedGraph ?: parseGraph().also { cachedGraph = it }
        }
    }

    private fun parseGraph(): SkillGraph {
        val raw = context.assets.open(assetName).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(raw)
        val skillsJson = root.getJSONArray("skills")
        val skills = (0 until skillsJson.length()).map { index ->
            val item = skillsJson.getJSONObject(index)
            SkillDefinition(
                skillId = item.getString("skillId"),
                domainCode = item.getString("domainCode"),
                domainTitleFa = item.getString("domainTitleFa"),
                observableGoalFa = item.getString("observableGoalFa"),
                prerequisiteSkillIds = item.getJSONArray("prerequisiteSkillIds").toStringList(),
                relatedSections = item.getJSONArray("relatedSections").intList(),
            )
        }
        val sectionJson = root.getJSONArray("sectionSkillMap")
        val sectionMap = (0 until sectionJson.length()).map { index ->
            val item = sectionJson.getJSONObject(index)
            SectionSkillMap(
                sectionNumber = item.getInt("sectionNumber"),
                skillIds = item.getJSONArray("skillIds").toStringList(),
            )
        }
        return SkillGraph(
            graphId = root.getString("graphId"),
            curriculumVersionId = root.getString("curriculumVersionId"),
            schemaVersion = root.getString("schemaVersion"),
            status = root.getString("status"),
            skills = skills,
            sectionSkillMap = sectionMap,
        )
    }

    private fun JSONArray.toStringList(): List<String> =
        (0 until length()).map { getString(it) }

    private fun JSONArray.intList(): List<Int> =
        (0 until length()).map { getInt(it) }

    companion object {
        private const val ASSET_NAME = "grade1_skill_graph.v1.sample.json"
    }
}
