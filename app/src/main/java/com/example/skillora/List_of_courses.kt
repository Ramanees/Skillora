package com.example.skillora

import android.os.Bundle
import android.widget.TextView // Import TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class List_of_courses : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_list_of_courses) // Ensure this matches your XML file name

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // --- Start of changes ---

        // Get the category name from the Intent extras
        val categoryName = intent.getStringExtra("CATEGORY_NAME")

        // Find the TextViews where you want to display the category name
        val toolbarTitleTextView: TextView = findViewById(R.id.title) // ID from your XML
        val tabSendTextView: TextView = findViewById(R.id.tabSend) // ID from your XML

        // Update the TextViews with the received category name
        if (categoryName != null) {
            toolbarTitleTextView.text = categoryName.uppercase() // Set to uppercase like in your example
            tabSendTextView.text = "List of Available courses in $categoryName"
        } else {
            // Fallback if no category name is passed (e.g., direct launch or error)
            toolbarTitleTextView.text = "COURSES" // Default title
            tabSendTextView.text = "List of Available courses"
        }

        // --- End of changes ---
    }
}