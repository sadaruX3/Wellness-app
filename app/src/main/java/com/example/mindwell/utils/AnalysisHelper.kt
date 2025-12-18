package com.example.mindwell.utils

import android.content.Context
import com.example.mindwell.models.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

class AnalysisHelper {
    
    companion object {
        suspend fun getMoodAnalysis(context: Context): AnalysisData {
            return try {
                val moodData = getWeeklyMoodData(context)
                val currentWeek = moodData.average()
                val previousWeek = getPreviousWeekMoodAverage(context)
                val trend = currentWeek - previousWeek
                
                AnalysisData(
                    score = String.format("%.1f", currentWeek),
                    trend = formatTrend(trend),
                    trendColor = if (trend >= 0) "success" else "warning"
                )
            } catch (e: Exception) {
                e.printStackTrace()
                // Return sample data
                AnalysisData(
                    score = "3.0",
                    trend = "↘ 0.8",
                    trendColor = "warning"
                )
            }
        }
        
        suspend fun getHydrationAnalysis(context: Context): AnalysisData {
            val hydrationData = getWeeklyHydrationData(context)
            val currentWeek = hydrationData.average()
            val previousWeek = getPreviousWeekHydrationAverage(context)
            val trend = currentWeek - previousWeek
            
            return AnalysisData(
                score = "${(currentWeek * 100).toInt()}%",
                trend = formatTrend(trend * 100),
                trendColor = if (trend >= 0) "success" else "warning"
            )
        }
        
        suspend fun getHabitsAnalysis(context: Context): AnalysisData {
            val habitsData = getWeeklyHabitsData(context)
            val currentWeek = habitsData.average()
            val previousWeek = getPreviousWeekHabitsAverage(context)
            val trend = currentWeek - previousWeek
            
            return AnalysisData(
                score = "${(currentWeek * 100).toInt()}%",
                trend = formatTrend(trend * 100),
                trendColor = if (trend >= 0) "success" else "warning"
            )
        }
        
        suspend fun getSleepAnalysis(context: Context): AnalysisData {
            val sleepData = getWeeklySleepData(context)
            val currentWeek = sleepData.average()
            val previousWeek = getPreviousWeekSleepAverage(context)
            val trend = currentWeek - previousWeek
            
            return AnalysisData(
                score = "${String.format("%.1f", currentWeek)}h",
                trend = formatTrend(trend),
                trendColor = if (trend >= 0) "success" else "warning"
            )
        }
        
        suspend fun getOverallWellnessScore(context: Context): String {
            return try {
                val moodAnalysis = getMoodAnalysis(context)
                val hydrationAnalysis = getHydrationAnalysis(context)
                val habitsAnalysis = getHabitsAnalysis(context)
                val sleepAnalysis = getSleepAnalysis(context)
                
                val moodScore = moodAnalysis.score.toDoubleOrNull() ?: 0.0
                val hydrationScore = hydrationAnalysis.score.replace("%", "").toDoubleOrNull() ?: 0.0
                val habitsScore = habitsAnalysis.score.replace("%", "").toDoubleOrNull() ?: 0.0
                val sleepScore = (sleepAnalysis.score.replace("h", "").toDoubleOrNull() ?: 0.0) * 10 // Convert to 0-100 scale
                
                // Calculate weighted average (all metrics equally weighted)
                val overallScore = ((moodScore + hydrationScore + habitsScore + sleepScore) / 4).toInt()
                "${minOf(overallScore, 100)}/100"
            } catch (e: Exception) {
                e.printStackTrace()
                // Return sample score
                "75/100"
            }
        }
        
        private suspend fun getWeeklyMoodData(context: Context): List<Double> {
            val moodData = mutableListOf<Double>()
            val calendar = Calendar.getInstance()
            
            for (i in 6 downTo 0) {
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                val date = calendar.time
                
                val moods = MoodDataManager.getMoodEntriesForDate(context, date)
                val averageMood = if (moods.isNotEmpty()) {
                    moods.map { getMoodScore(it) }.average()
                } else {
                    generateSampleMoodForDay(i)
                }
                
                moodData.add(averageMood)
            }
            
            return moodData
        }
        
        private suspend fun getPreviousWeekMoodAverage(context: Context): Double {
            val moodData = mutableListOf<Double>()
            val calendar = Calendar.getInstance()
            
            for (i in 13 downTo 7) {
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                val date = calendar.time
                
                val moods = MoodDataManager.getMoodEntriesForDate(context, date)
                val averageMood = if (moods.isNotEmpty()) {
                    moods.map { getMoodScore(it) }.average()
                } else {
                    generateSampleMoodForDay(i)
                }
                
                moodData.add(averageMood)
            }
            
            return moodData.average()
        }
        
        private suspend fun getWeeklyHydrationData(context: Context): List<Double> {
            val hydrationData = mutableListOf<Double>()
            val calendar = Calendar.getInstance()
            
            for (i in 6 downTo 0) {
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                val date = calendar.time
                
                val hydration = getDailyHydrationPercentage(context, date)
                hydrationData.add(hydration)
            }
            
            return hydrationData
        }
        
        private suspend fun getPreviousWeekHydrationAverage(context: Context): Double {
            val hydrationData = mutableListOf<Double>()
            val calendar = Calendar.getInstance()
            
            for (i in 13 downTo 7) {
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                val date = calendar.time
                
                val hydration = getDailyHydrationPercentage(context, date)
                hydrationData.add(hydration)
            }
            
            return hydrationData.average()
        }
        
        private suspend fun getWeeklyHabitsData(context: Context): List<Double> {
            val habitsData = mutableListOf<Double>()
            val calendar = Calendar.getInstance()
            
            for (i in 6 downTo 0) {
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                val date = calendar.time
                
                val habits = getDailyHabitsPercentage(context, date)
                habitsData.add(habits)
            }
            
            return habitsData
        }
        
        private suspend fun getPreviousWeekHabitsAverage(context: Context): Double {
            val habitsData = mutableListOf<Double>()
            val calendar = Calendar.getInstance()
            
            for (i in 13 downTo 7) {
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                val date = calendar.time
                
                val habits = getDailyHabitsPercentage(context, date)
                habitsData.add(habits)
            }
            
            return habitsData.average()
        }
        
        private fun getWeeklySleepData(context: Context): List<Double> {
            val sleepData = mutableListOf<Double>()
            val calendar = Calendar.getInstance()
            
            for (i in 6 downTo 0) {
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                val date = calendar.time
                
                val sleep = getDailySleepHours(context, date)
                sleepData.add(sleep)
            }
            
            return sleepData
        }
        
        private fun getPreviousWeekSleepAverage(context: Context): Double {
            val sleepData = mutableListOf<Double>()
            val calendar = Calendar.getInstance()
            
            for (i in 13 downTo 7) {
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                val date = calendar.time
                
                val sleep = getDailySleepHours(context, date)
                sleepData.add(sleep)
            }
            
            return sleepData.average()
        }
        
        private suspend fun getDailyHydrationPercentage(context: Context, date: Date): Double {
            val hydrationDao = com.example.mindwell.database.MindWellDatabase.getInstance(context).hydrationEntryDao()
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val dateString = dateFormat.format(date)
            
            val hydrationEntries = hydrationDao.getHydrationEntriesForDate(dateString)
            val currentGlasses = hydrationEntries.sumOf { it.waterCount }
            val goalGlasses = 8 // Default goal
            
            return if (goalGlasses > 0) {
                minOf(currentGlasses.toDouble() / goalGlasses, 1.0)
            } else {
                0.0
            }
        }
        
        private suspend fun getDailyHabitsPercentage(context: Context, date: Date): Double {
            val habitDao = com.example.mindwell.database.MindWellDatabase.getInstance(context).habitDao()
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val dateString = dateFormat.format(date)
            
            val habits = habitDao.getHabitsForDate(dateString)
            if (habits.isEmpty()) return 0.0
            
            val completedHabits = habits.count { it.isCompleted }
            return completedHabits.toDouble() / habits.size
        }
        
        private fun getDailySleepHours(context: Context, date: Date): Double {
            // Generate sample sleep data for demonstration
            val sampleSleep = listOf(7.5, 8.0, 7.2, 6.8, 7.8, 8.2, 7.4)
            val dayOfWeek = Calendar.getInstance().apply { time = date }.get(Calendar.DAY_OF_WEEK)
            return sampleSleep[(dayOfWeek - 1) % sampleSleep.size]
        }
        
        private fun getMoodScore(moodEntry: MoodEntry): Double {
            return moodEntry.moodValue.toDouble()
        }
        
        private fun generateSampleMoodForDay(daysAgo: Int): Double {
            val sampleMoods = listOf(3.5, 3.2, 3.8, 2.9, 3.1, 2.7, 3.6)
            return if (daysAgo < sampleMoods.size) sampleMoods[daysAgo] else 3.0
        }
        
        private fun formatTrend(trend: Double): String {
            val sign = if (trend >= 0) "↗" else "↘"
            val value = String.format("%.1f", kotlin.math.abs(trend))
            return "$sign $value"
        }
    }
    
    data class AnalysisData(
        val score: String,
        val trend: String,
        val trendColor: String
    )
}
