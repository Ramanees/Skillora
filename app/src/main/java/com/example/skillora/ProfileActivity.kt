package com.example.skillora

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val backButton: ImageView = findViewById(R.id.back_arrow)
        backButton.setOnClickListener {
            // Finish the current activity and go back to the previous screen
            finish()
        }

        // --- Start of Bottom Navigation Logic ---

        // Find the included bottom navigation layout
        val bottomNavContainer = findViewById<LinearLayout>(R.id.bottomNavInclude)

        // Find the home icon inside the container
        val homeIcon: ImageView = bottomNavContainer.findViewById(R.id.navHome)

        // Set an OnClickListener to navigate to MainPageActivity
        homeIcon.setOnClickListener {
            val intent = Intent(this, MainPageActivity::class.java)
            // Add flags to clear the activity stack and prevent multiple instances of the main page
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish() // Finish CategoriesActivity so the user can't go "back" to it from the main page
        }
        val exploreIcon: ImageView = bottomNavContainer.findViewById(R.id.navExplore)
        val swapIcon: ImageView = bottomNavContainer.findViewById(R.id.navSwap)
        val profileIcon: ImageView =bottomNavContainer.findViewById(R.id.navProfile)
        val teachIcon: ImageView =bottomNavContainer.findViewById(R.id.navTeach)
        exploreIcon.setOnClickListener {
            startActivity(Intent(this, CategoriesActivity::class.java))
        }
        swapIcon.setOnClickListener {
            startActivity(Intent(this, SwapSendActivity::class.java))
        }
        profileIcon.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        teachIcon.setOnClickListener {
            startActivity(Intent(this, ScheduleClassActivity::class.java))
        }
        val taughtView = findViewById<View>(R.id.sessions_taught)
        val taughtValue: TextView = taughtView.findViewById(R.id.stat_value)
        val taughtLabel: TextView = taughtView.findViewById(R.id.stat_label)

        taughtValue.text = "12"
        taughtLabel.text = "Sessions Taught"

        // Card 2: Sessions Learned
        val learnedView = findViewById<View>(R.id.sessions_learned)
        val learnedValue: TextView = learnedView.findViewById(R.id.stat_value)
        val learnedLabel: TextView = learnedView.findViewById(R.id.stat_label)

        learnedValue.text = "8"
        learnedLabel.text = "Sessions Learned"

        // Card 3: Total Hours
        val hoursView = findViewById<View>(R.id.total_hours)
        val hoursValue: TextView = hoursView.findViewById(R.id.stat_value)
        val hoursLabel: TextView = hoursView.findViewById(R.id.stat_label)

        hoursValue.text = "20"
        hoursLabel.text = "Total Hours"
    }
}