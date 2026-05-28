package com.example.lacafeteriaa

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.telephony.SmsManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.lacafeteriaa.database.DatabaseHelper
import com.example.lacafeteriaa.databinding.FragmentSeatBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SeatFragment : Fragment() {

    private var _binding: FragmentSeatBinding? = null
    private val binding get() = _binding!!

    private lateinit var seatAdapter: SeatAdapter
    private val seatList = mutableListOf<DatabaseHelper.Seat>()
    private var selectedSeat: DatabaseHelper.Seat? = null

    private val calendar = Calendar.getInstance()

    private lateinit var db: DatabaseHelper
    private lateinit var userEmail: String

    companion object {
        private const val SMS_PERMISSION_CODE = 1001
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSeatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = DatabaseHelper.getInstance(requireContext())

        // ✅ Get logged-in user email from SharedPreferences
        val prefs = requireContext().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        userEmail = prefs.getString("email", "") ?: ""

        setupGuestsSpinner()
        setupSeats()

        // 📅 Date Picker
        binding.layoutDatePicker.setOnClickListener {
            val datePicker = DatePickerDialog(
                requireContext(),
                R.style.DatePickerDialogTheme,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                    binding.tvSelectedDate.text = dateFormat.format(calendar.time)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.datePicker.minDate = System.currentTimeMillis()
            datePicker.show()
        }

        // ⏰ Time Picker
        binding.layoutTimePicker.setOnClickListener {
            val timePicker = TimePickerDialog(
                requireContext(),
                R.style.TimePickerDialogTheme,
                { _, hourOfDay, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    calendar.set(Calendar.MINUTE, minute)

                    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    binding.tvSelectedTime.text = timeFormat.format(calendar.time)
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
            )
            timePicker.show()
        }

        // ✅ Book button
        binding.btnBookTable.setOnClickListener {
            val seat = selectedSeat ?: return@setOnClickListener

            val date = binding.tvSelectedDate.text.toString()
            val time = binding.tvSelectedTime.text.toString()

            if (userEmail.isEmpty()) {
                Toast.makeText(requireContext(), "User not logged in!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val success = db.bookTable(
                tableNumber = seat.number, // now only int
                date = date,
                time = time,
                userEmail = userEmail
            )

            if (success) {
                seat.status = DatabaseHelper.SeatStatus.BOOKED
                seatAdapter.notifyDataSetChanged()
                binding.tvSelectedTable.text = getString(R.string.table_booked, seat.number)
                binding.btnBookTable.isEnabled = false

                // show popup + SMS
                showBookingPopup(seat)
            } else {
                Toast.makeText(requireContext(), "Booking failed. Try again.", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    private fun setupGuestsSpinner() {
        val guests = (1..10).map { "$it Guest${if (it > 1) "s" else ""}" }
        val adapter = ArrayAdapter(
            requireContext(),
            R.layout.spinner_item,
            guests
        )
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        binding.spinnerGuestCount.adapter = adapter
    }

    private fun setupSeats() {
        seatList.clear()
        for (i in 1..12) {
            seatList.add(DatabaseHelper.Seat(i)) // ✅ Only numbers
        }

        seatAdapter = SeatAdapter(requireContext(), seatList) { seat ->
            selectedSeat = seat
            binding.tvSelectedTable.text = getString(R.string.table_selected, seat.number)
            binding.tvSelectedTable.text = getString(R.string.table_booked, seat.number)
            binding.btnBookTable.isEnabled = true
        }

        binding.rvSeatingLayout.layoutManager = GridLayoutManager(requireContext(), 3)
        binding.rvSeatingLayout.adapter = seatAdapter
    }

    /**
     * ✅ Show booking popup + send SMS
     */
    private fun showBookingPopup(seat: DatabaseHelper.Seat) {
        val user = db.getUserDetails(userEmail)
        val date = binding.tvSelectedDate.text.toString()
        val time = binding.tvSelectedTime.text.toString()

        val message = if (user != null) {
            """
            ✅ Booking Successful

            Table Number: ${seat.number}
            Name: ${user.name}
            Username: ${user.username}
            Phone: ${user.phone}
            Email: ${user.email}
            Date: $date
            Time: $time
            """.trimIndent()
        } else {
            """
            ⚠️ User not found (please login again)

            Table Number: ${seat.number}
            Date: $date
            Time: $time
            """.trimIndent()
        }

        // Show popup
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Booking Details")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()

        // Send SMS if user found
        if (user != null && !user.phone.isNullOrEmpty()) {
            val smsText = "Your table booking is confirmed!\n" +
                    "Table: ${seat.number}\nDate: $date\nTime: $time\nThank you!"
            sendSMS(user.phone, smsText)
        }
    }

    /**
     * ✅ Send SMS using SmsManager
     */
    private fun sendSMS(phoneNumber: String, message: String) {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.SEND_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Request permission if not granted
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.SEND_SMS),
                SMS_PERMISSION_CODE
            )
        } else {
            try {
                val smsManager = SmsManager.getDefault()
                smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
