package com.example.mindwell.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import com.example.mindwell.R
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.*

class MonthlyHabitsChartHelper {
    
    companion object {
        fun createMonthlyHabitsChartView(context: Context): View {
            return object : View(context) {
                private val paint = Paint().apply {
                    isAntiAlias = true
                    style = Paint.Style.STROKE
                    strokeWidth = 4f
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
                
                private val gridPaint = Paint().apply {
                    color = context.getColor(R.color.primary_light)
                    strokeWidth = 2f
                }
                
                private val textPaint = Paint().apply {
                    isAntiAlias = true
                    textSize = 24f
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
                    for (i in 0..4) {
                        val y = padding + (chartHeight * i / 4)
                        canvas.drawLine(padding, y, width - padding, y, gridPaint)
                    }
                    
                    // Draw monthly habits data
                    val habitsData = getMonthlyHabitsData(context)
                    
                    if (habitsData.isNotEmpty()) {
                        val path = Path()
                        val fillPath = Path()
                        
                        val stepX = chartWidth / (habitsData.size - 1)
                        
                        for (i in habitsData.indices) {
                            val x = padding + i * stepX
                            val y = padding + chartHeight - (habitsData[i] * chartHeight)
                            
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
                        for (i in habitsData.indices) {
                            val x = padding + i * stepX
                            val y = padding + chartHeight - (habitsData[i] * chartHeight)
                            
                            canvas.drawCircle(x, y, 6f, pointPaint)
                            
                            // Draw day labels
                            if (i % 3 == 0) { // Show every 3rd day
                                canvas.drawText(
                                    "${i + 1}",
                                    x,
                                    height - 10f,
                                    textPaint.apply { textSize = 20f }
                                )
                            }
                        }
                        
                        // Draw percentage labels on Y-axis
                        for (i in 0..4) {
                            val y = padding + chartHeight - (i * chartHeight / 4)
                            val percentage = (i * 25)
                            canvas.drawText(
                                "${percentage}%",
                                20f,
                                y + 8f,
                                textPaint.apply { textSize = 16f }
                            )
                        }
                    }
                }
            }
        }
        
        fun getMonthlyHabitsData(context: Context): List<Float> {
            val habitsData = mutableListOf<Float>()
            val calendar = Calendar.getInstance()
            
            // Get data for the last 30 days
            for (i in 29 downTo 0) {
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                val date = calendar.time
                
                val dailyPercentage = getDailyHabitsPercentage(context, date)
                habitsData.add(dailyPercentage.toFloat())
            }
            
            return habitsData
        }
        
        fun getMonthlyStats(context: Context): MonthlyStats {
            val habitsData = getMonthlyHabitsData(context)
            val averageCompletion = habitsData.average()
            
            val prefs = context.getSharedPreferences("HabitsPrefs", Context.MODE_PRIVATE)
            val habitsJson = prefs.getString("habits", "[]")
            
            var totalHabits = 0
            try {
                val habitsArray = JSONArray(habitsJson)
                totalHabits = habitsArray.length()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            
            return MonthlyStats(
                totalHabits = totalHabits,
                completionRate = (averageCompletion * 100).toInt(),
                averageDaily = String.format("%.1f", averageCompletion * 100)
            )
        }
        
        fun getHabitsBreakdown(context: Context): List<HabitBreakdown> {
            val prefs = context.getSharedPreferences("HabitsPrefs", Context.MODE_PRIVATE)
            val habitsJson = prefs.getString("habits", "[]")
            
            return try {
                val habitsArray = JSONArray(habitsJson)
                val breakdown = mutableListOf<HabitBreakdown>()
                
                for (i in 0 until habitsArray.length()) {
                    val habit = habitsArray.getJSONObject(i)
                    val name = habit.getString("name")
                    val isCompleted = habit.optBoolean("isCompleted", false)
                    val completionRate = if (isCompleted) 100 else 0 // Simplified for demo
                    
                    breakdown.add(
                        HabitBreakdown(
                            name = name,
                            completionRate = completionRate,
                            isCompleted = isCompleted
                        )
                    )
                }
                
                breakdown
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }
        
        private fun getDailyHabitsPercentage(context: Context, date: Date): Double {
            val prefs = context.getSharedPreferences("HabitsPrefs", Context.MODE_PRIVATE)
            val habitsJson = prefs.getString("habits", "[]")
            
            return try {
                val habitsArray = JSONArray(habitsJson)
                if (habitsArray.length() == 0) return 0.0
                
                var completedHabits = 0
                for (i in 0 until habitsArray.length()) {
                    val habit = habitsArray.getJSONObject(i)
                    val isCompleted = habit.optBoolean("isCompleted", false)
                    if (isCompleted) completedHabits++
                }
                
                completedHabits.toDouble() / habitsArray.length()
            } catch (e: Exception) {
                0.0
            }
        }
    }
    
    data class MonthlyStats(
        val totalHabits: Int,
        val completionRate: Int,
        val averageDaily: String
    )
    
    data class HabitBreakdown(
        val name: String,
        val completionRate: Int,
        val isCompleted: Boolean
    )
}
