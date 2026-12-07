package com.example.cravego.ui.menu

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.cravego.R

class CategoryAdapter(
    private val categories: List<String>,
    private val onCategoryClick: (String) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    private var selectedCategory: String = "All"

    inner class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCategoryName: TextView = itemView.findViewById(R.id.tvCategoryName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category_chip, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]
        holder.tvCategoryName.text = category

        if (category.equals(selectedCategory, ignoreCase = true)) {
            holder.tvCategoryName.setBackgroundResource(R.drawable.bg_chip_selected)
            holder.tvCategoryName.setTextColor(
                ContextCompat.getColor(holder.itemView.context, R.color.white)
            )
        } else {
            holder.tvCategoryName.setBackgroundResource(R.drawable.bg_chip_unselected)
            holder.tvCategoryName.setTextColor(
                ContextCompat.getColor(holder.itemView.context, R.color.text_primary)
            )
        }

        holder.itemView.setOnClickListener {
            val oldPos = categories.indexOfFirst { it.equals(selectedCategory, ignoreCase = true) }
            selectedCategory = category
            if (oldPos != -1) notifyItemChanged(oldPos)
            notifyItemChanged(position)
            onCategoryClick(category)
        }
    }

    override fun getItemCount(): Int = categories.size
}
