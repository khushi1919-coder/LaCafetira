package com.example.lacafeteriaa

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lacafeteriaa.database.DatabaseHelper
import com.example.lacafeteriaa.databinding.ActivityAdminSeatingBinding

class adminSeating : AppCompatActivity() {


    private lateinit var binding: ActivityAdminSeatingBinding
    private lateinit var db: DatabaseHelper
    private lateinit var adapter: BookingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // ✅ Inflate view binding once
        binding = ActivityAdminSeatingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ Initialize database
        db = DatabaseHelper.getInstance(this)

        // ✅ Fetch all bookings from DB
        val bookings = db.getAllBookings()

        // ✅ Setup RecyclerView
        binding.rvBookings.layoutManager = LinearLayoutManager(this)
        adapter = BookingAdapter(bookings)
        binding.rvBookings.adapter = adapter

        // ✅ Show total reservations
        binding.tvTotalReservations.text = "Total Reservations: ${bookings.size}"

        // ✅ Show last reserved table
        if (bookings.isNotEmpty()) {
            val last = bookings[0] // first row (DESC order)
            binding.tvLastReserved.text =
                "Last Reserved: Table ${last.tableNumber} by ${last.userName}"
        } else {
            binding.tvLastReserved.text = "No reservations yet"
        }
    }
}