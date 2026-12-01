
package com.gamex.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout

class GameXInputMethodService : InputMethodService() {

    private lateinit var keyboard: LinearLayout
    private var shiftEnabled = false

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onCreateInputView(): View {
        keyboard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(12, 12, 24))
            setPadding(dp(6), dp(8), dp(6), dp(8))
        }
        renderKeyboard()
        return keyboard
    }

    private fun renderKeyboard() {
        keyboard.removeAllViews()

        if (KeyboardEngine.currentMode == KeyboardMode.LETTERS) {
            addRow(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"), 64)
        }

        KeyboardEngine.getRows().forEach { keys ->
            addRow(keys, 72)
        }
    }

    private fun addRow(keys: List<String>, keyHeight: Int) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        keys.forEach { key ->
            val displayKey = if (key.length == 1 && key[0].isLetter()) {
                if (shiftEnabled) key.uppercase() else key.lowercase()
            } else key

            val button = Button(this).apply {
                text = displayKey
                textSize = if (key.length == 1 && key[0].isDigit()) 18f else 20f
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.rgb(35, 35, 65))
                typeface = Typeface.DEFAULT_BOLD
                isAllCaps = false
                setPadding(0, 0, 0, 0)
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    dp(keyHeight),
                    if (key == KeyboardLayout.KEY_SPACE) 4f else 1f
                ).apply {
                    setMargins(dp(2), dp(2), dp(2), dp(2))
                }
                setOnClickListener { handleKey(key) }
            }
            row.addView(button)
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
                shiftEnabled = !shiftEnabled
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
                            if (shiftEnabled) key.uppercase() else key.lowercase()
                        } else key
                        connection.commitText(output, 1)
                        if (shiftEnabled && key.length == 1 && key[0].isLetter()) {
                            shiftEnabled = false
                            renderKeyboard()
                        }
                    }
                }
            }
        }
    }
}
