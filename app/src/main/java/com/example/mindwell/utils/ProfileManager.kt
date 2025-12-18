package com.example.mindwell.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.widget.ImageView
import com.example.mindwell.database.MindWellDatabase
import com.example.mindwell.database.entities.Profile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream


object ProfileManager {
    private const val PROFILE_ID = 1 // Single profile per app installation
    
    private fun getDatabase(context: Context) = MindWellDatabase.getInstance(context)
    private fun getProfileDao(context: Context) = getDatabase(context).profileDao()

    // Profile Basic Info - Database Operations
    suspend fun saveProfileName(context: Context, name: String) {
        try {
            println("ProfileManager - saveProfileName: $name")
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            if (profile != null) {
                println("ProfileManager - Updating existing profile")
                getProfileDao(context).updateProfileName(PROFILE_ID, name, System.currentTimeMillis())
            } else {
                println("ProfileManager - Creating new profile")
                val newProfile = Profile(
                    id = PROFILE_ID,
                    name = name,
                    email = "user@example.com",
                    phone = "",
                    stepsGoal = 10000,
                    waterGoal = 8,
                    sleepGoal = 8,
                    exerciseGoal = 30,
                    meditationGoal = 15,
                    wellnessScore = 0,
                    currentStreak = 0,
                    goalsAchieved = 0,
                    profileImage = "",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                getProfileDao(context).insertProfile(newProfile)
            }
            println("ProfileManager - Profile saved successfully")
        } catch (e: Exception) {
            e.printStackTrace()
            println("ProfileManager - saveProfileName error: ${e.message}")
        }
    }

    suspend fun getProfileName(context: Context): String {
        return withContext(Dispatchers.IO) {
            try {
                val profile = getProfileDao(context).getProfileById(PROFILE_ID)
                val name = profile?.name ?: "User"
                println("ProfileManager - getProfileName: $name")
                name
            } catch (e: Exception) {
                e.printStackTrace()
                println("ProfileManager - getProfileName error: ${e.message}")
                "User"
            }
        }
    }

    fun saveProfileEmail(context: Context, email: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            if (profile != null) {
                getProfileDao(context).updateProfileEmail(PROFILE_ID, email, System.currentTimeMillis())
            } else {
                val newProfile = Profile(
                    id = PROFILE_ID,
                    name = "User",
                    email = email,
                    phone = "",
                    stepsGoal = 10000,
                    waterGoal = 8,
                    sleepGoal = 8,
                    exerciseGoal = 30,
                    meditationGoal = 15,
                    wellnessScore = 0,
                    currentStreak = 0,
                    goalsAchieved = 0,
                    profileImage = "",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                getProfileDao(context).insertProfile(newProfile)
            }
        }
    }

    suspend fun getProfileEmail(context: Context): String {
        return withContext(Dispatchers.IO) {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            profile?.email ?: "user@example.com"
        }
    }

    fun saveProfilePhone(context: Context, phone: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            if (profile != null) {
                getProfileDao(context).updateProfilePhone(PROFILE_ID, phone, System.currentTimeMillis())
            } else {
                val newProfile = Profile(
                    id = PROFILE_ID,
                    name = "User",
                    email = "user@example.com",
                    phone = phone,
                    stepsGoal = 10000,
                    waterGoal = 8,
                    sleepGoal = 8,
                    exerciseGoal = 30,
                    meditationGoal = 15,
                    wellnessScore = 0,
                    currentStreak = 0,
                    goalsAchieved = 0,
                    profileImage = "",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                getProfileDao(context).insertProfile(newProfile)
            }
        }
    }

    suspend fun getProfilePhone(context: Context): String {
        return withContext(Dispatchers.IO) {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            profile?.phone ?: ""
        }
    }

    // Goals - Database Operations
    fun saveStepsGoal(context: Context, goal: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            if (profile != null) {
                getProfileDao(context).updateStepsGoal(PROFILE_ID, goal, System.currentTimeMillis())
            } else {
                val newProfile = Profile(
                    id = PROFILE_ID,
                    name = "User",
                    email = "user@example.com",
                    phone = "",
                    stepsGoal = goal,
                    waterGoal = 8,
                    sleepGoal = 8,
                    exerciseGoal = 30,
                    meditationGoal = 15,
                    wellnessScore = 0,
                    currentStreak = 0,
                    goalsAchieved = 0,
                    profileImage = "",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                getProfileDao(context).insertProfile(newProfile)
            }
        }
    }

    suspend fun getStepsGoal(context: Context): Int {
        return withContext(Dispatchers.IO) {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            profile?.stepsGoal ?: 10000
        }
    }

    fun saveWaterGoal(context: Context, goal: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            if (profile != null) {
                getProfileDao(context).updateWaterGoal(PROFILE_ID, goal, System.currentTimeMillis())
            } else {
                val newProfile = Profile(
                    id = PROFILE_ID,
                    name = "User",
                    email = "user@example.com",
                    phone = "",
                    stepsGoal = 10000,
                    waterGoal = goal,
                    sleepGoal = 8,
                    exerciseGoal = 30,
                    meditationGoal = 15,
                    wellnessScore = 0,
                    currentStreak = 0,
                    goalsAchieved = 0,
                    profileImage = "",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                getProfileDao(context).insertProfile(newProfile)
            }
        }
    }

    suspend fun getWaterGoal(context: Context): Int {
        return withContext(Dispatchers.IO) {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            profile?.waterGoal ?: 8
        }
    }

    fun saveSleepGoal(context: Context, goal: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            if (profile != null) {
                getProfileDao(context).updateSleepGoal(PROFILE_ID, goal, System.currentTimeMillis())
            } else {
                val newProfile = Profile(
                    id = PROFILE_ID,
                    name = "User",
                    email = "user@example.com",
                    phone = "",
                    stepsGoal = 10000,
                    waterGoal = 8,
                    sleepGoal = goal,
                    exerciseGoal = 30,
                    meditationGoal = 15,
                    wellnessScore = 0,
                    currentStreak = 0,
                    goalsAchieved = 0,
                    profileImage = "",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                getProfileDao(context).insertProfile(newProfile)
            }
        }
    }

    suspend fun getSleepGoal(context: Context): Int {
        return withContext(Dispatchers.IO) {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            profile?.sleepGoal ?: 8
        }
    }

    fun saveExerciseGoal(context: Context, goal: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            if (profile != null) {
                getProfileDao(context).updateExerciseGoal(PROFILE_ID, goal, System.currentTimeMillis())
            } else {
                val newProfile = Profile(
                    id = PROFILE_ID,
                    name = "User",
                    email = "user@example.com",
                    phone = "",
                    stepsGoal = 10000,
                    waterGoal = 8,
                    sleepGoal = 8,
                    exerciseGoal = goal,
                    meditationGoal = 15,
                    wellnessScore = 0,
                    currentStreak = 0,
                    goalsAchieved = 0,
                    profileImage = "",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                getProfileDao(context).insertProfile(newProfile)
            }
        }
    }

    suspend fun getExerciseGoal(context: Context): Int {
        return withContext(Dispatchers.IO) {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            profile?.exerciseGoal ?: 30
        }
    }

    fun saveMeditationGoal(context: Context, goal: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            if (profile != null) {
                getProfileDao(context).updateMeditationGoal(PROFILE_ID, goal, System.currentTimeMillis())
            } else {
                val newProfile = Profile(
                    id = PROFILE_ID,
                    name = "User",
                    email = "user@example.com",
                    phone = "",
                    stepsGoal = 10000,
                    waterGoal = 8,
                    sleepGoal = 8,
                    exerciseGoal = 30,
                    meditationGoal = goal,
                    wellnessScore = 0,
                    currentStreak = 0,
                    goalsAchieved = 0,
                    profileImage = "",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                getProfileDao(context).insertProfile(newProfile)
            }
        }
    }

    suspend fun getMeditationGoal(context: Context): Int {
        return withContext(Dispatchers.IO) {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            profile?.meditationGoal ?: 15
        }
    }

    // Wellness Stats - Database Operations
    suspend fun getWellnessScore(context: Context): Int {
        return withContext(Dispatchers.IO) {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            profile?.wellnessScore ?: 75
        }
    }

    suspend fun getCurrentStreak(context: Context): Int {
        return withContext(Dispatchers.IO) {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            profile?.currentStreak ?: 0
        }
    }

    suspend fun getGoalsAchieved(context: Context): Int {
        return withContext(Dispatchers.IO) {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            profile?.goalsAchieved ?: 0
        }
    }

    fun updateWellnessStats(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            if (profile != null) {
                // Update existing profile with default wellness stats
                val updatedProfile = profile.copy(
                    wellnessScore = 75,
                    currentStreak = 0,
                    goalsAchieved = 0,
                    updatedAt = System.currentTimeMillis()
                )
                getProfileDao(context).updateProfile(updatedProfile)
            } else {
                // Create new profile with default wellness stats
                val newProfile = Profile(
                    id = PROFILE_ID,
                    name = "User",
                    email = "user@example.com",
                    phone = "",
                    stepsGoal = 10000,
                    waterGoal = 8,
                    sleepGoal = 8,
                    exerciseGoal = 30,
                    meditationGoal = 15,
                    wellnessScore = 75,
                    currentStreak = 0,
                    goalsAchieved = 0,
                    profileImage = "",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                getProfileDao(context).insertProfile(newProfile)
            }
        }
    }

    // Profile Image - Database Operations
    fun saveProfileImage(context: Context, bitmap: Bitmap) {
        CoroutineScope(Dispatchers.IO).launch {
            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
            val byteArray = byteArrayOutputStream.toByteArray()
            val imageString = byteArray.toString(Charsets.ISO_8859_1)
            
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            if (profile != null) {
                getProfileDao(context).updateProfileImage(PROFILE_ID, imageString, System.currentTimeMillis())
            } else {
                val newProfile = Profile(
                    id = PROFILE_ID,
                    name = "User",
                    email = "user@example.com",
                    phone = "",
                    stepsGoal = 10000,
                    waterGoal = 8,
                    sleepGoal = 8,
                    exerciseGoal = 30,
                    meditationGoal = 15,
                    wellnessScore = 0,
                    currentStreak = 0,
                    goalsAchieved = 0,
                    profileImage = imageString,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                getProfileDao(context).insertProfile(newProfile)
            }
        }
    }

    suspend fun getProfileImage(context: Context): Bitmap? {
        return withContext(Dispatchers.IO) {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            val imageString = profile?.profileImage ?: return@withContext null
            try {
                val byteArray = imageString.toByteArray(Charsets.ISO_8859_1)
                BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
            } catch (e: Exception) {
                null
            }
        }
    }

    // Initialize default profile data
    fun initializeDefaultProfile(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            val profile = getProfileDao(context).getProfileById(PROFILE_ID)
            if (profile == null) {
                val defaultProfile = Profile(
                    id = PROFILE_ID,
                    name = "Wellness User",
                    email = "user@mindwell.com",
                    phone = "",
                    stepsGoal = 10000,
                    waterGoal = 8,
                    sleepGoal = 8,
                    exerciseGoal = 30,
                    meditationGoal = 10,
                    wellnessScore = 75,
                    currentStreak = 0,
                    goalsAchieved = 0,
                    profileImage = "",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                getProfileDao(context).insertProfile(defaultProfile)
            }
        }
    }

    // Reset profile data
    fun resetProfile(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            getProfileDao(context).deleteProfileById(PROFILE_ID)
            initializeDefaultProfile(context)
        }
    }
    
    /**
     * Clear all hydration entries from database
     * CONNECTIONS: Clears all water intake data
     */
    fun clearAllHydrationData(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val hydrationDao = getDatabase(context).hydrationEntryDao()
                hydrationDao.clearAllHydrationEntries()
                println("ProfileManager - All hydration entries cleared")
            } catch (e: Exception) {
                e.printStackTrace()
                println("ProfileManager - Error clearing hydration data: ${e.message}")
            }
        }
    }
}