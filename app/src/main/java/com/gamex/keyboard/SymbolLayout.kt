package com.gamex.keyboard

object SymbolLayout {

    val rows = listOf(
        listOf("~", "`", "|", "•", "√", "π", "÷", "×", "¶", "∆"),
        listOf("£", "€", "¥", "¢", "^", "°", "=", "{", "}", "_"),
        listOf("ABC", "<", ">", "[", "]", "⌫"),
        listOf("123", ",", "Space", ".", "↵")
    )

    const val KEY_ABC = "ABC"
    const val KEY_NUMBERS = "123"
    const val KEY_DELETE = "⌫"
    const val KEY_SPACE = "Space"
    const val KEY_ENTER = "↵"
}
