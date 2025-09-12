package com.example.skillora

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.bumptech.glide.Glide

class CourseDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // ADD THIS
        setContentView(R.layout.activity_course_detail)

        // ### UPDATED CODE BLOCK ###
        // Find the new top container and the back arrow inside it
        val topSection = findViewById<View>(R.id.topSectionContainer)
        val backArrow = findViewById<ImageView>(R.id.backArrow)
        val rootContainer = findViewById<View>(R.id.root_container)

        // Handle edge-to-edge insets
        ViewCompat.setOnApplyWindowInsetsListener(rootContainer) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            // Apply top padding to the header to push content below the status bar
            topSection.updatePadding(top = systemBars.top)

            // Apply bottom padding to the root to push content above the navigation bar
            rootContainer.updatePadding(bottom = systemBars.bottom)

            insets
        }

        // Set the back arrow's click listener
        backArrow.setOnClickListener {
            finish()
        }

        val scheduleButton: Button = findViewById(R.id.messageBtn)

        // 2. Set a click listener on the button
        scheduleButton.setOnClickListener {
            // 3. Create an Intent to navigate to ScheduleClassActivity
            val intent = Intent(this, ScheduleClassActivity::class.java)

            // 4. Start the new activity
            startActivity(intent)
        }

        // --- The rest of your logic remains the same ---

        // Get the course object from the intent
        val course = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("EXTRA_COURSE", Course::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<Course>("EXTRA_COURSE")
        }

        if (course != null) {
            populateUI(course)
        } else {
            Toast.makeText(this, "Error: Could not load course details.", Toast.LENGTH_SHORT).show()
            finish()
        }

        // Handle Request Swap button click
        val requestSwapBtn = findViewById<Button>(R.id.requestSwapBtn)
        requestSwapBtn.setOnClickListener {
            // Your existing popup logic will still work if you add the necessary XML and anim files
            // For now, let's keep it simple with a Toast
            Toast.makeText(this, "Swap Request Sent!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun populateUI(course: Course) {
        val profileImage = findViewById<ImageView>(R.id.profileImage)
        val nameText = findViewById<TextView>(R.id.nameText)
        val subtitleText = findViewById<TextView>(R.id.subtitleText)
        val experienceText = findViewById<TextView>(R.id.experienceText)
        val toolbarTitle = findViewById<TextView>(R.id.toolbarTitle)
        val courseTitle = findViewById<TextView>(R.id.courseTitle)
        val domainText = findViewById<TextView>(R.id.domainText)
        val descriptionText = findViewById<TextView>(R.id.descriptionText)

        toolbarTitle.text = course.course_name
        nameText.text = course.instructor_name
        subtitleText.text = course.instructor_profession ?: "Professional"
        experienceText.text = "Experience: ${course.level}"
        courseTitle.text = course.course_name
        domainText.text = "Domain: ${course.domain_name}"
        descriptionText.text = course.description ?: "No description available for this course."

        Glide.with(this)
            .load(course.avatar_url)
            .placeholder(R.drawable.sample_avatar_1)
            .error(R.drawable.sample_avatar_1)
            .into(profileImage)
    }

    // Your popup function can be added here if you also add the slide-down banner logic to this activity's XML
}