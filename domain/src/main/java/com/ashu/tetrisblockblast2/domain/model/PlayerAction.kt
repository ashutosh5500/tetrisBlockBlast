package com.ashu.tetrisblockblast2.domain.model

/**
 * All actions the player can perform, sent from the UI to the game engine.
 */
sealed class PlayerAction {
    object MoveLeft : PlayerAction()
    object MoveRight : PlayerAction()
    object SoftDrop : PlayerAction()
    object HardDrop : PlayerAction()
    object RotateClockwise : PlayerAction()
    object RotateCounterClockwise : PlayerAction()
    object Hold : PlayerAction()
    object Pause : PlayerAction()
    object Resume : PlayerAction()
    object Restart : PlayerAction()
    object Start : PlayerAction()
}