package com.example.expensetracker

import android.content.Intent
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment

class MainActivity : AppCompatActivity() {

    private lateinit var curvedNavBar: CurvedBottomNavView
    private lateinit var floatingActiveCircle: FrameLayout
    private lateinit var ivActiveIcon: ImageView

    private lateinit var tabHome: FrameLayout
    private lateinit var tabHistory: FrameLayout
    private lateinit var tabAnalytics: FrameLayout
    private lateinit var tabProfile: FrameLayout

    private lateinit var ivTabHome: ImageView
    private lateinit var ivTabHistory: ImageView
    private lateinit var ivTabAnalytics: ImageView
    private lateinit var ivTabProfile: ImageView

    private var currentTabIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply saved theme (defaults to dark mode) before layout inflation
        UserManager.applyTheme(this)

        super.onCreate(savedInstanceState)

        // 1. First-Time Check:
        if (UserManager.isFirstTime(this)) {
            val intent = Intent(this, WelcomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        curvedNavBar = findViewById(R.id.curvedNavBar)
        floatingActiveCircle = findViewById(R.id.floatingActiveCircle)
        ivActiveIcon = findViewById(R.id.ivActiveIcon)

        tabHome = findViewById(R.id.tabHome)
        tabHistory = findViewById(R.id.tabHistory)
        tabAnalytics = findViewById(R.id.tabAnalytics)
        tabProfile = findViewById(R.id.tabProfile)

        ivTabHome = findViewById(R.id.ivTabHome)
        ivTabHistory = findViewById(R.id.ivTabHistory)
        ivTabAnalytics = findViewById(R.id.ivTabAnalytics)
        ivTabProfile = findViewById(R.id.ivTabProfile)

        // Set Tab Click Listeners with Sliding Notch and Floating Ball Animation
        tabHome.setOnClickListener {
            if (currentTabIndex != 0) {
                it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                selectTab(0, animate = true)
                loadFragment(DashboardFragment())
            }
        }

        tabHistory.setOnClickListener {
            if (currentTabIndex != 1) {
                it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                selectTab(1, animate = true)
                loadFragment(NotificationsFragment())
            }
        }

        tabAnalytics.setOnClickListener {
            if (currentTabIndex != 2) {
                it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                selectTab(2, animate = true)
                loadFragment(NotificationsFragment())
            }
        }

        tabProfile.setOnClickListener {
            if (currentTabIndex != 3) {
                it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                selectTab(3, animate = true)
                loadFragment(ProfileFragment())
            }
        }

        // Initialize active tab position once views are laid out
        curvedNavBar.post {
            selectTab(0, animate = false)
        }

        if (savedInstanceState == null) {
            loadFragment(DashboardFragment())
        }
    }

    /**
     * Slides the cradle notch and the elevated floating circle to the target tab center,
     * exactly reproducing the "Animated Bottom Navigation In Figma" spec.
     */
    fun selectTab(index: Int, animate: Boolean = true) {
        currentTabIndex = index

        val targetTab = when (index) {
            0 -> tabHome
            1 -> tabHistory
            2 -> tabAnalytics
            3 -> tabProfile
            else -> tabHome
        }

        val activeIconRes = when (index) {
            0 -> R.drawable.ic_nav_home
            1 -> R.drawable.ic_nav_history
            2 -> R.drawable.ic_nav_analytics
            3 -> R.drawable.ic_nav_profile
            else -> R.drawable.ic_nav_home
        }

        val allIcons = listOf(ivTabHome, ivTabHistory, ivTabAnalytics, ivTabProfile)

        targetTab.post {
            // Target center X relative to curvedNavBar
            val targetCenterX = targetTab.x + (targetTab.width / 2f)
            val circleTargetX = targetCenterX - (floatingActiveCircle.width / 2f)

            if (animate) {
                // 1. Animate curved notch cradle
                curvedNavBar.animateNotchTo(targetCenterX, 300L)

                // 2. Animate floating circle translation and spring bounce
                floatingActiveCircle.animate()
                    .translationX(circleTargetX)
                    .setDuration(300L)
                    .setInterpolator(OvershootInterpolator(1.15f))
                    .withStartAction {
                        floatingActiveCircle.animate()
                            .scaleX(0.85f)
                            .scaleY(0.85f)
                            .setDuration(100L)
                            .withEndAction {
                                ivActiveIcon.setImageResource(activeIconRes)
                                floatingActiveCircle.animate()
                                    .scaleX(1.12f)
                                    .scaleY(1.12f)
                                    .setDuration(120L)
                                    .withEndAction {
                                        floatingActiveCircle.animate()
                                            .scaleX(1f)
                                            .scaleY(1f)
                                            .setDuration(80L)
                                            .start()
                                    }
                                    .start()
                            }
                            .start()
                    }
                    .start()
            } else {
                curvedNavBar.notchCenterX = targetCenterX
                floatingActiveCircle.translationX = circleTargetX
                ivActiveIcon.setImageResource(activeIconRes)
            }

            // Hide the icon of the active tab (since the floating active circle replaces it)
            // and show all other icons clearly
            allIcons.forEachIndexed { i, icon ->
                if (i == index) {
                    icon.animate().alpha(0f).setDuration(120L).start()
                } else {
                    icon.animate().alpha(1f).setDuration(150L).start()
                }
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
