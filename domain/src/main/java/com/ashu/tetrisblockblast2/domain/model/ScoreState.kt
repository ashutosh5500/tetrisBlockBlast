package com.ashu.tetrisblockblast2.domain.model

import com.ashu.tetrisblockblast2.domain.utils.ScoreTable

/**
 * Immutable score + level state.
 *
 * @param score      Current accumulated score
 * @param level      Current level (1-based)
 * @param lines      Total lines cleared so far
 * @param highScore  All-time high score (persisted externally)
 */
data class ScoreState(
    val score: Int = 0,
    val level: Int = 1,
    val lines: Int = 0,
    val highScore: Int = 0
) {
    companion object {
        /** Lines needed to advance one level. */
        const val LINES_PER_LEVEL = 10
    }
 
    /** Advance level if enough lines have been cleared. */
    fun withLinesCleared(cleared: Int): ScoreState {
        val newLines = lines + cleared
        val newLevel = (newLines / LINES_PER_LEVEL) + 1
        val earned = ScoreTable.calculate(cleared, level)
        return copy(
            score = score + earned,
            level = newLevel,
            lines = newLines,
            highScore = maxOf(highScore, score + earned)
        )
    }
 
    fun withDropPoints(rows: Int, isHard: Boolean): ScoreState {
        val pts = rows * if (isHard) ScoreTable.HARD_DROP_PER_ROW else ScoreTable.SOFT_DROP_PER_ROW
        val newScore = score + pts
        return copy(score = newScore, highScore = maxOf(highScore, newScore))
    }
 
    /**
     * Interval (ms) between automatic downward ticks at this level.
     * Formula approximates the classic NES speed curve.
     */
    fun tickIntervalMs(): Long = when {
        level >= 29 -> 17L
        level >= 19 -> 33L
        level >= 16 -> 50L
        level >= 13 -> 83L
        level >= 10 -> 100L
        else -> maxOf(50L, 800L - ((level - 1) * 83L))
    }
}
 