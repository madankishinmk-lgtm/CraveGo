package com.example.cravego.ui.cart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cravego.R
import com.example.cravego.data.local.CartWithFood
import com.example.cravego.util.CurrencyUtils

class CartAdapter(
    private var cartItems: List<CartWithFood>,
    private val onQuantityChanged: (CartWithFood, Int) -> Unit,
    private val onRemoveClick: (CartWithFood) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgFood: ImageView = itemView.findViewById(R.id.imgFood)
        val tvFoodName: TextView = itemView.findViewById(R.id.tvFoodName)
        val tvUnitPrice: TextView = itemView.findViewById(R.id.tvUnitPrice)
        val tvItemSubtotal: TextView = itemView.findViewById(R.id.tvItemSubtotal)
        val tvInstructions: TextView = itemView.findViewById(R.id.tvInstructions)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val btnMinus: ImageButton = itemView.findViewById(R.id.btnMinus)
        val btnPlus: ImageButton = itemView.findViewById(R.id.btnPlus)
        val btnRemove: ImageView = itemView.findViewById(R.id.btnRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartItems[position]
        val context = holder.itemView.context
        val subtotal = item.food.price * item.cartItem.quantity

        holder.tvFoodName.text = item.food.name
        holder.tvUnitPrice.text = "${CurrencyUtils.formatRupiah(item.food.price)} / item"
        holder.tvItemSubtotal.text = "Subtotal: ${CurrencyUtils.formatRupiah(subtotal)}"
        holder.tvQuantity.text = item.cartItem.quantity.toString()

        if (item.cartItem.specialInstructions.isNotBlank()) {
            holder.tvInstructions.visibility = View.VISIBLE
            holder.tvInstructions.text = "Note: ${item.cartItem.specialInstructions}"
        } else {
            holder.tvInstructions.visibility = View.GONE
        }

        val imageResId = context.resources.getIdentifier(item.food.imageResName, "drawable", context.packageName)
        if (imageResId != 0) {
            holder.imgFood.setImageResource(imageResId)
        } else {
            holder.imgFood.setImageResource(R.drawable.ic_food_chicken_rice)
        }

        holder.btnMinus.setOnClickListener {
            onQuantityChanged(item, item.cartItem.quantity - 1)
        }
        holder.btnPlus.setOnClickListener {
            onQuantityChanged(item, item.cartItem.quantity + 1)
        }
        holder.btnRemove.setOnClickListener {
            onRemoveClick(item)
        }
    }

    override fun getItemCount(): Int = cartItems.size

    fun updateCartItems(newItems: List<CartWithFood>) {
        this.cartItems = newItems
        notifyDataSetChanged()
    }
}
