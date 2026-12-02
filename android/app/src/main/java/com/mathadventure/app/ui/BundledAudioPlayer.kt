package com.mathadventure.app.ui

import android.content.res.AssetManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import org.json.JSONObject

internal data class BundledAudioAsset(
    val assetId: String,
    val filePath: String,
    val role: String,
    val textFa: String,
)

internal object AudioAssetManifestParser {
    private val idPattern = Regex("^aud\\.[a-z0-9][a-z0-9._-]{2,90}$")
    private val pathPattern = Regex("^audio/[a-z0-9][a-z0-9._-]{2,100}\\.(mp3|ogg|wav)$")

    fun parse(packJson: String, manifestJson: String): Map<String, BundledAudioAsset> {
        val packRoot = JSONObject(packJson)
        val pack = packRoot.getJSONObject("pack")
        val packId = pack.getString("packId")
        val releaseId = packRoot.getString("contentReleaseId")
        val manifest = JSONObject(manifestJson)
        require(manifest.getString("schemaVersion") == "1.0.0")
        require(manifest.getString("packId") == packId)
        require(manifest.getString("contentReleaseId") == releaseId)

        data class Reference(
            val role: String,
            val text: String,
            val type: String,
            val lessonId: String,
            val itemId: String,
        )
        val references = linkedMapOf<String, Reference>()
        val lessons = packRoot.getJSONArray("lessons")
        for (i in 0 until lessons.length()) {
            val lesson = lessons.getJSONObject(i)
            val lessonId = lesson.getString("lessonId")
            val stages = lesson.optJSONArray("stageMap")
            if (stages != null) for (j in 0 until stages.length()) {
                val stage = stages.getJSONObject(j)
                val id = stage.optString("audioAssetId").takeIf { it.isNotBlank() && it != "null" } ?: continue
                require(idPattern.matches(id))
                require(references.put(id, Reference("stage_narration", stage.optString("audioScriptFa"), "stage", lessonId, stage.getString("stageId"))) == null)
            }
            val activities = lesson.optJSONArray("activities")
            if (activities != null) for (j in 0 until activities.length()) {
                val activity = activities.getJSONObject(j)
                val instruction = activity.optJSONObject("instruction") ?: continue
                val id = instruction.optString("audioAssetId").takeIf { it.isNotBlank() && it != "null" } ?: continue
                require(idPattern.matches(id))
                require(references.put(id, Reference("activity_instruction", instruction.optString("textFa"), "activity", lessonId, activity.getString("activityId"))) == null)
            }
        }

        val result = linkedMapOf<String, BundledAudioAsset>()
        val seen = mutableSetOf<String>()
        val items = manifest.getJSONArray("assets")
        for (i in 0 until items.length()) {
            val item = items.getJSONObject(i)
            val id = item.getString("assetId")
            require(seen.add(id))
            val ref = references[id] ?: error("Orphan audio manifest entry: $id")
            val target = item.getJSONObject("target")
            require(item.getString("role") == ref.role)
            require(item.getString("locale") == "fa-IR")
            require(item.getString("textFa") == ref.text)
            require(target.getString("type") == ref.type)
            require(target.getString("lessonId") == ref.lessonId)
            require(target.getString(if (ref.type == "stage") "stageId" else "activityId") == ref.itemId)

            val format = item.getString("format")
            val mime = when (format) {
                "mp3" -> "audio/mpeg"
                "ogg" -> "audio/ogg"
                "wav" -> "audio/wav"
                else -> error("Unsupported audio format")
            }
            require(item.getString("mimeType") == mime)
            val path = item.getString("filePath")
            require(pathPattern.matches(path) && !path.contains(".."))
            require(item.getInt("sizeBytes") in 128..10_485_760)
            require(item.getInt("durationMs") in 250..30_000)
            if (item.getString("reviewStatus") in setOf("approved", "published")) {
                result[id] = BundledAudioAsset(id, path, ref.role, ref.text)
            }
        }
        return result
    }
}

internal class BundledAudioPlayer(private val assets: AssetManager) {
    private var mediaPlayer: MediaPlayer? = null
    private val audioEntries: Map<String, BundledAudioAsset> by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        runCatching {
            val pack = assets.open("pilot_pack_01.sample.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val manifest = assets.open("audio-manifest.v1.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            AudioAssetManifestParser.parse(pack, manifest)
        }.getOrDefault(emptyMap())
    }

    fun canPlay(assetId: String?, role: String, text: String): Boolean {
        val entry = resolve(assetId, role, text) ?: return false
        return runCatching { assets.openFd(entry.filePath).use { true } }.getOrDefault(false)
    }

    fun play(assetId: String?, role: String, text: String, onError: () -> Unit): Boolean {
        val entry = resolve(assetId, role, text) ?: return false
        stop()
        val descriptor = runCatching { assets.openFd(entry.filePath) }.getOrNull() ?: return false
        val next = MediaPlayer()
        return try {
            next.setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
            descriptor.close()
            next.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            next.setOnPreparedListener { if (mediaPlayer === it) it.start() else it.release() }
            next.setOnCompletionListener {
                if (mediaPlayer === it) {
                    mediaPlayer = null
                    it.release()
                }
            }
            next.setOnErrorListener { player, _, _ ->
                if (mediaPlayer === player) {
                    mediaPlayer = null
                    player.release()
                }
                onError()
                true
            }
            mediaPlayer = next
            next.prepareAsync()
            true
        } catch (_: Exception) {
            runCatching { descriptor.close() }
            runCatching { next.release() }
            if (mediaPlayer === next) mediaPlayer = null
            false
        }
    }

    fun stop() {
        val current = mediaPlayer ?: return
        mediaPlayer = null
        runCatching { if (current.isPlaying) current.stop() }
        runCatching { current.release() }
    }

    fun release() = stop()

    private fun resolve(assetId: String?, role: String, text: String): BundledAudioAsset? {
        if (assetId.isNullOrBlank() || text.isBlank()) return null
        val entry = audioEntries[assetId] ?: return null
        return entry.takeIf { it.role == role && it.textFa == text }
    }
}
