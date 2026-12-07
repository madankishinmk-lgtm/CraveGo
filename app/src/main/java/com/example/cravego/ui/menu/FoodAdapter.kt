package com.example.cravego.ui.menu

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cravego.R
import com.example.cravego.data.local.FoodEntity
import com.example.cravego.util.CurrencyUtils
import com.google.android.material.button.MaterialButton

class FoodAdapter(
    private var foods: List<FoodEntity>,
    private val isCardLayout: Boolean = false,
    private val onItemClick: (FoodEntity) -> Unit,
    private val onAddToCartClick: (FoodEntity) -> Unit
) : RecyclerView.Adapter<FoodAdapter.FoodViewHolder>() {

    class FoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgFood: ImageView = itemView.findViewById(R.id.imgFood)
        val tvFoodName: TextView = itemView.findViewById(R.id.tvFoodName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val tvRating: TextView = itemView.findViewById(R.id.tvRating)
        val tvCategory: TextView? = itemView.findViewById(R.id.tvCategory)
        val tvDescription: TextView? = itemView.findViewById(R.id.tvDescription)
        val btnAddToCart: MaterialButton = itemView.findViewById(R.id.btnAddToCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val layoutRes = if (isCardLayout) R.layout.item_food_card else R.layout.item_food_row
        val view = LayoutInflater.from(parent.context).inflate(layoutRes, parent, false)
        return FoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        val food = foods[position]
        val context = holder.itemView.context

        holder.tvFoodName.text = food.name
        holder.tvPrice.text = CurrencyUtils.formatRupiah(food.price)
        holder.tvRating.text = food.rating.toString()
        holder.tvCategory?.text = food.category
        holder.tvDescription?.text = food.description

        // Dynamic image resource lookup
        val imageResId = context.resources.getIdentifier(food.imageResName, "drawable", context.packageName)
        if (imageResId != 0) {
            holder.imgFood.setImageResource(imageResId)
        } else {
            holder.imgFood.setImageResource(R.drawable.ic_food_chicken_rice)
        }

        holder.itemView.setOnClickListener { onItemClick(food) }
        holder.btnAddToCart.setOnClickListener { onAddToCartClick(food) }
    }

    override fun getItemCount(): Int = foods.size

    fun updateFoods(newFoods: List<FoodEntity>) {
        this.foods = newFoods
        notifyDataSetChanged()
    }
}
