package com.ashu.tetrisblockblast2.domain.model

import com.ashu.tetrisblockblast2.domain.enums.TetrominoType

data class Tetromino(
    val type: TetrominoType, val cells: List<Cell>, val rotation: Int = 0
) {
    companion object {
        // Rotation tables: each entry is a list of 4 rotation states,
        // each state is a list of (row, col) offsets relative to a pivot.
        private val SHAPES: Map<TetrominoType, List<List<Cell>>> = mapOf(
            TetrominoType.I to listOf(
                listOf(Cell(1, 0), Cell(1, 1), Cell(1, 2), Cell(1, 3)),
                listOf(Cell(0, 2), Cell(1, 2), Cell(2, 2), Cell(3, 2)),
                listOf(Cell(2, 0), Cell(2, 1), Cell(2, 2), Cell(2, 3)),
                listOf(Cell(0, 1), Cell(1, 1), Cell(2, 1), Cell(3, 1))
            ), TetrominoType.O to listOf(
                listOf(Cell(0, 0), Cell(0, 1), Cell(1, 0), Cell(1, 1)),
                listOf(Cell(0, 0), Cell(0, 1), Cell(1, 0), Cell(1, 1)),
                listOf(Cell(0, 0), Cell(0, 1), Cell(1, 0), Cell(1, 1)),
                listOf(Cell(0, 0), Cell(0, 1), Cell(1, 0), Cell(1, 1))
            ), TetrominoType.T to listOf(
                listOf(Cell(0, 1), Cell(1, 0), Cell(1, 1), Cell(1, 2)),
                listOf(Cell(0, 1), Cell(1, 1), Cell(1, 2), Cell(2, 1)),
                listOf(Cell(1, 0), Cell(1, 1), Cell(1, 2), Cell(2, 1)),
                listOf(Cell(0, 1), Cell(1, 0), Cell(1, 1), Cell(2, 1))
            ), TetrominoType.S to listOf(
                listOf(Cell(0, 1), Cell(0, 2), Cell(1, 0), Cell(1, 1)),
                listOf(Cell(0, 1), Cell(1, 1), Cell(1, 2), Cell(2, 2)),
                listOf(Cell(1, 1), Cell(1, 2), Cell(2, 0), Cell(2, 1)),
                listOf(Cell(0, 0), Cell(1, 0), Cell(1, 1), Cell(2, 1))
            ), TetrominoType.Z to listOf(
                listOf(Cell(0, 0), Cell(0, 1), Cell(1, 1), Cell(1, 2)),
                listOf(Cell(0, 2), Cell(1, 1), Cell(1, 2), Cell(2, 1)),
                listOf(Cell(1, 0), Cell(1, 1), Cell(2, 1), Cell(2, 2)),
                listOf(Cell(0, 1), Cell(1, 0), Cell(1, 1), Cell(2, 0))
            ), TetrominoType.J to listOf(
                listOf(Cell(0, 0), Cell(1, 0), Cell(1, 1), Cell(1, 2)),
                listOf(Cell(0, 1), Cell(0, 2), Cell(1, 1), Cell(2, 1)),
                listOf(Cell(1, 0), Cell(1, 1), Cell(1, 2), Cell(2, 2)),
                listOf(Cell(0, 1), Cell(1, 1), Cell(2, 0), Cell(2, 1))
            ), TetrominoType.L to listOf(
                listOf(Cell(0, 2), Cell(1, 0), Cell(1, 1), Cell(1, 2)),
                listOf(Cell(0, 1), Cell(1, 1), Cell(2, 1), Cell(2, 2)),
                listOf(Cell(1, 0), Cell(1, 1), Cell(1, 2), Cell(2, 0)),
                listOf(Cell(0, 0), Cell(0, 1), Cell(1, 1), Cell(2, 1))
            )
        )

        /**
         * Spawn a new piece centred at the top of the board.
         */
        fun spawn(type: TetrominoType, boardCols: Int = 10): Tetromino {
            val shape = SHAPES[type]!![0]
            val colOffset = (boardCols / 2) - 2
            val cells = shape.map { Cell(it.row, it.col + colOffset) }
            return Tetromino(type, cells, rotation = 0)
        }

        /**
         * Get the raw offset cells for [type] at [rotation] state,
         * then translate by [rowOffset], [colOffset].
         */
        fun getCells(
            type: TetrominoType, rotation: Int, rowOffset: Int, colOffset: Int
        ): List<Cell> {
            return SHAPES[type]!![rotation].map { Cell(it.row + rowOffset, it.col + colOffset) }
        }
    }

    /**
     * Returns a new Tetromino rotated clockwise, anchored to the top-left
     * bounding box of the current piece.
     */
    fun rotated(clockwise: Boolean = true): Tetromino {
        val newRotation = if (clockwise) {
            (rotation + 1) % 4
        } else {
            (rotation + 3) % 4
        }
        // Anchor = top-left of current bounding box
        val minRow = cells.minOf { it.row }
        val minCol = cells.minOf { it.col }
        val newCells = getCells(type, newRotation, minRow, minCol)
        return copy(cells = newCells, rotation = newRotation)
    }

    /** Translate piece by [dr] rows and [dc] columns. */
    fun translated(dr: Int, dc: Int): Tetromino =
        copy(cells = cells.map { Cell(it.row + dr, it.col + dc) })
}