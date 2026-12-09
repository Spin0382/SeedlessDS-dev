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
    return base.copy(
        primary = c.red,
        onPrimary = Color.White,
        primaryContainer = c.redContainer,
        onPrimaryContainer = c.onRedContainer,
        primaryFixed = c.red,
        onPrimaryFixed = Color.White,
        primaryFixedDim = c.redFixedDim,
        onPrimaryFixedVariant = Color.White,
        inversePrimary = c.red,
        secondary = c.green,
        onSecondary = Color.White,
        secondaryContainer = c.greenContainer,
        onSecondaryContainer = c.onGreenContainer,
        secondaryFixed = c.green,
        onSecondaryFixed = Color.White,
        secondaryFixedDim = c.greenFixedDim,
        onSecondaryFixedVariant = Color.White,
        tertiary = SeedlessColors.gold,
        onTertiary = Color(0xFF1B1A1F),
        tertiaryContainer = c.goldContainer,
        onTertiaryContainer = c.onGoldContainer,
        tertiaryFixed = SeedlessColors.gold,
        onTertiaryFixed = Color(0xFF1B1A1F),
        tertiaryFixedDim = c.goldFixedDim,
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
        error = c.error,
        onError = c.onError,
        errorContainer = c.errorContainer,
        onErrorContainer = c.onErrorContainer,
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
