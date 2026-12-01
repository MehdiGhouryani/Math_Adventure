package com.mathadventure.app.core.learning

import kotlin.math.roundToInt

/**
 * App-authored prototype guide paths for a small, bounded tracing exercise.
 * These paths are not claimed to be an approved school handwriting standard.
 * Educator review is required before this component is used as curriculum evidence.
 */
object NumberTraceTemplates {
    const val VERSION = "fa-grade1-v1"
    const val MAX_STROKES = 2
    const val MAX_POINTS_PER_STROKE = 96

    fun pointsFor(number: Int): List<NumberTracePoint> = when (number) {
        1 -> listOf(NumberTracePoint(0.50f, 0.18f), NumberTracePoint(0.50f, 0.82f))
        2 -> listOf(
            NumberTracePoint(0.30f, 0.27f),
            NumberTracePoint(0.36f, 0.19f),
            NumberTracePoint(0.47f, 0.15f),
            NumberTracePoint(0.59f, 0.17f),
            NumberTracePoint(0.69f, 0.24f),
            NumberTracePoint(0.72f, 0.34f),
            NumberTracePoint(0.67f, 0.44f),
            NumberTracePoint(0.57f, 0.55f),
            NumberTracePoint(0.45f, 0.66f),
            NumberTracePoint(0.34f, 0.76f),
            NumberTracePoint(0.70f, 0.76f),
        )
        else -> emptyList()
    }
}

/**
 * Bounded path-shape comparison for guided tracing only.
 * It checks direction, path length and geometric coverage; it is not OCR,
 * unconstrained handwriting recognition, motor-skill diagnosis, or mastery inference.
 */
object NumberTraceEvaluator {
    private const val ENDPOINT_TOLERANCE = 0.17f
    private const val JOIN_TOLERANCE = 0.16f
    private const val COVERAGE_TOLERANCE = 0.085f
    private const val MIN_LENGTH_RATIO = 0.42f
    private const val MAX_LENGTH_RATIO = 1.90f
    private const val MIN_COVERAGE = 0.76f

    fun evaluate(targetNumber: Int, strokes: List<NumberTraceStroke>): EvaluationResult {
        if (targetNumber !in 1..2) return EvaluationResult.INVALID
        if (strokes.isEmpty()) return EvaluationResult.INCOMPLETE
        if (strokes.size > NumberTraceTemplates.MAX_STROKES) return EvaluationResult.INVALID
        if (strokes.any { it.points.size > NumberTraceTemplates.MAX_POINTS_PER_STROKE }) return EvaluationResult.INVALID
        if (strokes.any { stroke ->
                stroke.points.any { point ->
                    !point.x.isFinite() || !point.y.isFinite() ||
                        point.x !in 0f..1f || point.y !in 0f..1f
                }
            }
        ) return EvaluationResult.INVALID
        if (strokes.any { it.points.size < 2 }) return EvaluationResult.INCOMPLETE

        val target = NumberTraceTemplates.pointsFor(targetNumber)
        if (target.size < 2) return EvaluationResult.INVALID
        if (strokes.zipWithNext().any { (left, right) ->
                distance(left.points.last(), right.points.first()) > JOIN_TOLERANCE
            }
        ) return EvaluationResult.INCORRECT

        val targetLength = polylineLength(target)
        val drawnLength = strokes.sumOf { polylineLength(it.points).toDouble() }.toFloat()
        if (drawnLength < targetLength * MIN_LENGTH_RATIO) return EvaluationResult.INCOMPLETE
        if (drawnLength > targetLength * MAX_LENGTH_RATIO) return EvaluationResult.INCORRECT

        if (distance(strokes.first().points.first(), target.first()) > ENDPOINT_TOLERANCE ||
            distance(strokes.last().points.last(), target.last()) > ENDPOINT_TOLERANCE
        ) return EvaluationResult.INCORRECT

        val samples = samplePolyline(target, 49)
        val covered = samples.count { sample ->
            strokes.any { stroke -> distanceToPolyline(sample, stroke.points) <= COVERAGE_TOLERANCE }
        }
        val coverage = covered.toFloat() / samples.size.coerceAtLeast(1)
        return if (coverage >= MIN_COVERAGE) EvaluationResult.CORRECT else EvaluationResult.INCORRECT
    }

