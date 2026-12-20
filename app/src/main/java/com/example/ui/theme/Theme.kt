package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = BangladeshGreen,
    onPrimary = PureWhite,
    primaryContainer = EmeraldSoftContainer,
    onPrimaryContainer = BottleGreenDeep,
    secondary = BottleGreen,
    onSecondary = PureWhite,
    secondaryContainer = EmeraldTintSurface,
    onSecondaryContainer = BottleGreenDeep,
    tertiary = BangladeshCrimson,
    onTertiary = PureWhite,
    tertiaryContainer = CrimsonSoftContainer,
    onTertiaryContainer = CrimsonDeep,
    background = AlabasterMint,
    onBackground = InkDeepGreen,
    surface = PureWhite,
    onSurface = InkDeepGreen,
    surfaceVariant = EmeraldTintSurface,
    onSurfaceVariant = InkMutedGreen,
    outline = SoftBorder,
    outlineVariant = Color(0xFFE4EFE9),
    error = CrimsonDeep,
    onError = PureWhite,
    errorContainer = CrimsonSoftContainer,
    onErrorContainer = CrimsonDeep
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldMint,
    onPrimary = BottleGreenDeep,
    primaryContainer = BottleGreen,
    onPrimaryContainer = EmeraldSoftContainer,
    secondary = EmeraldVibrant,
    onSecondary = BottleGreenDeep,
    secondaryContainer = DarkForestCard,
    onSecondaryContainer = EmeraldSoftContainer,
    tertiary = BangladeshCrimson,
    onTertiary = PureWhite,
    tertiaryContainer = Color(0xFF4D141C),
    onTertiaryContainer = Color(0xFFFFD6DC),
    background = DarkForestBg,
    onBackground = DarkOnSurface,
    surface = DarkForestSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkForestCard,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkBorder,
    outlineVariant = Color(0xFF163329),
    error = Color(0xFFFF6B7A),
    onError = Color(0xFF4D0A12),
    errorContainer = Color(0xFF5A151E),
    onErrorContainer = Color(0xFFFFD6DC)
)

@Immutable
data class BanglaIdExtraColors(
    val deepEmerald: Color = BottleGreen,
    val deepEmeraldDark: Color = BottleGreenDeep,
    val vibrantEmerald: Color = EmeraldVibrant,
    val crimsonAccent: Color = BangladeshCrimson,
    val crimsonSoft: Color = CrimsonSoftContainer,
    val goldAccent: Color = SovereignGold,
    val goldSoft: Color = SovereignGoldLight,
    val amberWarning: Color = AmberWarning,
    val amberSoft: Color = AmberSoft,
    val glassSurface: Color = Color.White.copy(alpha = 0.14f),
    val glassBorder: Color = Color.White.copy(alpha = 0.24f),
    val cardBorder: Color = SoftBorder,
    val subtleText: Color = InkSubtle
)

val LocalBanglaIdColors = staticCompositionLocalOf { BanglaIdExtraColors() }

val BanglaIdShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun BanglaIdTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) {
        BanglaIdExtraColors(
            cardBorder = DarkBorder,
            subtleText = DarkOnSurfaceMuted,
            crimsonSoft = Color(0xFF4D141C),
            amberSoft = Color(0xFF3E2B0C)
        )
    } else {
        BanglaIdExtraColors()
    }

    CompositionLocalProvider(LocalBanglaIdColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BanglaIdTypography,
            shapes = BanglaIdShapes,
            content = content
        )
    }
}
