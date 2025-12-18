package com.example.mindwell

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout


class Login : AppCompatActivity() {

    /* UI Components - Connected to activity_login.xml */
    private lateinit var btnBack: ImageView              // Back button
    private lateinit var emailInput: TextInputEditText   // Email input field
    private lateinit var passwordInput: TextInputEditText // Password input field
    private lateinit var emailInputLayout: TextInputLayout    // Email input container
    private lateinit var passwordInputLayout: TextInputLayout // Password input container
    private lateinit var btnLoginSubmit: MaterialButton  // Login submit button
    private lateinit var signupLink: TextView            // Link to signup screen
    private lateinit var headerSection: LinearLayout     // Header section container
    private lateinit var formSection: LinearLayout       // Form section container

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()  // Enable edge-to-edge display
        setContentView(R.layout.activity_login)  // Load login layout

        /* Initialize login screen */
        initViews()                    // Find views by ID from layout
        prefillEmailFromIntent()       // Prefill email if passed from SignUp
        setupClickListeners()          // Setup button click handlers
        startAnimations()              // Start entrance animations
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btn_back)
        emailInput = findViewById(R.id.email_input)
        passwordInput = findViewById(R.id.password_input)
        emailInputLayout = findViewById(R.id.email_input_layout)
        passwordInputLayout = findViewById(R.id.password_input_layout)
        btnLoginSubmit = findViewById(R.id.btn_login_submit)
        signupLink = findViewById(R.id.signup_link)
        headerSection = findViewById(R.id.header_section)
        formSection = findViewById(R.id.form_section)
    }

    private fun prefillEmailFromIntent() {
        val prefilledEmail = intent?.getStringExtra("prefill_email")
        if (!prefilledEmail.isNullOrBlank()) {
            emailInput.setText(prefilledEmail)
            passwordInput.requestFocus()
        }
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }

        btnLoginSubmit.setOnClickListener {
            handleLogin()
        }

        signupLink.setOnClickListener {
            navigateToSignup()
        }
    }

    private fun startAnimations() {
        // Header section slide in from top
        val slideInTop = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
        slideInTop.duration = 600
        headerSection.startAnimation(slideInTop)

        // Form section slide in from bottom with delay
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            val slideInBottom = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
            slideInBottom.duration = 500
            formSection.startAnimation(slideInBottom)
        }, 200)
    }

    private fun handleLogin() {
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()

        // Reset error states
        emailInputLayout.error = null
        passwordInputLayout.error = null

        // Validate inputs
        var isValid = true

        if (TextUtils.isEmpty(email)) {
            emailInputLayout.error = "Email is required"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInputLayout.error = "Please enter a valid email"
            isValid = false
        }

        if (TextUtils.isEmpty(password)) {
            passwordInputLayout.error = "Password is required"
            isValid = false
        } else if (password.length < 6) {
            passwordInputLayout.error = "Password must be at least 6 characters"
            isValid = false
        }

        if (isValid) {
            // TODO: Implement actual login logic with backend
            // For now, just navigate to main activity
            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
            navigateToMainActivity()
        }
    }

    private fun navigateToSignup() {
        val intent = Intent(this, SignUp::class.java)
        startActivity(intent)
        finish()
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }

    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }
}