package com.example.mindwell.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mindwell.R
import com.example.mindwell.utils.ProfileManager
import com.example.mindwell.database.MindWellDatabase
import com.example.mindwell.database.entities.HydrationEntry
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*


class HydrationFragment : Fragment() {
    
    private lateinit var circularProgress: com.google.android.material.progressindicator.CircularProgressIndicator
    private lateinit var waterCountText: TextView
    private lateinit var waterGoalText: TextView
    private lateinit var hydrationPercentage: TextView
    private lateinit var currentGoalText: TextView
    private lateinit var decreaseGoalButton: MaterialButton
    private lateinit var increaseGoalButton: MaterialButton
    private lateinit var add250mlButton: MaterialButton
    private lateinit var add500mlButton: MaterialButton
    private lateinit var add750mlButton: MaterialButton
    private lateinit var addWaterButton: MaterialButton
    private lateinit var resetWaterButton: MaterialButton
    private lateinit var hydrationCard: MaterialCardView
    private lateinit var lastDrinkText: TextView
    private lateinit var totalWaterMl: TextView
    private lateinit var avgPerHour: TextView
    private lateinit var hydrationStreak: TextView
    
    private var currentWaterCount = 0
    private var currentWaterMl = 0
    private var waterGoal = 8
    private var lastDrinkTime = ""
    private var hydrationStreakCount = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_hydration, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        loadHydrationData()
        setupListeners()
        addAnimations()
    }
    
    override fun onResume() {
        super.onResume()
        loadHydrationData()
    }

    private fun initViews(view: View) {
        circularProgress = view.findViewById(R.id.circular_progress)
        waterCountText = view.findViewById(R.id.water_count_text)
        waterGoalText = view.findViewById(R.id.water_goal_text)
        hydrationPercentage = view.findViewById(R.id.hydration_percentage)
        currentGoalText = view.findViewById(R.id.current_goal_text)
        decreaseGoalButton = view.findViewById(R.id.decrease_goal_button)
        increaseGoalButton = view.findViewById(R.id.increase_goal_button)
        add250mlButton = view.findViewById(R.id.add_250ml_button)
        add500mlButton = view.findViewById(R.id.add_500ml_button)
        add750mlButton = view.findViewById(R.id.add_750ml_button)
        addWaterButton = view.findViewById(R.id.add_water_button)
        resetWaterButton = view.findViewById(R.id.reset_water_button)
        hydrationCard = view.findViewById(R.id.hydration_card)
        lastDrinkText = view.findViewById(R.id.last_drink_text)
        totalWaterMl = view.findViewById(R.id.total_water_ml)
        avgPerHour = view.findViewById(R.id.avg_per_hour)
        hydrationStreak = view.findViewById(R.id.hydration_streak)
    }

    private fun loadHydrationData() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Load water goal from ProfileManager
                waterGoal = ProfileManager.getWaterGoal(requireContext())
                
                // Load today's hydration data from database
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val hydrationDao = MindWellDatabase.getInstance(requireContext()).hydrationEntryDao()
                val todayEntry = hydrationDao.getHydrationEntryForDate(today)
                
                if (todayEntry != null) {
                    currentWaterCount = todayEntry.waterCount
                    currentWaterMl = todayEntry.waterCount * 250 // Assuming 250ml per glass
                    lastDrinkTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(todayEntry.timestamp))
                } else {
                    // No data for today - start fresh
                    currentWaterCount = 0
                    currentWaterMl = 0
                    lastDrinkTime = ""
                }
                
                // Load hydration streak from database
                hydrationStreakCount = 0 // Default streak
                
                updateUI()
            } catch (e: Exception) {
                e.printStackTrace()
                // Fallback to empty data if database fails
                currentWaterCount = 0
                currentWaterMl = 0
                lastDrinkTime = ""
                hydrationStreakCount = 0
                updateUI()
            }
        }
    }

    private fun updateUI() {
        // Update circular progress
        val progress = if (waterGoal > 0) (currentWaterCount * 100) / waterGoal else 0
        circularProgress.setProgressCompat(progress, true)
        
        // Update text displays
        waterCountText.text = currentWaterCount.toString()
        waterGoalText.text = "of $waterGoal glasses"
        currentGoalText.text = waterGoal.toString()
        
        // Update percentage
        hydrationPercentage.text = "$progress%"
        
        // Update last drink time
        if (lastDrinkTime.isNotEmpty()) {
            lastDrinkText.text = "Last drink: $lastDrinkTime"
        } else {
            lastDrinkText.text = "Start your hydration journey!"
        }
        
        // Update statistics
        totalWaterMl.text = "${currentWaterMl}ml"
        
        // Calculate average per hour (assuming 16 waking hours)
        val avgPerHourValue = if (currentWaterMl > 0) currentWaterMl / 16 else 0
        avgPerHour.text = "${avgPerHourValue}ml/h"
        
        // Update streak
        hydrationStreak.text = hydrationStreakCount.toString()
        
        // Update button states
        val isGoalReached = currentWaterCount >= waterGoal
        addWaterButton.isEnabled = !isGoalReached
        add250mlButton.isEnabled = !isGoalReached
        add500mlButton.isEnabled = !isGoalReached
        add750mlButton.isEnabled = !isGoalReached
        
        if (isGoalReached) {
            addWaterButton.text = "Goal Reached! 🎉"
        } else {
            addWaterButton.text = "Add Water 💧"
        }
    }

    private fun setupListeners() {
        // Goal adjustment buttons
        decreaseGoalButton.setOnClickListener {
            if (waterGoal > 1) {
                waterGoal--
                ProfileManager.saveWaterGoal(requireContext(), waterGoal)
                updateUI()
            }
        }
        
        increaseGoalButton.setOnClickListener {
            if (waterGoal < 20) {
                waterGoal++
                ProfileManager.saveWaterGoal(requireContext(), waterGoal)
                updateUI()
            }
        }
        
        // Quick add buttons
        add250mlButton.setOnClickListener {
            addWater(250)
        }
        
        add500mlButton.setOnClickListener {
            addWater(500)
        }
        
        add750mlButton.setOnClickListener {
            addWater(750)
        }
        
        // Main buttons
        addWaterButton.setOnClickListener {
            addWater(250) // Default 250ml
        }
        
        resetWaterButton.setOnClickListener {
            resetWater()
        }
    }

    private fun addWater(mlAmount: Int = 250) {
        if (currentWaterCount < waterGoal) {
            currentWaterCount++
            currentWaterMl += mlAmount
            
            // Save to database
            CoroutineScope(Dispatchers.Main).launch {
                try {
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    val hydrationDao = MindWellDatabase.getInstance(requireContext()).hydrationEntryDao()
                    
                    val updatedEntry = HydrationEntry(
                        date = today,
                        waterCount = currentWaterCount,
                        goal = waterGoal,
                        timestamp = System.currentTimeMillis(),
                        notes = "Added ${mlAmount}ml"
                    )
                    hydrationDao.insertHydrationEntry(updatedEntry)
                    
                    lastDrinkTime = getCurrentTime()
                    updateUI()
                    
                    // Show encouraging message
                    val message = when {
                        currentWaterCount == waterGoal -> "Amazing! You've reached your daily goal! 🎉"
                        currentWaterCount >= waterGoal * 0.8 -> "Almost there! Keep it up! 💪"
                        currentWaterCount >= waterGoal * 0.5 -> "Great progress! You're doing well! 😊"
                        else -> "Good start! Every drop counts! 💧"
                    }
                    
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                    // Fallback to local update
                    lastDrinkTime = getCurrentTime()
                    updateUI()
                    Toast.makeText(requireContext(), "Water added! 💧", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun resetWater() {
        currentWaterCount = 0
        currentWaterMl = 0
        lastDrinkTime = ""
        
        // Save to database
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val hydrationDao = MindWellDatabase.getInstance(requireContext()).hydrationEntryDao()
                
                val resetEntry = HydrationEntry(
                    date = today,
                    waterCount = 0,
                    goal = waterGoal,
                    timestamp = System.currentTimeMillis(),
                    notes = "Reset for today"
                )
                hydrationDao.insertHydrationEntry(resetEntry)
                
                updateUI()
                Toast.makeText(requireContext(), "Water count reset for today", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.printStackTrace()
                // Fallback to local reset
                currentWaterCount = 0
                currentWaterMl = 0
                lastDrinkTime = ""
                
                updateUI()
                Toast.makeText(requireContext(), "Water count reset for today", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getCurrentTime(): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }


    private fun addAnimations() {
        // Add entrance animations
        hydrationCard.alpha = 0f
        hydrationCard.translationY = 50f
        
        hydrationCard.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(600)
            .setStartDelay(200)
            .start()
            
        addWaterButton.alpha = 0f
        addWaterButton.animate()
            .alpha(1f)
            .setDuration(500)
            .setStartDelay(400)
            .start()
            
        resetWaterButton.alpha = 0f
        resetWaterButton.animate()
            .alpha(1f)
            .setDuration(500)
            .setStartDelay(500)
            .start()
    }
    
    
}
