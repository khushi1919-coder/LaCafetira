package com.example.lacafeteriaa

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper

class ToppingsAdapter(private val toppingsList: List<DatabaseHelper.Topping>) :
    RecyclerView.Adapter<ToppingsAdapter.ToppingViewHolder>() {

    private val selectedToppings = mutableListOf<DatabaseHelper.Topping>()

    inner class ToppingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvToppingName: TextView = itemView.findViewById(R.id.tvToppingName)
        val tvToppingPrice: TextView = itemView.findViewById(R.id.tvToppingPrice)
        val checkBoxTopping: CheckBox = itemView.findViewById(R.id.checkboxTopping)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ToppingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.topping_item, parent, false)
        return ToppingViewHolder(view)
    }

    override fun onBindViewHolder(holder: ToppingViewHolder, position: Int) {
        val topping = toppingsList[position]
        holder.tvToppingName.text = topping.name
        holder.tvToppingPrice.text = "₹${topping.price}"

        holder.checkBoxTopping.setOnCheckedChangeListener(null) // Prevent multiple triggers
        holder.checkBoxTopping.isChecked = selectedToppings.contains(topping)

        holder.checkBoxTopping.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (!selectedToppings.contains(topping)) { // Ensure no duplicates
                    selectedToppings.add(topping)
                }
            } else {
                selectedToppings.remove(topping)
            }
        }
    }

    override fun getItemCount(): Int = toppingsList.size

    // Method to get selected toppings
    fun getSelectedToppings(): List<DatabaseHelper.Topping> = selectedToppings
}
