package com.example.mindwell.fragments

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.GridLayoutManager
import com.example.mindwell.R
import com.example.mindwell.adapters.MoodEntriesAdapter
import com.example.mindwell.adapters.RemindersAdapter
import com.example.mindwell.adapters.CalendarAdapter
import com.example.mindwell.models.MoodEntry
import com.example.mindwell.models.Reminder
import com.example.mindwell.models.RecurringType
import com.example.mindwell.models.CalendarDay
import com.example.mindwell.utils.MoodDataManager
import com.example.mindwell.utils.ReminderManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.runBlocking
import java.text.SimpleDateFormat
import java.util.*


class CalendarFragment : Fragment() {

    private lateinit var selectedDateText: TextView
    private lateinit var moodEntriesRecyclerView: RecyclerView
    private lateinit var remindersRecyclerView: RecyclerView
    private lateinit var addMoodButton: MaterialButton
    private lateinit var addReminderButton: MaterialButton
    private lateinit var moodStatsCard: MaterialCardView
    private lateinit var monthYearText: TextView
    private lateinit var prevMonthButton: MaterialButton
    private lateinit var nextMonthButton: MaterialButton
    private lateinit var calendarRecyclerView: RecyclerView
    
    private lateinit var moodEntriesAdapter: MoodEntriesAdapter
    private lateinit var remindersAdapter: RemindersAdapter
    private lateinit var calendarAdapter: CalendarAdapter
    private val moodEntries = mutableListOf<MoodEntry>()
    private val reminders = mutableListOf<Reminder>()
    private val calendarDays = mutableListOf<CalendarDay>()
    private var selectedDate = Date()
    private var currentCalendar = Calendar.getInstance()
    
