package com.ashu.tetrisblockblast2.domain.utils

object ScoreTable {
    // Points per line-clear event at level 1 (multiply by level for scaling)
    private val BASE_POINTS = mapOf(1 to 100, 2 to 300, 3 to 500, 4 to 800)
 
    /** Calculate points for [linesCleared] lines at [level]. */
    fun calculate(linesCleared: Int, level: Int): Int =
        (BASE_POINTS[linesCleared] ?: 0) * level
 
    /** Soft-drop: 1 point per row. */
    const val SOFT_DROP_PER_ROW = 1
 
    /** Hard-drop: 2 points per row skipped. */
    const val HARD_DROP_PER_ROW = 2
}