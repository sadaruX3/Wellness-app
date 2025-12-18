package com.example.mindwell.database.daos

import androidx.room.*
import com.example.mindwell.database.entities.Profile
import kotlinx.coroutines.flow.Flow


@Dao
interface ProfileDao {
    
    // CREATE - Insert new profile
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: Profile)
    
    // READ - Get profile by ID
    @Query("SELECT * FROM profiles WHERE id = :id")
    suspend fun getProfileById(id: Int): Profile?
    
    // READ - Get profile as Flow for reactive updates
    @Query("SELECT * FROM profiles WHERE id = :id")
    fun getProfileByIdFlow(id: Int): Flow<Profile?>
    
    // READ - Get all profiles
    @Query("SELECT * FROM profiles")
    suspend fun getAllProfiles(): List<Profile>
    
    // UPDATE - Update profile
    @Update
    suspend fun updateProfile(profile: Profile)
    
    // UPDATE - Update specific fields
    @Query("UPDATE profiles SET name = :name, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateProfileName(id: Int, name: String, updatedAt: Long)
    
    @Query("UPDATE profiles SET email = :email, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateProfileEmail(id: Int, email: String, updatedAt: Long)
    
    @Query("UPDATE profiles SET phone = :phone, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateProfilePhone(id: Int, phone: String, updatedAt: Long)
    
    @Query("UPDATE profiles SET stepsGoal = :stepsGoal, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateStepsGoal(id: Int, stepsGoal: Int, updatedAt: Long)
    
    @Query("UPDATE profiles SET waterGoal = :waterGoal, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateWaterGoal(id: Int, waterGoal: Int, updatedAt: Long)
    
    @Query("UPDATE profiles SET sleepGoal = :sleepGoal, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateSleepGoal(id: Int, sleepGoal: Int, updatedAt: Long)
    
    @Query("UPDATE profiles SET exerciseGoal = :exerciseGoal, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateExerciseGoal(id: Int, exerciseGoal: Int, updatedAt: Long)
    
    @Query("UPDATE profiles SET meditationGoal = :meditationGoal, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateMeditationGoal(id: Int, meditationGoal: Int, updatedAt: Long)
    
    @Query("UPDATE profiles SET wellnessScore = :wellnessScore, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateWellnessScore(id: Int, wellnessScore: Int, updatedAt: Long)
    
    @Query("UPDATE profiles SET currentStreak = :currentStreak, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateCurrentStreak(id: Int, currentStreak: Int, updatedAt: Long)
    
    @Query("UPDATE profiles SET goalsAchieved = :goalsAchieved, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateGoalsAchieved(id: Int, goalsAchieved: Int, updatedAt: Long)
    
    @Query("UPDATE profiles SET profileImage = :profileImage, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateProfileImage(id: Int, profileImage: String, updatedAt: Long)
    
    // DELETE - Delete profile
    @Delete
    suspend fun deleteProfile(profile: Profile)
    
    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun deleteProfileById(id: Int)
    
    // DELETE - Clear all profiles
    @Query("DELETE FROM profiles")
    suspend fun deleteAllProfiles()
}
