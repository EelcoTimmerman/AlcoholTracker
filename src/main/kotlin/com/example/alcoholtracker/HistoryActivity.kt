package com.example.alcoholtracker

import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

class HistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        val fmt = DateTimeFormatter.ofPattern("d MMM")
        val today = LocalDate.now()
        val firstMonday = today.withDayOfYear(1).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY))

        var weekStart = firstMonday
        while (!weekStart.isAfter(today)) {
            val weekEnd = weekStart.plusDays(6)
            val label = "${fmt.format(weekStart)} – ${fmt.format(weekEnd)}"

            val row = TextView(this).apply {
                text = label
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                gravity = Gravity.START
                setPadding(dp(8), dp(12), dp(8), dp(12))
            }

            val divider = android.view.View(this).apply {
                setBackgroundColor(Color.parseColor("#333333"))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(1)
                )
            }

            container.addView(row)
            container.addView(divider)

            weekStart = weekStart.plusWeeks(1)
        }

        scroll.addView(container)
        setContentView(scroll)
    }

    private fun dp(value: Int) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()
}
