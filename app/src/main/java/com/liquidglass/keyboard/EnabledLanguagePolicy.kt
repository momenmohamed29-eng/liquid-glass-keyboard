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

    fun next(currentId: String, enabledIds: List<String>): String =
        swipeTarget(currentId, enabledIds, swipeLeft = true)

    /**
     * A left swipe advances through the enabled sequence; a right swipe moves
     * backwards. A language outside the sequence falls back to its first item.
     */
    fun swipeTarget(currentId: String, enabledIds: List<String>, swipeLeft: Boolean): String {
        if (enabledIds.isEmpty()) return currentId
        val currentIndex = enabledIds.indexOf(currentId)
        if (currentIndex < 0) return enabledIds.first()
        val offset = if (swipeLeft) 1 else -1
        return enabledIds[(currentIndex + offset + enabledIds.size) % enabledIds.size]
    }
}
