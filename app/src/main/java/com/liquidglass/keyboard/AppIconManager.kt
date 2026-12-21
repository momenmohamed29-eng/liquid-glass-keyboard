package com.liquidglass.keyboard

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

object AppIconManager {

    enum class IconStyle(val aliasName: String) {
        GLASS("com.liquidglass.keyboard.IconGlass"),
        DARK("com.liquidglass.keyboard.IconDark"),
        NEON("com.liquidglass.keyboard.IconNeon")
    }

    fun applyIcon(context: Context, selected: IconStyle) {
        val pm = context.packageManager
        val prefs = context.getSharedPreferences("liquid_glass_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("app_icon_style", selected.name).apply()

        IconStyle.entries.forEach { style ->
            val component = ComponentName(context.packageName, style.aliasName)
            val newState = if (style == selected) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            pm.setComponentEnabledSetting(
                component,
                newState,
                PackageManager.DONT_KILL_APP
            )
        }
    }

    fun currentIcon(context: Context): IconStyle {
        val prefs = context.getSharedPreferences("liquid_glass_prefs", Context.MODE_PRIVATE)
        val saved = prefs.getString("app_icon_style", IconStyle.GLASS.name)
        return runCatching { IconStyle.valueOf(saved ?: IconStyle.GLASS.name) }
            .getOrDefault(IconStyle.GLASS)
    }
}
