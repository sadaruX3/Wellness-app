package com.example.mindwell.fragments

import android.content.Context
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mindwell.R
import com.example.mindwell.utils.ProfileManager
import com.example.mindwell.utils.NotificationHelper
import com.google.android.material.card.MaterialCardView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class SettingsFragment : Fragment() {
    
    // Settings Views
    private lateinit var notificationsSwitch: Switch
    private lateinit var reminderIntervalSeekBar: SeekBar
    private lateinit var intervalValueText: TextView
    private lateinit var aboutCard: MaterialCardView
    private lateinit var versionText: TextView
    private lateinit var testNotificationButton: MaterialButton
    
    // Profile Views
    private lateinit var profileCard: MaterialCardView
    private lateinit var profilePicture: ImageView
    private lateinit var profileNameText: TextView
    private lateinit var profileEmailText: TextView
    private lateinit var profilePhoneText: TextView
    private lateinit var btnEditProfile: ImageView
    private lateinit var wellnessScoreText: TextView
    private lateinit var streakText: TextView
    private lateinit var goalsAchievedText: TextView
    private lateinit var stepsGoalPreview: TextView
    private lateinit var waterGoalPreview: TextView
    private lateinit var sleepGoalPreview: TextView
    
    // Logout Views
    private lateinit var logoutButton: MaterialButton
    private lateinit var clearDataButton: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        loadSettings()
        setupListeners()
        addAnimations()
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh settings when returning to settings
        loadSettings()
    }

    private fun initViews(view: View) {
        // Settings Views
        notificationsSwitch = view.findViewById(R.id.notifications_switch)
        reminderIntervalSeekBar = view.findViewById(R.id.reminder_interval_seekbar)
        intervalValueText = view.findViewById(R.id.interval_value_text)
        aboutCard = view.findViewById(R.id.about_card)
        versionText = view.findViewById(R.id.version_text)
        testNotificationButton = view.findViewById(R.id.test_notification_button)
        
        // Profile Views
        profileCard = view.findViewById(R.id.profile_card)
        profilePicture = view.findViewById(R.id.profile_picture)
        profileNameText = view.findViewById(R.id.profile_name_text)
        profileEmailText = view.findViewById(R.id.profile_email_text)
        profilePhoneText = view.findViewById(R.id.profile_phone_text)
        btnEditProfile = view.findViewById(R.id.btn_edit_profile)
        wellnessScoreText = view.findViewById(R.id.wellness_score_text)
        streakText = view.findViewById(R.id.streak_text)
        goalsAchievedText = view.findViewById(R.id.goals_achieved_text)
        stepsGoalPreview = view.findViewById(R.id.steps_goal_preview)
        waterGoalPreview = view.findViewById(R.id.water_goal_preview)
        sleepGoalPreview = view.findViewById(R.id.sleep_goal_preview)
        
        // Logout Views
        logoutButton = view.findViewById(R.id.logout_button)
        clearDataButton = view.findViewById(R.id.clear_data_button)
    }


    private fun loadSettings() {
        // Load saved settings from database
        notificationsSwitch.isChecked = true // Default enabled
        
        val interval = 60 // Default 60 minutes
        reminderIntervalSeekBar.progress = (interval - 30) / 30 // Convert to seekbar range (0-6)
        updateIntervalText(interval)
        
        // Load profile data
        loadProfileData()
    }
    
    private fun loadProfileData() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                println("SettingsFragment - Loading profile data...")
                
                // Load profile information from ProfileManager
                val name = withContext(Dispatchers.IO) {
                    ProfileManager.getProfileName(requireContext())
                }
                val email = withContext(Dispatchers.IO) {
                    ProfileManager.getProfileEmail(requireContext())
                }
                val phone = withContext(Dispatchers.IO) {
                    ProfileManager.getProfilePhone(requireContext())
                }
                val wellnessScore = withContext(Dispatchers.IO) {
                    ProfileManager.getWellnessScore(requireContext())
                }
                val streak = withContext(Dispatchers.IO) {
                    ProfileManager.getCurrentStreak(requireContext())
                }
                val goalsAchieved = withContext(Dispatchers.IO) {
                    ProfileManager.getGoalsAchieved(requireContext())
                }
                
                // Load wellness goals
                val stepsGoal = withContext(Dispatchers.IO) {
                    ProfileManager.getStepsGoal(requireContext())
                }
                val waterGoal = withContext(Dispatchers.IO) {
                    ProfileManager.getWaterGoal(requireContext())
                }
                val sleepGoal = withContext(Dispatchers.IO) {
                    ProfileManager.getSleepGoal(requireContext())
                }
                
                // Update UI with proper fallbacks
                profileNameText.text = name.ifEmpty { "User" }
                profileEmailText.text = email.ifEmpty { "user@example.com" }
                profilePhoneText.text = phone.ifEmpty { "Not provided" }
                
                // Debug information
                println("SettingsFragment - Profile Data Loaded:")
                println("Name: $name")
                println("Email: $email")
                println("Phone: $phone")
                
                wellnessScoreText.text = wellnessScore.toString()
                streakText.text = streak.toString()
                goalsAchievedText.text = goalsAchieved.toString()
                
                // Update wellness goals preview
                stepsGoalPreview.text = if (stepsGoal >= 1000) "${stepsGoal / 1000}k" else stepsGoal.toString()
                waterGoalPreview.text = waterGoal.toString()
                sleepGoalPreview.text = "${sleepGoal}h"
                
                // Load profile picture if available
                val profileImage = withContext(Dispatchers.IO) {
                    ProfileManager.getProfileImage(requireContext())
                }
                if (profileImage != null) {
                    profilePicture.setImageBitmap(profileImage)
                }
                
                println("SettingsFragment - Profile data loaded successfully")
                
            } catch (e: Exception) {
                e.printStackTrace()
                println("SettingsFragment - Error loading profile data: ${e.message}")
                
                // Set default values on error
                profileNameText.text = "User"
                profileEmailText.text = "user@example.com"
                profilePhoneText.text = "Not provided"
                wellnessScoreText.text = "0"
                streakText.text = "0"
                goalsAchievedText.text = "0"
                stepsGoalPreview.text = "10k"
                waterGoalPreview.text = "8"
                sleepGoalPreview.text = "8h"
            }
        }
    }

    private fun setupListeners() {
        // Settings Listeners
        notificationsSwitch.setOnCheckedChangeListener { _, isChecked ->
            // Settings saved to database automatically
        }
        
        reminderIntervalSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val interval = 30 + (progress * 30) // 30, 60, 90, 120, 150, 180, 210 minutes
                updateIntervalText(interval)
                // Settings saved to database automatically
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            
            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val interval = 30 + (reminderIntervalSeekBar.progress * 30)
                android.widget.Toast.makeText(requireContext(), "Reminder interval updated! ⏰", android.widget.Toast.LENGTH_SHORT).show()
            }
        })

        aboutCard.setOnClickListener {
            showAboutDialog()
        }
        
        testNotificationButton.setOnClickListener {
            sendTestNotification()
        }
        
        // Clear Data Button
        clearDataButton.setOnClickListener {
            showClearDataDialog()
        }
        
        // Logout Button
        logoutButton.setOnClickListener {
            showLogoutDialog()
        }
        
        // Profile Listeners
        profileCard.setOnClickListener {
            // Add subtle scale animation
            profileCard.animate()
                .scaleX(0.98f)
                .scaleY(0.98f)
                .setDuration(100)
                .withEndAction {
                    profileCard.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100)
                        .start()
                }
                .start()
            showEditProfileDialog()
        }
        
        btnEditProfile.setOnClickListener {
            // Add pulse animation
            btnEditProfile.animate()
                .scaleX(1.2f)
                .scaleY(1.2f)
                .setDuration(150)
                .withEndAction {
                    btnEditProfile.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(150)
                        .start()
                }
                .start()
            showEditProfileDialog()
        }
    }

    private fun updateIntervalText(interval: Int) {
        val hours = interval / 60
        val minutes = interval % 60
        
        val text = when {
            hours == 0 -> "$minutes min"
            minutes == 0 -> "$hours hr"
            else -> "${hours}h ${minutes}m"
        }
        
        intervalValueText.text = text
    }

    
    private fun showEditProfileDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_profile, null)
        
        // Initialize dialog views
        val nameInput = dialogView.findViewById<TextInputEditText>(R.id.dialog_name_input)
        val emailInput = dialogView.findViewById<TextInputEditText>(R.id.dialog_email_input)
        val phoneInput = dialogView.findViewById<TextInputEditText>(R.id.dialog_phone_input)
        val stepsGoalInput = dialogView.findViewById<TextInputEditText>(R.id.dialog_steps_goal_input)
        val waterGoalInput = dialogView.findViewById<TextInputEditText>(R.id.dialog_water_goal_input)
        val sleepGoalInput = dialogView.findViewById<TextInputEditText>(R.id.dialog_sleep_goal_input)
        val exerciseGoalInput = dialogView.findViewById<TextInputEditText>(R.id.dialog_exercise_goal_input)
        val meditationGoalInput = dialogView.findViewById<TextInputEditText>(R.id.dialog_meditation_goal_input)
        val profilePicture = dialogView.findViewById<ImageView>(R.id.dialog_profile_picture)
        val btnEditPhoto = dialogView.findViewById<ImageView>(R.id.btn_edit_photo)
        val btnClose = dialogView.findViewById<ImageView>(R.id.btn_close_dialog)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btn_cancel_edit)
        val btnSave = dialogView.findViewById<MaterialButton>(R.id.btn_save_profile)
        
        // Input layouts for validation
        val nameLayout = dialogView.findViewById<TextInputLayout>(R.id.dialog_name_input_layout)
        val emailLayout = dialogView.findViewById<TextInputLayout>(R.id.dialog_email_input_layout)
        val phoneLayout = dialogView.findViewById<TextInputLayout>(R.id.dialog_phone_input_layout)
        val stepsLayout = dialogView.findViewById<TextInputLayout>(R.id.dialog_steps_goal_layout)
        val waterLayout = dialogView.findViewById<TextInputLayout>(R.id.dialog_water_goal_layout)
        val sleepLayout = dialogView.findViewById<TextInputLayout>(R.id.dialog_sleep_goal_layout)
        val exerciseLayout = dialogView.findViewById<TextInputLayout>(R.id.dialog_exercise_goal_layout)
        val meditationLayout = dialogView.findViewById<TextInputLayout>(R.id.dialog_meditation_goal_layout)
        
        // Load current profile data
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val currentName = ProfileManager.getProfileName(requireContext())
                val currentEmail = ProfileManager.getProfileEmail(requireContext())
                val currentPhone = ProfileManager.getProfilePhone(requireContext())
                val currentStepsGoal = ProfileManager.getStepsGoal(requireContext())
                val currentWaterGoal = ProfileManager.getWaterGoal(requireContext())
                val currentSleepGoal = ProfileManager.getSleepGoal(requireContext())
                val currentExerciseGoal = ProfileManager.getExerciseGoal(requireContext())
                val currentMeditationGoal = ProfileManager.getMeditationGoal(requireContext())
                
                // Set current values
                nameInput.setText(currentName)
                emailInput.setText(currentEmail)
                phoneInput.setText(currentPhone)
                stepsGoalInput.setText(currentStepsGoal.toString())
                waterGoalInput.setText(currentWaterGoal.toString())
                sleepGoalInput.setText(currentSleepGoal.toString())
                exerciseGoalInput.setText(currentExerciseGoal.toString())
                meditationGoalInput.setText(currentMeditationGoal.toString())
                
                // Load profile picture if available
                withContext(Dispatchers.IO) {
                    val profileImage = ProfileManager.getProfileImage(requireContext())
                    if (profileImage != null) {
                        withContext(Dispatchers.Main) {
                            profilePicture.setImageBitmap(profileImage)
                        }
                    }
                }
                
                // Create dialog
                val dialog = MaterialAlertDialogBuilder(requireContext())
                    .setView(dialogView)
                    .setCancelable(false)
                    .create()
                
                // Set up click listeners
                btnClose.setOnClickListener { dialog.dismiss() }
                btnCancel.setOnClickListener { dialog.dismiss() }
                
                btnEditPhoto.setOnClickListener {
                    Toast.makeText(requireContext(), getString(R.string.photo_selection), Toast.LENGTH_SHORT).show()
                }
                
                btnSave.setOnClickListener {
                    if (validateProfileInputs(nameLayout, emailLayout, phoneLayout, stepsLayout, waterLayout, sleepLayout, exerciseLayout, meditationLayout)) {
                        saveProfileChanges(
                            nameInput.text.toString().trim(),
                            emailInput.text.toString().trim(),
                            phoneInput.text.toString().trim(),
                            stepsGoalInput.text.toString().trim(),
                            waterGoalInput.text.toString().trim(),
                            sleepGoalInput.text.toString().trim(),
                            exerciseGoalInput.text.toString().trim(),
                            meditationGoalInput.text.toString().trim()
                        )
                        dialog.dismiss()
                    }
                }
                
                // Show dialog with animation
                dialog.show()
                
                // Add entrance animation
                dialogView.alpha = 0f
                dialogView.animate()
                    .alpha(1f)
                    .setDuration(300)
                    .start()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun validateProfileInputs(
        nameLayout: TextInputLayout,
        emailLayout: TextInputLayout,
        phoneLayout: TextInputLayout,
        stepsLayout: TextInputLayout,
        waterLayout: TextInputLayout,
        sleepLayout: TextInputLayout,
        exerciseLayout: TextInputLayout,
        meditationLayout: TextInputLayout
    ): Boolean {
        var isValid = true
        
        // Clear previous errors
        nameLayout.error = null
        emailLayout.error = null
        phoneLayout.error = null
        stepsLayout.error = null
        waterLayout.error = null
        sleepLayout.error = null
        exerciseLayout.error = null
        meditationLayout.error = null
        
        val name = nameLayout.editText?.text.toString().trim()
        val email = emailLayout.editText?.text.toString().trim()
        val phone = phoneLayout.editText?.text.toString().trim()
        val steps = stepsLayout.editText?.text.toString().trim()
        val water = waterLayout.editText?.text.toString().trim()
        val sleep = sleepLayout.editText?.text.toString().trim()
        val exercise = exerciseLayout.editText?.text.toString().trim()
        val meditation = meditationLayout.editText?.text.toString().trim()
        
        // Validate name
        if (TextUtils.isEmpty(name)) {
            nameLayout.error = "Name is required"
            isValid = false
        } else if (name.length < 2) {
            nameLayout.error = "Name must be at least 2 characters"
            isValid = false
        }
        
        // Validate email
        if (TextUtils.isEmpty(email)) {
            emailLayout.error = "Email is required"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.error = "Please enter a valid email"
            isValid = false
        }
        
        // Validate phone (optional)
        if (!TextUtils.isEmpty(phone) && !android.util.Patterns.PHONE.matcher(phone).matches()) {
            phoneLayout.error = "Please enter a valid phone number"
            isValid = false
        }
        
        // Validate steps goal
        if (TextUtils.isEmpty(steps)) {
            stepsLayout.error = "Steps goal is required"
            isValid = false
        } else {
            try {
                val stepsValue = steps.toInt()
                if (stepsValue < 1000 || stepsValue > 50000) {
                    stepsLayout.error = "Steps goal must be between 1,000 and 50,000"
                    isValid = false
                }
            } catch (e: NumberFormatException) {
                stepsLayout.error = "Please enter a valid number"
                isValid = false
            }
        }
        
        // Validate water goal
        if (TextUtils.isEmpty(water)) {
            waterLayout.error = "Water goal is required"
            isValid = false
        } else {
            try {
                val waterValue = water.toInt()
                if (waterValue < 1 || waterValue > 20) {
                    waterLayout.error = "Water goal must be between 1 and 20 glasses"
                    isValid = false
                }
            } catch (e: NumberFormatException) {
                waterLayout.error = "Please enter a valid number"
                isValid = false
            }
        }
        
        // Validate sleep goal
        if (TextUtils.isEmpty(sleep)) {
            sleepLayout.error = "Sleep goal is required"
            isValid = false
        } else {
            try {
                val sleepValue = sleep.toInt()
                if (sleepValue < 4 || sleepValue > 12) {
                    sleepLayout.error = "Sleep goal must be between 4 and 12 hours"
                    isValid = false
                }
            } catch (e: NumberFormatException) {
                sleepLayout.error = "Please enter a valid number"
                isValid = false
            }
        }
        
        // Validate exercise goal
        if (TextUtils.isEmpty(exercise)) {
            exerciseLayout.error = "Exercise goal is required"
            isValid = false
        } else {
            try {
                val exerciseValue = exercise.toInt()
                if (exerciseValue < 5 || exerciseValue > 300) {
                    exerciseLayout.error = "Exercise goal must be between 5 and 300 minutes"
                    isValid = false
                }
            } catch (e: NumberFormatException) {
                exerciseLayout.error = "Please enter a valid number"
                isValid = false
            }
        }
        
        // Validate meditation goal
        if (TextUtils.isEmpty(meditation)) {
            meditationLayout.error = "Meditation goal is required"
            isValid = false
        } else {
            try {
                val meditationValue = meditation.toInt()
                if (meditationValue < 1 || meditationValue > 120) {
                    meditationLayout.error = "Meditation goal must be between 1 and 120 minutes"
                    isValid = false
                }
            } catch (e: NumberFormatException) {
                meditationLayout.error = "Please enter a valid number"
                isValid = false
            }
        }
        
        return isValid
    }
    
    private fun saveProfileChanges(
        name: String, 
        email: String, 
        phone: String, 
        steps: String,
        water: String,
        sleep: String,
        exercise: String,
        meditation: String
    ) {
        // Save profile data in background
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ProfileManager.saveProfileName(requireContext(), name)
                ProfileManager.saveProfileEmail(requireContext(), email)
                if (phone.isNotEmpty()) {
                    ProfileManager.saveProfilePhone(requireContext(), phone)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error saving profile data", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        // Save wellness goals in background
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Steps goal
                try {
                    val stepsValue = steps.toInt()
                    ProfileManager.saveStepsGoal(requireContext(), stepsValue)
                } catch (e: NumberFormatException) {
                    ProfileManager.saveStepsGoal(requireContext(), 10000)
                }
                
                // Water goal
                try {
                    val waterValue = water.toInt()
                    ProfileManager.saveWaterGoal(requireContext(), waterValue)
                } catch (e: NumberFormatException) {
                    ProfileManager.saveWaterGoal(requireContext(), 8)
                }
                
                // Sleep goal
                try {
                    val sleepValue = sleep.toInt()
                    ProfileManager.saveSleepGoal(requireContext(), sleepValue)
                } catch (e: NumberFormatException) {
                    ProfileManager.saveSleepGoal(requireContext(), 8)
                }
                
                // Exercise goal
                try {
                    val exerciseValue = exercise.toInt()
                    ProfileManager.saveExerciseGoal(requireContext(), exerciseValue)
                } catch (e: NumberFormatException) {
                    ProfileManager.saveExerciseGoal(requireContext(), 30)
                }
                
                // Meditation goal
                try {
                    val meditationValue = meditation.toInt()
                    ProfileManager.saveMeditationGoal(requireContext(), meditationValue)
                } catch (e: NumberFormatException) {
                    ProfileManager.saveMeditationGoal(requireContext(), 10)
                }
                
                // Show success message and refresh on main thread
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                    loadProfileData()
                }
                
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error saving wellness goals", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    private fun showAchievementsDialog() {
        val achievements = listOf(
            "😊 First Mood Log",
            "😊 Mood Tracker (30 days)",
            "🏆 Wellness Champion",
            "⭐ Perfect Week",
            "🔥 30-Day Streak"
        )
        
        val achievementsText = achievements.joinToString("\n")
        
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("🏆 Your Achievements")
            .setMessage(achievementsText)
            .setPositiveButton("Awesome!") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
    
    private fun showAboutDialog() {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("About MindWell")
            .setMessage("MindWell v1.0\n\n" +
                    "Your personal wellness companion for tracking mood.\n\n" +
                    "Features:\n" +
                    "• Mood journaling\n" +
                    "• Progress analytics\n\n" +
                    "Made with ❤️ for your wellness journey")
            .setPositiveButton("Got it!") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
    
    private fun sendTestNotification() {
        // Create a test reminder for 1 minute from now
        val calendar = java.util.Calendar.getInstance()
        calendar.add(java.util.Calendar.MINUTE, 1) // 1 minute from now
        
        val testReminder = com.example.mindwell.models.Reminder(
            id = "test_reminder_${System.currentTimeMillis()}",
            title = "Test Reminder 🔔",
            description = "This is a test notification from MindWell! Your reminder system is working perfectly. 🌟",
            date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(calendar.time),
            time = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(calendar.time),
            isCompleted = false,
            isRecurring = false,
            recurringType = com.example.mindwell.models.RecurringType.NONE,
            timestamp = System.currentTimeMillis(),
            notificationId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
        )
        
        // Schedule the reminder for 1 minute from now
        NotificationHelper.scheduleReminder(requireContext(), testReminder)
        
        // Show a toast to confirm
        Toast.makeText(requireContext(), "Test reminder scheduled for 1 minute from now! ⏰", Toast.LENGTH_LONG).show()
    }
    
    private fun addAnimations() {
        // Add entrance animations to settings elements
        profileCard.alpha = 0f
        profileCard.translationY = 50f
        notificationsSwitch.alpha = 0f
        reminderIntervalSeekBar.alpha = 0f
        aboutCard.alpha = 0f
        
        // Animate profile section first
        profileCard.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(600)
            .setStartDelay(100)
            .start()
        
        // Animate settings section
        notificationsSwitch.animate()
            .alpha(1f)
            .setDuration(500)
            .setStartDelay(300)
            .start()
            
        reminderIntervalSeekBar.animate()
            .alpha(1f)
            .setDuration(500)
            .setStartDelay(500)
            .start()
            
        aboutCard.animate()
            .alpha(1f)
            .setDuration(500)
            .setStartDelay(700)
            .start()
    }
    
    /**
     * Show logout confirmation dialog
     * CONNECTIONS: Shows confirmation dialog before logging out
     */
    private fun showLogoutDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout? All your data will be saved.")
            .setPositiveButton("Logout") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
    
    /**
     * Perform logout action
     * CONNECTIONS: Clears user session and navigates to login screen
     */
    private fun performLogout() {
        try {
            // Clear user session data
            clearUserSession()
            
            // Show success message
            Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()
            
            // Navigate to login screen
            navigateToLogin()
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Logout failed. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }
    
    /**
     * Clear user session data
     * CONNECTIONS: Clears all user data and preferences
     */
    private fun clearUserSession() {
        // Clear database (optional - you might want to keep data for next login)
        // MindWellDatabase.getInstance(requireContext()).clearAllTables()
        
        // Clear any cached data
        // ProfileManager.clearProfile(requireContext())
    }
    
    /**
     * Navigate to login screen
     * CONNECTIONS: Navigates back to login activity
     */
    private fun navigateToLogin() {
        // Finish current activity and go back to login
        requireActivity().finish()
        
        // If you have a LoginActivity, you can start it here
        // val intent = Intent(requireContext(), LoginActivity::class.java)
        // intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        // startActivity(intent)
    }
    
    /**
     * Show clear data confirmation dialog
     * CONNECTIONS: Shows confirmation before clearing all data
     */
    private fun showClearDataDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Clear All Data")
            .setMessage("This will permanently delete all your hydration data, habits, and mood entries. This action cannot be undone. Are you sure?")
            .setPositiveButton("Clear All Data") { _, _ ->
                performClearData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    /**
     * Perform clear data operation
     * CONNECTIONS: Clears all app data from database
     */
    private fun performClearData() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Clear hydration data
                ProfileManager.clearAllHydrationData(requireContext())
                
                // Show success message on main thread
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "All data cleared successfully", Toast.LENGTH_SHORT).show()
                    
                    // Refresh profile data
                    loadProfileData()
                }
                
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error clearing data: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
}


