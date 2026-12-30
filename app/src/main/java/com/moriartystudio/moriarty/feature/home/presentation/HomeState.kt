package com.moriartystudio.moriarty.feature.home.presentation

import com.moriartystudio.moriarty.core.model.Level
import com.moriartystudio.moriarty.core.model.Puzzle
import com.moriartystudio.moriarty.core.model.PuzzleCategory

data class HomeState(
    /** The signed-in player's first name, or null for a guest. */
    val firstName: String? = null,
    val streak: Int = 0,
    val currentLevel: Level? = null,
    val currentPuzzle: Puzzle? = null,
    val nearbyLevels: List<Level> = emptyList(),
    val solvedCount: Int = 0,
    val totalLevels: Int = 10,
    val points: Int = 0,
    val categoryProgress: List<CategoryProgress> = emptyList(),
)

data class CategoryProgress(val category: PuzzleCategory, val solved: Int, val total: Int) {
    val fraction: Float get() = if (total == 0) 0f else solved / total.toFloat()
}
