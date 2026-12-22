package com.liquidglass.keyboard

/**
 * Explicit, low-risk Arabic hamza/alif spelling corrections.
 * Ambiguous forms are intentionally left unchanged.
 */
internal object ArabicHamzaNormalizer {
    private val corrections = mapOf(
        "احمد" to "أحمد",
        "ابراهيم" to "إبراهيم",
        "اسماعيل" to "إسماعيل",
        "اسحاق" to "إسحاق",
        "اسامه" to "أسامة",
        "ايمان" to "إيمان",
        "اسلام" to "إسلام",
        "احسان" to "إحسان",
        "انسان" to "إنسان",
        "الى" to "إلى",
        "الان" to "الآن",
        "امام" to "إمام",
        "اكرام" to "إكرام",
        "ادارة" to "إدارة",
        "استخدام" to "استخدام",
        "مسؤول" to "مسؤول"
    )

    fun normalizeWord(word: String): String {
        if (word.isBlank() || word.any { it.isDigit() || it in "@._%+-/" }) return word
        val key = KeyboardTextNormalizer.normalize(word)
        return corrections[key] ?: word
    }
}
