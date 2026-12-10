package com.mathadventure.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import com.mathadventure.app.R
import com.mathadventure.app.ui.theme.AdventurePalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Small, original vector-drawn guide mascot. Kept intentionally simple so it remains clear at small sizes. */
@Composable
internal fun CompassGuide(modifier: Modifier = Modifier.size(88.dp)) {
    Canvas(modifier = modifier.semantics { contentDescription = "راهنمای قطب‌نما" }) {
        val d = size.minDimension
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(Color(0xFF145B57), radius = d * 0.47f, center = c)
        drawCircle(Color(0xFF218C83), radius = d * 0.425f, center = c)
        drawCircle(Color(0xFFFFFEFA), radius = d * 0.345f, center = c)

        val northNeedle = Path().apply {
            moveTo(c.x, d * 0.105f)
            lineTo(d * 0.60f, d * 0.34f)
            lineTo(c.x, d * 0.29f)
            lineTo(d * 0.40f, d * 0.34f)
            close()
        }
        drawPath(northNeedle, color = AdventurePalette.orange)
        drawCircle(Color(0xFF145B57), radius = d * 0.025f, center = Offset(d * 0.405f, d * 0.47f))
        drawCircle(Color(0xFF145B57), radius = d * 0.025f, center = Offset(d * 0.595f, d * 0.47f))

        val smile = Path().apply {
            moveTo(d * 0.405f, d * 0.585f)
            quadraticTo(d * 0.50f, d * 0.69f, d * 0.595f, d * 0.585f)
        }
        drawPath(
            smile,
            color = Color(0xFF145B57),
            style = Stroke(width = d * 0.035f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
        )
        drawCircle(Color(0xFFFFD18B), radius = d * 0.035f, center = Offset(d * 0.29f, d * 0.59f))
        drawCircle(Color(0xFFFFD18B), radius = d * 0.035f, center = Offset(d * 0.71f, d * 0.59f))
    }
}

/** A tactile-looking math bead drawn with vectors rather than a font glyph. */
@Composable
internal fun BeadToken(
    modifier: Modifier = Modifier.size(26.dp),
    removed: Boolean = false,
) {
    Canvas(modifier = modifier) {
        val d = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        val beadColor = if (removed) Color(0xFFD8DED9) else AdventurePalette.teal
        drawCircle(beadColor, radius = d * 0.42f, center = center)
        drawCircle(
            color = Color.White.copy(alpha = if (removed) 0.25f else 0.48f),
            radius = d * 0.13f,
            center = Offset(center.x - d * 0.14f, center.y - d * 0.15f),
        )
        drawCircle(
            color = Color(0xFF145B57).copy(alpha = 0.28f),
            radius = d * 0.42f,
            center = center,
            style = Stroke(width = d * 0.045f),
        )
        if (removed) {
            drawLine(
                color = Color(0xFFC36B50),
                start = Offset(d * 0.22f, d * 0.78f),
                end = Offset(d * 0.78f, d * 0.22f),
                strokeWidth = d * 0.09f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            )
        }
    }
}


/** Original vector symbols for repeating-pattern activities; text labels remain visible beside each symbol. */
@Composable
internal fun PatternGlyph(value: String, modifier: Modifier = Modifier.size(26.dp)) {
    Canvas(modifier = modifier) {
        val d = size.minDimension
        when (value) {
            "leaf" -> {
                val leafPath = Path().apply {
                    moveTo(d * 0.17f, d * 0.78f)
                    cubicTo(d * 0.08f, d * 0.48f, d * 0.17f, d * 0.12f, d * 0.55f, d * 0.08f)
                    cubicTo(d * 0.92f, d * 0.10f, d * 0.90f, d * 0.47f, d * 0.69f, d * 0.75f)
                    cubicTo(d * 0.48f, d * 0.98f, d * 0.27f, d * 0.94f, d * 0.17f, d * 0.78f)
                    close()
                }
                drawPath(
                    leafPath,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFB5D98B), Color(0xFF5E9F57), Color(0xFF34784D)),
                        start = Offset(d * 0.20f, d * 0.05f),
                        end = Offset(d * 0.78f, d * 0.92f),
                    ),
                )
                drawPath(
                    leafPath,
                    color = Color(0xFF2F6F45).copy(alpha = 0.55f),
                    style = Stroke(width = d * 0.035f),
                )
                drawLine(
                    color = Color(0xFFE9F6D8),
                    start = Offset(d * 0.23f, d * 0.82f),
                    end = Offset(d * 0.75f, d * 0.22f),
                    strokeWidth = d * 0.045f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                )
                listOf(
                    Offset(d * 0.36f, d * 0.65f) to Offset(d * 0.25f, d * 0.44f),
                    Offset(d * 0.48f, d * 0.52f) to Offset(d * 0.43f, d * 0.29f),
                    Offset(d * 0.57f, d * 0.41f) to Offset(d * 0.72f, d * 0.34f),
                ).forEach { (from, to) ->
                    drawLine(
                        color = Color(0xFFDDF0C8).copy(alpha = 0.85f),
                        start = from,
                        end = to,
                        strokeWidth = d * 0.025f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    )
                }
            }
            "star" -> {
                val path = Path()
                for (point in 0 until 10) {
                    val radius = if (point % 2 == 0) d * 0.43f else d * 0.19f
                    val angle = -PI / 2.0 + point * PI / 5.0
                    val x = d * 0.5f + cos(angle).toFloat() * radius
                    val y = d * 0.5f + sin(angle).toFloat() * radius
                    if (point == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path, Color(0xFFF2B94B))
            }
            "heart" -> {
                val path = Path().apply {
                    moveTo(d * 0.50f, d * 0.86f)
                    cubicTo(d * 0.40f, d * 0.74f, d * 0.12f, d * 0.55f, d * 0.15f, d * 0.34f)
                    cubicTo(d * 0.18f, d * 0.10f, d * 0.42f, d * 0.10f, d * 0.50f, d * 0.30f)
                    cubicTo(d * 0.58f, d * 0.10f, d * 0.82f, d * 0.10f, d * 0.85f, d * 0.34f)
                    cubicTo(d * 0.88f, d * 0.55f, d * 0.60f, d * 0.74f, d * 0.50f, d * 0.86f)
                    close()
                }
                drawPath(path, Color(0xFFE88AA0))
            }
            else -> {
                drawCircle(AdventurePalette.orange, radius = d * 0.34f)
            }
        }
    }
}


