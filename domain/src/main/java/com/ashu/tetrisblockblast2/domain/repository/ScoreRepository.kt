package com.ashu.tetrisblockblast2.domain.repository

/**
 * Persistence contract for high scores.
 * The implementation lives in the :data module.
 */
interface ScoreRepository {
    suspend fun getHighScore(): Int
    suspend fun saveHighScore(score: Int)
}