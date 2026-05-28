package com.example.lacafeteriaa

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper

class BillAdapter(private val billList: List<DatabaseHelper.Bill>) : RecyclerView.Adapter<BillAdapter.BillViewHolder>() {

    class BillViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCustomerName: TextView = view.findViewById(R.id.tvCustomerName)
        val tvCustomerEmail: TextView = view.findViewById(R.id.tvCustomerEmail)
        val tvItemsOrdered: TextView = view.findViewById(R.id.tvItemsOrdered)
        val tvTotalPrice: TextView = view.findViewById(R.id.tvTotalPrice)
        val tvBillDate: TextView = view.findViewById(R.id.tvBillDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BillViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_bill, parent, false)
        return BillViewHolder(view)
    }

    override fun onBindViewHolder(holder: BillViewHolder, position: Int) {
        val bill = billList[position]
        holder.tvCustomerName.text = "Customer Name: ${bill.customerName}"
        holder.tvCustomerEmail.text = "Email: ${bill.customerEmail}"
        holder.tvItemsOrdered.text = "Items: ${bill.items}"
        holder.tvTotalPrice.text = "Total Price: ₹${bill.totalPrice}"
        holder.tvBillDate.text = "Date: ${bill.date}"
    }

    override fun getItemCount(): Int = billList.size
}
