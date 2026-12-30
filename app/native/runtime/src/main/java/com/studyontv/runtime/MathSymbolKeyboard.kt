package com.studyontv.runtime

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Full, categorized D-pad-friendly math keyboard shared by both TV answer-entry screens.
 * Symbols are inserted at the current selection; paired delimiters leave the cursor inside.
 */
object MathSymbolKeyboard {
    private data class Key(val label: String, val insertion: String = label, val cursorOffset: Int = insertion.length)
    private data class Category(val name: String, val keys: List<Key>)

    private val categories = listOf(
        Category("常用", listOf(
            Key("＋", "+"), Key("－", "-"), Key("×", "×"), Key("÷", "÷"), Key("＝", "="), Key("≠", "≠"),
            Key("≈", "≈"), Key("±", "±"), Key("％", "%"), Key("．", "."), Key("，", ","), Key("()", "()", 1),
            Key("≤", "≤"), Key("≥", "≥"), Key("∞", "∞"), Key("π", "π"), Key("°", "°"), Key("∴", "∴")
        )),
        Category("根式", listOf(
            Key("√( )", "√()", 2), Key("∛( )", "∛()", 2), Key("∜( )", "∜()", 2), Key("√", "√"),
            Key("∛", "∛"), Key("∜", "∜"), Key("ⁿ√", "ⁿ√"), Key("√x", "√x"),
            Key("²√", "²√"), Key("³√", "³√"), Key("⁴√", "⁴√"), Key("根号", "√()")
        )),
        Category("分数", listOf(
            Key("a⁄b", "a/b"), Key("½", "½"), Key("⅓", "⅓"), Key("⅔", "⅔"), Key("¼", "¼"), Key("¾", "¾"),
            Key("⅕", "⅕"), Key("⅖", "⅖"), Key("⅗", "⅗"), Key("⅘", "⅘"), Key("⅙", "⅙"), Key("⅛", "⅛")
        )),
        Category("幂次", listOf(
            Key("x²", "²"), Key("x³", "³"), Key("x⁴", "⁴"), Key("xⁿ", "ⁿ"), Key("x⁻¹", "⁻¹"), Key("x⁰", "⁰"),
            Key("²", "²"), Key("³", "³"), Key("⁴", "⁴"), Key("⁵", "⁵"), Key("⁺", "⁺"), Key("⁻", "⁻"),
            Key("₁", "₁"), Key("₂", "₂"), Key("₃", "₃"), Key("ₙ", "ₙ"), Key("log", "log"), Key("ln", "ln")
        )),
        Category("几何", listOf(
            Key("∠", "∠"), Key("°", "°"), Key("△", "△"), Key("□", "□"), Key("⊥", "⊥"), Key("∥", "∥"),
            Key("≌", "≌"), Key("∽", "∽"), Key("⌒", "⌒"), Key("⊙", "⊙"), Key("π", "π"), Key("r²", "r²")
        )),
        Category("更多", listOf(
            Key("∑", "∑"), Key("∏", "∏"), Key("∫", "∫"), Key("∬", "∬"), Key("∮", "∮"), Key("∆", "∆"),
            Key("θ", "θ"), Key("α", "α"), Key("β", "β"), Key("γ", "γ"), Key("λ", "λ"), Key("μ", "μ"),
            Key("φ", "φ"), Key("ω", "ω"), Key("ε", "ε"), Key("√", "√"), Key("∈", "∈"), Key("∉", "∉"),
            Key("∪", "∪"), Key("∩", "∩"), Key("∀", "∀"), Key("∃", "∃"), Key("[ ]", "[]", 1), Key("{ }", "{}", 1)
        ))
    )

