package com.example.mindwell.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*


@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    
    val name: String,
    val description: String = "",
    val icon: String = "📋", // Emoji or icon identifier
    val color: String = "#4CAF50", // Hex color code
    val isCompleted: Boolean = false,
    val completionDate: String = "", // YYYY-MM-DD format
    val streak: Int = 0,
    val totalCompletions: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)
