package com.ashu.tetrisblockblast2.ui.view

import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import com.ashu.tetrisblockblast2.domain.model.GameState
import androidx.core.graphics.toColorInt
import com.ashu.tetrisblockblast2.domain.model.Board
import kotlin.math.min

class BoardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // ── State ─────────────────────────────────────────────────────────────────

    private var gameState: GameState = GameState()
    private var flashRows: Set<Int> = emptySet()
    private var flashAlpha: Float = 0f

    // ── Geometry ─────────────────────────────────────────────────────────────

    private var cellSize = 0f
    private var boardLeft = 0f
    private var boardTop = 0f

    // ── Paints ───────────────────────────────────────────────────────────────

    /** Grid line paint */
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(40, 255, 255, 255)
        strokeWidth = 0.5f
        style = Paint.Style.STROKE
    }

    /** Glow / bloom effect */
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        maskFilter = BlurMaskFilter(12f, BlurMaskFilter.Blur.NORMAL)
    }

    /** Solid fill paint for cells */
    private val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    /** Ghost piece paint */
    private val ghostPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        alpha = 120
    }

    /** Highlight (top-left bevel) on each block */
    private val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(80, 255, 255, 255)
        style = Paint.Style.FILL
    }

    /** Line-clear flash */
    private val flashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
    }

    // ── Neon color palette for pieces (colorIndex 0-6 → TetrominoType) ───────

    private val pieceColors = intArrayOf(
        "#00F5FF".toColorInt(), // I — cyan
        "#FFE500".toColorInt(), // O — yellow
        "#BF00FF".toColorInt(), // T — purple
        "#00FF6A".toColorInt(), // S — green
        "#FF2D55".toColorInt(), // Z — red
        "#0A84FF".toColorInt(), // J — blue
        "#FF9F0A".toColorInt()  // L — orange
    )

    // ── RectF reuse ───────────────────────────────────────────────────────────

    private val cellRect = RectF()
    private val innerRect = RectF()

    // ── Public API ────────────────────────────────────────────────────────────

    fun updateState(state: GameState) {
        gameState = state
        invalidate()
    }

    /** Trigger a brief flash on the given rows (called by fragment on line clear). */
    fun flashLines(rows: List<Int>) {
        flashRows = rows.toSet()
        flashAlpha = 1f
        // Animate alpha down
        val animator = android.animation.ValueAnimator.ofFloat(1f, 0f).apply {
            duration = 350
            addUpdateListener {
                flashAlpha = it.animatedValue as Float
                invalidate()
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    flashRows = emptySet()
                }
            })
        }
        animator.start()
    }

    // ── Layout ────────────────────────────────────────────────────────────────

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // Fit board maintaining 10:20 aspect ratio
        val cellW = w.toFloat() / Board.COLS
        val cellH = h.toFloat() / Board.ROWS
        cellSize = min(cellW, cellH)
        boardLeft = (w - cellSize * Board.COLS) / 2f
        boardTop = (h - cellSize * Board.ROWS) / 2f
    }
    // ── Draw ──────────────────────────────────────────────────────────────────

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawBackground(canvas)
        drawGrid(canvas)
        drawLockedCells(canvas)
        drawGhostPiece(canvas)
        drawActivePiece(canvas)
        drawFlash(canvas)
    }

    private fun drawBackground(canvas: Canvas) {
        canvas.drawColor(Color.parseColor("#0A0A0F"))
    }

    private fun drawGrid(canvas: Canvas) {
        val right = boardLeft + cellSize * Board.COLS
        val bottom = boardTop + cellSize * Board.ROWS
        // Vertical lines
        for (c in 0..Board.COLS) {
            val x = boardLeft + c * cellSize
            canvas.drawLine(x, boardTop, x, bottom, gridPaint)
        }
        // Horizontal lines
        for (r in 0..Board.ROWS) {
            val y = boardTop + r * cellSize
            canvas.drawLine(boardLeft, y, right, y, gridPaint)
        }
    }

    private fun drawLockedCells(canvas: Canvas) {
        val board = gameState.board
        for (r in 0 until Board.ROWS) {
            for (c in 0 until Board.COLS) {
                val colorIdx = board.grid[r][c]
                if (colorIdx != 0) {
                    drawCell(canvas, r, c, pieceColors[colorIdx - 1], alpha = 255, glow = true)
                }
            }
        }
    }

    private fun drawGhostPiece(canvas: Canvas) {
        val ghost = gameState.ghostCells
        val piece = gameState.currentPiece ?: return
        val color = pieceColors[piece.type.colorIndex]
        ghostPaint.color = color
        for (cell in ghost) {
            setCellRect(cell.row, cell.col)
            canvas.drawRoundRect(cellRect, 4f, 4f, ghostPaint)
        }
    }

    private fun drawActivePiece(canvas: Canvas) {
        val piece = gameState.currentPiece ?: return
        val color = pieceColors[piece.type.colorIndex]
        for (cell in piece.cells) {
            drawCell(canvas, cell.row, cell.col, color, alpha = 255, glow = true)
        }
    }

    private fun drawFlash(canvas: Canvas) {
        if (flashRows.isEmpty() || flashAlpha <= 0f) return
        flashPaint.alpha = (flashAlpha * 200).toInt()
        for (row in flashRows) {
            val y = boardTop + row * cellSize
            canvas.drawRect(boardLeft, y, boardLeft + cellSize * Board.COLS, y + cellSize, flashPaint)
        }
    }

    // ── Cell drawing helper ───────────────────────────────────────────────────

    private fun drawCell(
        canvas: Canvas,
        row: Int, col: Int,
        color: Int,
        alpha: Int,
        glow: Boolean
    ) {
        if (row < 0) return   // piece partially above board during spawn
        setCellRect(row, col)

        val padding = cellSize * 0.04f
        val inset = cellSize * 0.06f
        innerRect.set(
            cellRect.left + inset,
            cellRect.top + inset,
            cellRect.right - inset,
            cellRect.bottom - inset
        )
        val radius = cellSize * 0.15f

        // Glow layer
        if (glow && isHardwareAccelerated) {
            glowPaint.color = Color.argb((alpha * 0.6f).toInt(), Color.red(color), Color.green(color), Color.blue(color))
            canvas.drawRoundRect(innerRect, radius, radius, glowPaint)
        }

        // Gradient fill
        val gradient = LinearGradient(
            innerRect.left, innerRect.top,
            innerRect.right, innerRect.bottom,
            adjustBrightness(color, 1.3f),
            adjustBrightness(color, 0.6f),
            Shader.TileMode.CLAMP
        )
        cellPaint.shader = gradient
        cellPaint.alpha = alpha
        cellPaint.style = Paint.Style.FILL
        canvas.drawRoundRect(innerRect, radius, radius, cellPaint)
        cellPaint.shader = null

        // Highlight bevel (top-left corner)
        val bevelSize = cellSize * 0.25f
        val bevelPath = Path().apply {
            moveTo(innerRect.left + radius, innerRect.top)
            lineTo(innerRect.left + bevelSize, innerRect.top)
            lineTo(innerRect.left, innerRect.top + bevelSize)
            lineTo(innerRect.left, innerRect.top + radius)
            arcTo(
                RectF(innerRect.left, innerRect.top, innerRect.left + radius * 2, innerRect.top + radius * 2),
                180f, 90f
            )
            close()
        }
        canvas.drawPath(bevelPath, highlightPaint)
    }

    private fun setCellRect(row: Int, col: Int) {
        val padding = cellSize * 0.02f
        cellRect.set(
            boardLeft + col * cellSize + padding,
            boardTop + row * cellSize + padding,
            boardLeft + (col + 1) * cellSize - padding,
            boardTop + (row + 1) * cellSize - padding
        )
    }

    private fun adjustBrightness(color: Int, factor: Float): Int {
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }
}