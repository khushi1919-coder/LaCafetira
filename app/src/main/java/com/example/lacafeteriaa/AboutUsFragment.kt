package com.example.lacafeteriaa

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.viewpager2.widget.ViewPager2


class AboutUsFragment : Fragment() {


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_about_us, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize animations
        val fadeIn = AnimationUtils.loadAnimation(context, R.anim.fade_in)

        // Apply animations
        view.findViewById<View>(R.id.cafe_logo).startAnimation(fadeIn)
        view.findViewById<View>(R.id.cafe_name).startAnimation(fadeIn)
        view.findViewById<View>(R.id.cafe_heading).startAnimation(fadeIn)
        view.findViewById<View>(R.id.cafe_description).startAnimation(fadeIn)
        view.findViewById<View>(R.id.specialties_heading).startAnimation(fadeIn)
        view.findViewById<View>(R.id.specialties_text).startAnimation(fadeIn)

        // Setup ViewPager2 for Image Slider
        val imageList = listOf(
            R.drawable.a1,
            R.drawable.a2,
            R.drawable.a4,
            R.drawable.a5,
            R.drawable.a6,
            R.drawable.a8,
            R.drawable.a9,
            R.drawable.a10,
            R.drawable.a12,
            R.drawable.a14,
        )
        val viewPager = view.findViewById<ViewPager2>(R.id.viewPager)
        viewPager.adapter = ViewPagerAdapter(imageList)

        // Auto-slide effect
        viewPager.postDelayed(object : Runnable {
            override fun run() {
                val nextItem = (viewPager.currentItem + 1) % imageList.size
                viewPager.setCurrentItem(nextItem, true)
                viewPager.postDelayed(this, 3000)
            }
        }, 3000)

        // Social Media Click Events
        view.findViewById<View>(R.id.facebook_icon).setOnClickListener {
            openWebPage("https://www.facebook.com/profile.php?id=61567004692776&name=xhp_nt_")
        }
        view.findViewById<View>(R.id.instagram_icon).setOnClickListener {
            openWebPage("https://www.instagram.com/la_cafeteria_surat")
        }

        // Open Google Maps
        view.findViewById<View>(R.id.btn_open_map).setOnClickListener {
            val gmmIntentUri = Uri.parse("geo:21.1576979,72.7693356?q=La Cafeteria")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps") // Ensures Google Maps opens
            startActivity(mapIntent)

        }
    }

    private fun openWebPage(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }
}