    // Available moods with emojis - Enhanced with more emoji faces
    private val availableMoods = listOf(
        "😊" to "Happy",
        "😌" to "Calm", 
        "😴" to "Tired",
        "😢" to "Sad",
        "😡" to "Angry",
        "😰" to "Anxious",
        "🤔" to "Thoughtful",
        "😍" to "Excited",
        "😔" to "Disappointed",
        "😎" to "Confident",
        "🤗" to "Grateful",
        "😤" to "Frustrated",
        "😄" to "Very Happy",
        "😃" to "Joyful",
        "😁" to "Grinning",
        "😆" to "Laughing",
        "😂" to "Tears of Joy",
        "🤣" to "Rolling Laughing",
        "😊" to "Smiling",
        "😇" to "Innocent",
        "🙂" to "Slightly Smiling",
        "😉" to "Winking",
        "😌" to "Relieved",
        "😍" to "Heart Eyes",
        "🥰" to "Smiling with Hearts",
        "😘" to "Blowing Kiss",
        "😗" to "Kissing",
        "😙" to "Kissing with Smiling Eyes",
        "😚" to "Kissing with Closed Eyes",
        "😋" to "Face Savoring Food",
        "😛" to "Face with Tongue",
        "😜" to "Winking with Tongue",
        "🤪" to "Zany Face",
        "😝" to "Squinting with Tongue",
        "🤑" to "Money-Mouth Face",
        "🤗" to "Hugging Face",
        "🤭" to "Face with Hand Over Mouth",
        "🤫" to "Shushing Face",
        "🤔" to "Thinking Face",
        "🤐" to "Zipper-Mouth Face",
        "🤨" to "Face with Raised Eyebrow",
        "😐" to "Neutral Face",
        "😑" to "Expressionless Face",
        "😶" to "Face Without Mouth",
        "😏" to "Smirking Face",
        "😒" to "Unamused Face",
        "🙄" to "Face with Rolling Eyes",
        "😬" to "Grimacing Face",
        "🤥" to "Lying Face",
        "😌" to "Relieved Face",
        "😔" to "Pensive Face",
        "😪" to "Sleepy Face",
        "🤤" to "Drooling Face",
        "😴" to "Sleeping Face",
        "😷" to "Face with Medical Mask",
        "🤒" to "Face with Thermometer",
        "🤕" to "Face with Head-Bandage",
        "🤢" to "Nauseated Face",
        "🤮" to "Face Vomiting",
        "🤧" to "Sneezing Face",
        "🥵" to "Hot Face",
        "🥶" to "Cold Face",
        "🥴" to "Woozy Face",
        "😵" to "Knocked-Out Face",
        "🤯" to "Exploding Head",
        "🤠" to "Cowboy Hat Face",
        "🥳" to "Partying Face",
        "😎" to "Smiling Face with Sunglasses",
        "🤓" to "Nerd Face",
        "🧐" to "Face with Monocle",
        "😕" to "Confused Face",
        "😟" to "Worried Face",
        "🙁" to "Slightly Frowning Face",
        "☹️" to "Frowning Face",
        "😮" to "Face with Open Mouth",
        "😯" to "Hushed Face",
        "😲" to "Astonished Face",
        "😳" to "Flushed Face",
        "🥺" to "Pleading Face",
        "😦" to "Frowning Face with Open Mouth",
        "😧" to "Anguished Face",
        "😨" to "Fearful Face",
        "😰" to "Anxious Face with Sweat",
        "😥" to "Sad but Relieved Face",
        "😢" to "Crying Face",
        "😭" to "Loudly Crying Face",
        "😱" to "Face Screaming in Fear",
        "😖" to "Confounded Face",
        "😣" to "Persevering Face",
        "😞" to "Disappointed Face",
        "😓" to "Downcast Face with Sweat",
        "😩" to "Weary Face",
        "😫" to "Tired Face",
        "🥱" to "Yawning Face",
        "😤" to "Face with Steam from Nose",
        "😡" to "Pouting Face",
        "😠" to "Angry Face",
        "🤬" to "Face with Symbols on Mouth",
        "😈" to "Smiling Face with Horns",
        "👿" to "Angry Face with Horns",
        "💀" to "Skull",
        "☠️" to "Skull and Crossbones",
        "💩" to "Pile of Poo",
        "🤡" to "Clown Face",
        "👹" to "Ogre",
        "👺" to "Goblin",
        "👻" to "Ghost",
        "👽" to "Alien",
        "👾" to "Alien Monster",
        "🤖" to "Robot Face",
        "😺" to "Grinning Cat Face",
        "😸" to "Grinning Cat Face with Smiling Eyes",
        "😹" to "Cat Face with Tears of Joy",
        "😻" to "Smiling Cat Face with Heart-Eyes",
        "😼" to "Cat Face with Wry Smile",
        "😽" to "Kissing Cat Face",
        "🙀" to "Weary Cat Face",
        "😿" to "Crying Cat Face",
        "😾" to "Pouting Cat Face"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_calendar, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupRecyclerView()
        setupClickListeners()
        setupCalendar()
        // Load real data from database
        loadMoodEntries()
        updateUI()
    }

    private fun initViews(view: View) {
        selectedDateText = view.findViewById(R.id.selected_date_text)
        moodEntriesRecyclerView = view.findViewById(R.id.mood_entries_recycler_view)
        remindersRecyclerView = view.findViewById(R.id.reminders_recycler_view)
        addMoodButton = view.findViewById(R.id.add_mood_button)
        addReminderButton = view.findViewById(R.id.add_reminder_button)
        moodStatsCard = view.findViewById(R.id.mood_stats_card)
        monthYearText = view.findViewById(R.id.month_year_text)
        prevMonthButton = view.findViewById(R.id.prev_month_button)
        nextMonthButton = view.findViewById(R.id.next_month_button)
        calendarRecyclerView = view.findViewById(R.id.calendar_recycler_view)
    }

