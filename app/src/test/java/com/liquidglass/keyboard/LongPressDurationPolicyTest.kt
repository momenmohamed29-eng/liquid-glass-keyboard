package com.liquidglass.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class LongPressDurationPolicyTest {
    @Test
    fun preservesSystemDefault() {
        assertEquals(LongPressDurationPolicy.USE_SYSTEM_DEFAULT, LongPressDurationPolicy.normalize(0))
    }

    @Test
    fun clampsCustomDurationToSupportedRange() {
        assertEquals(300, LongPressDurationPolicy.normalize(100))
        assertEquals(1000, LongPressDurationPolicy.normalize(2000))
    }

    @Test
    fun preservesValidCustomDuration() {
        assertEquals(650, LongPressDurationPolicy.normalize(650))
    }
}
