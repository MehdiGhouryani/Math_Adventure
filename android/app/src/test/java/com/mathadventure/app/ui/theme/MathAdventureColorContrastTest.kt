package com.mathadventure.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertTrue
import org.junit.Test

class MathAdventureColorContrastTest {
    private fun luminance(color: Color): Double {
        val argb = color.toArgb()
        fun channel(shift: Int): Double {
            val value = ((argb shr shift) and 0xFF) / 255.0
            return if (value <= 0.04045) value / 12.92 else Math.pow((value + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }

    private fun contrast(foreground: Color, background: Color): Double {
        val values = listOf(luminance(foreground), luminance(background)).sortedDescending()
        return (values[0] + 0.05) / (values[1] + 0.05)
    }

    @Test
    fun primaryTextAndButtonsMeetAaContrastOnLightSurfaces() {
        val surfaces = listOf(
            AdventurePalette.cream,
            AdventurePalette.surface,
            Color(0xFFD8F1EE),
            AdventurePalette.softGreen,
            AdventurePalette.softBlue,
            AdventurePalette.softOrange,
            AdventurePalette.softLavender,
        )
        assertTrue("white text on primary", contrast(Color.White, AdventurePalette.teal) >= 4.5)
        surfaces.forEach { surface ->
            assertTrue("primary on $surface", contrast(AdventurePalette.teal, surface) >= 4.5)
        }
    }

    @Test
    fun mutedAndDarkAccentTextMeetAaContrastOnTheirIntendedSurfaces() {
        val surfaces = listOf(
            AdventurePalette.cream,
            AdventurePalette.surface,
            Color(0xFFD8F1EE),
            AdventurePalette.softGreen,
            AdventurePalette.softBlue,
            AdventurePalette.softOrange,
            AdventurePalette.softLavender,
        )
        surfaces.forEach { surface ->
            assertTrue("muted on $surface", contrast(AdventurePalette.muted, surface) >= 4.5)
        }
        assertTrue("dark teal on orange", contrast(AdventurePalette.tealDark, AdventurePalette.orange) >= 4.5)
    }
}
