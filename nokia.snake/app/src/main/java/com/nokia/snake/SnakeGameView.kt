package com.nokia.snake

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

class SnakeGameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val prefs = context.getSharedPreferences("retro_snake_prefs", Context.MODE_PRIVATE)

    private val game = SnakeGame(
        gridWidth = 15,
        gridHeight = 15,
        initialHighScore = prefs.getInt("high_score", 0),
        onHighScoreChanged = { newHighScore ->
            prefs.edit().putInt("high_score", newHighScore).apply()
        }
    )

    private val darkPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.nokia_dark)
        style = Paint.Style.FILL
        isAntiAlias = false // Keep it blocky!
    }

    private val backgroundPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.nokia_background)
        style = Paint.Style.FILL
    }

    private val textPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.nokia_dark)
        textAlign = Paint.Align.CENTER
        typeface = Typeface.MONOSPACE
        isAntiAlias = false
    }

    private val borderPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.nokia_dark)
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private var cellSize = 0f
    private var offsetX = 0f
    private var offsetY = 0f

    private val handler = Handler(Looper.getMainLooper())
    private val gameLoop = object : Runnable {
        override fun run() {
            if (game.state == GameState.PLAYING) {
                game.update()
                invalidate()
                handler.postDelayed(this, game.getGameSpeed())
            }
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        calculateDimensions()
    }

    private fun calculateDimensions() {
        val padding = 20f
        val availableWidth = width - 2 * padding
        val availableHeight = height - 2 * padding

        // Calculate cell size to fit the grid
        val cellWidth = availableWidth / game.gridWidth
        val cellHeight = availableHeight / game.gridHeight
        cellSize = minOf(cellWidth, cellHeight)

        // Center the grid
        val gridWidth = cellSize * game.gridWidth
        val gridHeight = cellSize * game.gridHeight
        offsetX = (width - gridWidth) / 2
        offsetY = (height - gridHeight) / 2

        textPaint.textSize = cellSize * 0.8f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Draw background
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)

        // Draw border around game area
        val borderRect = Rect(
            (offsetX - 4).toInt(),
            (offsetY - 4).toInt(),
            (offsetX + cellSize * game.gridWidth + 4).toInt(),
            (offsetY + cellSize * game.gridHeight + 4).toInt()
        )
        canvas.drawRect(borderRect, borderPaint)

        when (game.state) {
            GameState.READY -> drawReadyScreen(canvas)
            GameState.PLAYING -> drawGame(canvas)
            GameState.GAME_OVER -> {
                drawGame(canvas)
                drawGameOverOverlay(canvas)
            }
        }

        // Draw score at top
        drawScore(canvas)
    }

    private fun drawGame(canvas: Canvas) {
        // Draw food as a solid block
        drawBlock(canvas, game.food.x, game.food.y)

        // Draw snake - each segment as a solid block
        for (segment in game.snake) {
            drawBlock(canvas, segment.x, segment.y)
        }
    }

    private fun drawBlock(canvas: Canvas, gridX: Int, gridY: Int) {
        val padding = 1f // Small gap between blocks for that Nokia look
        val left = offsetX + gridX * cellSize + padding
        val top = offsetY + gridY * cellSize + padding
        val right = left + cellSize - 2 * padding
        val bottom = top + cellSize - 2 * padding

        canvas.drawRect(left, top, right, bottom, darkPaint)
    }

    private fun drawScore(canvas: Canvas) {
        val scoreText = "SCORE: ${game.score}"
        val highScoreText = "HI: ${game.highScore}"

        textPaint.textSize = cellSize * 0.6f
        canvas.drawText(scoreText, width / 3f, offsetY - cellSize * 0.3f, textPaint)
        canvas.drawText(highScoreText, 2 * width / 3f, offsetY - cellSize * 0.3f, textPaint)
    }

    private fun drawReadyScreen(canvas: Canvas) {
        val centerX = width / 2f
        val centerY = height / 2f

        // Draw title "RETRO SNAKE"
        textPaint.textSize = cellSize * 1.4f
        canvas.drawText("RETRO", centerX, centerY - cellSize * 3, textPaint)
        canvas.drawText("SNAKE", centerX, centerY - cellSize * 1.5f, textPaint)

        // Draw decorative snake
        val snakeStartX = (game.gridWidth / 2 - 2)
        val snakeY = game.gridHeight / 2
        for (i in 0 until 5) {
            drawBlock(canvas, snakeStartX + i, snakeY)
        }

        // Draw instructions
        textPaint.textSize = cellSize * 0.7f
        canvas.drawText("Press any direction", centerX, centerY + cellSize * 2.5f, textPaint)
        canvas.drawText("to start", centerX, centerY + cellSize * 3.5f, textPaint)

        // Draw high score if exists
        if (game.highScore > 0) {
            textPaint.textSize = cellSize * 0.6f
            canvas.drawText("HIGH SCORE: ${game.highScore}", centerX, centerY + cellSize * 5f, textPaint)
        }
    }

    private fun drawGameOverOverlay(canvas: Canvas) {
        textPaint.textSize = cellSize * 1.0f
        val centerX = width / 2f
        val centerY = height / 2f

        // Draw a background box for the text
        val boxLeft = centerX - cellSize * 4
        val boxRight = centerX + cellSize * 4
        val boxTop = centerY - cellSize * 2.5f
        val boxBottom = centerY + cellSize * 2.5f

        canvas.drawRect(boxLeft, boxTop, boxRight, boxBottom, backgroundPaint)
        canvas.drawRect(boxLeft, boxTop, boxRight, boxBottom, borderPaint)

        canvas.drawText("GAME OVER", centerX, centerY - cellSize * 0.5f, textPaint)

        textPaint.textSize = cellSize * 0.6f
        canvas.drawText("Score: ${game.score}", centerX, centerY + cellSize * 0.5f, textPaint)
        canvas.drawText("Press to restart", centerX, centerY + cellSize * 1.5f, textPaint)
    }

    fun setDirection(direction: Direction) {
        if (game.state == GameState.READY || game.state == GameState.GAME_OVER) {
            game.start()
            handler.post(gameLoop)
        }
        game.setDirection(direction)
    }

    fun pause() {
        handler.removeCallbacks(gameLoop)
    }

    fun resume() {
        if (game.state == GameState.PLAYING) {
            handler.post(gameLoop)
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        handler.removeCallbacks(gameLoop)
    }
}
