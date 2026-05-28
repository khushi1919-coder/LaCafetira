package com.example.lacafeteriaa

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.content.ContextCompat

class fragment_sub_category_admin : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout
        val view = inflater.inflate(R.layout.fragment_sub_category_admin, container, false)

        // Change Navigation Bar and Status Bar color (if SDK supports it)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            requireActivity().window.navigationBarColor = ContextCompat.getColor(requireContext(), R.color.font)
            requireActivity().window.statusBarColor = ContextCompat.getColor(requireContext(), R.color.font)
        }

        // Find buttons and set click listeners
        val addBtn = view.findViewById<Button>(R.id.btnAddsubCategories)
        addBtn?.setOnClickListener {
            val intent = Intent(activity, insert_sub_cat_admin::class.java)
            startActivity(intent)
        }

        val upBtn = view.findViewById<Button>(R.id.btnupdatesubCategories)
        upBtn?.setOnClickListener {
            val intent = Intent(activity, update_sub_cat_admin::class.java)
            startActivity(intent)
        }

        val delBtn = view.findViewById<Button>(R.id.btndeletesubCategories)
        delBtn?.setOnClickListener {
            val intent = Intent(activity, delete_sub_cat_admin::class.java)
            startActivity(intent)
        }

        return view
    }
}
