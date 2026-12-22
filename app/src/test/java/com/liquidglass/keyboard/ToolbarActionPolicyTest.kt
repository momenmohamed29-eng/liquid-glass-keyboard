package com.liquidglass.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class ToolbarActionPolicyTest {
    private val allowed = listOf("clipboard", "copy", "cut", "paste", "settings")
    private val defaults = listOf("clipboard", "copy", "cut", "paste", "settings")

    @Test
    fun missingPreferenceRestoresDefaults() {
        assertEquals(defaults, ToolbarActionPolicy.sanitize(null, allowed, defaults))
    }

    @Test
    fun blankOrUnknownPreferenceRestoresDefaults() {
        assertEquals(defaults, ToolbarActionPolicy.sanitize(" , unknown ", allowed, defaults))
    }

    @Test
    fun trimsFiltersAndDeduplicatesActionsWithoutChangingOrder() {
        assertEquals(
            listOf("paste", "copy"),
            ToolbarActionPolicy.sanitize(" paste,unknown, copy,paste ", allowed, defaults)
        )
    }

    @Test
    fun defaultsAreFilteredAndDeduplicated() {
        assertEquals(
            listOf("settings", "copy"),
            ToolbarActionPolicy.sanitize(null, allowed, listOf("settings", "invalid", "settings", "copy"))
        )
    }
}
