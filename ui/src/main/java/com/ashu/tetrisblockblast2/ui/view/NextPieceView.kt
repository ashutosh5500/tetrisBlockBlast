package com.ashu.tetrisblockblast2.ui.view

import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import com.ashu.tetrisblockblast2.domain.enums.TetrominoType
import com.ashu.tetrisblockblast2.domain.model.Tetromino

/**
 * Renders a small 4x4 preview of a tetromino type.
 * Used for both "Next" and "Hold" panels.
 */
class NextPieceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
 
    private var pieceType: TetrominoType? = null
 
    private val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        maskFilter = BlurMaskFilter(8f, BlurMaskFilter.Blur.NORMAL)
    }
 
    private val pieceColors = intArrayOf(
        Color.parseColor("#00F5FF"),
        Color.parseColor("#FFE500"),
        Color.parseColor("#BF00FF"),
        Color.parseColor("#00FF6A"),
        Color.parseColor("#FF2D55"),
        Color.parseColor("#0A84FF"),
        Color.parseColor("#FF9F0A")
    )
 
    fun setPiece(type: TetrominoType?) {
        pieceType = type
        invalidate()
    }
 
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val type = pieceType ?: return
 
        val previewCols = 4
        val previewRows = 4
        val cellSize = minOf(width.toFloat() / previewCols, height.toFloat() / previewRows)
        val offsetX = (width - cellSize * previewCols) / 2f
        val offsetY = (height - cellSize * previewRows) / 2f
 
        // Get the shape cells at rotation 0 (default spawn)
        val piece = Tetromino.spawn(type, boardCols = previewCols + 0)
        // Use raw offset cells centred in 4x4 grid
        val cells = Tetromino.getCells(type, 0, 0, 0)
 
        val color = pieceColors[type.colorIndex]
        val gradient = LinearGradient(
            0f, 0f, cellSize * previewCols, cellSize * previewRows,
            adjustBrightness(color, 1.3f),
            adjustBrightness(color, 0.6f),
            Shader.TileMode.CLAMP
        )
 
        for (cell in cells) {
            val padding = cellSize * 0.06f
            val left = offsetX + cell.col * cellSize + padding
            val top = offsetY + cell.row * cellSize + padding
            val right = left + cellSize - padding * 2
            val bottom = top + cellSize - padding * 2
            val rect = RectF(left, top, right, bottom)
            val radius = cellSize * 0.15f
 
            // Glow
            glowPaint.color = Color.argb(120, Color.red(color), Color.green(color), Color.blue(color))
            if (isHardwareAccelerated) canvas.drawRoundRect(rect, radius, radius, glowPaint)
 
            // Fill
            cellPaint.shader = gradient
            cellPaint.style = Paint.Style.FILL
            canvas.drawRoundRect(rect, radius, radius, cellPaint)
            cellPaint.shader = null
        }
    }
 
    private fun adjustBrightness(color: Int, factor: Float): Int {
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }
}
 