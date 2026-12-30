package com.studyontv.runtime

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout

/**
 * Compact, D-pad-friendly math symbol panel shared by the native TV input screens.
 * It inserts at the current selection and leaves the draft/cursor intact.
 */
object MathSymbolKeyboard {
    private val rows = listOf(
        listOf("√", "π", "²", "³", "⁴", "ⁿ"),
        listOf("⁄", "×", "÷", "±", "≠", "≈"),
        listOf("≤", "≥", "∞", "∑", "∫", "θ"),
        listOf("α", "β", "γ", "Δ", "°", "()")
    )

    fun attach(
        context: Context,
        parent: LinearLayout,
        edit: EditText,
        dark: Boolean
    ) {
        val dp = { value: Int -> (value * context.resources.displayMetrics.density).toInt() }
        val fg = if (dark) 0xFFE8E8E8.toInt() else 0xFF1E1E1E.toInt()
        val muted = if (dark) 0xFFA3A3A3.toInt() else 0xFF666666.toInt()
        val surface = if (dark) 0xFF222222.toInt() else 0xFFFFFFFF.toInt()
        val surface2 = if (dark) 0xFF2A2A2A.toInt() else 0xFFE9E9E9.toInt()
        val stroke = if (dark) 0xB8E5E5E5.toInt() else 0x801E1E1E.toInt()

        fun shape(color: Int, focused: Boolean = false) = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(9).toFloat()
            if (focused) setStroke(dp(2), stroke)
        }

        val section = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(10), 0, 0)
        }
        val toggle = Button(context).apply {
            text = "数学符号  ▾"
            textSize = 15f
            isAllCaps = false
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            minWidth = 0
            minimumWidth = 0
            minHeight = dp(42)
            minimumHeight = dp(42)
            setPadding(dp(16), dp(4), dp(16), dp(4))
            isFocusable = true
            background = StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_focused), shape(surface2, true))
                addState(intArrayOf(), shape(surface))
            }
            setTextColor(ColorStateList(
                arrayOf(intArrayOf(android.R.attr.state_focused), intArrayOf()),
                intArrayOf(fg, muted)
            ))
        }
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            visibility = android.view.View.GONE
            setPadding(0, dp(8), 0, 0)
        }
        toggle.setOnClickListener {
            val opening = panel.visibility != android.view.View.VISIBLE
            panel.visibility = if (opening) android.view.View.VISIBLE else android.view.View.GONE
            toggle.text = if (opening) "数学符号  ▴" else "数学符号  ▾"
            if (opening && panel.childCount > 0) {
                val firstRow = panel.getChildAt(0) as? LinearLayout
                if (firstRow != null && firstRow.childCount > 0) firstRow.getChildAt(0).requestFocus()
            }
        }

        rows.forEach { symbols ->
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            symbols.forEach { symbol ->
                val button = Button(context).apply {
                    text = symbol
                    textSize = 18f
                    isAllCaps = false
                    typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                    minWidth = 0
                    minimumWidth = 0
                    minHeight = dp(44)
                    minimumHeight = dp(44)
                    setPadding(dp(2), 0, dp(2), 0)
                    isFocusable = true
                    background = StateListDrawable().apply {
                        addState(intArrayOf(android.R.attr.state_focused), shape(surface2, true))
                        addState(intArrayOf(), shape(surface))
                    }
                    setTextColor(fg)
                    contentDescription = if (symbol == "()") "括号" else symbol
                    setOnClickListener {
                        val start = edit.selectionStart.coerceAtLeast(0).coerceAtMost(edit.text.length)
                        val end = edit.selectionEnd.coerceAtLeast(0).coerceAtMost(edit.text.length)
                        val insertion = if (symbol == "()") "()" else symbol
                        edit.text.replace(minOf(start, end), maxOf(start, end), insertion)
                        val cursor = minOf(start, end) + if (symbol == "()") 1 else insertion.length
                        edit.setSelection(cursor.coerceAtMost(edit.text.length))
                    }
                }
                row.addView(button, LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                    leftMargin = dp(3)
                    rightMargin = dp(3)
                    bottomMargin = dp(5)
                })
            }
            panel.addView(row, LinearLayout.LayoutParams(-1, -2))
        }

        section.addView(toggle, LinearLayout.LayoutParams(-2, -2))
        section.addView(panel, LinearLayout.LayoutParams(-1, -2))
        parent.addView(section, LinearLayout.LayoutParams(-1, -2))
    }
}
