package com.example.lacafeteriaa

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView


class ContactFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_contact, container, false)
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Find views by ID
        val Phone: TextView = view.findViewById(R.id.tvPhone)
        val Email: TextView = view.findViewById(R.id.tvEmail)
        val Instagram: TextView = view.findViewById(R.id.tvInstagram)
        val Facebook: TextView = view.findViewById(R.id.tvFacebook)

        // Click listeners
        Phone.setOnClickListener { openDialer("+91 93270 55035") }
        Email.setOnClickListener { openEmail("lacafeteria005@gmail.com") }
        Instagram.setOnClickListener { openLink("https://www.instagram.com/la_cafeteria_surat") }
        Facebook.setOnClickListener { openLink("https://www.facebook.com/profile.php?id=61567004692776&name=xhp_nt_") }
    }

    private fun openDialer(phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
        startActivity(intent)
    }

    private fun openEmail(email: String) {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
        startActivity(intent)
    }

    private fun openLink(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }
}
