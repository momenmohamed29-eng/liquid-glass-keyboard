package com.liquidglass.keyboard

/**
 * Validates persisted toolbar configuration before it reaches the IME UI.
 * Unknown, duplicated, or whitespace-padded entries are discarded. If no
 * supported action remains, the stable default toolbar is restored.
 */
internal object ToolbarActionPolicy {
    fun sanitize(
        raw: String?,
        allowedActions: List<String>,
        defaultActions: List<String>
    ): List<String> {
        val allowed = allowedActions.toSet()
        val cleaned = raw.orEmpty()
            .split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() && it in allowed }
            .distinct()

        if (cleaned.isNotEmpty()) return cleaned

        return defaultActions
            .filter { it in allowed }
            .distinct()
    }
}
