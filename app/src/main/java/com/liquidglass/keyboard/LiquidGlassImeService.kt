package com.liquidglass.keyboard

import android.content.Intent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.RecognizerIntent
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.widget.LinearLayout
import android.widget.TextView

class LiquidGlassImeService : InputMethodService() {

    private val handler = Handler(Looper.getMainLooper())
    private val voiceResultReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val transcript = intent?.getStringExtra(VoiceInputActivity.EXTRA_TRANSCRIPT)
                ?.trim().orEmpty()
            if (transcript.isNotEmpty()) {
                (voiceInputConnection ?: currentInputConnection)?.commitText(transcript, 1)
                voiceInputConnection = null
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        val filter = IntentFilter(VoiceInputActivity.ACTION_VOICE_RESULT)
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(voiceResultReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(voiceResultReceiver, filter)
        }
    }
    private var isShiftActive = false
    private var isCapsLock = false
    private var isArabicLayout = false
    private var isSymbolsLayout = false
    private var isDeleting = false
    private var voiceInputConnection: InputConnection? = null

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

    // Arabic has no uppercase state, so its third row must not contain Shift.
    // Nine letters leave proper room for the two utility keys on that row.
    private val arabicRows = listOf(
        listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"),
        listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط"),
        listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز")
    )

