package com.ashu.tetrisblockblast2.ui.view

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.getSystemService

/**
 * Thin wrapper around [Vibrator] / [VibratorManager] that provides
 * semantic haptic methods for game events.
 */
class HapticManager(context: Context) {

    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService<VibratorManager>()
        manager?.defaultVibrator ?: context.getSystemService<Vibrator>()!!
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    private var enabled = true

    fun setEnabled(enabled: Boolean) { this.enabled = enabled }

    /** Short click — piece moved / rotated. */
    fun onMove() = vibrate(20)

    /** Medium thud — piece placed. */
    fun onPlacement() = vibrate(40)

    /** Satisfying buzz — line cleared. */
    fun onLineClear() = vibrate(80)

    /** Long rumble — game over. */
    fun onGameOver() = vibrate(200)

    private fun vibrate(durationMs: Long) {
        if (!enabled || !vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(durationMs)
        }
    }
}