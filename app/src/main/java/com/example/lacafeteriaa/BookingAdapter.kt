package com.example.lacafeteriaa

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper


class BookingAdapter(
    private val bookingList: List<DatabaseHelper.Booking>
) : RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

    // ViewHolder: maps to item_booking.xml views
    inner class BookingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTable: TextView = itemView.findViewById(R.id.tvTable)
        val tvUser: TextView = itemView.findViewById(R.id.tvUser)
        val tvEmail: TextView = itemView.findViewById(R.id.tvEmail)
        val tvPhone: TextView = itemView.findViewById(R.id.tvPhone)
        val tvDateTime: TextView = itemView.findViewById(R.id.tvDateTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = bookingList[position]

        holder.tvTable.text = "Table: ${booking.tableNumber}"
        holder.tvUser.text = "Name: ${booking.userName}"
        holder.tvEmail.text = "Email: ${booking.userEmail}"
        holder.tvPhone.text = "Phone: ${booking.userPhone}"
        holder.tvDateTime.text = "Date: ${booking.date} | Time: ${booking.time}"
    }

    override fun getItemCount(): Int = bookingList.size
}