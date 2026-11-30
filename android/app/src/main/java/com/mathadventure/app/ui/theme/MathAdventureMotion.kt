package com.mathadventure.app.ui.theme

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** Pure system-scale policy, kept independently testable. */
internal fun isReduceMotionEnabled(animatorDurationScale: Float): Boolean =
    animatorDurationScale == 0f

internal val LocalReduceMotion = staticCompositionLocalOf { false }

/** Observes Android's global animator duration scale and exposes it to the entire app tree. */
@Composable
internal fun MathAdventureMotionProvider(content: @Composable () -> Unit) {
    val appContext = LocalContext.current.applicationContext
    val reduceMotion = remember(appContext) {
        mutableStateOf(readReduceMotionSetting(appContext))
    }

    DisposableEffect(appContext) {
        val resolver = appContext.contentResolver
        val settingUri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduceMotion.value = readReduceMotionSetting(appContext)
            }
        }
        resolver.registerContentObserver(settingUri, false, observer)
        reduceMotion.value = readReduceMotionSetting(appContext)
        onDispose { resolver.unregisterContentObserver(observer) }
    }

    CompositionLocalProvider(LocalReduceMotion provides reduceMotion.value, content = content)
}

private fun readReduceMotionSetting(context: Context): Boolean {
    val scale = runCatching {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }.getOrDefault(1f)
    return isReduceMotionEnabled(scale)
}

/** Short state fades for reduced motion; gentle spring response otherwise. */
internal fun <T> mathAdventureMotionSpec(reduceMotion: Boolean): FiniteAnimationSpec<T> =
    if (reduceMotion) tween(durationMillis = 100)
    else spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

@Composable
internal fun Modifier.animateContentSizeForMotion(): Modifier =
    animateContentSize(animationSpec = mathAdventureMotionSpec(LocalReduceMotion.current))

/** Low-amplitude, non-punitive cue; completely static when Reduce Motion is enabled. */
@Composable
internal fun Modifier.gentleShake(trigger: Int, enabled: Boolean = true): Modifier {
    val reduceMotion = LocalReduceMotion.current
    val offset = remember { Animatable(0f) }
    LaunchedEffect(trigger, enabled, reduceMotion) {
        offset.snapTo(0f)
        if (!reduceMotion && enabled && trigger > 0) {
            listOf(-3f, 3f, -2f, 2f, 0f).forEach { target ->
                offset.animateTo(
                    targetValue = target,
                    animationSpec = spring(
                        dampingRatio = 0.92f,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
        }
    }
    return this.offset(x = offset.value.dp)
}
