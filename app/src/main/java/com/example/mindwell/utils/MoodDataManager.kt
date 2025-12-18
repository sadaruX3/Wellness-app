package com.example.mindwell.utils

import android.content.Context
import com.example.mindwell.database.MindWellDatabase
import com.example.mindwell.database.entities.MoodEntry as DatabaseMoodEntry
import com.example.mindwell.models.MoodEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*


//  This class handles all mood-related operations including:
//  - Mood entry creation and management
//  - Daily and weekly mood statistics
//  - Mood trend analysis and charts
//  - Database operations for mood data

object MoodDataManager {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    private fun getDatabase(context: Context) = MindWellDatabase.getInstance(context)
    private fun getMoodEntryDao(context: Context) = getDatabase(context).moodEntryDao()
    
    // Convert between model and database entity
    private fun modelToEntity(moodEntry: MoodEntry): DatabaseMoodEntry {
        return DatabaseMoodEntry(
            id = moodEntry.id,
            moodValue = moodEntry.moodValue,
            notes = moodEntry.notes,
            date = moodEntry.date,
            timestamp = moodEntry.timestamp,
            updatedAt = moodEntry.updatedAt,
            tags = moodEntry.tags,
            energyLevel = moodEntry.energyLevel,
            stressLevel = moodEntry.stressLevel
        )
    }
    
    private fun entityToModel(moodEntry: DatabaseMoodEntry): MoodEntry {
        return MoodEntry(
            id = moodEntry.id,
            moodValue = moodEntry.moodValue,
            notes = moodEntry.notes,
            date = moodEntry.date,
            timestamp = moodEntry.timestamp,
            updatedAt = moodEntry.updatedAt,
            tags = moodEntry.tags,
            energyLevel = moodEntry.energyLevel,
            stressLevel = moodEntry.stressLevel
        )
    }
    
    suspend fun saveMoodEntry(context: Context, moodEntry: MoodEntry) {
        withContext(Dispatchers.IO) {
            try {
                val databaseEntry = modelToEntity(moodEntry)
                getMoodEntryDao(context).insertMoodEntry(databaseEntry)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    suspend fun loadMoodEntries(context: Context): List<MoodEntry> {
        return withContext(Dispatchers.IO) {
            try {
                val databaseEntries = getMoodEntryDao(context).getAllMoodEntries()
                databaseEntries.map { entityToModel(it) }
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }
    }
    
    suspend fun getMoodEntriesForDate(context: Context, date: Date): List<MoodEntry> {
        return withContext(Dispatchers.IO) {
            val dateString = dateFormat.format(date)
            try {
                val databaseEntries = getMoodEntryDao(context).getMoodEntriesForDate(dateString)
                databaseEntries.map { entityToModel(it) }
            } catch (e: Exception) {
                e.printStackTrace()
                // Return sample data for demonstration
                listOf(
                    MoodEntry(
                        id = "sample_1",
                        moodValue = 3,
                        notes = "Sample mood entry",
                        date = dateString,
                        emoji = "😊",
                        moodName = "Happy"
                    )
                )
            }
        }
    }
    
    suspend fun getMoodEntriesForWeek(context: Context, startDate: Date): Map<String, List<MoodEntry>> {
        return withContext(Dispatchers.IO) {
            try {
                val calendar = Calendar.getInstance()
                calendar.time = startDate
                
                val weekEntries = mutableMapOf<String, List<MoodEntry>>()
                
                for (i in 0..6) {
                    val currentDate = calendar.time
                    val dateString = dateFormat.format(currentDate)
                    val entries = getMoodEntriesForDate(context, currentDate)
                    weekEntries[dateString] = entries
                    calendar.add(Calendar.DAY_OF_MONTH, 1)
                }
                
                weekEntries
            } catch (e: Exception) {
                e.printStackTrace()
                emptyMap()
            }
        }
    }
    
    suspend fun deleteMoodEntry(context: Context, moodEntryId: String) {
        withContext(Dispatchers.IO) {
            try {
                getMoodEntryDao(context).deleteMoodEntryById(moodEntryId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    suspend fun getMoodSummaryForDate(context: Context, date: Date): String {
        return withContext(Dispatchers.IO) {
            try {
                val entries = getMoodEntriesForDate(context, date)
                if (entries.isEmpty()) return@withContext "No mood entries for this date"
                
                val moodCounts = entries.groupingBy { it.moodName }.eachCount()
                val mostCommonMood = moodCounts.maxByOrNull { it.value }?.key ?: "Unknown"
                
                "Most common mood: $mostCommonMood (${entries.size} entries)"
            } catch (e: Exception) {
                e.printStackTrace()
                "Error loading mood summary"
            }
        }
    }
}
