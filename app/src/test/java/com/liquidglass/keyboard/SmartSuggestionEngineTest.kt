package com.liquidglass.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartSuggestionEngineTest {

    @Test
    fun arabicPhraseSuggestionsReplaceBothWords() {
        val suggestions = SmartSuggestionEngine.suggest("أنا بقول شكرا ليك", true)

        assertEquals(3, suggestions.size)
        assertEquals("متشكر ليك جدًا", suggestions.first().text)
        assertEquals("شكرا ليك".length, suggestions.first().replaceLength)
    }

    @Test
    fun englishPhraseSuggestionsReplaceBothWords() {
        val suggestions = SmartSuggestionEngine.suggest("I just wanted to say thank you", false)

        assertEquals("Thank you so much", suggestions.first().text)
        assertEquals("thank you".length, suggestions.first().replaceLength)
    }

    @Test
    fun arabicPrefixSuggestionsRemainAvailable() {
        val suggestions = SmartSuggestionEngine.suggest("ممكن تساعدني في صبا", true)

        assertTrue(suggestions.any { it.text == "صباح الخير" })
        assertEquals("صبا".length, suggestions.first().replaceLength)
    }

    @Test
    fun arabicNextWordPredictionsAppearAfterSpace() {
        val suggestions = SmartSuggestionEngine.suggest("صباح ", true)

        assertEquals(listOf("الخير", "النور", "الفل"), suggestions.map { it.text })
        assertTrue(suggestions.all { it.replaceLength == 0 })
    }

    @Test
    fun englishNextWordPredictionsAppearAfterSpace() {
        val suggestions = SmartSuggestionEngine.suggest("good ", false)

        assertEquals(listOf("morning", "afternoon", "evening"), suggestions.map { it.text })
        assertTrue(suggestions.all { it.replaceLength == 0 })
    }

    @Test
    fun emptyAndPunctuationOnlyInputHasNoSuggestions() {
        assertTrue(SmartSuggestionEngine.suggest("", true).isEmpty())
        assertTrue(SmartSuggestionEngine.suggest("hello !!!", false).isEmpty())
    }
    @Test
    fun lastWordPrefixSupportsArabicAndEnglish() {
        assertEquals("keyboard", SmartSuggestionEngine.lastWordPrefix("type keyboard"))
        assertEquals("الكيبورد", SmartSuggestionEngine.lastWordPrefix("اكتب الكيبورد"))
        assertEquals("", SmartSuggestionEngine.lastWordPrefix("hello 123"))
    }

    @Test
    fun offlineStarterVocabularyIsAvailableForBothLanguages() {
        assertTrue(SmartSuggestionEngine.offlineWords(true).contains("النهارده"))
        assertTrue(SmartSuggestionEngine.offlineWords(false).contains("keyboard"))
        assertTrue(SmartSuggestionEngine.offlineWords(false).isNotEmpty())
    }


    @Test
    fun arabicSuggestionsNormalizeHamzaAndAlifVariants() {
        val suggestions = SmartSuggestionEngine.suggest("اه", true, listOf("أهلا", "إهداء"))
        assertEquals(listOf("أهلا", "إهداء"), suggestions.map { it.text })
    }

    @Test
    fun offlineFallbackStillWorksWhenDictionaryProviderReturnsUnmatchedWords() {
        val suggestions = SmartSuggestionEngine.suggest("key", false, listOf("كتاب", "قلم"))
        assertTrue(suggestions.any { it.text == "keyboard" })
    }

    @Test
    fun suggestionsStartAfterTheFirstTypedLetter() {
        val suggestions = SmartSuggestionEngine.suggest(
            "k", false, SmartSuggestionEngine.offlineWords(false)
        )
        assertTrue(suggestions.any { it.text == "keyboard" })
        assertEquals(1, suggestions.first().replaceLength)
    }

    @Test
    fun dictionaryCandidatesAreFilteredByTheTypedPrefix() {
        val suggestions = SmartSuggestionEngine.suggest(
            "app", false, listOf("apple", "banana", "application")
        )
        assertEquals(listOf("apple", "application", "appreciate"), suggestions.map { it.text })
    }

    @Test
    fun offlineFallbackProducesArabicAndEnglishCompletions() {
        val english = SmartSuggestionEngine.suggest(
            "key", false, SmartSuggestionEngine.offlineWords(false)
        )
        val arabic = SmartSuggestionEngine.suggest(
            "النهار", true, SmartSuggestionEngine.offlineWords(true)
        )
        assertTrue(english.any { it.text == "keyboard" })
        assertTrue(arabic.any { it.text == "النهارده" })
    }

}
