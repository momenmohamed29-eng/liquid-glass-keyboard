package com.liquidglass.keyboard

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class LiquidGlassImeService : InputMethodService() {

    private var isArabic = true
    private var isShift = false
    private lateinit var rootView: LinearLayout

    private val arRow1 = listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د")
    private val arRow2 = listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط")
    private val arRow3 = listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ")

    private val enRow1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
    private val enRow2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
    private val enRow3 = listOf("z", "x", "c", "v", "b", "n", "m")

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
            setPadding(8, 12, 8, 18)
            setBackgroundColor(Color.parseColor("#26000000"))
            layoutDirection = View.LAYOUT_DIRECTION_LTR
        }
        rebuildKeys()
        return rootView
    }

    override fun onStartInputView(info: android.view.inputmethod.EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        window?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        window?.window?.decorView?.setBackgroundColor(Color.TRANSPARENT)
    }

    private fun rebuildKeys() {
        rootView.removeAllViews()

        val r1 = if (isArabic) arRow1 else enRow1.map { if (isShift) it.uppercase() else it }
        val r2 = if (isArabic) arRow2 else enRow2.map { if (isShift) it.uppercase() else it }
        val r3 = if (isArabic) arRow3 else enRow3.map { if (isShift) it.uppercase() else it }

        rootView.addView(buildCharRow(r1))
        rootView.addView(buildCharRow(r2))
        rootView.addView(buildThirdRow(r3))
        rootView.addView(buildBottomRow())
    }

    private fun buildCharRow(keys: List<String>): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 10 }
            keys.forEach { label ->
                addView(makeKey(label, 1f, "#38FFFFFF", Color.WHITE) {
                    currentInputConnection?.commitText(label, 1)
                })
            }
        }
    }

    private fun buildThirdRow(keys: List<String>): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 10 }

            if (!isArabic) {
                addView(makeKey(if (isShift) "⇧" else "↑", 1.3f, "#4DFFFFFF", Color.WHITE) {
                    isShift = !isShift
                    rebuildKeys()
                })
            }

            keys.forEach { label ->
                addView(makeKey(label, 1f, "#38FFFFFF", Color.WHITE) {
                    currentInputConnection?.commitText(label, 1)
                })
            }

            addView(makeKey("⌫", 1.45f, "#59FFFFFF", Color.WHITE) {
                currentInputConnection?.deleteSurroundingText(1, 0)
            })
        }
    }

    private fun buildBottomRow(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            addView(makeKey("?123", 1.25f, "#40FFFFFF", Color.WHITE) {
                currentInputConnection?.commitText("،", 1)
            })
            addView(makeKey(if (isArabic) "EN" else "AR", 1.2f, "#40FFFFFF", Color.WHITE) {
                isArabic = !isArabic
                isShift = false
                rebuildKeys()
            })
            addView(makeKey(if (isArabic) "العربية" else "English", 3.6f, "#33FFFFFF", Color.WHITE) {
                currentInputConnection?.commitText(" ", 1)
            })
            addView(makeKey("↵", 1.35f, "#66FFFFFF", Color.WHITE) {
                currentInputConnection?.sendKeyEvent(
                    android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER)
                )
            })
        }
    }

    private fun makeKey(
        label: String,
        weight: Float,
        bgHex: String,
        textColor: Int,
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
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = bg
            layoutParams = LinearLayout.LayoutParams(0, 128, weight).apply {
                setMargins(5, 0, 5, 0)
            }
            setOnClickListener { onClick() }
        }
    }
}
