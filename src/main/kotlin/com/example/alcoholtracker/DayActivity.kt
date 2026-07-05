package com.example.alcoholtracker

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class DayActivity : AppCompatActivity() {

    private val prefs by lazy { getSharedPreferences("alcohol", Context.MODE_PRIVATE) }
    private lateinit var date: LocalDate
    private lateinit var totalLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        date = LocalDate.parse(intent.getStringExtra(EXTRA_DATE)!!)

        val fmt = DateTimeFormatter.ofPattern("d MMM yyyy")
        totalLabel = TextView(this).apply {
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(32), 0, 0) }
        }
        refreshLabel()

        val dateLabel = TextView(this).apply {
            text = fmt.format(date)
            textSize = 18f
            setTextColor(Color.parseColor("#AAAAAA"))
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(24)) }
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            addView(dateLabel)
            addView(buildButtonRow())
            addView(totalLabel)
        }

        setContentView(root)
    }

    private fun buildButtonRow(): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val drinks = listOf(0.20f, 0.25f, 0.33f, 0.50f)
        val sizes  = listOf(60,    70,    80,    90)

        drinks.zip(sizes).forEach { (amount, sizeDp) ->
            val sizePx = dp(sizeDp)
            val btn = Button(this).apply {
                text = amount.toBigDecimal().stripTrailingZeros().toPlainString()
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                typeface = Typeface.DEFAULT_BOLD
                isAllCaps = false
                stateListAnimator = null
                setPadding(0, 0, 0, 0)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.parseColor("#4CAF50"))
                }
                layoutParams = LinearLayout.LayoutParams(sizePx, sizePx).apply {
                    setMargins(dp(8), 0, dp(8), 0)
                }
                setOnClickListener {
                    val key = "total_$date"
                    prefs.edit().putFloat(key, prefs.getFloat(key, 0f) + amount).apply()
                    refreshLabel()
                }
            }
            row.addView(btn)
        }

        return row
    }

    private fun refreshLabel() {
        val units = prefs.getFloat("total_$date", 0f) / 0.33f
        totalLabel.text = "%.2f units".format(units)
    }

    private fun dp(value: Int) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()

    companion object {
        const val EXTRA_DATE = "extra_date"
    }
}
