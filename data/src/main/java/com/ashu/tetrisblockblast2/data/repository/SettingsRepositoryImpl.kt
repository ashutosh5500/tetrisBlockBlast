package com.ashu.tetrisblockblast2.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.ashu.tetrisblockblast2.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    private val soundKey = booleanPreferencesKey("sound_enabled")
    private val musicKey = booleanPreferencesKey("music_enabled")
    private val hapticsKey = booleanPreferencesKey("haptics_enabled")

    override fun getSoundEnabled(): Flow<Boolean> = dataStore.data.map { it[soundKey] ?: true }

    override fun getMusicEnabled(): Flow<Boolean> = dataStore.data.map { it[musicKey] ?: true }

    override fun getHapticsEnabled(): Flow<Boolean> = dataStore.data.map { it[hapticsKey] ?: true }

    override suspend fun setSoundEnabled(enabled: Boolean) =
        dataStore.edit { it[soundKey] = enabled }.let {}

    override suspend fun setMusicEnabled(enabled: Boolean) =
        dataStore.edit { it[musicKey] = enabled }.let {}

    override suspend fun setHapticsEnabled(enabled: Boolean) =
        dataStore.edit { it[hapticsKey] = enabled }.let {}
}