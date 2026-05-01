package com.ashu.tetrisblockblast2.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Persistence contract for user preferences.
 */
interface SettingsRepository {
    fun getSoundEnabled(): Flow<Boolean>
    fun getMusicEnabled(): Flow<Boolean>
    fun getHapticsEnabled(): Flow<Boolean>
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setMusicEnabled(enabled: Boolean)
    suspend fun setHapticsEnabled(enabled: Boolean)
}