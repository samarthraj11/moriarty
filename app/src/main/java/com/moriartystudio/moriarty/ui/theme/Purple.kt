package com.moriartystudio.moriarty.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// "Classic Detective" palette: plum, parchment and brass. The Indigo names are kept so call sites don't churn.
val Indigo = Color(0xFF50336F)
val IndigoLight = Color(0xFF6E4E93)
val Lavender = Color(0xFFB4A7D6)
val Frost = Color(0xFFECE6F4)
val Night = Color(0xFF24232B)

val GoldLight = Color(0xFFE6CC92)
val Gold = Color(0xFFC69A4B)
val GoldDark = Color(0xFF8F6A28)

val IndigoGradient = Brush.linearGradient(listOf(Indigo, IndigoLight))

// One colour per puzzle category, used for tiles, progress and accents everywhere.
val CategoryPattern = Color(0xFFC69A4B)
val CategorySpatial = Color(0xFF50336F)
val CategoryDeduction = Color(0xFFFF7A5C)
val CategoryLogic = Color(0xFF1BB3A0)

fun categoryColor(category: com.moriartystudio.moriarty.core.model.PuzzleCategory): Color = when (category) {
    com.moriartystudio.moriarty.core.model.PuzzleCategory.Pattern -> CategoryPattern
    com.moriartystudio.moriarty.core.model.PuzzleCategory.Spatial -> CategorySpatial
    com.moriartystudio.moriarty.core.model.PuzzleCategory.Deduction -> CategoryDeduction
    com.moriartystudio.moriarty.core.model.PuzzleCategory.Logic -> CategoryLogic
}

// Confirming / moving-on actions after a success.
val SuccessGreen = Color(0xFF2EAD62)
val SuccessGreenEdge = Color(0xFF22894B)
val ErrorCoralEdge = Color(0xFFC0503B)
val MistEdge = Color(0xFFD6C9AC)
