package com.example.mindwell.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.example.mindwell.R
import com.example.mindwell.utils.MoodDataManager
import com.example.mindwell.utils.SimpleChartHelper
import com.example.mindwell.utils.AnalysisHelper
import com.example.mindwell.utils.MonthlyHabitsChartHelper
import com.example.mindwell.utils.WellnessChartHelper
import com.example.mindwell.utils.ProfileManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.*


class HomeFragment : Fragment() {

    /* Welcome Section - Connected to fragment_home.xml */
    private lateinit var welcomeText: TextView    // "Welcome back!" text
    private lateinit var userNameText: TextView   // User's name from ProfileManager
    private lateinit var dateText: TextView       // Current date display
    
    /* Progress Cards - Connected to fragment_home.xml */
    private lateinit var calendarProgressCard: MaterialCardView  // Calendar progress card
    private lateinit var hydrationProgressCard: MaterialCardView // Hydration progress card
    private lateinit var habitProgressCard: MaterialCardView     // Habit progress card
    
    /* Progress Text Views - Connected to fragment_home.xml */
    private lateinit var calendarProgressText: TextView  // Calendar progress description
    private lateinit var calendarPercentage: TextView    // Calendar progress percentage
    private lateinit var hydrationProgressText: TextView // Hydration progress description
    private lateinit var hydrationPercentage: TextView   // Hydration progress percentage
    private lateinit var habitProgressText: TextView     // Habit progress description
    private lateinit var habitPercentage: TextView       // Habit progress percentage
    
    /* Mood Chart Views - Connected to mood_trend_chart.xml include */
    private lateinit var moodTrendChart: View      // Dynamic mood chart container
    private lateinit var weeklyAverageText: TextView // Weekly mood average
    private lateinit var entriesCountText: TextView  // Weekly entries count
    
    /* Analysis Chart Views - Connected to analysis_chart.xml include */
    private lateinit var overallWellnessScore: TextView   // Overall wellness score
    
