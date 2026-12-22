package com.liquidglass.keyboard

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.StateListDrawable

/**
 * Shared rendering primitives for every MOZERA glass surface.
 *
 * Keys, suggestion chips, toolbar actions, popups and settings cards all use
 * this material so their reflections, rims and opacity curve stay coherent.
 * Drawables are prepared when views are created; key touch transitions use
 * StateListDrawable and do not allocate new gradients on every tap.
 */
internal object GlassMaterial {

    fun color(context: Context, color: Int): Int {
        val alpha = GlassMaterialMath.adjustedAlpha(
            Color.alpha(color),
            KeyboardPrefs.getGlassOpacity(context)
        )
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }

    fun keyStateDrawable(
        context: Context,
        utility: Boolean,
        radiusDp: Int
    ): StateListDrawable = StateListDrawable().apply {
        addState(
            intArrayOf(android.R.attr.state_pressed),
            keyDrawable(context, utility, radiusDp, pressed = true)
        )
        addState(
            intArrayOf(),
            keyDrawable(context, utility, radiusDp, pressed = false)
        )
    }

    fun keyDrawable(
        context: Context,
        utility: Boolean,
        radiusDp: Int,
        pressed: Boolean
    ): LayerDrawable {
        val radius = dp(context, radiusDp).toFloat()
        val baseAlphas = when {
            pressed -> intArrayOf(0x68, 0x42, 0x28)
            utility -> intArrayOf(0x38, 0x24, 0x12)
            else -> intArrayOf(0x28, 0x18, 0x0E)
        }
        val base = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            baseAlphas.map { color(context, Color.argb(it, 255, 255, 255)) }.toIntArray()
        ).apply {
            cornerRadius = radius
            val rimAlpha = when {
                pressed -> 0xD8
                utility -> 0x70
                else -> 0x52
            }
            setStroke(dp(context, 1), color(context, Color.argb(rimAlpha, 255, 255, 255)))
        }
        val reflection = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                color(context, Color.argb(if (pressed) 0x58 else 0x42, 255, 255, 255)),
                color(context, Color.argb(0x18, 255, 255, 255)),
                color(context, Color.TRANSPARENT)
            )
        ).apply { cornerRadius = radius }
        val innerRim = GradientDrawable().apply {
            cornerRadius = radius
            setColor(Color.TRANSPARENT)
            setStroke(
                dp(context, 1),
                color(context, Color.argb(if (utility) 0x52 else 0x38, 255, 255, 255))
            )
        }
        return LayerDrawable(arrayOf(base, reflection, innerRim))
    }

    fun surfaceStateDrawable(
        context: Context,
        radiusDp: Int,
        emphasis: Boolean
    ): StateListDrawable = StateListDrawable().apply {
        addState(
            intArrayOf(android.R.attr.state_pressed),
            surfaceDrawable(context, radiusDp, emphasis, pressed = true)
        )
        addState(
            intArrayOf(),
            surfaceDrawable(context, radiusDp, emphasis, pressed = false)
        )
    }

    fun surfaceDrawable(
        context: Context,
        radiusDp: Int,
        emphasis: Boolean,
        pressed: Boolean = false
    ): LayerDrawable {
        val radius = dp(context, radiusDp).toFloat()
        val baseAlphas = when {
            pressed -> intArrayOf(0x58, 0x36, 0x1C)
            emphasis -> intArrayOf(0x34, 0x20, 0x10)
            else -> intArrayOf(0x28, 0x18, 0x0E)
        }
        val base = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            baseAlphas.map { color(context, Color.argb(it, 255, 255, 255)) }.toIntArray()
        ).apply {
            cornerRadius = radius
            setStroke(
                dp(context, 1),
                color(
                    context,
                    Color.argb(if (pressed) 0xC8 else if (emphasis) 0x72 else 0x58, 255, 255, 255)
                )
            )
        }
        val sheen = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                color(context, Color.argb(if (pressed) 0x60 else 0x42, 255, 255, 255)),
                color(context, Color.argb(0x12, 255, 255, 255)),
                color(context, Color.TRANSPARENT)
            )
        ).apply { cornerRadius = radius }
        val outline = GradientDrawable().apply {
            cornerRadius = radius
            setColor(Color.TRANSPARENT)
            setStroke(dp(context, 1), color(context, Color.argb(0x30, 255, 255, 255)))
        }
        return LayerDrawable(arrayOf(base, sheen, outline))
    }

    fun keyboardSurfaceDrawable(context: Context): LayerDrawable {
        val radii = floatArrayOf(
            dp(context, 22).toFloat(), dp(context, 22).toFloat(),
            dp(context, 22).toFloat(), dp(context, 22).toFloat(),
            dp(context, 12).toFloat(), dp(context, 12).toFloat(),
            dp(context, 12).toFloat(), dp(context, 12).toFloat()
        )
        val base = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                color(context, Color.argb(0x48, 255, 255, 255)),
                color(context, Color.argb(0x30, 255, 255, 255)),
                color(context, Color.argb(0x20, 255, 255, 255))
            )
        ).apply {
            cornerRadii = radii
            setStroke(dp(context, 1), color(context, Color.argb(0x88, 255, 255, 255)))
        }
        val sheen = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                color(context, Color.argb(0x30, 255, 255, 255)),
                color(context, Color.argb(0x0C, 255, 255, 255)),
                Color.TRANSPARENT
            )
        ).apply { cornerRadii = radii }
        val rim = GradientDrawable().apply {
            cornerRadii = radii
            setColor(Color.TRANSPARENT)
            setStroke(dp(context, 1), color(context, Color.argb(0x24, 255, 255, 255)))
        }
        return LayerDrawable(arrayOf(base, sheen, rim))
    }

    private fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()
}

/** Pure alpha math is kept separate so its behavior can be unit-tested. */
internal object GlassMaterialMath {
    fun adjustedAlpha(baseAlpha: Int, transparency: Int): Int {
        val multiplier = 1.55f - (transparency.coerceIn(0, 100) / 100f)
        return (baseAlpha.coerceIn(0, 255) * multiplier).toInt().coerceIn(0, 255)
    }
}
