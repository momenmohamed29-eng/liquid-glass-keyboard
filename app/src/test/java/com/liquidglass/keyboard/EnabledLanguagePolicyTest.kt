package com.liquidglass.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class EnabledLanguagePolicyTest {
    private val available = listOf("ar-EG", "en-US", "fr-FR", "de-DE")

    @Test
    fun defaultsToArabicAndEnglishWhenNoSelectionExists() {
        assertEquals(
            listOf("ar-EG", "en-US"),
            EnabledLanguagePolicy.sanitize(null, available, listOf("ar-EG", "en-US"))
        )
    }

    @Test
    fun migrationDefaultsPreservePreviouslySelectedLanguageAndArabicProfile() {
        assertEquals(
            listOf("ar-EG", "en-US", "fr-FR", "ar-SA"),
            EnabledLanguagePolicy.sanitize(
                null,
                available + "ar-SA",
                listOf("ar-EG", "en-US", "fr-FR", "ar-SA")
            )
        )
    }

    @Test
    fun removesUnknownAndDuplicateIdsWithoutChangingSelectedOrder() {
        assertEquals(
            listOf("fr-FR", "ar-EG"),
            EnabledLanguagePolicy.sanitize(
                listOf("fr-FR", "unknown", "fr-FR", "ar-EG"),
                available,
                listOf("ar-EG", "en-US")
            )
        )
    }

    @Test
    fun cyclesForwardAndWrapsWithinEnabledLanguagesOnly() {
        val enabled = listOf("ar-EG", "fr-FR", "de-DE")
        assertEquals("fr-FR", EnabledLanguagePolicy.next("ar-EG", enabled))
        assertEquals("de-DE", EnabledLanguagePolicy.next("fr-FR", enabled))
        assertEquals("ar-EG", EnabledLanguagePolicy.next("de-DE", enabled))
    }

    @Test
    fun unknownCurrentLanguageFallsBackToFirstEnabledLanguage() {
        assertEquals("fr-FR", EnabledLanguagePolicy.next("en-US", listOf("fr-FR", "de-DE")))
    }

    @Test
    fun emptyEnabledListDoesNotInventLanguage() {
        assertEquals("en-US", EnabledLanguagePolicy.next("en-US", emptyList()))
    }

    @Test
    fun leftSwipeAdvancesAndRightSwipeMovesBack() {
        val enabled = listOf("ar-EG", "en-US", "fr-FR")
        assertEquals("en-US", EnabledLanguagePolicy.swipeTarget("ar-EG", enabled, swipeLeft = true))
        assertEquals("fr-FR", EnabledLanguagePolicy.swipeTarget("ar-EG", enabled, swipeLeft = false))
    }

    @Test
    fun swipeDirectionWrapsAtBothEnds() {
        val enabled = listOf("ar-EG", "en-US", "fr-FR")
        assertEquals("ar-EG", EnabledLanguagePolicy.swipeTarget("fr-FR", enabled, swipeLeft = true))
        assertEquals("fr-FR", EnabledLanguagePolicy.swipeTarget("ar-EG", enabled, swipeLeft = false))
    }

    @Test
    fun swipeWithUnknownCurrentLanguageFallsBackToFirstEnabled() {
        assertEquals("fr-FR", EnabledLanguagePolicy.swipeTarget("unknown", listOf("fr-FR", "de-DE"), swipeLeft = false))
    }
}

