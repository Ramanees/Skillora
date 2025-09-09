package com.example.skillora

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Parcelable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.RecyclerView
import kotlinx.parcelize.Parcelize
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Parcelize
data class SwapMatch(
    val course_id: String?,
    val instructor_name: String?,
    val instructor_id: String?,
    val avatar_url: String?,
    val domain_name: String?,
    val course_name: String?,
    val experience: String?,
    val description: String?,
    val level: String?,
    val error: String?
) : Parcelable

class MainPageActivity : AppCompatActivity() {

    // Changed from LinearLayout to RecyclerView
    private lateinit var swapMatchesRecyclerView: RecyclerView
    private lateinit var popupContainer: FrameLayout
    private lateinit var loadingContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main_page)

        popupContainer = findViewById(R.id.popup_container)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root_container)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            findViewById<View>(R.id.main).updatePadding(
                left = systemBars.left,
                top = systemBars.top,
                right = systemBars.right,
                bottom = systemBars.bottom
            )
            val params = popupContainer.layoutParams as ConstraintLayout.LayoutParams
            params.topMargin = systemBars.top
            popupContainer.layoutParams = params
            insets
        }

        // Find the new RecyclerView
        swapMatchesRecyclerView = findViewById(R.id.swapMatchesRecyclerView)
        loadingContainer = findViewById(R.id.loadingContainer)

        // Navigation setup
        val bottomNavContainer = findViewById<LinearLayout>(R.id.included_bottom_nav)
        val exploreIcon: ImageView = bottomNavContainer.findViewById(R.id.navExplore)
        val swapIcon: ImageView = bottomNavContainer.findViewById(R.id.navSwap)
        val profileIcon:ImageView=bottomNavContainer.findViewById(R.id.navProfile)
        val TeachIcon:ImageView=bottomNavContainer.findViewById(R.id.navTeach)
        exploreIcon.setOnClickListener {
            startActivity(Intent(this, CategoriesActivity::class.java))
        }
        swapIcon.setOnClickListener {
            startActivity(Intent(this, SwapSendActivity::class.java))
        }
        profileIcon.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        TeachIcon.setOnClickListener {
            startActivity(Intent(this, ScheduleClassActivity::class.java))
        }



        // Fetch matches for the logged-in user
        val sharedPreferences = getSharedPreferences("skillora_prefs", MODE_PRIVATE)
        val loggedInEmail = sharedPreferences.getString("user_email", null)

        if (loggedInEmail != null) {
            fetchSwapMatches(loggedInEmail)
        } else {
            Toast.makeText(this, "Error: Could not find user email. Please log in.", Toast.LENGTH_LONG).show()
        }
    }


    private fun fetchSwapMatches(email: String) {
        // --- Show the loading indicator ---
        loadingContainer.visibility = View.VISIBLE
        swapMatchesRecyclerView.visibility = View.GONE

        RetrofitClient.apiService.getSwapMatches(email).enqueue(object : Callback<List<SwapMatch>> {
            override fun onResponse(call: Call<List<SwapMatch>>, response: Response<List<SwapMatch>>) {
                // --- Hide the loading indicator ---
                loadingContainer.visibility = View.GONE
                swapMatchesRecyclerView.visibility = View.VISIBLE

                if (response.isSuccessful && response.body() != null) {
                    val matches = response.body()!!
                    Log.d("MainPageActivity", "Number of matches received from API: ${matches.size}")
                    if (matches.isNotEmpty() && matches[0].error == null) {
                        populateCards(matches)
                    } else {
                        Toast.makeText(this@MainPageActivity, "No swap matches found for you.", Toast.LENGTH_SHORT).show()
                        // If there are no matches, clear the adapter
                        swapMatchesRecyclerView.adapter = SwapMatchAdapter(emptyList(), {}, {})
                    }
                } else {
                    Log.e("MainPageActivity", "Failed to load matches: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<List<SwapMatch>>, t: Throwable) {
                // --- Hide the loading indicator on failure ---
                loadingContainer.visibility = View.GONE
                swapMatchesRecyclerView.visibility = View.VISIBLE

                Log.e("MainPageActivity", "Network error: ${t.message}", t)
            }
        })
    }

    // This function is now completely different and much more efficient.
    private fun populateCards(matches: List<SwapMatch>) {
        swapMatchesRecyclerView.adapter = SwapMatchAdapter(matches,
            // Handles clicks on the whole card
            onCardClicked = { match ->
                val courseToShow = Course(
                    course_id = match.course_id,
                    instructor_id = match.instructor_id,
                    course_name = match.course_name,
                    domain_name = match.domain_name,
                    instructor_name = match.instructor_name,
                    level = match.level,
                    avatar_url = match.avatar_url,
                    description = match.description,
                    instructor_profession = "Experience: ${match.experience}"
                )
                val intent = Intent(this, CourseDetailActivity::class.java)
                intent.putExtra("EXTRA_COURSE", courseToShow)
                startActivity(intent)
            },

            // Handles clicks on the swap button
            onSwapClicked = { match ->
                showSwapRequestPopup()
                sendSwapRequest(match)
            }
        )
    }
    private fun sendSwapRequest(match: SwapMatch) {
        val sharedPreferences = getSharedPreferences("skillora_prefs", Context.MODE_PRIVATE)
        val currentUserId = sharedPreferences.getInt("user_id", -1)

        val teacherUserId = match.instructor_id?.toIntOrNull() ?: -1
        val courseIdOnServer = match.course_id?.toIntOrNull() ?: -1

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
                    Toast.makeText(this@MainPageActivity, "Request sent to instructor!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainPageActivity, "Server error, please try again.", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(this@MainPageActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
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