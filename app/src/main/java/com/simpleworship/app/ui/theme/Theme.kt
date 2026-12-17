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

// ============================================================================
// SimpleWorship Olive Lime Stage — Official Design Tokens (design.md)
// ============================================================================

// Primary & Secondary Accents
val OliveLimePrimary = Color(0xFFB9E816)         // primary (#B9E816)
val OliveLimePrimaryContainer = Color(0xFF9FCC0F)
val OliveLimeOnPrimary = Color(0xFF141D0B)       // on-primary (#141D0B)
val OliveWhiteSecondary = Color(0xFFFFFFFF)      // secondary (#FFFFFF)
val OliveSageCard = Color(0xFFB5BEB0)            // sage-card (#B5BEB0)

// Olive Forest Surfaces & Containers
val OliveBgDark = Color(0xFF141D0B)              // background / surface (#141D0B)
val OliveSurfaceDim = Color(0xFF0F1608)          // surface-dim
val OliveSurfaceLowest = Color(0xFF1A2410)       // surface-container-lowest
val OliveSurfaceLow = Color(0xFF1E2814)          // surface-container-low
val OliveSurfaceContainer = Color(0xFF222B18)    // surface-container (#222B18)
val OliveSurfaceHigh = Color(0xFF2B351F)         // surface-container-high (#2B351F)
val OliveSurfaceHighest = Color(0xFF364228)      // surface-container-highest (#364228)

// Borders & Text
val OliveOutline = Color(0xFF7D8875)             // outline (#7D8875)
val OliveOutlineVariant = Color(0xFF364228)      // outline-variant (#364228)
val OliveTextPrimary = Color(0xFFFFFFFF)         // on-surface (#FFFFFF)
val OliveTextSecondary = Color(0xFFA8B39F)       // on-surface-variant (#A8B39F)
val OliveTextMuted = Color(0xFF7D8875)           // muted / outline

// Semantic Status Colors
val LiveRed = Color(0xFFFF6B6B)                  // error (#FF6B6B)
val LiveRedBadge = Color(0xFFEF4444)
val ConnectedGreen = Color(0xFFB9E816)           // success (#B9E816)
val FreezeOrange = Color(0xFFF59E0B)

// Backward-Compatible Token Aliases (Agar screen lain tetap kompilasi selama migrasi)
val BgPrimary = OliveBgDark
val BgAmbientTop = OliveSurfaceLowest
val HeaderStart = OliveSurfaceContainer
val HeaderMid = OliveSurfaceLow
val HeaderEnd = OliveBgDark

val SurfaceCard = OliveSurfaceContainer
val SurfaceElevated = OliveSurfaceHigh
val SurfaceGlass = Color(0xF2222B18)
val BorderSubtle = OliveOutlineVariant
val BorderActive = OliveLimePrimary

val AccentPurple = OliveLimePrimary
val AccentPurpleGlow = OliveLimePrimary
val AccentCyan = OliveWhiteSecondary

val TextPrimary = OliveTextPrimary
val TextSecondary = OliveTextSecondary
val TextMuted = OliveTextMuted

val AmbientBackgroundBrush = Brush.verticalGradient(
    colors = listOf(OliveSurfaceLowest, OliveBgDark, OliveBgDark)
)

val AccentGradientBrush = Brush.horizontalGradient(
    colors = listOf(OliveLimePrimary, OliveLimePrimaryContainer)
)

private val DarkColors = darkColorScheme(
    primary = OliveLimePrimary,
    onPrimary = OliveLimeOnPrimary,
    primaryContainer = OliveLimePrimaryContainer,
    onPrimaryContainer = OliveLimeOnPrimary,
    secondary = OliveWhiteSecondary,
    onSecondary = OliveLimeOnPrimary,
    secondaryContainer = OliveSurfaceHigh,
    onSecondaryContainer = Color(0xFFE8EFE2),
    tertiary = Color(0xFFD6DDD2),
    onTertiary = OliveLimeOnPrimary,
    tertiaryContainer = OliveSurfaceHighest,
    onTertiaryContainer = Color(0xFFE8EFE2),
    background = OliveBgDark,
    onBackground = OliveTextPrimary,
    surface = OliveBgDark,
    onSurface = OliveTextPrimary,
    surfaceVariant = OliveSurfaceHigh,
    onSurfaceVariant = OliveTextSecondary,
    outline = OliveOutline,
    outlineVariant = OliveOutlineVariant,
    error = LiveRed,
    onError = Color(0xFF2B0909),
    errorContainer = Color(0xFF4A1C1C),
    onErrorContainer = Color(0xFFFFD6D6)
)

// Ganti dengan FontFamily(Font(R.font.plus_jakarta_sans), ...) jika file font sudah ditambahkan ke res/font
val PlusJakartaFontFamily: FontFamily = FontFamily.Default
val DmSansFontFamily: FontFamily = FontFamily.Default
val JetBrainsMonoFontFamily: FontFamily = FontFamily.Monospace

private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 34.sp,
        letterSpacing = (-0.25).sp,
        color = OliveTextPrimary
    ),
    headlineLarge = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 30.sp,
        letterSpacing = (-0.2).sp,
        color = OliveTextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 26.sp,
        color = OliveTextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 24.sp,
        color = OliveTextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 22.sp,
        color = OliveTextPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = DmSansFontFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 24.sp,
        color = OliveTextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = DmSansFontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp,
        color = OliveTextSecondary
    ),
    bodySmall = TextStyle(
        fontFamily = DmSansFontFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
        color = OliveTextSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = DmSansFontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
        color = OliveTextPrimary
    ),
    labelMedium = TextStyle(
        fontFamily = DmSansFontFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        color = OliveTextPrimary
    ),
    labelSmall = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp,
        color = OliveTextSecondary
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