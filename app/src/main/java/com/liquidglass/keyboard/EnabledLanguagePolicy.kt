package com.liquidglass.keyboard

/**
 * Keeps language-button cycling deterministic and limited to the user's enabled
 * language sequence. The order follows the canonical language catalog.
 */
object EnabledLanguagePolicy {
    fun sanitize(
        requestedIds: Collection<String>?,
        availableIds: Collection<String>,
        defaultIds: Collection<String>
    ): List<String> {
        val available = availableIds.toSet()
        val requested = requestedIds.orEmpty().filter { it in available }.distinct()
        if (requested.isNotEmpty()) return requested
        val defaults = defaultIds.filter { it in available }.distinct()
        if (defaults.isNotEmpty()) return defaults
        return availableIds.firstOrNull()?.let(::listOf).orEmpty()
    }

    fun next(currentId: String, enabledIds: List<String>): String {
        if (enabledIds.isEmpty()) return currentId
        val currentIndex = enabledIds.indexOf(currentId)
        return if (currentIndex < 0) enabledIds.first()
        else enabledIds[(currentIndex + 1) % enabledIds.size]
    }
}
