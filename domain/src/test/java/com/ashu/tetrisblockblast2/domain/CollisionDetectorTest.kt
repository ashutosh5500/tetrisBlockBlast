package com.ashu.tetrisblockblast2.domain

import com.ashu.tetrisblockblast2.domain.enums.TetrominoType
import com.ashu.tetrisblockblast2.domain.model.Board
import com.ashu.tetrisblockblast2.domain.model.Tetromino
import com.ashu.tetrisblockblast2.domain.utils.CollisionDetector
import org.junit.Assert.*
import org.junit.Test

class CollisionDetectorTest {

    private val emptyBoard = Board()

    @Test
    fun `piece within bounds on empty board is valid`() {
        val piece = Tetromino.spawn(TetrominoType.T)
        assertTrue(CollisionDetector.isValid(piece, emptyBoard))
    }

    @Test
    fun `piece outside left wall is invalid`() {
        val piece = Tetromino.spawn(TetrominoType.I).translated(0, -10)
        assertFalse(CollisionDetector.isValid(piece, emptyBoard))
    }

    @Test
    fun `piece outside right wall is invalid`() {
        val piece = Tetromino.spawn(TetrominoType.I).translated(0, 10)
        assertFalse(CollisionDetector.isValid(piece, emptyBoard))
    }

    @Test
    fun `piece below bottom is invalid`() {
        val piece = Tetromino.spawn(TetrominoType.O).translated(20, 0)
        assertFalse(CollisionDetector.isValid(piece, emptyBoard))
    }

    @Test
    fun `piece on ground when one row above bottom`() {
        val piece = Tetromino.spawn(TetrominoType.O).translated(Board.ROWS - 2, 0)
        assertTrue(CollisionDetector.isOnGround(piece, emptyBoard))
    }

    @Test
    fun `piece NOT on ground when far from bottom`() {
        val piece = Tetromino.spawn(TetrominoType.O)
        assertFalse(CollisionDetector.isOnGround(piece, emptyBoard))
    }

    @Test
    fun `collision with locked cell is detected`() {
        // Fill the bottom row
        val grid = MutableList(Board.ROWS) { MutableList(Board.COLS) { 0 } }
        for (c in 0 until Board.COLS) grid[Board.ROWS - 1][c] = 1
        val board = Board(grid = grid.map { it.toList() })

        val piece = Tetromino.spawn(TetrominoType.I).translated(Board.ROWS - 2, 0)
        assertTrue(CollisionDetector.isOnGround(piece, board))
    }

    @Test
    fun `ghost cells are below current piece`() {
        val piece = Tetromino.spawn(TetrominoType.T)
        val ghost = CollisionDetector.ghostCells(piece, emptyBoard)
        assertTrue(ghost.isNotEmpty())
        ghost.forEach { cell -> assertTrue(cell.row > piece.cells.minOf { it.row }) }
    }

    @Test
    fun `rotation succeeds when space available`() {
        val piece = Tetromino.spawn(TetrominoType.T)
        val rotated = CollisionDetector.tryRotate(piece, emptyBoard, clockwise = true)
        assertNotNull(rotated)
        assertNotEquals(piece.rotation, rotated!!.rotation)
    }
}