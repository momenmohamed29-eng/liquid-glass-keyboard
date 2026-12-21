package com.liquidglass.keyboard

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class LiquidGlassImeService : InputMethodService() {

    private var isArabicLayout = true
    private var isShifted = false
    private var isSensitiveField = false
    private var rootKeyboardView: View? = null
    private var suggestionChip: TextView? = null
    private var clipboardChip: TextView? = null
    private var statusBadge: TextView? = null

    private val arabicRows = listOf(
        listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د"),
        listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط"),
        listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ")
    )

    private val englishRows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("z", "x", "c", "v", "b", "n", "m")
    )

    override fun onCreateInputView(): View {
        val view = layoutInflater.inflate(R.layout.keyboard_liquid_glass, null)
        rootKeyboardView = view

        suggestionChip = view.findViewById(R.id.tv_suggestion_chip)
        clipboardChip = view.findViewById(R.id.tv_clipboard_chip)
        statusBadge = view.findViewById(R.id.tv_ime_mode_badge)

        applyThemeMode()
        buildKeyRows(view)
        bindUtilityKeys(view)
        refreshClipboardChip()

        return view
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        val variation = info?.inputType?.and(InputType.TYPE_MASK_VARIATION) ?: 0
        isSensitiveField =
            variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD

        applyThemeMode()
        refreshClipboardChip()
    }

    private fun applyThemeMode() {
        val prefs = getSharedPreferences("liquid_glass_prefs", MODE_PRIVATE)
        val liteMode = prefs.getBoolean("lite_mode", false)
        val zeroSensitive = prefs.getBoolean("zero_sensitive_capture", true)

        rootKeyboardView?.setBackgroundResource(
            if (liteMode) R.drawable.bg_lite_keyboard else R.drawable.bg_liquid_glass_keyboard
        )

        statusBadge?.text = when {
            isSensitiveField && zeroSensitive -> "🔒 Zero-OTP"
            liteMode -> "⚡ Lite"
            else -> "✨ Glass"
        }
    }

    private fun buildKeyRows(root: View) {
        val row1 = root.findViewById<LinearLayout>(R.id.row_keys_1)
        val row2 = root.findViewById<LinearLayout>(R.id.row_keys_2)
        val row3 = root.findViewById<LinearLayout>(R.id.row_keys_3)

        val rows = if (isArabicLayout) arabicRows else englishRows
        populateRow(row1, rows[0])
        populateRow(row2, rows[1])
        populateRow(row3, rows[2])

        root.layoutDirection = if (isArabicLayout) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
    }

    private fun populateRow(container: LinearLayout, keys: List<String>) {
        container.removeAllViews()
        val prefs = getSharedPreferences("liquid_glass_prefs", MODE_PRIVATE)
        val liteMode = prefs.getBoolean("lite_mode", false)

        for (rawKey in keys) {
            val label = if (!isArabicLayout && isShifted) rawKey.uppercase() else rawKey
            val keyBtn = Button(this).apply {
                text = label
                textSize = 16f
                setTextColor(0xFFFFFFFF.toInt())
                isAllCaps = false
                minWidth = 0
                minimumWidth = 0
                setPadding(0, 0, 0, 0)
                setBackgroundResource(if (liteMode) R.drawable.bg_lite_key else R.drawable.bg_glass_key)
                layoutParams = LinearLayout.LayoutParams(0, dpToPx(46), 1f).apply {
                    marginStart = dpToPx(2)
                    marginEnd = dpToPx(2)
                }
                setOnClickListener {
                    currentInputConnection?.commitText(label, 1)
                    suggestionChip?.text = if (isArabicLayout) "المقترحات: جاهز" else "Suggestions: Ready"
                }
            }
            container.addView(keyBtn)
        }
    }

    private fun bindUtilityKeys(root: View) {
        root.findViewById<Button>(R.id.btn_shift).setOnClickListener {
            if (!isArabicLayout) {
                isShifted = !isShifted
                buildKeyRows(root)
            }
        }

        root.findViewById<Button>(R.id.btn_lang).setOnClickListener {
            isArabicLayout = !isArabicLayout
            isShifted = false
            buildKeyRows(root)
        }

        root.findViewById<Button>(R.id.btn_space).setOnClickListener {
            currentInputConnection?.commitText(" ", 1)
        }

        root.findViewById<Button>(R.id.btn_backspace).setOnClickListener {
            val ic = currentInputConnection ?: return@setOnClickListener
            val selected = ic.getSelectedText(0)
            if (!selected.isNullOrEmpty()) {
                ic.commitText("", 1)
            } else {
                ic.deleteSurroundingText(1, 0)
            }
        }

        root.findViewById<Button>(R.id.btn_enter).setOnClickListener {
            val ic = currentInputConnection ?: return@setOnClickListener
            if (!ic.performEditorAction(EditorInfo.IME_ACTION_SEND)) {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
        }

        clipboardChip?.setOnClickListener {
            if (isSensitiveField) return@setOnClickListener
            val clipText = getClipboardText()
            if (!clipText.isNullOrEmpty()) {
                currentInputConnection?.commitText(clipText, 1)
            }
        }
    }

    private fun refreshClipboardChip() {
        val prefs = getSharedPreferences("liquid_glass_prefs", MODE_PRIVATE)
        val zeroSensitive = prefs.getBoolean("zero_sensitive_capture", true)
        if (isSensitiveField && zeroSensitive) {
            clipboardChip?.text = "حافظة محمية"
            return
        }
        val text = getClipboardText()
        clipboardChip?.text = if (text.isNullOrEmpty()) "الحافظة فارغة" else "لصق: ${text.take(18)}"
    }

    private fun getClipboardText(): String? {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = cm.primaryClip ?: return null
        if (clip.description?.hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN) == true && clip.itemCount > 0) {
            return clip.getItemAt(0).coerceToText(this)?.toString()
        }
        return null
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()
}
