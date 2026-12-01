
package com.gamex.keyboard

enum class KeyboardMode {
    LETTERS,
    NUMBERS,
    SYMBOLS
}

object KeyboardEngine {

    var currentMode = KeyboardMode.LETTERS
        private set

    fun getRows(): List<List<String>> {
        return when (currentMode) {
            KeyboardMode.LETTERS -> KeyboardLayout.letterRows
            KeyboardMode.NUMBERS -> NumberLayout.rows
            KeyboardMode.SYMBOLS -> SymbolLayout.rows
        }
    }

    fun switchToLetters() {
        currentMode = KeyboardMode.LETTERS
    }

    fun switchToNumbers() {
        currentMode = KeyboardMode.NUMBERS
    }

    fun switchToSymbols() {
        currentMode = KeyboardMode.SYMBOLS
    }

    fun handleLayoutKey(key: String): Boolean {
        when (key) {
            KeyboardLayout.KEY_NUMBERS -> switchToNumbers()
            NumberLayout.KEY_SYMBOLS -> switchToSymbols()
            SymbolLayout.KEY_NUMBERS -> switchToNumbers()
            NumberLayout.KEY_ABC -> switchToLetters()
            SymbolLayout.KEY_ABC -> switchToLetters()
            KeyboardLayout.KEY_LANGUAGE -> switchToLetters()
            else -> return false
        }
        return true
    }
}
