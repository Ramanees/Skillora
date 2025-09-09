package com.example.skillora

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class CategoriesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_categories) // Ensure this matches your XML file name

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val backButton: ImageView = findViewById(R.id.backButton)

// Set a click listener on the arrow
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
        val profileIcon:ImageView=bottomNavContainer.findViewById(R.id.navProfile)
        val teachIcon:ImageView=bottomNavContainer.findViewById(R.id.navTeach)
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

        // Note: You are already on the "Explore" page (CategoriesActivity),
        // so you don't need a click listener for the explore icon here.

        // --- End of Bottom Navigation Logic ---


        // Find your CardViews by their IDs
        val illustrationCard: CardView = findViewById(R.id.illustrationCategoryCard)
        val itSoftwareCard: CardView = findViewById(R.id.itSoftwareCategoryCard)
        val musicCard: CardView = findViewById(R.id.musicCategoryCard)
        val photographyCard: CardView = findViewById(R.id.photographyCategoryCard)
        val healthFitnessCard: CardView = findViewById(R.id.healthFitnessCategoryCard)
        val communicationCard: CardView = findViewById(R.id.communicationCategoryCard)
        val businessCard: CardView = findViewById(R.id.businessCategoryCard)
        val personalDevelopmentCard: CardView = findViewById(R.id.personalDevelopmentCategoryCard)

        // Set OnClickListener for each CardView
        illustrationCard.setOnClickListener {
            navigateToCourseList("Illustration")
        }
        itSoftwareCard.setOnClickListener {
            navigateToCourseList("IT and Software")
        }
        musicCard.setOnClickListener {
            navigateToCourseList("Music")
        }
        photographyCard.setOnClickListener {
            navigateToCourseList("Photography")
        }
        healthFitnessCard.setOnClickListener {
            navigateToCourseList("Health & Fitness")
        }
        communicationCard.setOnClickListener {
            navigateToCourseList("Communication")
        }
        businessCard.setOnClickListener {
            navigateToCourseList("Business")
        }
        personalDevelopmentCard.setOnClickListener {
            navigateToCourseList("Personal Development")
        }
    }

    // Helper function to handle navigation
    private fun navigateToCourseList(categoryName: String) {
        val intent = Intent(this, ListOfCoursesActivity::class.java)
        intent.putExtra("CATEGORY_NAME", categoryName) // Key-value pair
        startActivity(intent)
    }
}