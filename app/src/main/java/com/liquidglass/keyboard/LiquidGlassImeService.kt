package com.liquidglass.keyboard

import android.content.Intent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.content.ClipData
import android.content.ClipboardManager
import android.app.AlertDialog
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
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.HorizontalScrollView
import android.text.InputType

class LiquidGlassImeService : InputMethodService() {

    private val handler = Handler(Looper.getMainLooper())
    private val voiceResultReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val transcript = intent?.getStringExtra(VoiceInputActivity.EXTRA_TRANSCRIPT)
                ?.trim().orEmpty()
            if (transcript.isNotEmpty()) showVoiceReviewDialog(transcript)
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
    private var isSymbolsLayout = false
    private var isEmojiPanelVisible = false
    private var isStickerPanelVisible = false
    private val currentLanguage: KeyboardLanguage
        get() = KeyboardLanguages.find(KeyboardPrefs.getLanguageId(this))
    private var isDeleting = false
    private var voiceInputConnection: InputConnection? = null
    private var toolbarView: LinearLayout? = null
    private var suggestionStrip: LinearLayout? = null
    private var spacebarMarkView: TextView? = null
    private val hideBrandMarkRunnable = Runnable { hideBrandMark() }

    private val deleteRunnable = object : Runnable {
        override fun run() {
            if (!isDeleting) return
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            handler.postDelayed(this, 65L)
        }
    }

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

