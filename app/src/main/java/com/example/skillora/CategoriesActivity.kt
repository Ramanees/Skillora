package com.example.skillora

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView // Import CardView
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

        // --- Start of changes ---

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
        val intent = Intent(this, List_of_courses::class.java)
        intent.putExtra("CATEGORY_NAME", categoryName) // Key-value pair
        startActivity(intent)
    }
}