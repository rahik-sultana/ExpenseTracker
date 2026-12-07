package com.example.expensetracker

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min

/**
 * Interactive multi-segment donut chart with rounded capsule arcs, sweep animation,
 * subtle inner halo ring, and tap-to-inspect slice highlighting.
 */
class DonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Slice(val value: Float, val color: Int, val label: String = "")

    private val density = resources.displayMetrics.density
    private val strokePx = 18f * density
    private val activeExtraPx = 5f * density

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokePx
        color = ContextCompat.getColor(context, R.color.bg_chip)
    }
    private val innerHaloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.2f * density
        color = ContextCompat.getColor(context, R.color.border_subtle)
    }
    private val slicePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokePx
        strokeCap = Paint.Cap.ROUND
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokePx + 10f * density
        strokeCap = Paint.Cap.ROUND
    }

    private val arcRect = RectF()
    private var slices: List<Slice> = emptyList()
    private var animProgress: Float = 1f
    private var animator: ValueAnimator? = null
    private var selectedIndex: Int? = null

    var onSliceSelected: ((Int?) -> Unit)? = null

    fun setSlices(items: List<Slice>, animate: Boolean = true) {
        slices = items
        selectedIndex = null
        animator?.cancel()
        if (animate && items.isNotEmpty()) {
            animProgress = 0f
            animator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 520L
                interpolator = DecelerateInterpolator()
                addUpdateListener {
                    animProgress = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else {
            animProgress = 1f
            invalidate()
        }
    }

    fun selectSlice(index: Int?) {
        selectedIndex = if (selectedIndex == index) null else index
        invalidate()
        onSliceSelected?.invoke(selectedIndex)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width, height).toFloat()
        if (size <= 0f) return

        val pad = strokePx / 2f + 10f * density
        val left = (width - size) / 2f + pad
        val top = (height - size) / 2f + pad
        arcRect.set(left, top, left + size - 2 * pad, top + size - 2 * pad)

        // Background track & subtle inner precision halo
        canvas.drawOval(arcRect, trackPaint)
        val haloRadius = arcRect.width() / 2f - strokePx / 2f - 7f * density
        if (haloRadius > 0f) {
            canvas.drawCircle(arcRect.centerX(), arcRect.centerY(), haloRadius, innerHaloPaint)
        }

        val total = slices.sumOf { it.value.toDouble() }.toFloat()
        if (total <= 0f) return

        // Reserve angular gap so rounded caps don't overlap neighboring slices
        val radius = arcRect.width() / 2f
        val capAngleDeg = Math.toDegrees((strokePx / 2f / radius).toDouble()).toFloat()
        val gapDeg = if (slices.size > 1) (capAngleDeg * 2f + 4f) else 0f

        var startAngle = -90f
        slices.forEachIndexed { index, slice ->
            val rawSweep = 360f * (slice.value / total) * animProgress
            val drawSweep = (rawSweep - gapDeg).coerceAtLeast(if (rawSweep > 1f) 2f else 0f)
            val drawStart = startAngle + (if (slices.size > 1) gapDeg / 2f else 0f)

            if (drawSweep > 0f) {
                val isSelected = selectedIndex == index
                val isDimmed = selectedIndex != null && !isSelected

                if (isSelected) {
                    glowPaint.color = withAlpha(slice.color, 65)
                    canvas.drawArc(arcRect, drawStart, drawSweep, false, glowPaint)
                }

                slicePaint.strokeWidth = if (isSelected) strokePx + activeExtraPx else strokePx
                slicePaint.color = if (isDimmed) withAlpha(slice.color, 75) else slice.color
                canvas.drawArc(arcRect, drawStart, drawSweep, false, slicePaint)
            }
            startAngle += rawSweep
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP && slices.isNotEmpty()) {
            val total = slices.sumOf { it.value.toDouble() }.toFloat()
            if (total <= 0f) return super.onTouchEvent(event)

            val cx = arcRect.centerX()
            val cy = arcRect.centerY()
            val dx = event.x - cx
            val dy = event.y - cy
            val dist = hypot(dx, dy)
            val ringRadius = arcRect.width() / 2f

            // Check if tap landed near the donut ring
            if (dist in (ringRadius - strokePx * 1.4f)..(ringRadius + strokePx * 1.4f)) {
                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                if (angle < 0f) angle += 360f

                var acc = 0f
                var hit: Int? = null
                slices.forEachIndexed { idx, slice ->
                    val sweep = 360f * (slice.value / total)
                    if (angle >= acc && angle < acc + sweep) {
                        hit = idx
                        return@forEachIndexed
                    }
                    acc += sweep
                }
                selectSlice(hit)
                return true
            } else if (selectedIndex != null) {
                selectSlice(null)
                return true
            }
        }
        return event.action == MotionEvent.ACTION_DOWN || super.onTouchEvent(event)
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }
}
