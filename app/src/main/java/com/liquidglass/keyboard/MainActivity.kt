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
            setPadding(40, 64, 40, 64)
        }

        val title = TextView(this).apply {
            text = "Liquid Glass Keyboard"
            setTextColor(Color.WHITE)
            textSize = 26f
        }
        val subtitle = TextView(this).apply {
            text = "إعدادات الكيبورد الزجاجي: الارتفاع، الشفافية، الأرقام، الاهتزاز، والأيقونة"
            setTextColor(Color.parseColor("#A7B4C9"))
            textSize = 14f
            setPadding(0, 10, 0, 32)
        }
        root.addView(title)
        root.addView(subtitle)

        root.addView(makeActionButton("1. تفعيل الكيبورد من الإعدادات") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        root.addView(makeActionButton("2. اختيار Liquid Glass كلوحة افتراضية") {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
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
        val bg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 28f
            setColor(Color.parseColor("#1D293D"))
            setStroke(2, Color.parseColor("#55FFFFFF"))
        }
        return Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            background = bg
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 18 }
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
