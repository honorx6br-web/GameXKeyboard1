package com.gamex.keyboard

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun makeButton(label: String): Button {
        return Button(this).apply {
            text = label
            textSize = 16f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(35, 65, 120))
            isAllCaps = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
            ).apply {
                bottomMargin = dp(10)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(18), dp(24), dp(18), dp(24))
            setBackgroundColor(Color.rgb(10, 10, 22))
        }

        val title = TextView(this).apply {
            text = "GameX Keyboard"
            textSize = 28f
            setTextColor(Color.rgb(0, 220, 255))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(8))
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Keyboard Setup & Playground"
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(20))
        }
        root.addView(subtitle)

        val enableButton = makeButton("Enable Keyboard")
        enableButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        root.addView(enableButton)

        val switchButton = makeButton("Switch Keyboard")
        switchButton.setOnClickListener {
            val manager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            manager.showInputMethodPicker()
        }
        root.addView(switchButton)

        val playgroundTitle = TextView(this).apply {
            text = "Keyboard Playground"
            textSize = 20f
            setTextColor(Color.rgb(170, 100, 255))
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
        }
        root.addView(playgroundTitle)

        val testInput = EditText(this).apply {
            hint = "Tap here and type to test GameX Keyboard"
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setBackgroundColor(Color.rgb(28, 28, 45))
            gravity = Gravity.TOP
            minLines = 4
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        root.addView(
            testInput,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(150)
            )
        )

        val status = TextView(this).apply {
            text = "Playground Ready"
            textSize = 14f
            setTextColor(Color.rgb(0, 220, 255))
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, 0)
        }
        root.addView(status)

        val scroll = ScrollView(this).apply {
            addView(root)
        }
        setContentView(scroll)
    }
}
