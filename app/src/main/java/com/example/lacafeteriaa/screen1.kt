package com.example.lacafeteriaa

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.lacafeteriaa.database.DatabaseHelper
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView

class screen1 : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var fragmentManager: FragmentManager
    private lateinit var toolbar: Toolbar
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var navigationView: NavigationView
    private var homeFragment: HomeFragment? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_screen1)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize DatabaseHelper
        databaseHelper = DatabaseHelper(this)

        window.statusBarColor = ContextCompat.getColor(this, R.color.background)

        // Initialize views
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        drawerLayout = findViewById(R.id.drawer_layout)
        val toggle = ActionBarDrawerToggle(
            this,
            drawerLayout,
            toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        navigationView = findViewById(R.id.navigation_drawer)
        navigationView.setNavigationItemSelectedListener(this)

        bottomNavigationView = findViewById(R.id.bottom_navigation)
        bottomNavigationView.background = null

        fragmentManager = supportFragmentManager
        homeFragment = HomeFragment()

        // Decorate navigation header
        decorateNavHeader()

        // Load HomeFragment initially
        if (savedInstanceState == null) {
            loadFragment(homeFragment!!)
        }

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.nav_cart -> {
                    loadFragment(addtocardfregment())
                    true
                }
                R.id.nav_order -> {
                    Toast.makeText(this, "Order start on this page...", Toast.LENGTH_SHORT).show()
                    loadFragment(HomeFragment())
                    true
                }

                R.id.nav_search -> {
                    toggleSearchBar()
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(profilefragment())
                    true
                }
                else -> false
            }
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> loadFragment(homeFragment!!)
            R.id.nav_seat  -> loadFragment(SeatFragment())
            R.id.nav_search -> toggleSearchBar()
            R.id.nav_profile -> loadFragment(profilefragment())
            R.id.nav_cart -> loadFragment(addtocardfregment())
            R.id.nav_about -> loadFragment(AboutUsFragment())
            R.id.nav_contact -> loadFragment(ContactFragment())
            R.id.nav_feedback -> loadFragment(FeedbackFragment())
            R.id.nav_favourite -> loadFragment(FavoriteFragment())
            R.id.nav_logout -> logoutUser()
            R.id.nav_share -> shareApp()
        }
        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun decorateNavHeader() {
        val view: View = navigationView.getHeaderView(0)
        val navUserIcon: TextView = view.findViewById(R.id.nav_user_icon)
        val navUsername: TextView = view.findViewById(R.id.nav_username)
        val navUserMail: TextView = view.findViewById(R.id.nav_user_mail)

        val loggedInUserEmail = databaseHelper.getLoggedInUser()

        if (loggedInUserEmail != null) {
            val (username, email) = databaseHelper.getUserData(loggedInUserEmail)

            // Handle null or empty values gracefully
            navUserIcon.text = username?.firstOrNull()?.uppercase() ?: "U"
            navUsername.text = username ?: "Username"
            navUserMail.text = email ?: "user@example.com"
            navUserMail.isSelected = true
        } else {
            navUserIcon.text = "U"
            navUsername.text = "Guest"
            navUserMail.text = "guest@example.com"
        }
    }


    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commitAllowingStateLoss()
    }

    private fun toggleSearchBar() {
        homeFragment?.let {
            it.toggleSearchBar()
            bottomNavigationView.menu.findItem(R.id.nav_search).isChecked = false
        }
    }

    private fun shareApp() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Check out this app")
            putExtra(Intent.EXTRA_TEXT, "Here is the link to download the app: https://play.google.com/store/apps/details?id=com.learn.maths.practical.number.test")
        }
        startActivity(Intent.createChooser(shareIntent, "Share App"))
    }

    private fun logoutUser() {
        val builder = androidx.appcompat.app.AlertDialog.Builder(this, R.style.CustomAlertDialog)
        builder.setTitle("Logout")
        builder.setMessage("Are you sure you want to logout?")

        builder.setPositiveButton("Yes") { _, _ ->
            databaseHelper.logoutUser()
            val googleSignInClient = GoogleSignIn.getClient(this, GoogleSignInOptions.DEFAULT_SIGN_IN)
            googleSignInClient.signOut().addOnCompleteListener {
                val intent = Intent(this, Login::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }

        builder.setNegativeButton("No") { dialog, _ -> dialog.dismiss() }

        val alertDialog = builder.create()
        alertDialog.setOnShowListener {
            alertDialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(this, R.color.red))
            alertDialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(ContextCompat.getColor(this, R.color.black))
        }
        alertDialog.show()
    }
}
