package com.example.lacafeteriaa

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class addtocardfregment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var cartAdapter: CartAdapter
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var textViewTotalPrice: TextView
    private lateinit var emptyCartLayout: LinearLayout
    private lateinit var paymentBtn: Button
    private var cartItems: MutableList<CartItem> = mutableListOf()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_addtocardfregment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recyclerView = view.findViewById(R.id.cartRecyclerView)
        textViewTotalPrice = view.findViewById(R.id.tvTotalPrice)
        emptyCartLayout = view.findViewById(R.id.emptyCartLayout)
        paymentBtn = view.findViewById(R.id.paymentButton)

        dbHelper = DatabaseHelper(requireContext())
        cartItems = dbHelper.getAllCartItems()

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        cartAdapter = CartAdapter(cartItems, dbHelper) { updateTotalPrice() }
        recyclerView.adapter = cartAdapter

        paymentBtn.setOnClickListener { openPaymentBottomSheet() }

        loadCartItems()
    }

    private fun openPaymentBottomSheet() {
        PaymentBottomSheetFragment.newInstance(calculateTotalPrice(), 5.0, getCartItemsDetails())
            .show(parentFragmentManager, "PaymentBottomSheet")
    }

    private fun loadCartItems() {
        cartItems = dbHelper.getAllCartItems()

        if (cartItems.isEmpty()) {
            showEmptyCart()
        } else {
            showCartItems()
        }
    }

    private fun showEmptyCart() {
        recyclerView.visibility = View.GONE
        textViewTotalPrice.visibility = View.GONE
        emptyCartLayout.visibility = View.VISIBLE
        paymentBtn.visibility = View.GONE  // Hide payment button when cart is empty
    }

    private fun showCartItems() {
        recyclerView.visibility = View.VISIBLE
        textViewTotalPrice.visibility = View.VISIBLE
        emptyCartLayout.visibility = View.GONE
        paymentBtn.visibility = View.VISIBLE  // Show payment button when cart has items

        cartAdapter.updateCartItems(cartItems)
        updateTotalPrice()
    }

    private fun updateTotalPrice() {
        textViewTotalPrice.text = "Total : ₹ %.2f".format(calculateTotalPrice())
    }

    private fun calculateTotalPrice(): Double {
        var totalPrice = 0.0
        for (item in cartItems) {
            val toppingsTotal = getToppingsTotalPrice(item.toppings)
            val itemTotal = (item.price + toppingsTotal) * item.quantity
            totalPrice += itemTotal
        }
        return totalPrice
    }

    private fun getToppingsTotalPrice(toppings: List<String>): Double {
        return toppings.distinct().sumOf { dbHelper.getToppingPrice(it) ?: 0.0 } // Prevent duplicate toppings
    }

    private fun getCartItemsDetails(): String {
        return cartItems.joinToString(separator = ";") { item ->
            val toppings = if (item.toppings.isNotEmpty()) {
                item.toppings.joinToString(separator = ",") { topping -> topping }
            } else {
                "No toppings"
            }
            "${item.name},$toppings,${item.price * item.quantity}"
        }
    }


    override fun onResume() {
        super.onResume()
        updateTotalPrice()
    }
}
