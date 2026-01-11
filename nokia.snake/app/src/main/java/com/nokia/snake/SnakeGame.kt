package com.nokia.snake

import kotlin.random.Random

enum class Direction {
    UP, DOWN, LEFT, RIGHT
}

enum class GameState {
    READY, PLAYING, GAME_OVER
}

data class Point(val x: Int, val y: Int)

class SnakeGame(
    val gridWidth: Int = 20,
    val gridHeight: Int = 20,
    initialHighScore: Int = 0,
    private val onHighScoreChanged: ((Int) -> Unit)? = null
) {
    var snake: MutableList<Point> = mutableListOf()
        private set

    var food: Point = Point(0, 0)
        private set

    var direction: Direction = Direction.RIGHT
        private set

    var nextDirection: Direction = Direction.RIGHT
        private set

    var score: Int = 0
        private set

    var highScore: Int = initialHighScore
        private set

    var state: GameState = GameState.READY
        private set

    private var gameSpeed: Long = 200L // milliseconds between moves

    init {
        reset()
    }

    fun reset() {
        // Start snake in the middle, 3 segments long
        val startX = gridWidth / 2
        val startY = gridHeight / 2
        snake = mutableListOf(
            Point(startX, startY),
            Point(startX - 1, startY),
            Point(startX - 2, startY)
        )
        direction = Direction.RIGHT
        nextDirection = Direction.RIGHT
        score = 0
        state = GameState.READY
        spawnFood()
    }

    fun start() {
        if (state == GameState.READY || state == GameState.GAME_OVER) {
            if (state == GameState.GAME_OVER) {
                reset()
            }
            state = GameState.PLAYING
        }
    }

    fun setDirection(newDirection: Direction) {
        // Prevent 180-degree turns
        val opposite = when (direction) {
            Direction.UP -> Direction.DOWN
            Direction.DOWN -> Direction.UP
            Direction.LEFT -> Direction.RIGHT
            Direction.RIGHT -> Direction.LEFT
        }
        if (newDirection != opposite) {
            nextDirection = newDirection
        }
    }

    fun update(): Boolean {
        if (state != GameState.PLAYING) return false

        direction = nextDirection

        // Calculate new head position
        val head = snake.first()
        val newHead = when (direction) {
            Direction.UP -> Point(head.x, head.y - 1)
            Direction.DOWN -> Point(head.x, head.y + 1)
            Direction.LEFT -> Point(head.x - 1, head.y)
            Direction.RIGHT -> Point(head.x + 1, head.y)
        }

        // Check wall collision
        if (newHead.x < 0 || newHead.x >= gridWidth ||
            newHead.y < 0 || newHead.y >= gridHeight) {
            gameOver()
            return false
        }

        // Check self collision (exclude tail since it will move)
        if (snake.dropLast(1).contains(newHead)) {
            gameOver()
            return false
        }

        // Move snake
        snake.add(0, newHead)

        // Check food collision
        if (newHead == food) {
            score += 10
            // Increase speed slightly with each food eaten
            if (gameSpeed > 80) {
                gameSpeed -= 2
            }
            spawnFood()
        } else {
            // Remove tail if no food eaten
            snake.removeAt(snake.size - 1)
        }

        return true
    }

    private fun spawnFood() {
        var newFood: Point
        do {
            newFood = Point(
                Random.nextInt(gridWidth),
                Random.nextInt(gridHeight)
            )
        } while (snake.contains(newFood))
        food = newFood
    }

    private fun gameOver() {
        state = GameState.GAME_OVER
        if (score > highScore) {
            highScore = score
            onHighScoreChanged?.invoke(highScore)
        }
    }

    fun getGameSpeed(): Long = gameSpeed
}