    fun attach(context: Context, parent: LinearLayout, edit: EditText, dark: Boolean) {
        val dp = { value: Int -> (value * context.resources.displayMetrics.density).toInt() }
        val fg = if (dark) 0xFFF4F7FF.toInt() else 0xFF17243A.toInt()
        val muted = if (dark) 0xFFB8C7DE.toInt() else 0xFF53647B.toInt()
        val surface = if (dark) 0xFF1B2B49.toInt() else 0xFFE7EEF8.toInt()
        val surface2 = if (dark) 0xFF263B60.toInt() else 0xFFD4E2F5.toInt()
        val accent = if (dark) 0xFF168BFF.toInt() else 0xFF1769D2.toInt()

        fun shape(color: Int, focused: Boolean = false, selected: Boolean = false) = GradientDrawable().apply {
            setColor(if (selected) accent else color)
            cornerRadius = dp(10).toFloat()
            if (focused || selected) setStroke(dp(2), if (selected) 0xFF79D8FF.toInt() else accent)
        }
        fun style(button: Button, selected: Boolean = false) {
            button.isAllCaps = false
            button.minWidth = 0
            button.minimumWidth = 0
            button.minHeight = dp(42)
            button.minimumHeight = dp(42)
            button.setPadding(dp(7), dp(3), dp(7), dp(3))
            button.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            button.background = StateListDrawable().apply {
                addState(intArrayOf(android.R.attr.state_focused), shape(surface2, focused = true, selected = selected))
                addState(intArrayOf(), shape(surface, selected = selected))
            }
            button.setTextColor(if (selected) 0xFFFFFFFF.toInt() else fg)
            button.isFocusable = true
        }

        val section = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(12), 0, 0)
        }
        val toggle = Button(context).apply {
            text = "数学符号键盘  ▾"
            textSize = 16f
            style(this)
            setPadding(dp(18), dp(5), dp(18), dp(5))
        }
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(dp(8), dp(10), dp(8), dp(8))
            background = shape(surface)
        }
        val tabs = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val grid = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(10), 0, 0)
        }
        var selectedCategory = 0
        val tabButtons = ArrayList<Button>()

        fun insert(key: Key) {
            val start = edit.selectionStart.coerceAtLeast(0).coerceAtMost(edit.text.length)
            val end = edit.selectionEnd.coerceAtLeast(0).coerceAtMost(edit.text.length)
            val low = minOf(start, end)
            edit.text.replace(low, maxOf(start, end), key.insertion)
            edit.setSelection((low + key.cursorOffset).coerceIn(0, edit.text.length))
        }

        fun renderKeys() {
            grid.removeAllViews()
            val keys = categories[selectedCategory].keys
            val columns = 6
            keys.chunked(columns).forEach { group ->
                val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
                group.forEach { key ->
                    val button = Button(context).apply {
                        text = key.label
                        textSize = 18f
                        style(this)
                        contentDescription = key.label
                        setOnClickListener { insert(key) }
                    }
                    row.addView(button, LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                        leftMargin = dp(3); rightMargin = dp(3); bottomMargin = dp(6)
                    })
                }
                repeat(columns - group.size) {
                    row.addView(View(context), LinearLayout.LayoutParams(0, dp(48), 1f))
                }
                grid.addView(row, LinearLayout.LayoutParams(-1, -2))
            }
            if (grid.childCount > 0) {
                grid.post { (grid.getChildAt(0) as? LinearLayout)?.getChildAt(0)?.requestFocus() }
            }
        }

        categories.forEachIndexed { index, category ->
            val tab = Button(context).apply {
                text = category.name
                textSize = 15f
                style(this, selected = index == selectedCategory)
                setOnClickListener {
                    selectedCategory = index
                    tabButtons.forEachIndexed { i, b -> style(b, selected = i == selectedCategory) }
                    renderKeys()
                }
            }
            tabButtons.add(tab)
            tabs.addView(tab, LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                leftMargin = dp(3); rightMargin = dp(3)
            })
        }

        toggle.setOnClickListener {
            val opening = panel.visibility != View.VISIBLE
            panel.visibility = if (opening) View.VISIBLE else View.GONE
            toggle.text = if (opening) "数学符号键盘  ▴" else "数学符号键盘  ▾"
            if (opening) renderKeys()
        }
        val systemKeyboard = Button(context).apply {
            text = "系统键盘"
            textSize = 14f
            style(this)
            setOnClickListener { edit.requestFocus(); edit.performClick() }
        }
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(toggle, LinearLayout.LayoutParams(0, -2, 1f))
            addView(systemKeyboard, LinearLayout.LayoutParams(-2, -2).apply { leftMargin = dp(8) })
        }
        panel.addView(tabs, LinearLayout.LayoutParams(-1, -2))
        panel.addView(grid, LinearLayout.LayoutParams(-1, -2))
        section.addView(header, LinearLayout.LayoutParams(-1, -2))
        section.addView(panel, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        parent.addView(section, LinearLayout.LayoutParams(-1, -2))
    }
}
