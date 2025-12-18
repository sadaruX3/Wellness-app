package com.example.mindwell.database.daos

import androidx.room.*
import com.example.mindwell.database.entities.HydrationEntry
import kotlinx.coroutines.flow.Flow


@Dao
interface HydrationEntryDao {
    
    // CREATE - Insert new hydration entry
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHydrationEntry(hydrationEntry: HydrationEntry)
    
    // READ - Get hydration entry by ID
    @Query("SELECT * FROM hydration_entries WHERE id = :id")
    suspend fun getHydrationEntryById(id: String): HydrationEntry?
    
    // READ - Get all hydration entries
    @Query("SELECT * FROM hydration_entries ORDER BY date DESC, timestamp DESC")
    suspend fun getAllHydrationEntries(): List<HydrationEntry>
    
    // READ - Get hydration entries as Flow for reactive updates
    @Query("SELECT * FROM hydration_entries ORDER BY date DESC, timestamp DESC")
    fun getAllHydrationEntriesFlow(): Flow<List<HydrationEntry>>
    
    // READ - Get hydration entry for specific date
    @Query("SELECT * FROM hydration_entries WHERE date = :date")
    suspend fun getHydrationEntryForDate(date: String): HydrationEntry?
    
    // READ - Get hydration entries for specific date (multiple entries)
    @Query("SELECT * FROM hydration_entries WHERE date = :date")
    suspend fun getHydrationEntriesForDate(date: String): List<HydrationEntry>
    
    // READ - Get hydration entries for date range
    @Query("SELECT * FROM hydration_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    suspend fun getHydrationEntriesForDateRange(startDate: String, endDate: String): List<HydrationEntry>
    
    // READ - Get hydration entries for last N days
    @Query("SELECT * FROM hydration_entries WHERE date >= :startDate ORDER BY date ASC")
    suspend fun getHydrationEntriesForLastDays(startDate: String): List<HydrationEntry>
    
    // READ - Get total water count for date
    @Query("SELECT SUM(waterCount) FROM hydration_entries WHERE date = :date")
    suspend fun getTotalWaterCountForDate(date: String): Int?
    
    // READ - Get average water intake for date range
    @Query("SELECT AVG(waterCount) FROM hydration_entries WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getAverageWaterIntakeForDateRange(startDate: String, endDate: String): Double?
    
    // READ - Get hydration goal for date
    @Query("SELECT goal FROM hydration_entries WHERE date = :date LIMIT 1")
    suspend fun getHydrationGoalForDate(date: String): Int?
    
    // READ - Get hydration completion percentage for date
    @Query("SELECT (SUM(waterCount) * 100.0 / goal) FROM hydration_entries WHERE date = :date")
    suspend fun getHydrationCompletionPercentageForDate(date: String): Double?
    
    // READ - Get total hydration entries count
    @Query("SELECT COUNT(*) FROM hydration_entries")
    suspend fun getHydrationEntriesCount(): Int
    
    // READ - Get hydration entries count for date
    @Query("SELECT COUNT(*) FROM hydration_entries WHERE date = :date")
    suspend fun getHydrationEntriesCountForDate(date: String): Int
    
    // UPDATE - Update hydration entry
    @Update
    suspend fun updateHydrationEntry(hydrationEntry: HydrationEntry)
    
    // UPDATE - Update water count for date
    @Query("UPDATE hydration_entries SET waterCount = :waterCount, timestamp = :timestamp WHERE date = :date")
    suspend fun updateWaterCountForDate(date: String, waterCount: Int, timestamp: Long)
    
    // UPDATE - Update hydration goal for date
    @Query("UPDATE hydration_entries SET goal = :goal, timestamp = :timestamp WHERE date = :date")
    suspend fun updateHydrationGoalForDate(date: String, goal: Int, timestamp: Long)
    
    // UPDATE - Add water count for date
    @Query("UPDATE hydration_entries SET waterCount = waterCount + :additionalCount, timestamp = :timestamp WHERE date = :date")
    suspend fun addWaterCountForDate(date: String, additionalCount: Int, timestamp: Long)
    
    // UPDATE - Update notes
    @Query("UPDATE hydration_entries SET notes = :notes, timestamp = :timestamp WHERE id = :id")
    suspend fun updateHydrationNotes(id: String, notes: String, timestamp: Long)
    
    // DELETE - Delete hydration entry
    @Delete
    suspend fun deleteHydrationEntry(hydrationEntry: HydrationEntry)
    
    @Query("DELETE FROM hydration_entries WHERE id = :id")
    suspend fun deleteHydrationEntryById(id: String)
    
    // DELETE - Delete hydration entries for date
    @Query("DELETE FROM hydration_entries WHERE date = :date")
    suspend fun deleteHydrationEntriesForDate(date: String)
    
    // DELETE - Delete hydration entries for date range
    @Query("DELETE FROM hydration_entries WHERE date BETWEEN :startDate AND :endDate")
    suspend fun deleteHydrationEntriesForDateRange(startDate: String, endDate: String)
    
    // DELETE - Clear all hydration entries
    @Query("DELETE FROM hydration_entries")
    suspend fun clearAllHydrationEntries()
}
