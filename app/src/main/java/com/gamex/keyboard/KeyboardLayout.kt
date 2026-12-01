package com.gamex.keyboard

object KeyboardLayout {

    val letterRows = listOf(
        listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
        listOf("A", "S", "D", "F", "G", "H", "J", "K", "L"),
        listOf("⇧", "Z", "X", "C", "V", "B", "N", "M", "⌫"),
        listOf("?123", ",", "English", "Space", ".", "↵")
    )

    const val KEY_SHIFT = "⇧"
    const val KEY_DELETE = "⌫"
    const val KEY_ENTER = "↵"
    const val KEY_SPACE = "Space"
    const val KEY_LANGUAGE = "English"
    const val KEY_NUMBERS = "?123"
}
