package com.example.mindwell.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import com.example.mindwell.R

class SimpleChartHelper {
    
    companion object {
        fun createMoodChartView(context: Context, moodData: List<Double>): View {
            return object : View(context) {
                private val paint = Paint().apply {
                    isAntiAlias = true
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                    color = context.getColor(R.color.primary_green)
                }
                
                private val fillPaint = Paint().apply {
                    isAntiAlias = true
                    style = Paint.Style.FILL
                    color = context.getColor(R.color.primary_light)
                    alpha = 100
                }
                
                private val pointPaint = Paint().apply {
                    isAntiAlias = true
                    style = Paint.Style.FILL
                    color = context.getColor(R.color.primary_green)
                }
                
                private val textPaint = Paint().apply {
                    isAntiAlias = true
                    textSize = 32f
                    color = context.getColor(R.color.text_primary)
                    textAlign = Paint.Align.CENTER
                }
                
                override fun onDraw(canvas: Canvas) {
                    super.onDraw(canvas)
                    
                    val width = width.toFloat()
                    val height = height.toFloat()
                    val padding = 40f
                    val chartWidth = width - 2 * padding
                    val chartHeight = height - 2 * padding
                    
                    // Draw grid lines
                    val gridPaint = Paint().apply {
                        color = context.getColor(R.color.primary_light)
                        strokeWidth = 2f
                    }
                    
                    for (i in 0..6) {
                        val y = padding + (chartHeight * i / 6)
                        canvas.drawLine(padding, y, width - padding, y, gridPaint)
                    }
                    
                    // Draw mood line
                    if (moodData.isNotEmpty()) {
                        val path = Path()
                        val fillPath = Path()
                        
                        val stepX = chartWidth / (moodData.size - 1)
                        
                        for (i in moodData.indices) {
                            val x = padding + i * stepX
                            val y = padding + chartHeight - (moodData[i].toFloat() / 6.0f * chartHeight)
                            
                            if (i == 0) {
                                path.moveTo(x, y)
                                fillPath.moveTo(x, padding + chartHeight)
                                fillPath.lineTo(x, y)
                            } else {
                                path.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                        }
                        
                        fillPath.lineTo(width - padding, padding + chartHeight)
                        fillPath.close()
                        
                        // Draw filled area
                        canvas.drawPath(fillPath, fillPaint)
                        
                        // Draw line
                        canvas.drawPath(path, paint)
                        
                        // Draw data points
                        for (i in moodData.indices) {
                            val x = padding + i * stepX
                            val y = padding + chartHeight - (moodData[i].toFloat() / 6.0f * chartHeight)
                            
                            canvas.drawCircle(x, y, 8f, pointPaint)
                            
                            // Draw value above point
                            canvas.drawText(
                                String.format("%.1f", moodData[i]),
                                x,
                                y - 15f,
                                textPaint
                            )
                        }
                    }
                }
            }
        }
        
        suspend fun getWeeklyMoodData(context: Context): List<Double> {
            val moodData = mutableListOf<Double>()
            val calendar = java.util.Calendar.getInstance()
            
            // Get mood data for the past 7 days
            for (i in 6 downTo 0) {
                calendar.time = java.util.Date()
                calendar.add(java.util.Calendar.DAY_OF_YEAR, -i)
                val date = calendar.time
                
                val moods = MoodDataManager.getMoodEntriesForDate(context, date)
                val averageMood = if (moods.isNotEmpty()) {
                    moods.map { getMoodScore(it) }.average()
                } else {
                    // Generate sample data for demonstration
                    generateSampleMoodForDay(i)
                }
                
                moodData.add(averageMood)
            }
            
            return moodData
        }
        
        private fun generateSampleMoodForDay(daysAgo: Int): Double {
            // Generate realistic mood variations for the past week
            val sampleMoods = listOf(3.0, 3.0, 3.0, 2.0, 2.0, 2.8, 3.3)
            return if (daysAgo < sampleMoods.size) sampleMoods[daysAgo] else 3.0
        }
        
        private fun getMoodScore(moodEntry: com.example.mindwell.models.MoodEntry): Double {
            // Convert mood emoji to numeric score
            return when (moodEntry.emoji) {
                "😢" -> 1.0
                "😔" -> 2.0
                "😐" -> 3.0
                "🙂" -> 4.0
                "😊" -> 5.0
                else -> 3.0 // Default neutral mood
            }
        }
        
        suspend fun getWeeklyAverage(context: Context): Double {
            val moodData = getWeeklyMoodData(context)
            return moodData.average()
        }
        
        suspend fun getWeeklyEntriesCount(context: Context): Int {
            val calendar = java.util.Calendar.getInstance()
            var totalEntries = 0
            
            for (i in 6 downTo 0) {
                calendar.time = java.util.Date()
                calendar.add(java.util.Calendar.DAY_OF_YEAR, -i)
                val date = calendar.time
                val moods = MoodDataManager.getMoodEntriesForDate(context, date)
                totalEntries += moods.size
            }
            
            // Return sample count if no real data exists
            return if (totalEntries > 0) totalEntries else 14
        }
    }
}
