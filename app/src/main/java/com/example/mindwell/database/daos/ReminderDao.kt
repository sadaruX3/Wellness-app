package com.example.mindwell.database.daos

import androidx.room.*
import com.example.mindwell.database.entities.Reminder
import kotlinx.coroutines.flow.Flow


@Dao
interface ReminderDao {
    
    // CREATE - Insert new reminder
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: Reminder)
    
    // READ - Get reminder by ID
    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getReminderById(id: String): Reminder?
    
    // READ - Get all reminders
    @Query("SELECT * FROM reminders ORDER BY createdAt DESC")
    suspend fun getAllReminders(): List<Reminder>
    
    // READ - Get reminders as Flow for reactive updates
    @Query("SELECT * FROM reminders ORDER BY createdAt DESC")
    fun getAllRemindersFlow(): Flow<List<Reminder>>
    
    // READ - Get active reminders only
    @Query("SELECT * FROM reminders WHERE isActive = 1 ORDER BY time ASC")
    suspend fun getActiveReminders(): List<Reminder>
    
    // READ - Get reminders by repeat type
    @Query("SELECT * FROM reminders WHERE repeatType = :repeatType ORDER BY time ASC")
    suspend fun getRemindersByRepeatType(repeatType: String): List<Reminder>
    
    // READ - Get reminders due for triggering
    @Query("SELECT * FROM reminders WHERE isActive = 1 AND nextTrigger <= :currentTime ORDER BY nextTrigger ASC")
    suspend fun getRemindersDueForTrigger(currentTime: Long): List<Reminder>
    
    // READ - Get total reminders count
    @Query("SELECT COUNT(*) FROM reminders")
    suspend fun getRemindersCount(): Int
    
    // READ - Get active reminders count
    @Query("SELECT COUNT(*) FROM reminders WHERE isActive = 1")
    suspend fun getActiveRemindersCount(): Int
    
    // UPDATE - Update reminder
    @Update
    suspend fun updateReminder(reminder: Reminder)
    
    // UPDATE - Update reminder title
    @Query("UPDATE reminders SET title = :title, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateReminderTitle(id: String, title: String, updatedAt: Long)
    
    // UPDATE - Update reminder description
    @Query("UPDATE reminders SET description = :description, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateReminderDescription(id: String, description: String, updatedAt: Long)
    
    // UPDATE - Update reminder time
    @Query("UPDATE reminders SET time = :time, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateReminderTime(id: String, time: String, updatedAt: Long)
    
    // UPDATE - Update reminder repeat type
    @Query("UPDATE reminders SET repeatType = :repeatType, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateReminderRepeatType(id: String, repeatType: String, updatedAt: Long)
    
    // UPDATE - Toggle reminder active status
    @Query("UPDATE reminders SET isActive = :isActive, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateReminderActiveStatus(id: String, isActive: Boolean, updatedAt: Long)
    
    // UPDATE - Update last triggered time
    @Query("UPDATE reminders SET lastTriggered = :lastTriggered, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateLastTriggered(id: String, lastTriggered: Long, updatedAt: Long)
    
    // UPDATE - Update next trigger time
    @Query("UPDATE reminders SET nextTrigger = :nextTrigger, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateNextTrigger(id: String, nextTrigger: Long, updatedAt: Long)
    
    // DELETE - Delete reminder
    @Delete
    suspend fun deleteReminder(reminder: Reminder)
    
    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: String)
    
    // DELETE - Delete inactive reminders
    @Query("DELETE FROM reminders WHERE isActive = 0")
    suspend fun deleteInactiveReminders()
    
    // DELETE - Clear all reminders
    @Query("DELETE FROM reminders")
    suspend fun deleteAllReminders()
}
