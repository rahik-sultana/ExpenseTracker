package com.example.expensetracker

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.min

/**
 * Simple multi-segment donut chart matching the Analytics screen in the HTML redesign.
 */
class DonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Slice(val value: Float, val color: Int)

    private val strokePx = 16f * resources.displayMetrics.density
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokePx
        color = ContextCompat.getColor(context, R.color.bg_chip)
    }
    private val slicePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokePx
        strokeCap = Paint.Cap.BUTT
    }
    private val arcRect = RectF()
    private var slices: List<Slice> = emptyList()

    fun setSlices(items: List<Slice>) {
        slices = items
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width, height).toFloat()
        if (size <= 0f) return

        val pad = strokePx / 2f + 2f
        val left = (width - size) / 2f + pad
        val top = (height - size) / 2f + pad
        arcRect.set(left, top, left + size - 2 * pad, top + size - 2 * pad)

        canvas.drawOval(arcRect, trackPaint)

        val total = slices.sumOf { it.value.toDouble() }.toFloat()
        if (total <= 0f) return

        val gapDeg = 3f
        var startAngle = -90f
        slices.forEach { slice ->
            val sweep = 360f * (slice.value / total)
            if (sweep > gapDeg) {
                slicePaint.color = slice.color
                canvas.drawArc(arcRect, startAngle, sweep - gapDeg, false, slicePaint)
            }
            startAngle += sweep
        }
    }
}
