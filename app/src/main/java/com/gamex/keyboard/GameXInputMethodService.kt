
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

    override fun onCreateInputView(): View {
        val keyboard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(12, 12, 24))
            setPadding(6, 10, 6, 10)
        }

        val rows = listOf(
            listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
            listOf("A", "S", "D", "F", "G", "H", "J", "K", "L"),
            listOf("⇧", "Z", "X", "C", "V", "B", "N", "M", "⌫"),
            listOf("?123", ",", "English", "Space", ".", "↵")
        )

        rows.forEach { keys ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            keys.forEach { key ->
                val button = Button(this).apply {
                    text = key
                    textSize = 15f
                    setTextColor(Color.WHITE)
                    setBackgroundColor(Color.rgb(35, 35, 65))
                    typeface = Typeface.DEFAULT_BOLD
                    isAllCaps = false
                    setPadding(0, 0, 0, 0)
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        54,
                        if (key == "Space") 4f else 1f
                    ).apply {
                        setMargins(2, 3, 2, 3)
                    }
                    setOnClickListener {
                        val connection = currentInputConnection
                        when (key) {
                            "⌫" -> connection?.deleteSurroundingText(1, 0)
                            "↵" -> connection?.commitText("\n", 1)
                            "Space" -> connection?.commitText(" ", 1)
                            "⇧", "?123", "English" -> Unit
                            else -> connection?.commitText(key, 1)
                        }
                    }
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

        return keyboard
    }
}
