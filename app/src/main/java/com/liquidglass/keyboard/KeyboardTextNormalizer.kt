package com.liquidglass.keyboard

/**
 * One normalization contract for live suggestions and dictionary indexing.
 * Keeping both sides identical is essential for Arabic prefixes containing
 * hamza variants, diacritics, tatweel, or alif maqsurah.
 */
internal object KeyboardTextNormalizer {
    fun normalize(value: String): String = value.trim()
        .lowercase()
        .replace(Regex("[ًٌٍَُِّْـ]"), "")
        .replace(Regex("[أإآٱ]"), "ا")
        .replace('ى', 'ي')
}
