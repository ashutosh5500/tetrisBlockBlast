package com.ashu.tetrisblockblast2.domain

import com.ashu.tetrisblockblast2.domain.enums.TetrominoType
import com.ashu.tetrisblockblast2.domain.model.Board
import com.ashu.tetrisblockblast2.domain.model.Tetromino
import org.junit.Assert.*
import org.junit.Test

class BoardTest {

    @Test
    fun `empty board has no lines to clear`() {
        val result = Board().clearLines()
        assertEquals(0, result.linesCleared)
        assertEquals(Board(), result.board)
    }

    @Test
    fun `single full row is cleared`() {
        val grid = MutableList(Board.ROWS) { MutableList(Board.COLS) { 0 } }
        // Fill row 19 (bottom)
        for (c in 0 until Board.COLS) grid[Board.ROWS - 1][c] = 1
        val board = Board(grid = grid.map { it.toList() })

        val result = board.clearLines()

        assertEquals(1, result.linesCleared)
        assertEquals(listOf(Board.ROWS - 1), result.clearedRowIndices)
        // After clear the bottom row should be empty
        result.board.grid[Board.ROWS - 1].forEach { assertEquals(0, it) }
    }

    @Test
    fun `tetris (4 lines) cleared at once`() {
        val grid = MutableList(Board.ROWS) { MutableList(Board.COLS) { 0 } }
        // Fill rows 16-19
        for (r in 16..19) for (c in 0 until Board.COLS) grid[r][c] = 1
        val board = Board(grid = grid.map { it.toList() })

        val result = board.clearLines()
        assertEquals(4, result.linesCleared)
        // All cleared rows should now be zeros
        for (r in 16..19) result.board.grid[r].forEach { assertEquals(0, it) }
    }

    @Test
    fun `partial row is not cleared`() {
        val grid = MutableList(Board.ROWS) { MutableList(Board.COLS) { 0 } }
        // Row 19: 9 out of 10 columns filled
        for (c in 0 until Board.COLS - 1) grid[Board.ROWS - 1][c] = 1
        val board = Board(grid = grid.map { it.toList() })

        val result = board.clearLines()
        assertEquals(0, result.linesCleared)
    }

    @Test
    fun `board height preserved after line clear`() {
        val grid = MutableList(Board.ROWS) { MutableList(Board.COLS) { 0 } }
        for (c in 0 until Board.COLS) grid[Board.ROWS - 1][c] = 1
        val board = Board(grid = grid.map { it.toList() })

        val result = board.clearLines()
        assertEquals(Board.ROWS, result.board.rows)
        assertEquals(Board.ROWS, result.board.grid.size)
    }

    @Test
    fun `top row occupied triggers game over condition`() {
        val grid = MutableList(Board.ROWS) { MutableList(Board.COLS) { 0 } }
        grid[0][0] = 1
        val board = Board(grid = grid.map { it.toList() })
        assertTrue(board.isTopRowOccupied())
    }

    @Test
    fun `lock writes correct color index`() {
        val board = Board()
        val piece = Tetromino.spawn(TetrominoType.I)
            .translated(Board.ROWS - 2, 0)
        val locked = board.lock(piece)
        piece.cells.forEach { cell ->
            if (cell.row in 0 until Board.ROWS && cell.col in 0 until Board.COLS) {
                assertEquals(TetrominoType.I.colorIndex + 1, locked.grid[cell.row][cell.col])
            }
        }
    }
}