package com.ashu.tetrisblockblast2.ui.view

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.ashu.tetrisblockblast2.ui.R

/**
 * Manages short sound effects using [SoundPool] for low-latency playback.
 *
 * Background music (optional) would use a separate MediaPlayer — omitted here
 * for brevity but can be added via the musicEnabled flow.
 */
class SoundManager(private val context: Context) {

    private var enabled = true

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(audioAttributes)
        .build()

    // Sound IDs loaded from raw resources
    // NOTE: Add these files to res/raw/ — placeholders used here.
    // If files are absent, sounds simply won't play (graceful degradation).
    private var sndMove = -1
    private var sndRotate = -1
    private var sndLineClear = -1
    private var sndGameOver = -1
    private var sndDrop = -1

    init { loadSounds() }

    private fun loadSounds() {
        runCatching {
            sndMove      = soundPool.load(context, R.raw.sfx_move, 1)
            sndRotate    = soundPool.load(context, R.raw.sfx_rotate, 1)
            sndLineClear = soundPool.load(context, R.raw.sfx_line_clear, 1)
            sndGameOver  = soundPool.load(context, R.raw.sfx_game_over, 1)
            sndDrop      = soundPool.load(context, R.raw.sfx_drop, 1)
        }
    }

    fun setEnabled(enabled: Boolean) { this.enabled = enabled }

    fun playMove()      = play(sndMove)
    fun playRotate()    = play(sndRotate)
    fun playLineClear() = play(sndLineClear)
    fun playGameOver()  = play(sndGameOver)
    fun playDrop()      = play(sndDrop)

    private fun play(soundId: Int) {
        if (!enabled || soundId == -1) return
        soundPool.play(soundId, 1f, 1f, 0, 0, 1f)
    }

    fun release() { soundPool.release() }
}