package com.liquidglass.keyboard

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0B0F17"))
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Liquid Glass Keyboard"
            setTextColor(Color.WHITE)
            textSize = 24f
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "فعّل الكيبورد من الإعدادات ثم اختره كلوحة مفاتيح افتراضية"
            setTextColor(Color.parseColor("#B8C4D9"))
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 48)
        }

        val openSettingsBtn = Button(this).apply {
            text = "فتح إعدادات الكيبورد"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        }

        val pickerBtn = Button(this).apply {
            text = "اختيار لوحة المفاتيح"
            setOnClickListener {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
                imm.showInputMethodPicker()
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(openSettingsBtn)
        layout.addView(pickerBtn)

        setContentView(layout)
    }
}
