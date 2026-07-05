package com.example.alcoholtracker

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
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

    private val prefs by lazy { getSharedPreferences("alcohol", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildLayout()
    }

    override fun onResume() {
        super.onResume()
        buildLayout()
    }

    private fun buildLayout() {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        val fmt = DateTimeFormatter.ofPattern("d MMM")
        val today = LocalDate.now()
        val thisYearFirstMonday = today.withDayOfYear(1).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY))
        // If we haven't reached this year's first Monday yet, start from last year's first Monday
        val firstMonday = if (today.isBefore(thisYearFirstMonday))
            today.minusYears(1).withDayOfYear(1).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY))
        else thisYearFirstMonday

        val weeks = mutableListOf<LocalDate>()
        var weekStart = firstMonday
        while (!weekStart.isAfter(today)) {
            weeks.add(weekStart)
            weekStart = weekStart.plusWeeks(1)
        }

        // Compute stats over all past days up to today
        var totalNonBingeUnits = 0f
        var totalBingeDays = 0
        var totalDays = 0
        var monday = firstMonday
        while (!monday.isAfter(today)) {
            for (offset in 0..6) {
                val day = monday.plusDays(offset.toLong())
                if (day.isAfter(today)) break
                totalDays++
                val raw = prefs.getFloat("total_$day", 0f)
                val units = raw / 0.33f
                if (raw > 7f * 0.33f + 0.001f) totalBingeDays++
                else totalNonBingeUnits += units
            }
            monday = monday.plusWeeks(1)
        }
        val totalWeeks = totalDays / 7f
        val avgUnitsPerWeek = if (totalWeeks > 0) totalNonBingeUnits / totalWeeks else 0f
        val avgBingePerWeek = if (totalWeeks > 0) totalBingeDays / totalWeeks else 0f

        fun statLabel(text: String) = TextView(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(6)) }
        }

        container.addView(statLabel("Avg units/week (no binge): %.2f".format(avgUnitsPerWeek)))
        container.addView(statLabel("Avg binge days/week: %.2f".format(avgBingePerWeek)))

        val pastYearsButton = android.widget.Button(this).apply {
            text = "Past Years"
            setTextColor(Color.WHITE)
            isAllCaps = false
            stateListAnimator = null
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(8).toFloat()
                setColor(Color.parseColor("#555555"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(12), 0, 0) }
            setPadding(dp(24), dp(10), dp(24), dp(10))
            setOnClickListener {
                startActivity(Intent(this@HistoryActivity, YearStatsActivity::class.java))
            }
        }
        container.addView(pastYearsButton)

        val statDivider = android.view.View(this).apply {
            setBackgroundColor(Color.parseColor("#333333"))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)).apply {
                setMargins(0, dp(8), 0, dp(16))
            }
        }
        container.addView(statDivider)

        val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

        // Header row with day names
        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), 0, dp(8), dp(8))
        }
        headerRow.addView(android.view.View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(80), 1)
        })
        val headerCircleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        dayNames.forEach { name ->
            val tv = TextView(this).apply {
                text = name
                setTextColor(Color.parseColor("#AAAAAA"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            headerCircleRow.addView(tv)
        }
        headerRow.addView(headerCircleRow)
        container.addView(headerRow)

        weeks.reversed().forEach { monday ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(8), dp(12), dp(8), dp(12))
            }

            val label = TextView(this).apply {
                text = fmt.format(monday)
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                layoutParams = LinearLayout.LayoutParams(dp(80), LinearLayout.LayoutParams.WRAP_CONTENT)
            }

            val circleRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            for (dayOffset in 0..6) {
                val day = monday.plusDays(dayOffset.toLong())
                val total = prefs.getFloat("total_$day", 0f)
                val units = total / 0.33f
                val color = when {
                    day.isAfter(today) -> Color.parseColor("#333333")
                    total > 7f * 0.33f + 0.001f -> Color.parseColor("#9C27B0")
                    units > 1f -> Color.YELLOW
                    else -> Color.parseColor("#555555")
                }

                val circle = android.view.View(this).apply {
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(color)
                    }
                    val size = dp(18)
                    layoutParams = LinearLayout.LayoutParams(0, size, 1f).apply {
                        setMargins(dp(4), 0, dp(4), 0)
                    }
                    setOnClickListener {
                        startActivity(Intent(this@HistoryActivity, DayActivity::class.java).apply {
                            putExtra(DayActivity.EXTRA_DATE, day.toString())
                        })
                    }
                }
                circleRow.addView(circle)
            }

            row.addView(label)
            row.addView(circleRow)

            val divider = android.view.View(this).apply {
                setBackgroundColor(Color.parseColor("#333333"))
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1))
            }

            container.addView(row)
            container.addView(divider)
        }

        scroll.addView(container)
        setContentView(scroll)
    }

    private fun dp(value: Int) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()
}
