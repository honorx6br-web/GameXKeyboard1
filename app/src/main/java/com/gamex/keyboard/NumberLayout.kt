
package com.gamex.keyboard

object NumberLayout {

    val rows = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("@", "#", "$", "%", "&", "-", "+", "(", ")", "/"),
        listOf("ABC", "*", "\\", "\"", ":", ";", "!", "?", "⌫"),
        listOf("#+=", "=", ",", "Space", ".", "↵")
    )

    const val KEY_ABC = "ABC"
    const val KEY_SYMBOLS = "#+="
    const val KEY_DELETE = "⌫"
    const val KEY_SPACE = "Space"
    const val KEY_ENTER = "↵"
}
