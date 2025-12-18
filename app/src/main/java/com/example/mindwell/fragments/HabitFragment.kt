package com.example.mindwell.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mindwell.R
import com.example.mindwell.adapters.HabitsAdapter
import com.example.mindwell.adapters.IconPickerAdapter
import com.example.mindwell.database.MindWellDatabase
import com.example.mindwell.database.entities.Habit
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*


class HabitFragment : Fragment() {
    
    private lateinit var habitsRecyclerView: RecyclerView
    private lateinit var addHabitButton: MaterialButton
    private lateinit var habitsCard: MaterialCardView
    private lateinit var emptyStateText: TextView
    
    private var habitsList = mutableListOf<Habit>()
    private lateinit var habitsAdapter: HabitsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habit, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        loadHabits()
        setupRecyclerView()
        setupListeners()
        addAnimations()
    }
    
    override fun onResume() {
        super.onResume()
        loadHabits()
    }

    private fun initViews(view: View) {
        habitsRecyclerView = view.findViewById(R.id.habits_recycler_view)
        addHabitButton = view.findViewById(R.id.add_habit_button)
        habitsCard = view.findViewById(R.id.habits_card)
        emptyStateText = view.findViewById(R.id.empty_state_text)
    }

    private fun loadHabits() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val habitDao = MindWellDatabase.getInstance(requireContext()).habitDao()
                val habits = habitDao.getAllHabits()
                
                habitsList.clear()
                habitsList.addAll(habits)
                
                // Load habits from database only
                
                updateUI()
                // Auto live update - refresh data every 5 seconds
                scheduleAutoUpdate()

            } catch (e: Exception) {
                e.printStackTrace()
                // Fallback to empty list
                habitsList.clear()
                
                updateUI()
                // Auto live update - refresh data every 5 seconds
                scheduleAutoUpdate()
            }
        }
    }

    private fun saveHabits() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val habitDao = MindWellDatabase.getInstance(requireContext()).habitDao()
                
                for (habit in habitsList) {
                    habitDao.insertHabit(habit)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Fallback to local update
                // Data will be saved to database on next successful operation
            }
        }
    }

    private fun updateUI() {
        if (habitsList.isEmpty()) {
            emptyStateText.visibility = View.VISIBLE
            habitsRecyclerView.visibility = View.GONE
        } else {
            emptyStateText.visibility = View.GONE
            habitsRecyclerView.visibility = View.VISIBLE
            if (::habitsAdapter.isInitialized) {
                habitsAdapter.notifyDataSetChanged()
            }
        }
    }

    private fun setupRecyclerView() {
        habitsAdapter = HabitsAdapter(habitsList) { habit, action ->
            when (action) {
                "toggle" -> toggleHabit(habit)
                "edit" -> editHabit(habit)
                "delete" -> deleteHabit(habit)
            }
        }
        habitsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        habitsRecyclerView.adapter = habitsAdapter
    }

    private fun setupListeners() {
        addHabitButton.setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        
        val nameInput = dialogView.findViewById<TextInputEditText>(R.id.habit_name_input)
        val descriptionInput = dialogView.findViewById<TextInputEditText>(R.id.habit_description_input)
        val nameInputLayout = dialogView.findViewById<TextInputLayout>(R.id.habit_name_layout)
        val selectedIcon = dialogView.findViewById<ImageView>(R.id.selected_icon)
        val selectIconButton = dialogView.findViewById<MaterialButton>(R.id.select_icon_button)
        
        var selectedIconRes = R.drawable.ic_habit
        
        selectIconButton.setOnClickListener {
            showIconPickerDialog { iconRes ->
                selectedIconRes = iconRes
                selectedIcon.setImageResource(iconRes)
            }
        }
        
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setTitle("Add New Habit")
            .setPositiveButton("Add") { _, _ ->
                val name = nameInput.text.toString().trim()
                val description = descriptionInput.text.toString().trim()
                
                if (name.isNotEmpty()) {
                    val habit = Habit(
                        id = UUID.randomUUID().toString(),
                        name = name,
                        description = description,
                        icon = "📋", // Default icon
                        color = "#4CAF50", // Default color
                        isCompleted = false,
                        completionDate = "",
                        streak = 0,
                        totalCompletions = 0,
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis(),
                        isActive = true
                    )
                    habitsList.add(habit)
                    saveHabits()
                    updateUI()
                    Toast.makeText(requireContext(), "Habit added successfully! ✨", Toast.LENGTH_SHORT).show()
                } else {
                    nameInputLayout.error = "Habit name is required"
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        
        dialog.show()
    }

    private fun showIconPickerDialog(onIconSelected: (Int) -> Unit) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_icon_picker, null)
        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.icon_recycler_view)
        
        val availableIcons = listOf(
            IconPickerAdapter.IconItem("Habit", R.drawable.ic_habit),
            IconPickerAdapter.IconItem("Exercise", R.drawable.ic_dumbbell),
            IconPickerAdapter.IconItem("Water", R.drawable.ic_water),
            IconPickerAdapter.IconItem("Meditation", R.drawable.ic_meditation),
            IconPickerAdapter.IconItem("Sleep", R.drawable.ic_sleep),
            IconPickerAdapter.IconItem("Reading", R.drawable.ic_reading),
            IconPickerAdapter.IconItem("Nutrition", R.drawable.ic_nutrition),
            IconPickerAdapter.IconItem("Fitness", R.drawable.ic_fitness),
            IconPickerAdapter.IconItem("Calendar", R.drawable.ic_calendar_simple),
            IconPickerAdapter.IconItem("Document", R.drawable.ic_document_simple)
        )
        
        val adapter = IconPickerAdapter(availableIcons) { iconItem ->
            onIconSelected(iconItem.drawableRes)
        }
        
        recyclerView.layoutManager = androidx.recyclerview.widget.GridLayoutManager(requireContext(), 4)
        recyclerView.adapter = adapter
        
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setTitle("Select Icon")
            .setNegativeButton("Cancel", null)
            .create()
        
        dialog.show()
    }

    private fun editHabit(habit: Habit) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        
        val nameInput = dialogView.findViewById<TextInputEditText>(R.id.habit_name_input)
        val descriptionInput = dialogView.findViewById<TextInputEditText>(R.id.habit_description_input)
        val nameInputLayout = dialogView.findViewById<TextInputLayout>(R.id.habit_name_layout)
        val selectedIcon = dialogView.findViewById<ImageView>(R.id.selected_icon)
        val selectIconButton = dialogView.findViewById<MaterialButton>(R.id.select_icon_button)
        
        nameInput.setText(habit.name)
        descriptionInput.setText(habit.description)
        selectedIcon.setImageResource(R.drawable.ic_habit) // Default icon
        
        var selectedIconRes = R.drawable.ic_habit
        
        selectIconButton.setOnClickListener {
            showIconPickerDialog { iconRes ->
                selectedIconRes = iconRes
                selectedIcon.setImageResource(iconRes)
            }
        }
        
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setTitle("Edit Habit")
            .setPositiveButton("Save") { _, _ ->
                val name = nameInput.text.toString().trim()
                val description = descriptionInput.text.toString().trim()
                
                if (name.isNotEmpty()) {
                    val index = habitsList.indexOfFirst { it.id == habit.id }
                    if (index != -1) {
                        val updatedHabit = habit.copy(
                            name = name,
                            description = description,
                            updatedAt = System.currentTimeMillis()
                        )
                        habitsList[index] = updatedHabit
                        
                        // Save to database
                        CoroutineScope(Dispatchers.Main).launch {
                            try {
                                val habitDao = MindWellDatabase.getInstance(requireContext()).habitDao()
                                habitDao.insertHabit(updatedHabit)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                        
                        updateUI()
                        Toast.makeText(requireContext(), "Habit updated successfully! ✨", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    nameInputLayout.error = "Habit name is required"
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        
        dialog.show()
    }

    private fun deleteHabit(habit: Habit) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '${habit.name}'? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                habitsList.removeAll { it.id == habit.id }
                
                // Delete from database
                CoroutineScope(Dispatchers.Main).launch {
                    try {
                        val habitDao = MindWellDatabase.getInstance(requireContext()).habitDao()
                        habitDao.deleteHabitById(habit.id)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                
                updateUI()
                Toast.makeText(requireContext(), "Habit deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun toggleHabit(habit: Habit) {
        val index = habitsList.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            val updatedHabit = habit.copy(
                isCompleted = !habit.isCompleted,
                updatedAt = System.currentTimeMillis()
            )
            habitsList[index] = updatedHabit
            
            // Save to database
            CoroutineScope(Dispatchers.Main).launch {
                try {
                    val habitDao = MindWellDatabase.getInstance(requireContext()).habitDao()
                    habitDao.insertHabit(updatedHabit)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            
            updateUI()
            
            val message = if (updatedHabit.isCompleted) {
                "Great job! Keep it up! 🎉"
            } else {
                "Habit unchecked. You can do it! 💪"
            }
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }
    }


    private fun addAnimations() {
        habitsCard.alpha = 0f
        habitsCard.translationY = 50f
        
        habitsCard.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(600)
            .setStartDelay(200)
            .start()
            
        addHabitButton.alpha = 0f
        addHabitButton.animate()
            .alpha(1f)
            .setDuration(500)
            .setStartDelay(400)
            .start()
    }
    
    /**
     * Schedule auto live update every 5 seconds
     * CONNECTIONS: Automatically refreshes habit data for real-time updates
     */
    private fun scheduleAutoUpdate() {
        CoroutineScope(Dispatchers.Main).launch {
            while (isAdded && isVisible) {
                kotlinx.coroutines.delay(5000) // 5 seconds
                if (isAdded && isVisible) {
                    refreshHabits()
                }
            }
        }
    }
    
    /**
     * Refresh habits data from database
     * CONNECTIONS: Updates habit list with latest database data
     */
    private fun refreshHabits() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val habitDao = MindWellDatabase.getInstance(requireContext()).habitDao()
                val habits = withContext(Dispatchers.IO) {
                    habitDao.getAllHabits()
                }
                
                habitsList.clear()
                habitsList.addAll(habits)
                
                updateUI()
            } catch (e: Exception) {
                e.printStackTrace()
                // Silent fail for auto update
            }
        }
    }
}
