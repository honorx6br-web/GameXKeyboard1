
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
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class GameXInputMethodService : InputMethodService() {

    private lateinit var keyboard: LinearLayout
    private lateinit var suggestionBar: LinearLayout
    private lateinit var clipboardHistory: ClipboardHistory
    private lateinit var rgbLighting: RgbLighting

    private val rgbKeyViews = mutableListOf<TextView>()
    private val rgbKeyPositions = mutableListOf<Pair<Int, Int>>()
    private val rgbWaveColors = mutableMapOf<Int, Int>()

    private var rgbRowIndex = 0
    private var rgbColor = Color.CYAN

    private var shiftEnabled = false
    private var capsLockEnabled = false
    private var lastShiftTapTime = 0L

    private val deleteHandler = Handler(Looper.getMainLooper())
    private var deleteLongPressStarted = false

    private val deleteRunnable = object : Runnable {
        override fun run() {
            if (deleteLongPressStarted) {
                deleteOne()
                deleteHandler.postDelayed(this, 60)
            }
        }
    }

    private val deleteStartRunnable = Runnable {
        deleteLongPressStarted = true
        deleteOne()
        deleteHandler.postDelayed(deleteRunnable, 60)
    }

    private fun ensureClipboardHistory() {
        if (!::clipboardHistory.isInitialized) {
            clipboardHistory = ClipboardHistory(this)
        }
    }

    private fun ensureRgbLighting() {
        if (!::rgbLighting.isInitialized) {

            rgbLighting = RgbLighting { color ->
                rgbColor = color
                updateRgbKeys()
            }

            rgbLighting.setWaveCallback { colors ->
                rgbWaveColors.clear()
                rgbWaveColors.putAll(colors)
                updateRgbKeys()
            }

            rgbLighting.setEffect(RgbEffect.MIXED)
            rgbLighting.start()
        }
    }

    private fun triggerRgbWave(keyView: TextView) {
        if (!::rgbLighting.isInitialized) return
        if (!rgbLighting.isTapWaveEnabled()) return

        val keyIndex = rgbKeyViews.indexOf(keyView)

        if (keyIndex < 0) return

        rgbLighting.triggerTapWave(
            keyIndex,
            rgbKeyPositions
        )
    }

    private fun deleteOne() {
        val connection = currentInputConnection ?: return
        val selectedText = connection.getSelectedText(0)

        if (!selectedText.isNullOrEmpty()) {
            connection.commitText("", 1)
        } else {
            connection.deleteSurroundingText(1, 0)
        }

        refreshSuggestions()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onCreateInputView(): View {
        ensureClipboardHistory()
        ensureRgbLighting()

        keyboard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(12, 12, 24))
            setPadding(dp(3), 0, dp(3), 0)
        }

        renderKeyboard()
        return keyboard
    }

    override fun onStartInputView(info: EditorInfo, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        ensureClipboardHistory()
        ensureRgbLighting()
        clipboardHistory.startMonitoring()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        if (::clipboardHistory.isInitialized) {
            clipboardHistory.stopMonitoring()
        }
        super.onFinishInputView(finishingInput)
    }

    private fun renderKeyboard() {
        if (::rgbLighting.isInitialized) {
            rgbLighting.stopTapWave()
        }

        keyboard.removeAllViews()
        rgbKeyViews.clear()
        rgbKeyPositions.clear()
        rgbWaveColors.clear()

        rgbRowIndex = 0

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

        refreshSuggestions()
    }

    private fun showClipboardPanel() {
        ensureClipboardHistory()

        rgbLighting.stopTapWave()

        keyboard.removeAllViews()
        rgbKeyViews.clear()
        rgbKeyPositions.clear()
        rgbWaveColors.clear()

        val clipboardView = ClipboardLayout.create(
            context = this,
            items = clipboardHistory.getItems(),
            onPaste = { text ->
                val connection = currentInputConnection
                if (connection != null) {
                    connection.commitText(text, 1)
                    renderKeyboard()
                }
            },
            onPin = { text ->
                clipboardHistory.togglePin(text)
                showClipboardPanel()
            },
            onDelete = { text ->
                clipboardHistory.delete(text)
                showClipboardPanel()
            },
            onClear = {
                clipboardHistory.clearUnpinned()
                showClipboardPanel()
            },
            onClose = {
                renderKeyboard()
            }
        )

        keyboard.addView(
            clipboardView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    private fun showRgbPanel() {
        ensureRgbLighting()

        rgbLighting.stopTapWave()

        keyboard.removeAllViews()
        rgbKeyViews.clear()
        rgbKeyPositions.clear()
        rgbWaveColors.clear()

        val rgbView = RgbControls.create(
            context = this,
            lighting = rgbLighting,
            onClose = {
                renderKeyboard()
            }
        )

        keyboard.addView(
            rgbView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    private fun updateRgbKeys() {
        if (!::keyboard.isInitialized) return

        rgbKeyViews.forEachIndexed { index, keyView ->

            val activeShift = keyView.tag as? Boolean ?: false

            val baseColor = if (activeShift) {
                Color.rgb(85, 85, 150)
            } else {
                Color.rgb(35, 35, 65)
            }

            val waveColor = rgbWaveColors[index]

            val fillColor = if (waveColor != null) {
                blendColors(baseColor, waveColor, 0.35f)
            } else {
                baseColor
            }

            keyView.background = GradientDrawable().apply {
                setColor(fillColor)
                cornerRadius = dp(8).toFloat()

                setStroke(
                    if (waveColor != null) dp(3) else dp(2),
                    waveColor ?: rgbColor
                )
            }
        }
    }

    private fun blendColors(
        baseColor: Int,
        waveColor: Int,
        amount: Float
    ): Int {

        val red = (
            Color.red(baseColor) * (1f - amount) +
            Color.red(waveColor) * amount
        ).toInt()

        val green = (
            Color.green(baseColor) * (1f - amount) +
            Color.green(waveColor) * amount
        ).toInt()

        val blue = (
            Color.blue(baseColor) * (1f - amount) +
            Color.blue(waveColor) * amount
        ).toInt()

        return Color.rgb(red, green, blue)
    }

    private fun addSuggestionBar() {
        suggestionBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.rgb(18, 18, 32))
            setPadding(dp(5), 0, dp(5), 0)
        }

        keyboard.addView(
            suggestionBar,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(59)
            )
        )
    }

    private fun refreshSuggestions() {
        if (!::suggestionBar.isInitialized) return

        suggestionBar.removeAllViews()

        val word = getCurrentWord()

        val suggestions = if (word.isNotEmpty()) {
            SuggestionEngine.suggest(word, 3)
        } else {
            emptyList()
        }

        if (suggestions.isEmpty()) {
            val placeholder = TextView(this).apply {
                text = "Suggestions"
                textSize = 14f
                setTextColor(Color.LTGRAY)
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(8), 0, dp(8), 0)
            }

            suggestionBar.addView(
                placeholder,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )

            return
        }

        suggestions.forEach { suggestion ->
            val suggestionView = TextView(this).apply {
                text = suggestion
                textSize = 16f
                setTextColor(Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setPadding(dp(12), 0, dp(12), 0)

                setOnClickListener {
                    replaceCurrentWord(suggestion)
                }
            }

            suggestionBar.addView(
                suggestionView,
                LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    1f
                )
            )
        }
    }

    private fun getCurrentWord(): String {
        val connection = currentInputConnection ?: return ""

        val beforeCursor = connection.getTextBeforeCursor(50, 0)?.toString()
            ?: return ""

        return Regex("[A-Za-z]+$")
            .find(beforeCursor)
            ?.value ?: ""
    }

    private fun replaceCurrentWord(replacement: String) {
        val connection = currentInputConnection ?: return
        val currentWord = getCurrentWord()

        if (currentWord.isEmpty()) return

        val finalWord = if (currentWord.first().isUpperCase()) {
            replacement.replaceFirstChar { it.uppercase() }
        } else {
            replacement
        }

        connection.deleteSurroundingText(currentWord.length, 0)
        connection.commitText(finalWord, 1)

        refreshSuggestions()
    }

    private fun addToolbar() {
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.rgb(22, 22, 38))
            setPadding(dp(6), 0, dp(6), 0)
        }

        val title = TextView(this).apply {
            text = "GameX Keyboard"
            textSize = 15f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val clipboardButton = TextView(this).apply {
            text = "📋"
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)

            background = GradientDrawable().apply {
                setColor(Color.rgb(45, 45, 78))
                cornerRadius = dp(8).toFloat()
            }

            setOnClickListener {
                showClipboardPanel()
            }
        }

        val rgbButton = TextView(this).apply {
            text = "🌈"
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)

            background = GradientDrawable().apply {
                setColor(Color.rgb(45, 45, 78))
                cornerRadius = dp(8).toFloat()
            }

            setOnClickListener {
                showRgbPanel()
            }
        }

        toolbar.addView(
            title,
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.MATCH_PARENT,
                1f
            )
        )

        toolbar.addView(
            clipboardButton,
            LinearLayout.LayoutParams(
                dp(48),
                dp(43)
            ).apply {
                marginEnd = dp(5)
            }
        )

        toolbar.addView(
            rgbButton,
            LinearLayout.LayoutParams(
                dp(48),
                dp(43)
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

        val currentRowIndex = rgbRowIndex

        keys.forEachIndexed { columnIndex, key ->

            val displayKey = if (key.length == 1 && key[0].isLetter()) {
                if (capsLockEnabled || shiftEnabled) key.uppercase()
                else key.lowercase()
            } else key

            val keyView = TextView(this).apply {

                text = displayKey

                textSize = if (
                    key.length == 1 && key[0].isDigit()
                ) 29f else 28f

                setTextColor(Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                includeFontPadding = false
                minHeight = 0
                minWidth = 0

                setPadding(dp(1), dp(1), dp(1), dp(1))

                val activeShift = key == "⇧" &&
                    (shiftEnabled || capsLockEnabled)

                tag = activeShift

                background = GradientDrawable().apply {
                    setColor(
                        if (activeShift) Color.rgb(85, 85, 150)
                        else Color.rgb(35, 35, 65)
                    )

                    cornerRadius = dp(8).toFloat()
                    setStroke(dp(2), rgbColor)
                }

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    dp(64),
                    keyWeight(key)
                ).apply {
                    setMargins(dp(2), dp(3), dp(2), dp(3))
                }

                if (key == KeyboardLayout.KEY_DELETE) {

                    setOnTouchListener { view, event ->

                        when (event.action) {

                            MotionEvent.ACTION_DOWN -> {

                                triggerRgbWave(view as TextView)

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

                                if (
                                    !deleteLongPressStarted &&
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
                        triggerRgbWave(this)
                        handleKey(key)
                    }
                }
            }

            rgbKeyViews.add(keyView)
            rgbKeyPositions.add(
                Pair(currentRowIndex, columnIndex)
            )

            row.addView(keyView)
        }

        rgbRowIndex++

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

                    KeyboardLayout.KEY_DELETE -> deleteOne()

                    KeyboardLayout.KEY_ENTER -> {
                        connection.commitText("\n", 1)
                        refreshSuggestions()
                    }

                    KeyboardLayout.KEY_SPACE -> {
                        connection.commitText(" ", 1)
                        refreshSuggestions()
                    }

                    else -> {

                        val output = if (
                            key.length == 1 && key[0].isLetter()
                        ) {
                            if (capsLockEnabled || shiftEnabled) key.uppercase()
                            else key.lowercase()
                        } else key

                        connection.commitText(output, 1)

                        if (
                            shiftEnabled &&
                            !capsLockEnabled &&
                            key.length == 1 &&
                            key[0].isLetter()
                        ) {
                            shiftEnabled = false
                            renderKeyboard()
                        } else {
                            refreshSuggestions()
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

        if (::clipboardHistory.isInitialized) {
            clipboardHistory.stopMonitoring()
        }

        if (::rgbLighting.isInitialized) {
            rgbLighting.release()
        }

        super.onDestroy()
    }
}
