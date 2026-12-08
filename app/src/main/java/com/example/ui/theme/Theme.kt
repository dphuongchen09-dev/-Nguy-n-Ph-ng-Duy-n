package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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

@Immutable
data class IeltsExtendedColors(
    val roseAccent: Color,
    val roseContainer: Color,
    val onRoseContainer: Color,
    val amberBadge: Color,
    val amberContainer: Color,
    val onAmberContainer: Color,
    val cyanTile: Color,
    val pinkTile: Color,
    val violetTile: Color,
    val cardBorder: Color,
    val chipSurface: Color
)

private val LightExtendedColors = IeltsExtendedColors(
    roseAccent = RoseAccentLight,
    roseContainer = RoseContainerLight,
    onRoseContainer = OnRoseContainerLight,
    amberBadge = AmberBadgeLight,
    amberContainer = AmberContainerLight,
    onAmberContainer = OnAmberContainerLight,
    cyanTile = CyanTileLight,
    pinkTile = PinkTileLight,
    violetTile = VioletTileLight,
    cardBorder = OutlineLight,
    chipSurface = SurfaceVariantLight
)

private val DarkExtendedColors = IeltsExtendedColors(
    roseAccent = RoseAccentDark,
    roseContainer = RoseContainerDark,
    onRoseContainer = OnRoseContainerDark,
    amberBadge = AmberBadgeDark,
    amberContainer = AmberContainerDark,
    onAmberContainer = OnAmberContainerDark,
    cyanTile = Color(0xFF1F7EA8),
    pinkTile = Color(0xFF9F367E),
    violetTile = Color(0xFF5244B8),
    cardBorder = OutlineDark,
    chipSurface = SurfaceVariantDark
)

val LocalIeltsColors = staticCompositionLocalOf { LightExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = IndigoPrimaryDark,
    onPrimary = OnIndigoDark,
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = OnIndigoContainerDark,
    secondary = CobaltSecondaryDark,
    onSecondary = OnCobaltDark,
    secondaryContainer = CobaltContainerDark,
    onSecondaryContainer = OnCobaltContainerDark,
    tertiary = MintTertiaryDark,
    onTertiary = OnMintDark,
    tertiaryContainer = MintContainerDark,
    onTertiaryContainer = OnMintContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = IndigoPrimaryLight,
    onPrimary = OnIndigoLight,
    primaryContainer = IndigoContainerLight,
    onPrimaryContainer = OnIndigoContainerLight,
    secondary = CobaltSecondaryLight,
    onSecondary = OnCobaltLight,
    secondaryContainer = CobaltContainerLight,
    onSecondaryContainer = OnCobaltContainerLight,
    tertiary = MintTertiaryLight,
    onTertiary = OnMintLight,
    tertiaryContainer = MintContainerLight,
    onTertiaryContainer = OnMintContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IeltsForecastTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalIeltsColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
