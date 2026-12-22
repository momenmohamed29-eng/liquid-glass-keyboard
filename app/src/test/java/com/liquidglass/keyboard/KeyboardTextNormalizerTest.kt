package com.liquidglass.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class KeyboardTextNormalizerTest {
    @Test
    fun arabicHamzaAndDiacriticsNormalizeConsistently() {
        assertEquals("اهلا", KeyboardTextNormalizer.normalize("أَهْلًا"))
        assertEquals("اسلام", KeyboardTextNormalizer.normalize("إِسْلَام"))
        assertEquals("الي", KeyboardTextNormalizer.normalize("إلى"))
    }

    @Test
    fun tatweelAndWhitespaceAreRemoved() {
        assertEquals("مرحبا", KeyboardTextNormalizer.normalize("  مـرحبًا  "))
    }

    @Test
    fun englishMatchingIsCaseInsensitive() {
        assertEquals("keyboard", KeyboardTextNormalizer.normalize(" Keyboard "))
    }
}
