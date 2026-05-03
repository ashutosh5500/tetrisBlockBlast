package com.ashu.tetrisblockblast2.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.ashu.tetrisblockblast2.data.repository.ScoreRepositoryImpl
import com.ashu.tetrisblockblast2.data.repository.SettingsRepositoryImpl
import com.ashu.tetrisblockblast2.domain.repository.ScoreRepository
import com.ashu.tetrisblockblast2.domain.repository.SettingsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class RepositoryModule {
    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("settings") })
    }

    @Provides
    @Singleton
    fun provideScoreRepository(
        dataStore: DataStore<Preferences>
    ): ScoreRepository = ScoreRepositoryImpl(dataStore)

    @Provides
    @Singleton
    fun provideSettingsRepository(
        dataStore: DataStore<Preferences>
    ): SettingsRepository = SettingsRepositoryImpl(dataStore)
}

