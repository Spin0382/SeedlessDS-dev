package com.seedlessds.app.emu

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class SeedlessColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val surface3: Color,
    val line: Color,
    val text: Color,
    val text2: Color,
    val text3: Color,
    val red: Color,
    val onRed: Color,
    val green: Color,
    val onGreen: Color,
    val taupe: Color,
    val onTaupe: Color,
    val taupeContainer: Color,
    val onTaupeContainer: Color,
    val taupeFixedDim: Color,
    val redContainer: Color,
    val onRedContainer: Color,
    val redFixedDim: Color,
    val greenContainer: Color,
    val onGreenContainer: Color,
    val greenFixedDim: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val shadow: Color,
) {
    companion object {
        val emulationBg = Color(0xFF0B0A0D)
        val tvBg = Color(0xFF121116)
    }
}

val DarkSeedlessColors = SeedlessColors(
    isDark = true,
    bg = Color(0xFF171014),
    surface = Color(0xFF22181E),
    surface2 = Color(0xFF2E222B),
    surface3 = Color(0xFF3B2D37),
    line = Color(0x14FFFFFF),
    text = Color(0xFFFAF3F1),
    text2 = Color(0xFFCDBBC2),
    text3 = Color(0xFFA08A93),
    red = Color(0xFFFF8A70),
    onRed = Color(0xFF40130A),
    green = Color(0xFFA9D97C),
    onGreen = Color(0xFF1E3D05),
    taupe = Color(0xFFE7B8AA),
    onTaupe = Color(0xFF3D231B),
    taupeContainer = Color(0xFF5F4038),
    onTaupeContainer = Color(0xFFFFDCD2),
    taupeFixedDim = Color(0xFFC99B8E),
    redContainer = Color(0xFF8C2B1B),
    onRedContainer = Color(0xFFFFDAD2),
    redFixedDim = Color(0xFFFF6B57),
    greenContainer = Color(0xFF2C4A17),
    onGreenContainer = Color(0xFFCDEBA8),
    greenFixedDim = Color(0xFF7BC950),
    // Darker than F43F5E so white onError text reaches 4.5:1 (was 3.67:1).
    error = Color(0xFFE11D48),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF4A1420),
    onErrorContainer = Color(0xFFFF8FA3),
    shadow = Color(0x73000000),
)

val LightSeedlessColors = SeedlessColors(
    isDark = false,
    bg = Color(0xFFFFF7F2),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFFAEFE8),
    surface3 = Color(0xFFF4E1D6),
    line = Color(0x14000000),
    text = Color(0xFF201416),
    text2 = Color(0xFF5D4A50),
    text3 = Color(0xFF6E5A63),
    red = Color(0xFFC81E12),
    onRed = Color(0xFFFFFFFF),
    green = Color(0xFF43761F),
    onGreen = Color(0xFFFFFFFF),
    taupe = Color(0xFF8A5648),
    onTaupe = Color(0xFFFFFFFF),
    taupeContainer = Color(0xFFF7DFD4),
    onTaupeContainer = Color(0xFF4A2C22),
    taupeFixedDim = Color(0xFFA67C6E),
    redContainer = Color(0xFFFFDAD2),
    onRedContainer = Color(0xFF601000),
    redFixedDim = Color(0xFFC81E12),
    greenContainer = Color(0xFFCDEBA8),
    onGreenContainer = Color(0xFF1E3D05),
    greenFixedDim = Color(0xFF43761F),
    error = Color(0xFFC41E33),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9D8DE),
    onErrorContainer = Color(0xFF730E24),
    shadow = Color(0x24000000),
)

val LocalSeedlessColors = staticCompositionLocalOf { DarkSeedlessColors }
