package com.liquidglass.keyboard

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#070A10"))
            isFillViewport = true
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 30, 22, 36)
        }

        val title = TextView(this).apply {
            text = "MOZERA"
            setTextColor(Color.WHITE)
            textSize = 30f
            letterSpacing = 0.10f
        }
        val subtitle = TextView(this).apply {
            text = "مساعد الكتابة الذكي • لوحة مفاتيح MOZERA الزجاجية"
            setTextColor(Color.parseColor("#A7B4C9"))
            textSize = 14f
            setPadding(0, 10, 0, 32)
        }
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 18)
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.parseColor("#1B2A40"), Color.parseColor("#0D1421"))).apply {
                cornerRadius = 22f
                setStroke(1, Color.parseColor("#6687AE"))
            }
            elevation = 5f
        }
        hero.addView(title)
        hero.addView(subtitle)
        root.addView(hero)

        root.addView(makeActionButton("1. تفعيل الكيبورد من الإعدادات") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        root.addView(makeActionButton("2. اختيار MOZERA كلوحة افتراضية") {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        })

        root.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(2, 22, 2, 8)
            addView(TextView(this@MainActivity).apply {
                text = "اللغات والتخطيط"
                setTextColor(Color.WHITE)
                textSize = 18f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
            addView(TextView(this@MainActivity).apply {
                text = "إدارة لغات الكتابة وتوزيع المفاتيح"
                setTextColor(Color.parseColor("#8294AD"))
                textSize = 12f
            })
        })
        val languageStatus = TextView(this).apply {
            setTextColor(Color.parseColor("#BAE6FD"))
            textSize = 15f
            setPadding(0, 26, 0, 10)
        }
        fun refreshLanguageStatus() {
            val selected = KeyboardLanguages.find(KeyboardPrefs.getLanguageId(this))
            languageStatus.text = "لغة الكتابة الحالية: ${selected.name}"
        }
        refreshLanguageStatus()
        root.addView(languageStatus)
        val languageButton = makeActionButton("إدارة لغات الكتابة والدول") {
            showLanguageDialog(languageStatus)
        }
        root.addView(languageButton)
        root.addView(makeActionButton("نمط توزيع الكيبورد وشكل المفاتيح") {
            val options = arrayOf("Google Style", "iPhone Style", "Samsung Style")
            val styles = arrayOf("google", "ios", "samsung")
            val selected = styles.indexOf(KeyboardPrefs.getKeyboardStyle(this)).coerceAtLeast(0)
            AlertDialog.Builder(this)
                .setTitle("اختر النمط الأقرب لتعودك")
                .setSingleChoiceItems(options, selected) { dialog, which ->
                    KeyboardPrefs.setKeyboardStyle(this, styles[which])
                    dialog.dismiss()
                }
                .setNegativeButton("إغلاق", null)
                .show()
        })
        root.addView(makeActionButton("تخصيص وظيفة زر اللغة") {
            val options = arrayOf("التبديل الفوري للغة التالية", "فتح قائمة اللغات")
            val selected = if (KeyboardPrefs.getLanguageButtonAction(this) == "picker") 1 else 0
            AlertDialog.Builder(this)
                .setTitle("عند الضغط على زر 🌐")
                .setSingleChoiceItems(options, selected) { dialog, which ->
                    KeyboardPrefs.setLanguageButtonAction(this, if (which == 1) "picker" else "switch")
                    dialog.dismiss()
                }
                .setNegativeButton("إغلاق", null)
                .show()
        })
        root.addView(makeSwitch(
            "السحب أفقيًا على زر المسافة للتبديل بين اللغات",
            KeyboardPrefs.isSpaceSwipeLanguageEnabled(this)
        ) { KeyboardPrefs.setSpaceSwipeLanguageEnabled(this, it) })

        root.addView(makeActionButton("محتوى زر المسافة") {
            val modes = arrayOf("إظهار اللغة الحالية (AR / EN)", "إظهار رمز التطبيق", "إخفاء اللغة والرمز")
            val values = arrayOf("language", "brand", "hidden")
            val selected = values.indexOf(KeyboardPrefs.getSpacebarContent(this)).coerceAtLeast(0)
            AlertDialog.Builder(this)
                .setTitle("ماذا يظهر على زر المسافة؟")
                .setSingleChoiceItems(modes, selected) { dialog, which ->
                    KeyboardPrefs.setSpacebarContent(this, values[which])
                    dialog.dismiss()
                }
                .setNegativeButton("إغلاق", null)
                .show()
        })

        root.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(2, 22, 2, 8)
            addView(TextView(this@MainActivity).apply {
                text = "المظهر والتجربة"
                setTextColor(Color.WHITE)
                textSize = 18f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
            addView(TextView(this@MainActivity).apply {
                text = "تحكم في ارتفاع المفاتيح وشفافية الزجاج"
                setTextColor(Color.parseColor("#8294AD"))
                textSize = 12f
            })
        })
        val heightValue = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 15f
            setPadding(0, 28, 0, 8)
        }
        val heightSeek = SeekBar(this).apply {
            max = 32
            progress = KeyboardPrefs.getKeyHeightDp(this@MainActivity) - 42
        }
        fun refreshHeightLabel() {
            val dp = heightSeek.progress + 42
            heightValue.text = "ارتفاع المفاتيح: ${dp}dp"
        }
        refreshHeightLabel()
        heightSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                KeyboardPrefs.setKeyHeightDp(this@MainActivity, progress + 42)
                refreshHeightLabel()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
        root.addView(heightValue)
        root.addView(heightSeek)

        val opacityValue = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 15f
            setPadding(0, 24, 0, 8)
        }
        val opacitySeek = SeekBar(this).apply {
            max = 140
            progress = KeyboardPrefs.getGlassOpacity(this@MainActivity)
        }
        fun refreshOpacityLabel() {
            val pct = (opacitySeek.progress * 100) / 255
            opacityValue.text = "كثافة الزجاج (الشفافية): ${pct}%"
        }
        refreshOpacityLabel()
        opacitySeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                KeyboardPrefs.setGlassOpacity(this@MainActivity, progress)
                refreshOpacityLabel()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
        root.addView(opacityValue)
        root.addView(opacitySeek)

        val blurValue = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 15f
            setPadding(0, 24, 0, 8)
        }
        val blurSeek = SeekBar(this).apply {
            max = 80
            progress = KeyboardPrefs.getGlassBlur(this@MainActivity)
        }
        fun refreshBlurLabel() {
            blurValue.text = "قوة التغبيش (Android 12+): ${blurSeek.progress}"
        }
        refreshBlurLabel()
        blurSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                KeyboardPrefs.setGlassBlur(this@MainActivity, progress)
                refreshBlurLabel()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
        root.addView(blurValue)
        root.addView(blurSeek)

        root.addView(makeSwitch("إظهار صف الأرقام العلوي", KeyboardPrefs.isShowNumRow(this)) {
            KeyboardPrefs.setShowNumRow(this, it)
        })
        root.addView(makeSwitch("أرقام عربية (٠١٢٣٤٥٦٧٨٩)", KeyboardPrefs.isArabicDigits(this)) {
            KeyboardPrefs.setArabicDigits(this, it)
        })
        root.addView(makeSwitch("اهتزاز اللمس والمسح المطوّل", KeyboardPrefs.isHapticEnabled(this)) {
            KeyboardPrefs.setHapticEnabled(this, it)
        })

        root.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(2, 22, 2, 8)
            addView(TextView(this@MainActivity).apply {
                text = "هوية MOZERA"
                setTextColor(Color.WHITE)
                textSize = 18f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
            addView(TextView(this@MainActivity).apply {
                text = "شعار التطبيق وأيقونته"
                setTextColor(Color.parseColor("#8294AD"))
                textSize = 12f
            })
        })
        val iconStatus = TextView(this).apply {
            setTextColor(Color.parseColor("#BAE6FD"))
            textSize = 15f
            setPadding(0, 28, 0, 12)
        }
        fun refreshIconStatus() {
            val current = AppIconManager.currentIcon(this)
            iconStatus.text = "أيقونة التطبيق الحالية: ${current.name}"
        }
        refreshIconStatus()
        root.addView(iconStatus)

        root.addView(makeActionButton("أيقونة Liquid Glass") {
            AppIconManager.applyIcon(this, AppIconManager.IconStyle.GLASS)
            refreshIconStatus()
        })
        root.addView(makeActionButton("أيقونة داكنة (Dark)") {
            AppIconManager.applyIcon(this, AppIconManager.IconStyle.DARK)
            refreshIconStatus()
        })
        root.addView(makeActionButton("أيقونة نيون (Neon)") {
            AppIconManager.applyIcon(this, AppIconManager.IconStyle.NEON)
            refreshIconStatus()
        })

        scroll.addView(root)
        setContentView(scroll)
        if (intent.getBooleanExtra("open_language_settings", false)) {
            languageButton.post { languageButton.performClick() }
        }
        if (intent.getBooleanExtra("open_toolbar_customizer", false)) {
            scroll.post { showToolbarCustomizer() }
        }
    }

    private fun showToolbarCustomizer() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 12, 24, 8)
        }
        val hint = TextView(this).apply {
            text = "اسحب ترتيب الأدوات باستخدام الأسهم، وأضف أو احذف الأدوات. الترجمة موجودة افتراضيًا ويمكنك تغييرها."
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(0, 0, 0, 18)
        }
        content.addView(hint)
        val rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(rows)
        val countLabel = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(0, 18, 0, 4)
        }
        content.addView(countLabel)
        val countSeek = SeekBar(this).apply {
            max = 5
            progress = KeyboardPrefs.getToolbarVisibleCount(this@MainActivity) - 2
        }
        countLabel.text = "عدد الأيقونات الظاهرة: ${countSeek.progress + 2}"
        countSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                countLabel.text = "عدد الأيقونات الظاهرة: ${progress + 2}"
                KeyboardPrefs.setToolbarVisibleCount(this@MainActivity, progress + 2)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
        content.addView(countSeek)
        val dialog = AlertDialog.Builder(this)
            .setTitle("تخصيص شريط Liquid Glass")
            .setView(content)
            .setPositiveButton("تم", null)
            .create()

        fun renderRows() {
            rows.removeAllViews()
            val actions = KeyboardPrefs.getToolbarActions(this)
            actions.forEachIndexed { index, action ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                    setPadding(0, 5, 0, 5)
                }
                val label = TextView(this).apply {
                    text = toolbarActionName(action)
                    setTextColor(Color.WHITE)
                    textSize = 14f
                }
                row.addView(label, LinearLayout.LayoutParams(0, 44, 1f))
                fun smallButton(text: String, enabled: Boolean, click: () -> Unit) {
                    val button = Button(this).apply {
                        this.text = text
                        isEnabled = enabled
                        setOnClickListener { click() }
                    }
                    row.addView(button, LinearLayout.LayoutParams(44, 44))
                }
                smallButton("↑", index > 0) {
                    val changed = actions.toMutableList()
                    val item = changed.removeAt(index)
                    changed.add(index - 1, item)
                    KeyboardPrefs.setToolbarActions(this, changed)
                    renderRows()
                }
                smallButton("↓", index < actions.lastIndex) {
                    val changed = actions.toMutableList()
                    val item = changed.removeAt(index)
                    changed.add(index + 1, item)
                    KeyboardPrefs.setToolbarActions(this, changed)
                    renderRows()
                }
                smallButton("−", true) {
                    KeyboardPrefs.setToolbarActions(this, actions.filterNot { it == action })
                    renderRows()
                }
                rows.addView(row)
            }
        }
        renderRows()
        dialog.setButton(AlertDialog.BUTTON_NEUTRAL, "＋ إضافة أداة", null as android.content.DialogInterface.OnClickListener?)
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
                val existing = KeyboardPrefs.getToolbarActions(this)
                val available = KeyboardPrefs.allToolbarActions.filterNot { it in existing }
                if (available.isNotEmpty()) {
                    AlertDialog.Builder(this)
                        .setTitle("إضافة أداة")
                        .setItems(available.map { toolbarActionName(it) }.toTypedArray()) { _, which ->
                            KeyboardPrefs.setToolbarActions(this, existing + available[which])
                            renderRows()
                        }
                        .show()
                }
            }
        }
        dialog.show()
    }

    private fun toolbarActionName(action: String): String = when (action) {
        "translate" -> "الترجمة"
        "stickers" -> "الملصقات"
        "emoji" -> "الإيموجي"
        "clipboard" -> "الحافظة"
        "text_edit" -> "تعديل النص (نسخ/قص/لصق/تحديد الكل)"
        "voice" -> "الإملاء الصوتي"
        "settings" -> "الإعدادات"
        else -> action
    }

    private fun showLanguageDialog(status: TextView) {
        val languages = KeyboardLanguages.all
        val labels = languages.map { it.name }.toTypedArray()
        val selectedIndex = languages.indexOfFirst { it.id == KeyboardPrefs.getLanguageId(this) }
            .coerceAtLeast(0)
        AlertDialog.Builder(this)
            .setTitle("اختر لغة الكتابة")
            .setSingleChoiceItems(labels, selectedIndex) { dialog, which ->
                KeyboardPrefs.setLanguageId(this, languages[which].id)
                status.text = "لغة الكتابة الحالية: ${languages[which].name}"
                dialog.dismiss()
            }
            .setNegativeButton("إغلاق", null)
            .show()
    }

    private fun makeActionButton(label: String, onClick: () -> Unit): Button {
        val density = resources.displayMetrics.density
        val bg = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.parseColor("#263A55"), Color.parseColor("#172438"))).apply {
            cornerRadius = 18f * density
            setStroke((1 * density).toInt(), Color.parseColor("#6587AC"))
        }
        return Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 14f
            isAllCaps = false
            minHeight = (54 * density).toInt()
            setPadding((16 * density).toInt(), (12 * density).toInt(), (16 * density).toInt(), (12 * density).toInt())
            background = bg
            elevation = 2f * density
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = (10 * density).toInt() }
            setOnClickListener { onClick() }
        }
    }

    private fun makeSwitch(label: String, initial: Boolean, onChange: (Boolean) -> Unit): Switch {
        return Switch(this).apply {
            text = label
            isChecked = initial
            setTextColor(Color.WHITE)
            textSize = 15f
            setPadding(0, 22, 0, 12)
            setOnCheckedChangeListener { _, checked -> onChange(checked) }
        }
    }
}
