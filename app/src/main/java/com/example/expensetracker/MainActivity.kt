package com.example.expensetracker

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: CurvedBottomNavView

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // First time? Show the Welcome screen before anything else.
        if (UserManager.isFirstTime(this)) {
            val intent = Intent(this, WelcomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        bottomNav = findViewById(R.id.bottomNav)
        // Keep the bar above the gesture area, and hide it while the keyboard is open.
        val navHost = findViewById<android.view.View>(R.id.navHost)
        navHost.applySystemBarInsets(top = false)
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainRootLayout)) { _, insets ->
            val imeOpen = insets.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime())
            navHost.visibility = if (imeOpen) android.view.View.GONE else android.view.View.VISIBLE
            insets
        }

        // After a theme change (or rotation) Android recreates this screen.
        // Fragments come back by themselves, so we only restore which tab was selected.
        val startIndex = savedInstanceState?.getInt(KEY_TAB_INDEX) ?: 0
        bottomNav.select(startIndex, animate = false)
        if (savedInstanceState == null) {
            showTab(startIndex)
        }

        bottomNav.onItemSelected = { index -> showTab(index) }

        // Back button: go to Home first, then leave the app.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (bottomNav.selectedIndex != 0) {
                    bottomNav.select(0, animate = true, notify = true)
                } else {
                    finish()
                }
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::bottomNav.isInitialized) {
            outState.putInt(KEY_TAB_INDEX, bottomNav.selectedIndex)
        }
    }

    /** Lets a fragment (for example Dashboard quick actions) switch tabs. */
    fun openTab(index: Int) {
        bottomNav.select(index, animate = true, notify = true)
    }

    private fun showTab(index: Int) {
        val fragment: Fragment = when (index) {
            0 -> DashboardFragment()
            1 -> HistoryFragment()
            2 -> NotificationsFragment()
            else -> ProfileFragment()
        }
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private companion object {
        const val KEY_TAB_INDEX = "selected_tab_index"
    }
}
