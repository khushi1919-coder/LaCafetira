package com.example.lacafeteriaa

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper

class CartAdapter(
    private var cartItems: MutableList<CartItem>,
    private val databaseHelper: DatabaseHelper,
    private val onQuantityChanged: (Double) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    fun updateCartItems(newItems: MutableList<CartItem>) {
        cartItems.clear()
        cartItems.addAll(newItems)
        notifyDataSetChanged()
    }

    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.tvItemName)
        val price: TextView = itemView.findViewById(R.id.tvPrice)
        val quantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val btnIncrease: ImageView = itemView.findViewById(R.id.btnIncrease)
        val btnDecrease: ImageView = itemView.findViewById(R.id.btnDecrease)
        val toppings: TextView = itemView.findViewById(R.id.tvCustomizations)
        val toppingsLayout: LinearLayout = itemView.findViewById(R.id.customizationLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartItems[position]

        // ✅ Correct price calculation
        val toppingsTotal = getToppingsTotalPrice(item.toppings)
        val itemBaseTotal = item.price + toppingsTotal
        val totalItemPrice = itemBaseTotal * item.quantity

        holder.name.text = item.name
        holder.price.text = "₹ %.2f".format(totalItemPrice)
        holder.quantity.text = item.quantity.toString()

        if (item.toppings.isNotEmpty()) {
            holder.toppingsLayout.visibility = View.VISIBLE
            holder.toppings.text = item.toppings.joinToString(", ")
        } else {
            holder.toppingsLayout.visibility = View.GONE
        }

        holder.btnIncrease.setOnClickListener {
            item.quantity++
            updateCartItem(holder, item, position)
        }

        holder.btnDecrease.setOnClickListener {
            if (item.quantity > 1) {
                item.quantity--
                updateCartItem(holder, item, position)
            } else {
                removeCartItem(position, item)
            }
        }
    }

    override fun getItemCount(): Int = cartItems.size

    private fun updateCartItem(holder: CartViewHolder, item: CartItem, position: Int) {
        databaseHelper.updateCartItemQuantity(item.name, item.quantity) // ✅ Update DB
        notifyItemChanged(position)
        onQuantityChanged(getTotalCartPrice()) // ✅ Update total price
    }

    private fun removeCartItem(position: Int, item: CartItem) {
        databaseHelper.removeFromCart(item.name) // ✅ Remove from DB
        cartItems.removeAt(position)
        notifyItemRemoved(position)

        if (cartItems.isEmpty()) {
            databaseHelper.clearCart() // ✅ Clear entire cart in DB
            onQuantityChanged(0.0) // Notify fragment to update UI
        } else {
            onQuantityChanged(getTotalCartPrice()) // Update total price if cart still has items
        }
    }

    private fun getTotalCartPrice(): Double {
        return cartItems.sumOf { item ->
            val toppingsTotal = getToppingsTotalPrice(item.toppings)
            (item.price + toppingsTotal) * item.quantity
        }
    }

    private fun getToppingsTotalPrice(toppings: List<String>): Double {
        return toppings.sumOf { databaseHelper.getToppingPrice(it) ?: 0.0 }
    }
}
