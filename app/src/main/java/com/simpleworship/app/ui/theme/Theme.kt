package com.simpleworship.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Obsidian Control Panel Palette (AntiSlopUI)
val BgPrimary = Color(0xFF070709)
val BgAmbientTop = Color(0xFF161326)
val HeaderStart = Color(0xFF1A1530)
val HeaderMid = Color(0xFF0E0C17)
val HeaderEnd = Color(0xFF070709)

val SurfaceCard = Color(0xFF111116)
val SurfaceElevated = Color(0xFF18181F)
val SurfaceGlass = Color(0xE614141B)
val BorderSubtle = Color(0xFF23232D)
val BorderActive = Color(0xFF4C3F8C)

// Intentional Brand Accent (Restrained Violet -> Indigo -> Cyan)
val AccentPurple = Color(0xFF6D5AE6)
val AccentPurpleGlow = Color(0xFF8B7CFA)
val AccentCyan = Color(0xFF38BDF8)

val LiveRed = Color(0xFFEF4444)
val ConnectedGreen = Color(0xFF22C55E)
val FreezeOrange = Color(0xFFF59E0B)

val TextPrimary = Color(0xFFF4F4F6)
val TextSecondary = Color(0xFF9CA3AF)
val TextMuted = Color(0xFF6B7280)

val AmbientBackgroundBrush = Brush.verticalGradient(
    colors = listOf(BgAmbientTop, BgPrimary, BgPrimary)
)

val AccentGradientBrush = Brush.horizontalGradient(
    colors = listOf(AccentPurple, AccentPurpleGlow, AccentCyan.copy(alpha = 0.85f))
)

private val DarkColors = darkColorScheme(
    primary = AccentPurple,
    onPrimary = Color.White,
    secondary = AccentCyan,
    onSecondary = Color.Black,
    background = BgPrimary,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = LiveRed,
    onError = Color.White
)

// Ganti FontFamily.Default dengan FontFamily(Font(R.font.inter_regular), ...) jika file font Inter sudah ada di res/font
val InterFontFamily: FontFamily = FontFamily.Default

private val AppTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
        color = TextPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        color = TextSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp,
        color = TextPrimary
    )
)

@Composable
fun SimpleWorshipTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = AppTypography,
        content = content
    )
}