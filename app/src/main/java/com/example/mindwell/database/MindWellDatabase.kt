package com.example.mindwell.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.mindwell.database.daos.*
import com.example.mindwell.database.entities.*


@Database(
    entities = [
        Profile::class,
        MoodEntry::class,
        Habit::class,
        Reminder::class,
        HydrationEntry::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class MindWellDatabase : RoomDatabase() {
    
    // DAO Access Methods
    abstract fun profileDao(): ProfileDao
    abstract fun moodEntryDao(): MoodEntryDao
    abstract fun habitDao(): HabitDao
    abstract fun reminderDao(): ReminderDao
    abstract fun hydrationEntryDao(): HydrationEntryDao
    
    companion object {
        @Volatile
        private var INSTANCE: MindWellDatabase? = null
        

//         * CONNECTIONS: Used by all utility classes for database access

        fun getInstance(context: Context): MindWellDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MindWellDatabase::class.java,
                    "mindwell_database"
                )
                .fallbackToDestructiveMigration() // For development - removes data on schema change
                .build()
                INSTANCE = instance
                instance
            }
        }

        fun closeInstance() {
            INSTANCE?.close()
            INSTANCE = null
        }
    }
}
