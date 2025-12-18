package com.example.mindwell

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class AccessScreen : AppCompatActivity() {

    private lateinit var welcomeLogo: ImageView
    private lateinit var welcomeTitle: TextView
    private lateinit var welcomeSubtitle: TextView
    private lateinit var btnLogin: MaterialButton
    private lateinit var btnSignup: MaterialButton
    private lateinit var welcomeSection: LinearLayout
    private lateinit var buttonSection: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_access_screen)

        initViews()
        setupClickListeners()
        startAnimations()
    }

    private fun initViews() {
        welcomeLogo = findViewById(R.id.welcome_logo)
        welcomeTitle = findViewById(R.id.welcome_title)
        welcomeSubtitle = findViewById(R.id.welcome_subtitle)
        btnLogin = findViewById(R.id.btn_login)
        btnSignup = findViewById(R.id.btn_signup)
        welcomeSection = findViewById(R.id.welcome_section)
        buttonSection = findViewById(R.id.button_section)
    }

    private fun setupClickListeners() {
        btnLogin.setOnClickListener {
            navigateToLogin()
        }

        btnSignup.setOnClickListener {
            navigateToSignup()
        }
    }

    private fun startAnimations() {
        // Welcome section slide in from top
        val slideInTop = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
        slideInTop.duration = 800
        welcomeSection.startAnimation(slideInTop)

        // Button section slide in from bottom with delay
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            val slideInBottom = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
            slideInBottom.duration = 600
            buttonSection.startAnimation(slideInBottom)
        }, 300)
    }

    private fun navigateToLogin() {
        val intent = Intent(this, Login::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }

    private fun navigateToSignup() {
        val intent = Intent(this, SignUp::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finishAffinity() // Close the app completely
    }
}