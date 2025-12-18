package com.example.mindwell.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*


@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    
    val title: String,
    val description: String = "",
    val time: String, // HH:MM format
    val repeatType: String = "none", // none, daily, weekly, monthly
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val lastTriggered: Long = 0,
    val nextTrigger: Long = 0
)
