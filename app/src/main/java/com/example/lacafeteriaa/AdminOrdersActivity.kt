package com.example.lacafeteriaa

import android.database.Cursor
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper

class AdminOrdersActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var billAdapter: BillAdapter
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_orders)

        recyclerView = findViewById(R.id.recyclerViewBills)
        recyclerView.layoutManager = LinearLayoutManager(this)

        dbHelper = DatabaseHelper(this)
        displayAllBills()
    }

    private fun displayAllBills() {
        val billList = dbHelper.getAllBills() // Fetch all bills from the database
        billAdapter = BillAdapter(billList)
        recyclerView.adapter = billAdapter
    }
}
