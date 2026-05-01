package com.ashu.tetrisblockblast2.domain.model

import com.ashu.tetrisblockblast2.domain.enums.TetrominoType


/**
 * Classic 7-bag randomizer.
 *
 * Guarantees every piece appears exactly once per bag before reshuffling,
 * matching the official Tetris guideline behaviour.
 */
class TetrominoBag {

    private val remaining = ArrayDeque<TetrominoType>()

    init {
        refill()
    }

    /** Draw the next piece type from the bag. */
    fun next(): TetrominoType {
        if (remaining.isEmpty()) refill()
        return remaining.removeFirst()
    }

    /** Peek at the next piece without consuming it. */
    fun peek(): TetrominoType {
        if (remaining.isEmpty()) refill()
        return remaining.first()
    }

    private fun refill() {
        val shuffled = TetrominoType.entries.shuffled()
        remaining.addAll(shuffled)
    }
}