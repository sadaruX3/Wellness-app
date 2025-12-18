package com.example.mindwell.utils

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import com.example.mindwell.models.Reminder
import com.example.mindwell.models.RecurringType
import java.util.*

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            "SHOW_REMINDER" -> {
                val reminder = intent.getSerializableExtra("reminder") as? Reminder
                if (reminder != null) {
                    NotificationHelper.showReminderNotification(context, reminder)
                }
            }
            
            "SHOW_RECURRING_REMINDER" -> {
                val reminder = intent.getSerializableExtra("reminder") as? Reminder
                if (reminder != null) {
                    NotificationHelper.showReminderNotification(context, reminder)
                    
                    // For recurring reminders, we need to handle the next occurrence
                    if (reminder.isRecurring) {
                        handleRecurringReminder(context, reminder)
                    }
                }
            }
            
            "COMPLETE_REMINDER" -> {
                val reminderId = intent.getStringExtra("reminder_id")
                if (reminderId != null) {
                    ReminderManager.toggleReminderCompletion(context, reminderId)
                    Toast.makeText(context, "Reminder completed! ✅", Toast.LENGTH_SHORT).show()
                    
                    // Cancel the notification
                    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
                    notificationManager.cancel(reminderId.hashCode())
                }
            }
            
            "SNOOZE_REMINDER" -> {
                val reminderId = intent.getStringExtra("reminder_id")
                if (reminderId != null) {
                    snoozeReminder(context, reminderId)
                    Toast.makeText(context, "Reminder snoozed for 10 minutes ⏰", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    private fun handleRecurringReminder(context: Context, reminder: Reminder) {
        // For recurring reminders, we need to create the next occurrence
        val calendar = Calendar.getInstance()
        try {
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
            
            // Add the appropriate interval
            when (reminder.recurringType) {
                RecurringType.DAILY -> calendar.add(Calendar.DAY_OF_MONTH, 1)
                RecurringType.WEEKLY -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
                RecurringType.MONTHLY -> calendar.add(Calendar.MONTH, 1)
                else -> calendar.add(Calendar.DAY_OF_MONTH, 1)
            }
            
            // Create a new reminder for the next occurrence
            val nextReminder = reminder.copy(
                id = UUID.randomUUID().toString(),
                date = String.format("%04d-%02d-%02d", 
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH) + 1,
                    calendar.get(Calendar.DAY_OF_MONTH)
                ),
                timestamp = System.currentTimeMillis(),
                notificationId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
            )
            
            // Save the next reminder
            ReminderManager.saveReminder(context, nextReminder)
            
            // Schedule the next reminder
            NotificationHelper.scheduleReminder(context, nextReminder)
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun snoozeReminder(context: Context, reminderId: String) {
        // Get the reminder from storage
        val reminders = ReminderManager.loadReminders(context)
        val reminder = reminders.find { it.id == reminderId }
        
        if (reminder != null) {
            // Cancel current notification
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            notificationManager.cancel(reminder.notificationId)
            
            // Schedule snooze for 10 minutes
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val snoozeIntent = Intent(context, ReminderReceiver::class.java).apply {
                action = "SHOW_REMINDER"
                putExtra("reminder", reminder)
            }
            
            val snoozePendingIntent = android.app.PendingIntent.getBroadcast(
                context,
                reminder.notificationId + 3000, // Different ID for snooze
                snoozeIntent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            
            val snoozeTime = System.currentTimeMillis() + (10 * 60 * 1000) // 10 minutes
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    snoozeTime,
                    snoozePendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    snoozeTime,
                    snoozePendingIntent
                )
            }
        }
    }
}
