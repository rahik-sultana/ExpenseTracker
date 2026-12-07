package com.example.expensetracker

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator

/**
 * Custom animated logo view matching ExpenseTracker_Splash (1).html:
 * - Rounded obsidian tile (#121316)
 * - 4 bars forming the stylized "E" (white + middle lime bar) growing in sequence
 * - Lime coin dot dropping with bounce
 * - Diagonal shine sweep across the tile
 */
class SplashLogoView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val tilePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#121316")
    }
    private val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F8FAFC")
    }
    private val limePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#A3E635")
    }
    private val shinePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shineMatrix = Matrix()

    private val tileRect = RectF()
    private val clipPath = Path()
    private val barRect = RectF()

    private var vProgress = 0f
    private var h1Progress = 0f
    private var h2Progress = 0f
    private var h3Progress = 0f
    private var coinProgress = 0f
    private var shineProgress = -1f

    private val animators = mutableListOf<ValueAnimator>()

    fun startAnimation() {
        cancelAnimation()
        vProgress = 0f
        h1Progress = 0f
        h2Progress = 0f
        h3Progress = 0f
        coinProgress = 0f
        shineProgress = -1f

        // Tile pop-in
        scaleX = 0.72f
        scaleY = 0.72f
        alpha = 0f
        animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(750L)
            .setInterpolator(DecelerateInterpolator(2f)).start()

        val ease = DecelerateInterpolator(2.2f)
        animators += ValueAnimator.ofFloat(0f, 1f).apply {
            startDelay = 420L; duration = 500L; interpolator = ease
            addUpdateListener { vProgress = it.animatedValue as Float; invalidate() }
            start()
        }
        animators += ValueAnimator.ofFloat(0f, 1f).apply {
            startDelay = 520L; duration = 500L; interpolator = ease
            addUpdateListener { h1Progress = it.animatedValue as Float; invalidate() }
            start()
        }
        animators += ValueAnimator.ofFloat(0f, 1f).apply {
            startDelay = 660L; duration = 500L; interpolator = ease
            addUpdateListener { h2Progress = it.animatedValue as Float; invalidate() }
            start()
        }
        animators += ValueAnimator.ofFloat(0f, 1f).apply {
            startDelay = 800L; duration = 500L; interpolator = ease
            addUpdateListener { h3Progress = it.animatedValue as Float; invalidate() }
            start()
        }
        animators += ValueAnimator.ofFloat(0f, 1f).apply {
            startDelay = 1100L; duration = 580L; interpolator = OvershootInterpolator(2.4f)
            addUpdateListener { coinProgress = it.animatedValue as Float; invalidate() }
            start()
        }
        animators += ValueAnimator.ofFloat(-0.5f, 1.5f).apply {
            startDelay = 1600L; duration = 950L; interpolator = DecelerateInterpolator(1.2f)
            addUpdateListener { shineProgress = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    fun cancelAnimation() {
        animate().cancel()
        animators.forEach { it.cancel() }
        animators.clear()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return
        val s = w.toFloat()
        val r = s * (14f / 48f)
        tileRect.set(0f, 0f, s, h.toFloat())
        clipPath.reset()
        clipPath.addRoundRect(tileRect, r, r, Path.Direction.CW)

        shinePaint.shader = LinearGradient(
            0f, 0f, s * 0.45f, s * 0.16f,
            intArrayOf(Color.TRANSPARENT, Color.argb(96, 255, 255, 255), Color.TRANSPARENT),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val u = width / 48f
        if (u <= 0f) return

        canvas.save()
        canvas.clipPath(clipPath)

        // Background tile
        canvas.drawRect(tileRect, tilePaint)

        val rx = 2.5f * u

        // Vertical bar (13, 13, 5, 22)
        if (vProgress > 0f) {
            barRect.set(13f * u, 13f * u, 18f * u, (13f + 22f * vProgress) * u)
            canvas.drawRoundRect(barRect, rx, rx, whitePaint)
        }

        // Top horizontal bar (13, 13, 22, 5)
        if (h1Progress > 0f) {
            barRect.set(13f * u, 13f * u, (13f + 22f * h1Progress) * u, 18f * u)
            canvas.drawRoundRect(barRect, rx, rx, whitePaint)
        }

        // Middle lime bar (13, 21.5, 16, 5)
        if (h2Progress > 0f) {
            barRect.set(13f * u, 21.5f * u, (13f + 16f * h2Progress) * u, 26.5f * u)
            canvas.drawRoundRect(barRect, rx, rx, limePaint)
        }

        // Bottom horizontal bar (13, 30, 22, 5)
        if (h3Progress > 0f) {
            barRect.set(13f * u, 30f * u, (13f + 22f * h3Progress) * u, 35f * u)
            canvas.drawRoundRect(barRect, rx, rx, whitePaint)
        }

        // Dropping lime coin (cx=34, cy=24, r=3)
        if (coinProgress > 0f) {
            val scale = coinProgress.coerceAtLeast(0f)
            val offsetY = (1f - coinProgress) * (-16f * u)
            limePaint.alpha = (coinProgress.coerceIn(0f, 1f) * 255).toInt()
            canvas.drawCircle(34f * u, 24f * u + offsetY, 3f * u * scale, limePaint)
            limePaint.alpha = 255
        }

        // Diagonal shine sweep
        if (shineProgress > -0.5f && shineProgress < 1.5f) {
            shineMatrix.setTranslate(shineProgress * width, 0f)
            shinePaint.shader?.setLocalMatrix(shineMatrix)
            canvas.drawRect(tileRect, shinePaint)
        }

        canvas.restore()
    }
}
