package com.mathadventure.app.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mathadventure.app.R
import com.mathadventure.app.core.learning.ActivityTask
import com.mathadventure.app.data.content.LessonStageContent
import com.mathadventure.app.ui.CountingObjectToken
import com.mathadventure.app.ui.ShapeGlyph
import com.mathadventure.app.ui.toPersianDigits
import com.mathadventure.app.ui.theme.AdventurePalette
import com.mathadventure.app.ui.theme.LocalReduceMotion
import com.mathadventure.app.ui.theme.animateContentSizeForMotion
import com.mathadventure.app.ui.theme.mathAdventureMotionSpec

/** A warm, pressable primary action with a visible darker lower edge. */
@Composable
internal fun Tactile3DButton(
    labelFa: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minHeight: Dp = 56.dp,
    content: (@Composable () -> Unit)? = null,
) {
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduceMotion) 5f else 0f,
        animationSpec = mathAdventureMotionSpec(reduceMotion),
        label = "tactile-primary-press",
    )
    val shape = RoundedCornerShape(20.dp)
    val foreground = if (enabled) AdventurePalette.teal else AdventurePalette.border
    val lowerEdge = if (enabled) AdventurePalette.tealDark else AdventurePalette.muted

    Box(modifier = modifier.heightIn(min = minHeight + 5.dp)) {
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(min = minHeight),
            color = lowerEdge,
            shape = shape,
        ) {}
        Surface(
            modifier = Modifier.align(Alignment.TopCenter)
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .offset(y = pressOffset.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = labelFa
                    role = Role.Button
                    stateDescription = if (enabled) "آماده برای لمس" else "فعلاً در دسترس نیست"
                    if (!enabled) disabled()
                }
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                ),
            color = foreground,
            shape = shape,
            border = BorderStroke(1.dp, lowerEdge.copy(alpha = 0.35f)),
            shadowElevation = if (enabled && !pressed) 2.dp else 0.dp,
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 15.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (content != null) {
                    content()
                } else {
                    Text(
                        labelFa,
                        color = if (enabled) Color.White else AdventurePalette.muted,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        }
    }
}

internal enum class MascotMood { IDLE, POINT, HINT, SUCCESS, CELEBRATE, SURPRISE }

/** Six existing mascot poses with subtle breathing and an optional hint glow. */
@Composable
internal fun AnimatedMascotView(
    mood: MascotMood,
    descriptionFa: String,
    modifier: Modifier = Modifier.size(64.dp),
) {
    val reduceMotion = LocalReduceMotion.current
    val breathingScale: Float
    val hintGlowAlpha: Float
    if (reduceMotion) {
        // Do not start an infinite transition at all when system motion is reduced.
        breathingScale = 1f
        hintGlowAlpha = 0.18f
    } else {
        val transition = rememberInfiniteTransition(label = "mascot-breathing")
        val animatedScale by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.018f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1700),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "mascot-breathing-scale",
        )
        val animatedGlow by transition.animateFloat(
            initialValue = 0.14f,
            targetValue = 0.28f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1100),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "mascot-hint-glow",
        )
        breathingScale = animatedScale
        hintGlowAlpha = animatedGlow
    }

    Box(
        modifier = modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .semantics(mergeDescendants = true) { contentDescription = descriptionFa },
        contentAlignment = Alignment.Center,
    ) {
        if (mood == MascotMood.HINT) {
            Surface(
                modifier = Modifier.size(58.dp).graphicsLayer {
                    alpha = if (reduceMotion) 0.18f else hintGlowAlpha
                },
                color = AdventurePalette.softOrange,
                shape = CircleShape,
            ) {}
        }
        Crossfade(targetState = mood, animationSpec = tween(if (reduceMotion) 90 else 230)) { currentMood ->
            Image(
                painter = painterResource(currentMood.drawable),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().graphicsLayer {
                    val scale = if (reduceMotion) 1f else breathingScale
                    scaleX = scale
                    scaleY = scale
                },
            )
        }
    }
}

