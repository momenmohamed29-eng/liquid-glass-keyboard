package com.liquidglass.keyboard

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.switchmaterial.SwitchMaterial

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("liquid_glass_prefs", MODE_PRIVATE)

        val openImeSettingsBtn = findViewById<Button>(R.id.btn_open_ime_settings)
        val liteModeSwitch = findViewById<SwitchMaterial>(R.id.switch_lite_mode)
        val zeroSensitiveSwitch = findViewById<SwitchMaterial>(R.id.switch_zero_sensitive)
        val btMicSwitch = findViewById<SwitchMaterial>(R.id.switch_bt_mic)
        val autoCorrectSwitch = findViewById<SwitchMaterial>(R.id.switch_auto_correct)
        val refreshSpinner = findViewById<Spinner>(R.id.spinner_refresh_rate)
        val langSpinner = findViewById<Spinner>(R.id.spinner_app_language)
        val statusText = findViewById<TextView>(R.id.tv_status_hint)

        val refreshOptions = listOf("Auto", "60Hz", "90Hz", "120Hz")
        refreshSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, refreshOptions)

        val langOptions = listOf("System Default", "العربية", "English", "Français", "Español", "Deutsch")
        langSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, langOptions)

        liteModeSwitch.isChecked = prefs.getBoolean("lite_mode", false)
        zeroSensitiveSwitch.isChecked = prefs.getBoolean("zero_sensitive_capture", true)
        btMicSwitch.isChecked = prefs.getBoolean("bt_mic_enabled", true)
        autoCorrectSwitch.isChecked = prefs.getBoolean("auto_correct_enabled", true)

        refreshSpinner.setSelection(prefs.getInt("refresh_rate_idx", 0).coerceIn(0, refreshOptions.lastIndex))
        langSpinner.setSelection(prefs.getInt("app_lang_idx", 0).coerceIn(0, langOptions.lastIndex))

        fun updateStatus() {
            val modeLabel = if (liteModeSwitch.isChecked) "Lite Mode (Flat / Low-End)" else "Liquid Glass (Full)"
            val hz = refreshOptions[refreshSpinner.selectedItemPosition]
            statusText.text = "Active Profile: $modeLabel • Refresh: $hz • Zero-OTP: ON"
        }

        liteModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("lite_mode", isChecked).apply()
            updateStatus()
        }

        zeroSensitiveSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("zero_sensitive_capture", isChecked).apply()
            updateStatus()
        }

        btMicSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("bt_mic_enabled", isChecked).apply()
        }

        autoCorrectSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("auto_correct_enabled", isChecked).apply()
        }

        refreshSpinner.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                prefs.edit().putInt("refresh_rate_idx", position).apply()
                updateStatus()
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })

        langSpinner.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                prefs.edit().putInt("app_lang_idx", position).apply()
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })

        openImeSettingsBtn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        updateStatus()
    }
}
