package com.example.mindwell.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mindwell.R
import com.example.mindwell.models.Reminder

class RemindersAdapter(
    private val reminders: List<Reminder>,
    private val onReminderClick: (Reminder) -> Unit = {},
    private val onReminderLongClick: (Reminder) -> Unit = {},
    private val onReminderToggle: (Reminder) -> Unit = {},
    private val onReminderDelete: (Reminder) -> Unit = {}
) : RecyclerView.Adapter<RemindersAdapter.ReminderViewHolder>() {

    class ReminderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val reminderCheckbox: CheckBox = itemView.findViewById(R.id.reminder_checkbox)
        val reminderTitle: TextView = itemView.findViewById(R.id.reminder_title)
        val reminderTime: TextView = itemView.findViewById(R.id.reminder_time)
        val reminderDescription: TextView = itemView.findViewById(R.id.reminder_description)
        val recurringIcon: ImageView = itemView.findViewById(R.id.recurring_icon)
        val deleteButton: ImageView = itemView.findViewById(R.id.delete_reminder_button)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reminder, parent, false)
        return ReminderViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        val reminder = reminders[position]
        
        holder.reminderTitle.text = reminder.title
        holder.reminderTime.text = formatTime(reminder.time)
        holder.reminderCheckbox.isChecked = reminder.isCompleted
        holder.recurringIcon.visibility = if (reminder.isRecurring) View.VISIBLE else View.GONE
        
        // Hide description if empty
        if (reminder.description.isEmpty()) {
            holder.reminderDescription.visibility = View.GONE
        } else {
            holder.reminderDescription.visibility = View.VISIBLE
            holder.reminderDescription.text = reminder.description
        }
        
        // Apply strikethrough for completed reminders
        if (reminder.isCompleted) {
            holder.reminderTitle.alpha = 0.6f
            holder.reminderTime.alpha = 0.6f
            holder.reminderDescription.alpha = 0.6f
        } else {
            holder.reminderTitle.alpha = 1.0f
            holder.reminderTime.alpha = 1.0f
            holder.reminderDescription.alpha = 0.8f
        }
        
        // Set click listeners
        holder.reminderCheckbox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked != reminder.isCompleted) {
                onReminderToggle(reminder)
            }
        }
        
        holder.itemView.setOnClickListener {
            onReminderClick(reminder)
        }
        
        holder.itemView.setOnLongClickListener {
            onReminderLongClick(reminder)
            true
        }
        
        holder.deleteButton.setOnClickListener {
            onReminderDelete(reminder)
        }
    }

    override fun getItemCount() = reminders.size
    
    private fun formatTime(time: String): String {
        return try {
            val parts = time.split(":")
            val hour = parts[0].toInt()
            val minute = parts[1]
            val amPm = if (hour >= 12) "PM" else "AM"
            val displayHour = if (hour == 0) 12 else if (hour > 12) hour - 12 else hour
            "$displayHour:$minute $amPm"
        } catch (e: Exception) {
            time
        }
    }
}
