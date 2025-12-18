package com.example.mindwell.database

import androidx.room.TypeConverter
import java.util.*



class Converters {
    


// Used for storing dates in database

    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }
    


//  Used for retrieving dates from database

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
    


// Used for storing tags and lists in database

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.joinToString(",")
    }
    


//   Used for retrieving tags and lists from database

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.split(",")?.filter { it.isNotEmpty() }
    }
}
