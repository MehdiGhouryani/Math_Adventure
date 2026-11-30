package com.mathadventure.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape

private val AdventureCream = Color(0xFFFFF8EE)
private val AdventureSurface = Color(0xFFFFFEFB)
private val AdventureTeal = Color(0xFF168F8B)
private val AdventureTealDark = Color(0xFF145B57)
private val AdventureInk = Color(0xFF263B3A)
private val AdventureOrange = Color(0xFFF4A747)
private val AdventureSoftGreen = Color(0xFFE6F4E8)
private val AdventureSoftRed = Color(0xFFFFECE7)
private val AdventureSoftBlue = Color(0xFFEAF4FC)
private val AdventureSoftOrange = Color(0xFFFFF0D8)
private val AdventureSoftLavender = Color(0xFFF1EDFC)
private val AdventureBorder = Color(0xFFE9E2D6)
private val AdventureMuted = Color(0xFF687875)

private val AdventureColors = lightColorScheme(
    primary = AdventureTeal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8F1EE),
    onPrimaryContainer = AdventureTealDark,
    secondary = AdventureOrange,
    onSecondary = AdventureInk,
    secondaryContainer = AdventureSoftOrange,
    onSecondaryContainer = AdventureInk,
    tertiary = Color(0xFF6E79C8),
    onTertiary = Color.White,
    background = AdventureCream,
    onBackground = AdventureInk,
    surface = AdventureSurface,
    onSurface = AdventureInk,
    surfaceVariant = AdventureSoftGreen,
    onSurfaceVariant = AdventureTealDark,
    outline = AdventureBorder,
    outlineVariant = Color(0xFFF0EAE1),
    error = Color(0xFFB64B3C),
    onError = Color.White,
    errorContainer = AdventureSoftRed,
    onErrorContainer = Color(0xFF7E3028),
)

private val AdventureTypography = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 33.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 29.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 26.sp),
    titleSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 23.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 27.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 24.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 21.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 19.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 17.sp),
)

private val AdventureShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

object AdventurePalette {
    val cream = AdventureCream
    val surface = AdventureSurface
    val teal = AdventureTeal
    val tealDark = AdventureTealDark
    val ink = AdventureInk
    val muted = AdventureMuted
    val orange = AdventureOrange
    val softGreen = AdventureSoftGreen
    val softRed = AdventureSoftRed
    val softBlue = AdventureSoftBlue
    val softOrange = AdventureSoftOrange
    val softLavender = AdventureSoftLavender
    val border = AdventureBorder
    val worldGarden = Color(0xFF4FAD78)
    val worldCamp = Color(0xFF5C9FC5)
    val worldCity = Color(0xFF8A78C5)
    val worldTens = Color(0xFFD89A43)
    val worldProblem = Color(0xFF547FB6)
}

@Composable
fun MathAdventureTheme(content: @Composable () -> Unit) {
    MathAdventureMotionProvider {
        MaterialTheme(
            colorScheme = AdventureColors,
            typography = AdventureTypography,
            shapes = AdventureShapes,
            content = content,
        )
    }
}
