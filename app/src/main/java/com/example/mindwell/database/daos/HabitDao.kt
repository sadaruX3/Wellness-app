package com.example.mindwell.database.daos

import androidx.room.*
import com.example.mindwell.database.entities.Habit
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    
    // CREATE - Insert new habit
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit)
    
    // READ - Get habit by ID
    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getHabitById(id: String): Habit?
    
    // READ - Get all habits
    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    suspend fun getAllHabits(): List<Habit>
    
    // READ - Get habits as Flow for reactive updates
    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    fun getAllHabitsFlow(): Flow<List<Habit>>
    
    // READ - Get active habits only
    @Query("SELECT * FROM habits WHERE isActive = 1 ORDER BY createdAt DESC")
    suspend fun getActiveHabits(): List<Habit>
    
    // READ - Get completed habits for date
    @Query("SELECT * FROM habits WHERE isCompleted = 1 AND completionDate = :date ORDER BY createdAt DESC")
    suspend fun getCompletedHabitsForDate(date: String): List<Habit>
    
    // READ - Get habits for specific date
    @Query("SELECT * FROM habits WHERE completionDate = :date ORDER BY createdAt DESC")
    suspend fun getHabitsForDate(date: String): List<Habit>
    
    // READ - Get habits by completion status
    @Query("SELECT * FROM habits WHERE isCompleted = :isCompleted ORDER BY createdAt DESC")
    suspend fun getHabitsByCompletionStatus(isCompleted: Boolean): List<Habit>
    
    // READ - Get habits with streak >= value
    @Query("SELECT * FROM habits WHERE streak >= :minStreak ORDER BY streak DESC")
    suspend fun getHabitsByMinStreak(minStreak: Int): List<Habit>
    
    // READ - Get total habits count
    @Query("SELECT COUNT(*) FROM habits")
    suspend fun getHabitsCount(): Int
    
    // READ - Get completed habits count
    @Query("SELECT COUNT(*) FROM habits WHERE isCompleted = 1")
    suspend fun getCompletedHabitsCount(): Int
    
    // READ - Get active habits count
    @Query("SELECT COUNT(*) FROM habits WHERE isActive = 1")
    suspend fun getActiveHabitsCount(): Int
    
    // UPDATE - Update habit
    @Update
    suspend fun updateHabit(habit: Habit)
    
    // UPDATE - Mark habit as completed
    @Query("UPDATE habits SET isCompleted = 1, completionDate = :completionDate, streak = streak + 1, totalCompletions = totalCompletions + 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun markHabitCompleted(id: String, completionDate: String, updatedAt: Long)
    
    // UPDATE - Mark habit as incomplete
    @Query("UPDATE habits SET isCompleted = 0, completionDate = '', updatedAt = :updatedAt WHERE id = :id")
    suspend fun markHabitIncomplete(id: String, updatedAt: Long)
    
    // UPDATE - Update habit name
    @Query("UPDATE habits SET name = :name, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateHabitName(id: String, name: String, updatedAt: Long)
    
    // UPDATE - Update habit description
    @Query("UPDATE habits SET description = :description, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateHabitDescription(id: String, description: String, updatedAt: Long)
    
    // UPDATE - Update habit icon
    @Query("UPDATE habits SET icon = :icon, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateHabitIcon(id: String, icon: String, updatedAt: Long)
    
    // UPDATE - Update habit color
    @Query("UPDATE habits SET color = :color, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateHabitColor(id: String, color: String, updatedAt: Long)
    
    // UPDATE - Update habit streak
    @Query("UPDATE habits SET streak = :streak, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateHabitStreak(id: String, streak: Int, updatedAt: Long)
    
    // UPDATE - Toggle habit active status
    @Query("UPDATE habits SET isActive = :isActive, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateHabitActiveStatus(id: String, isActive: Boolean, updatedAt: Long)
    
    // DELETE - Delete habit
    @Delete
    suspend fun deleteHabit(habit: Habit)
    
    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabitById(id: String)
    
    // DELETE - Delete completed habits
    @Query("DELETE FROM habits WHERE isCompleted = 1")
    suspend fun deleteCompletedHabits()
    
    // DELETE - Delete inactive habits
    @Query("DELETE FROM habits WHERE isActive = 0")
    suspend fun deleteInactiveHabits()
    
    // DELETE - Clear all habits
    @Query("DELETE FROM habits")
    suspend fun deleteAllHabits()
}
