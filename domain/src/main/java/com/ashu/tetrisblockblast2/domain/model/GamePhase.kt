package com.ashu.tetrisblockblast2.domain.model

/**
 * Sealed hierarchy for the overall game phase.
 */
sealed class GamePhase {
    object Idle : GamePhase()
    object Playing : GamePhase()
    object Paused : GamePhase()
    data class GameOver(val finalScore: Int) : GamePhase()
}