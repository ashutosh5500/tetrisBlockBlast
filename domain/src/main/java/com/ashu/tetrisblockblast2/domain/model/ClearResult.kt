package com.ashu.tetrisblockblast2.domain.model

/** Result of a line-clear operation. */
data class ClearResult(
    val board: Board, val linesCleared: Int, val clearedRowIndices: List<Int>
)