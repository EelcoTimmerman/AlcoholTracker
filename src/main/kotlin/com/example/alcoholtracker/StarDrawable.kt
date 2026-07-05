package com.example.alcoholtracker

import android.graphics.*
import android.graphics.drawable.Drawable
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class StarDrawable(private val color: Int) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
    private val path = Path()

    override fun onBoundsChange(bounds: Rect) {
        buildPath(bounds)
    }

    private fun buildPath(b: Rect) {
        val cx = b.exactCenterX()
        val cy = b.exactCenterY()
        val outerR = min(b.width(), b.height()) / 2f
        val innerR = outerR * 0.42f
        path.reset()
        for (i in 0 until 10) {
            val angle = (i * Math.PI / 5 - Math.PI / 2).toFloat()
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + r * cos(angle)
            val y = cy + r * sin(angle)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
    }

    override fun draw(canvas: Canvas) {
        if (path.isEmpty) buildPath(bounds)
        canvas.drawPath(path, paint)
    }

    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(cf: ColorFilter?) { paint.colorFilter = cf }
    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}
