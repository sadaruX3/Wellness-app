package com.example.mindwell.models

import java.util.*

data class MoodEntry(
    val id: String = UUID.randomUUID().toString(),
    val moodValue: Int, // 1-5 scale (1=very sad, 5=very happy)
    val notes: String = "",
    val date: String, // YYYY-MM-DD format
    val timestamp: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val tags: String = "", // Comma-separated tags
    val energyLevel: Int = 3, // 1-5 scale
    val stressLevel: Int = 3, // 1-5 scale
    val emoji: String = "", // For backward compatibility
    val moodName: String = "" // For backward compatibility
) {
    // Computed properties for backward compatibility
    val note: String get() = notes
}


