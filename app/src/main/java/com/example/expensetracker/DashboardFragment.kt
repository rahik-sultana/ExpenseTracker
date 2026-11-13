package com.example.expensetracker

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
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

        val tvGreetingTime = view.findViewById<TextView>(R.id.tvGreetingTime)
        val tvDashboardName = view.findViewById<TextView>(R.id.tvDashboardName)
        val tvHeaderAvatar = view.findViewById<TextView>(R.id.tvHeaderAvatar)

        // 1. Dynamic Greeting based on time
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        tvGreetingTime.text = when (hour) {
            in 4..11 -> "Good morning,"
            in 12..16 -> "Good afternoon,"
            else -> "Good evening,"
        }

        // 2. Load user's saved name & avatar initials
        val fullName = UserManager.getUserName(requireContext())
        val firstName = fullName.split(" ").firstOrNull { it.isNotBlank() } ?: fullName

        if (firstName.isNotBlank()) {
            tvDashboardName.text = firstName
            val initials = fullName.split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .map { it.first().uppercase() }
                .joinToString("")
            tvHeaderAvatar.text = if (initials.isNotEmpty()) initials else "MS"
        } else {
            tvDashboardName.text = "Mahabub"
            tvHeaderAvatar.text = "MS"
        }

        // 3. Theme Toggle Pill (Matches HTML .theme-toggle)
        val btnThemeToggle = view.findViewById<LinearLayout>(R.id.btnThemeToggle)
        val tvThemeIcon = view.findViewById<TextView>(R.id.tvThemeIcon)
        val tvThemeLabel = view.findViewById<TextView>(R.id.tvThemeLabel)

        fun updateThemePillUI() {
            val isDark = UserManager.isDarkMode(requireContext())
            if (isDark) {
                tvThemeIcon.text = "🌙"
                tvThemeLabel.text = "Dark Mode"
            } else {
                tvThemeIcon.text = "☀️"
                tvThemeLabel.text = "Light Mode"
            }
        }
        updateThemePillUI()

        btnThemeToggle.setOnClickListener {
            val newMode = !UserManager.isDarkMode(requireContext())
            UserManager.setDarkMode(requireContext(), newMode)
            updateThemePillUI()
        }

        // 4. Quick Actions
        val btnQuickAdd = view.findViewById<LinearLayout>(R.id.btnQuickAdd)
        val btnQuickHistory = view.findViewById<LinearLayout>(R.id.btnQuickHistory)
        val btnQuickBudget = view.findViewById<LinearLayout>(R.id.btnQuickBudget)
        val btnQuickAi = view.findViewById<LinearLayout>(R.id.btnQuickAi)
        val tvSeeAllRecent = view.findViewById<TextView>(R.id.tvSeeAllRecent)

        btnQuickAdd.setOnClickListener {
            val intent = Intent(requireContext(), AddExpenseActivity::class.java)
            startActivity(intent)
        }

        btnQuickHistory.setOnClickListener {
            navigateToAnalytics()
        }

        tvSeeAllRecent.setOnClickListener {
            navigateToAnalytics()
        }

        btnQuickBudget.setOnClickListener {
            Toast.makeText(requireContext(), "Monthly Budget: ৳ 30,000 (57% remaining)", Toast.LENGTH_SHORT).show()
        }

        btnQuickAi.setOnClickListener {
            Toast.makeText(requireContext(), "AI Tip: Food spending is 40% higher this month. Meal prepping can save up to ৳2,000!", Toast.LENGTH_LONG).show()
        }
    }

    private fun navigateToAnalytics() {
        (activity as? MainActivity)?.selectTab(2)
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, NotificationsFragment())
            .addToBackStack(null)
            .commit()
    }
}
