package com.ashu.tetrisblockblast2.ui.view

import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import com.ashu.tetrisblockblast2.domain.model.PlayerAction
import kotlin.math.abs

/**
 * Translates raw touch events into [PlayerAction]s.
 *
 * Gesture mappings:
 *  - Tap           → RotateClockwise
 *  - Long press    → HardDrop
 *  - Swipe left    → MoveLeft
 *  - Swipe right   → MoveRight
 *  - Swipe down    → SoftDrop
 *
 * [onAction] callback is invoked on the main thread (GestureDetector runs there).
 */
class GestureHandler(
    context: Context,
    private val onAction: (PlayerAction) -> Unit
) {
    companion object {
        private const val SWIPE_VELOCITY_THRESHOLD = 200
        private const val SWIPE_DISTANCE_THRESHOLD = 50
    }

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {

        override fun onSingleTapUp(e: MotionEvent): Boolean {
            onAction(PlayerAction.RotateClockwise)
            return true
        }

        override fun onLongPress(e: MotionEvent) {
            onAction(PlayerAction.HardDrop)
        }

        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            val e1 = e1 ?: return false
            val dX = e2.x - e1.x
            val dY = e2.y - e1.y

            return when {
                // Horizontal swipe dominates
                abs(dX) > abs(dY) && abs(dX) > SWIPE_DISTANCE_THRESHOLD
                        && abs(velocityX) > SWIPE_VELOCITY_THRESHOLD -> {
                    if (dX < 0) onAction(PlayerAction.MoveLeft)
                    else onAction(PlayerAction.MoveRight)
                    true
                }
                // Downward swipe
                dY > SWIPE_DISTANCE_THRESHOLD && velocityY > SWIPE_VELOCITY_THRESHOLD -> {
                    onAction(PlayerAction.SoftDrop)
                    true
                }
                else -> false
            }
        }

        override fun onDown(e: MotionEvent) = true
    })

    fun onTouchEvent(event: MotionEvent): Boolean = gestureDetector.onTouchEvent(event)
}