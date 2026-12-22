package com.liquidglass.keyboard

/**
 * Conservative offline cleanup for speech transcripts.
 * It fixes spacing and punctuation only; it does not invent or rewrite meaning.
 */
object VoiceTextFormatter {
    fun normalize(input: String): String {
        var text = input
            .replace(Regex("[\\t\\n\\r ]+"), " ")
            .replace(Regex(" +([،؛؟.!,:])"), "$1")
            .replace(Regex("([،؛؟.!,:])(?=\\S)"), "$1 ")
            .trim()
        if (text.isEmpty()) return text
        text = text.replace(Regex("([.!؟?]){2,}"), "$1")
        val first = text.first()
        if (first in 'a'..'z') text = first.uppercaseChar() + text.substring(1)
        if (text.last() !in listOf('.', '!', '?', '؟', '。')) {
            text += if (text.any { it in 'ء'..'ي' }) "。" else "."
        }
        return text
    }
}