private val MascotMood.drawable: Int
    get() = when (this) {
        MascotMood.IDLE -> R.drawable.mascot_idle
        MascotMood.POINT -> R.drawable.mascot_point
        MascotMood.HINT -> R.drawable.mascot_hint
        MascotMood.SUCCESS -> R.drawable.mascot_success
        MascotMood.CELEBRATE -> R.drawable.mascot_celebrate
        MascotMood.SURPRISE -> R.drawable.mascot_surprise
    }

/** Shared tactile base for bead, leaf, apple, shape and numeral items. */
@Composable
internal fun TactileMathToken(
    assetId: String,
    objectNameFa: String,
    objectOrdinal: Int? = null,
    contentDescriptionFa: String? = null,
    displayTextFa: String? = null,
    countLabelFa: String? = null,
    bounceTrigger: Int = 0,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier.size(64.dp),
    minimumTouchTarget: Dp = 48.dp,
    glyphSize: Dp = 34.dp,
    selectedStateFa: String = "انتخاب‌شده",
    unselectedStateFa: String = "آماده برای لمس",
) {
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reduceMotion && pressed) 0.94f else if (!reduceMotion && selected) 1.025f else 1f,
        animationSpec = mathAdventureMotionSpec(reduceMotion),
        label = "math-token-press-scale",
    )
    val bounceScale = remember { Animatable(1f) }
    LaunchedEffect(bounceTrigger, reduceMotion) {
        if (reduceMotion || bounceTrigger <= 0) {
            bounceScale.snapTo(1f)
        } else {
            bounceScale.snapTo(1f)
            bounceScale.animateTo(
                targetValue = 1.15f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
            bounceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
    }
    val isLeaf = assetId == "leaf.token"
    val tokenShape = if (isLeaf) {
        RoundedCornerShape(topStart = 24.dp, topEnd = 12.dp, bottomEnd = 24.dp, bottomStart = 12.dp)
    } else {
        CircleShape
    }
    val idleColor = if (isLeaf) Color(0xFFF0F8E8) else Color(0xFFE4F3F4)
    val outlineColor = if (isLeaf) Color(0xFF88B36F) else AdventurePalette.teal.copy(alpha = 0.55f)
    val accessibleName = contentDescriptionFa ?: buildString {
        append(objectNameFa)
        objectOrdinal?.let { append(" ${it.toPersianDigits()}") }
    }
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            enabled = enabled,
            role = Role.Button,
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
        )
    } else Modifier

    Surface(
        modifier = modifier.sizeIn(
            minWidth = minimumTouchTarget.coerceAtLeast(48.dp),
            minHeight = minimumTouchTarget.coerceAtLeast(48.dp),
        ).graphicsLayer {
            scaleX = scale * bounceScale.value
            scaleY = scale * bounceScale.value
        }.semantics(mergeDescendants = true) {
            contentDescription = accessibleName
            if (onClick != null) role = Role.Button
            stateDescription = if (selected) selectedStateFa else unselectedStateFa
        }.then(clickModifier),
        color = if (selected) AdventurePalette.softGreen else idleColor,
        shape = tokenShape,
        border = androidx.compose.foundation.BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) AdventurePalette.tealDark else outlineColor,
        ),
        shadowElevation = when {
            pressed && !reduceMotion -> 1.dp
            selected -> 5.dp
            isLeaf -> 4.dp
            else -> 3.dp
        },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                modifier = Modifier.align(Alignment.TopStart).padding(start = 9.dp, top = 8.dp).size(9.dp),
                color = Color.White.copy(alpha = if (reduceMotion) 0.35f else 0.52f),
                shape = CircleShape,
            ) {}
            when {
                displayTextFa != null -> Text(displayTextFa, color = AdventurePalette.tealDark, style = MaterialTheme.typography.titleMedium)
                assetId == "apple.red" -> AppleTokenGlyph(Modifier.size(glyphSize))
                assetId.startsWith("shape.") -> ShapeGlyph(assetId.removePrefix("shape."), Modifier.size(glyphSize))
                else -> CountingObjectToken(assetId, Modifier.size(glyphSize))
            }
            when {
                countLabelFa != null -> Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).size(22.dp),
                    color = AdventurePalette.tealDark,
                    shape = CircleShape,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(countLabelFa, color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
                selected -> Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).size(20.dp),
                    color = AdventurePalette.tealDark,
                    shape = CircleShape,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("✓", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleTokenGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val d = size.minDimension
        drawOval(Color(0xFFE66D62), Offset(d * 0.14f, d * 0.2f), androidx.compose.ui.geometry.Size(d * 0.72f, d * 0.68f))
        drawCircle(Color(0xFFF7A39A), d * 0.09f, Offset(d * 0.36f, d * 0.37f))
        drawLine(Color(0xFF7C5133), Offset(d * 0.5f, d * 0.23f), Offset(d * 0.55f, d * 0.04f), d * 0.06f)
        val leaf = Path().apply {
            moveTo(d * 0.53f, d * 0.13f)
            quadraticTo(d * 0.78f, d * 0.0f, d * 0.82f, d * 0.18f)
            quadraticTo(d * 0.66f, d * 0.29f, d * 0.53f, d * 0.13f)
        }
        drawPath(leaf, Color(0xFF62A96E))
        drawCircle(Color(0xFFB74F48), d * 0.36f, Offset(d * 0.5f, d * 0.56f), style = Stroke(width = d * 0.035f))
    }
}

