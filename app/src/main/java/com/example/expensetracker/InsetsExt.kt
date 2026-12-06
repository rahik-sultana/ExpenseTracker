package com.example.expensetracker

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.max

/**
 * Edge-to-edge helper.
 *
 * Android 15+ draws the app behind the status bar and the gesture bar. This function adds the
 * size of those bars as extra padding, so content is not hidden behind them while the
 * background still reaches the screen edges.
 *
 * The padding already written in the XML is kept; the insets are added on top of it.
 */
fun View.applySystemBarInsets(top: Boolean = true, bottom: Boolean = true) {
    val startLeft = paddingLeft
    val startTop = paddingTop
    val startRight = paddingRight
    val startBottom = paddingBottom

    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
        view.setPadding(
            startLeft + bars.left,
            startTop + if (top) bars.top else 0,
            startRight + bars.right,
            // When the keyboard is open it replaces the gesture bar area.
            startBottom + if (bottom) max(bars.bottom, keyboard.bottom) else 0
        )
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
