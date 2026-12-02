
package com.gamex.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

class GameXInputMethodService : InputMethodService() {

    private lateinit var keyboard: LinearLayout
    private var shiftEnabled = false
    private var capsLockEnabled = false
    private var lastShiftTapTime = 0L

    private val deleteHandler = Handler(Looper.getMainLooper())
    private var deleteRepeating = false

    private val deleteRunnable = object : Runnable {
        override fun run() {
            if (deleteRepeating) {
                currentInputConnection?.deleteSurroundingText(1, 0)
                deleteHandler.postDelayed(this, 60)
            }
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onCreateInputView(): View {
        keyboard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(12, 12, 24))
            setPadding(dp(4), dp(6), dp(4), dp(6))
        }
        renderKeyboard()
        return keyboard
    }

    private fun renderKeyboard() {
        keyboard.removeAllViews()

        if (KeyboardEngine.currentMode == KeyboardMode.LETTERS) {
            addRow(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"), 61)
        }

        KeyboardEngine.getRows().forEach { keys ->
            addRow(keys, 73)
        }
    }

    private fun addRow(keys: List<String>, keyHeight: Int) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        keys.forEach { key ->
            val displayKey = if (key.length == 1 && key[0].isLetter()) {
                if (capsLockEnabled || shiftEnabled) key.uppercase() else key.lowercase()
            } else key

            val keyView = TextView(this).apply {
                text = displayKey
                textSize = if (key.length == 1 && key[0].isDigit()) 30f else 33f
                setTextColor(Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                includeFontPadding = false
                minHeight = 0
                minWidth = 0
                setPadding(dp(2), dp(2), dp(2), dp(2))

                background = GradientDrawable().apply {
                    val keyColor = if (key == "⇧" && (shiftEnabled || capsLockEnabled)) {
                        Color.rgb(85, 85, 150)
                    } else {
                        Color.rgb(35, 35, 65)
                    }
                    setColor(keyColor)
                    cornerRadius = dp(12).toFloat()
                }

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    dp(keyHeight),
                    if (key == KeyboardLayout.KEY_SPACE) 4f else 1f
                ).apply {
                    setMargins(dp(2), dp(3), dp(2), dp(3))
                }

                if (key == KeyboardLayout.KEY_DELETE) {
                    setOnTouchListener { _, event ->
                        when (event.action) {
                            MotionEvent.ACTION_DOWN -> {
                                deleteRepeating = false
                                deleteHandler.removeCallbacks(deleteRunnable)
                                deleteHandler.postDelayed({
                                    deleteRepeating = true
                                    deleteRunnable.run()
                                }, 350)
                                true
                            }

                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                val wasRepeating = deleteRepeating
                                deleteRepeating = false
                                deleteHandler.removeCallbacks(deleteRunnable)
                                if (!wasRepeating && event.action == MotionEvent.ACTION_UP) {
                                    currentInputConnection?.deleteSurroundingText(1, 0)
                                }
                                true
                            }

                            else -> true
                        }
                    }
                } else {
                    setOnClickListener { handleKey(key) }
                }
            }

            row.addView(keyView)
        }

        keyboard.addView(
            row,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
    }

    private fun handleKey(key: String) {
        if (KeyboardEngine.handleLayoutKey(key)) {
            shiftEnabled = false
            renderKeyboard()
            return
        }

        when (key) {
            "⇧" -> {
                val currentTime = System.currentTimeMillis()

                if (currentTime - lastShiftTapTime < 400) {
                    capsLockEnabled = !capsLockEnabled
                    shiftEnabled = false
                } else {
                    if (capsLockEnabled) {
                        capsLockEnabled = false
                        shiftEnabled = false
                    } else {
                        shiftEnabled = true
                    }
                }

                lastShiftTapTime = currentTime
                renderKeyboard()
            }

            else -> {
                val connection = currentInputConnection ?: return

                when (key) {
                    KeyboardLayout.KEY_DELETE ->
                        connection.deleteSurroundingText(1, 0)

                    KeyboardLayout.KEY_ENTER ->
                        connection.commitText("\n", 1)

                    KeyboardLayout.KEY_SPACE ->
                        connection.commitText(" ", 1)

                    else -> {
                        val output = if (key.length == 1 && key[0].isLetter()) {
                            if (capsLockEnabled || shiftEnabled) key.uppercase() else key.lowercase()
                        } else key

                        connection.commitText(output, 1)

                        if (shiftEnabled && !capsLockEnabled &&
                            key.length == 1 && key[0].isLetter()
                        ) {
                            shiftEnabled = false
                            renderKeyboard()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        deleteRepeating = false
        deleteHandler.removeCallbacks(deleteRunnable)
        super.onDestroy()
    }
}
