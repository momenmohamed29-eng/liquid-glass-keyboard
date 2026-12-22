package com.liquidglass.keyboard

import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.RecognizerIntent
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView

class LiquidGlassImeService : InputMethodService() {

    private val handler = Handler(Looper.getMainLooper())
    private var isShiftActive = false
    private var isCapsLock = false
    private var isArabicLayout = false
    private var isSymbolsLayout = false
    private var isDeleting = false

    private val deleteRunnable = object : Runnable {
        override fun run() {
            if (!isDeleting) return
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            handler.postDelayed(this, 65L)
        }
    }

    private val qwertyRows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("z", "x", "c", "v", "b", "n", "m")
    )

    private val arabicRows = listOf(
        listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"),
        listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط"),
        listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ", "د")
    )

    private val symbolRows = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("@", "#", "$", "%", "&", "-", "+", "(", ")", "/"),
        listOf("*", "\"", "'", ":", ";", "!", "?", "_", "=", "~")
    )

    override fun onCreateInputView(): View {
        val prefs = getSharedPreferences("liquid_glass_prefs", MODE_PRIVATE)
        val alpha = (prefs.getFloat("glass_alpha", 0.72f).coerceIn(0.25f, 1.0f) * 255).toInt()
        // The setting controls each letter-row height; the complete keyboard
        // then grows naturally around the toolbar and bottom action row.
        val keyHeightDp = KeyboardPrefs.getKeyHeightDp(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(dp(6), dp(6), dp(6), dp(8))
            setBackgroundColor((alpha shl 24) or 0x101826)
        }

        // شريط علوي مختصر
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(2), dp(4), dp(6))
        }

        val langBtn = makeActionButton(if (isArabicLayout) "EN" else "عربي") {
            isArabicLayout = !isArabicLayout
            isSymbolsLayout = false
            setInputView(onCreateInputView())
        }

        val symBtn = makeActionButton(if (isSymbolsLayout) "ABC" else "?123") {
            isSymbolsLayout = !isSymbolsLayout
            setInputView(onCreateInputView())
        }

        val voiceBtn = makeActionButton("🎤") {
            launchVoiceInput()
        }

        val settingsBtn = makeActionButton("⚙") {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        }

        topBar.addView(langBtn)
        topBar.addView(spacer(dp(6)))
        topBar.addView(symBtn)
        topBar.addView(spacer(dp(6)))
        topBar.addView(voiceBtn)
        topBar.addView(spacer(dp(6)))
        topBar.addView(settingsBtn)
        root.addView(topBar)

        // منطقة الحروف
        val keysContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val activeRows = when {
            isSymbolsLayout -> symbolRows
            isArabicLayout -> arabicRows
            else -> qwertyRows
        }

        activeRows.forEachIndexed { rowIndex, row ->
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(keyHeightDp)
                ).apply {
                    topMargin = dp(3)
                    bottomMargin = dp(3)
                }
            }

            if (rowIndex == 2 && !isSymbolsLayout) {
                val shiftBtn = makeKeyButton(if (isCapsLock) "⇪" else "⇧") {
                    if (isShiftActive) {
                        isCapsLock = !isCapsLock
                        isShiftActive = isCapsLock
                    } else {
                        isShiftActive = true
                    }
                    setInputView(onCreateInputView())
                }
                rowLayout.addView(shiftBtn, keyParams(1.35f))
            }

            for (key in row) {
                val label = if (!isArabicLayout && !isSymbolsLayout && (isShiftActive || isCapsLock)) {
                    key.uppercase()
                } else {
                    key
                }
                val btn = makeKeyButton(label) {
                    currentInputConnection?.commitText(label, 1)
                    if (isShiftActive && !isCapsLock) {
                        isShiftActive = false
                        setInputView(onCreateInputView())
                    }
                }
                rowLayout.addView(btn, keyParams(1f))
            }

            if (rowIndex == 2) {
                val delBtn = makeKeyButton("⌫") {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
                }.apply {
                    setOnLongClickListener {
                        isDeleting = true
                        handler.post(deleteRunnable)
                        true
                    }
                    setOnTouchListener { _, event ->
                        if (event.action == android.view.MotionEvent.ACTION_UP ||
                            event.action == android.view.MotionEvent.ACTION_CANCEL
                        ) {
                            isDeleting = false
                            handler.removeCallbacks(deleteRunnable)
                        }
                        false
                    }
                }
                // Keep deletion comfortably separated from the last letter.
                rowLayout.addView(spacer(dp(5)))
                rowLayout.addView(delBtn, keyParams(1.35f))
            }

            keysContainer.addView(rowLayout)
        }

        root.addView(keysContainer)

        // الصف السفلي: مسافة + إدخال
        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(46)
            ).apply {
                topMargin = dp(4)
            }
        }

        val spaceBtn = makeKeyButton(if (isArabicLayout) "مسافة" else "Space") {
            currentInputConnection?.commitText(" ", 1)
        }

        val enterLabel = when (currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)) {
            EditorInfo.IME_ACTION_SEARCH -> "بحث"
            EditorInfo.IME_ACTION_SEND -> "إرسال"
            EditorInfo.IME_ACTION_GO -> "ذهاب"
            EditorInfo.IME_ACTION_NEXT -> "التالي"
            else -> "↵"
        }

        val enterBtn = makeActionButton(enterLabel) {
            val ic = currentInputConnection ?: return@makeActionButton
            val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: 0
            if (action != 0 && action != EditorInfo.IME_ACTION_NONE) {
                ic.performEditorAction(action)
            } else {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            }
        }

        bottomRow.addView(spaceBtn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 4f))
        bottomRow.addView(spacer(dp(6)))
        bottomRow.addView(enterBtn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.3f))
        root.addView(bottomRow)

        return root
    }

    private fun makeKeyButton(text: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            this.text = text
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0x33FFFFFF)
            isAllCaps = false
            setPadding(0, 0, 0, 0)
            setOnClickListener {
                vibrateKey()
                onClick()
            }
        }
    }

    private fun makeActionButton(text: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            this.text = text
            textSize = 13f
            setTextColor(0xFFE6F4FF.toInt())
            setBackgroundColor(0x443B82F6)
            isAllCaps = false
            setPadding(dp(8), 0, dp(8), 0)
            setOnClickListener {
                vibrateKey()
                onClick()
            }
        }
    }

    private fun keyParams(weight: Float): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
            leftMargin = dp(2)
            rightMargin = dp(2)
        }
    }

    private fun spacer(width: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(width, 1)
        }
    }

    private fun vibrateKey() {
        if (!KeyboardPrefs.isHapticEnabled(this)) return
        try {
            @Suppress("DEPRECATION")
            val vibrator = getSystemService(VIBRATOR_SERVICE) as? Vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(14L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(14L)
            }
        } catch (_: Exception) {
        }
    }

    private fun launchVoiceInput() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    if (isArabicLayout) "ar-EG" else "en-US"
                )
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        isDeleting = false
        handler.removeCallbacks(deleteRunnable)
        super.onDestroy()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
