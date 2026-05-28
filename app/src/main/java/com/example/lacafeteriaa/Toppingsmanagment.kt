package com.example.lacafeteriaa

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.content.ContextCompat


class Toppingsmanagment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view =  inflater.inflate(R.layout.fragment_toppingsmanagment, container, false)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            requireActivity().window.navigationBarColor = ContextCompat.getColor(requireContext(), R.color.font)
            requireActivity().window.statusBarColor = ContextCompat.getColor(requireContext(), R.color.font)

        }

        val addbtn = view.findViewById<Button>(R.id.btnAddToppings)
        addbtn.setOnClickListener {
            // Create an intent to start a new activity
            val intent = Intent(activity, AddToppingsActivity::class.java)
            startActivity(intent)
        }

        val upbtn = view.findViewById<Button>(R.id.btnupdateToppings)
        upbtn.setOnClickListener {
            // Create an intent to start a new activity
            val intent = Intent(activity, UpdateToppings::class.java)
            startActivity(intent)
        }

        val delbtn = view.findViewById<Button>(R.id.btndeleteToppings)
        delbtn.setOnClickListener {
            // Create an intent to start a new activity
            val intent = Intent(activity, DeleteToppings::class.java)
            startActivity(intent)
        }
        return view


    }

}