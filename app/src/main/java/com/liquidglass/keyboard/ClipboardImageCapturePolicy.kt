package com.liquidglass.keyboard

/** Avoid repeatedly importing the same clipboard image while the same file is retained. */
object ClipboardImageCapturePolicy {
    fun shouldCapture(sourceUri: String, previousUri: String?, previousFileExists: Boolean): Boolean {
        if (sourceUri.isBlank()) return false
        return sourceUri != previousUri || !previousFileExists
    }
}
