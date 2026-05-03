package com.ashu.tetrisblockblast2.domain.utils

import com.ashu.tetrisblockblast2.domain.model.Board
import com.ashu.tetrisblockblast2.domain.model.Cell
import com.ashu.tetrisblockblast2.domain.model.Tetromino

/**
 * Stateless collision detection utilities.
 *
 * All functions are pure — no side effects, easy to unit-test.
 */
object CollisionDetector {

    /**
     * Returns true if [piece] can exist at its current position on [board].
     * A piece is valid when every cell is:
     *   1. Within the horizontal bounds (0 until cols)
     *   2. Not below the bottom  (row < rows)
     *   3. Not overlapping a locked cell
     *
     * Note: cells *above* the board (negative row) are allowed so pieces
     * can spawn partially hidden at the top.
     */
//    fun isValid(piece: Tetromino, board: Board): Boolean {
//        return piece.cells.all { cell ->
//            cell.col in 0 until board.cols &&
//                    cell.row < board.rows &&
//                    (cell.row < 0 || board.grid[cell.row][cell.col] == 0)
//        }
//    }

    /** Using bcz it is more understandable **/
    fun isValid(piece: Tetromino, board: Board): Boolean {
        // 1. Loop through every cell in the piece
        for (cell in piece.cells) {
            // 1. Boundary Checks
            if (cell.col < 0 || cell.col >= board.cols || cell.row >= board.rows) {
                return false
            }
            if (cell.row >= 0 && board.grid[cell.row][cell.col] != 0) {
                return false
            }

            // 2. Check the "Invalid" conditions (the opposite of what we want)
//            val isTooFarLeft = cell.col < 0
//            val isTooFarRight = cell.col >= board.cols
//            val isBelowFloor = cell.row >= board.rows
//            val isOverlapping = cell.row >= 0 && board.grid[cell.row][cell.col] != 0
//
//            // 3. If ANY of these are true, the whole piece is invalid
//            if (isTooFarLeft || isTooFarRight || isBelowFloor || isOverlapping) {
//                return false // Stop immediately and return false
//            }
        }

        // 4. If we finish the loop without returning false, every cell passed!
        return true
    }

    /**
     * True if [piece] is resting on the floor or a locked cell
     * (i.e. moving it one row down would be invalid).
     */
    fun isOnGround(piece: Tetromino, board: Board): Boolean =
        !isValid(piece.translated(1, 0), board)

    /**
     * Compute the ghost piece: project [piece] straight down until it
     * would collide, then return the cells at that final position.
     */
    fun ghostCells(piece: Tetromino, board: Board): List<Cell> {
        var projected = piece
        while (isValid(projected.translated(1, 0), board)) {
            projected = projected.translated(1, 0)
        }
        // Only show ghost if it differs from current piece position
        return if (projected.cells == piece.cells) emptyList() else projected.cells
    }

    /**
     * Wall-kick: attempt to rotate [piece] on [board]; if the naive rotation
     * collides, try a series of offsets (Super Rotation System lite).
     *
     * Returns the successfully rotated piece, or null if all kicks fail.
     */
    fun tryRotate(piece: Tetromino, board: Board, clockwise: Boolean = true): Tetromino? {
        val rotated = piece.rotated(clockwise)
        if (isValid(rotated, board)) return rotated

        // SRS wall-kick offsets: try shifting left, right, up
        val kicks = listOf(
            0 to -1, 0 to 1,   // shift left / right
            0 to -2, 0 to 2,   // wider shift for I-piece
            -1 to 0,            // shift up
            -1 to -1, -1 to 1  // up + side
        )
        for ((dr, dc) in kicks) {
            val kicked = rotated.translated(dr, dc)
            if (isValid(kicked, board)) return kicked
        }
        return null  // rotation not possible
    }
}