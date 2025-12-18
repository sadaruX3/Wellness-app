package com.example.mindwell.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "profiles")
data class Profile(
    @PrimaryKey
    val id: Int = 1, // Single profile per app installation
    
    // Basic Profile Information
    val name: String = "User",
    val email: String = "user@example.com",
    val phone: String = "",
    
    // Wellness Goals
    val stepsGoal: Int = 10000,
    val waterGoal: Int = 8,
    val sleepGoal: Int = 8,
    val exerciseGoal: Int = 30,
    val meditationGoal: Int = 15,
    
    // Wellness Statistics
    val wellnessScore: Int = 0,
    val currentStreak: Int = 0,
    val goalsAchieved: Int = 0,
    
    // Profile Image (stored as base64 string)
    val profileImage: String = "",
    
    // Timestamps
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
