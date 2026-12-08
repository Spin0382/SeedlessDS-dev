package com.seedlessds.app.emu

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.seedlessds.app.R

@OptIn(ExperimentalTextApi::class)
private fun variableFont(resId: Int, weight: FontWeight) = Font(
    resId = resId,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

val SpaceGrotesk = FontFamily(
    variableFont(R.font.space_grotesk, FontWeight.Normal),
    variableFont(R.font.space_grotesk, FontWeight.Medium),
    variableFont(R.font.space_grotesk, FontWeight.SemiBold),
    variableFont(R.font.space_grotesk, FontWeight.Bold),
)

val Manrope = FontFamily(
    variableFont(R.font.manrope, FontWeight.Normal),
    variableFont(R.font.manrope, FontWeight.Medium),
    variableFont(R.font.manrope, FontWeight.SemiBold),
    variableFont(R.font.manrope, FontWeight.Bold),
    variableFont(R.font.manrope, FontWeight.ExtraBold),
)

val SeedlessMono = FontFamily.Monospace

val SeedlessTypography = Typography(
    displayLarge = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 40.sp),
    displayMedium = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp),
    displaySmall = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp),
    headlineLarge = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 27.sp),
    headlineMedium = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
    headlineSmall = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 21.sp),
    titleLarge = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 21.sp),
    titleMedium = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 19.sp),
    titleSmall = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 17.sp),
    bodyLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodyMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
    bodySmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Normal, fontSize = 11.5.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 16.sp),
).let { base ->
    // Expressive emphasized roles read the same faces one step heavier.
    base.copy(
        displayLargeEmphasized = base.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
        displayMediumEmphasized = base.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
        displaySmallEmphasized = base.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
        headlineLargeEmphasized = base.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
        headlineMediumEmphasized = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
        headlineSmallEmphasized = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLargeEmphasized = base.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMediumEmphasized = base.titleMedium.copy(fontWeight = FontWeight.Bold),
        titleSmallEmphasized = base.titleSmall.copy(fontWeight = FontWeight.Bold),
        bodyLargeEmphasized = base.bodyLarge.copy(fontWeight = FontWeight.Medium),
        bodyMediumEmphasized = base.bodyMedium.copy(fontWeight = FontWeight.Medium),
        bodySmallEmphasized = base.bodySmall.copy(fontWeight = FontWeight.Medium),
        labelLargeEmphasized = base.labelLarge.copy(fontWeight = FontWeight.Bold),
        labelMediumEmphasized = base.labelMedium.copy(fontWeight = FontWeight.Bold),
        labelSmallEmphasized = base.labelSmall.copy(fontWeight = FontWeight.Bold),
    )
}
