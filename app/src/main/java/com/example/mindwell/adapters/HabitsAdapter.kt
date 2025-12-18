package com.example.mindwell.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mindwell.R
import com.example.mindwell.database.entities.Habit
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class HabitsAdapter(
    private val habits: List<Habit>,
    private val onHabitAction: (Habit, String) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.bind(habit)
    }

    override fun getItemCount(): Int = habits.size

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val habitCard: MaterialCardView = itemView.findViewById(R.id.habit_card)
        private val habitIcon: TextView = itemView.findViewById(R.id.habit_icon)
        private val habitName: TextView = itemView.findViewById(R.id.habit_name)
        private val habitDescription: TextView = itemView.findViewById(R.id.habit_description)
        private val habitStatus: TextView = itemView.findViewById(R.id.habit_status)
        private val checkButton: MaterialButton = itemView.findViewById(R.id.check_button)
        private val editButton: ImageView = itemView.findViewById(R.id.edit_habit_button)
        private val deleteButton: ImageView = itemView.findViewById(R.id.delete_habit_button)

        fun bind(habit: Habit) {
            habitName.text = habit.name
            habitDescription.text = habit.description
            
            // Set the habit icon (using emoji)
            habitIcon.text = habit.icon
            
            if (habit.isCompleted) {
                habitStatus.text = "✅ Completed"
                habitStatus.setTextColor(itemView.context.getColor(R.color.primary_green))
                checkButton.text = "Undo"
                checkButton.setBackgroundColor(itemView.context.getColor(R.color.primary_light))
                habitCard.setCardBackgroundColor(itemView.context.getColor(R.color.background_light))
            } else {
                habitStatus.text = "⏳ Pending"
                habitStatus.setTextColor(itemView.context.getColor(R.color.text_secondary))
                checkButton.text = "Complete"
                checkButton.setBackgroundColor(itemView.context.getColor(R.color.primary_green))
                habitCard.setCardBackgroundColor(itemView.context.getColor(R.color.background_white))
            }

            checkButton.setOnClickListener {
                onHabitAction(habit, "toggle")
            }

            editButton.setOnClickListener {
                onHabitAction(habit, "edit")
            }

            deleteButton.setOnClickListener {
                onHabitAction(habit, "delete")
            }
        }
    }
}