    private fun polylineLength(points: List<NumberTracePoint>): Float =
        points.zipWithNext().sumOf { (a, b) -> distance(a, b).toDouble() }.toFloat()

    private fun distance(a: NumberTracePoint, b: NumberTracePoint): Float =
        kotlin.math.hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble()).toFloat()

    private fun distanceToPolyline(point: NumberTracePoint, line: List<NumberTracePoint>): Float {
        if (line.size < 2) return Float.POSITIVE_INFINITY
        return line.zipWithNext().minOf { (a, b) -> distanceToSegment(point, a, b) }
    }

    private fun distanceToSegment(point: NumberTracePoint, start: NumberTracePoint, end: NumberTracePoint): Float {
        val dx = end.x - start.x
        val dy = end.y - start.y
        val denominator = dx * dx + dy * dy
        if (denominator <= 0f) return distance(point, start)
        val t = (((point.x - start.x) * dx + (point.y - start.y) * dy) / denominator).coerceIn(0f, 1f)
        return distance(point, NumberTracePoint(start.x + t * dx, start.y + t * dy))
    }

    private fun samplePolyline(points: List<NumberTracePoint>, sampleCount: Int): List<NumberTracePoint> {
        if (points.size < 2 || sampleCount < 2) return points
        val lengths = points.zipWithNext().map { (a, b) -> distance(a, b) }
        val total = lengths.sum()
        if (total <= 0f) return listOf(points.first())
        return (0 until sampleCount).map { index ->
            val wanted = total * index / (sampleCount - 1)
            var travelled = 0f
            var selected = points.last()
            for (segmentIndex in lengths.indices) {
                val segmentLength = lengths[segmentIndex]
                if (wanted <= travelled + segmentLength || segmentIndex == lengths.lastIndex) {
                    val fraction = if (segmentLength <= 0f) 0f
                    else ((wanted - travelled) / segmentLength).coerceIn(0f, 1f)
                    val a = points[segmentIndex]
                    val b = points[segmentIndex + 1]
                    selected = NumberTracePoint(
                        a.x + (b.x - a.x) * fraction,
                        a.y + (b.y - a.y) * fraction,
                    )
                    break
                }
                travelled += segmentLength
            }
            selected
        }
    }
}

/** Small versioned text codec for Room's existing interaction-draft column. */
object NumberTraceDraftCodec {
    private const val PREFIX = "nt1|"

    fun encode(strokes: List<NumberTraceStroke>): String {
        if (strokes.isEmpty()) return ""
        require(strokes.size <= NumberTraceTemplates.MAX_STROKES)
        require(strokes.all { it.points.size in 2..NumberTraceTemplates.MAX_POINTS_PER_STROKE })
        require(strokes.flatMap { it.points }.all {
            it.x.isFinite() && it.y.isFinite() && it.x in 0f..1f && it.y in 0f..1f
        })
        return PREFIX + strokes.joinToString("/") { stroke ->
            stroke.points.joinToString(";") { point ->
                "${(point.x * 1000f).roundToInt()},${(point.y * 1000f).roundToInt()}"
            }
        }
    }

    fun decode(encoded: String?): List<NumberTraceStroke> {
        if (encoded.isNullOrBlank() || !encoded.startsWith(PREFIX)) return emptyList()
        return runCatching {
            val chunks = encoded.removePrefix(PREFIX).split("/")
            require(chunks.size in 1..NumberTraceTemplates.MAX_STROKES)
            chunks.map { chunk ->
                val points = chunk.split(";")
                require(points.size in 2..NumberTraceTemplates.MAX_POINTS_PER_STROKE)
                NumberTraceStroke(points.map { token ->
                    val pair = token.split(",")
                    require(pair.size == 2)
                    val x = pair[0].toInt() / 1000f
                    val y = pair[1].toInt() / 1000f
                    require(x in 0f..1f && y in 0f..1f)
                    NumberTracePoint(x, y)
                })
            }
        }.getOrDefault(emptyList())
    }
}
