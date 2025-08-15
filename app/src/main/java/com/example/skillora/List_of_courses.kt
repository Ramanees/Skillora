package com.example.skillora

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout // ADD THIS IMPORT
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.bumptech.glide.Glide
import com.google.android.material.imageview.ShapeableImageView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class List_of_courses : AppCompatActivity() {

    private lateinit var coursesContainer: LinearLayout
    private lateinit var headerTitleTextView: TextView
    private lateinit var tabSendTextView: TextView
    private lateinit var popupContainer: FrameLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_list_of_courses)

        popupContainer = findViewById(R.id.popup_container)
        val topBar = findViewById<View>(R.id.topSectionContainer)
        val mainContent = findViewById<View>(R.id.main)

        // The listener on the root_container handles insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root_container)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            // Apply padding to your main content area
            mainContent.updatePadding(
                left = systemBars.left,
                right = systemBars.right,
                bottom = systemBars.bottom
            )

            // Apply the status bar height as TOP PADDING to your blue banner
            topBar.updatePadding(top = systemBars.top)

            // ### THIS IS THE FIX ###
            // Adjust the top margin of the popup container to be below the status bar
            // The parent is a ConstraintLayout, so we must cast to its LayoutParams
            val params = popupContainer.layoutParams as ConstraintLayout.LayoutParams
            params.topMargin = systemBars.top
            popupContainer.layoutParams = params

            insets
        }

        coursesContainer = findViewById(R.id.coursesContainer)
        headerTitleTextView = findViewById(R.id.title)
        tabSendTextView = findViewById(R.id.tabSend)

        val backArrow = findViewById<ImageView>(R.id.backArrow)
        backArrow.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val categoryName = intent.getStringExtra("CATEGORY_NAME")

        if (categoryName != null) {
            headerTitleTextView.text = categoryName.uppercase()
            tabSendTextView.text = "List of Available courses in $categoryName"
            fetchAndDisplayCourses(categoryName)
        } else {
            headerTitleTextView.text = "COURSES"
            tabSendTextView.text = "List of Available courses"
            Toast.makeText(this, "No category selected.", Toast.LENGTH_LONG).show()
        }
    }

    private fun fetchAndDisplayCourses(category: String) {
        RetrofitClient.apiService.getCoursesByCategory(category).enqueue(object : Callback<List<Course>> {
            override fun onResponse(call: Call<List<Course>>, response: Response<List<Course>>) {
                if (response.isSuccessful && response.body() != null) {
                    val courses = response.body()!!
                    if (courses.isNotEmpty()) {
                        populateCards(courses)
                    } else {
                        Toast.makeText(this@List_of_courses, "No courses found for this category.", Toast.LENGTH_SHORT).show()
                        coursesContainer.removeAllViews()
                    }
                } else {
                    Log.e("Retrofit", "Unsuccessful response: ${response.code()}")
                    Toast.makeText(this@List_of_courses, "Failed to load courses. Server responded with an error.", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<List<Course>>, t: Throwable) {
                Log.e("Retrofit", "Network error: ${t.message}", t)
                Toast.makeText(this@List_of_courses, "Network error: ${t.message ?: "Could not connect to server."}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun populateCards(courses: List<Course>) {
        coursesContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)

        for (course in courses) {
            val cardView = inflater.inflate(R.layout.activity_swap_card, coursesContainer, false)

            val imgAvatar = cardView.findViewById<ShapeableImageView>(R.id.imgAvatar)
            val tvCourseName = cardView.findViewById<TextView>(R.id.tvCourseName)
            val tvDomainName = cardView.findViewById<TextView>(R.id.tvDomainName)
            val tvInstructorName = cardView.findViewById<TextView>(R.id.tvInstructorName)
            val tvLevelValue = cardView.findViewById<TextView>(R.id.tvLevelValue)
            val btnSwap = cardView.findViewById<Button>(R.id.btnswap)

            tvCourseName.text = course.course_name
            tvDomainName.text = course.domain_name
            tvInstructorName.text = course.instructor_name
            tvLevelValue.text = "Level : ${course.level}"
            Glide.with(this).load(course.avatar_url).into(imgAvatar)

            cardView.setOnClickListener {
                val intent = Intent(this, CourseDetailActivity::class.java)
                intent.putExtra("EXTRA_COURSE", course)
                startActivity(intent)
            }

            btnSwap.setOnClickListener {
                showSwapRequestPopup()
            }

            coursesContainer.addView(cardView)
        }
    }

    private fun showSwapRequestPopup() {
        if (popupContainer.childCount > 0) {
            return
        }

        val inflater = LayoutInflater.from(this)
        val popupView = inflater.inflate(R.layout.activity_popup_swap, popupContainer, false)

        popupContainer.addView(popupView)

        val slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down)
        popupView.startAnimation(slideDown)

        Handler(Looper.getMainLooper()).postDelayed({
            if (popupContainer.childCount > 0) {
                popupContainer.removeAllViews()
            }
        }, 2500)
    }
}