/** Renders the authored counting-object asset ID; content validation rejects unknown IDs. */
@Composable
internal fun CountingObjectToken(
    assetId: String,
    modifier: Modifier = Modifier.size(26.dp),
    removed: Boolean = false,
) {
    when (assetId) {
        "leaf.token" -> PatternGlyph("leaf", modifier)
        "bead.teal", "token.default" -> BeadToken(modifier, removed)
        "grid.point" -> Canvas(modifier = modifier) {
            drawCircle(
                color = AdventurePalette.tealDark,
                radius = size.minDimension * 0.22f,
                center = Offset(size.width / 2f, size.height / 2f),
            )
        }
        else -> error("Unsupported counting object asset: $assetId")
    }
}


/** Stable, cross-device vector cues for visual-first activity prompts. */
internal enum class PromptCueKind {
    TOUCH,
    COUNT,
    GROUPS,
    PATTERN,
    COMPARE,
    GRID,
    SHAPE,
    CHOICE,
    PATH,
    ADD,
    REMOVE,
}

@Composable
internal fun PromptCueGlyph(kind: PromptCueKind, modifier: Modifier = Modifier.size(28.dp)) {
    Canvas(modifier = modifier) {
        val d = size.minDimension
        val primary = AdventurePalette.tealDark
        val accent = AdventurePalette.orange
        val secondary = Color(0xFF4E9F89)
        val pale = Color(0xFFFFD18B)
        val stroke = d * 0.065f

        when (kind) {
            PromptCueKind.TOUCH -> {
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(d * 0.30f, d * 0.47f),
                    size = Size(d * 0.46f, d * 0.38f),
                    cornerRadius = CornerRadius(d * 0.13f),
                )
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(d * 0.39f, d * 0.15f),
                    size = Size(d * 0.16f, d * 0.53f),
                    cornerRadius = CornerRadius(d * 0.08f),
                )
                drawCircle(accent, d * 0.09f, Offset(d * 0.77f, d * 0.26f), style = Stroke(stroke))
                drawCircle(accent, d * 0.17f, Offset(d * 0.77f, d * 0.26f), style = Stroke(stroke))
            }
            PromptCueKind.COUNT -> {
                drawRoundRect(primary, Offset(d * 0.15f, d * 0.18f), Size(d * 0.70f, d * 0.64f), CornerRadius(d * 0.12f), style = Stroke(stroke))
                listOf(
                    Offset(d * 0.36f, d * 0.39f),
                    Offset(d * 0.64f, d * 0.39f),
                    Offset(d * 0.36f, d * 0.62f),
                    Offset(d * 0.64f, d * 0.62f),
                ).forEachIndexed { index, point ->
                    drawCircle(if (index % 2 == 0) secondary else accent, d * 0.075f, point)
                }
            }
            PromptCueKind.GROUPS -> {
                drawRoundRect(secondary, Offset(d * 0.08f, d * 0.24f), Size(d * 0.37f, d * 0.52f), CornerRadius(d * 0.10f), style = Stroke(stroke))
                drawRoundRect(primary, Offset(d * 0.55f, d * 0.24f), Size(d * 0.37f, d * 0.52f), CornerRadius(d * 0.10f), style = Stroke(stroke))
                listOf(Offset(d * 0.20f, d * 0.42f), Offset(d * 0.33f, d * 0.58f)).forEach { drawCircle(secondary, d * 0.065f, it) }
                listOf(Offset(d * 0.67f, d * 0.42f), Offset(d * 0.80f, d * 0.58f)).forEach { drawCircle(accent, d * 0.065f, it) }
            }
            PromptCueKind.PATTERN -> {
                drawRoundRect(secondary, Offset(d * 0.08f, d * 0.29f), Size(d * 0.24f, d * 0.42f), CornerRadius(d * 0.06f))
                drawCircle(accent, d * 0.12f, Offset(d * 0.50f, d * 0.50f))
                val diamond = Path().apply {
                    moveTo(d * 0.80f, d * 0.27f)
                    lineTo(d * 0.94f, d * 0.50f)
                    lineTo(d * 0.80f, d * 0.73f)
                    lineTo(d * 0.66f, d * 0.50f)
                    close()
                }
                drawPath(diamond, primary)
                drawLine(primary.copy(alpha = 0.5f), Offset(d * 0.08f, d * 0.84f), Offset(d * 0.92f, d * 0.84f), strokeWidth = stroke)
            }
            PromptCueKind.COMPARE -> {
                drawRoundRect(secondary, Offset(d * 0.15f, d * 0.45f), Size(d * 0.24f, d * 0.38f), CornerRadius(d * 0.06f))
                drawRoundRect(accent, Offset(d * 0.61f, d * 0.25f), Size(d * 0.24f, d * 0.58f), CornerRadius(d * 0.06f))
                drawLine(primary, Offset(d * 0.08f, d * 0.86f), Offset(d * 0.92f, d * 0.86f), strokeWidth = stroke)
            }
            PromptCueKind.GRID -> {
                for (row in 0..1) for (column in 0..1) {
                    drawRoundRect(
                        if ((row + column) % 2 == 0) secondary else pale,
                        Offset(d * (0.17f + column * 0.36f), d * (0.17f + row * 0.36f)),
                        Size(d * 0.29f, d * 0.29f),
                        CornerRadius(d * 0.055f),
                    )
                }
                drawRoundRect(primary, Offset(d * 0.12f, d * 0.12f), Size(d * 0.76f, d * 0.76f), CornerRadius(d * 0.08f), style = Stroke(stroke))
            }
            PromptCueKind.SHAPE -> {
                drawCircle(secondary, d * 0.13f, Offset(d * 0.23f, d * 0.55f))
                val triangle = Path().apply {
                    moveTo(d * 0.49f, d * 0.72f)
                    lineTo(d * 0.68f, d * 0.31f)
                    lineTo(d * 0.88f, d * 0.72f)
                    close()
                }
                drawPath(triangle, accent)
                drawRoundRect(primary, Offset(d * 0.13f, d * 0.13f), Size(d * 0.74f, d * 0.74f), CornerRadius(d * 0.08f), style = Stroke(stroke))
            }
            PromptCueKind.CHOICE -> {
                drawRoundRect(primary, Offset(d * 0.12f, d * 0.17f), Size(d * 0.76f, d * 0.66f), CornerRadius(d * 0.10f), style = Stroke(stroke))
                val check = Path().apply {
                    moveTo(d * 0.28f, d * 0.51f)
                    lineTo(d * 0.43f, d * 0.66f)
                    lineTo(d * 0.73f, d * 0.34f)
                }
                drawPath(check, secondary, style = Stroke(width = d * 0.10f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
            }
            PromptCueKind.PATH -> {
                drawLine(secondary, Offset(d * 0.18f, d * 0.70f), Offset(d * 0.48f, d * 0.32f), strokeWidth = stroke * 1.4f)
                drawLine(secondary, Offset(d * 0.48f, d * 0.32f), Offset(d * 0.82f, d * 0.65f), strokeWidth = stroke * 1.4f)
                listOf(Offset(d * 0.18f, d * 0.70f), Offset(d * 0.48f, d * 0.32f), Offset(d * 0.82f, d * 0.65f)).forEachIndexed { index, point ->
                    drawCircle(if (index == 1) accent else primary, d * 0.11f, point)
                }
            }
            PromptCueKind.ADD -> {
                drawLine(secondary, Offset(d * 0.50f, d * 0.13f), Offset(d * 0.50f, d * 0.87f), strokeWidth = d * 0.13f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                drawLine(secondary, Offset(d * 0.13f, d * 0.50f), Offset(d * 0.87f, d * 0.50f), strokeWidth = d * 0.13f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            }
            PromptCueKind.REMOVE -> {
                drawLine(accent, Offset(d * 0.14f, d * 0.50f), Offset(d * 0.86f, d * 0.50f), strokeWidth = d * 0.14f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            }
        }
    }
}


/** Reusable scene mapping shares world identity art without duplicating lesson-specific bitmaps. */
internal data class LessonSceneArtwork(
    val resourceId: Int,
    val descriptionFa: String,
)

internal fun lessonSceneArtwork(lessonId: String): LessonSceneArtwork = when (lessonId) {
    "g1-counting-001" -> LessonSceneArtwork(R.drawable.stage_scene_counting, "قطب‌نما در باغچه کنار مهره‌ها و برگ‌ها")
    "g1-pattern-001" -> LessonSceneArtwork(R.drawable.stage_scene_pattern, "پرنده کنار ردیف تکرارشوندهٔ برگ و ستاره")
    "g1-compare-sets-001" -> LessonSceneArtwork(R.drawable.stage_scene_compare, "خرگوش و دو سبد سیب با تعداد متفاوت")
    "g1-number-neighbor-001" -> LessonSceneArtwork(R.drawable.stage_scene_number_path, "قورباغه روی مسیر سنگ‌چین شماره‌ها")
    "g1-number-build-001" -> LessonSceneArtwork(R.drawable.stage_scene_five_frame, "سنجاب و قاب پنج‌خانه با دانه‌ها")
    "g1-shapes-data-001" -> LessonSceneArtwork(R.drawable.stage_scene_shapes_data, "جغد کنار صفحه‌ای از شکل‌های رنگی")
    "g1-combine-remove-001" -> LessonSceneArtwork(R.drawable.stage_scene_combine_remove, "روباه و پرنده‌های آبی در باغ")
    "g1-world3-group-sets-001",
    "g1-world3-build-ten-bundle-001",
    "g1-world3-ten-and-zero-ones-001",
    "g1-world3-page103-ten-and-some-001",
    "g1-world3-page103-magic-grid-001",
    "g1-world3-page104-border-pattern-001",
    "g1-world3-page104-mirror-symmetry-001",
    "g1-world3-page104-tree-height-001",
    "g1-world3-page105-ruler-connect-shapes-001" -> LessonSceneArtwork(
        R.drawable.world_symbol_city,
        "صحنهٔ مشترک شهر نشانه‌ها برای درس‌های بخش پانزدهم؛ ابزار و هدف هر تمرین در برگهٔ آموزشی جداگانه نمایش داده می‌شود",
    )
    "g1-world2-combine-001",
    "g1-world2-remove-001",
    "g1-world2-repeat-pattern-001",
    "g1-world2-symmetry-001",
    "g1-world2-number-symbols-1-2-001",
    "g1-world2-number-trace-1-2-001",
    "g1-world2-number-symbols-3-4-001",
    "g1-world2-data-grid-001",
    "g1-world2-length-compare-001",
    "g1-world2-measure-clips-001",
    "g1-world2-number-five-001",
    "g1-world2-zero-001",
    "g1-world2-number-six-seven-001",
    "g1-world2-compare-six-seven-001",
    "g1-world2-repeat-pattern-1-2-001",
    "g1-world2-symmetry-five-001",
    "g1-world2-measure-cubes-001",
    "g1-world2-symmetry-line-001" -> LessonSceneArtwork(
        R.drawable.world_number_camp,
        "صحنهٔ اردوگاه ماجراجویی دنیای دوم",
    )
    else -> LessonSceneArtwork(R.drawable.stage_scene_celebration, "قطب‌نمای شاد در باغچه")
}

/** Original, text-free scene art used to introduce the first experiences visually. */
@Composable
internal fun StageSceneIllustration(
    lessonId: String,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    val artwork = lessonSceneArtwork(lessonId)
    val alt = description ?: artwork.descriptionFa
    Image(
        painter = painterResource(artwork.resourceId),
        contentDescription = alt,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(24.dp)),
    )
}
