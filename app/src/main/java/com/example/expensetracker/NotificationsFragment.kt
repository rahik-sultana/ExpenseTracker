package com.example.expensetracker

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

class NotificationsFragment : Fragment() {

    private data class CategoryStat(val name: String, val amount: Long, val colorRes: Int)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_notifications, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.applySystemBarInsets()

        val tabWeek = view.findViewById<TextView>(R.id.tabWeek)
        val tabMonth = view.findViewById<TextView>(R.id.tabMonth)
        val tabYear = view.findViewById<TextView>(R.id.tabYear)
        val tabs = listOf(tabWeek to 0, tabMonth to 1, tabYear to 2)

        fun renderPeriod(periodIndex: Int) {
            val primaryColor = ContextCompat.getColor(requireContext(), R.color.text_primary)
            val secondaryColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)
            tabs.forEach { (tab, index) ->
                val isSelected = index == periodIndex
                tab.setBackgroundResource(
                    if (isSelected) R.drawable.bg_segment_expense_selected
                    else R.drawable.bg_segment_unselected
                )
                tab.elevation = if (isSelected) 4f else 0f
                tab.setTextColor(if (isSelected) primaryColor else secondaryColor)
            }

            val stats = when (periodIndex) {
                0 -> listOf(
                    CategoryStat("Food", 1420, R.color.lime),
                    CategoryStat("Transport", 680, R.color.ink),
                    CategoryStat("Shopping", 620, R.color.amber),
                    CategoryStat("Bills", 400, R.color.sky),
                    CategoryStat("Other", 300, R.color.expense)
                )
                2 -> listOf(
                    CategoryStat("Food", 72400, R.color.lime),
                    CategoryStat("Transport", 34200, R.color.ink),
                    CategoryStat("Shopping", 28900, R.color.amber),
                    CategoryStat("Bills", 24600, R.color.sky),
                    CategoryStat("Other", 19900, R.color.expense)
                )
                else -> listOf(
                    CategoryStat("Food", 6517, R.color.lime),
                    CategoryStat("Transport", 3087, R.color.ink),
                    CategoryStat("Shopping", 2744, R.color.amber),
                    CategoryStat("Bills", 2401, R.color.sky),
                    CategoryStat("Other", 2401, R.color.expense)
                )
            }

            val total = stats.sumOf { it.amount }
            view.findViewById<TextView>(R.id.tvAnalyticsTotal).text = Format.taka(total)

            val donut = view.findViewById<DonutChartView>(R.id.donutChart)
            donut.setSlices(
                stats.map {
                    DonutChartView.Slice(it.amount.toFloat(), ContextCompat.getColor(requireContext(), it.colorRes))
                }
            )

            val container = view.findViewById<LinearLayout>(R.id.breakdownContainer)
            container.removeAllViews()
            val maxAmount = stats.maxOf { it.amount }.toFloat()
            val density = resources.displayMetrics.density

            stats.forEachIndexed { i, stat ->
                val color = ContextCompat.getColor(requireContext(), stat.colorRes)
                val row = LinearLayout(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        if (i < stats.lastIndex) bottomMargin = (12 * density).toInt()
                    }
                    gravity = Gravity.CENTER_VERTICAL
                    orientation = LinearLayout.HORIZONTAL
                }

                val dot = View(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams((10 * density).toInt(), (10 * density).toInt())
                    setBackgroundResource(R.drawable.bg_dot)
                    backgroundTintList = ColorStateList.valueOf(color)
                }

                val name = TextView(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams((76 * density).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                        marginStart = (8 * density).toInt()
                    }
                    text = stat.name
                    textSize = 13f
                    setTextColor(primaryColor)
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                }

                val progress = ProgressBar(requireContext(), null, android.R.attr.progressBarStyleHorizontal).apply {
                    layoutParams = LinearLayout.LayoutParams(0, (6 * density).toInt(), 1f).apply {
                        marginStart = (8 * density).toInt()
                        marginEnd = (10 * density).toInt()
                    }
                    max = 100
                    progress = ((stat.amount / maxAmount) * 100).toInt().coerceAtLeast(4)
                    progressTintList = ColorStateList.valueOf(color)
                    progressBackgroundTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(requireContext(), R.color.bg_chip)
                    )
                }

                val amount = TextView(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                    text = Format.taka(stat.amount)
                    textSize = 13f
                    setTextColor(primaryColor)
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                }

                row.addView(dot)
                row.addView(name)
                row.addView(progress)
                row.addView(amount)
                container.addView(row)
            }
        }

        tabs.forEach { (tab, index) -> tab.setOnClickListener { renderPeriod(index) } }
        renderPeriod(1)
    }
}
