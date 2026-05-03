package com.ashu.tetrisblockblast2.ui.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.ashu.tetrisblockblast2.domain.model.GamePhase
import com.ashu.tetrisblockblast2.domain.model.GameState
import com.ashu.tetrisblockblast2.domain.model.PlayerAction
import com.ashu.tetrisblockblast2.presentation.viewmodels.GameViewModel
import com.ashu.tetrisblockblast2.ui.databinding.FragmentGameBinding
import com.ashu.tetrisblockblast2.ui.view.GestureHandler
import com.ashu.tetrisblockblast2.ui.view.HapticManager
import com.ashu.tetrisblockblast2.ui.view.SoundManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class GameFragment : Fragment() {

    private var _binding: FragmentGameBinding? = null
    private val binding get() = _binding!!

    private val viewModel: GameViewModel by activityViewModels()

    private lateinit var gestureHandler: GestureHandler
    private lateinit var haptic: HapticManager
    private lateinit var sound: SoundManager

    private var prevPhase: GamePhase = GamePhase.Idle
    private var prevClearedRows: List<Int> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGameBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        haptic = HapticManager(requireContext())
        sound  = SoundManager(requireContext())

        setupGestures()
        setupButtons()
        observeGameState()
        observeSettings()

        // Only start a new game if we're not already mid-game.
        // The ViewModel survives rotation + fragment back-stack, so we should
        // NOT call startGame() unconditionally — that would reset an in-progress game.
        val currentPhase = viewModel.gameState.value.phase
        if (currentPhase == GamePhase.Idle || currentPhase is GamePhase.GameOver) {
            viewModel.startGame()
        }
    }

    override fun onPause() {
        super.onPause()
        if (viewModel.gameState.value.isPlaying) {
            viewModel.onAction(PlayerAction.Pause)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        sound.release()
        _binding = null
    }

    // ── Gestures ──────────────────────────────────────────────────────────────

    @SuppressLint("ClickableViewAccessibility")
    private fun setupGestures() {
        gestureHandler = GestureHandler(requireContext(), ::dispatchWithFeedback)
        binding.touchOverlay.setOnTouchListener { _, event ->
            gestureHandler.onTouchEvent(event)
        }
    }

    private fun dispatchWithFeedback(action: PlayerAction) {
        when (action) {
            is PlayerAction.MoveLeft,
            is PlayerAction.MoveRight             -> { haptic.onMove();      sound.playMove()   }
            is PlayerAction.RotateClockwise,
            is PlayerAction.RotateCounterClockwise -> { haptic.onMove();     sound.playRotate() }
            is PlayerAction.HardDrop              -> { haptic.onPlacement(); sound.playDrop()   }
            else                                  -> Unit
        }
        viewModel.onAction(action)
    }

    // ── Buttons ───────────────────────────────────────────────────────────────

    private fun setupButtons() {
        with(binding) {
            btnLeft.setOnClickListener      { dispatchWithFeedback(PlayerAction.MoveLeft)               }
            btnRight.setOnClickListener     { dispatchWithFeedback(PlayerAction.MoveRight)              }
            btnRotateCw.setOnClickListener  { dispatchWithFeedback(PlayerAction.RotateClockwise)        }
            btnRotateCcw.setOnClickListener { dispatchWithFeedback(PlayerAction.RotateCounterClockwise) }
            btnSoftDrop.setOnClickListener  { dispatchWithFeedback(PlayerAction.SoftDrop)               }
            btnHardDrop.setOnClickListener  { dispatchWithFeedback(PlayerAction.HardDrop)               }
            btnHold.setOnClickListener      { viewModel.onAction(PlayerAction.Hold)                     }
            btnPause.setOnClickListener     { viewModel.onAction(PlayerAction.Pause)                    }
            btnResume.setOnClickListener    { viewModel.onAction(PlayerAction.Resume)                   }
            btnRestart.setOnClickListener   { viewModel.restartGame()                                   }
            btnGameOverRestart.setOnClickListener { viewModel.restartGame()                             }
            btnMenu.setOnClickListener      { navigateToMenu()                                          }
            btnGameOverMenu.setOnClickListener    { navigateToMenu()                                    }
        }
    }

    // ── Observe ───────────────────────────────────────────────────────────────

    private fun observeGameState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.gameState.collect { render(it) }
            }
        }
    }

    private fun observeSettings() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.hapticsEnabled.collect { haptic.setEnabled(it) }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.soundEnabled.collect { sound.setEnabled(it) }
            }
        }
    }

    // ── Render ────────────────────────────────────────────────────────────────

    private fun render(state: GameState) {
        // Board is always rendered — pieces must be visible regardless of phase
        binding.boardView.updateState(state)
        binding.nextPieceView.setPiece(state.nextPiece)
        binding.holdPieceView.setPiece(state.heldPiece)
        binding.holdPieceView.alpha = if (state.canHold) 1f else 0.35f

        // HUD
        binding.tvScore.text     = state.scoreState.score.toString()
        binding.tvLevel.text     = state.scoreState.level.toString()
        binding.tvLines.text     = state.scoreState.lines.toString()
        binding.tvHighScore.text = state.scoreState.highScore.toString()

        val isGameOver = state.phase is GamePhase.GameOver
        val isPaused   = state.isPaused

        // Controls are hidden only behind overlays — never while Playing
        binding.gameControls.isVisible    = !isGameOver && !isPaused
        binding.pauseOverlay.isVisible    = isPaused
        binding.gameOverOverlay.isVisible = isGameOver

        if (isGameOver) {
            binding.tvFinalScore.text     = (state.phase as GamePhase.GameOver).finalScore.toString()
//            binding.tvFinalHighScore.text = state.scoreState.highScore.toString()
        }

        // Line-clear animation pulse
        if (state.clearedRows.isNotEmpty() && state.clearedRows != prevClearedRows) {
            binding.boardView.flashLines(state.clearedRows)
            haptic.onLineClear()
            sound.playLineClear()
        }

        // Game-over haptic/sound — fire once on transition
        if (state.phase != prevPhase && isGameOver) {
            haptic.onGameOver()
            Log.d("GameFragment", "Game over!")
            sound.playGameOver()
        }

        prevClearedRows = state.clearedRows
        prevPhase       = state.phase
    }

    private fun navigateToMenu() {
//        (activity as? MainActivity)?.navigateTo(MenuFragment(), addToBackStack = false)
    }
}