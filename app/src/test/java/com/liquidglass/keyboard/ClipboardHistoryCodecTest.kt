package com.liquidglass.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class ClipboardHistoryCodecTest {
    @Test
    fun roundTripsDelimitersNewlinesAndArabic() {
        val values = listOf(
            "plain text",
            "value | with | separators",
            "سطر عربي فيه فاصلة | ورموز",
            "line one\nline two",
            "emoji 😀 👨‍👩‍👧‍👦"
        )
        assertEquals(values, ClipboardHistoryCodec.decode(ClipboardHistoryCodec.encode(values)))
    }

    @Test
    fun emptyHistoryRoundTrips() {
        assertEquals(emptyList<String>(), ClipboardHistoryCodec.decode(ClipboardHistoryCodec.encode(emptyList())))
    }

    @Test
    fun malformedTokensAreIgnored() {
        assertEquals(listOf("valid"), ClipboardHistoryCodec.decode("dmFsaWQ.invalid."))
    }
}
