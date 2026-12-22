package com.liquidglass.keyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.Gravity
import android.widget.TextView
import android.widget.Toast

/**
 * Small activity bridge for Android's installed speech-recognition provider.
 * It returns the recognized phrase to the IME, which commits it into the
 * currently focused editor through InputConnection.
 */
class VoiceInputActivity : Activity() {

    companion object {
        const val ACTION_VOICE_RESULT = "com.liquidglass.keyboard.VOICE_RESULT"
        const val EXTRA_TRANSCRIPT = "voice_transcript"
        const val EXTRA_LANGUAGE = "voice_language"
        private const val REQUEST_RECOGNITION = 41
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val language = intent.getStringExtra(EXTRA_LANGUAGE) ?: "ar-EG"
        setContentView(TextView(this).apply {
            text = if (language.startsWith("ar")) {
                "جاري تشغيل الإملاء الصوتي…"
            } else {
                "Starting voice typing…"
            }
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(32, 48, 32, 48)
        })

        val recognitionIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                if (language.startsWith("ar")) "اتكلم الآن" else "Speak now"
            )
        }

        try {
            startActivityForResult(recognitionIntent, REQUEST_RECOGNITION)
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "خدمة التعرف على الصوت غير متاحة على الجهاز",
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }

    @Deprecated("Uses the system speech-recognition activity result contract")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_RECOGNITION) return

        if (resultCode == RESULT_OK) {
            val transcript = data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()

            if (transcript.isNotEmpty()) {
                sendBroadcast(
                    Intent(ACTION_VOICE_RESULT).apply {
                        setPackage(packageName)
                        putExtra(EXTRA_TRANSCRIPT, transcript)
                    }
                )
            }
        }
        finish()
    }
}
