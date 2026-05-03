package com.ashu.tetrisblockblast2.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashu.tetrisblockblast2.domain.model.GameEngine
import com.ashu.tetrisblockblast2.domain.model.GameState
import com.ashu.tetrisblockblast2.domain.model.PlayerAction
import com.ashu.tetrisblockblast2.domain.repository.ScoreRepository
import com.ashu.tetrisblockblast2.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Owns the [GameEngine] for the lifetime of the activity (survives rotation).
 *
 * Exposes:
 *  - [gameState]       : live game snapshot — collected by GameFragment
 *  - [soundEnabled]    : settings state — collected by GameFragment for SFX
 *  - [hapticsEnabled]  : settings state — collected by GameFragment for vibration
 *  - [musicEnabled]    : settings state — for optional background music
 *
 * The ViewModel is shared between fragments via [activityViewModels()] so the
 * engine isn't recreated when navigating Menu ↔ Game.
 */
@HiltViewModel
class GameViewModel @Inject constructor(
    scoreRepository: ScoreRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    // ── Engine ────────────────────────────────────────────────────────────────

    private val engine = GameEngine(scoreRepository, viewModelScope)

    val gameState: StateFlow<GameState> = engine.state

    // ── Settings (eagerly started so UI has instant values) ───────────────────

    val soundEnabled: StateFlow<Boolean> = settingsRepository.getSoundEnabled()
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = true)

    val musicEnabled: StateFlow<Boolean> = settingsRepository.getMusicEnabled()
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = true)

    val hapticsEnabled: StateFlow<Boolean> = settingsRepository.getHapticsEnabled()
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = true)

    private val settingsRepo = settingsRepository   // kept for toggle actions

    // ── Game actions ──────────────────────────────────────────────────────────

    fun onAction(action: PlayerAction) = engine.onAction(action)

    fun startGame()   = engine.start()
    fun restartGame() = engine.restart()

    // ── Settings actions ──────────────────────────────────────────────────────

    fun toggleSound()   = viewModelScope.launch { settingsRepo.setSoundEnabled(!soundEnabled.value) }
    fun toggleMusic()   = viewModelScope.launch { settingsRepo.setMusicEnabled(!musicEnabled.value) }
    fun toggleHaptics() = viewModelScope.launch { settingsRepo.setHapticsEnabled(!hapticsEnabled.value) }
}