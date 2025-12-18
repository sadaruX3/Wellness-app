package com.example.mindwell.utils

import android.content.Context
import com.example.mindwell.models.Reminder
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object ReminderManager {
    private const val PREFS_NAME = "ReminderDataPrefs"
    private const val REMINDERS_KEY = "reminders"
    
    private val gson = Gson()
    
    fun saveReminder(context: Context, reminder: Reminder) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val reminders = loadReminders(context).toMutableList()
            
            // Remove existing reminder with same ID if it exists
            reminders.removeAll { it.id == reminder.id }
            
            // Add new reminder
            reminders.add(reminder)
            
            // Save to preferences
            val json = gson.toJson(reminders)
            prefs.edit().putString(REMINDERS_KEY, json).apply()
            
            // Schedule notification
            if (reminder.isRecurring) {
                NotificationHelper.scheduleRecurringReminder(context, reminder)
            } else {
                NotificationHelper.scheduleReminder(context, reminder)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun loadReminders(context: Context): List<Reminder> {
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val json = prefs.getString(REMINDERS_KEY, null)
            
            if (json != null) {
                val type = object : TypeToken<List<Reminder>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    fun getRemindersForDate(context: Context, date: String): List<Reminder> {
        val allReminders = loadReminders(context)
        return allReminders.filter { it.date == date }
    }
    
    fun deleteReminder(context: Context, reminderId: String) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val reminders = loadReminders(context).toMutableList()
            
            // Find the reminder to get its notification ID
            val reminderToDelete = reminders.find { it.id == reminderId }
            
            reminders.removeAll { it.id == reminderId }
            
            val json = gson.toJson(reminders)
            prefs.edit().putString(REMINDERS_KEY, json).apply()
            
            // Cancel notification
            if (reminderToDelete != null) {
                NotificationHelper.cancelReminder(context, reminderToDelete.notificationId)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun toggleReminderCompletion(context: Context, reminderId: String) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val reminders = loadReminders(context).toMutableList()
            
            val reminderIndex = reminders.indexOfFirst { it.id == reminderId }
            if (reminderIndex != -1) {
                val reminder = reminders[reminderIndex]
                reminders[reminderIndex] = reminder.copy(isCompleted = !reminder.isCompleted)
                
                val json = gson.toJson(reminders)
                prefs.edit().putString(REMINDERS_KEY, json).apply()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun getUpcomingReminders(context: Context, days: Int = 7): List<Reminder> {
        val allReminders = loadReminders(context)
        val calendar = java.util.Calendar.getInstance()
        val upcomingReminders = mutableListOf<Reminder>()
        
        for (i in 0 until days) {
            val date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(calendar.time)
            upcomingReminders.addAll(allReminders.filter { it.date == date && !it.isCompleted })
            calendar.add(java.util.Calendar.DAY_OF_MONTH, 1)
        }
        
        return upcomingReminders.sortedWith(compareBy<Reminder> { it.date }.thenBy { it.time })
    }
    
    fun rescheduleAllReminders(context: Context) {
        val reminders = loadReminders(context)
        val currentTime = System.currentTimeMillis()
        
        reminders.forEach { reminder ->
            // Only reschedule if the reminder is not completed and is in the future
            if (!reminder.isCompleted) {
                try {
                    val calendar = java.util.Calendar.getInstance()
                    val dateParts = reminder.date.split("-")
                    val timeParts = reminder.time.split(":")
                    
                    calendar.set(
                        dateParts[0].toInt(),
                        dateParts[1].toInt() - 1,
                        dateParts[2].toInt(),
                        timeParts[0].toInt(),
                        timeParts[1].toInt(),
                        0
                    )
                    
                    // Only schedule if the reminder time is in the future
                    if (calendar.timeInMillis > currentTime) {
                        if (reminder.isRecurring) {
                            NotificationHelper.scheduleRecurringReminder(context, reminder)
                        } else {
                            NotificationHelper.scheduleReminder(context, reminder)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
