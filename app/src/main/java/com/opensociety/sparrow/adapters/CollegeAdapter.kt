package com.opensociety.sparrow.adapters

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.opensociety.sparrow.collegename.College

class CollegeAdapter(
    private val colleges: List<College>,
    private val context: Context,
    private val onItemClick: (College) -> Unit
) : RecyclerView.Adapter<CollegeAdapter.CollegeViewHolder>() {
    private var selectedPosition: Int = RecyclerView.NO_POSITION
    private var selectedCollege: College? = null

    fun getSelectedCollege(): College? = selectedCollege

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CollegeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return CollegeViewHolder(view)
    }

    override fun onBindViewHolder(holder: CollegeViewHolder, position: Int) {
        val college = colleges[position]
        holder.bind(college, position == selectedPosition)
    }

    override fun getItemCount(): Int = colleges.size

    inner class CollegeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textView: TextView = itemView.findViewById(android.R.id.text1)

        fun bind(college: College, isSelected: Boolean) {
            textView.text = college.name

            // Set padding and text appearance
            textView.setPadding(20, 10, 20, 10)
            textView.setTextColor(Color.BLACK)
            textView.textSize = 16f

            // Set a rounded background
            val background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 50f // Adjust for desired roundness
                setColor(if (isSelected) Color.parseColor("#CAE9F5") else Color.parseColor("#F0F8FF"))
            }
            textView.background = background

            // Apply margins to the item
            val params = itemView.layoutParams as ViewGroup.MarginLayoutParams
            params.setMargins(16, 8, 16, 8) // left, top, right, bottom margins in dp
            itemView.layoutParams = params


            itemView.setOnClickListener {
                val previousPosition = selectedPosition
                selectedPosition = bindingAdapterPosition
                selectedCollege = college

// Log the previous and selected position and college
                Log.d("CollegeAdapter", "Item clicked. Previous position: $previousPosition, New position: $selectedPosition")
                Log.d("CollegeAdapter", "Selected college: ${selectedCollege?.name}, ID: ${selectedCollege?.id}")
                Toast.makeText(context, "Click Next Button", Toast.LENGTH_SHORT).show()
                // Notify the adapter to refresh previous and new selections
                notifyItemChanged(previousPosition)
                notifyItemChanged(selectedPosition)

                onItemClick(college)

            }
        }
    }
}

