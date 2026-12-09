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

// Hierarchy in shape: only dialogs/hero containers get large radii.
// Cards 16, rows/fields 8, segmented inners 4 — stadium is reserved for
// actual pills (chips/buttons come from their own defaults, not shapes).
val SeedlessShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLargeIncreased = RoundedCornerShape(28.dp),
    extraExtraLarge = RoundedCornerShape(32.dp),
)

private fun seedlessColorScheme(c: SeedlessColors): ColorScheme {
    val base = if (c.isDark) darkColorScheme() else lightColorScheme()
    // Every role is pinned to the seedless palette. Leaving any role to
    // lightColorScheme()/darkColorScheme() would leak the default Material
    // purple into real M3 components (chips, switches, dialogs, menus).
    return base.copy(
        primary = c.red,
        onPrimary = c.onRed,
        primaryContainer = c.redContainer,
        onPrimaryContainer = c.onRedContainer,
        primaryFixed = c.red,
        onPrimaryFixed = c.onRed,
        primaryFixedDim = c.redFixedDim,
        onPrimaryFixedVariant = c.onRed,
        inversePrimary = c.red,
        secondary = c.taupe,
        onSecondary = c.onTaupe,
        secondaryContainer = c.taupeContainer,
        onSecondaryContainer = c.onTaupeContainer,
        secondaryFixed = c.taupe,
        onSecondaryFixed = c.onTaupe,
        secondaryFixedDim = c.taupeFixedDim,
        onSecondaryFixedVariant = c.onTaupe,
        tertiary = c.green,
        onTertiary = c.onGreen,
        tertiaryContainer = c.greenContainer,
        onTertiaryContainer = c.onGreenContainer,
        tertiaryFixed = c.green,
        onTertiaryFixed = c.onGreen,
        tertiaryFixedDim = c.greenFixedDim,
        onTertiaryFixedVariant = c.onGreen,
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
        surfaceTint = c.surface3,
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
