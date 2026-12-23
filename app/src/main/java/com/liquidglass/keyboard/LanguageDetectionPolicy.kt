package com.liquidglass.keyboard

/** A language candidate returned by the on-device ML Kit language identifier. */
data class LanguageDetectionCandidate(
    val languageTag: String,
    val confidence: Float
)

/**
 * Conservative automatic layout switching. It only accepts completed words,
 * requires a strong result, and never selects a language the user disabled.
 */
object LanguageDetectionPolicy {
    const val MIN_WORD_LENGTH = 4
    const val MIN_CONFIDENCE = 0.80f
    const val MIN_CONFIDENCE_MARGIN = 0.15f

    fun completedWord(textBeforeCursor: String): String? {
        val boundary = textBeforeCursor.lastOrNull() ?: return null
        if (!boundary.isWhitespace() && boundary !in ".,;:!?؟،؛") return null
        val word = textBeforeCursor.dropLast(1)
            .takeLastWhile { Character.isLetter(it) || Character.getType(it) == Character.NON_SPACING_MARK.toInt() || Character.getType(it) == Character.COMBINING_SPACING_MARK.toInt() }
        return word.takeIf { it.length >= MIN_WORD_LENGTH }
    }

    fun targetLanguageId(
        candidates: List<LanguageDetectionCandidate>,
        word: String,
        enabledIds: List<String>,
        currentId: String,
        catalog: List<KeyboardLanguage>
    ): String? {
        if (word.length < MIN_WORD_LENGTH || enabledIds.isEmpty()) return null

        val rankedByBaseLanguage = candidates
            .filter {
                it.languageTag.isNotBlank() &&
                    it.languageTag != "und" &&
                    it.confidence in 0f..1f
            }
            .groupBy { it.languageTag.substringBefore('-').substringBefore('_').lowercase() }
            .mapNotNull { (base, options) ->
                options.maxByOrNull { it.confidence }?.let { base to it.confidence }
            }
            .sortedByDescending { it.second }

        val best = rankedByBaseLanguage.firstOrNull() ?: return null
        if (best.second < MIN_CONFIDENCE) return null
        val second = rankedByBaseLanguage.getOrNull(1)
        if (second != null && best.second - second.second < MIN_CONFIDENCE_MARGIN) return null

        val matchingEnabled = enabledIds.mapNotNull { id ->
            catalog.firstOrNull { it.id == id }?.takeIf {
                it.localeTag.substringBefore('-').substringBefore('_').lowercase() == best.first
            }?.id
        }
        if (matchingEnabled.isEmpty()) return null

        val current = catalog.firstOrNull { it.id == currentId }
        val currentBase = current?.localeTag
            ?.substringBefore('-')
            ?.substringBefore('_')
            ?.lowercase()
        if (currentBase == best.first && currentId in matchingEnabled) return currentId

        return matchingEnabled.first()
    }
}
