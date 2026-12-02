package com.mathadventure.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathadventure.app.core.learning.NumberTraceDraftCodec
import com.mathadventure.app.core.learning.NumberTracePoint
import com.mathadventure.app.core.learning.NumberTraceStroke
import com.mathadventure.app.core.learning.NumberTraceTemplates
import com.mathadventure.app.ui.theme.AdventurePalette

/**
 * Guided tracing surface for app-authored prototype paths.
 * The normalized coordinate system is canvas-local and is deliberately not mirrored in RTL.
 */
@Composable
internal fun NumberWritingBoard(
    number: Int,
    enabled: Boolean,
    initialDraft: String?,
    onDraftChanged: (String) -> Unit,
    onSubmit: (List<NumberTraceStroke>) -> Unit,
) {
    var strokes by remember(number, initialDraft) {
        mutableStateOf(NumberTraceDraftCodec.decode(initialDraft))
    }
    var activePoints by remember(number) { mutableStateOf(emptyList<NumberTracePoint>()) }
    val latestStrokes by rememberUpdatedState(strokes)
    val latestOnDraftChanged by rememberUpdatedState(onDraftChanged)
    val persianNumber = number.toTracePersianDigits()
    val canDraw = enabled && strokes.size < NumberTraceTemplates.MAX_STROKES
    val hasTrace = strokes.isNotEmpty()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            "رقم $persianNumber را روی مسیر دنبال کن",
            style = MaterialTheme.typography.titleMedium,
            color = AdventurePalette.tealDark,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            "از نقطهٔ سبز شروع کن و تا نقطهٔ نارنجی بکش؛ عجله‌ای نیست.",
            style = MaterialTheme.typography.bodySmall,
            color = AdventurePalette.muted,
            textAlign = TextAlign.Center,
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(AdventurePalette.surface)
                .border(1.dp, AdventurePalette.border, RoundedCornerShape(22.dp))
                .semantics {
                    contentDescription = "بوم نوشتن رقم $persianNumber"
                    stateDescription = buildString {
                        append(if (hasTrace) "${strokes.size.toTracePersianDigits()} بخش از مسیر ثبت شده است. " else "هنوز مسیری رسم نشده است. ")
                        append("برای ثبت مسیر، انگشت را از نقطهٔ شروع تا پایان بکش. این تمرین ردگیری هدایت‌شده است، نه سنجش دست‌خط آزاد.")
                        append(" این بوم در نسخهٔ فعلی به لمس پیوسته نیاز دارد؛ روش جایگزین، کارت فیزیکی رقم با همراهی آموزگار است.")
                    }
                }
                .pointerInput(number, canDraw) {
                    if (canDraw) {
                        awaitEachGesture {
                            val firstDown = awaitFirstDown(requireUnconsumed = false)
                            val initialPoint = firstDown.position.toNumberTracePoint(size)
                            if (initialPoint != null &&
                                latestStrokes.size < NumberTraceTemplates.MAX_STROKES
                            ) {
                                // detectDragGestures starts after touch slop; preserve the actual
                                // down point so the learner's first contact with the green marker
                                // is not silently discarded.
                                activePoints = listOf(initialPoint)
                                val dragStart = awaitTouchSlopOrCancellation(firstDown.id) { change, _ ->
                                    change.consume()
                                    appendNumberTracePoint(change.position, size) { point ->
                                        activePoints = appendBoundedTracePoint(activePoints, point)
                                    }
                                }
                                if (dragStart == null) {
                                    activePoints = emptyList()
                                } else {
                                    var endedNormally = false
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == firstDown.id }
                                            ?: break
                                        appendNumberTracePoint(change.position, size) { point ->
                                            activePoints = appendBoundedTracePoint(activePoints, point)
                                        }
                                        if (!change.pressed) {
                                            endedNormally = true
                                            break
                                        }
                                        change.consume()
                                    }
                                    val completedStroke = if (endedNormally) activePoints else emptyList()
                                    activePoints = emptyList()
                                    if (completedStroke.size >= 2 &&
                                        latestStrokes.size < NumberTraceTemplates.MAX_STROKES
                                    ) {
                                        val updated = latestStrokes + NumberTraceStroke(completedStroke)
                                        strokes = updated
                                        latestOnDraftChanged(NumberTraceDraftCodec.encode(updated))
                                    }
                                }
                            }
                        }
                    }
                },
        ) {
            val side = minOf(size.width, size.height)
            val left = (size.width - side) / 2f
            val top = (size.height - side) / 2f
            fun map(point: NumberTracePoint) =
                Offset(left + point.x * side, top + point.y * side)

            val guidePoints = NumberTraceTemplates.pointsFor(number)
            if (guidePoints.size >= 2) {
                val guidePath = Path().apply {
                    val first = map(guidePoints.first())
                    moveTo(first.x, first.y)
                    guidePoints.drop(1).forEach { point ->
                        val mapped = map(point)
                        lineTo(mapped.x, mapped.y)
                    }
                }
                drawPath(
                    path = guidePath,
                    color = AdventurePalette.muted.copy(alpha = 0.22f),
                    style = Stroke(width = 15.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                drawCircle(AdventurePalette.tealDark, radius = 8.dp.toPx(), center = map(guidePoints.first()))
                drawCircle(AdventurePalette.softOrange, radius = 8.dp.toPx(), center = map(guidePoints.last()))
            }

            (strokes.map { it.points } + listOf(activePoints))
                .filter { it.size >= 2 }
                .forEach { points ->
                    val path = Path().apply {
                        val first = map(points.first())
                        moveTo(first.x, first.y)
                        points.drop(1).forEach { point ->
                            val mapped = map(point)
                            lineTo(mapped.x, mapped.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = AdventurePalette.teal,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val updated = strokes.dropLast(1)
                    strokes = updated
                    activePoints = emptyList()
                    onDraftChanged(NumberTraceDraftCodec.encode(updated))
                },
                enabled = enabled && strokes.isNotEmpty(),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) { Text("بازگردانی") }
            OutlinedButton(
                onClick = {
                    strokes = emptyList()
                    activePoints = emptyList()
                    onDraftChanged("")
                },
                enabled = enabled && (strokes.isNotEmpty() || activePoints.isNotEmpty()),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) { Text("پاک‌کردن") }
        }
        Button(
            onClick = { onSubmit(strokes) },
            enabled = enabled && strokes.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) { Text("بررسی مسیر", fontSize = 16.sp) }
    }
}

private fun Offset.toNumberTracePoint(canvasSize: IntSize): NumberTracePoint? {
    val side = minOf(canvasSize.width.toFloat(), canvasSize.height.toFloat())
    if (side <= 0f) return null
    val left = (canvasSize.width - side) / 2f
    val top = (canvasSize.height - side) / 2f
    val x = (this.x - left) / side
    val y = (this.y - top) / side
    if (x !in 0f..1f || y !in 0f..1f) return null
    return NumberTracePoint(x, y)
}

private fun traceDistance(a: NumberTracePoint, b: NumberTracePoint): Float {
    val dx = a.x - b.x
    val dy = a.y - b.y
    return kotlin.math.sqrt(dx * dx + dy * dy)
}

private fun Int.toTracePersianDigits(): String = toString().map { digit ->
    if (digit in '0'..'9') ('۰'.code + (digit - '0')).toChar() else digit
}.joinToString("")


private fun appendNumberTracePoint(
    position: Offset,
    canvasSize: IntSize,
    append: (NumberTracePoint) -> Unit,
) {
    val point = position.toNumberTracePoint(canvasSize) ?: return
    append(point)
}

private fun appendBoundedTracePoint(
    points: List<NumberTracePoint>,
    point: NumberTracePoint,
): List<NumberTracePoint> {
    val previous = points.lastOrNull()
    return if ((previous == null || traceDistance(previous, point) >= 0.003f) &&
        points.size < NumberTraceTemplates.MAX_POINTS_PER_STROKE
    ) {
        points + point
    } else {
        points
    }
}
