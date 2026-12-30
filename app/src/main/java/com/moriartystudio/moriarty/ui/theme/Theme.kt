package com.moriartystudio.moriarty.ui.theme

import androidx.compose.ui.text.ExperimentalTextApi
import com.moriartystudio.moriarty.R
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.Font
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Ink = Color(0xFF24232B)
val InkMuted = Color(0xFF6B6673)
val Ivory = Color(0xFFF7F1E6)
val Paper = Color(0xFFFFFFFF)
val IndigoDark = Color(0xFF3B2455)
val SoftFrost = Color(0xFFF1ECF6)
val Peach = Color(0xFFFF9272)
val SoftPeach = Color(0xFFFFE3DA)
val Amber = Color(0xFFC69A4B)
val SoftAmber = Color(0xFFF5E9CF)
val Line = Color(0xFFE6DECF)
val Mist = Color(0xFFF0E9DB)
val ErrorCoral = Color(0xFFE96952)

private val MoriartyColorScheme = lightColorScheme(
    primary = Indigo, onPrimary = Color.White,
    primaryContainer = Frost, onPrimaryContainer = IndigoDark,
    secondary = Amber, onSecondary = Ink,
    tertiary = Peach, background = Ivory, onBackground = Ink,
    surface = Paper, onSurface = Ink, surfaceVariant = Mist,
    onSurfaceVariant = InkMuted, outline = Line, error = ErrorCoral,
)

// Outfit carries the interface; Bitter is reserved for headlines and category names.
@OptIn(ExperimentalTextApi::class)
private fun variableFamily(resId: Int, vararg weights: FontWeight) = FontFamily(
    weights.map { w -> Font(resId, weight = w, variationSettings = FontVariation.Settings(FontVariation.weight(w.weight))) },
)

val OutfitFamily = variableFamily(R.font.outfit, FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)
val BitterFamily = variableFamily(R.font.bitter, FontWeight.SemiBold, FontWeight.Bold)

private val MoriartyTypography = Typography(
    displaySmall = TextStyle(fontFamily = BitterFamily, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 42.sp),
    headlineLarge = TextStyle(fontFamily = BitterFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = BitterFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp),
)

@Composable
fun MoriartyTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = MoriartyColorScheme,
        typography = MoriartyTypography,
        content = content,
    )
}
