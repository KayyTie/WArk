package com.winterarc101.app.ui.theme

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

object WinterArcColors {
    // Stitch Exact Color Tokens
    val Primary = Color(0xFF5BA4FF)
    val OnPrimary = Color(0xFF001C3A)
    val PrimaryContainer = Color(0xFF162C52)
    val OnPrimaryContainer = Color(0xFFD4E3FF)

    val Tertiary = Color(0xFFFB923C)
    val TertiaryContainer = Color(0xFF331D0B)
    val OnTertiaryContainer = Color(0xFFFFDDB0)

    val Error = Color(0xFFF87171)

    val BackgroundTop = Color(0xFF080F1E)
    val BackgroundMid = Color(0xFF070C18)
    val BackgroundBottom = Color(0xFF070C18)

    val Background = BackgroundTop
    val SurfaceLowest = Color(0xFF070D1B)
    val SurfaceContainerLow = Color(0xFF0F1930)
    val SurfaceContainer = Color(0xFF13203C)
    val SurfaceContainerHigh = Color(0xFF182748)

    val CardSurface = Color(0xFF13203C)
    val CardElevated = Color(0xFF182748)
    val Border = Color(0xD9243558)            // #243558 @ 85%
    val RingTrack = Color(0x2994ADD3)         // rgba(148,173,211,0.16)

    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)

    val AccentBlue = Primary
    val AccentCyan = Primary

    // Compatibility aliases
    val PureWhite = TextPrimary
    val PureBlack = Color(0xFF001C3A)
    val IceBlue = Primary
    val Emerald = Color(0xFF22C55E)
    val Amber = Tertiary
    val Danger = Error

    val AppBackgroundBrush = Brush.verticalGradient(
        colors = listOf(BackgroundTop, BackgroundMid)
    )

    val CardDefaultBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF17284E), Color(0xFF0D1730), Color(0xFF070D1C))
    )

    val CardCompleteBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF1E3668), Color(0xFF101E3E), Color(0xFF070E20))
    )

    val CardCoralBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF212648), Color(0xFF111832), Color(0xFF080E1E))
    )

    val CardGradientBrush = CardDefaultBrush

    val AccentGradientBrush = Brush.linearGradient(
        colors = listOf(Primary, Color(0xFF38BDF8))
    )
}

private val WinterArcColorScheme = darkColorScheme(
    primary = WinterArcColors.Primary,
    onPrimary = WinterArcColors.OnPrimary,
    primaryContainer = WinterArcColors.PrimaryContainer,
    onPrimaryContainer = WinterArcColors.OnPrimaryContainer,
    secondary = WinterArcColors.TextSecondary,
    onSecondary = WinterArcColors.OnPrimary,
    tertiary = WinterArcColors.Tertiary,
    onTertiary = Color(0xFF2B1200),
    background = WinterArcColors.Background,
    onBackground = WinterArcColors.TextPrimary,
    surface = WinterArcColors.SurfaceContainer,
    onSurface = WinterArcColors.TextPrimary,
    surfaceVariant = WinterArcColors.SurfaceContainerHigh,
    onSurfaceVariant = WinterArcColors.TextSecondary,
    outline = WinterArcColors.Border,
    error = WinterArcColors.Error
)

private val WinterArcTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.25).sp,
        fontFeatureSettings = "tnum",
        color = WinterArcColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = WinterArcColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = WinterArcColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        color = WinterArcColors.TextPrimary
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 0.8.sp,
        color = WinterArcColors.TextSecondary
    )
)

@Composable
fun WinterArcTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WinterArcColorScheme,
        typography = WinterArcTypography,
        content = content
    )
}
