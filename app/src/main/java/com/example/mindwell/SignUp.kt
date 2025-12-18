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
import com.example.mindwell.utils.ProfileManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SignUp : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var fullnameInput: TextInputEditText
    private lateinit var emailInput: TextInputEditText
    private lateinit var passwordInput: TextInputEditText
    private lateinit var confirmPasswordInput: TextInputEditText
    private lateinit var phoneInput: TextInputEditText
    private lateinit var fullnameInputLayout: TextInputLayout
    private lateinit var emailInputLayout: TextInputLayout
    private lateinit var passwordInputLayout: TextInputLayout
    private lateinit var confirmPasswordInputLayout: TextInputLayout
    private lateinit var phoneInputLayout: TextInputLayout
    private lateinit var btnSignupSubmit: MaterialButton
    private lateinit var loginLink: TextView
    private lateinit var headerSection: LinearLayout
    private lateinit var formSection: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)

        initViews()
        setupClickListeners()
        startAnimations()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btn_back)
        fullnameInput = findViewById(R.id.fullname_input)
        emailInput = findViewById(R.id.email_input)
        passwordInput = findViewById(R.id.password_input)
        confirmPasswordInput = findViewById(R.id.confirm_password_input)
        phoneInput = findViewById(R.id.phone_input)
        fullnameInputLayout = findViewById(R.id.fullname_input_layout)
        emailInputLayout = findViewById(R.id.email_input_layout)
        passwordInputLayout = findViewById(R.id.password_input_layout)
        confirmPasswordInputLayout = findViewById(R.id.confirm_password_input_layout)
        phoneInputLayout = findViewById(R.id.phone_input_layout)
        btnSignupSubmit = findViewById(R.id.btn_signup_submit)
        loginLink = findViewById(R.id.login_link)
        headerSection = findViewById(R.id.header_section)
        formSection = findViewById(R.id.form_section)
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }

        btnSignupSubmit.setOnClickListener {
            handleSignup()
        }

        loginLink.setOnClickListener {
            navigateToLogin()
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

    private fun handleSignup() {
        val fullName = fullnameInput.text.toString().trim()
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()
        val confirmPassword = confirmPasswordInput.text.toString().trim()
        val phone = phoneInput.text.toString().trim()

        // Reset error states
        fullnameInputLayout.error = null
        emailInputLayout.error = null
        passwordInputLayout.error = null
        confirmPasswordInputLayout.error = null
        phoneInputLayout.error = null

        // Validate inputs
        var isValid = true

        if (TextUtils.isEmpty(fullName)) {
            fullnameInputLayout.error = "Full name is required"
            isValid = false
        } else if (fullName.length < 2) {
            fullnameInputLayout.error = "Full name must be at least 2 characters"
            isValid = false
        }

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

        if (TextUtils.isEmpty(confirmPassword)) {
            confirmPasswordInputLayout.error = "Please confirm your password"
            isValid = false
        } else if (password != confirmPassword) {
            confirmPasswordInputLayout.error = "Passwords do not match"
            isValid = false
        }

        // Phone validation (optional)
        if (!TextUtils.isEmpty(phone) && !android.util.Patterns.PHONE.matcher(phone).matches()) {
            phoneInputLayout.error = "Please enter a valid phone number"
            isValid = false
        }

        if (isValid) {
            // Save profile data to ProfileManager in background
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    ProfileManager.saveProfileName(this@SignUp, fullName)
                    ProfileManager.saveProfileEmail(this@SignUp, email)
                    if (!TextUtils.isEmpty(phone)) {
                        ProfileManager.saveProfilePhone(this@SignUp, phone)
                    }
                    
                    // Initialize default goals
                    ProfileManager.saveStepsGoal(this@SignUp, 10000)
                    
                    // Update wellness stats
                    ProfileManager.updateWellnessStats(this@SignUp)
                    
                    // Navigate back to Login and prefill the email on main thread
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@SignUp, "Account created successfully! Please log in.", Toast.LENGTH_SHORT).show()
                        navigateToLoginWithEmail(email)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@SignUp, "Error creating account. Please try again.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, Login::class.java)
        startActivity(intent)
        finish()
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }

    private fun navigateToLoginWithEmail(email: String) {
        val intent = Intent(this, Login::class.java)
        intent.putExtra("prefill_email", email)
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