    private val symbolRows = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("@", "#", "$", "%", "&", "-", "+", "(", ")", "/"),
        listOf("*", "\"", "'", ":", ";", "!", "?", "_", "=", "~")
    )

    override fun onCreateInputView(): View {
        val alpha = KeyboardPrefs.getGlassOpacity(this).coerceIn(0, 140)
        val keyHeightDp = KeyboardPrefs.getKeyHeightDp(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(dp(6), dp(6), dp(6), dp(8))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    Color.argb(235, 34, 51, 76),
                    Color.argb(225, 13, 22, 38),
                    Color.argb(245, 7, 12, 23)
                )
            ).apply {
                cornerRadii = floatArrayOf(
                    dp(22).toFloat(), dp(22).toFloat(), dp(22).toFloat(), dp(22).toFloat(),
                    dp(12).toFloat(), dp(12).toFloat(), dp(12).toFloat(), dp(12).toFloat()
                )
                setStroke(dp(1), 0x668EDCFF)
            }
            elevation = dp(8).toFloat()
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(7), dp(8), dp(9))
            background = glassPanelDrawable(dp(16), true)
            elevation = dp(3).toFloat()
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
        val voiceBtn = makeActionButton("🎤") { launchVoiceInput() }
        val settingsBtn = makeActionButton("⚙") {
            startActivity(Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }

        topBar.addView(langBtn)
        topBar.addView(spacer(dp(6)))
        topBar.addView(symBtn)
        topBar.addView(spacer(dp(6)))
        topBar.addView(voiceBtn)
        topBar.addView(spacer(dp(6)))
        topBar.addView(settingsBtn)
        root.addView(topBar)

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

        // Apply numeric-row and Arabic-digit preferences to the live keyboard.
        if (!isSymbolsLayout && KeyboardPrefs.isShowNumRow(this)) {
            val numberRow = LinearLayout(this).apply {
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
            val westernDigits = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
            val arabicDigits = listOf("١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩", "٠")
            val digits = if (isArabicLayout && KeyboardPrefs.isArabicDigits(this)) {
                arabicDigits
            } else {
                westernDigits
            }
            digits.forEach { digit ->
                numberRow.addView(makeKeyButton(digit) {
                    currentInputConnection?.commitText(digit, 1)
                }, weightedKey(1f))
            }
            keysContainer.addView(numberRow)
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

            // Center the nine-key home row instead of stretching its keys.
            if (rowIndex == 1 && !isSymbolsLayout && !isArabicLayout) {
                rowLayout.addView(spacer(0), LinearLayout.LayoutParams(0, 1, 0.5f))
            }

            // Shift is meaningful only for English letters.
            if (rowIndex == 2 && !isSymbolsLayout && !isArabicLayout) {
                rowLayout.addView(makeUtilityKey(if (isCapsLock) "⇪" else "⇧") {
                    if (isShiftActive) {
                        isCapsLock = !isCapsLock
                        isShiftActive = isCapsLock
                    } else {
                        isShiftActive = true
                    }
                    setInputView(onCreateInputView())
                }, weightedKey(1.35f))
            }

            row.forEach { key ->
                val label = if (!isArabicLayout && !isSymbolsLayout && (isShiftActive || isCapsLock)) {
                    key.uppercase()
                } else key
                rowLayout.addView(makeKeyButton(label) {
                    currentInputConnection?.commitText(label, 1)
                    if (isShiftActive && !isCapsLock && !isArabicLayout) {
                        isShiftActive = false
                        setInputView(onCreateInputView())
                    }
                }, weightedKey(1f))
            }

            if (rowIndex == 1 && !isSymbolsLayout && !isArabicLayout) {
                rowLayout.addView(spacer(0), LinearLayout.LayoutParams(0, 1, 0.5f))
            }

            if (rowIndex == 2) {
                if (isArabicLayout || isSymbolsLayout) {
                    rowLayout.addView(spacer(dp(5)))
                } else {
                    // The trailing spacer is deliberately narrow and consistent.
                    rowLayout.addView(spacer(dp(5)))
                }
                val deleteKey = makeUtilityKey("⌫") {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
                }
                deleteKey.setOnLongClickListener {
                    isDeleting = true
                    handler.post(deleteRunnable)
                    true
                }
                deleteKey.setOnTouchListener { _, event ->
                    if (event.action == MotionEvent.ACTION_UP ||
                        event.action == MotionEvent.ACTION_CANCEL
                    ) {
                        isDeleting = false
                        handler.removeCallbacks(deleteRunnable)
                    }
                    false
                }
                rowLayout.addView(deleteKey, weightedKey(1.35f))
            }

            keysContainer.addView(rowLayout)
        }

        root.addView(keysContainer)

        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(46)
            ).apply { topMargin = dp(4) }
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
            } else sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        }
        bottomRow.addView(spaceBtn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 4f))
        bottomRow.addView(spacer(dp(6)))
        bottomRow.addView(enterBtn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.3f))
        root.addView(bottomRow)

        return root
    }

    // TextView avoids Android Button's per-label minimum widths and built-in insets.
    // Every letter key now uses the same fixed height, weight, and drawable bounds.
    private fun makeKeyButton(text: String, onClick: () -> Unit): TextView =
        makeGlassKey(text, false, onClick)

    private fun makeUtilityKey(text: String, onClick: () -> Unit): TextView =
        makeGlassKey(text, true, onClick)

    private fun makeGlassKey(text: String, utility: Boolean, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = if (utility) 17f else 19f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            includeFontPadding = false
            minWidth = 0
            minHeight = 0
            setPadding(0, 0, 0, 0)
            background = glassKeyDrawable(utility, false)
            elevation = dp(if (utility) 3 else 2).toFloat()
            isClickable = true
            isFocusable = true
            setOnTouchListener { view, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        view.background = glassKeyDrawable(utility, true)
                        view.elevation = dp(1).toFloat()
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        view.background = glassKeyDrawable(utility, false)
                        view.elevation = dp(if (utility) 3 else 2).toFloat()
                    }
                }
                false
            }
            setOnClickListener {
                vibrateKey()
                onClick()
            }
        }
    }

    // Layered gradients create a glass-like body, a soft top reflection,
    // and a fine luminous rim without pretending to provide live backdrop blur.
    private fun glassKeyDrawable(utility: Boolean, pressed: Boolean): LayerDrawable {
        val radius = dp(if (utility) 13 else 11).toFloat()
        val baseColors = when {
            pressed -> intArrayOf(0xCC8BCBFF.toInt(), 0x88618CCB.toInt(), 0x66516D9B)
            utility -> intArrayOf(0x997CCBFF.toInt(), 0x66518FD0, 0x55446FA8)
            else -> intArrayOf(0x77FFFFFF, 0x44D9EEFF, 0x226D8FB8)
        }
        val base = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, baseColors).apply {
            cornerRadius = radius
            setStroke(dp(1), if (pressed) 0xCCFFFFFF.toInt() else 0x668FD8FF)
        }
        val reflection = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                if (pressed) 0x66FFFFFF else 0x55FFFFFF,
                0x18FFFFFF,
                0x00FFFFFF
            )
        ).apply {
            cornerRadius = radius
        }
        val rim = GradientDrawable().apply {
            cornerRadius = radius
            setColor(Color.TRANSPARENT)
            setStroke(dp(1), if (utility) 0x668FCBFF else 0x448ECAEA)
        }
        return LayerDrawable(arrayOf(base, reflection, rim))
    }

    private fun glassPanelDrawable(radiusDp: Int, accent: Boolean): LayerDrawable {
        val radius = dp(radiusDp).toFloat()
        val base = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(0x665F9BCB, 0x44314D70, 0x33202F49)
        ).apply {
            cornerRadius = radius
            setStroke(dp(1), if (accent) 0x778FD9FF else 0x448FD9FF)
        }
        val sheen = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(0x44FFFFFF, 0x10FFFFFF, 0x00FFFFFF)
        ).apply { cornerRadius = radius }
        val outline = GradientDrawable().apply {
            cornerRadius = radius
            setColor(Color.TRANSPARENT)
            setStroke(dp(1), 0x338FE0FF)
        }
        return LayerDrawable(arrayOf(base, sheen, outline))
    }

    private fun makeActionButton(text: String, onClick: () -> Unit): TextView =
        TextView(this).apply {
            this.text = text
            textSize = 13f
            setTextColor(0xFFE6F4FF.toInt())
            gravity = Gravity.CENTER
            includeFontPadding = false
            minWidth = 0
            setPadding(dp(8), dp(5), dp(8), dp(5))
            background = glassPanelDrawable(12, true)
            elevation = dp(3).toFloat()
            setOnClickListener {
                vibrateKey()
                onClick()
            }
        }

    private fun weightedKey(weight: Float): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
            leftMargin = dp(2)
            rightMargin = dp(2)
        }

    private fun spacer(width: Int): View =
        View(this).apply {
            layoutParams = LinearLayout.LayoutParams(width, 1)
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
        voiceInputConnection = currentInputConnection
        val intent = Intent(this, VoiceInputActivity::class.java).apply {
            putExtra(VoiceInputActivity.EXTRA_LANGUAGE, if (isArabicLayout) "ar-EG" else "en-US")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            startActivity(intent)
        } catch (_: Exception) {
            // The activity reports unavailable recognition providers to the user.
        }
    }

    override fun onDestroy() {
        isDeleting = false
        voiceInputConnection = null
        handler.removeCallbacks(deleteRunnable)
        try {
            unregisterReceiver(voiceResultReceiver)
        } catch (_: Exception) {
        }
        super.onDestroy()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