        val toolbarActions = KeyboardPrefs.getToolbarActions(this)
        val visibleToolbarActions = toolbarActions.take(minOf(3, KeyboardPrefs.getToolbarVisibleCount(this)))
        visibleToolbarActions.forEach { action ->
            val button = makeActionButton(toolbarIcon(action)) { runToolbarAction(action) }
            topBar.addView(button, LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                leftMargin = dp(2)
                rightMargin = dp(2)
            })
        }
        val brandControl = makeActionButton("M") { showQuickActions() }.apply {
            textSize = 19f
            typeface = android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.BOLD)
            setTextColor(Color.WHITE)
            letterSpacing = -0.06f
            setShadowLayer(dp(4).toFloat(), 0f, 0f, 0xAAFF263F.toInt())
            contentDescription = "MOZERA Quick Center"
        }
        topBar.addView(brandControl, LinearLayout.LayoutParams(dp(44), dp(42)).apply {
            leftMargin = dp(3)
            rightMargin = dp(3)
        })
        topBar.addView(makeActionButton("⚙") {
            startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }, LinearLayout.LayoutParams(dp(42), dp(42)))
        val microphoneButton = makeActionButton("🎙") { launchVoiceInput() }.apply {
            textSize = 19f
            contentDescription = "الإملاء الصوتي"
        }
        topBar.addView(microphoneButton, LinearLayout.LayoutParams(dp(44), dp(42)).apply {
            leftMargin = dp(3)
            rightMargin = dp(3)
        })
        topBar.layoutDirection = if (currentLanguage.isArabic) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        toolbarView = topBar
        root.addView(topBar)

        val suggestionScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(48)
            ).apply { topMargin = dp(3); bottomMargin = dp(2) }
        }
        val suggestions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), dp(2), dp(2), dp(2))
        }
        suggestionScroll.addView(suggestions)
        suggestionStrip = suggestions
        root.addView(suggestionScroll)

        if (isEmojiPanelVisible || isStickerPanelVisible) {
            val emojiPanel = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                setPadding(0, dp(7), 0, dp(7))
            }
            (if (isStickerPanelVisible) listOf("🌟", "💎", "🎉", "❤️", "🔥", "👏", "😍", "😂") else listOf("😀", "😂", "🥰", "😍", "😊", "👍", "❤️", "🔥")).forEach { emoji ->
                val emojiKey = makeActionButton(emoji) {
                    currentInputConnection?.commitText(emoji, 1)
                    isEmojiPanelVisible = false
                    isStickerPanelVisible = false
                    setInputView(onCreateInputView())
                }
                emojiPanel.addView(emojiKey, LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                    leftMargin = dp(2)
                    rightMargin = dp(2)
                })
            }
            root.addView(emojiPanel)
        }

        val keysContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val activeRows = if (isSymbolsLayout) symbolRows else currentLanguage.rows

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
            val digits = if (
                currentLanguage.isArabic &&
                KeyboardPrefs.isArabicDigits(this, !currentLanguage.useWesternDigitsByDefault)
            ) arabicDigits else westernDigits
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
            if (rowIndex == 1 && !isSymbolsLayout && !currentLanguage.isArabic) {
                rowLayout.addView(spacer(0), LinearLayout.LayoutParams(0, 1, 0.5f))
            }

            // Shift is meaningful only for English letters.
            if (rowIndex == 2 && !isSymbolsLayout && !currentLanguage.isArabic) {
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
                val label = if (!currentLanguage.isArabic && !isSymbolsLayout && (isShiftActive || isCapsLock)) {
                    key.uppercase()
                } else key
                rowLayout.addView(makeKeyButton(label) {
                    currentInputConnection?.commitText(label, 1)
                    if (isShiftActive && !isCapsLock && !currentLanguage.isArabic) {
                        isShiftActive = false
                        setInputView(onCreateInputView())
                    }
                }, weightedKey(1f))
            }

            if (rowIndex == 1 && !isSymbolsLayout && !currentLanguage.isArabic) {
                rowLayout.addView(spacer(0), LinearLayout.LayoutParams(0, 1, 0.5f))
            }

            if (rowIndex == 2) {
                if (currentLanguage.isArabic || isSymbolsLayout) {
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

        val fallbackSpaceLabel = if (currentLanguage.isArabic) "مسافة" else "Space"
        val spacebarContent = when (KeyboardPrefs.getSpacebarContent(this)) {
            "brand" -> "M" // Temporary MOZERA monogram; final vector mark is a separate design task.
            "hidden" -> fallbackSpaceLabel
            else -> if (currentLanguage.isArabic) "AR" else "EN"
        }
        val spaceBtn = makeKeyButton(spacebarContent) {
            currentInputConnection?.commitText(" ", 1)
        }.apply {
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, if (spacebarContent == "M") 19f else if (spacebarContent.isBlank()) 8f else 13f)
            if (spacebarContent == "M") {
                typeface = android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.BOLD)
                letterSpacing = -0.06f
                setTextColor(Color.WHITE)
                setShadowLayer(dp(3).toFloat(), 0f, 0f, 0x99FF263F.toInt())
            }
            contentDescription = if (spacebarContent == "M") "MOZERA" else "Space"
        }
        spacebarMarkView = spaceBtn.takeIf { spacebarContent == "M" }
        if (spacebarContent == "M") {
            handler.removeCallbacks(hideBrandMarkRunnable)
            handler.postDelayed(hideBrandMarkRunnable, 4500L)
        }
        var spaceDownX = 0f
        spaceBtn.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    revealBrandMark()
                    spaceDownX = event.rawX
                    view.background = glassKeyDrawable(false, true)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val distance = event.rawX - spaceDownX
                    view.background = glassKeyDrawable(false, false)
                    if (KeyboardPrefs.isSpaceSwipeLanguageEnabled(this) && kotlin.math.abs(distance) >= dp(42)) {
                        switchPrimaryLanguage()
                    } else {
                        vibrateKey()
                        currentInputConnection?.commitText(" ", 1)
                    }
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    view.background = glassKeyDrawable(false, false)
                    true
                }
                else -> true
            }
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
        val emojiBtn = makeActionButton("☺") {
            isEmojiPanelVisible = !isEmojiPanelVisible
            setInputView(onCreateInputView())
        }
        val quickLanguageBtn = makeActionButton("🌐") {
            if (KeyboardPrefs.getLanguageButtonAction(this) == "picker") showLanguagePicker()
            else switchPrimaryLanguage()
        }
        bottomRow.layoutDirection = View.LAYOUT_DIRECTION_LTR
        bottomRow.addView(emojiBtn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.85f))
        bottomRow.addView(spacer(dp(4)))
        bottomRow.addView(quickLanguageBtn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.85f))
        bottomRow.addView(spacer(dp(4)))
        bottomRow.addView(spaceBtn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 3.5f))
        bottomRow.addView(spacer(dp(4)))
        bottomRow.addView(enterBtn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.1f))
        root.addView(bottomRow)
        updateSmartSuggestions()

        return root
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        updateSmartSuggestions()
    }

    private fun updateSmartSuggestions() {
        val strip = suggestionStrip ?: return
        val toolbar = toolbarView ?: return
        val editor = currentInputEditorInfo
        val inputType = editor?.inputType ?: 0
        val variation = inputType and android.text.InputType.TYPE_MASK_VARIATION
        val isSensitive = variation == android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            variation == android.text.InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
            variation == android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
        val before = if (isSensitive) null else currentInputConnection?.getTextBeforeCursor(100, 0)?.toString()
        val word = before?.takeWhileFromEnd { it.isLetter() }.orEmpty()
        val suggestions = if (word.isBlank()) emptyList() else
            SmartSuggestionEngine.suggest(word, currentLanguage.isArabic)
        strip.removeAllViews()
        suggestions.forEach { suggestion ->
            val chip = makeActionButton(suggestion) {
                val connection = currentInputConnection ?: return@makeActionButton
                connection.deleteSurroundingText(word.length, 0)
                connection.commitText(suggestion, 1)
            }
            strip.addView(chip, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                dp(40)
            ).apply { leftMargin = dp(3); rightMargin = dp(3) })
        }
        val scroll = strip.parent as? HorizontalScrollView
        val hasSuggestions = suggestions.isNotEmpty()
        toolbar.visibility = View.VISIBLE
        scroll?.visibility = if (hasSuggestions) View.VISIBLE else View.GONE
    }

    private fun String.takeWhileFromEnd(predicate: (Char) -> Boolean): String {
        var index = length
        while (index > 0 && predicate(this[index - 1])) index--
        return substring(index)
    }

    private fun revealBrandMark() {
        val mark = spacebarMarkView ?: return
        if (KeyboardPrefs.getSpacebarContent(this) != "brand") return
        handler.removeCallbacks(hideBrandMarkRunnable)
        mark.text = "M"
        mark.textSize = 19f
        mark.alpha = 0f
        mark.scaleX = 0.72f
        mark.scaleY = 0.72f
        mark.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(180L).start()
        mark.setShadowLayer(dp(5).toFloat(), 0f, 0f, 0xCCFF263F.toInt())
        handler.postDelayed(hideBrandMarkRunnable, 4200L)
    }

    private fun hideBrandMark() {
        val mark = spacebarMarkView ?: return
        if (KeyboardPrefs.getSpacebarContent(this) != "brand") return
        mark.animate().alpha(0f).scaleX(0.82f).scaleY(0.82f).setDuration(220L).withEndAction {
            if (KeyboardPrefs.getSpacebarContent(this) == "brand") {
                mark.text = if (currentLanguage.isArabic) "مسافة" else "Space"
                mark.textSize = 11f
                mark.alpha = 0.78f
                mark.scaleX = 1f
                mark.scaleY = 1f
                mark.setShadowLayer(0f, 0f, 0f, Color.TRANSPARENT)
            }
        }.start()
    }

    private fun showQuickActions() {
        val actions = listOf(
            "voice", "translate", "clipboard", "text_edit",
            "emoji", "stickers", "settings"
        )
        val labels = arrayOf(
            "الإملاء الصوتي والمراجعة", "الترجمة", "الحافظة",
            "أدوات تحرير النص", "الإيموجي", "الملصقات", "إعدادات MOZERA"
        )
        AlertDialog.Builder(this)
            .setTitle("MOZERA • مركز الأدوات")
            .setItems(labels) { _, which ->
                if (which == 6) {
                    startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } else runToolbarAction(actions[which])
            }
            .setNegativeButton("إغلاق", null)
            .show()
    }

    private fun toolbarIcon(action: String): String = when (action) {
        "translate" -> "文"
        "stickers" -> "✦"
        "emoji" -> "☺"
        "clipboard" -> "▣"
        "text_edit" -> "✂"
        "voice" -> "🎤"
        "settings" -> "⚙"
        else -> "•"
    }

    private fun toolbarLabel(action: String): String = when (action) {
        "translate" -> "ترجمة"
        "stickers" -> "ملصقات"
        "emoji" -> "إيموجي"
        "clipboard" -> "الحافظة"
        "text_edit" -> "تعديل النص"
        "voice" -> "إملاء صوتي"
        "settings" -> "الإعدادات"
        else -> action
    }

    private fun runToolbarAction(action: String) {
        when (action) {
            "translate" -> {
                val selected = currentInputConnection?.getSelectedText(0)?.toString().orEmpty()
                val text = if (selected.isNotBlank()) selected else
                    currentInputConnection?.getTextBeforeCursor(500, 0)?.toString().orEmpty()
                if (text.isBlank()) {
                    showToolbarMessage("اكتب النص أو حدده أولاً للترجمة")
                } else {
                    translateInKeyboard(text)
                }
            }
            "stickers" -> {
                isStickerPanelVisible = true
                isEmojiPanelVisible = false
                setInputView(onCreateInputView())
            }
            "emoji" -> {
                isEmojiPanelVisible = true
                isStickerPanelVisible = false
                setInputView(onCreateInputView())
            }
            "clipboard" -> showClipboardDialog()
            "text_edit" -> showTextEditDialog()
            "voice" -> launchVoiceInput()
            "settings" -> startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    private var activeTranslator: Translator? = null

    private fun translateInKeyboard(source: String) {
        val sourceLanguage = if (currentLanguage.isArabic) {
            com.google.mlkit.nl.translate.TranslateLanguage.ARABIC
        } else {
            com.google.mlkit.nl.translate.TranslateLanguage.ENGLISH
        }
        val targetLanguage = if (currentLanguage.isArabic) {
            com.google.mlkit.nl.translate.TranslateLanguage.ENGLISH
        } else {
            com.google.mlkit.nl.translate.TranslateLanguage.ARABIC
        }
        activeTranslator?.close()
        val translator = Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(sourceLanguage)
                .setTargetLanguage(targetLanguage)
                .build()
        )
        activeTranslator = translator
        showToolbarMessage("جاري تجهيز الترجمة داخل MOZERA…")
        translator.downloadModelIfNeeded()
            .addOnSuccessListener {
                translator.translate(source)
                    .addOnSuccessListener { translated ->
                        if (activeTranslator !== translator) return@addOnSuccessListener
                        val preview = android.widget.EditText(this).apply {
                            setText(translated)
                            setSelection(text.length)
                            textSize = 18f
                            setPadding(dp(14), dp(12), dp(14), dp(12))
                            minLines = 2
                            maxLines = 6
                        }
                        AlertDialog.Builder(this)
                            .setTitle("الترجمة • MOZERA")
                            .setView(preview)
                            .setPositiveButton("إدراج الترجمة") { _, _ ->
                                currentInputConnection?.commitText(preview.text.toString(), 1)
                            }
                            .setNegativeButton("إغلاق", null)
                            .show()
                    }
                    .addOnFailureListener {
                        showToolbarMessage("تعذرت الترجمة. تحقق من اتصال الإنترنت وحاول مجددًا.")
                    }
            }
            .addOnFailureListener {
                showToolbarMessage("تعذر تنزيل نموذج الترجمة. تحقق من اتصال الإنترنت.")
            }
    }

    private fun showClipboardDialog() {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val text = if (clipboard.hasPrimaryClip()) {
            clipboard.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString().orEmpty()
        } else ""
        val options = if (text.isBlank()) arrayOf("لا يوجد نص حالي في الحافظة") else arrayOf("لصق النص الحالي", "نسخ النص المحدد")
        AlertDialog.Builder(this)
            .setTitle("الحافظة")
            .setItems(options) { _, which ->
                if (text.isNotBlank() && which == 0) currentInputConnection?.commitText(text, 1)
                else if (which == 1) copySelectedText()
            }
            .setNegativeButton("إغلاق", null)
            .show()
    }

    private fun showTextEditDialog() {
        val actions = arrayOf("نسخ", "قص", "لصق", "تحديد الكل")
        val ids = intArrayOf(android.R.id.copy, android.R.id.cut, android.R.id.paste, android.R.id.selectAll)
        AlertDialog.Builder(this)
            .setTitle("تعديل النص")
            .setItems(actions) { _, which ->
                currentInputConnection?.performContextMenuAction(ids[which])
            }
            .show()
    }

    private fun copySelectedText() {
        currentInputConnection?.performContextMenuAction(android.R.id.copy)
    }

    private fun showToolbarMessage(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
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
                        revealBrandMark()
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
        val style = KeyboardPrefs.getKeyboardStyle(this)
        val radiusDp = when (style) {
            "ios" -> if (utility) 16 else 14
            "samsung" -> if (utility) 10 else 8
            else -> if (utility) 13 else 11
        }
        val radius = dp(radiusDp).toFloat()
        val baseColors = when {
            pressed -> intArrayOf(0xCC8BCBFF.toInt(), 0x88618CCB.toInt(), 0x66516D9B)
            utility && style == "samsung" -> intArrayOf(0xAA78B7F8.toInt(), 0x88629CE0.toInt(), 0x66517DBB)
            utility && style == "ios" -> intArrayOf(0x887A91A8.toInt(), 0x665E7188, 0x55495D76)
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

    private fun switchPrimaryLanguage() {
        val nextId = if (currentLanguage.isArabic) {
            "en-US"
        } else {
            KeyboardPrefs.getLastArabicLanguageId(this)
        }
        KeyboardPrefs.setLanguageId(this, nextId)
        isShiftActive = false
        isCapsLock = false
        isSymbolsLayout = false
        setInputView(onCreateInputView())
    }

    private fun showLanguagePicker() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra("open_language_settings", true)
        }
        startActivity(intent)
    }

    private fun showVoiceReviewDialog(transcript: String) {
        val editor = android.widget.EditText(this).apply {
            setText(transcript)
            setSelection(text.length)
            textSize = 18f
            setPadding(dp(14), dp(12), dp(14), dp(12))
            hint = "راجع النص قبل إدراجه"
            minLines = 2
            maxLines = 6
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(8), dp(18), 0)
            addView(editor, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
            addView(makeActionButton("تنسيق سريع للنص") {
                editor.setText(VoiceTextFormatter.normalize(editor.text.toString()))
                editor.setSelection(editor.text.length)
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42)).apply {
                topMargin = dp(8)
            })
        }
        AlertDialog.Builder(this)
            .setTitle("راجع كلامك قبل الإرسال")
            .setMessage("النص الذي تم التعرف عليه — يمكنك تعديله ثم إدراجه بعلامة الصح.")
            .setView(container)
            .setPositiveButton("✓ إدراج النص") { _, _ ->
                val finalText = editor.text.toString().trim()
                if (finalText.isNotEmpty()) (voiceInputConnection ?: currentInputConnection)?.commitText(finalText, 1)
                voiceInputConnection = null
            }
            .setNegativeButton("إلغاء") { _, _ -> voiceInputConnection = null }
            .setOnCancelListener { voiceInputConnection = null }
            .show()
    }

    private fun launchVoiceInput() {
        voiceInputConnection = currentInputConnection
        val intent = Intent(this, VoiceInputActivity::class.java).apply {
            putExtra(VoiceInputActivity.EXTRA_LANGUAGE, currentLanguage.localeTag)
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
        activeTranslator?.close()
        activeTranslator = null
        try {
            unregisterReceiver(voiceResultReceiver)
        } catch (_: Exception) {
        }
        super.onDestroy()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
