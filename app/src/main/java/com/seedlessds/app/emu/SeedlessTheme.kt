package com.seedlessds.app.emu

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val seedless: SeedlessColors
    @Composable get() = LocalSeedlessColors.current

val SeedlessShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp),
)

private fun seedlessColorScheme(c: SeedlessColors): ColorScheme {
    val base = if (c.isDark) darkColorScheme() else lightColorScheme()
    // Every role is pinned to the seedless palette. Leaving any role to
    // lightColorScheme()/darkColorScheme() would leak the default Material
    // purple into real M3 components (chips, switches, dialogs, menus).
    val goldOn = if (c.isDark) SeedlessColors.gold else Color(0xFF7A5806)
    return base.copy(
        primary = c.red,
        onPrimary = Color.White,
        primaryContainer = c.red.copy(alpha = 0.16f),
        onPrimaryContainer = c.red,
        primaryFixed = c.red,
        onPrimaryFixed = Color.White,
        primaryFixedDim = c.red.copy(alpha = 0.85f),
        onPrimaryFixedVariant = Color.White,
        inversePrimary = c.red,
        secondary = c.green,
        onSecondary = Color.White,
        secondaryContainer = c.greenDim,
        onSecondaryContainer = c.green,
        secondaryFixed = c.green,
        onSecondaryFixed = Color.White,
        secondaryFixedDim = c.green.copy(alpha = 0.85f),
        onSecondaryFixedVariant = Color.White,
        tertiary = SeedlessColors.gold,
        onTertiary = Color(0xFF1B1A1F),
        tertiaryContainer = SeedlessColors.gold.copy(alpha = 0.18f),
        onTertiaryContainer = goldOn,
        tertiaryFixed = SeedlessColors.gold,
        onTertiaryFixed = Color(0xFF1B1A1F),
        tertiaryFixedDim = SeedlessColors.gold.copy(alpha = 0.85f),
        onTertiaryFixedVariant = Color(0xFF1B1A1F),
        background = c.bg,
        onBackground = c.text,
        surface = c.surface,
        onSurface = c.text,
        surfaceVariant = c.surface2,
        onSurfaceVariant = c.text2,
        surfaceContainerLowest = c.bg,
        surfaceContainerLow = c.surface,
        surfaceContainer = c.surface,
        surfaceContainerHigh = c.surface2,
        surfaceContainerHighest = c.surface3,
        surfaceDim = c.bg,
        surfaceBright = c.surface,
        surfaceTint = c.red,
        inverseSurface = c.text,
        inverseOnSurface = c.bg,
        outline = c.text3,
        outlineVariant = c.line,
        error = c.red,
        onError = Color.White,
        errorContainer = c.red.copy(alpha = 0.16f),
        onErrorContainer = c.red,
        scrim = c.shadow,
    )
}

@Composable
fun SeedlessTheme(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (isDarkTheme) DarkSeedlessColors else LightSeedlessColors

    CompositionLocalProvider(LocalSeedlessColors provides colors) {
        MaterialExpressiveTheme(
            colorScheme = seedlessColorScheme(colors),
            motionScheme = MotionScheme.expressive(),
            typography = SeedlessTypography,
            shapes = SeedlessShapes,
            content = content,
        )
    }
}
