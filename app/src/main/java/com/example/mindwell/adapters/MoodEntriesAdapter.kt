package com.example.mindwell.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mindwell.R
import com.example.mindwell.models.MoodEntry

class MoodEntriesAdapter(
    private val moodEntries: List<MoodEntry>,
    private val onMoodEntryClick: (MoodEntry) -> Unit = {},
    private val onMoodEntryLongClick: (MoodEntry) -> Unit = {}
) : RecyclerView.Adapter<MoodEntriesAdapter.MoodEntryViewHolder>() {

    class MoodEntryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val moodEmoji: TextView = itemView.findViewById(R.id.mood_emoji)
        val moodName: TextView = itemView.findViewById(R.id.mood_name)
        val moodDate: TextView = itemView.findViewById(R.id.mood_date)
        val moodNote: TextView = itemView.findViewById(R.id.mood_note)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodEntryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_entry, parent, false)
        return MoodEntryViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodEntryViewHolder, position: Int) {
        val moodEntry = moodEntries[position]
        
        holder.moodEmoji.text = moodEntry.emoji
        holder.moodName.text = moodEntry.moodName
        holder.moodDate.text = moodEntry.date
        holder.moodNote.text = moodEntry.note
        
        // Hide note if empty
        if (moodEntry.note.isEmpty()) {
            holder.moodNote.visibility = View.GONE
        } else {
            holder.moodNote.visibility = View.VISIBLE
        }
        
        // Set click listeners
        holder.itemView.setOnClickListener {
            onMoodEntryClick(moodEntry)
        }
        
        holder.itemView.setOnLongClickListener {
            onMoodEntryLongClick(moodEntry)
            true
        }
    }

    override fun getItemCount() = moodEntries.size
}


