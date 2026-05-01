package com.ashu.tetrisblockblast2.domain.model

/**
 * Immutable representation of the Tetris game board.
 *
 * [grid] is a 2D array where 0 = empty, 1-7 = locked color index.
 * Row 0 is the TOP; row [rows-1] is the BOTTOM.
 */
data class Board(
    val rows: Int = ROWS,
    val cols: Int = COLS,
    val grid: List<List<Int>> = List(ROWS) { List(COLS) { 0 } }
) {
    companion object {
        const val ROWS = 20
        const val COLS = 10
    }

    /** True if [cell] is within board bounds. */
    fun inBounds(cell: Cell): Boolean = cell.row in 0 until rows && cell.col in 0 until cols

    /** True if [cell] is empty (within bounds AND not occupied). */
    fun isEmpty(cell: Cell): Boolean = inBounds(cell) && grid[cell.row][cell.col] == 0

    /** True if all cells in [cells] are empty. */
    fun allEmpty(cells: List<Cell>): Boolean = cells.all { isEmpty(it) }

    /**
     * Lock [piece] onto the board: write its colorIndex into every cell.
     * Returns the new Board.
     */
    fun lock(piece: Tetromino): Board {
        val newGrid = grid.map { it.toMutableList() }.toMutableList()
        val colorValue = piece.type.colorIndex + 1   // 1-based; 0 = empty
        piece.cells.forEach { cell ->
            if (inBounds(cell)) {
                newGrid[cell.row][cell.col] = colorValue
            }
        }
        return copy(grid = newGrid.map { it.toList() })
    }

    /**
     * Clear all fully occupied rows.
     * Returns a [ClearResult] containing the new board + how many lines cleared.
     */
    fun clearLines(): ClearResult {
        val remaining = grid.filter { row -> row.any { it == 0 } }
        val linesCleared = rows - remaining.size
        if (linesCleared == 0) return ClearResult(this, 0, emptyList())

        val clearedRows = grid.indices.filter { r -> grid[r].all { it != 0 } }

        // Prepend empty rows to maintain board height
        val emptyRows = List(linesCleared) { List(cols) { 0 } }
        val newGrid = emptyRows + remaining
        return ClearResult(copy(grid = newGrid), linesCleared, clearedRows)
    }

    /** True if any cell in row 0 is occupied (game over). */
    fun isTopRowOccupied(): Boolean = grid[0].any { it != 0 }
}

