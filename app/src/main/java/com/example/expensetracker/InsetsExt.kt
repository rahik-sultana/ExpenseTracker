package com.example.expensetracker

import android.graphics.Rect
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.max

/**
 * Edge-to-edge helper.
 *
 * Android 15+ draws the app behind the status bar, gesture bar, and keyboard.
 * This adds those inset sizes as padding and automatically scrolls the focused
 * input field above the keyboard when it opens.
 */
fun View.applySystemBarInsets(top: Boolean = true, bottom: Boolean = true) {
    val startLeft = paddingLeft
    val startTop = paddingTop
    val startRight = paddingRight
    val startBottom = paddingBottom
    val extraClearance = (24 * resources.displayMetrics.density).toInt()

    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
        view.setPadding(
            startLeft + bars.left,
            startTop + if (top) bars.top else 0,
            startRight + bars.right,
            startBottom + if (bottom) max(bars.bottom, keyboard.bottom) else 0
        )

        // When keyboard opens, smoothly bring the focused EditText above it.
        if (keyboard.bottom > bars.bottom) {
            view.post {
                val focused = view.findFocus() ?: return@post
                val scroll = (view as? ScrollView) ?: findFirstScrollView(view)
                val rect = Rect(0, 0, focused.width, focused.height + extraClearance)
                if (scroll != null) {
                    scroll.requestChildRectangleOnScreen(focused, rect, false)
                } else {
                    focused.requestRectangleOnScreen(rect, false)
                }
            }
        }
        insets
    }
    if (isAttachedToWindow) {
        ViewCompat.requestApplyInsets(this)
    } else {
        addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {
                v.removeOnAttachStateChangeListener(this)
                ViewCompat.requestApplyInsets(v)
            }

            override fun onViewDetachedFromWindow(v: View) = Unit
        })
    }
}

private fun findFirstScrollView(root: View): ScrollView? {
    if (root is ScrollView) return root
    if (root is ViewGroup) {
        for (i in 0 until root.childCount) {
            findFirstScrollView(root.getChildAt(i))?.let { return it }
        }
    }
    return null
}
