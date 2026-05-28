package com.example.lacafeteriaa

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat


class admin_home : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_admin_home, container, false)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            requireActivity().window.navigationBarColor = ContextCompat.getColor(requireContext(), R.color.font)
            requireActivity().window.statusBarColor = ContextCompat.getColor(requireContext(), R.color.font)
        }


        val categoriesLayout: LinearLayout = view.findViewById(R.id.cat1)
        val categoriesLayout2: LinearLayout = view.findViewById(R.id.cat2)
        val categoriesLayout3: LinearLayout = view.findViewById(R.id.cat3)
        val categoriesLayout4: LinearLayout = view.findViewById(R.id.cat4)
        val categoriesLayout5: LinearLayout = view.findViewById(R.id.cat5)
        val categoriesLayout6: LinearLayout = view.findViewById(R.id.cat6)
        val categoriesLayout7: LinearLayout = view.findViewById(R.id.cat7)
        val categoriesLayout8: LinearLayout = view.findViewById(R.id.cat8)


        // Click listener to open CategoriesFragment
        categoriesLayout.setOnClickListener {
            val fragment = fragment_category_admin()
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.frame_layout, fragment) // Replace frame_layout with the new fragment
                .addToBackStack(null) // Add to back stack so the user can navigate back
                .commit()
        }
        // Click listener to open CategoriesFragment
        categoriesLayout2.setOnClickListener {
            val fragment = fragment_sub_category_admin()
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.frame_layout, fragment) // Replace frame_layout with the new fragment
                .addToBackStack(null) // Add to back stack so the user can navigate back
                .commit()
        }

        categoriesLayout3.setOnClickListener {
            val intent = Intent(requireContext(), FeedbackAdminActivity::class.java)
            startActivity(intent)
        }

        // Click listener to open CategoriesFragment
        categoriesLayout4.setOnClickListener {
            val fragment = Toppingsmanagment()
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.frame_layout, fragment) // Replace frame_layout with the new fragment
                .addToBackStack(null) // Add to back stack so the user can navigate back
                .commit()
        }

        categoriesLayout5.setOnClickListener {
            val intent = Intent(requireContext(), UserLoginDetailsActivity::class.java)
            startActivity(intent)
        }

        categoriesLayout6.setOnClickListener {
            val intent = Intent(requireContext(), AdminOrdersActivity::class.java)
            startActivity(intent)
        }

        categoriesLayout7.setOnClickListener {
            val intent = Intent(requireContext(), MisReportActivity::class.java)
            startActivity(intent)
        }

        categoriesLayout8.setOnClickListener {
            val intent = Intent(requireContext(), adminSeating::class.java)
            startActivity(intent)
        }

        return view
    }

}