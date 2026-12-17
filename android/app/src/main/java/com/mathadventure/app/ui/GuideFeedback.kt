package com.mathadventure.app.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import com.mathadventure.app.R
import com.mathadventure.app.ui.components.MascotMood
import com.mathadventure.app.ui.theme.LocalReduceMotion
import kotlin.math.PI
import kotlin.math.sin

/** A restored answer is not a new event. Pause and review consume changes silently. */
internal class GuideEvents(completed: Boolean, hints: Int) {
    private var seenCompletion = completed
    private var seenHints = hints

    fun update(completed: Boolean, hints: Int, mood: MascotMood, silent: Boolean): MascotMood? {
        val fresh = completed && !seenCompletion
        val help = hints > seenHints
        val positive = mood == MascotMood.SUCCESS || mood == MascotMood.CELEBRATE
        // The evaluation and the Room completion can arrive in either order.
        if (completed && (positive || silent)) seenCompletion = true
        seenHints = hints
        return when {
            silent -> null
            fresh && positive -> mood
            help && !completed && mood == MascotMood.HINT -> MascotMood.HINT
            else -> null
        }
    }
}

/** Draw inside the portrait, never over the child's board. */
@Composable
internal fun guideAccent(cue: MascotMood?): Modifier {
    if (cue == null || LocalReduceMotion.current) return Modifier
    val phase = remember(cue) { Animatable(0f) }
    val celebration = cue == MascotMood.CELEBRATE
    val hint = cue == MascotMood.HINT
    LaunchedEffect(phase) {
        phase.animateTo(1f, tween(if (celebration) 460 else 320, easing = LinearEasing))
    }
    return Modifier.graphicsLayer {
        val lift = sin(PI * phase.value).toFloat()
        rotationZ = if (hint) -5f * lift else 0f
        translationY = if (hint) 0f else -size.height * lift * (if (celebration) .065f else .035f)
    }.drawWithContent {
        drawContent()
        if (!hint) {
            val t = phase.value
            val glow = sin(PI * t).toFloat().coerceIn(0f, 1f)
            if (glow > 0f) {
                val r = size.minDimension * .067f * glow
                repeat(if (celebration) 4 else 2) { i ->
                    val x = size.width * (if (i % 2 == 0) .09f else .91f)
                    val y = size.height * ((if (i < 2) .30f else .84f) - .18f * t)
                    val color = if (i % 2 == 0) Color(0xFFFFB524) else Color(0xFF16877A)
                    drawLine(color, Offset(x - r, y), Offset(x + r, y), r * .50f, alpha = glow)
                    drawLine(color, Offset(x, y - r), Offset(x, y + r), r * .50f, alpha = glow)
                }
            }
        }
    }
}

internal val guideAudioAttributes = AudioAttributes.Builder()
    .setUsage(AudioAttributes.USAGE_GAME)
    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
    .build()

/** Only bundled UI tones. A slow load drops the cue instead of playing it late. */
internal class GuideChimes(private val context: Context) {
    private var pool: SoundPool? = null
    private val ready = mutableSetOf<Int>()
    private var discovery = 0
    private var milestone = 0
    private var stream = 0

    fun load() {
        runCatching {
            val player = SoundPool.Builder().setMaxStreams(1)
                .setAudioAttributes(guideAudioAttributes)
                .build()
            pool = player
            player.setOnLoadCompleteListener { source, id, status ->
                if (source === pool && status == 0) ready.add(id)
            }
            discovery = player.load(context, R.raw.guide_discovery, 1)
            milestone = player.load(context, R.raw.guide_milestone, 1)
        }.onFailure { release() }
    }

    fun play(cue: MascotMood): Boolean {
        val id = when (cue) {
            MascotMood.SUCCESS -> discovery
            MascotMood.CELEBRATE -> milestone
            else -> return false
        }
        val player = pool ?: return false
        if (id !in ready) return false
        stream = runCatching { player.play(id, .65f, .65f, 1, 0, 1f) }.getOrDefault(0)
        return stream != 0
    }

    fun stop() {
        if (stream != 0) runCatching { pool?.stop(stream) }
        stream = 0
    }

    fun release() {
        stop()
        val old = pool
        pool = null
        ready.clear()
        old?.release()
    }

    fun canPlay(): Boolean {
        val accessibility = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return !accessibility.isTouchExplorationEnabled && !audio.isMusicActive &&
            audio.getStreamVolume(AudioManager.STREAM_MUSIC) > 0
    }
}
