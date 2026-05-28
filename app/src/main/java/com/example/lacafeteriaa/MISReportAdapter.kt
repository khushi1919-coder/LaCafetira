package com.example.lacafeteriaa

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper

class MISReportAdapter (private val orders: List<DatabaseHelper.Order>) : RecyclerView.Adapter<MISReportAdapter.MISViewHolder>() {

    class MISViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val userName: TextView = view.findViewById(R.id.tvUserName)
        val userEmail: TextView = view.findViewById(R.id.tvUserEmail)
        val items: TextView = view.findViewById(R.id.tvItems)
        val totalPrice: TextView = view.findViewById(R.id.tvTotalPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MISViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mis_report, parent, false)
        return MISViewHolder(view)
    }

    override fun onBindViewHolder(holder: MISViewHolder, position: Int) {
        val order = orders[position]
        holder.userName.text = order.userName
        holder.userEmail.text = order.userEmail
        holder.items.text = order.items
        holder.totalPrice.text = "₹${order.totalPrice}"
    }

    override fun getItemCount(): Int = orders.size
}