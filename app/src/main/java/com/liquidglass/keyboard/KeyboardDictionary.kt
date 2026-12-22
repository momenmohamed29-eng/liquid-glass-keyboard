package com.liquidglass.keyboard

import android.content.Context

/**
 * Small in-memory prefix index over the licensed offline frequency lists packaged
 * under assets/dictionary. The source lists are ordered by corpus frequency.
 */
object KeyboardDictionary {
    private data class Index(
        val byFirstLetter: Map<Char, List<String>>,
        val byFirstTwoLetters: Map<String, List<String>>
    )

    @Volatile private var arabicIndex: Index? = null
    @Volatile private var englishIndex: Index? = null

    fun completions(context: Context, prefix: String, isArabic: Boolean): List<String> {
        val normalizedPrefix = normalize(prefix)
        if (normalizedPrefix.isEmpty()) return emptyList()
        val index = if (isArabic) {
            arabicIndex ?: synchronized(this) {
                arabicIndex ?: load(context, "dictionary/ar_words.txt").also { arabicIndex = it }
            }
        } else {
            englishIndex ?: synchronized(this) {
                englishIndex ?: load(context, "dictionary/en_words.txt").also { englishIndex = it }
            }
        }
        val candidates = if (normalizedPrefix.length >= 2) {
            index.byFirstTwoLetters[normalizedPrefix.take(2)].orEmpty()
        } else {
            index.byFirstLetter[normalizedPrefix.first()].orEmpty()
        }
        return candidates.asSequence()
            .filter { normalize(it).startsWith(normalizedPrefix) && normalize(it) != normalizedPrefix }
            .take(3)
            .toList()
    }

    private fun load(context: Context, assetPath: String): Index {
        val words = runCatching {
            context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.filter { it.isNotBlank() }.toList()
            }
        }.getOrDefault(emptyList())

        val first = mutableMapOf<Char, MutableList<String>>()
        val firstTwo = mutableMapOf<String, MutableList<String>>()
        words.forEach { word ->
            val normalized = normalize(word)
            if (normalized.isNotEmpty()) {
                first.getOrPut(normalized.first()) { mutableListOf() }.add(word)
                if (normalized.length >= 2) {
                    firstTwo.getOrPut(normalized.take(2)) { mutableListOf() }.add(word)
                }
            }
        }
        return Index(first, firstTwo)
    }

    private fun normalize(value: String): String = value.trim()
        .lowercase()
        .replace(Regex("[ًٌٍَُِّْـ]"), "")
}
