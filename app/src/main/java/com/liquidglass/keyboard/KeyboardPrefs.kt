package com.liquidglass.keyboard

import android.content.Context

object KeyboardPrefs {
    private const val PREFS_NAME = "liquid_glass_prefs"
    private const val KEY_HEIGHT_DP = "key_height_dp"
    private const val KEY_OPACITY = "glass_opacity"
    private const val KEY_BLUR = "glass_blur"
    private const val KEY_SHOW_NUM_ROW = "show_num_row"
    private const val KEY_ARABIC_DIGITS = "arabic_digits"
    private const val KEY_HAPTIC = "haptic_enabled"
    private const val KEY_LANGUAGE = "keyboard_language"
    private const val KEY_LAST_ARABIC_LANGUAGE = "last_arabic_language"
    private const val KEY_LANGUAGE_BUTTON_ACTION = "language_button_action"
    private const val KEY_SPACE_SWIPE_LANGUAGE = "space_swipe_language"
    private const val KEY_KEYBOARD_STYLE = "keyboard_style"

    fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getKeyHeightDp(context: Context): Int =
        prefs(context).getInt(KEY_HEIGHT_DP, 54).coerceIn(42, 74)

    fun setKeyHeightDp(context: Context, value: Int) {
        prefs(context).edit().putInt(KEY_HEIGHT_DP, value.coerceIn(42, 74)).apply()
    }

    fun getGlassOpacity(context: Context): Int =
        prefs(context).getInt(KEY_OPACITY, 38).coerceIn(0, 140)

    fun setGlassOpacity(context: Context, value: Int) {
        prefs(context).edit().putInt(KEY_OPACITY, value.coerceIn(0, 140)).apply()
    }

    fun getGlassBlur(context: Context): Int =
        prefs(context).getInt(KEY_BLUR, 32).coerceIn(0, 80)

    fun setGlassBlur(context: Context, value: Int) {
        prefs(context).edit().putInt(KEY_BLUR, value.coerceIn(0, 80)).apply()
    }

    fun isShowNumRow(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SHOW_NUM_ROW, true)

    fun setShowNumRow(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_SHOW_NUM_ROW, enabled).apply()
    }

    fun isArabicDigits(context: Context): Boolean = isArabicDigits(context, true)

    fun isArabicDigits(context: Context, defaultValue: Boolean): Boolean =
        prefs(context).getBoolean(KEY_ARABIC_DIGITS, defaultValue)

    fun getLanguageId(context: Context): String =
        prefs(context).getString(KEY_LANGUAGE, "ar-EG") ?: "ar-EG"

    fun setLanguageId(context: Context, id: String) {
        val editor = prefs(context).edit().putString(KEY_LANGUAGE, id)
        if (KeyboardLanguages.find(id).isArabic) editor.putString(KEY_LAST_ARABIC_LANGUAGE, id)
        editor.apply()
    }

    fun getLastArabicLanguageId(context: Context): String =
        prefs(context).getString(KEY_LAST_ARABIC_LANGUAGE, "ar-EG") ?: "ar-EG"

    // "switch" is the simple default; "picker" opens the full language list.
    fun getLanguageButtonAction(context: Context): String =
        prefs(context).getString(KEY_LANGUAGE_BUTTON_ACTION, "switch") ?: "switch"

    fun setLanguageButtonAction(context: Context, action: String) {
        prefs(context).edit().putString(KEY_LANGUAGE_BUTTON_ACTION, if (action == "picker") "picker" else "switch").apply()
    }

    fun isSpaceSwipeLanguageEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SPACE_SWIPE_LANGUAGE, true)

    fun setSpaceSwipeLanguageEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_SPACE_SWIPE_LANGUAGE, enabled).apply()
    }

    fun getKeyboardStyle(context: Context): String =
        prefs(context).getString(KEY_KEYBOARD_STYLE, "google") ?: "google"

    fun setKeyboardStyle(context: Context, style: String) {
        val safeStyle = if (style in setOf("google", "ios", "samsung")) style else "google"
        prefs(context).edit().putString(KEY_KEYBOARD_STYLE, safeStyle).apply()
    }

    fun setArabicDigits(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ARABIC_DIGITS, enabled).apply()
    }

    fun isHapticEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_HAPTIC, true)

    fun setHapticEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_HAPTIC, enabled).apply()
    }
}