    /* Chart Toggle Views removed - replaced with four boxes */
    
    

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupClickListeners()
        addAnimations()
        updateUI()
    }

    private fun initViews(view: View) {
        welcomeText = view.findViewById(R.id.welcome_text)
        userNameText = view.findViewById(R.id.user_name_text)
        dateText = view.findViewById(R.id.date_text)
        
        // Progress Cards
        calendarProgressCard = view.findViewById(R.id.calendar_progress_card)
        hydrationProgressCard = view.findViewById(R.id.hydration_progress_card)
        habitProgressCard = view.findViewById(R.id.habit_progress_card)
        
        // Progress Text Views
        calendarProgressText = view.findViewById(R.id.calendar_progress_text)
        calendarPercentage = view.findViewById(R.id.calendar_percentage)
        hydrationProgressText = view.findViewById(R.id.hydration_progress_text)
        hydrationPercentage = view.findViewById(R.id.hydration_percentage)
        habitProgressText = view.findViewById(R.id.habit_progress_text)
        habitPercentage = view.findViewById(R.id.habit_percentage)
        
        // Mood Chart Views
        moodTrendChart = view.findViewById(R.id.mood_trend_chart)
        weeklyAverageText = view.findViewById(R.id.weekly_average_text)
        entriesCountText = view.findViewById(R.id.entries_count_text)
        
        // Analysis Chart Views
        overallWellnessScore = view.findViewById(R.id.overall_wellness_score)
        
        // Chart Views removed - replaced with four boxes
    }


    private fun setupClickListeners() {
        // Habits card click listener
        habitProgressCard.setOnClickListener {
            showMonthlyHabitsChart()
        }
        
        // Chart toggle buttons removed - replaced with four boxes
        
        // Progress cards can be clicked to navigate to respective sections
        calendarProgressCard.setOnClickListener {
            // TODO: Navigate to Calendar
        }
        
        hydrationProgressCard.setOnClickListener {
            // TODO: Navigate to Hydration
        }
        
        habitProgressCard.setOnClickListener {
            // TODO: Navigate to Habits
        }
    }

    private fun updateUI() {
        // Update welcome text and user name
        welcomeText.text = "Welcome back!"
        
        // Load user name from database
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val userName = ProfileManager.getProfileName(requireContext())
                userNameText.text = userName
            } catch (e: Exception) {
                e.printStackTrace()
                userNameText.text = "User"
            }
        }
        
        val dateFormat = SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault())
        dateText.text = dateFormat.format(Date())
        
        // Update progress displays
        updateCalendarProgress()
        updateHydrationProgress()
        updateHabitProgress()
        updateMoodTrendChart()
        updateAnalysisChart()
    }
    
    
    private fun updateCalendarProgress() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val todayMoods = MoodDataManager.getMoodEntriesForDate(requireContext(), Date())
                val moodCount = todayMoods.size
                val goal = 3 // Daily mood goal
                
                // Use sample data if no real data
                val displayCount = if (moodCount > 0) moodCount else 1
                
                calendarProgressText.text = "Mood entries: $displayCount"
                val percentage = if (goal > 0) (displayCount * 100) / goal else 0
                calendarPercentage.text = "${minOf(percentage, 100)}%"
            } catch (e: Exception) {
                e.printStackTrace()
                // Show sample data on error
                calendarProgressText.text = "Mood entries: 1"
                calendarPercentage.text = "33%"
            }
        }
    }
    
    private fun updateHydrationProgress() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Get hydration data from database
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val hydrationDao = com.example.mindwell.database.MindWellDatabase.getInstance(requireContext()).hydrationEntryDao()
                val todayEntry = hydrationDao.getHydrationEntryForDate(today)
                
                val waterCount = todayEntry?.waterCount ?: 0
                val waterGoal = ProfileManager.getWaterGoal(requireContext())
                
                hydrationProgressText.text = "Water glasses: $waterCount/$waterGoal"
                val percentage = if (waterGoal > 0) (waterCount * 100) / waterGoal else 0
                hydrationPercentage.text = "${minOf(percentage, 100)}%"
            } catch (e: Exception) {
                e.printStackTrace()
                // Fallback to sample data
                hydrationProgressText.text = "Water glasses: 3/8"
                hydrationPercentage.text = "38%"
            }
        }
    }
    
    private fun updateHabitProgress() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Get habit data from database
                val habitDao = com.example.mindwell.database.MindWellDatabase.getInstance(requireContext()).habitDao()
                val allHabits = habitDao.getAllHabits()
                
                val totalHabits = allHabits.size
                val completedHabits = allHabits.count { it.isCompleted }
                
                habitProgressText.text = "Completed: $completedHabits/$totalHabits"
                val percentage = if (totalHabits > 0) (completedHabits * 100) / totalHabits else 0
                habitPercentage.text = "${minOf(percentage, 100)}%"
            } catch (e: Exception) {
                e.printStackTrace()
                // Fallback to sample data
                habitProgressText.text = "Completed: 2/6"
                habitPercentage.text = "33%"
            }
        }
    }
    
    private fun updateMoodTrendChart() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Update chart statistics
                val weeklyAverage = SimpleChartHelper.getWeeklyAverage(requireContext())
                val entriesCount = SimpleChartHelper.getWeeklyEntriesCount(requireContext())
                
                // Use sample data if no real data
                val displayAverage = if (weeklyAverage > 0) weeklyAverage else 3.0
                val displayCount = if (entriesCount > 0) entriesCount else 1
                
                weeklyAverageText.text = "Weekly Average: ${String.format("%.1f", displayAverage)}"
                entriesCountText.text = "$displayCount entries this week"
                
                // Create and display the chart
                val moodData = SimpleChartHelper.getWeeklyMoodData(requireContext())
                val chartView = SimpleChartHelper.createMoodChartView(requireContext(), moodData)
                
                // Replace the existing chart view
                val parent = moodTrendChart.parent as ViewGroup
                val index = parent.indexOfChild(moodTrendChart)
                parent.removeView(moodTrendChart)
                parent.addView(chartView, index)
                moodTrendChart = chartView
            } catch (e: Exception) {
                e.printStackTrace()
                // Show sample data on error
                weeklyAverageText.text = "Weekly Average: 3.0"
                entriesCountText.text = "1 entries this week"
            }
        }
    }
    
    private fun updateAnalysisChart() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Update overall wellness score
                val overallScore = AnalysisHelper.getOverallWellnessScore(requireContext())
                overallWellnessScore.text = overallScore
                
                // Four boxes are now static in the layout - no dynamic chart needed
            } catch (e: Exception) {
                e.printStackTrace()
                // Set sample score if error occurs
                overallWellnessScore.text = "75/100"
            }
        }
    }
    
    // Chart methods removed - replaced with four boxes
    
    private fun showMonthlyHabitsChart() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_monthly_habits_chart, null)
                
                // Initialize views
                val monthPeriodText = dialogView.findViewById<TextView>(R.id.month_period_text)
                val totalHabitsText = dialogView.findViewById<TextView>(R.id.total_habits_text)
                val completionRateText = dialogView.findViewById<TextView>(R.id.completion_rate_text)
                val monthlyChart = dialogView.findViewById<View>(R.id.monthly_habits_chart)
                val habitsBreakdownContainer = dialogView.findViewById<LinearLayout>(R.id.habits_breakdown_container)
                
                // Set current month
                val dateFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                monthPeriodText.text = dateFormat.format(Date())
                
                // Get monthly stats
                val monthlyStats = MonthlyHabitsChartHelper.getMonthlyStats(requireContext())
                totalHabitsText.text = monthlyStats.totalHabits.toString()
                completionRateText.text = "${monthlyStats.completionRate}%"
                
                // Create and set the chart
                val chartView = MonthlyHabitsChartHelper.createMonthlyHabitsChartView(requireContext())
                val parent = monthlyChart.parent as ViewGroup
                val index = parent.indexOfChild(monthlyChart)
                parent.removeView(monthlyChart)
                parent.addView(chartView, index)
                
                // Populate habits breakdown
                val habitsBreakdown = MonthlyHabitsChartHelper.getHabitsBreakdown(requireContext())
                habitsBreakdownContainer.removeAllViews()
                
                for (habit in habitsBreakdown) {
                    val habitItemView = LayoutInflater.from(requireContext()).inflate(R.layout.item_habit_breakdown, null)
                    
                    val habitNameText = habitItemView.findViewById<TextView>(R.id.habit_name_text)
                    val habitCompletionText = habitItemView.findViewById<TextView>(R.id.habit_completion_text)
                    val habitPercentageText = habitItemView.findViewById<TextView>(R.id.habit_percentage_text)
                    val habitStatusIcon = habitItemView.findViewById<TextView>(R.id.habit_status_icon)
                    
                    habitNameText.text = habit.name
                    habitCompletionText.text = "Completion: ${habit.completionRate}%"
                    habitPercentageText.text = "${habit.completionRate}%"
                    habitStatusIcon.text = if (habit.isCompleted) "✅" else "⏳"
                    
                    habitsBreakdownContainer.addView(habitItemView)
                }
                
                // Show dialog
                MaterialAlertDialogBuilder(requireContext())
                    .setView(dialogView)
                    .setPositiveButton("Close", null)
                    .show()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun addAnimations() {
        // Add entrance animations to progress cards
        calendarProgressCard.alpha = 0f
        hydrationProgressCard.alpha = 0f
        habitProgressCard.alpha = 0f
        moodTrendChart.alpha = 0f
            
        calendarProgressCard.animate()
            .alpha(1f)
            .setDuration(500)
            .setStartDelay(100)
            .start()
            
        hydrationProgressCard.animate()
            .alpha(1f)
            .setDuration(500)
            .setStartDelay(200)
            .start()
            
        habitProgressCard.animate()
            .alpha(1f)
            .setDuration(500)
            .setStartDelay(300)
            .start()
            
        moodTrendChart.animate()
            .alpha(1f)
            .setDuration(500)
            .setStartDelay(400)
            .start()
    }
    
    
}