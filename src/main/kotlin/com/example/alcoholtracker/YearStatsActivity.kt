package com.example.alcoholtracker

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

class YearStatsActivity : AppCompatActivity() {

    private val prefs by lazy { getSharedPreferences("alcohol", Context.MODE_PRIVATE) }

    // Hardcoded stats for years before the app was in use
    private val hardcoded = mapOf(
        2024 to Pair(4.5f, 0.63f),
        2025 to Pair(5.0f, 0.58f)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(dp(16), dp(24), dp(16), dp(24))
        }

        val currentYear = LocalDate.now().year
        for (year in currentYear downTo 2024) {
            container.addView(buildYearBlock(year))
        }

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(container)
        }
        setContentView(scroll)
    }

    private fun buildYearBlock(year: Int): LinearLayout {
        val block = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(20)) }
        }

        block.addView(TextView(this).apply {
            text = year.toString()
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(6)) }
        })

        val (avgUnits, avgBinge) = hardcoded[year] ?: computeStats(year)
        block.addView(statLabel("Avg units/week (no binge): %.2f".format(avgUnits)))
        block.addView(statLabel("Avg binge days/week: %.2f".format(avgBinge)))
        block.addView(divider())
        return block
    }

    private fun computeStats(year: Int): Pair<Float, Float> {
        val today = LocalDate.now()
        val yearStart = LocalDate.of(year, 1, 1)
        val yearEnd = LocalDate.of(year, 12, 31)
        val effectiveEnd = if (yearEnd.isBefore(today)) yearEnd else today
        if (yearStart.isAfter(today)) return Pair(0f, 0f)

        // Start from the first Monday of the year; the previous year's last week
        // already covers Jan 1–(firstMonday-1) so we don't double-count.
        val firstMonday = yearStart.with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY))
        // If Jan 1 is not a Monday, days before firstMonday belong to last year's last week.
        // We only count from firstMonday onward for this year's stats.
        var totalNonBingeUnits = 0f
        var totalBingeDays = 0
        var totalDays = 0
        var monday = firstMonday
        while (!monday.isAfter(effectiveEnd)) {
            for (offset in 0..6) {
                val day = monday.plusDays(offset.toLong())
                if (day.isAfter(effectiveEnd)) break
                totalDays++
                val raw = prefs.getFloat("total_$day", 0f)
                val units = raw / 0.33f
                if (raw > 7f * 0.33f + 0.001f) totalBingeDays++ else totalNonBingeUnits += units
            }
            monday = monday.plusWeeks(1)
        }
        val totalWeeks = totalDays / 7f
        return if (totalWeeks > 0)
            Pair(totalNonBingeUnits / totalWeeks, totalBingeDays / totalWeeks)
        else Pair(0f, 0f)
    }

    private fun statLabel(text: String) = TextView(this).apply {
        this.text = text
        setTextColor(Color.WHITE)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, dp(4)) }
    }

    private fun divider() = android.view.View(this).apply {
        setBackgroundColor(Color.parseColor("#333333"))
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1))
    }

    private fun dp(value: Int) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()
}
