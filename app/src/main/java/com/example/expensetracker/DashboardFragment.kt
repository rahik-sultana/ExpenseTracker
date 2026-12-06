package com.example.expensetracker

import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar

class DashboardFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.applySystemBarInsets()

        bindGreeting(view)
        bindThemeToggle(view)
        bindBalance(view)
        buildWeekChart(view)
        bindQuickActions(view)
        bindRecent(view)
    }

    // ---- Greeting + avatar ----------------------------------------------------------------

    private fun bindGreeting(view: View) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        view.findViewById<TextView>(R.id.tvGreetingTime).text = when (hour) {
            in 4..11 -> "Good morning,"
            in 12..16 -> "Good afternoon,"
            else -> "Good evening,"
        }

        val fullName = UserManager.getUserName(requireContext())
        val firstName = fullName.split(" ").firstOrNull { it.isNotBlank() } ?: "Friend"
        view.findViewById<TextView>(R.id.tvDashboardName).text = firstName

        val initials = fullName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
        view.findViewById<TextView>(R.id.tvHeaderAvatar).text = initials.ifEmpty { "ET" }
    }

    // ---- Light / Dark toggle --------------------------------------------------------------

    private fun bindThemeToggle(view: View) {
        val toggle = view.findViewById<TextView>(R.id.btnThemeToggle)
        val isDark = UserManager.isDarkMode(requireContext())
        toggle.text = if (isDark) "🌙 Dark" else "☀️ Light"
        toggle.setOnClickListener {
            // This recreates the screen with the new theme. MainActivity restores the selected tab.
            UserManager.setDarkMode(requireContext(), !isDark)
        }
    }

    // ---- Balance card (demo numbers until the database phase) -------------------------------

    private fun bindBalance(view: View) {
        val months = arrayOf("January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December")
        val month = months[Calendar.getInstance().get(Calendar.MONTH)]
        view.findViewById<TextView>(R.id.tvBalanceLabel).text = "$month balance"

        val income = 42_000L
        val expense = 17_150L
        view.findViewById<TextView>(R.id.tvTotalBalance).text = limeCurrency(Format.taka(income - expense))
        view.findViewById<TextView>(R.id.tvTotalIncome).text = Format.taka(income)
        view.findViewById<TextView>(R.id.tvTotalExpense).text = Format.taka(expense)
    }

    /** Colors the ৳ sign lime, like the design. */
    private fun limeCurrency(text: String): CharSequence {
        val spannable = SpannableString(text)
        spannable.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.lime)),
            0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        return spannable
    }

    // ---- Weekly spending bars -------------------------------------------------------------

    private fun buildWeekChart(view: View) {
        val values = longArrayOf(360, 480, 300, 540, 420, 580, 260)   // demo data (Taka)
        val labels = arrayOf("M", "T", "W", "T", "F", "S", "S")
        val highest = values.indices.maxByOrNull { values[it] } ?: 0
        val maxValue = values.max().toFloat()

        view.findViewById<TextView>(R.id.tvWeekTotal).text = Format.taka(values.sum())

        val bars = view.findViewById<LinearLayout>(R.id.weekBars)
        val days = view.findViewById<LinearLayout>(R.id.weekDays)
        val density = resources.displayMetrics.density
        val maxHeight = 96 * density
        val barGap = (6 * density).toInt()
        bars.removeAllViews()
        days.removeAllViews()

        values.forEachIndexed { index, value ->
            val isHighest = index == highest

            // One column: wide rounded bar filling the column width (like flex: 1; gap: 8px in HTML)
            val column = LinearLayout(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
                gravity = Gravity.BOTTOM
            }
            val bar = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    (maxHeight * value / maxValue).toInt().coerceAtLeast((8 * density).toInt())
                ).apply {
                    marginStart = barGap
                    marginEnd = barGap
                }
                setBackgroundResource(if (isHighest) R.drawable.bg_bar_active else R.drawable.bg_bar_inactive)
                contentDescription = "${labels[index]}: ${Format.taka(value)}"
            }
            column.addView(bar)
            bars.addView(column)

            days.addView(TextView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                gravity = Gravity.CENTER
                text = labels[index]
                textSize = 11f
                setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        if (isHighest) R.color.text_primary else R.color.text_secondary
                    )
                )
                if (isHighest) setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
        }
    }

    // ---- Quick actions --------------------------------------------------------------------

    private fun bindQuickActions(view: View) {
        view.findViewById<View>(R.id.btnQuickAdd).setOnClickListener {
            startActivity(Intent(requireContext(), AddExpenseActivity::class.java))
        }
        view.findViewById<View>(R.id.btnQuickHistory).setOnClickListener { openHistory() }
        view.findViewById<View>(R.id.tvSeeAllRecent).setOnClickListener { openHistory() }

        view.findViewById<View>(R.id.btnQuickBudget).setOnClickListener {
            Toast.makeText(requireContext(), "Monthly budget: ৳ 30,000", Toast.LENGTH_SHORT).show()
        }
        view.findViewById<View>(R.id.btnQuickAi).setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Food spending is 40% higher than last month.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun openHistory() {
        // Go through the bottom bar so the notch animates too.
        (activity as? MainActivity)?.openTab(1)
    }

    // ---- Recent transactions --------------------------------------------------------------

    private fun bindRecent(view: View) {
        val adapter = TransactionAdapter(showDay = true)
        val list = view.findViewById<RecyclerView>(R.id.rvRecent)
        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = adapter
        adapter.submitList(
            SampleData.transactions().take(3).map { TransactionListItem.Row(it) }
        )
    }
}
