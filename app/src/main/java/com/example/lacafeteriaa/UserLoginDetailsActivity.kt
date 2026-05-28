package com.example.lacafeteriaa

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lacafeteriaa.database.DatabaseHelper

class UserLoginDetailsActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var userList: ArrayList<String>
    private lateinit var adapter: UserAdapter
    private lateinit var tvTotalUsers: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_login_details)

        val recyclerView: RecyclerView = findViewById(R.id.recyclerViewUsers)
        tvTotalUsers = findViewById(R.id.tvTotalUsers)

        databaseHelper = DatabaseHelper(this)
        userList = ArrayList()

        // Initialize adapter before calling fetchLoggedInUsers()
        adapter = UserAdapter(userList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Fetch and update user list
        fetchLoggedInUsers()
    }

    private fun fetchLoggedInUsers() {
        val db = databaseHelper.readableDatabase
        val cursor = db.rawQuery("SELECT DISTINCT email FROM users", null)

        userList.clear()
        if (cursor.moveToFirst()) {
            do {
                val email = cursor.getString(0)
                userList.add(email)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()

        tvTotalUsers.text = "Total Users Logged In: ${userList.size}"
        adapter.notifyDataSetChanged() // Update RecyclerView after data changes
    }
}
