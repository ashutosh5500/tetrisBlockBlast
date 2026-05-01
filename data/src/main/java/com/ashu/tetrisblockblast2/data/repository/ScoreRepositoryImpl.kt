package com.ashu.tetrisblockblast2.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.ashu.tetrisblockblast2.domain.repository.ScoreRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persists the all-time high score using Jetpack DataStore (Preferences).
 */
@Singleton
class ScoreRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : ScoreRepository {

    private val highScoreKey = intPreferencesKey("high_score")

    override suspend fun getHighScore(): Int = dataStore.data.first()[highScoreKey] ?: 0

    override suspend fun saveHighScore(score: Int) {
        dataStore.edit { prefs ->
            val current = prefs[highScoreKey] ?: 0
            if (score > current) prefs[highScoreKey] = score
        }
    }
}