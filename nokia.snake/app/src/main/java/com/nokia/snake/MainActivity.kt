package com.nokia.snake

import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var gameView: SnakeGameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Hide system UI for immersive experience
        hideSystemUI()

        gameView = findViewById(R.id.gameView)

        // Set up D-pad buttons with touch listeners for responsive controls
        setupDpadButton(findViewById(R.id.btnUp), Direction.UP)
        setupDpadButton(findViewById(R.id.btnDown), Direction.DOWN)
        setupDpadButton(findViewById(R.id.btnLeft), Direction.LEFT)
        setupDpadButton(findViewById(R.id.btnRight), Direction.RIGHT)
    }

    private fun setupDpadButton(button: Button, direction: Direction) {
        button.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    gameView.setDirection(direction)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    view.performClick()
                    true
                }
                else -> false
            }
        }
    }

    private fun hideSystemUI() {
        window.insetsController?.let { controller ->
            controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
            controller.systemBarsBehavior =
                WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onResume() {
        super.onResume()
        gameView.resume()
        hideSystemUI()
    }

    override fun onPause() {
        super.onPause()
        gameView.pause()
    }
}
