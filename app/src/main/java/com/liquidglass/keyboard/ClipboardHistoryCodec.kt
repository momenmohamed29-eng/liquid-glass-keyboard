package com.liquidglass.keyboard

import java.nio.charset.StandardCharsets
import java.util.Base64

/**
 * Delimiter-safe, compact persistence format for clipboard history.
 * URL-safe Base64 never contains the period used between entries.
 */
object ClipboardHistoryCodec {
    /** Merge newest clipboard items first, preserving order and removing duplicates. */
    fun mergeLatest(captured: List<String>, previous: List<String>, limit: Int = 30): List<String> {
        if (limit <= 0) return emptyList()
        return (captured.asSequence() + previous.asSequence())
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(limit)
            .toList()
    }

    fun encode(items: List<String>): String =
        items.joinToString(".") { item ->
            Base64.getUrlEncoder().withoutPadding()
                .encodeToString(item.toByteArray(StandardCharsets.UTF_8))
        }

    fun decode(value: String): List<String> {
        if (value.isBlank()) return emptyList()
        return value.split('.').mapNotNull { token ->
            // Reject non-URL-safe Base64 characters before decoding. Some decoder
            // implementations can otherwise accept malformed input unexpectedly.
            if (token.isBlank() || token.any { char ->
                    !(char in 'A'..'Z' || char in 'a'..'z' || char in '0'..'9' || char == '-' || char == '_')
                }) {
                null
            } else {
                runCatching {
                    String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8)
                }.getOrNull()
            }
        }.filter { it.isNotBlank() }
    }
}
