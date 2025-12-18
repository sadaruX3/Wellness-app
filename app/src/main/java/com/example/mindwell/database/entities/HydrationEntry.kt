package com.example.mindwell.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*


@Entity(tableName = "hydration_entries")
data class HydrationEntry(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    
    val date: String, // YYYY-MM-DD format
    val waterCount: Int = 0, // Number of glasses consumed
    val goal: Int = 8, // Daily water goal
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)
