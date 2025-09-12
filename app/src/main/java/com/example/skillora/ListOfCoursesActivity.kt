package com.example.skillora

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// Renamed class to match your file
class ListOfCoursesActivity : AppCompatActivity() {

    // Changed from LinearLayout to RecyclerView
    private lateinit var coursesRecyclerView: RecyclerView
    private lateinit var headerTitleTextView: TextView
    private lateinit var tabSendTextView: TextView
    private lateinit var popupContainer: FrameLayout
    private lateinit var loadingContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_list_of_courses)

        loadingContainer = findViewById(R.id.loadingContainer)

        popupContainer = findViewById(R.id.popup_container)
        val topBar = findViewById<View>(R.id.topSectionContainer)
        val mainContent = findViewById<View>(R.id.main) // Ensure your root layout ID is 'main'

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root_container)) { v, insets -> // Ensure you have a 'root_container'
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            mainContent.updatePadding(
                left = systemBars.left,
                right = systemBars.right,
                bottom = systemBars.bottom
            )
            topBar.updatePadding(top = systemBars.top)
            val params = popupContainer.layoutParams as ConstraintLayout.LayoutParams
            params.topMargin = systemBars.top
            popupContainer.layoutParams = params
            insets
        }

        // Find the new RecyclerView
        coursesRecyclerView = findViewById(R.id.coursesRecyclerView)
        headerTitleTextView = findViewById(R.id.title)
        tabSendTextView = findViewById(R.id.tabSend)

        val backArrow = findViewById<ImageView>(R.id.backArrow)
        backArrow.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        val bottomNavContainer = findViewById<LinearLayout>(R.id.bottomNavigation)
        val homeIcons: ImageView=bottomNavContainer.findViewById(R.id.navHome)
        val exploreIcon: ImageView = bottomNavContainer.findViewById(R.id.navExplore)
        val swapIcon: ImageView = bottomNavContainer.findViewById(R.id.navSwap)
        val profileIcon: ImageView = bottomNavContainer.findViewById(R.id.navProfile)
        val teachIcon: ImageView = bottomNavContainer.findViewById(R.id.navTeach)
        homeIcons.setOnClickListener{
            startActivity(Intent(this,MainPageActivity::class.java))
        }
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

        loadingContainer.visibility = View.VISIBLE
        coursesRecyclerView.visibility = View.GONE

        RetrofitClient.apiService.getCoursesByCategory(category).enqueue(object : Callback<List<Course>> {
            override fun onResponse(call: Call<List<Course>>, response: Response<List<Course>>) {

                loadingContainer.visibility = View.GONE
                coursesRecyclerView.visibility = View.VISIBLE


                if (response.isSuccessful && response.body() != null) {
                    val courses = response.body()!!
                    if (courses.isNotEmpty()) {
                        // The 'populateCards' function is now much simpler
                        populateCards(courses)
                    } else {
                        Toast.makeText(this@ListOfCoursesActivity, "No courses found for this category.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Log.e("Retrofit", "Unsuccessful response: ${response.code()}")
                    Toast.makeText(this@ListOfCoursesActivity, "Failed to load courses. Server responded with an error.", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<List<Course>>, t: Throwable) {

                loadingContainer.visibility = View.GONE
                coursesRecyclerView.visibility = View.VISIBLE

                Log.e("Retrofit", "Network error: ${t.message}", t)
                Toast.makeText(this@ListOfCoursesActivity, "Network error: ${t.message ?: "Could not connect to server."}", Toast.LENGTH_LONG).show()
            }
        })
    }

    // This function is now completely different and much more efficient.
    private fun populateCards(courses: List<Course>) {
        coursesRecyclerView.adapter = CoursesAdapter(courses,
            // Handles clicks on the whole card
            onCourseClicked = { course ->
                val intent = Intent(this, CourseDetailActivity::class.java)
                intent.putExtra("EXTRA_COURSE", course)
                startActivity(intent)
            },
            // Handles clicks on the swap button
            onSwapClicked = { course ->
                showSwapRequestPopup()
                sendSwapRequest(course)
            }
        )
    }

    // The logic for sending the swap request is now in its own function.
    private fun sendSwapRequest(course: Course) {
        val sharedPreferences = getSharedPreferences("skillora_prefs", Context.MODE_PRIVATE)
        val currentUserId = sharedPreferences.getInt("user_id", -1)

        val teacherUserIdString = course.instructor_id
        val courseIdOnServerString = course.course_id

        val teacherUserId = teacherUserIdString?.toIntOrNull() ?: -1
        val courseIdOnServer = courseIdOnServerString?.toIntOrNull() ?: -1

        if (currentUserId == -1) {
            Toast.makeText(this, "Error: Could not find your user ID. Please log in again.", Toast.LENGTH_LONG).show()
            return
        }
        if (teacherUserId == -1 || courseIdOnServer == -1) {
            Toast.makeText(this, "Error: Course data is invalid.", Toast.LENGTH_LONG).show()
            return
        }

        val payload = SwapRequestPayload(
            senderId = currentUserId,
            receiverId = teacherUserId,
            courseId = courseIdOnServer
        )

        RetrofitClient.apiService.sendSwapRequest(payload).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@ListOfCoursesActivity, "Request sent to instructor!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@ListOfCoursesActivity, "Server error, please try again.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@ListOfCoursesActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showSwapRequestPopup() {
        if (popupContainer.childCount > 0) { return }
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