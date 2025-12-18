package com.example.mindwell

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity


class LaunchScreen : AppCompatActivity() {

    /* UI Components - Connected to activity_launch_screen.xml */
    private lateinit var logoImage: ImageView        // App logo (r1 drawable)
    private lateinit var appName: TextView          // App name text
    private lateinit var appTagline: TextView       // App tagline text
    private lateinit var logoContainer: LinearLayout // Container for logo and text
    private lateinit var loadingContainer: LinearLayout // Loading indicator container

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()  // Enable edge-to-edge display
        setContentView(R.layout.activity_launch_screen)  // Load launch screen layout

        /* Initialize and start launch sequence */
        initViews()           // Find views by ID from layout
        startAnimations()     // Start entrance animations
        navigateToAccessScreen()  // Auto-navigate after delay
    }


    private fun initViews() {
        logoImage = findViewById(R.id.logo_image)        // Logo ImageView
        appName = findViewById(R.id.app_name)            // App name TextView
        appTagline = findViewById(R.id.app_tagline)      // App tagline TextView
        logoContainer = findViewById(R.id.logo_container) // Logo container LinearLayout
        loadingContainer = findViewById(R.id.loading_container) // Loading container LinearLayout
    }


    private fun startAnimations() {
        /* Logo fade in and scale animation */
        val logoAnimation = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        logoAnimation.duration = 1000
        logoImage.startAnimation(logoAnimation)

        /* App name slide up animation with delay */
        Handler(Looper.getMainLooper()).postDelayed({
            val slideUpAnimation = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
            slideUpAnimation.duration = 800
            appName.startAnimation(slideUpAnimation)
            appName.alpha = 1f  // Make visible
        }, 500)

        /* Tagline fade in animation with delay */
        Handler(Looper.getMainLooper()).postDelayed({
            val fadeInAnimation = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
            fadeInAnimation.duration = 600
            appTagline.startAnimation(fadeInAnimation)
            appTagline.alpha = 1f  // Make visible
        }, 1000)

        /* Loading container fade in with delay */
        Handler(Looper.getMainLooper()).postDelayed({
            val fadeInAnimation = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
            fadeInAnimation.duration = 400
            loadingContainer.startAnimation(fadeInAnimation)
            loadingContainer.alpha = 1f  // Make visible
        }, 1500)
    }


    private fun navigateToAccessScreen() {
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, AccessScreen::class.java)  // Create intent for AccessScreen
            startActivity(intent)  // Start AccessScreen activity
            finish()  // Close LaunchScreen
            // Add smooth transition animation
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }, 3000) // 3 seconds delay for splash screen
    }
}