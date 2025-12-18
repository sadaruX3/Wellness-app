package com.example.mindwell.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.mindwell.R
import com.google.android.material.card.MaterialCardView

class IconPickerAdapter(
    private val icons: List<IconItem>,
    private val onIconSelected: (IconItem) -> Unit
) : RecyclerView.Adapter<IconPickerAdapter.IconViewHolder>() {

    private var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IconViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_icon_picker, parent, false)
        return IconViewHolder(view)
    }

    override fun onBindViewHolder(holder: IconViewHolder, position: Int) {
        val icon = icons[position]
        holder.bind(icon, position == selectedPosition)
    }

    override fun getItemCount(): Int = icons.size

    inner class IconViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val iconCard: MaterialCardView = itemView.findViewById(R.id.icon_card)
        private val iconImage: ImageView = itemView.findViewById(R.id.icon_image)

        fun bind(icon: IconItem, isSelected: Boolean) {
            iconImage.setImageResource(icon.drawableRes)
            
            if (isSelected) {
                iconCard.setCardBackgroundColor(itemView.context.getColor(R.color.primary_green))
                iconCard.strokeColor = itemView.context.getColor(R.color.primary_green)
            } else {
                iconCard.setCardBackgroundColor(itemView.context.getColor(R.color.background_white))
                iconCard.strokeColor = itemView.context.getColor(R.color.primary_light)
            }

            itemView.setOnClickListener {
                val previousSelected = selectedPosition
                selectedPosition = adapterPosition
                
                if (previousSelected != -1) {
                    notifyItemChanged(previousSelected)
                }
                notifyItemChanged(selectedPosition)
                
                onIconSelected(icon)
            }
        }
    }

    data class IconItem(
        val name: String,
        val drawableRes: Int
    )
}
