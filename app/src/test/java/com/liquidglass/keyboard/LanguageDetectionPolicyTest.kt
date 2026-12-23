package com.liquidglass.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LanguageDetectionPolicyTest {
    private val catalog = listOf(
        KeyboardLanguage("ar-EG", "Arabic Egypt", "ar-EG", emptyList(), true),
        KeyboardLanguage("en-US", "English US", "en-US", emptyList()),
        KeyboardLanguage("en-GB", "English UK", "en-GB", emptyList()),
        KeyboardLanguage("fr-FR", "French", "fr-FR", emptyList()),
        KeyboardLanguage("de-DE", "German", "de-DE", emptyList())
    )

    @Test
    fun completedWordRequiresAWordBoundaryAndFourLetters() {
        assertEquals("hello", LanguageDetectionPolicy.completedWord("hello "))
        assertEquals("bonjour", LanguageDetectionPolicy.completedWord("bonjour."))
        assertNull(LanguageDetectionPolicy.completedWord("the"))
        assertNull(LanguageDetectionPolicy.completedWord("hello"))
        assertNull(LanguageDetectionPolicy.completedWord("hello-"))
        assertEquals("hello", LanguageDetectionPolicy.completedWord("hello!"))
        assertNull(LanguageDetectionPolicy.completedWord("abc "))
    }

    @Test
    fun ignoresLowConfidenceResults() {
        assertNull(
            LanguageDetectionPolicy.targetLanguageId(
                listOf(LanguageDetectionCandidate("fr", 0.72f)),
                "bonjour",
                listOf("ar-EG", "en-US", "fr-FR"),
                "en-US",
                catalog
            )
        )
    }

    @Test
    fun ignoresAmbiguousTopResults() {
        assertNull(
            LanguageDetectionPolicy.targetLanguageId(
                listOf(
                    LanguageDetectionCandidate("fr", 0.84f),
                    LanguageDetectionCandidate("en", 0.75f)
                ),
                "salut",
                listOf("ar-EG", "en-US", "fr-FR"),
                "en-US",
                catalog
            )
        )
    }

    @Test
    fun onlySelectsEnabledLanguages() {
        assertNull(
            LanguageDetectionPolicy.targetLanguageId(
                listOf(LanguageDetectionCandidate("fr", 0.96f)),
                "bonjour",
                listOf("ar-EG", "en-US"),
                "en-US",
                catalog
            )
        )
    }

    @Test
    fun preservesCurrentRegionalProfileWhenBaseLanguageMatches() {
        assertEquals(
            "en-GB",
            LanguageDetectionPolicy.targetLanguageId(
                listOf(LanguageDetectionCandidate("en", 0.98f)),
                "hello",
                listOf("en-US", "en-GB", "fr-FR"),
                "en-GB",
                catalog
            )
        )
    }

    @Test
    fun choosesFirstEnabledRegionalProfileWhenSwitchingIntoLanguage() {
        assertEquals(
            "en-GB",
            LanguageDetectionPolicy.targetLanguageId(
                listOf(LanguageDetectionCandidate("en", 0.98f)),
                "hello",
                listOf("en-GB", "en-US", "fr-FR"),
                "fr-FR",
                catalog
            )
        )
    }

    @Test
    fun mapsArabicOnlyWhenArabicIsEnabled() {
        assertEquals(
            "ar-EG",
            LanguageDetectionPolicy.targetLanguageId(
                listOf(LanguageDetectionCandidate("ar", 0.99f)),
                "مرحبا",
                listOf("ar-EG", "en-US"),
                "en-US",
                catalog
            )
        )
    }

    @Test
    fun ignoresUnsupportedOrUnknownLanguageTags() {
        assertNull(
            LanguageDetectionPolicy.targetLanguageId(
                listOf(LanguageDetectionCandidate("und", 0.99f)),
                "bonjour",
                listOf("ar-EG", "en-US"),
                "en-US",
                catalog
            )
        )
        assertNull(
            LanguageDetectionPolicy.targetLanguageId(
                listOf(LanguageDetectionCandidate("zh", 0.99f)),
                "bonjour",
                listOf("ar-EG", "en-US"),
                "en-US",
                catalog
            )
        )
    }
}
