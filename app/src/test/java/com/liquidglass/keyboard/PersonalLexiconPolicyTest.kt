package com.liquidglass.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalLexiconPolicyTest {
    @Test
    fun learnsOrdinaryWordsButRequiresOptInForEmailAndPhone() {
        assertEquals(PersonalEntryKind.WORD, PersonalLexiconPolicy.classify("mozera", false))
        assertNull(PersonalLexiconPolicy.classify("momen@example.com", false))
        assertNull(PersonalLexiconPolicy.classify("+201001234567", false))
        assertEquals(PersonalEntryKind.EMAIL, PersonalLexiconPolicy.classify("momen@example.com", true))
        assertEquals(PersonalEntryKind.PHONE, PersonalLexiconPolicy.classify("+201001234567", true))
    }

    @Test
    fun personalWordsAreLearnedAfterTwoUses() {
        assertFalse(PersonalLexiconPolicy.shouldSuggest(PersonalEntry("mozera", PersonalEntryKind.WORD, 1)))
        assertTrue(PersonalLexiconPolicy.shouldSuggest(PersonalEntry("mozera", PersonalEntryKind.WORD, 2)))
        assertTrue(PersonalLexiconPolicy.shouldSuggest(PersonalEntry("momen@example.com", PersonalEntryKind.EMAIL, 1)))
    }

    @Test
    fun disablingWordLearningDoesNotDisableOptedInEmailLearning() {
        assertNull(PersonalLexiconPolicy.classify("mozera", allowPersonalData = true, allowWords = false))
        assertEquals(
            PersonalEntryKind.EMAIL,
            PersonalLexiconPolicy.classify("momen@example.com", allowPersonalData = true, allowWords = false)
        )
    }

    @Test
    fun completedTokenIsExtractedOnlyAtASeparator() {
        assertEquals("momen@example.com", PersonalLexiconPolicy.completedToken("write momen@example.com "))
        assertEquals("01234567890", PersonalLexiconPolicy.completedToken("call 01234567890 "))
        assertEquals("mozera", PersonalLexiconPolicy.completedToken("I use mozera "))
        assertNull(PersonalLexiconPolicy.completedToken("stilltyping"))
    }
}
