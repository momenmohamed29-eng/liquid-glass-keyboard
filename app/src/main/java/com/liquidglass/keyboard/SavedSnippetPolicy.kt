package com.liquidglass.keyboard

data class SavedSnippetState(
    val items: Set<String>,
    val pinned: Set<String>
)

object SavedSnippetPolicy {
    fun edit(
        items: Set<String>,
        pinned: Set<String>,
        original: String,
        replacement: String
    ): SavedSnippetState {
        val cleanReplacement = replacement.trim()
        require(cleanReplacement.isNotEmpty()) { "Saved snippet cannot be blank" }
        val updatedItems = items.toMutableSet().apply {
            remove(original)
            add(cleanReplacement)
        }
        val updatedPinned = pinned.toMutableSet().apply {
            val wasPinned = remove(original)
            if (wasPinned) add(cleanReplacement)
            retainAll(updatedItems)
        }
        return SavedSnippetState(updatedItems, updatedPinned)
    }
}
