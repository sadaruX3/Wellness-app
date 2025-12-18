package com.example.mindwell.models

import java.util.*

data class CalendarDay(
    val dayNumber: Int,
    val date: Date,
    val isEmpty: Boolean = false,
    val isSelected: Boolean = false,
    val isToday: Boolean = false,
    val hasMoodEntry: Boolean = false,
    val hasReminder: Boolean = false
)