/** Animated seven-step progress for the production Pilot path. */
@Composable
internal fun WorldStageProgressBar(
    stages: List<LessonStageContent>,
    activities: List<ActivityTask>,
    completedActivityIds: Set<String>,
    currentStageId: String?,
    currentActivityId: String? = null,
    isReview: Boolean,
) {
    if (stages.isEmpty()) return
    val currentIndex = stages.indexOfFirst { it.stageId == currentStageId }.takeIf { it >= 0 } ?: 0
    val currentStage = stages[currentIndex]
    val currentStageTitleFa = if (currentStage.completionMode == "evidence_summary") "مرور یادگیری" else currentStage.titleFa
    val currentActivities = activities.filter { it.stageId == currentStage.stageId }
    val currentActivityIndex = currentActivities.indexOfFirst { it.activityId == currentActivityId }
    val activityPositionLabel = if (currentActivityIndex >= 0 && currentActivities.size > 1) {
        "بازی ${(currentActivityIndex + 1).toPersianDigits()} از ${currentActivities.size.toPersianDigits()} در این گام"
    } else {
        null
    }
    val reduceMotion = LocalReduceMotion.current
    val progressDescription = buildString {
        append(if (isReview) "مرور" else "مسیر یادگیری")
        append("؛ گام ${(currentIndex + 1).toPersianDigits()} از ${stages.size.toPersianDigits()}: $currentStageTitleFa")
        if (currentActivityIndex >= 0) append("؛ بازی ${(currentActivityIndex + 1).toPersianDigits()} از ${currentActivities.size.toPersianDigits()}")
        when (currentStage.completionMode) {
            "lesson_entry" -> append("؛ آشنایی با درس؛ بدون امتیاز")
            "evidence_summary" -> append("؛ مرور یادگیری؛ بدون امتیاز")
            else -> when {
                currentStage.interactionMode == "offline_manipulative" ->
                    append("؛ کار با ابزار واقعی؛ بدون ثبت پاسخ در برنامه")
                currentStage.completionMode == "unscored_guidance" ->
                    append("؛ راهنمایی؛ بدون امتیاز")
                currentActivities.isEmpty() -> append("؛ این گام بازی جداگانه ندارد")
                currentActivities.all { it.activityId in completedActivityIds } ->
                    append("؛ همهٔ بازی‌های این گام کامل شدند")
            }
        }
    }
    Column(
        modifier = Modifier.fillMaxWidth().animateContentSizeForMotion()
            .semantics(mergeDescendants = true) { contentDescription = progressDescription },
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("گام ${(currentIndex + 1).toPersianDigits()} از ${stages.size.toPersianDigits()}", style = MaterialTheme.typography.labelSmall, color = AdventurePalette.muted)
            Text(currentStageTitleFa, style = MaterialTheme.typography.labelMedium, color = AdventurePalette.tealDark, maxLines = 1)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            stages.forEachIndexed { index, stage ->
                val stageActivities = activities.filter { it.stageId == stage.stageId }
                val hasActivities = stageActivities.isNotEmpty()
                val complete = hasActivities && stageActivities.all { it.activityId in completedActivityIds }
                val current = index == currentIndex
                val passedWithoutAssessment = !hasActivities && index < currentIndex
                val unscoredState = when (stage.completionMode) {
                    "lesson_entry" -> "گام آشنایی با درس؛ بدون امتیاز"
                    "evidence_summary" -> "مرور یادگیری؛ بدون امتیاز"
                    else -> when (stage.interactionMode) {
                        "offline_manipulative" -> "گام کار با ابزار واقعی؛ بدون ثبت پاسخ در برنامه"
                        else -> "از این گام عبور شد؛ بدون بازی امتیازدار"
                    }
                }
                val nodeScale by animateFloatAsState(
                    targetValue = if (current && !reduceMotion) 1.10f else 1f,
                    animationSpec = mathAdventureMotionSpec(reduceMotion),
                    label = "world-stage-node-scale",
                )
                val nodeColor by animateColorAsState(
                    targetValue = when {
                        complete -> AdventurePalette.teal
                        current -> AdventurePalette.orange
                        passedWithoutAssessment -> AdventurePalette.softBlue
                        else -> AdventurePalette.border
                    },
                    animationSpec = mathAdventureMotionSpec(reduceMotion),
                    label = "world-stage-node-color",
                )
                Surface(
                    modifier = Modifier.size(30.dp).graphicsLayer { scaleX = nodeScale; scaleY = nodeScale }
                        .semantics {
                            contentDescription = "گام ${(index + 1).toPersianDigits()}: ${if (stage.completionMode == "evidence_summary") "مرور یادگیری" else stage.titleFa}"
                            stateDescription = when {
                                complete -> "بازی‌های این گام کامل شدند"
                                current && stageActivities.isEmpty() && stage.completionMode == "evidence_summary" ->
                                    "گام فعلی؛ مرور یادگیری"
                                current && stage.interactionMode == "offline_manipulative" ->
                                    "گام فعلی؛ کار با ابزار واقعی"
                                current && stage.completionMode == "lesson_entry" ->
                                    "گام فعلی؛ آشنایی با درس"
                                current -> "گام فعلی"
                                passedWithoutAssessment -> unscoredState
                                stageActivities.isEmpty() && stage.completionMode == "lesson_entry" ->
                                    "گام آشنایی با درس؛ بدون امتیاز"
                                stageActivities.isEmpty() && stage.completionMode == "evidence_summary" ->
                                    "مرور یادگیری؛ بدون امتیاز"
                                stageActivities.isEmpty() && stage.interactionMode == "offline_manipulative" ->
                                    "کار با ابزار واقعی؛ بدون ثبت پاسخ در برنامه"
                                stageActivities.isEmpty() -> "بازی مستقلی ندارد"
                                else -> "باقی‌مانده"
                            }
                        },
                    color = nodeColor,
                    shape = CircleShape,
                    border = if (current) androidx.compose.foundation.BorderStroke(2.dp, AdventurePalette.tealDark) else null,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            if (complete) "✓" else (index + 1).toPersianDigits(),
                            color = if (complete || current) Color.White else AdventurePalette.tealDark,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
                if (index < stages.lastIndex) {
                    Box(
                        Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(50))
                            .background(
                                when {
                                    complete -> AdventurePalette.teal
                                    passedWithoutAssessment -> AdventurePalette.softBlue
                                    else -> AdventurePalette.border
                                },
                            ),
                    )
                }
            }
        }
        if (activityPositionLabel != null) {
            Surface(
                modifier = Modifier.align(Alignment.Start),
                color = AdventurePalette.softBlue,
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    activityPositionLabel,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = AdventurePalette.tealDark,
                )
            }
        }
    }
}
