package com.example.mindwell.database.daos

import androidx.room.*
import com.example.mindwell.database.entities.MoodEntry
import kotlinx.coroutines.flow.Flow


// MoodEntryDao - Data Access Object for MoodEntry entity
//  CONNECTIONS:
//   Used by: MoodDataManager utility class
//   Entity: MoodEntry entity for mood tracking data
//   Operations: CRUD operations for mood management

@Dao
interface MoodEntryDao {
    
    // CREATE - Insert new mood entry
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoodEntry(moodEntry: MoodEntry)
    
    // READ - Get mood entry by ID
    @Query("SELECT * FROM mood_entries WHERE id = :id")
    suspend fun getMoodEntryById(id: String): MoodEntry?
    
    // READ - Get all mood entries
    @Query("SELECT * FROM mood_entries ORDER BY timestamp DESC")
    suspend fun getAllMoodEntries(): List<MoodEntry>
    
    // READ - Get mood entries as Flow for reactive updates
    @Query("SELECT * FROM mood_entries ORDER BY timestamp DESC")
    fun getAllMoodEntriesFlow(): Flow<List<MoodEntry>>
    
    // READ - Get mood entries for specific date
    @Query("SELECT * FROM mood_entries WHERE date = :date ORDER BY timestamp DESC")
    suspend fun getMoodEntriesForDate(date: String): List<MoodEntry>
    
    // READ - Get mood entries for date range
    @Query("SELECT * FROM mood_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC, timestamp DESC")
    suspend fun getMoodEntriesForDateRange(startDate: String, endDate: String): List<MoodEntry>
    
    // READ - Get mood entries for last N days
    @Query("SELECT * FROM mood_entries WHERE date >= :startDate ORDER BY date ASC, timestamp DESC")
    suspend fun getMoodEntriesForLastDays(startDate: String): List<MoodEntry>
    
    // READ - Get weekly mood entries
    @Query("SELECT * FROM mood_entries WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC")
    suspend fun getWeeklyMoodEntries(startDate: String, endDate: String): List<MoodEntry>
    
    // READ - Get mood entries by mood value
    @Query("SELECT * FROM mood_entries WHERE moodValue = :moodValue ORDER BY timestamp DESC")
    suspend fun getMoodEntriesByValue(moodValue: Int): List<MoodEntry>
    
    // READ - Get average mood for date
    @Query("SELECT AVG(moodValue) FROM mood_entries WHERE date = :date")
    suspend fun getAverageMoodForDate(date: String): Double?
    
    // READ - Get average mood for date range
    @Query("SELECT AVG(moodValue) FROM mood_entries WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getAverageMoodForDateRange(startDate: String, endDate: String): Double?
    
    // READ - Get mood count for date
    @Query("SELECT COUNT(*) FROM mood_entries WHERE date = :date")
    suspend fun getMoodCountForDate(date: String): Int
    
    // READ - Get mood count for date range
    @Query("SELECT COUNT(*) FROM mood_entries WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getMoodCountForDateRange(startDate: String, endDate: String): Int
    
    // UPDATE - Update mood entry
    @Update
    suspend fun updateMoodEntry(moodEntry: MoodEntry)
    
    // UPDATE - Update mood value
    @Query("UPDATE mood_entries SET moodValue = :moodValue, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateMoodValue(id: String, moodValue: Int, updatedAt: Long)
    
    // UPDATE - Update notes
    @Query("UPDATE mood_entries SET notes = :notes, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateMoodNotes(id: String, notes: String, updatedAt: Long)
    
    // DELETE - Delete mood entry
    @Delete
    suspend fun deleteMoodEntry(moodEntry: MoodEntry)
    
    @Query("DELETE FROM mood_entries WHERE id = :id")
    suspend fun deleteMoodEntryById(id: String)
    
    // DELETE - Delete mood entries for date
    @Query("DELETE FROM mood_entries WHERE date = :date")
    suspend fun deleteMoodEntriesForDate(date: String)
    
    // DELETE - Delete mood entries for date range
    @Query("DELETE FROM mood_entries WHERE date BETWEEN :startDate AND :endDate")
    suspend fun deleteMoodEntriesForDateRange(startDate: String, endDate: String)
    
    // DELETE - Clear all mood entries
    @Query("DELETE FROM mood_entries")
    suspend fun deleteAllMoodEntries()
}
