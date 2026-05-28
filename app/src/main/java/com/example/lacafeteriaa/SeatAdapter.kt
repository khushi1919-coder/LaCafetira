package com.example.lacafeteriaa

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper
import com.example.lacafeteriaa.databinding.ItemTableSeatBinding

class SeatAdapter(
    private val context: Context,
    private val seats: MutableList<DatabaseHelper.Seat>,
    private val onSeatSelected: (DatabaseHelper.Seat) -> Unit
) : RecyclerView.Adapter<SeatAdapter.SeatViewHolder>() {

    inner class SeatViewHolder(private val binding: ItemTableSeatBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(seat: DatabaseHelper.Seat) {
            // Table Number
            binding.tvTableNumber.text = seat.number.toString()

            // Status Text
            binding.tvTableStatus.text = when (seat.status) {
                DatabaseHelper.SeatStatus.AVAILABLE -> context.getString(R.string.available)
                DatabaseHelper.SeatStatus.SELECTED -> context.getString(R.string.selected)
                DatabaseHelper.SeatStatus.BOOKED -> context.getString(R.string.booked)
            }

            // Background outline based on status
            val bgRes = when (seat.status) {
                DatabaseHelper.SeatStatus.AVAILABLE -> R.drawable.bg_table_default
                DatabaseHelper.SeatStatus.SELECTED -> R.drawable.bg_table_selected
                DatabaseHelper.SeatStatus.BOOKED -> R.drawable.bg_table_booked
            }
            binding.seatContainer.setBackgroundResource(bgRes)

            // Disable clicks if booked
            binding.root.isEnabled = seat.status != DatabaseHelper.SeatStatus.BOOKED

            // Handle Clicks
            binding.root.setOnClickListener {
                if (seat.status == DatabaseHelper.SeatStatus.AVAILABLE) {
                    clearSelections()
                    seat.status = DatabaseHelper.SeatStatus.SELECTED
                    onSeatSelected(seat)
                    notifyDataSetChanged()
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SeatViewHolder {
        val binding = ItemTableSeatBinding.inflate(LayoutInflater.from(context), parent, false)
        return SeatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SeatViewHolder, position: Int) {
        holder.bind(seats[position])
    }

    override fun getItemCount(): Int = seats.size

    private fun clearSelections() {
        for (seat in seats) {
            if (seat.status == DatabaseHelper.SeatStatus.SELECTED) {
                seat.status = DatabaseHelper.SeatStatus.AVAILABLE
            }
        }
    }
}
