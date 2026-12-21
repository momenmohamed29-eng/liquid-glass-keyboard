package com.liquidglass.keyboard

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.RecognizerIntent
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class LiquidGlassImeService : InputMethodService() {

    private var isArabic = true
    private var isShift = false
    private var isSymbols = false
    private lateinit var rootView: LinearLayout

    private val handler = Handler(Looper.getMainLooper())
    private var backspaceRunnable: Runnable? = null

    private val numRow = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")

    private val arRow1 = listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د")
    private val arRow2 = listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط")
    private val arRow3 = listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ")

    private val enRow1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
    private val enRow2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
    private val enRow3 = listOf("z", "x", "c", "v", "b", "n", "m")

    private val symRow1 = listOf("@", "#", "$", "%", "&", "-", "+", "(", ")", "/")
    private val symRow2 = listOf("*", "\"", "'", ":", ";", "!", "?", "،", "؛", "؟")
    private val symRow3 = listOf("_", "=", "[", "]", "{", "}", "<", ">", "~")

    override fun onCreateInputView(): View {
        window?.window?.apply {
            addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
            setBackgroundDrawableResource(android.R.color.transparent)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setBackgroundBlurRadius(28)
            }
        }
        window?.window?.decorView?.setBackgroundColor(Color.TRANSPARENT)

        rootView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 10, 8, 18)
            setBackgroundColor(Color.parseColor("#26000000"))
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            textDirection = View.TEXT_DIRECTION_LTR
        }
        rebuildKeys()
        return rootView
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        window?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        window?.window?.decorView?.setBackgroundColor(Color.TRANSPARENT)
    }

    private fun rebuildKeys() {
        rootView.removeAllViews()
        rootView.addView(buildCharRow(numRow, compact = true))

        if (isSymbols) {
            rootView.addView(buildCharRow(symRow1))
            rootView.addView(buildCharRow(symRow2))
            rootView.addView(buildThirdRow(symRow3, showShift = false))
        } else {
            val r1 = if (isArabic) arRow1 else enRow1.map { if (isShift) it.uppercase() else it }
            val r2 = if (isArabic) arRow2 else enRow2.map { if (isShift) it.uppercase() else it }
            val r3 = if (isArabic) arRow3 else enRow3.map { if (isShift) it.uppercase() else it }
            rootView.addView(buildCharRow(r1))
            rootView.addView(buildCharRow(r2))
            rootView.addView(buildThirdRow(r3, showShift = !isArabic))
        }
        rootView.addView(buildBottomRow())
    }

    private fun buildCharRow(keys: List<String>, compact: Boolean = false): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = if (compact) 6 else 10 }
            keys.forEach { label ->
                val text = if (isArabic && compact) toArabicDigits(label) else label
                addView(makeKey(text, 1f, if (compact) "#26FFFFFF" else "#38FFFFFF", Color.WHITE, if (compact) 84 else 124) {
                    currentInputConnection?.commitText(text, 1)
                })
            }
        }
    }

    private fun buildThirdRow(keys: List<String>, showShift: Boolean): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 10 }

            if (showShift) {
                addView(makeKey(if (isShift) "⇧" else "↑", 1.3f, "#4DFFFFFF", Color.WHITE, 124) {
                    isShift = !isShift
                    rebuildKeys()
                })
            }

            keys.forEach { label ->
                addView(makeKey(label, 1f, "#38FFFFFF", Color.WHITE, 124) {
                    currentInputConnection?.commitText(label, 1)
                    if (isShift) {
                        isShift = false
                        rebuildKeys()
                    }
                })
            }

            val backspaceKey = makeKey("⌫", 1.5f, "#59FFFFFF", Color.WHITE, 124) {
                deleteOne()
            }
            backspaceKey.setOnLongClickListener {
                startBackspaceRepeat()
                true
            }
            backspaceKey.setOnTouchListener { _, event ->
                if (event.action == android.view.MotionEvent.ACTION_UP ||
                    event.action == android.view.MotionEvent.ACTION_CANCEL
                ) {
                    stopBackspaceRepeat()
                }
                false
            }
            addView(backspaceKey)
        }
    }

    private fun buildBottomRow(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            addView(makeKey(if (isSymbols) "ABC" else "?123", 1.2f, "#40FFFFFF", Color.WHITE, 124) {
                isSymbols = !isSymbols
                rebuildKeys()
            })
            addView(makeKey(if (isArabic) "EN" else "AR", 1.1f, "#40FFFFFF", Color.WHITE, 124) {
                isSymbols = false
                isArabic = !isArabic
                isShift = false
                rebuildKeys()
            })
            addView(makeKey("🎤", 1.0f, "#40FFFFFF", Color.WHITE, 124) {
                launchVoiceInput()
            })
            addView(makeKey(if (isArabic) "العربية" else "English", 3.1f, "#33FFFFFF", Color.WHITE, 124) {
                currentInputConnection?.commitText(" ", 1)
            })
            addView(makeKey("↵", 1.35f, "#66FFFFFF", Color.WHITE, 124) {
                sendEnterOrImeAction()
            })
        }
    }

    private fun deleteOne() {
        val ic = currentInputConnection ?: return
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            ic.deleteSurroundingText(1, 0)
        }
        vibrateTap()
    }

    private fun startBackspaceRepeat() {
        stopBackspaceRepeat()
        backspaceRunnable = object : Runnable {
            override fun run() {
                deleteOne()
                handler.postDelayed(this, 65L)
            }
        }
        handler.post(backspaceRunnable!!)
    }

    private fun stopBackspaceRepeat() {
        backspaceRunnable?.let { handler.removeCallbacks(it) }
        backspaceRunnable = null
    }

    private fun sendEnterOrImeAction() {
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo
        val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        val noAction = (info?.imeOptions?.and(EditorInfo.IME_FLAG_NO_ENTER_ACTION) ?: 0) != 0

        if (!noAction && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action)
        } else {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }

    private fun launchVoiceInput() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isArabic) "ar-EG" else "en-US")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "الإدخال الصوتي غير متاح على هذا الجهاز", Toast.LENGTH_SHORT).show()
        }
    }

    private fun vibrateTap() {
        try {
            val vibrator = getSystemService(VIBRATOR_SERVICE) as? Vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(12L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(12L)
            }
        } catch (_: Exception) {
        }
    }

    private fun toArabicDigits(input: String): String {
        val map = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return input.map { ch -> if (ch in '0'..'9') map[ch - '0'] else ch }.joinToString("")
    }

    private fun makeKey(
        label: String,
        weight: Float,
        bgHex: String,
        textColor: Int,
        heightPx: Int,
        onClick: () -> Unit
    ): TextView {
        val bg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 18f
            setColor(Color.parseColor(bgHex))
            setStroke(1, Color.parseColor("#55FFFFFF"))
        }
        return TextView(this).apply {
            text = label
            setTextColor(textColor)
            textSize = if (heightPx < 100) 14f else 18f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = bg
            layoutParams = LinearLayout.LayoutParams(0, heightPx, weight).apply {
                setMargins(4, 0, 4, 0)
            }
            setOnClickListener { onClick() }
        }
    }

    override fun onDestroy() {
        stopBackspaceRepeat()
        super.onDestroy()
    }
}
