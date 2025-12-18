package com.example.mindwell.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mindwell.R
import com.example.mindwell.models.CalendarDay
import java.util.*

class CalendarAdapter(
    private val calendarDays: MutableList<CalendarDay>,
    private val onDayClick: (CalendarDay) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.CalendarDayViewHolder>() {
    
    private var selectedPosition = -1

    class CalendarDayViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val dayNumber: TextView = itemView.findViewById(R.id.day_number)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarDayViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.calendar_day_cell, parent, false)
        return CalendarDayViewHolder(view)
    }

    override fun onBindViewHolder(holder: CalendarDayViewHolder, position: Int) {
        val day = calendarDays[position]
        
        if (day.isEmpty) {
            holder.dayNumber.visibility = View.INVISIBLE
            holder.dayNumber.text = ""
        } else {
            holder.dayNumber.visibility = View.VISIBLE
            holder.dayNumber.text = day.dayNumber.toString()
            
            // Set up click listener
            holder.dayNumber.setOnClickListener {
                // Update selection
                val previousSelected = selectedPosition
                selectedPosition = position
                
                // Notify changes
                if (previousSelected != -1) {
                    notifyItemChanged(previousSelected)
                }
                notifyItemChanged(selectedPosition)
                
                onDayClick(day)
            }
            
            // Update styling based on day properties and selection
            updateDayStyling(holder, day, position == selectedPosition)
        }
    }

    override fun getItemCount(): Int = calendarDays.size

    private fun updateDayStyling(holder: CalendarDayViewHolder, day: CalendarDay, isSelected: Boolean) {
        val context = holder.itemView.context
        
        if (isSelected) {
            // Highlighted selected date with circular background
            holder.dayNumber.setTextColor(context.getColor(R.color.primary_green))
            holder.dayNumber.typeface = android.graphics.Typeface.DEFAULT_BOLD
            holder.dayNumber.setBackgroundResource(R.drawable.circular_highlight_background)
        } else {
            // Regular styling
            holder.dayNumber.setTextColor(context.getColor(R.color.text_white))
            holder.dayNumber.setBackgroundResource(0) // Remove background
            
            // Make current month days bold, other days regular
            if (day.dayNumber <= 31 && day.dayNumber >= 1) {
                holder.dayNumber.typeface = android.graphics.Typeface.DEFAULT_BOLD
            } else {
                holder.dayNumber.typeface = android.graphics.Typeface.DEFAULT
            }
        }
    }
    
    fun setSelectedDate(date: Date) {
        val newSelectedPosition = calendarDays.indexOfFirst { 
            !it.isEmpty && isSameDay(it.date, date) 
        }
        
        if (newSelectedPosition != selectedPosition) {
            val previousSelected = selectedPosition
            selectedPosition = newSelectedPosition
            
            if (previousSelected != -1) {
                notifyItemChanged(previousSelected)
            }
            if (selectedPosition != -1) {
                notifyItemChanged(selectedPosition)
            }
        }
    }
    
    private fun isSameDay(date1: Date, date2: Date): Boolean {
        val cal1 = Calendar.getInstance()
        val cal2 = Calendar.getInstance()
        cal1.time = date1
        cal2.time = date2
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}
