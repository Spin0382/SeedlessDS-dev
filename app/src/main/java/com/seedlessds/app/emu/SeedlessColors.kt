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
    val redGlow: Color,
    val green: Color,
    val greenDim: Color,
    val redContainer: Color,
    val onRedContainer: Color,
    val redFixedDim: Color,
    val greenContainer: Color,
    val onGreenContainer: Color,
    val greenFixedDim: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val goldFixedDim: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val switchOff: Color,
    val shadow: Color,
) {
    companion object {
        val gold = Color(0xFFD4A017)
        val externalEdit = Color(0xFFFFC107)
        val emulationBg = Color(0xFF0B0A0D)
        val tvBg = Color(0xFF121116)
    }
}

val DarkSeedlessColors = SeedlessColors(
    isDark = true,
    bg = Color(0xFF141317),
    surface = Color(0xFF1E1D24),
    surface2 = Color(0xFF2A2833),
    surface3 = Color(0xFF343240),
    line = Color(0x14FFFFFF),
    text = Color(0xFFF6F5F3),
    text2 = Color(0xFFB3B1BD),
    text3 = Color(0xFF7A7885),
    red = Color(0xFFF44336),
    redGlow = Color(0x59F44336),
    green = Color(0xFF6FBF4A),
    greenDim = Color(0x2E6FBF4A),
    redContainer = Color(0xFF3A1712),
    onRedContainer = Color(0xFFFF8A75),
    redFixedDim = Color(0xFFD43A2E),
    greenContainer = Color(0xFF213D13),
    onGreenContainer = Color(0xFF6FBF4A),
    greenFixedDim = Color(0xFF48802B),
    goldContainer = Color(0xFF3A2E08),
    onGoldContainer = Color(0xFFD4A017),
    goldFixedDim = Color(0xFFBE8F16),
    error = Color(0xFFF43F5E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF3D1420),
    onErrorContainer = Color(0xFFFF8FA3),
    switchOff = Color(0x29FFFFFF),
    shadow = Color(0x73000000),
)

val LightSeedlessColors = SeedlessColors(
    isDark = false,
    bg = Color(0xFFF4F3F0),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFEEECE7),
    surface3 = Color(0xFFE3E1DB),
    line = Color(0x14000000),
    text = Color(0xFF1B1A1F),
    text2 = Color(0xFF5B5962),
    text3 = Color(0xFF8D8B94),
    red = Color(0xFFE8392C),
    redGlow = Color(0x47E8392C),
    green = Color(0xFF4F8A2F),
    greenDim = Color(0x214F8A2F),
    redContainer = Color(0xFFFADCD2),
    onRedContainer = Color(0xFF871F14),
    redFixedDim = Color(0xFFCE2F24),
    greenContainer = Color(0xFFDDEBC4),
    onGreenContainer = Color(0xFF2E5714),
    greenFixedDim = Color(0xFF3F7324),
    goldContainer = Color(0xFFF9E8B8),
    onGoldContainer = Color(0xFF7A5806),
    goldFixedDim = Color(0xFFBE8F16),
    error = Color(0xFFC41E33),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9D8DE),
    onErrorContainer = Color(0xFF730E24),
    switchOff = Color(0x29000000),
    shadow = Color(0x24000000),
)

val LocalSeedlessColors = staticCompositionLocalOf { DarkSeedlessColors }
