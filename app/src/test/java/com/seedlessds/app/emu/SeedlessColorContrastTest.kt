package com.seedlessds.app.emu

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class SeedlessColorContrastTest {
    private fun contrast(a: Color, b: Color): Float {
        val la = a.luminance()
        val lb = b.luminance()
        val hi = maxOf(la, lb)
        val lo = minOf(la, lb)
        return (hi + 0.05f) / (lo + 0.05f)
    }

    private fun assertPair(name: String, fg: Color, bg: Color, min: Float = 4.5f) {
        val ratio = contrast(fg, bg)
        assertTrue("$name contrast $ratio < $min", ratio >= min)
    }

    @Test
    fun rolePairsPassInBothPalettes() {
        for (c in listOf(DarkSeedlessColors, LightSeedlessColors)) {
            val tag = if (c.isDark) "dark" else "light"
            assertPair("$tag onPrimary/primary", c.onRed, c.red)
            // Container pairs are checked through the scheme mapping below.
            assertPair("$tag onSurface/background", c.text, c.bg)
            assertPair("$tag onSurface/surface", c.text, c.surface)
            assertPair("$tag onSurfaceVariant/background", c.text2, c.bg)
            assertPair("$tag onSurfaceVariant/surface", c.text2, c.surface)
            assertPair("$tag onError/error", c.onError, c.error)
        }
    }

    @Test
    fun containerPairsPassInBothPalettes() {
        val schemes = listOf(
            "dark" to DarkSeedlessColors,
            "light" to LightSeedlessColors,
        )
        for ((tag, c) in schemes) {
            assertPair("$tag onRedContainer/redContainer", c.onRedContainer, c.redContainer)
            assertPair("$tag onTaupeContainer/taupeContainer", c.onTaupeContainer, c.taupeContainer)
            assertPair("$tag onGreenContainer/greenContainer", c.onGreenContainer, c.greenContainer)
            assertPair("$tag onErrorContainer/errorContainer", c.onErrorContainer, c.errorContainer)
            assertPair("$tag onTaupe/taupe", c.onTaupe, c.taupe)
            assertPair("$tag onGreen/green", c.onGreen, c.green)
        }
    }

    @Test
    fun darkErrorFillIsReadableWithWhiteText() {
        // Regression lock: F43F5E gave 3.67:1 with white onError text.
        assertPair("dark onError/error", DarkSeedlessColors.onError, DarkSeedlessColors.error)
    }

    @Test
    fun tertiaryAccentTextPassesOnBackground() {
        assertPair("dark tertiary/background", DarkSeedlessColors.green, DarkSeedlessColors.bg)
        assertPair("light tertiary/background", LightSeedlessColors.green, LightSeedlessColors.bg)
    }

    @Test
    fun secondaryAccentGraphicsPassOnSurface() {
        assertPair("dark taupe/surface", DarkSeedlessColors.taupe, DarkSeedlessColors.surface, 3.0f)
        assertPair("light taupe/surface", LightSeedlessColors.taupe, LightSeedlessColors.surface, 3.0f)
    }
}
