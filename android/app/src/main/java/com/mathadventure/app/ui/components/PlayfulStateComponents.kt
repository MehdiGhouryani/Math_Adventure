package com.mathadventure.app.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mathadventure.app.ui.theme.AdventurePalette

/**
 * A calm, child-friendly loading treatment shared by screens that wait for local data.
 * Mascot motion automatically respects the system Reduce Motion setting.
 */
@Composable
internal fun PlayfulLoadingState(
    titleFa: String = "داریم مسیر را آماده می‌کنیم…",
    messageFa: String? = null,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(if (compact) 4.dp else 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 10.dp),
    ) {
        AnimatedMascotView(
            mood = MascotMood.IDLE,
            descriptionFa = "راهنمای قطب‌نما منتظر است",
            modifier = Modifier.size(if (compact) 58.dp else 112.dp),
        )
        Text(
            text = titleFa,
            style = if (compact) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleLarge,
            color = AdventurePalette.tealDark,
            textAlign = TextAlign.Center,
        )
        messageFa?.takeIf(String::isNotBlank)?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = AdventurePalette.muted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Empty state for valid screens that currently have no child-selectable content. */
@Composable
internal fun PlayfulEmptyState(
    titleFa: String,
    messageFa: String,
    modifier: Modifier = Modifier,
    actionLabelFa: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = AdventurePalette.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, AdventurePalette.border),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            AnimatedMascotView(
                mood = MascotMood.POINT,
                descriptionFa = "راهنمای قطب‌نما",
                modifier = Modifier.size(76.dp),
            )
            Text(
                text = titleFa,
                style = MaterialTheme.typography.titleMedium,
                color = AdventurePalette.tealDark,
                textAlign = TextAlign.Center,
            )
            Text(
                text = messageFa,
                style = MaterialTheme.typography.bodySmall,
                color = AdventurePalette.muted,
                textAlign = TextAlign.Center,
            )
            if (!actionLabelFa.isNullOrBlank() && onAction != null) {
                Tactile3DButton(
                    labelFa = actionLabelFa,
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                    minHeight = 50.dp,
                )
            }
        }
    }
}

/** Recoverable error state; a retry action is shown only when the caller can really retry. */
@Composable
internal fun PlayfulErrorState(
    titleFa: String = "به یک مشکل کوچک برخوردیم!",
    messageFa: String,
    onRetry: (() -> Unit)?,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(if (compact) 4.dp else 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp),
    ) {
        AnimatedMascotView(
            mood = MascotMood.HINT,
            descriptionFa = "راهنمای قطب‌نما برای تلاش دوباره آماده است",
            modifier = Modifier.size(if (compact) 58.dp else 104.dp),
        )
        Text(
            text = titleFa,
            style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleLarge,
            color = AdventurePalette.tealDark,
            textAlign = TextAlign.Center,
        )
        Text(
            text = messageFa,
            style = MaterialTheme.typography.bodySmall,
            color = AdventurePalette.ink,
            textAlign = TextAlign.Center,
        )
        if (onRetry != null) {
            Tactile3DButton(
                labelFa = "دوباره تلاش کنیم",
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth(),
                minHeight = if (compact) 48.dp else 56.dp,
            )
        }
    }
}
