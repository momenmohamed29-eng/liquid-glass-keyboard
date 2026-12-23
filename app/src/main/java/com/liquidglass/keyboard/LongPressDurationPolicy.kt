package com.liquidglass.keyboard

/** Keeps long-press timing predictable while allowing an OS-default mode. */
object LongPressDurationPolicy {
    const val USE_SYSTEM_DEFAULT = 0
    const val MIN_CUSTOM_MS = 300
    const val MAX_CUSTOM_MS = 1000
    const val DEFAULT_CUSTOM_MS = 500

    fun normalize(value: Int): Int = when {
        value == USE_SYSTEM_DEFAULT -> USE_SYSTEM_DEFAULT
        else -> value.coerceIn(MIN_CUSTOM_MS, MAX_CUSTOM_MS)
    }
}
