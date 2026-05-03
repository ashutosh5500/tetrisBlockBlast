package com.ashu.tetrisblockblast2.domain.model

import com.ashu.tetrisblockblast2.domain.repository.ScoreRepository
import com.ashu.tetrisblockblast2.domain.utils.CollisionDetector
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Core game engine — owns the game loop and all state transitions.
 *
 * ## Design principles
 * - **Immutable state**: Every action produces a new [GameState]; nothing is mutated in-place.
 * - **Single writer**: All mutations go through [gameDispatcher] (single-threaded) so there
 *   are no races between the tick loop and player input handlers.
 * - **Separated concerns**: No Android types — only Kotlin + coroutines. :ui never touches this directly.
 * - **Lifecycle-aware**: [engineScope] is the ViewModel's scope; the engine is destroyed with it.
 *
 * @param scoreRepository  Injected via Hilt from :data; persists high scores.
 * @param engineScope      Tied to ViewModel lifetime (survives rotation).
 * @param gameDispatcher   Defaults to [Dispatchers.Default]; injectable for testing.
 */
class GameEngine(
    private val scoreRepository: ScoreRepository,
    private val engineScope: CoroutineScope,
    private val gameDispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    // ── Public state ──────────────────────────────────────────────────────────

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    // ── Internal ──────────────────────────────────────────────────────────────

    private var tickJob: Job? = null
    private val bag = TetrominoBag()

    // ══════════════════════════════════════════════════════════════════════════
    // Public API
    // ══════════════════════════════════════════════════════════════════════════

    /** Begin a new game session from scratch. */
    fun start() = engineScope.launch(gameDispatcher) {
        val highScore  = scoreRepository.getHighScore()
        val firstType  = bag.next()
        val nextType   = bag.peek()
        val board      = Board()
        val piece      = Tetromino.spawn(firstType)
        val newState   = GameState(
            board        = board,
            currentPiece = piece,
            ghostCells   = CollisionDetector.ghostCells(piece, board),
            nextPiece    = nextType,
            scoreState   = ScoreState().withHighScore(highScore),
            phase        = GamePhase.Playing
        )
        _state.value = newState
        scheduleTicker(newState.scoreState.tickIntervalMs())
    }

    /** Discard the current session and start fresh. */
    fun restart() {
        tickJob?.cancel()
        start()
    }

    /** Route a [PlayerAction] from the UI. Silently ignores actions invalid in the current phase. */
    fun onAction(action: PlayerAction) = engineScope.launch(gameDispatcher) {
        val s = _state.value
        when {
            s.isPlaying  -> handlePlayingAction(action, s)
            s.isPaused && action == PlayerAction.Resume -> resume(s)
            s.isGameOver && action == PlayerAction.Restart -> restart()
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Tick loop
    // ══════════════════════════════════════════════════════════════════════════

    private fun scheduleTicker(intervalMs: Long) {
        tickJob?.cancel()
        tickJob = engineScope.launch(gameDispatcher) {
            while (isActive) {
                delay(intervalMs)
                val s = _state.value
                if (!s.isPlaying) return@launch
                applyGravity(s)
                // If level advanced, restart ticker with new interval
                val newInterval = _state.value.scoreState.tickIntervalMs()
                if (newInterval != intervalMs) {
                    scheduleTicker(newInterval)
                    return@launch
                }
            }
        }
    }

    /** Move the active piece one row down, or lock it if grounded. */
    private suspend fun applyGravity(s: GameState) {
        val piece = s.currentPiece ?: return
        val moved = piece.translated(1, 0)
        if (CollisionDetector.isValid(moved, s.board)) {
            _state.value = s.copy(
                currentPiece = moved,
                ghostCells   = CollisionDetector.ghostCells(moved, s.board)
            )
        } else {
            lockAndSpawn(s)
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Action handlers
    // ══════════════════════════════════════════════════════════════════════════

    private suspend fun handlePlayingAction(action: PlayerAction, s: GameState) {
        val piece = s.currentPiece ?: return
        when (action) {
            PlayerAction.MoveLeft              -> tryTranslate(s, piece, 0, -1)
            PlayerAction.MoveRight             -> tryTranslate(s, piece, 0,  1)
            PlayerAction.SoftDrop              -> softDrop(s, piece)
            PlayerAction.HardDrop              -> hardDrop(s, piece)
            PlayerAction.RotateClockwise       -> tryRotate(s, piece, clockwise = true)
            PlayerAction.RotateCounterClockwise-> tryRotate(s, piece, clockwise = false)
            PlayerAction.Hold                  -> holdPiece(s, piece)
            PlayerAction.Pause                 -> pause(s)
            else                               -> Unit
        }
    }

    private fun tryTranslate(s: GameState, piece: Tetromino, dr: Int, dc: Int) {
        val moved = piece.translated(dr, dc)
        if (CollisionDetector.isValid(moved, s.board)) {
            _state.value = s.copy(
                currentPiece = moved,
                ghostCells   = CollisionDetector.ghostCells(moved, s.board)
            )
        }
    }

    private suspend fun softDrop(s: GameState, piece: Tetromino) {
        val moved = piece.translated(1, 0)
        if (CollisionDetector.isValid(moved, s.board)) {
            _state.value = s.copy(
                currentPiece = moved,
                ghostCells   = CollisionDetector.ghostCells(moved, s.board),
                scoreState   = s.scoreState.withDropPoints(1, isHard = false)
            )
        } else {
            // Already on the ground — accelerate locking
            lockAndSpawn(s)
        }
    }

    private suspend fun hardDrop(s: GameState, piece: Tetromino) {
        var current = piece
        var dropped = 0
        while (CollisionDetector.isValid(current.translated(1, 0), s.board)) {
            current = current.translated(1, 0)
            dropped++
        }
        val scored = s.copy(
            currentPiece = current,
            scoreState   = s.scoreState.withDropPoints(dropped, isHard = true)
        )
        lockAndSpawn(scored)
    }

    private fun tryRotate(s: GameState, piece: Tetromino, clockwise: Boolean) {
        val rotated = CollisionDetector.tryRotate(piece, s.board, clockwise) ?: return
        _state.value = s.copy(
            currentPiece = rotated,
            ghostCells   = CollisionDetector.ghostCells(rotated, s.board)
        )
    }

    private suspend fun holdPiece(s: GameState, piece: Tetromino) {
        if (!s.canHold) return  // hold already used this turn

        val incoming = if (s.heldPiece != null) {
            Tetromino.spawn(s.heldPiece)
        } else {
            Tetromino.spawn(bag.next())
        }

        // Spawn collision → game over edge case
        if (!CollisionDetector.isValid(incoming, s.board)) {
            triggerGameOver(s)
            return
        }
        _state.value = s.copy(
            currentPiece = incoming,
            ghostCells   = CollisionDetector.ghostCells(incoming, s.board),
            heldPiece    = piece.type,
            canHold      = false
        )
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Lock + spawn + line-clear pipeline
    // ══════════════════════════════════════════════════════════════════════════

    private suspend fun lockAndSpawn(s: GameState) {
        val piece = s.currentPiece ?: return

        // 1. Stamp locked cells
        val lockedBoard = s.board.lock(piece)

        // 2. Clear completed lines
        val clearResult = lockedBoard.clearLines()
        val newScore    = s.scoreState.withLinesCleared(clearResult.linesCleared)

        // 3. Persist high score if beaten
        if (newScore.score > newScore.highScore) {
            scoreRepository.saveHighScore(newScore.score)
        }

        // 4. Spawn the next piece
        val spawnType  = s.nextPiece ?: bag.next()
        val afterType  = bag.peek()
        val spawned    = Tetromino.spawn(spawnType)

        // 5. Game-over check: newly spawned piece overlaps locked cells
        if (!CollisionDetector.isValid(spawned, clearResult.board)) {
            triggerGameOver(s.copy(board = clearResult.board, scoreState = newScore))
            return
        }

        // 6. Advance the queue; draw the next type
        bag.next()   // consume the peeked value so queue stays consistent

        _state.value = s.copy(
            board        = clearResult.board,
            currentPiece = spawned,
            ghostCells   = CollisionDetector.ghostCells(spawned, clearResult.board),
            nextPiece    = afterType,
            scoreState   = newScore,
            canHold      = true,
            clearedRows  = clearResult.clearedRowIndices,
            phase        = GamePhase.Playing
        )

        // 7. Pulse clearedRows for animation, then clear it after a short delay
        if (clearResult.linesCleared > 0) {
            delay(300)
            _state.value = _state.value.copy(clearedRows = emptyList())
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Session management
    // ══════════════════════════════════════════════════════════════════════════

    private fun pause(s: GameState) {
        tickJob?.cancel()
        _state.value = s.copy(phase = GamePhase.Paused)
    }

    private fun resume(s: GameState) {
        val playing = s.copy(phase = GamePhase.Playing)
        _state.value = playing
        scheduleTicker(playing.scoreState.tickIntervalMs())
    }

    private suspend fun triggerGameOver(s: GameState) {
        tickJob?.cancel()
        scoreRepository.saveHighScore(s.scoreState.score)
        _state.value = s.copy(phase = GamePhase.GameOver(s.scoreState.score))
    }
}