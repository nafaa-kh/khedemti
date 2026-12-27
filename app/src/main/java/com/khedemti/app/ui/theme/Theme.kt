package com.khedemti.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object KhedemtiColors {
    val Navy = Color(0xFF1B3A5C)
    val NavyLight = Color(0xFF2D5580)
    val NavyContainer = Color(0xFFDDE9F6)
    val Amber = Color(0xFFD97706)
    val AmberContainer = Color(0xFFFEF3C7)
    val Emerald = Color(0xFF059669)
    val EmeraldContainer = Color(0xFFD1FAE5)
    val Crimson = Color(0xFFDC2626)
    val CrimsonContainer = Color(0xFFFEE2E2)
    val Indigo = Color(0xFF4F46E5)
    val IndigoContainer = Color(0xFFE0E7FF)
    val SlateBg = Color(0xFFF4F6F9)
    val SurfaceCard = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF0F172A)
    val TextSecondary = Color(0xFF475569)
    val BorderLight = Color(0xFFE2E8F0)

    val TaskTagPalette = listOf(
        Color(0xFF1B3A5C), // Plumbing Navy
        Color(0xFFD97706), // Painting Amber
        Color(0xFF059669), // Renovation Emerald
        Color(0xFF7C3AED), // Decoration Purple
        Color(0xFF0284C7)  // Electrical Sky
    )
}

private val LightColorScheme = lightColorScheme(
    primary = KhedemtiColors.Navy,
    onPrimary = Color.White,
    primaryContainer = KhedemtiColors.NavyContainer,
    onPrimaryContainer = KhedemtiColors.Navy,
    secondary = KhedemtiColors.Amber,
    onSecondary = Color.White,
    secondaryContainer = KhedemtiColors.AmberContainer,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = KhedemtiColors.Emerald,
    onTertiary = Color.White,
    tertiaryContainer = KhedemtiColors.EmeraldContainer,
    onTertiaryContainer = Color(0xFF065F46),
    error = KhedemtiColors.Crimson,
    errorContainer = KhedemtiColors.CrimsonContainer,
    background = KhedemtiColors.SlateBg,
    onBackground = KhedemtiColors.TextPrimary,
    surface = KhedemtiColors.SurfaceCard,
    onSurface = KhedemtiColors.TextPrimary,
    surfaceVariant = Color(0xFFEDF2F7),
    onSurfaceVariant = KhedemtiColors.TextSecondary,
    outline = KhedemtiColors.BorderLight
)

private val AppTypography = Typography(
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 25.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 21.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp)
)

@Composable
fun KhedemtiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = AppTypography,
        content = content
    )
}
