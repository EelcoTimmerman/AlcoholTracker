package com.example.alcoholtracker

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class DayActivity : AppCompatActivity() {

    private val prefs by lazy { getSharedPreferences("alcohol", Context.MODE_PRIVATE) }
    private lateinit var date: LocalDate
    private lateinit var totalLabel: TextView
    private var pendingTotal = 0f
    private var pendingLastEdit = 0L
    private var isToday = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        date = LocalDate.parse(intent.getStringExtra(EXTRA_DATE)!!)
        pendingTotal = prefs.getFloat("total_$date", 0f)
        pendingLastEdit = prefs.getLong("last_edit_$date", 0L)

        val trackingToday = if (LocalTime.now().hour < 9) LocalDate.now().minusDays(1) else LocalDate.now()
        isToday = date == trackingToday

        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        window.setGravity(Gravity.CENTER)
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        window.attributes = window.attributes.also { it.dimAmount = 0.6f }

        val fmt = DateTimeFormatter.ofPattern("d MMM yyyy")

        totalLabel = TextView(this).apply {
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(16), 0, 0) }
        }
        refreshLabel()

        val dateLabel = TextView(this).apply {
            text = fmt.format(date)
            textSize = 18f
            setTextColor(Color.parseColor("#AAAAAA"))
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(16), 0, dp(16)) }
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(16), 0, dp(16), dp(24))
            setBackgroundColor(Color.parseColor("#1A1A1A"))
            addView(dateLabel)
            addView(buildButtonRow(isToday))
            addView(totalLabel)
        }

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(20), 0, 0) }
        }

        fun makeButton(label: String, color: String, onClick: () -> Unit) = Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            isAllCaps = false
            stateListAnimator = null
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(8).toFloat()
                setColor(Color.parseColor(color))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(8), 0, dp(8), 0) }
            setPadding(dp(24), dp(12), dp(24), dp(12))
            setOnClickListener { onClick() }
        }

        if (!isToday) {
            actionRow.addView(makeButton("Save", "#4CAF50") {
                prefs.edit()
                    .putFloat("total_$date", pendingTotal)
                    .putLong("last_edit_$date", pendingLastEdit)
                    .apply()
                finish()
            })
        }

        actionRow.addView(makeButton("Reset", "#B00020") {
            pendingTotal = 0f
            pendingLastEdit = 0L
            refreshLabel()
            if (isToday) prefs.edit().putFloat("total_$date", 0f).remove("last_edit_$date").apply()
        })

        actionRow.addView(TextView(this).apply {
            text = "★ binge"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(8).toFloat()
                setColor(Color.parseColor("#9C27B0"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(8), 0, dp(8), 0) }
            setPadding(dp(24), dp(12), dp(24), dp(12))
            setOnClickListener {
                pendingTotal = 8f * 0.33f
                pendingLastEdit = System.currentTimeMillis()
                refreshLabel()
                if (isToday) prefs.edit()
                    .putFloat("total_$date", pendingTotal)
                    .putLong("last_edit_$date", pendingLastEdit)
                    .apply()
            }
        })

        root.addView(actionRow)
        setContentView(root)
    }

    private fun buildButtonRow(autoSave: Boolean): LinearLayout {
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
                    pendingTotal += amount
                    pendingLastEdit = System.currentTimeMillis()
                    if (autoSave) prefs.edit()
                        .putFloat("total_$date", pendingTotal)
                        .putLong("last_edit_$date", pendingLastEdit)
                        .apply()
                    refreshLabel()
                }
            }
            row.addView(btn)
        }

        return row
    }

    private fun refreshLabel() {
        val units = pendingTotal / 0.33f
        totalLabel.text = if (isToday) {
            val timeStr = if (pendingLastEdit == 0L) "no drinks yet" else {
                val fmt = DateTimeFormatter.ofPattern("HH:mm")
                fmt.format(Instant.ofEpochMilli(pendingLastEdit).atZone(ZoneId.systemDefault()).toLocalTime())
            }
            "%.2f units · %s".format(units, timeStr)
        } else {
            "%.2f units".format(units)
        }
    }

    private fun dp(value: Int) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()

    companion object {
        const val EXTRA_DATE = "extra_date"
    }
}
