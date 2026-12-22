package com.liquidglass.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceTextFormatterTest {
    @Test
    fun arabicTranscriptUsesStandardPeriod() {
        assertEquals("أهلاً بك.", VoiceTextFormatter.normalize("أهلاً   بك"))
    }

    @Test
    fun englishTranscriptStartsWithCapitalAndEndsWithPeriod() {
        assertEquals("Hello there.", VoiceTextFormatter.normalize("hello   there"))
    }
}
