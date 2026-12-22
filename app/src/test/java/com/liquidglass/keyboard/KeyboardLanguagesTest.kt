package com.liquidglass.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class KeyboardLanguagesTest {

    @Test
    fun arabicFirstRowPlacesJeemAtRightAndDadAtLeft() {
        val arabic = KeyboardLanguages.find("ar-EG")
        val physicalLeftToRight = KeyboardLanguages.visualKeysForDisplay(
            arabic, 0, arabic.rows[0]
        )

        assertEquals(listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"), physicalLeftToRight)
    }

    @Test
    fun arabicSecondRowPlacesTaaAtRightAndSheenAtLeft() {
        val arabic = KeyboardLanguages.find("ar-EG")
        val physicalLeftToRight = KeyboardLanguages.visualKeysForDisplay(
            arabic, 1, arabic.rows[1]
        )

        assertEquals(listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط"), physicalLeftToRight)
    }

    @Test
    fun arabicThirdRowKeepsExistingCorrectPhysicalOrder() {
        val arabic = KeyboardLanguages.find("ar-EG")
        val physicalLeftToRight = KeyboardLanguages.visualKeysForDisplay(
            arabic, 2, arabic.rows[2]
        )

        assertEquals(listOf("ذ", "ء", "ؤ", "ر", "ى", "ة", "و", "ز", "ظ", "د"), physicalLeftToRight)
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
