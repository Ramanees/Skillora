package com.example.skillora // Make sure this package name matches your project

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout // Import LinearLayout if your nav items are LinearLayouts
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Assuming your main page activity is named MainPageActivity
class MainPageActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_categories) // This links to your main page layout

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // --- Start of additions for bottom navigation ---

        // 1. Get a reference to the included bottom navigation layout
        // The 'include' tag in activity_login.xml has android:id="@+id/bottomNav"
        val bottomNavContainer = findViewById<LinearLayout>(R.id.bottomNav)

        // 2. Find the 'Explore' icon (or its container) within the included layout
        // Assuming the Explore icon's clickable container has the ID 'navExplore' in bottom_navigation.xml
        val exploreIcon = bottomNavContainer.findViewById<LinearLayout>(R.id.navExplore)

        // 3. Set a click listener on the Explore icon
        exploreIcon.setOnClickListener {
            // Create an Intent to navigate to the CategoriesActivity
            val intent = Intent(this, CategoriesActivity::class.java)
            // Start the CategoriesActivity
            startActivity(intent)
            // Optional: If you don't want the user to go back to MainPageActivity
            // by pressing the back button immediately after going to Categories,
            // you can call finish() here. But for typical bottom nav, you usually don't.
            // finish()
        }

        // --- End of additions ---

        // Your existing code for MainPageActivity goes here (e.g., setting up recommended cards, etc.)
    }
}