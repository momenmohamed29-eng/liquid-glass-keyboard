package com.liquidglass.keyboard

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/** In-app voice screen. Recognition runs behind MOZERA's own recording/review UI. */
class VoiceInputActivity : Activity() {
    companion object {
        const val ACTION_VOICE_RESULT = "com.liquidglass.keyboard.VOICE_RESULT"
        const val EXTRA_TRANSCRIPT = "voice_transcript"
        const val EXTRA_LANGUAGE = "voice_language"
        private const val REQUEST_AUDIO_PERMISSION = 42
    }

    private var recognizer: SpeechRecognizer? = null
    private lateinit var status: TextView
    private lateinit var transcript: TextView
    private lateinit var recordButton: Button
    private lateinit var insertButton: Button
    private var language = "ar-EG"
    private var listening = false
    private var finalText = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        language = intent.getStringExtra(EXTRA_LANGUAGE) ?: "ar-EG"
        buildScreen()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            prepareRecognizer()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), REQUEST_AUDIO_PERMISSION)
        }
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(28), dp(22), dp(24))
            setBackgroundColor(Color.rgb(7, 10, 16))
        }
        root.addView(TextView(this).apply {
            text = "MOZERA VOICE"
            setTextColor(Color.WHITE)
            textSize = 25f
            letterSpacing = 0.08f
            gravity = Gravity.CENTER
        }, match())
        root.addView(TextView(this).apply {
            text = if (language.startsWith("ar")) "الإملاء الصوتي داخل MOZERA" else "Voice typing inside MOZERA"
            setTextColor(Color.rgb(174, 194, 220))
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(22))
        }, match())

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.rgb(28, 43, 64), Color.rgb(14, 22, 36))
            ).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), Color.rgb(78, 112, 148))
            }
        }
        status = TextView(this).apply {
            text = if (language.startsWith("ar")) "جاهز للاستماع" else "Ready to listen"
            setTextColor(Color.rgb(130, 211, 255))
            textSize = 15f
            gravity = Gravity.CENTER
        }
        transcript = TextView(this).apply {
            text = if (language.startsWith("ar")) "اضغط تسجيل وابدأ الكلام…" else "Tap record and start speaking…"
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER
            minHeight = dp(150)
            setPadding(dp(10), dp(18), dp(10), dp(18))
        }
        panel.addView(status, match())
        panel.addView(transcript, match())
        root.addView(panel, match())

        recordButton = Button(this).apply {
            text = if (language.startsWith("ar")) "● بدء التسجيل" else "● Start recording"
            isAllCaps = false
            setOnClickListener { if (listening) stopListening() else startListening() }
        }
        root.addView(recordButton, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(20) })
        insertButton = Button(this).apply {
            text = if (language.startsWith("ar")) "✓ استخدام النص" else "✓ Use transcript"
            isAllCaps = false
            isEnabled = false
            setOnClickListener { returnTranscript() }
        }
        root.addView(insertButton, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(8) })
        root.addView(Button(this).apply {
            text = if (language.startsWith("ar")) "إغلاق" else "Close"
            isAllCaps = false
            setOnClickListener { finish() }
        }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })
        setContentView(root)
    }

    private fun prepareRecognizer() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = if (language.startsWith("ar")) "خدمة التعرف على الكلام غير متاحة على الجهاز" else "Speech recognition is unavailable on this device"
            recordButton.isEnabled = false
            return
        }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this).also { speech ->
            speech.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    status.text = if (language.startsWith("ar")) "اتكلم الآن…" else "Listening…"
                }
                override fun onBeginningOfSpeech() {
                    status.text = if (language.startsWith("ar")) "جاري الاستماع" else "Listening"
                }
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() {
                    listening = false
                    recordButton.text = if (language.startsWith("ar")) "● تسجيل مرة أخرى" else "● Record again"
                    status.text = if (language.startsWith("ar")) "جاري معالجة الكلام…" else "Processing speech…"
                }
                override fun onError(error: Int) {
                    listening = false
                    recordButton.text = if (language.startsWith("ar")) "● حاول مرة أخرى" else "● Try again"
                    status.text = if (language.startsWith("ar")) "لم يكتمل التعرف على الصوت. حاول مرة أخرى." else "Speech recognition failed. Please try again."
                }
                override fun onResults(results: Bundle?) {
                    listening = false
                    finalText = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    transcript.text = finalText.ifBlank {
                        if (language.startsWith("ar")) "لم يتم التعرف على كلام." else "No speech was recognized."
                    }
                    insertButton.isEnabled = finalText.isNotBlank()
                    recordButton.text = if (language.startsWith("ar")) "● تسجيل مرة أخرى" else "● Record again"
                    status.text = if (language.startsWith("ar")) "راجع النص قبل إدراجه" else "Review before inserting"
                }
                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    if (partial.isNotBlank()) transcript.text = partial
                }
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
        }
    }

    private fun startListening() {
        val speech = recognizer ?: run {
            prepareRecognizer()
            recognizer
        } ?: return
        finalText = ""
        insertButton.isEnabled = false
        transcript.text = if (language.startsWith("ar")) "أنا بستمع…" else "Listening…"
        val request = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        listening = true
        recordButton.text = if (language.startsWith("ar")) "■ إيقاف التسجيل" else "■ Stop recording"
        speech.startListening(request)
    }

    private fun stopListening() {
        recognizer?.stopListening()
        listening = false
        status.text = if (language.startsWith("ar")) "جاري إنهاء التسجيل…" else "Finishing…"
    }

    private fun returnTranscript() {
        if (finalText.isBlank()) return
        sendBroadcast(Intent(ACTION_VOICE_RESULT).apply {
            setPackage(packageName)
            putExtra(EXTRA_TRANSCRIPT, finalText)
        })
        finish()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_AUDIO_PERMISSION && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            prepareRecognizer()
        } else {
            status.text = if (language.startsWith("ar")) "يلزم السماح باستخدام الميكروفون للإملاء." else "Microphone permission is required."
            recordButton.isEnabled = false
        }
    }

    override fun onDestroy() {
        if (listening) recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
        super.onDestroy()
    }

    private fun match() = LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT)
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
