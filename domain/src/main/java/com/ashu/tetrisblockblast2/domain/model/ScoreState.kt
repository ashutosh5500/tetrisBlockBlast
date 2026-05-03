package com.ashu.tetrisblockblast2.domain.model

/**
 * Scoring constants based on the original Nintendo Tetris point table.
 */
private val BASE_POINTS = mapOf(1 to 100, 2 to 300, 3 to 500, 4 to 800)

/**
 * Immutable snapshot of score, level, and lines-cleared counters.
 *
 * All progression logic lives here — no side effects, trivially testable.
 */
data class ScoreState(
    val score:     Int = 0,
    val level:     Int = 1,
    val lines:     Int = 0,
    val highScore: Int = 0
) {
    companion object {
        /** Lines required to advance one level. */
        const val LINES_PER_LEVEL = 10

        const val SOFT_DROP_PER_ROW = 1
        const val HARD_DROP_PER_ROW = 2
    }

    // ── Derived state ─────────────────────────────────────────────────────────

    /**
     * Gravity tick interval in ms at the current level.
     * Approximates the NES speed curve; clamped to 17 ms at level 29+.
     */
    fun tickIntervalMs(): Long = when {
        level >= 29 -> 17L
        level >= 19 -> 33L
        level >= 16 -> 50L
        level >= 13 -> 83L
        level >= 10 -> 100L
        else        -> maxOf(50L, 800L - (level - 1) * 83L)
    }

    // ── Builders ──────────────────────────────────────────────────────────────

    /**
     * Return a new [ScoreState] after clearing [cleared] lines.
     * Points = BASE_POINTS[cleared] × current level (level-scaled scoring).
     */
    fun withLinesCleared(cleared: Int): ScoreState {
        if (cleared == 0) return this
        val earned   = (BASE_POINTS[cleared] ?: 0) * level
        val newScore = score + earned
        val newLines = lines + cleared
        val newLevel = (newLines / LINES_PER_LEVEL) + 1
        return copy(
            score     = newScore,
            level     = newLevel,
            lines     = newLines,
            highScore = maxOf(highScore, newScore)
        )
    }

    /** Add drop bonus points (soft or hard). */
    fun withDropPoints(rows: Int, isHard: Boolean): ScoreState {
        val pts      = rows * if (isHard) HARD_DROP_PER_ROW else SOFT_DROP_PER_ROW
        val newScore = score + pts
        return copy(score = newScore, highScore = maxOf(highScore, newScore))
    }

    /** Seed the high score from persistence without changing game counters. */
    fun withHighScore(hs: Int) = copy(highScore = maxOf(highScore, hs))
}