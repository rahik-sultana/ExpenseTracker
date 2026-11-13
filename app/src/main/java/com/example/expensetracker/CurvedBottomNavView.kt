package com.example.expensetracker

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout

/**
 * Custom Floating Curved Bottom Navigation Bar that draws a smooth cutout / cradle
 * notch that smoothly animates and slides to whichever tab is selected, exactly matching
 * the "Animated Bottom Navigation In Figma" design specification.
 */
class CurvedBottomNavView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#17191F") // Sleek deep charcoal pill
    }

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dpToPx(1f)
        color = Color.parseColor("#33FFFFFF")
    }

    private val path = Path()
    private val cornerRadius = dpToPx(28f)
    private val notchRadius = dpToPx(30f)
    private val notchDepth = dpToPx(16f)
    private val notchBlend = dpToPx(14f)

    var notchCenterX: Float = 0f
        set(value) {
            field = value
            invalidate()
        }

    private var animator: ValueAnimator? = null

    init {
        setWillNotDraw(false)
    }

    fun setBarColor(color: Int) {
        bgPaint.color = color
        invalidate()
    }

    fun animateNotchTo(targetX: Float, duration: Long = 320L) {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(notchCenterX, targetX).apply {
            this.duration = duration
            interpolator = OvershootInterpolator(1.1f)
            addUpdateListener {
                notchCenterX = it.animatedValue as Float
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0 || h <= 0) return

        path.reset()

        // 1. Top-left rounded corner
        path.moveTo(0f, cornerRadius)
        path.arcTo(RectF(0f, 0f, cornerRadius * 2, cornerRadius * 2), 180f, 90f, false)

        // 2. Line to start of notch
        val nStart = (notchCenterX - notchRadius - notchBlend).coerceAtLeast(cornerRadius)
        val nEnd = (notchCenterX + notchRadius + notchBlend).coerceAtMost(w - cornerRadius)

        if (notchCenterX > 0) {
            path.lineTo(nStart, 0f)

            // Left smooth curve down into cradle
            path.cubicTo(
                notchCenterX - notchRadius, 0f,
                notchCenterX - notchRadius * 0.7f, notchDepth,
                notchCenterX, notchDepth
            )

            // Right smooth curve up out of cradle
            path.cubicTo(
                notchCenterX + notchRadius * 0.7f, notchDepth,
                notchCenterX + notchRadius, 0f,
                nEnd, 0f
            )
        }

        // 3. Line to top-right corner
        path.lineTo(w - cornerRadius, 0f)
        path.arcTo(RectF(w - cornerRadius * 2, 0f, w, cornerRadius * 2), 270f, 90f, false)

        // 4. Right edge down to bottom-right corner
        path.lineTo(w, h - cornerRadius)
        path.arcTo(RectF(w - cornerRadius * 2, h - cornerRadius * 2, w, h), 0f, 90f, false)

        // 5. Bottom edge to bottom-left corner
        path.lineTo(cornerRadius, h)
        path.arcTo(RectF(0f, h - cornerRadius * 2, cornerRadius * 2, h), 90f, 90f, false)

        path.close()

        // Draw background and subtle border
        canvas.drawPath(path, bgPaint)
        canvas.drawPath(path, borderPaint)
    }

    private fun dpToPx(dp: Float): Float = dp * resources.displayMetrics.density
}
