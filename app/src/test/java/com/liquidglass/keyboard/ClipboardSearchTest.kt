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

    @Test
    fun foldersNormalizeNamesAndAlwaysKeepDefault() {
        assertEquals(
            setOf("عام", "عمل", "شخصي"),
            ClipboardFolderPolicy.sanitizeFolders(listOf(" عمل ", "شخصي", "  "))
        )
    }

    @Test
    fun assignmentsRoundTripIncludingArabicAndNewlines() {
        val source = mapOf("سطر أول\\nسطر ثان" to "شخصي", "hello" to "عمل")
        assertEquals(source, ClipboardFolderPolicy.decodeAssignments(
            ClipboardFolderPolicy.encodeAssignments(source)
        ))
    }

    @Test
    fun assigningAndFilteringFoldersKeepsUnassignedItemsInDefault() {
        val assignments = ClipboardFolderPolicy.assign(emptyMap(), "work note", "عمل")
        val snippets = listOf("work note", "personal note")
        assertEquals(listOf("work note"), ClipboardFolderPolicy.filterByFolder(snippets, assignments, "عمل"))
        assertEquals(listOf("personal note"), ClipboardFolderPolicy.filterByFolder(snippets, assignments, "عام"))
        assertEquals(snippets, ClipboardFolderPolicy.filterByFolder(snippets, assignments, null))
    }

    @Test
    fun malformedFolderRowsAreIgnored() {
        assertEquals(emptyMap<String, String>(), ClipboardFolderPolicy.decodeAssignments(listOf("broken", "%%%.")))
    }
}
