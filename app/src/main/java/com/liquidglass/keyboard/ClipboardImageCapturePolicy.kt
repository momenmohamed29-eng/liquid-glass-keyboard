package com.liquidglass.keyboard

/** Avoid re-importing the same clipboard image on every keyboard open. */
object ClipboardImageCapturePolicy {
    fun shouldCapture(sourceUri: String, previousUri: String?, forceImport: Boolean = false): Boolean {
        if (sourceUri.isBlank()) return false
        return forceImport || sourceUri != previousUri
    }
}
