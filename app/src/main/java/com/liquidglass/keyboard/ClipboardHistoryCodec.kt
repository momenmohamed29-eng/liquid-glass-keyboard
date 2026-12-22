package com.liquidglass.keyboard

import java.nio.charset.StandardCharsets
import java.util.Base64

/**
 * Delimiter-safe, compact persistence format for clipboard history.
 * URL-safe Base64 never contains the period used between entries.
 */
object ClipboardHistoryCodec {
    fun encode(items: List<String>): String =
        items.joinToString(".") { item ->
            Base64.getUrlEncoder().withoutPadding()
                .encodeToString(item.toByteArray(StandardCharsets.UTF_8))
        }

    fun decode(value: String): List<String> {
        if (value.isBlank()) return emptyList()
        return value.split('.').mapNotNull { token ->
            if (token.isBlank()) null
            else runCatching {
                String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8)
            }.getOrNull()
        }.filter { it.isNotBlank() }
    }
}
