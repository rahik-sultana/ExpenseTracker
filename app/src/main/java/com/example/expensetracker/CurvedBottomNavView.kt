package com.example.expensetracker

import android.animation.ValueAnimator
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Build
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import kotlin.math.max
import kotlin.math.min

/**
 * Floating bottom navigation bar with a curved "cradle" notch.
 *
 * - 4 tabs (Home, History, Analytics, Profile).
 * - The active tab is shown as a raised lime circle (the "puck") sitting inside the notch.
 * - When another tab is tapped, the notch and the puck slide to it.
 *
 * Sizes (in dp) follow the HTML design: bar height 64, corner 24, notch 64 wide x 30 deep,
 * puck 40, raised 16 above the bar.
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

    /** Called when the user picks a tab. Gives the new tab index. */
    var onItemSelected: ((Int) -> Unit)? = null

    /** Called when the user taps the tab that is already selected. */
    var onItemReselected: ((Int) -> Unit)? = null

    var selectedIndex = 0
        private set

    private val density = resources.displayMetrics.density
    private fun dp(value: Float) = value * density

    // ----- Design values (dp) -----
    private val barHeight = dp(64f)
    private val topSpace = dp(18f)          // free room above the bar for the raised puck
    private val bottomSpace = dp(10f)       // room below the bar for the soft shadow
    private val cornerRadius = dp(24f)
    private val notchHalfWidth = dp(32f)
    private val notchDepth = dp(30f)
    private val notchControl = dp(22f)
    private val puckSize = dp(40f)
    private val puckRaise = dp(16f)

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
        style = Paint.Style.STROKE
        color = Color.BLACK
    }

    private val barPath = Path()
    private val cornerRect = RectF()

    private val tabViews = ArrayList<ImageView>()
    private val puck = FrameLayout(context)
    private val puckIcon = ImageView(context)

    private var notchX = 0f
    private var animator: ValueAnimator? = null

    private val inactiveTint = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.nav_icon_inactive))
    private val activeTint = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.nav_icon_active))

    init {
        clipChildren = false
        clipToPadding = false
        // We draw the bar ourselves in onDraw().
        setWillNotDraw(false)

        items.forEachIndexed { index, item ->
            val tab = ImageView(context).apply {
                setImageResource(item.icon)
                imageTintList = inactiveTint
                scaleType = ImageView.ScaleType.CENTER
                // Icons sit a little lower than the exact bar center (matches the HTML design).
                setPadding(0, dp(6f).toInt(), 0, 0)
                contentDescription = item.label
                isClickable = true
                isFocusable = true
                background = selectableBackground()
                setOnClickListener { onTabClicked(index) }
            }
            tabViews.add(tab)
            addView(tab, LayoutParams(0, 0))
        }

        puck.apply {
            setBackgroundResource(R.drawable.bg_nav_puck)
            elevation = dp(8f)
            // Soft lime glow under the puck (Android 9+).
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                outlineSpotShadowColor = ContextCompat.getColor(context, R.color.lime)
                outlineAmbientShadowColor = ContextCompat.getColor(context, R.color.lime)
            }
            // The tab icon below already describes the screen for TalkBack.
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }
        puckIcon.apply {
            setImageResource(items[0].icon)
            imageTintList = activeTint
            scaleType = ImageView.ScaleType.CENTER
        }
        puck.addView(puckIcon, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, Gravity.CENTER))
        addView(puck, LayoutParams(puckSize.toInt(), puckSize.toInt()))

        updateTabIconVisibility(animate = false)
    }

    private fun selectableBackground() = android.util.TypedValue().let { value ->
        context.theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, value, true)
        ContextCompat.getDrawable(context, value.resourceId)
    }

    // ---------------------------------------------------------------- public API

    /**
     * Select a tab from code.
     * @param animate slide the notch and puck (true) or jump directly (false)
     * @param notify also call [onItemSelected]
     */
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
        val tabWidth = tabSpacing(width.toFloat()).toInt()
        tabViews.forEach {
            it.measure(
                MeasureSpec.makeMeasureSpec(tabWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(barHeight.toInt(), MeasureSpec.EXACTLY)
            )
        }
        puck.measure(
            MeasureSpec.makeMeasureSpec(puckSize.toInt(), MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(puckSize.toInt(), MeasureSpec.EXACTLY)
        )
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        val w = (right - left).toFloat()
        val tabWidth = tabSpacing(w)
        tabViews.forEachIndexed { index, tab ->
            val center = centerXFor(index, w)
            tab.layout(
                (center - tabWidth / 2).toInt(),
                topSpace.toInt(),
                (center + tabWidth / 2).toInt(),
                (topSpace + barHeight).toInt()
            )
        }
        puck.layout(0, (topSpace - puckRaise).toInt(), puckSize.toInt(), (topSpace - puckRaise + puckSize).toInt())
        if (animator?.isRunning != true) {
            notchX = centerXFor(selectedIndex, w)
        }
        positionPuck()
    }

    /** First and last tab centers keep a safe distance from the rounded corners. */
    private fun firstCenter() = cornerRadius + notchHalfWidth

    private fun tabSpacing(w: Float): Float {
        val first = firstCenter()
        return (w - 2 * first) / (items.size - 1)
    }

    private fun centerXFor(index: Int, w: Float = width.toFloat()): Float {
        return firstCenter() + index * tabSpacing(w)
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
            interpolator = DecelerateInterpolator(2f)
            addUpdateListener {
                notchX = it.animatedValue as Float
                positionPuck()
                invalidate()
            }
            start()
        }
        // Small "pop" of the puck when it lands.
        puck.animate().cancel()
        puck.scaleX = 0.85f
        puck.scaleY = 0.85f
        puck.animate().scaleX(1f).scaleY(1f).setDuration(360L)
            .setInterpolator(OvershootInterpolator(2.2f)).start()
    }

    private fun positionPuck() {
        puck.translationX = notchX - puckSize / 2
    }

    private fun updateTabIconVisibility(animate: Boolean) {
        tabViews.forEachIndexed { index, tab ->
            val target = if (index == selectedIndex) 0f else 1f
            tab.isSelected = index == selectedIndex
            if (animate) {
                tab.animate().alpha(target).setDuration(150L).start()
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

        // Soft drop shadow made of a few translucent strokes (works on every Android version).
        val shadowOffset = dp(4f)
        canvas.save()
        canvas.translate(0f, shadowOffset)
        for (i in 1..6) {
            shadowPaint.strokeWidth = dp(i * 2f)
            shadowPaint.alpha = 9
            canvas.drawPath(barPath, shadowPaint)
        }
        canvas.restore()

        canvas.drawPath(barPath, barPaint)
        canvas.drawPath(barPath, strokePaint)
    }

    private fun buildBarPath(centerX: Float) {
        val w = width.toFloat()
        val top = topSpace
        val bottom = topSpace + barHeight
        val r = cornerRadius
        // Keep the whole notch inside the straight part of the top edge.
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
