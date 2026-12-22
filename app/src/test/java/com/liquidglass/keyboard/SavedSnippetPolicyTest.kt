package com.liquidglass.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SavedSnippetPolicyTest {
    @Test
    fun editingSnippetPreservesPinnedState() {
        val result = SavedSnippetPolicy.edit(
            setOf("old", "other"), setOf("old"), "old", "new"
        )
        assertEquals(setOf("new", "other"), result.items)
        assertEquals(setOf("new"), result.pinned)
    }

    @Test
    fun editingIntoExistingSnippetMergesWithoutDuplicates() {
        val result = SavedSnippetPolicy.edit(
            setOf("old", "existing"), setOf("old"), "old", "existing"
        )
        assertEquals(setOf("existing"), result.items)
        assertEquals(setOf("existing"), result.pinned)
    }

    @Test(expected = IllegalArgumentException::class)
    fun blankReplacementIsRejected() {
        SavedSnippetPolicy.edit(setOf("old"), emptySet(), "old", "  ")
    }

    @Test
    fun stalePinnedEntriesAreRemoved() {
        val result = SavedSnippetPolicy.edit(
            setOf("old"), setOf("old", "stale"), "old", "new"
        )
        assertTrue(result.pinned.contains("new"))
        assertEquals(setOf("new"), result.pinned)
    }
}
