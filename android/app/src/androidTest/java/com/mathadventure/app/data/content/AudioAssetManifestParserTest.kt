package com.mathadventure.app.data.content

import com.mathadventure.app.ui.AudioAssetManifestParser
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class AudioAssetManifestParserTest {
    private fun packJson(): String {
        val stage = JSONObject().put("stageId", "story_context")
            .put("audioScriptFa", "داستان کوتاه باغ را گوش کن.")
            .put("audioAssetId", "aud.lesson.stage.story.v1")
        val instruction = JSONObject().put("textFa", "دو گروه را نگاه کن و جفت بساز.")
            .put("audioAssetId", "aud.lesson.activity.one.v1")
        val activity = JSONObject().put("activityId", "activity-one").put("instruction", instruction)
        val lesson = JSONObject().put("lessonId", "lesson-one")
            .put("stageMap", JSONArray().put(stage)).put("activities", JSONArray().put(activity))
        return JSONObject().put("contentReleaseId", "test-release-01")
            .put("pack", JSONObject().put("packId", "test-pack"))
            .put("lessons", JSONArray().put(lesson)).toString()
    }

    private fun asset(id: String, role: String, text: String, target: JSONObject, status: String = "approved") =
        JSONObject().put("assetId", id).put("locale", "fa-IR").put("role", role)
            .put("speakerId", "narrator-default").put("textFa", text)
            .put("filePath", "audio/" + id + ".mp3").put("format", "mp3").put("mimeType", "audio/mpeg")
            .put("sizeBytes", 512).put("durationMs", 1200).put("sha256", "a".repeat(64))
            .put("version", 1).put("reviewStatus", status).put("target", target)

    private fun manifestJson(releaseId: String = "test-release-01", activityStatus: String = "approved"): String {
        val entries = JSONArray()
            .put(asset("aud.lesson.stage.story.v1", "stage_narration", "داستان کوتاه باغ را گوش کن.",
                JSONObject().put("type", "stage").put("lessonId", "lesson-one").put("stageId", "story_context")))
            .put(asset("aud.lesson.activity.one.v1", "activity_instruction", "دو گروه را نگاه کن و جفت بساز.",
                JSONObject().put("type", "activity").put("lessonId", "lesson-one").put("activityId", "activity-one"), activityStatus))
        return JSONObject().put("schemaVersion", "1.0.0").put("packId", "test-pack")
            .put("contentReleaseId", releaseId).put("assets", entries).toString()
    }

    @Test
    fun onlyApprovedAssetsWithMatchingPackTargetRoleAndExactTextAreResolved() {
        val entries = AudioAssetManifestParser.parse(packJson(), manifestJson(activityStatus = "draft"))
        assertEquals(1, entries.size)
        assertTrue(entries.containsKey("aud.lesson.stage.story.v1"))
        assertFalse(entries.containsKey("aud.lesson.activity.one.v1"))
        assertEquals("stage_narration", entries["aud.lesson.stage.story.v1"]?.role)
        assertEquals("audio/aud.lesson.stage.story.v1.mp3", entries["aud.lesson.stage.story.v1"]?.filePath)
    }

    @Test(expected = IllegalArgumentException::class)
    fun mismatchedReleaseIsRejected() {
        AudioAssetManifestParser.parse(packJson(), manifestJson(releaseId = "different-release"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun mismatchedTextIsRejected() {
        val manifest = JSONObject(manifestJson())
        manifest.getJSONArray("assets").getJSONObject(0).put("textFa", "متن دیگری که با محتوا سازگار نیست.")
        AudioAssetManifestParser.parse(packJson(), manifest.toString())
    }

    @Test(expected = IllegalArgumentException::class)
    fun mismatchedTargetIsRejected() {
        val manifest = JSONObject(manifestJson())
        manifest.getJSONArray("assets").getJSONObject(0).getJSONObject("target").put("stageId", "hands_on")
        AudioAssetManifestParser.parse(packJson(), manifest.toString())
    }

    @Test(expected = IllegalArgumentException::class)
    fun unsafeAudioPathIsRejected() {
        val manifest = JSONObject(manifestJson())
        manifest.getJSONArray("assets").getJSONObject(0).put("filePath", "audio/../escape.mp3")
        AudioAssetManifestParser.parse(packJson(), manifest.toString())
    }

    @Test
    fun rejectsMismatchedFormatHashAndVersion() {
        for ((key, value) in listOf("format" to "wav", "sha256" to "x", "version" to 0)) {
            val manifest = JSONObject(manifestJson())
            manifest.getJSONArray("assets").getJSONObject(0).put(key, value)
            assertTrue(runCatching { AudioAssetManifestParser.parse(packJson(), manifest.toString()) }.isFailure)
        }
    }
}
