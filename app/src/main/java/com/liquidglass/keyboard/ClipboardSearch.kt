package com.liquidglass.keyboard

data class ClipboardSearchEntry(
    val text: String,
    val isSaved: Boolean
)

object ClipboardSearch {
    fun filter(entries: List<ClipboardSearchEntry>, query: String): List<ClipboardSearchEntry> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return entries
        return entries.filter { it.text.lowercase().contains(needle) }
    }
}
