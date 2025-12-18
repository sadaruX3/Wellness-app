package com.example.mindwell.models

import java.io.Serializable
import java.util.*

data class Reminder(
    val id: String,
    val title: String,
    val description: String = "",
    val date: String, // Format: yyyy-MM-dd
    val time: String, // Format: HH:mm
    val isCompleted: Boolean = false,
    val isRecurring: Boolean = false,
    val recurringType: RecurringType = RecurringType.NONE,
    val timestamp: Long = System.currentTimeMillis(),
    val notificationId: Int = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
) : Serializable

enum class RecurringType : Serializable {
    NONE,
    DAILY,
    WEEKLY,
    MONTHLY
}
