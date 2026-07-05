package com.example.alcoholtracker

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.time.LocalDate

class MainActivity : AppCompatActivity() {

    private val prefs by lazy { getSharedPreferences("alcohol", Context.MODE_PRIVATE) }
    private val todayKey get() = "total_${LocalDate.now()}"

    private lateinit var totalLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.WHITE)
        }

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val drinks = listOf(0.20f, 0.25f, 0.33f, 0.50f)
        // Sizes scale with drink amount: 60dp to 90dp
        val sizes = listOf(60, 70, 80, 90)

        drinks.zip(sizes).forEach { (amount, sizeDp) ->
            val sizePx = dp(sizeDp)
            val btn = Button(this).apply {
                text = amount.toString().trimEnd('0').trimEnd('.')
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.parseColor("#4CAF50"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                typeface = Typeface.DEFAULT_BOLD
                isAllCaps = false
                stateListAnimator = null
                setPadding(0, 0, 0, 0)
            }

            // Make it round after layout
            btn.post {
                val size = btn.width.coerceAtLeast(btn.height)
                btn.layoutParams = btn.layoutParams.apply {
                    width = size
                    height = size
                }
                btn.requestLayout()
            }

            val params = LinearLayout.LayoutParams(sizePx, sizePx).apply {
                setMargins(dp(8), 0, dp(8), 0)
            }
            btn.layoutParams = params

            // Round shape via background drawable
            val drawable = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(Color.parseColor("#4CAF50"))
            }
            btn.background = drawable

            btn.setOnClickListener {
                val newTotal = getTotal() + amount
                prefs.edit().putFloat(todayKey, newTotal).apply()
                updateLabel()
            }

            buttonRow.addView(btn)
        }

        totalLabel = TextView(this).apply {
            textSize = 28f
            setTextColor(Color.parseColor("#333333"))
            gravity = Gravity.CENTER
            val topMargin = dp(32)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, topMargin, 0, 0) }
        }

        root.addView(buttonRow)
        root.addView(totalLabel)
        setContentView(root)

        updateLabel()
    }

    private fun getTotal() = prefs.getFloat(todayKey, 0f)

    private fun updateLabel() {
        val total = getTotal()
        val units = total / 0.33f
        totalLabel.text = "Today: %.2f units (0.33 standard)".format(units)
    }

    private fun dp(value: Int) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()
}
