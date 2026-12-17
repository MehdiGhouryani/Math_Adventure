package com.mathadventure.app.ui

import android.content.res.AssetManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.AudioFocusRequest
import android.media.AudioManager
import java.security.MessageDigest
import org.json.JSONObject

internal data class BundledAudioAsset(
    val assetId: String,
    val filePath: String,
    val role: String,
    val textFa: String,
    val size: Int,
    val hash: String,
    val durationMs: Int,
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
        require(items.length() <= 200 && manifest.length() == 4)
        val paths = mutableSetOf<String>()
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
            require(target.length() == 3 && item.length() == 14)
            require(ref.text.length in 4..300 && item.getInt("version") >= 1)
            require(item.getString("speakerId").matches(Regex("[a-z0-9][a-z0-9._-]{1,40}")))
            require(paths.add(path) && path.endsWith(".$format"))
            val hash = item.getString("sha256")
            require(hash.matches(Regex("[a-f0-9]{64}")))
            require(item.getString("reviewStatus") in setOf("draft", "reviewed", "approved", "published", "retired"))
            require(pathPattern.matches(path) && !path.contains(".."))
            require(item.getInt("sizeBytes") in 128..10_485_760)
            require(item.getInt("durationMs") in 250..30_000)
            if (item.getString("reviewStatus") in setOf("approved", "published")) {
                result[id] = BundledAudioAsset(id, path, ref.role, ref.text, item.getInt("sizeBytes"), hash, item.getInt("durationMs"))
            }
        }
        require(seen == references.keys)
        return result
    }
}

internal val speechAttributes = AudioAttributes.Builder()
    .setUsage(AudioAttributes.USAGE_MEDIA)
    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
    .build()

internal class InstructionFocus(private val manager: AudioManager) {
    private var active: AudioFocusRequest? = null

    fun acquire(attributes: AudioAttributes = speechAttributes, stop: () -> Unit): Boolean {
        release()
        lateinit var request: AudioFocusRequest
        request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(attributes)
            .setWillPauseWhenDucked(true)
            .setOnAudioFocusChangeListener { change ->
                if (change < 0 && active === request) stop()
            }.build()
        if (runCatching { manager.requestAudioFocus(request) }.getOrNull() != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return false
        active = request
        return true
    }

    fun release() {
        val request = active ?: return
        active = null
        runCatching { manager.abandonAudioFocusRequest(request) }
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

    @Volatile private var verified: BundledAudioAsset? = null

    fun canPlay(assetId: String?, role: String, text: String): Boolean {
        val entry = resolve(assetId, role, text) ?: return false
        return runCatching {
            assets.openFd(entry.filePath).use { require(it.length == entry.size.toLong()) }
            val digest = MessageDigest.getInstance("SHA-256")
            assets.open(entry.filePath).use { stream ->
                val buffer = ByteArray(8192)
                val header = ByteArray(12)
                java.io.DataInputStream(stream).readFully(header)
                val prefix = String(header, Charsets.ISO_8859_1)
                require(when (entry.filePath.substringAfterLast('.')) {
                    "wav" -> prefix.startsWith("RIFF") && prefix.endsWith("WAVE")
                    "ogg" -> prefix.startsWith("OggS")
                    "mp3" -> prefix.startsWith("ID3") ||
                        (header[0].toInt() == -1 && (header[1].toInt() and 224) == 224)
                    else -> false
                })
                digest.update(header)
                while (true) {
                    val count = stream.read(buffer)
                    if (count < 0) break
                    digest.update(buffer, 0, count)
                }
            }
            require(digest.digest().joinToString("") { "%02x".format(it) } == entry.hash)
            verified = entry
            true
        }.getOrDefault(false)
    }

    fun play(assetId: String?, role: String, text: String, onDone: () -> Unit, onError: () -> Unit): Boolean {
        val entry = resolve(assetId, role, text) ?: return false
        if (verified != entry) return false
        stop()
        val descriptor = runCatching { assets.openFd(entry.filePath) }.getOrNull() ?: return false
        val next = runCatching { MediaPlayer() }.getOrElse { descriptor.close(); return false }
        return try {
            next.setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
            descriptor.close()
            next.setAudioAttributes(speechAttributes)
            next.setOnPreparedListener { player ->
                if (mediaPlayer === player) runCatching {
                    require(player.duration in 250..30_000 && kotlin.math.abs(player.duration - entry.durationMs) <= 100)
                    player.start()
                }.onFailure {
                    stop()
                    onError()
                }
            }
            next.setOnCompletionListener {
                if (mediaPlayer === it) {
                    mediaPlayer = null
                    it.release()
                    onDone()
                }
            }
            next.setOnErrorListener { player, _, _ ->
                if (mediaPlayer === player) {
                    mediaPlayer = null
                    player.release()
                    onError()
                }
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
