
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
    private var deleteLongPressStarted = false

    private fun deleteOne() {
        val connection = currentInputConnection ?: return
        val selectedText = connection.getSelectedText(0)

        if (!selectedText.isNullOrEmpty()) {
            connection.commitText("", 1)
        } else {
            connection.deleteSurroundingText(1, 0)
        }
    }

    private val deleteStartRunnable = Runnable {
        deleteLongPressStarted = true
        deleteOne()
        deleteHandler.postDelayed(deleteRunnable, 60)
    }

    private val deleteRunnable = object : Runnable {
        override fun run() {
            if (deleteLongPressStarted) {
                deleteOne()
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
            setPadding(dp(3), 0, dp(3), 0)
        }

        renderKeyboard()
        return keyboard
    }

    private fun renderKeyboard() {
        keyboard.removeAllViews()

        addSuggestionBar()
        addToolbar()

        if (KeyboardEngine.currentMode == KeyboardMode.LETTERS) {
            addRow(
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
                73
            )
        }

        KeyboardEngine.getRows().forEach { keys ->
            addRow(keys, 73)
        }
    }

    private fun addSuggestionBar() {
        val bar = TextView(this).apply {
            text = "Suggestions"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), 0, dp(10), 0)
            setBackgroundColor(Color.rgb(18, 18, 32))
        }

        keyboard.addView(
            bar,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(59)
            )
        )
    }

    private fun addToolbar() {
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(22, 22, 38))
        }

        val title = TextView(this).apply {
            text = "GameX Keyboard"
            textSize = 15f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        toolbar.addView(
            title,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        keyboard.addView(
            toolbar,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(57)
            )
        )
    }

    private fun keyWeight(key: String): Float {
        return when (key) {
            KeyboardLayout.KEY_SPACE -> 4f
            KeyboardLayout.KEY_DELETE, KeyboardLayout.KEY_ENTER, "⇧" -> 1.5f
            else -> 1f
        }
    }

    private fun addRow(keys: List<String>, rowHeight: Int) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        keys.forEach { key ->
            val displayKey = if (key.length == 1 && key[0].isLetter()) {
                if (capsLockEnabled || shiftEnabled) key.uppercase()
                else key.lowercase()
            } else key

            val keyView = TextView(this).apply {
                text = displayKey
                textSize = if (key.length == 1 && key[0].isDigit()) 29f else 28f
                setTextColor(Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                includeFontPadding = false
                minHeight = 0
                minWidth = 0
                setPadding(dp(1), dp(1), dp(1), dp(1))

                background = GradientDrawable().apply {
                    val activeShift = key == "⇧" &&
                        (shiftEnabled || capsLockEnabled)

                    setColor(
                        if (activeShift) Color.rgb(85, 85, 150)
                        else Color.rgb(35, 35, 65)
                    )

                    cornerRadius = dp(8).toFloat()
                }

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    dp(64),
                    keyWeight(key)
                ).apply {
                    setMargins(dp(2), dp(3), dp(2), dp(3))
                }

                if (key == KeyboardLayout.KEY_DELETE) {
                    setOnTouchListener { _, event ->
                        when (event.action) {
                            MotionEvent.ACTION_DOWN -> {
                                deleteLongPressStarted = false
                                deleteHandler.removeCallbacks(deleteStartRunnable)
                                deleteHandler.removeCallbacks(deleteRunnable)

                                deleteHandler.postDelayed(
                                    deleteStartRunnable,
                                    350
                                )
                                true
                            }

                            MotionEvent.ACTION_UP,
                            MotionEvent.ACTION_CANCEL -> {
                                deleteHandler.removeCallbacks(deleteStartRunnable)
                                deleteHandler.removeCallbacks(deleteRunnable)

                                if (!deleteLongPressStarted &&
                                    event.action == MotionEvent.ACTION_UP
                                ) {
                                    deleteOne()
                                }

                                deleteLongPressStarted = false
                                true
                            }

                            else -> true
                        }
                    }
                } else {
                    setOnClickListener {
                        handleKey(key)
                    }
                }
            }

            row.addView(keyView)
        }

        keyboard.addView(
            row,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(rowHeight)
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
                        deleteOne()

                    KeyboardLayout.KEY_ENTER ->
                        connection.commitText("\n", 1)

                    KeyboardLayout.KEY_SPACE ->
                        connection.commitText(" ", 1)

                    else -> {
                        val output = if (
                            key.length == 1 && key[0].isLetter()
                        ) {
                            if (capsLockEnabled || shiftEnabled) key.uppercase()
                            else key.lowercase()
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
        deleteLongPressStarted = false
        deleteHandler.removeCallbacks(deleteStartRunnable)
        deleteHandler.removeCallbacks(deleteRunnable)
        super.onDestroy()
    }
}
