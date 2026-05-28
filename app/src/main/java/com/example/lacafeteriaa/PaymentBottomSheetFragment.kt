package com.example.lacafeteriaa

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.DialogFragment
import com.example.lacafeteriaa.database.DatabaseHelper
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.text.DecimalFormat

class PaymentBottomSheetFragment : BottomSheetDialogFragment() {

    private lateinit var textViewSubtotal: TextView
    private lateinit var textViewGST: TextView
    private lateinit var textViewGrandTotal: TextView
    private lateinit var textViewItems: TextView
    private lateinit var btnProceed: Button
    private lateinit var rbGpay: RadioButton
    private lateinit var rbCash: RadioButton
    private lateinit var databaseHelper: DatabaseHelper

    private var grandTotal: Double = 0.0
    private var userName: String = ""
    private var userEmail: String = ""
    private var formattedItemsDetails: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_payment_bottom_sheet, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        textViewSubtotal = view.findViewById(R.id.tvSubtotal)
        textViewGST = view.findViewById(R.id.tvGST)
        textViewGrandTotal = view.findViewById(R.id.tvGrandTotal)
        textViewItems = view.findViewById(R.id.tvItemsDetails)
        btnProceed = view.findViewById(R.id.btnPay)
        rbGpay = view.findViewById(R.id.rbGpay)
        rbCash = view.findViewById(R.id.rbCash)

        databaseHelper = DatabaseHelper(requireContext())

        fetchUserDetails()

        val subtotal = arguments?.getDouble("SUBTOTAL") ?: 0.0
        val gstPercentage = arguments?.getDouble("GST_PERCENTAGE") ?: 5.0
        val itemsDetails = arguments?.getString("ITEMS_DETAILS") ?: "No Items"

        Log.d("PaymentFragment", "Raw Items Details: $itemsDetails")

        formattedItemsDetails = formatItemsDetails(itemsDetails)

        val gstAmount = (subtotal * gstPercentage) / 100
        grandTotal = subtotal + gstAmount
        val decimalFormat = DecimalFormat("#.##")

        textViewSubtotal.text = "₹${decimalFormat.format(subtotal)}"
        textViewGST.text = "₹${decimalFormat.format(gstAmount)}"
        textViewGrandTotal.text = "₹${decimalFormat.format(grandTotal)}"
        textViewItems.text = formattedItemsDetails
        btnProceed.text = "₹${decimalFormat.format(grandTotal)}  Pay Securely"

        // ✅ Ensure only one RadioButton is checked at a time
        rbGpay.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) rbCash.isChecked = false
        }
        rbCash.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) rbGpay.isChecked = false
        }

        btnProceed.setOnClickListener {
            when {
                rbGpay.isChecked -> {
                    openGPay(grandTotal)
                    processOrder()
                }
                rbCash.isChecked -> {
                    Toast.makeText(requireContext(), "Bill pay at Counter!", Toast.LENGTH_SHORT).show()
                    processOrder()
                }
                else -> Toast.makeText(requireContext(), "Please select a payment method", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun fetchUserDetails() {
        val sharedPreferences = requireContext().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val loggedInEmail = sharedPreferences.getString("logged_in_user_email", null)

        loggedInEmail?.let {
            databaseHelper.getUserDetails(it)?.let { user ->
                userName = user.name
                userEmail = user.email
            } ?: Toast.makeText(requireContext(), "Error fetching user details", Toast.LENGTH_SHORT).show()
        } ?: Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
    }

    private fun processOrder() {
        val currentDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())

        if (userName.isBlank() || userEmail.isBlank()) {
            Toast.makeText(requireContext(), "User details missing!", Toast.LENGTH_SHORT).show()
            return
        }

        if (grandTotal.isNaN() || grandTotal <= 0) {
            Toast.makeText(requireContext(), "Invalid total price!", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            databaseHelper.insertOrder(userName, userEmail, formattedItemsDetails, grandTotal, currentDate)
            sendOrderToAdmin()
        } catch (e: Exception) {
            Log.e("PaymentFragment", "Error inserting order: ${e.message}")
            Toast.makeText(requireContext(), "Failed to process order!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendOrderToAdmin() {
        val intent = Intent(requireContext(), PrintBillActivity::class.java).apply {
            putExtra("USER_NAME", userName)
            putExtra("USER_EMAIL", userEmail)
            putExtra("ITEMS_DETAILS", formattedItemsDetails)
            putExtra("TOTAL_PRICE", grandTotal)
        }
        startActivity(intent)
    }

    private fun openGPay(amount: Double) {
        try {
            val upiUri = Uri.parse(
                "upi://pay?pa=Vyapar.172547838122@hdfcbank&pn=LaCafeteria&mc=8999&tr=${System.currentTimeMillis()}&tn=Payment%20for%20Order&am=${DecimalFormat("#.##").format(amount)}&cu=INR"
            )

            val intent = Intent(Intent.ACTION_VIEW, upiUri).apply {
                setPackage("com.google.android.apps.nbu.paisa.user")
            }
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), "Google Pay not installed!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun formatItemsDetails(rawItemsDetails: String): String {
        return rawItemsDetails.split(";").joinToString("\n\n") { item ->
            val details = item.split(",")
            if (details.size >= 3) {
                val name = details[0].trim()
                val toppings = details[1].trim().takeIf { it.isNotEmpty() } ?: "No toppings"
                val basePrice = details[2].trim().toDoubleOrNull() ?: 0.0
                val toppingsPrice = toppings.split("+").sumOf { databaseHelper.getToppingPrice(it.trim()) ?: 0.0 }
                val totalPrice = basePrice + toppingsPrice
                "Item : $name\t  Toppings : $toppings\t  Base Price : ₹$basePrice\t  Toppings Price : ₹$toppingsPrice\t  Total Price : ₹$totalPrice"
            } else {
                "Invalid item format"
            }
        }
    }

    companion object {
        fun newInstance(subtotal: Double, gstPercentage: Double, itemsDetails: String): PaymentBottomSheetFragment {
            return PaymentBottomSheetFragment().apply {
                arguments = Bundle().apply {
                    putDouble("SUBTOTAL", subtotal)
                    putDouble("GST_PERCENTAGE", gstPercentage)
                    putString("ITEMS_DETAILS", itemsDetails)
                }
            }
        }
    }
}
