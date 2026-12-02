package com.mathadventure.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.mergeDescendants
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shows the absence of objects without displaying the numeral that the child is expected to choose.
 * The illustration is intentionally object-free and its meaning is announced once to screen readers.
 */
@Composable
internal fun EmptySetBoard() {
    val basketColor = MaterialTheme.colorScheme.primary
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "گروه خالی؛ هیچ شیء شمارشی در آن باقی نمانده است"
            },
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Canvas(Modifier.size(width = 124.dp, height = 82.dp)) {
                val stroke = 5.dp.toPx()
                val left = size.width * 0.14f
                val right = size.width * 0.86f
                val rimY = size.height * 0.24f
                val baseY = size.height * 0.78f
                val basket = Path().apply {
                    moveTo(left, rimY)
                    lineTo(left + size.width * 0.10f, baseY)
                    quadraticTo(size.width * 0.50f, size.height * 0.94f, right - size.width * 0.10f, baseY)
                    lineTo(right, rimY)
                }
                drawPath(
                    path = basket,
                    color = basketColor,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                drawLine(
                    color = basketColor,
                    start = Offset(left, rimY),
                    end = Offset(right, rimY),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
            Text(
                text = "گروه خالی",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "هیچ شیء شمارشی در این گروه نیست.",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