    private fun setupRecyclerView() {
        moodEntriesAdapter = MoodEntriesAdapter(
            moodEntries,
            onMoodEntryClick = { moodEntry -> showMoodEntryDetails(moodEntry) },
            onMoodEntryLongClick = { moodEntry -> showDeleteMoodDialog(moodEntry) }
        )
        moodEntriesRecyclerView.layoutManager = LinearLayoutManager(context)
        moodEntriesRecyclerView.adapter = moodEntriesAdapter
        
        remindersAdapter = RemindersAdapter(
            reminders,
            onReminderClick = { reminder -> showReminderDetails(reminder) },
            onReminderLongClick = { reminder -> showDeleteReminderDialog(reminder) },
            onReminderToggle = { reminder -> toggleReminderCompletion(reminder) },
            onReminderDelete = { reminder -> showDeleteReminderDialog(reminder) }
        )
        remindersRecyclerView.layoutManager = LinearLayoutManager(context)
        remindersRecyclerView.adapter = remindersAdapter
        
        // Setup calendar adapter
        calendarAdapter = CalendarAdapter(
            calendarDays,
            onDayClick = { day -> onCalendarDayClick(day) }
        )
        calendarRecyclerView.layoutManager = GridLayoutManager(context, 7)
        calendarRecyclerView.adapter = calendarAdapter
    }

