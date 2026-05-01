package com.ashu.tetrisblockblast2.domain.model

import com.ashu.tetrisblockblast2.domain.enums.TetrominoType

/**
 * Complete, immutable snapshot of the game at a given tick.
 *
 * The ViewModel emits this via StateFlow; the UI renders it directly.
 *
 * @param board          The locked (non-moving) cells.
 * @param currentPiece   The falling tetromino (null only before first spawn).
 * @param ghostCells     Projected landing cells for the ghost piece.
 * @param nextPiece      The piece that will spawn next.
 * @param heldPiece      The currently held piece type (nullable).
 * @param canHold        Whether the player may hold (resets on lock).
 * @param scoreState     Score / level / lines data.
 * @param phase          Current game phase.
 * @param clearedRows    Rows that were just cleared (for animation trigger).
 */
data class GameState(
    val board: Board = Board(),
    val currentPiece: Tetromino? = null,
    val ghostCells: List<Cell> = emptyList(),
    val nextPiece: TetrominoType? = null,
    val heldPiece: TetrominoType? = null,
    val canHold: Boolean = true,
    val scoreState: ScoreState = ScoreState(),
    val phase: GamePhase = GamePhase.Idle,
    val clearedRows: List<Int> = emptyList()
) {
    val isPlaying get() = phase == GamePhase.Playing
    val isPaused get() = phase == GamePhase.Paused
    val isGameOver get() = phase is GamePhase.GameOver
}