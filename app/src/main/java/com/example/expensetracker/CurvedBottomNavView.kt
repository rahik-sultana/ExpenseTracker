package com.example.expensetracker

import android.animation.TimeInterpolator
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.util.AttributeSet
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Floating bottom navigation bar with a curved "cradle" notch.
 *
 * Exact proportions and cubic ease-out animation from the HTML redesign:
 * - 4 tabs (Home, History, Analytics, Profile) at 20.9%, 40.3%, 59.7%, 79.1% of bar width
 * - Bar height 64dp, corner radius 24dp, notch 64dp wide x 30dp deep
 * - Raised 40dp lime puck sitting 16dp above the bar top
 */
class CurvedBottomNavView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private class Item(@DrawableRes val icon: Int, val label: String)

    private val items = listOf(
        Item(R.drawable.ic_nav_home, "Home"),
        Item(R.drawable.ic_nav_history, "History"),
        Item(R.drawable.ic_nav_analytics, "Analytics"),
        Item(R.drawable.ic_nav_profile, "Profile")
    )

    // Exact tab center fractions from HTML: CX=[56,108,160,212] on width 268
    private val centerFractions = floatArrayOf(56f / 268f, 108f / 268f, 160f / 268f, 212f / 268f)

    /** Called when the user picks a tab. Gives the new tab index. */
    var onItemSelected: ((Int) -> Unit)? = null

    /** Called when the user taps the tab that is already selected. */
    var onItemReselected: ((Int) -> Unit)? = null

    var selectedIndex = 0
        private set

    private val density = resources.displayMetrics.density
    private fun dp(value: Float) = value * density

    // ----- Design values (dp) — scaled proportionally for 400-427dp Android screens -----
    private val barHeight = dp(68f)
    private val topSpace = dp(22f)          // room above bar for the 20dp raised puck
    private val bottomSpace = dp(10f)       // room below bar for soft drop shadow
    private val cornerRadius = dp(26f)
    private val notchHalfWidth = dp(40f)
    private val notchDepth = dp(38f)
    private val notchControl = dp(27f)
    private val puckSize = dp(48f)
    private val puckRaise = dp(16f)
    private val iconSize = dp(25f).toInt()
    private val tabHitWidth = dp(56f)
    private val tabTopOffset = dp(14f)
    private val tabHeight = dp(48f)

    // ----- Paint -----
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.nav_bar)
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
        color = ContextCompat.getColor(context, R.color.nav_bar_stroke)
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        val isDark = UserManager.isDarkMode(context)
        color = if (isDark) Color.argb(110, 0, 0, 0) else Color.argb(24, 15, 23, 42)
        maskFilter = BlurMaskFilter(dp(12f), BlurMaskFilter.Blur.NORMAL)
    }
    private val puckGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val haloArchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.2f)
        color = Color.argb(65, 163, 230, 53)
    }
    private val limeColor = ContextCompat.getColor(context, R.color.lime)

    private val barPath = Path()
    private val cornerRect = RectF()

    private val tabViews = ArrayList<ImageView>()
    private val puck = FrameLayout(context)
    private val puckIcon = ImageView(context)

    private var notchX = 0f
    private var animator: ValueAnimator? = null

    // Cubic ease-out: 1 - (1 - t)^3 (exact curve used in HTML JS)
    private val cubicEaseOut = TimeInterpolator { t -> 1f - (1f - t).pow(3) }

    private val inactiveTint = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.nav_icon_inactive))
    private val activeTint = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.nav_icon_active))

    init {
        clipChildren = false
        clipToPadding = false
        setWillNotDraw(false)

        items.forEachIndexed { index, item ->
            val padH = ((tabHitWidth - iconSize) / 2).toInt()
            val padV = ((tabHeight - iconSize) / 2).toInt()
            val tab = ImageView(context).apply {
                setImageResource(item.icon)
                imageTintList = inactiveTint
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(padH, padV, padH, padV)
                contentDescription = item.label
                isClickable = true
                isFocusable = true
                background = null
                setOnClickListener {
                    performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onTabClicked(index)
                }
            }
            tabViews.add(tab)
            addView(tab, LayoutParams(0, 0))
        }

        puck.apply {
            setBackgroundResource(R.drawable.bg_nav_puck)
            elevation = dp(3f)
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }
        puckIcon.apply {
            setImageResource(items[0].icon)
            imageTintList = activeTint
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        puck.addView(puckIcon, LayoutParams(iconSize, iconSize, Gravity.CENTER))
        addView(puck, LayoutParams(puckSize.toInt(), puckSize.toInt()))

        updateTabIconVisibility(animate = false)
    }

    // ---------------------------------------------------------------- public API

    fun select(index: Int, animate: Boolean = true, notify: Boolean = false) {
        require(index in items.indices) { "Tab index out of range: $index" }
        val changed = index != selectedIndex
        selectedIndex = index
        puckIcon.setImageResource(items[index].icon)
        updateTabIconVisibility(animate && changed)
        moveNotchTo(centerXFor(index), animate && changed && width > 0)
        if (notify && changed) onItemSelected?.invoke(index)
    }

    // ---------------------------------------------------------------- touch handling

    private fun onTabClicked(index: Int) {
        if (index == selectedIndex) {
            onItemReselected?.invoke(index)
            return
        }
        performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
        select(index, animate = true, notify = true)
    }

    // ---------------------------------------------------------------- measure & layout

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val height = (topSpace + barHeight + bottomSpace).toInt()
        val width = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(width, height)
        tabViews.forEach {
            it.measure(
                MeasureSpec.makeMeasureSpec(tabHitWidth.toInt(), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(tabHeight.toInt(), MeasureSpec.EXACTLY)
            )
        }
        puck.measure(
            MeasureSpec.makeMeasureSpec(puckSize.toInt(), MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(puckSize.toInt(), MeasureSpec.EXACTLY)
        )
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        val w = (right - left).toFloat()
        val tabTop = (topSpace + tabTopOffset).toInt()
        tabViews.forEachIndexed { index, tab ->
            val center = centerXFor(index, w)
            tab.layout(
                (center - tabHitWidth / 2).toInt(),
                tabTop,
                (center + tabHitWidth / 2).toInt(),
                (tabTop + tabHeight).toInt()
            )
        }
        puck.layout(0, (topSpace - puckRaise).toInt(), puckSize.toInt(), (topSpace - puckRaise + puckSize).toInt())
        if (animator?.isRunning != true) {
            notchX = centerXFor(selectedIndex, w)
        }
        positionPuck()
    }

    private fun centerXFor(index: Int, w: Float = width.toFloat()): Float {
        if (w <= 0f) return 0f
        val minCx = cornerRadius + notchHalfWidth
        val maxCx = w - cornerRadius - notchHalfWidth
        return (w * centerFractions[index]).coerceIn(minCx, maxCx)
    }

    // ---------------------------------------------------------------- animation

    private fun moveNotchTo(target: Float, animate: Boolean) {
        animator?.cancel()
        if (!animate) {
            notchX = target
            positionPuck()
            invalidate()
            return
        }
        val start = notchX
        animator = ValueAnimator.ofFloat(start, target).apply {
            duration = 320L
            interpolator = cubicEaseOut
            addUpdateListener {
                notchX = it.animatedValue as Float
                positionPuck()
                invalidate()
            }
            start()
        }
        puckIcon.animate().cancel()
        puckIcon.scaleX = 0.7f
        puckIcon.scaleY = 0.7f
        puckIcon.animate().scaleX(1f).scaleY(1f).setDuration(260L)
            .setInterpolator(OvershootInterpolator(1.6f)).start()
    }

    private fun positionPuck() {
        puck.translationX = notchX - puckSize / 2
    }

    private fun updateTabIconVisibility(animate: Boolean) {
        tabViews.forEachIndexed { index, tab ->
            val target = if (index == selectedIndex) 0f else 1f
            tab.isSelected = index == selectedIndex
            if (animate) {
                tab.animate().alpha(target).setDuration(140L).start()
            } else {
                tab.animate().cancel()
                tab.alpha = target
            }
        }
    }

    // ---------------------------------------------------------------- drawing

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0) return
        buildBarPath(notchX)

        val shadowOffset = dp(4f)
        canvas.save()
        canvas.translate(0f, shadowOffset)
        canvas.drawPath(barPath, shadowPaint)
        canvas.restore()

        canvas.drawPath(barPath, barPaint)
        canvas.drawPath(barPath, strokePaint)

        // Soft light shadow/glow + subtle halo arch around the active puck
        val puckCenterY = topSpace - puckRaise + puckSize / 2f
        val glowRadius = puckSize / 2f + dp(14f)
        puckGlowPaint.shader = RadialGradient(
            notchX,
            puckCenterY,
            glowRadius,
            intArrayOf(
                Color.argb(70, Color.red(limeColor), Color.green(limeColor), Color.blue(limeColor)),
                Color.argb(0, Color.red(limeColor), Color.green(limeColor), Color.blue(limeColor))
            ),
            floatArrayOf(0.35f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(notchX, puckCenterY, glowRadius, puckGlowPaint)

        val archRadius = puckSize / 2f + dp(5f)
        canvas.drawArc(
            notchX - archRadius,
            puckCenterY - archRadius,
            notchX + archRadius,
            puckCenterY + archRadius,
            195f,
            150f,
            false,
            haloArchPaint
        )
    }

    private fun buildBarPath(centerX: Float) {
        val w = width.toFloat()
        val top = topSpace
        val bottom = topSpace + barHeight
        val r = cornerRadius
        val cx = min(max(centerX, r + notchHalfWidth), w - r - notchHalfWidth)

        barPath.reset()
        barPath.moveTo(r, top)
        barPath.lineTo(cx - notchHalfWidth, top)
        barPath.cubicTo(cx - notchControl, top, cx - notchControl, top + notchDepth, cx, top + notchDepth)
        barPath.cubicTo(cx + notchControl, top + notchDepth, cx + notchControl, top, cx + notchHalfWidth, top)
        barPath.lineTo(w - r, top)
        cornerRect.set(w - 2 * r, top, w, top + 2 * r)
        barPath.arcTo(cornerRect, 270f, 90f)
        barPath.lineTo(w, bottom - r)
        cornerRect.set(w - 2 * r, bottom - 2 * r, w, bottom)
        barPath.arcTo(cornerRect, 0f, 90f)
        barPath.lineTo(r, bottom)
        cornerRect.set(0f, bottom - 2 * r, 2 * r, bottom)
        barPath.arcTo(cornerRect, 90f, 90f)
        barPath.lineTo(0f, top + r)
        cornerRect.set(0f, top, 2 * r, top + 2 * r)
        barPath.arcTo(cornerRect, 180f, 90f)
        barPath.close()
    }
}
