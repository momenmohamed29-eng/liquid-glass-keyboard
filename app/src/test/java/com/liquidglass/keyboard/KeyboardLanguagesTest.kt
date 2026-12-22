package com.liquidglass.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class KeyboardLanguagesTest {

    @Test
    fun arabicFirstRowMatchesAgreedPhysicalLeftToRightOrder() {
        val arabic = KeyboardLanguages.find("ar-EG")
        assertEquals(
            listOf("ج", "ح", "خ", "ه", "ع", "غ", "ف", "ق", "ث", "ص", "ض"),
            KeyboardLanguages.visualKeysForDisplay(arabic, 0, arabic.rows[0])
        )
    }

    @Test
    fun arabicSecondRowMatchesAgreedPhysicalLeftToRightOrder() {
        val arabic = KeyboardLanguages.find("ar-EG")
        assertEquals(
            listOf("ط", "ك", "م", "ن", "ت", "ا", "ل", "ب", "ي", "س", "ش"),
            KeyboardLanguages.visualKeysForDisplay(arabic, 1, arabic.rows[1])
        )
    }

    @Test
    fun arabicThirdRowMatchesAgreedPhysicalLeftToRightOrder() {
        val arabic = KeyboardLanguages.find("ar-EG")
        assertEquals(
            listOf("ذ", "ء", "ؤ", "ر", "ى", "ة", "و", "ز", "ظ", "د"),
            KeyboardLanguages.visualKeysForDisplay(arabic, 2, arabic.rows[2])
        )
    }

    @Test
    fun englishRowsAreNotMirrored() {
        val english = KeyboardLanguages.find("en-US")
        assertEquals(
            english.rows[0],
            KeyboardLanguages.visualKeysForDisplay(english, 0, english.rows[0])
        )
    }
}
