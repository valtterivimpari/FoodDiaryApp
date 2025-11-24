package com.example.fooddiaryapp

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class PieChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var data: List<Float> = emptyList()
    private var sliceColors: List<Int> = emptyList()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect  = RectF()

    /** Call this to update the slices and their colors */
    fun setData(data: List<Float>, colors: List<Int>) {
        this.data = data
        this.sliceColors = colors
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (data.isEmpty() || sliceColors.size < data.size) return

        val total = data.sum().takeIf { it > 0f } ?: return
        val w = width.toFloat()
        val h = height.toFloat()
        // diameter is 80% of the smaller dimension
        val diameter = minOf(w, h) * 0.8f
        val left   = (w - diameter) / 2f
        val top    = (h - diameter) / 2f
        rect.set(left, top, left + diameter, top + diameter)

        var startAngle = -90f
        data.forEachIndexed { i, value ->
            val sweep = value / total * 360f
            paint.color = sliceColors[i]
            canvas.drawArc(rect, startAngle, sweep, true, paint)
            startAngle += sweep
        }

        // draw inner “hole” 50% of diameter
        paint.color = Color.WHITE
        val hole = diameter * 0.5f
        val hx = (w - hole) / 2f
        val hy = (h - hole) / 2f
        rect.set(hx, hy, hx + hole, hy + hole)
        canvas.drawOval(rect, paint)
    }
}
