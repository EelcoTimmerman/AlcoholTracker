package com.example.alcoholtracker

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.time.LocalDate

class MainActivity : AppCompatActivity() {

    private val prefs by lazy { getSharedPreferences("alcohol", Context.MODE_PRIVATE) }
    private val todayKey get() = "total_${LocalDate.now()}"

    private val lockReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_USER_PRESENT -> setContentView(buildUnlockedLayout())
                Intent.ACTION_SCREEN_OFF -> setContentView(buildLockedLayout())
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        registerReceiver(lockReceiver, filter)

        setContentView(if (isLocked()) buildLockedLayout() else buildUnlockedLayout())
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(lockReceiver)
    }

    private fun isLocked(): Boolean {
        val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        return km.isKeyguardLocked
    }

    // ── Locked layout: buttons only ──────────────────────────────────────────

    private fun buildLockedLayout(): View {
        val unitsLabel = TextView(this).apply {
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            text = formatTotal()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(24)) }
        }

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            addView(unitsLabel)
            addView(buildButtonRow { unitsLabel.text = formatTotal() })
        }
    }

    // ── Unlocked layout: buttons + totals (extend here later) ────────────────

    private fun buildUnlockedLayout(): View {
        val totalLabel = TextView(this).apply {
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(32), 0, 0) }
            text = formatTotal()
        }

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(24), 0, 0) }
        }

        fun makeTextButton(label: String, color: String, onClick: () -> Unit) = Button(this).apply {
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

        buttonRow.addView(makeTextButton("History", "#555555") {
            startActivity(Intent(this@MainActivity, HistoryActivity::class.java))
        })
        buttonRow.addView(makeTextButton("Reset", "#B00020") {
            prefs.edit().putFloat(todayKey, 0f).apply()
            totalLabel.text = formatTotal()
        })

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            addView(buildButtonRow { totalLabel.text = formatTotal() })
            addView(totalLabel)
            addView(buttonRow)
        }
    }

    // ── Shared button row ─────────────────────────────────────────────────────

    private fun buildButtonRow(onDrinkAdded: (() -> Unit)? = null): LinearLayout {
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
                    prefs.edit().putFloat(todayKey, getTotal() + amount).apply()
                    onDrinkAdded?.invoke()
                }
            }
            row.addView(btn)
        }

        return row
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun getTotal() = prefs.getFloat(todayKey, 0f)

    private fun formatTotal(): String {
        val units = getTotal() / 0.33f
        return "Today: %.2f units (0.33 standard)".format(units)
    }

    private fun dp(value: Int) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()
}
