package com.liquidglass.keyboard

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

/**
 * Owns the Android SpeechRecognizer lifecycle for one dictation session.
 * The IME service remains responsible for editor/InputConnection operations.
 */
internal class VoiceRecognitionController(
    context: Context,
    private val listener: Listener
) {
    interface Listener {
        fun onReadyForSpeech()
        fun onEndOfSpeech()
        fun onError()
        fun onResults(results: List<String>)
        fun onPartialResult(text: String)
    }

    private val appContext = context.applicationContext
    private var recognizer: SpeechRecognizer? = null

    fun start(languageTag: String): Boolean {
        destroy()
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) return false

        return try {
            val activeRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
            recognizer = activeRecognizer
            activeRecognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = listener.onReadyForSpeech()
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = listener.onEndOfSpeech()

                override fun onError(error: Int) {
                    releaseRecognizer()
                    listener.onError()
                }

                override fun onResults(results: Bundle?) {
                    val matches = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.toList()
                        .orEmpty()
                    releaseRecognizer()
                    listener.onResults(matches)
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (partial.isNotBlank()) listener.onPartialResult(partial)
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            val request = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, appContext.packageName)
            }
            activeRecognizer.startListening(request)
            true
        } catch (_: Exception) {
            releaseRecognizer()
            false
        }
    }

    fun stopListening() {
        runCatching { recognizer?.stopListening() }
    }

    fun cancel() {
        runCatching { recognizer?.cancel() }
        releaseRecognizer()
    }

    fun destroy() {
        releaseRecognizer()
    }

    private fun releaseRecognizer() {
        val current = recognizer
        recognizer = null
        runCatching { current?.destroy() }
    }
}
