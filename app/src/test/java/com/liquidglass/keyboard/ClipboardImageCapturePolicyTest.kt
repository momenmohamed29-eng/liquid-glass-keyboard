package com.liquidglass.keyboard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardImageCapturePolicyTest {
    @Test
    fun skipsSameUriWhilePreviouslyCapturedFileStillExists() {
        assertFalse(
            ClipboardImageCapturePolicy.shouldCapture(
                sourceUri = "content://provider/image/1",
                previousUri = "content://provider/image/1",
                previousFileExists = true
            )
        )
    }

    @Test
    fun capturesNewUri() {
        assertTrue(
            ClipboardImageCapturePolicy.shouldCapture(
                sourceUri = "content://provider/image/2",
                previousUri = "content://provider/image/1",
                previousFileExists = true
            )
        )
    }

    @Test
    fun recapturesWhenPreviouslyStoredFileWasRemoved() {
        assertTrue(
            ClipboardImageCapturePolicy.shouldCapture(
                sourceUri = "content://provider/image/1",
                previousUri = "content://provider/image/1",
                previousFileExists = false
            )
        )
    }
}
