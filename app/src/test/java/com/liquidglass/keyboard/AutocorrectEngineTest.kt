package com.liquidglass.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AutocorrectEngineTest {
    @Test
    fun correctsUniqueAdjacentTransposition() {
        assertEquals("the", AutocorrectEngine.correction("teh", listOf("the", "then"), false))
    }

    @Test
    fun doesNotCorrectEmailOrNumberLikeTokens() {
        assertNull(AutocorrectEngine.correction("momen.mail", listOf("moment", "moral"), false))
        assertNull(AutocorrectEngine.correction("12345678", listOf("1234567"), false))
    }

    @Test
    fun leavesAmbiguousCorrectionsAlone() {
        assertNull(AutocorrectEngine.correction("form", listOf("farm", "firm"), false))
    }

    @Test
    fun correctsCommonAllahMisspellingWithoutChangingTheCorrectWord() {
        assertEquals("الله", AutocorrectEngine.correction("اللة", listOf("الله"), true))
        assertNull(AutocorrectEngine.correction("الله", listOf("الله"), true))
    }

    @Test
    fun normalizesKnownArabicHamzaForms() {
        assertEquals("أحمد", ArabicHamzaNormalizer.normalizeWord("احمد"))
        assertEquals("إبراهيم", ArabicHamzaNormalizer.normalizeWord("ابراهيم"))
        assertEquals("إلى", ArabicHamzaNormalizer.normalizeWord("الى"))
    }

    @Test
    fun preservesAllahAndAmbiguousArabicForms() {
        assertEquals("الله", ArabicHamzaNormalizer.normalizeWord("الله"))
        assertEquals("ان", ArabicHamzaNormalizer.normalizeWord("ان"))
    }

    @Test
    fun doesNotNormalizeIdentifiers() {
        assertEquals("ahmed@example.com", ArabicHamzaNormalizer.normalizeWord("ahmed@example.com"))
    }
}
