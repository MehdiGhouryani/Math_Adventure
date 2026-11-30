package com.mathadventure.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
        else -> error("Unsupported counting object asset: $assetId")
    }
}


/** Original, text-free scene art used to introduce the first experiences visually. */
@Composable
internal fun StageSceneIllustration(
    lessonId: String,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    val resource = when (lessonId) {
        "g1-counting-001" -> R.drawable.stage_scene_counting
        "g1-pattern-001" -> R.drawable.stage_scene_pattern
        "g1-compare-sets-001" -> R.drawable.stage_scene_compare
        "g1-number-neighbor-001" -> R.drawable.stage_scene_number_path
        "g1-number-build-001" -> R.drawable.stage_scene_five_frame
        "g1-shapes-data-001" -> R.drawable.stage_scene_shapes_data
        "g1-combine-remove-001" -> R.drawable.stage_scene_combine_remove
        else -> R.drawable.stage_scene_celebration
    }
    val alt = description ?: when (lessonId) {
        "g1-counting-001" -> "قطب‌نما در باغچه کنار مهره‌ها و برگ‌ها"
        "g1-pattern-001" -> "پرنده کنار ردیف تکرارشوندهٔ برگ و ستاره"
        "g1-compare-sets-001" -> "خرگوش و دو سبد سیب با تعداد متفاوت"
        "g1-number-neighbor-001" -> "قورباغه روی مسیر سنگ‌چین شماره‌ها"
        "g1-number-build-001" -> "سنجاب و قاب پنج‌خانه با دانه‌ها"
        "g1-shapes-data-001" -> "جغد کنار صفحه‌ای از شکل‌های رنگی"
        "g1-combine-remove-001" -> "روباه و پرنده‌های آبی در باغ"
        else -> "قطب‌نمای شاد در باغچه"
    }
    Image(
        painter = painterResource(resource),
        contentDescription = alt,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(24.dp)),
    )
}
