package com.liquidglass.keyboard

/**
 * Immutable symbol-page definitions used by the IME.
 *
 * Keeping layout data outside the service makes it independently reviewable
 * and prevents UI/service lifecycle changes from accidentally altering symbols.
 */
internal object KeyboardSymbolLayouts {
    val primary: List<List<String>> = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("@", "#", "$", "%", "&", "-", "+", "(", ")", "/"),
        listOf("*", "✓", "×", "÷", "=", "!", "?", ":", ";", ",")
    )

    val secondary: List<List<String>> = listOf(
        listOf("[", "]", "{", "}", "<", ">", "€", "£", "¥", "¢"),
        listOf("_", "\\", "|", "~", "^", "°", "√", "π", "•", "…"),
        listOf("،", "؛", "؟", "٪", "٫", "٬", "ـ", "ء", "ؤ", "ئ")
    )
}
