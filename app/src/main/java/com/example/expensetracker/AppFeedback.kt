package com.example.expensetracker

import android.app.Activity
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import com.google.android.material.snackbar.Snackbar

/**
 * Displays styled Snackbars anchored above the bottom navigation bar (when inside MainActivity).
 */
object AppFeedback {

    enum class Tone { NORMAL, SUCCESS, ERROR }

    fun show(
        activity: Activity,
        message: String,
        tone: Tone = Tone.NORMAL,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null
    ) {
        val root = activity.findViewById<View>(R.id.mainRootLayout)
            ?: activity.findViewById(android.R.id.content)
        val anchor = activity.findViewById<View>(R.id.navHost)

        val duration = if (actionLabel != null) Snackbar.LENGTH_LONG else Snackbar.LENGTH_SHORT
        val snackbar = Snackbar.make(root, message, duration)

        if (anchor != null && anchor.visibility == View.VISIBLE) {
            snackbar.anchorView = anchor
        }

        val snackView = snackbar.view
        val density = activity.resources.displayMetrics.density
        val bg = GradientDrawable().apply {
            setColor(ContextCompat.getColor(activity, R.color.snackbar_bg))
            cornerRadius = 16f * density
            setStroke((1f * density).toInt(), ContextCompat.getColor(activity, R.color.border_subtle))
        }
        snackView.background = bg
        (snackView.layoutParams as? ViewGroup.MarginLayoutParams)?.let { lp ->
            val marginH = (14f * density).toInt()
            val marginB = (10f * density).toInt()
            lp.setMargins(marginH, 0, marginH, marginB)
            snackView.layoutParams = lp
        }

        snackbar.setTextColor(ContextCompat.getColor(activity, R.color.snackbar_text))

        val textView = snackView.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
        val iconSpec = when (tone) {
            Tone.SUCCESS -> R.drawable.ic_check to R.color.lime
            Tone.ERROR -> R.drawable.ic_warning to R.color.expense
            Tone.NORMAL -> null
        }
        if (textView != null && iconSpec != null) {
            val rawDrawable = ContextCompat.getDrawable(activity, iconSpec.first)?.mutate()
            if (rawDrawable != null) {
                val wrapped = DrawableCompat.wrap(rawDrawable)
                DrawableCompat.setTint(wrapped, ContextCompat.getColor(activity, iconSpec.second))
                val size = (18f * density).toInt()
                wrapped.setBounds(0, 0, size, size)
                textView.setCompoundDrawablesRelative(wrapped, null, null, null)
                textView.compoundDrawablePadding = (10f * density).toInt()
            }
        }

        if (actionLabel != null && onAction != null) {
            val actionColor = if (tone == Tone.ERROR) {
                ContextCompat.getColor(activity, R.color.expense)
            } else {
                ContextCompat.getColor(activity, R.color.lime)
            }
            snackbar.setActionTextColor(actionColor)
            snackbar.setAction(actionLabel) { onAction() }
        }

        snackbar.show()
    }
}
