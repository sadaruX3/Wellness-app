package com.example.mindwell

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.mindwell.fragments.CalendarFragment
import com.example.mindwell.fragments.HabitFragment
import com.example.mindwell.fragments.HomeFragment
import com.example.mindwell.fragments.HydrationFragment
import com.example.mindwell.fragments.SettingsFragment
import com.example.mindwell.utils.NotificationHelper
import com.example.mindwell.utils.ReminderManager
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView


class MainActivity : AppCompatActivity() {

    /* UI Components - Connected to activity_main.xml */
    private lateinit var toolbar: MaterialToolbar          // Top app bar with title
    private lateinit var bottomNavigation: BottomNavigationView  // Bottom navigation menu

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()  // Enable edge-to-edge display
        setContentView(R.layout.activity_main)  // Load main layout

        /* Initialize app services */
        // Create notification channel for reminders (uses NotificationHelper utility)
        NotificationHelper.createNotificationChannel(this)
        
        // Reschedule all reminders on app startup (uses ReminderManager utility)
        ReminderManager.rescheduleAllReminders(this)
        
        /* Initialize UI components */
        initViews()                    // Find views by ID from layout
        setupBottomNavigation()        // Configure bottom navigation menu

        // Load default fragment (HomeFragment) if no saved state
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())  // Load home fragment as default
            updateToolbarTitle("")        // Clear toolbar title
        }
    }


    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)                    // MaterialToolbar from layout
        bottomNavigation = findViewById(R.id.bottom_navigation)  // BottomNavigationView from layout
        setSupportActionBar(toolbar)  // Set toolbar as action bar
    }


    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragmentWithAnimation(HomeFragment(), "Home")      // Load home fragment
                    updateToolbarTitle("")
                    true
                }
                R.id.nav_calendar -> {
                    loadFragmentWithAnimation(CalendarFragment(), "Calendar")  // Load calendar fragment
                    updateToolbarTitle("")
                    true
                }
                R.id.nav_hydration -> {
                    loadFragmentWithAnimation(HydrationFragment(), "Hydration")  // Load hydration fragment
                    updateToolbarTitle("")
                    true
                }
                R.id.nav_habit -> {
                    loadFragmentWithAnimation(HabitFragment(), "Habit")      // Load habit fragment
                    updateToolbarTitle("")
                    true
                }
                R.id.nav_settings -> {
                    loadFragmentWithAnimation(SettingsFragment(), "Settings")  // Load settings fragment
                    updateToolbarTitle("")
                    true
                }
                else -> false
            }
        }
        
        /* Add haptic feedback for better UX */
        bottomNavigation.setOnItemReselectedListener { item ->
            // Provide haptic feedback when reselecting the same item
            bottomNavigation.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }


    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)  // Replace content in fragment container
            .commit()
    }
    

    private fun loadFragmentWithAnimation(fragment: Fragment, fragmentName: String) {
        val transaction = supportFragmentManager.beginTransaction()
        
        /* Add slide animations for smooth transitions */
        transaction.setCustomAnimations(
            R.anim.slide_in_right,    // Enter animation
            R.anim.slide_out_left,    // Exit animation
            R.anim.slide_in_left,     // Pop enter animation
            R.anim.slide_out_right    // Pop exit animation
        )
        
        transaction.replace(R.id.fragment_container, fragment)  // Replace fragment content
        transaction.commit()
        
        /* Add haptic feedback for better user experience */
        bottomNavigation.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
    }


    private fun updateToolbarTitle(title: String) {
        toolbar.title = title  // Set toolbar title text
    }
    
}