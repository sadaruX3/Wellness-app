package com.example.mindwell.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*


@Entity(tableName = "mood_entries")
data class MoodEntry(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    
    val moodValue: Int, // 1-5 scale (1=very sad, 5=very happy)
    val notes: String = "",
    val date: String, // YYYY-MM-DD format
    val timestamp: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(), // Added missing field
    val tags: String = "", // Comma-separated tags
    val energyLevel: Int = 3, // 1-5 scale
    val stressLevel: Int = 3 // 1-5 scale
)
