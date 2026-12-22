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
    fun emptyAndPunctuationOnlyInputHasNoSuggestions() {
        assertTrue(SmartSuggestionEngine.suggest("", true).isEmpty())
        assertTrue(SmartSuggestionEngine.suggest("hello !!!", false).isEmpty())
    }
}
