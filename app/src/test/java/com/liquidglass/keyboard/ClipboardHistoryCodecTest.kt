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
    fun mergeLatestPutsNewItemsFirstDeduplicatesAndCapsHistory() {
        assertEquals(
            listOf("new", "shared", "old"),
            ClipboardHistoryCodec.mergeLatest(
                captured = listOf("new", "shared", "new", " "),
                previous = listOf("shared", "old"),
                limit = 3
            )
        )
    }

    @Test
    fun mergeLatestWithNonPositiveLimitReturnsEmptyHistory() {
        assertEquals(emptyList<String>(), ClipboardHistoryCodec.mergeLatest(listOf("new"), listOf("old"), 0))
    }

    @Test
    fun malformedTokensAreIgnored() {
        assertEquals(listOf("valid"), ClipboardHistoryCodec.decode("dmFsaWQ.!bad."))
    }
}
