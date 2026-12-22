package com.liquidglass.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class ClipboardSearchTest {
    @Test
    fun emptyQueryKeepsOriginalOrder() {
        val entries = listOf(
            ClipboardSearchEntry("alpha", true),
            ClipboardSearchEntry("beta", false)
        )
        assertEquals(entries, ClipboardSearch.filter(entries, "  "))
    }

    @Test
    fun searchIsCaseInsensitiveAndMatchesPartialText() {
        val entries = listOf(
            ClipboardSearchEntry("Meeting notes", true),
            ClipboardSearchEntry("shopping list", false),
            ClipboardSearchEntry("Other", false)
        )
        assertEquals(
            listOf(entries[0], entries[1]),
            ClipboardSearch.filter(entries, "i")
        )
        assertEquals(
            listOf(entries[0]),
            ClipboardSearch.filter(entries, "MEETING")
        )
    }

    @Test
    fun noMatchReturnsEmptyList() {
        assertEquals(
            emptyList<ClipboardSearchEntry>(),
            ClipboardSearch.filter(
                listOf(ClipboardSearchEntry("hello", false)),
                "missing"
            )
        )
    }
}
