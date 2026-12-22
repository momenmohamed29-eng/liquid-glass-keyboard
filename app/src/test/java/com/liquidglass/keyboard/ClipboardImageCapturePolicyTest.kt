package com.liquidglass.keyboard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardImageCapturePolicyTest {
    @Test
    fun skipsSameUriDuringKeyboardOpenEvenIfSavedCopyWasRemoved() {
        assertFalse(
            ClipboardImageCapturePolicy.shouldCapture(
                sourceUri = "content://provider/image/1",
                previousUri = "content://provider/image/1"
            )
        )
    }

    @Test
    fun capturesNewUri() {
        assertTrue(
            ClipboardImageCapturePolicy.shouldCapture(
                sourceUri = "content://provider/image/2",
                previousUri = "content://provider/image/1"
            )
        )
    }

    @Test
    fun explicitClipboardChangeCanRefreshSameUri() {
        assertTrue(
            ClipboardImageCapturePolicy.shouldCapture(
                sourceUri = "content://provider/image/1",
                previousUri = "content://provider/image/1",
                forceImport = true
            )
        )
    }

    @Test
    fun rejectsBlankUri() {
        assertFalse(ClipboardImageCapturePolicy.shouldCapture(" ", null, true))
    }
}