    private fun setupClickListeners() {
        addMoodButton.setOnClickListener {
            showMoodSelector()
        }
        
        addReminderButton.setOnClickListener {
            showAddReminderDialog()
        }
        
        prevMonthButton.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, -1)
            updateCalendar()
        }
        
        nextMonthButton.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, 1)
            updateCalendar()
        }
    }

    private fun setupCalendar() {
        updateCalendar()
    }

    private fun updateCalendar() {
        try {
            calendarDays.clear()
            
            val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
            monthYearText.text = monthFormat.format(currentCalendar.time)
            
            val calendar = currentCalendar.clone() as Calendar
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            
            // Get first day of month and adjust to start from Sunday
            val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            val startOffset = if (firstDayOfWeek == Calendar.SUNDAY) 0 else firstDayOfWeek - Calendar.SUNDAY
            
            // Add empty cells for days before the first day of the month
            for (i in 0 until startOffset) {
                calendarDays.add(CalendarDay(0, Date(), isEmpty = true))
            }
            
            // Add days of the month
            val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
            for (day in 1..daysInMonth) {
                val dayCalendar = calendar.clone() as Calendar
                dayCalendar.set(Calendar.DAY_OF_MONTH, day)
                val dayDate = dayCalendar.time
                
                val isSelected = isSameDay(dayDate, selectedDate)
                val isToday = isSameDay(dayDate, Date())
                
                // Check for mood entries and reminders
                val hasMoodEntry = try {
                    runBlocking {
                    MoodDataManager.getMoodEntriesForDate(requireContext(), dayDate).isNotEmpty()
                    }
                } catch (e: Exception) {
                    false
                }
                
                val hasReminder = try {
                    val dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(dayDate)
                    ReminderManager.getRemindersForDate(requireContext(), dateString).isNotEmpty()
                } catch (e: Exception) {
                    false
                }
                
                calendarDays.add(CalendarDay(
                    dayNumber = day,
                    date = dayDate,
                    isSelected = isSelected,
                    isToday = isToday,
                    hasMoodEntry = hasMoodEntry,
                    hasReminder = hasReminder
                ))
            }
            
            calendarAdapter.notifyDataSetChanged()
            
            // Set the selected date after updating the calendar
            calendarAdapter.setSelectedDate(selectedDate)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error updating calendar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun onCalendarDayClick(day: CalendarDay) {
        selectedDate = day.date
        calendarAdapter.setSelectedDate(day.date)
        updateUI()
    }

    private fun isSameDay(date1: Date, date2: Date): Boolean {
        val cal1 = Calendar.getInstance()
        val cal2 = Calendar.getInstance()
        cal1.time = date1
        cal2.time = date2
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun loadMoodEntries() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                moodEntries.clear()
                moodEntries.addAll(MoodDataManager.getMoodEntriesForDate(requireContext(), selectedDate))
                moodEntriesAdapter.notifyDataSetChanged()
                // Auto live update - refresh mood data every 3 seconds
                scheduleMoodAutoUpdate()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun loadReminders() {
        reminders.clear()
        val dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedDate)
        reminders.addAll(ReminderManager.getRemindersForDate(requireContext(), dateString))
        remindersAdapter.notifyDataSetChanged()
    }
    

    private fun updateUI() {
        val dateFormat = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())
        selectedDateText.text = dateFormat.format(selectedDate)
        loadMoodEntries()
        loadReminders()
    }

    private fun showMoodSelector() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_mood_selector, null)
        val emojiGrid = dialogView.findViewById<GridLayout>(R.id.emoji_grid)
        val noteInput = dialogView.findViewById<TextInputEditText>(R.id.mood_note_input)
        val saveButton = dialogView.findViewById<MaterialButton>(R.id.save_mood_button)
        val cancelButton = dialogView.findViewById<MaterialButton>(R.id.cancel_button)
        
        var selectedMood: Pair<String, String>? = null
        val emojiButtons = mutableListOf<MaterialButton>()
        
        // Set grid to 6 columns for better layout
        emojiGrid.columnCount = 6
        
        // Create emoji buttons with enhanced styling
        availableMoods.forEach { (emoji, moodName) ->
            val emojiButton = MaterialButton(requireContext()).apply {
                text = emoji
                textSize = 28f
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(4, 4, 4, 4)
                }
                // Enhanced button styling
                setTextColor(resources.getColor(R.color.text_primary, null))
                elevation = 2f
                // Add stroke effect using background drawable
                background = resources.getDrawable(R.drawable.emoji_button_background, null)
                
                setOnClickListener {
                    selectedMood = emoji to moodName
                    // Reset all buttons
                    emojiButtons.forEach { button ->
                        button.background = resources.getDrawable(R.drawable.emoji_button_background, null)
                        button.setTextColor(resources.getColor(R.color.text_primary, null))
                        button.elevation = 2f
                    }
                    // Highlight selected button
                    background = resources.getDrawable(R.drawable.emoji_button_selected_background, null)
                    setTextColor(resources.getColor(R.color.background_white, null))
                    elevation = 8f
                }
            }
            emojiButtons.add(emojiButton)
            emojiGrid.addView(emojiButton)
        }
        
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
        
        saveButton.setOnClickListener {
            selectedMood?.let { (emoji, moodName) ->
                val note = noteInput.text?.toString() ?: ""
                val moodEntry = MoodEntry(
                    id = UUID.randomUUID().toString(),
                    moodValue = when (moodName) {
                        // Very Happy (5)
                        "Very Happy", "Joyful", "Grinning", "Laughing", "Tears of Joy", 
                        "Rolling Laughing", "Smiling", "Heart Eyes", "Smiling with Hearts",
                        "Blowing Kiss", "Kissing", "Kissing with Smiling Eyes", "Kissing with Closed Eyes",
                        "Face Savoring Food", "Face with Tongue", "Winking with Tongue", "Zany Face",
                        "Squinting with Tongue", "Money-Mouth Face", "Hugging Face", "Excited",
                        "Partying Face", "Smiling Face with Sunglasses", "Nerd Face", "Face with Monocle" -> 5
                        
                        // Happy (4)
                        "Happy", "Calm", "Relieved", "Innocent", "Slightly Smiling", "Winking",
                        "Relieved Face", "Confident", "Grateful", "Smirking Face", "Face with Open Mouth",
                        "Hushed Face", "Astonished Face", "Flushed Face", "Pleading Face",
                        "Grinning Cat Face", "Grinning Cat Face with Smiling Eyes", "Cat Face with Tears of Joy",
                        "Smiling Cat Face with Heart-Eyes", "Cat Face with Wry Smile", "Kissing Cat Face" -> 4
                        
                        // Neutral (3)
                        "Neutral Face", "Expressionless Face", "Face Without Mouth", "Thinking Face",
                        "Zipper-Mouth Face", "Face with Raised Eyebrow", "Thoughtful", "Pensive Face",
                        "Sleepy Face", "Drooling Face", "Sleeping Face", "Tired", "Weary Cat Face" -> 3
                        
                        // Sad (2)
                        "Sad", "Disappointed", "Confused Face", "Worried Face", "Slightly Frowning Face",
                        "Frowning Face", "Frowning Face with Open Mouth", "Anguished Face", "Fearful Face",
                        "Anxious Face with Sweat", "Sad but Relieved Face", "Crying Face", "Confounded Face",
                        "Persevering Face", "Disappointed Face", "Downcast Face with Sweat", "Weary Face",
                        "Tired Face", "Yawning Face", "Crying Cat Face", "Pouting Cat Face" -> 2
                        
                        // Very Sad (1)
                        "Very Sad", "Angry", "Anxious", "Unamused Face", "Face with Rolling Eyes",
                        "Grimacing Face", "Lying Face", "Face with Medical Mask", "Face with Thermometer",
                        "Face with Head-Bandage", "Nauseated Face", "Face Vomiting", "Sneezing Face",
                        "Hot Face", "Cold Face", "Woozy Face", "Knocked-Out Face", "Exploding Head",
                        "Face Screaming in Fear", "Face with Steam from Nose", "Pouting Face", "Angry Face",
                        "Face with Symbols on Mouth", "Smiling Face with Horns", "Angry Face with Horns",
                        "Skull", "Skull and Crossbones", "Pile of Poo", "Clown Face", "Ogre", "Goblin",
                        "Ghost", "Alien", "Alien Monster", "Robot Face" -> 1
                        
                        else -> 3
                    },
                    notes = note,
                    date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedDate),
                    emoji = emoji,
                    moodName = moodName
                )
                
                CoroutineScope(Dispatchers.Main).launch {
                MoodDataManager.saveMoodEntry(requireContext(), moodEntry)
                updateUI()
                updateCalendar() // Refresh calendar to show new mood indicators
                dialog.dismiss()
                }
            } ?: run {
                // Show error if no mood selected
                Toast.makeText(requireContext(), "Please select a mood", Toast.LENGTH_SHORT).show()
            }
        }
        
        cancelButton.setOnClickListener {
            dialog.dismiss()
        }
        
        dialog.show()
    }

    private fun showMoodEntryDetails(moodEntry: MoodEntry) {
        // Get mood display text based on mood value
        val moodDisplayText = when (moodEntry.moodValue) {
            5 -> "Very Happy 😄"
            4 -> "Happy 😊"
            3 -> "Neutral 😐"
            2 -> "Sad 😔"
            1 -> "Very Sad 😢"
            else -> "Unknown"
        }
        
        // Get mood name from available moods if not set
        val moodName = if (moodEntry.moodName.isNotEmpty()) {
            moodEntry.moodName
        } else {
            // Find mood name from available moods based on emoji
            availableMoods.find { it.second == moodEntry.emoji }?.first ?: moodDisplayText
        }
        
        // Get emoji from available moods if not set
        val emoji = if (moodEntry.emoji.isNotEmpty()) {
            moodEntry.emoji
        } else {
            // Find emoji from available moods based on mood name
            availableMoods.find { it.first == moodEntry.moodName }?.second ?: ""
        }
        
        // Create mood display with emoji
        val moodDisplay = if (moodName.isNotEmpty() && emoji.isNotEmpty()) {
            "$moodName $emoji"
        } else if (moodName.isNotEmpty()) {
            moodName
        } else if (emoji.isNotEmpty()) {
            emoji
        } else {
            moodDisplayText
        }
        
        val message = "Mood: $moodDisplay\n" +
                "Date: ${moodEntry.date}\n" +
                if (moodEntry.note.isNotEmpty()) "Note: ${moodEntry.note}" else "No note"
        
        AlertDialog.Builder(requireContext())
            .setTitle("Mood Entry Details")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showDeleteMoodDialog(moodEntry: MoodEntry) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Mood Entry")
            .setMessage("Are you sure you want to delete this mood entry?")
            .setPositiveButton("Delete") { _, _ ->
                CoroutineScope(Dispatchers.Main).launch {
                MoodDataManager.deleteMoodEntry(requireContext(), moodEntry.id)
                updateUI()
                updateCalendar()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    
    private fun showAddReminderDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_reminder, null)
        val titleInput = dialogView.findViewById<TextInputEditText>(R.id.reminder_title_input)
        val descriptionInput = dialogView.findViewById<TextInputEditText>(R.id.reminder_description_input)
        val timePickerButton = dialogView.findViewById<MaterialButton>(R.id.time_picker_button)
        val recurringSpinner = dialogView.findViewById<Spinner>(R.id.recurring_spinner)
        val saveButton = dialogView.findViewById<MaterialButton>(R.id.save_reminder_button)
        val cancelButton = dialogView.findViewById<MaterialButton>(R.id.cancel_reminder_button)
        
        // Setup recurring options
        val recurringOptions = arrayOf("No repeat", "Daily", "Weekly", "Monthly")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, recurringOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        recurringSpinner.adapter = adapter
        
        var selectedTime = "09:00"
        timePickerButton.text = "09:00 AM"
        
        timePickerButton.setOnClickListener {
            val timePickerDialog = TimePickerDialog(
                requireContext(),
                { _, hourOfDay, minute ->
                    selectedTime = String.format("%02d:%02d", hourOfDay, minute)
                    val displayTime = String.format("%d:%02d %s", 
                        if (hourOfDay == 0) 12 else if (hourOfDay > 12) hourOfDay - 12 else hourOfDay,
                        minute,
                        if (hourOfDay >= 12) "PM" else "AM"
                    )
                    timePickerButton.text = displayTime
                },
                9, 0, false
            )
            timePickerDialog.show()
        }
        
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
        
        saveButton.setOnClickListener {
            val title = titleInput.text?.toString()?.trim()
            if (title.isNullOrEmpty()) {
                Toast.makeText(requireContext(), "Please enter a reminder title", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val description = descriptionInput.text?.toString()?.trim() ?: ""
            val recurringType = when (recurringSpinner.selectedItemPosition) {
                0 -> RecurringType.NONE
                1 -> RecurringType.DAILY
                2 -> RecurringType.WEEKLY
                3 -> RecurringType.MONTHLY
                else -> RecurringType.NONE
            }
            
            val reminder = Reminder(
                id = UUID.randomUUID().toString(),
                title = title,
                description = description,
                date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedDate),
                time = selectedTime,
                isRecurring = recurringType != RecurringType.NONE,
                recurringType = recurringType
            )
            
            ReminderManager.saveReminder(requireContext(), reminder)
            updateUI()
            updateCalendar()
            dialog.dismiss()
        }
        
        cancelButton.setOnClickListener {
            dialog.dismiss()
        }
        
        dialog.show()
    }
    
    private fun showReminderDetails(reminder: Reminder) {
        val message = "Title: ${reminder.title}\n" +
                "Time: ${reminder.time}\n" +
                "Date: ${reminder.date}\n" +
                if (reminder.description.isNotEmpty()) "Description: ${reminder.description}" else "No description" +
                if (reminder.isRecurring) "\nRepeats: ${reminder.recurringType.name.lowercase()}" else ""
        
        AlertDialog.Builder(requireContext())
            .setTitle("Reminder Details")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
    
    private fun showDeleteReminderDialog(reminder: Reminder) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Reminder")
            .setMessage("Are you sure you want to delete this reminder?")
            .setPositiveButton("Delete") { _, _ ->
                ReminderManager.deleteReminder(requireContext(), reminder.id)
                updateUI()
                updateCalendar()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun toggleReminderCompletion(reminder: Reminder) {
        ReminderManager.toggleReminderCompletion(requireContext(), reminder.id)
        updateUI()
        updateCalendar()
    }
    
    /**
     * Schedule auto live update for mood data every 3 seconds
     * CONNECTIONS: Automatically refreshes mood entries for real-time updates
     */
    private fun scheduleMoodAutoUpdate() {
        CoroutineScope(Dispatchers.Main).launch {
            while (isAdded && isVisible) {
                kotlinx.coroutines.delay(3000) // 3 seconds
                if (isAdded && isVisible) {
                    refreshMoodEntries()
                }
            }
        }
    }
    
    /**
     * Refresh mood entries data from database
     * CONNECTIONS: Updates mood entries with latest database data
     */
    private fun refreshMoodEntries() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                moodEntries.clear()
                moodEntries.addAll(MoodDataManager.getMoodEntriesForDate(requireContext(), selectedDate))
                moodEntriesAdapter.notifyDataSetChanged()
            } catch (e: Exception) {
                e.printStackTrace()
                // Silent fail for auto update
            }
        }
    }
}


