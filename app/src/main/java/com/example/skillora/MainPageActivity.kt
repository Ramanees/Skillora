package com.example.skillora

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Parcelable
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
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.bumptech.glide.Glide
import com.google.android.material.imageview.ShapeableImageView
import kotlinx.parcelize.Parcelize
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Parcelize
data class SwapMatch(
    val instructor_name: String?,
    val avatar_url: String?,
    val domain_name: String?,
    val course_name: String?,
    val experience: String?,
    val description: String?,
    val level: String?,
    val error: String?
) : Parcelable

class MainPageActivity : AppCompatActivity() {

    private lateinit var swapMatchesContainer: LinearLayout
    private lateinit var userEmail: String
    private lateinit var popupContainer: FrameLayout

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

        swapMatchesContainer = findViewById(R.id.swapMatchesContainer)

        val bottomNavContainer = findViewById<LinearLayout>(R.id.included_bottom_nav)
        val exploreIcon: ImageView = bottomNavContainer.findViewById(R.id.navExplore)
        exploreIcon.setOnClickListener {
            val intent = Intent(this, CategoriesActivity::class.java)
            startActivity(intent)
        }

        val testUserEmail = "chloe@example.com"
        if (testUserEmail.isNotEmpty()) {
            fetchSwapMatches(testUserEmail)
        } else {
            Toast.makeText(this, "Please set a test email.", Toast.LENGTH_LONG).show()
        }
    }

    private fun fetchSwapMatches(email: String) {
        RetrofitClient.apiService.getSwapMatches(email).enqueue(object : Callback<List<SwapMatch>> {
            override fun onResponse(call: Call<List<SwapMatch>>, response: Response<List<SwapMatch>>) {
                if (response.isSuccessful && response.body() != null) {
                    val matches = response.body()!!
                    if (matches.isNotEmpty()) {
                        if (matches[0].error != null) {
                            Toast.makeText(this@MainPageActivity, "Backend Error: ${matches[0].error}", Toast.LENGTH_LONG).show()
                        } else {
                            // Call the function, which is now part of the Activity
                            populateCards(matches)
                        }
                    } else {
                        Toast.makeText(this@MainPageActivity, "No swap matches found for you.", Toast.LENGTH_SHORT).show()
                        swapMatchesContainer.removeAllViews()
                    }
                } else {
                    Log.e("MainPageActivity", "Failed to load matches: ${response.code()}")
                    Toast.makeText(this@MainPageActivity, "Failed to load matches. Check your backend.", Toast.LENGTH_LONG).show()
                }
            }

            // You were missing the onFailure method for the callback
            override fun onFailure(call: Call<List<SwapMatch>>, t: Throwable) {
                Log.e("MainPageActivity", "Network error: ${t.message}", t)
                Toast.makeText(this@MainPageActivity, "Network error: Could not connect to server.", Toast.LENGTH_LONG).show()
            }
        })
    }

    // ✅ CORRECT: This function is now a member of MainPageActivity
    private fun populateCards(matches: List<SwapMatch>) {
        swapMatchesContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)

        for (match in matches) {
            val cardView = inflater.inflate(R.layout.card_layout, swapMatchesContainer, false)

            val tvCourseName = cardView.findViewById<TextView>(R.id.tvCourseName)
            val tvInstructorName = cardView.findViewById<TextView>(R.id.tvInstructorName)
            // ... find all other views in your card ...
            val btnSwap = cardView.findViewById<Button>(R.id.btnswap)

            // ... set all the text and image data ...
            tvCourseName.text = match.course_name
            tvInstructorName.text = match.instructor_name

            cardView.setOnClickListener {
                val courseToShow = Course(
                    course_id = null,
                    course_name = match.course_name,
                    domain_name = match.domain_name,
                    instructor_name = match.instructor_name,
                    level = match.level,
                    avatar_url = match.avatar_url,
                    description = match.description,
                    instructor_profession = "Experience: ${match.experience}"
                )
                val intent = Intent(this@MainPageActivity, CourseDetailActivity::class.java)
                intent.putExtra("EXTRA_COURSE", courseToShow)
                startActivity(intent)
            }

            btnSwap.setOnClickListener {
                showSwapRequestPopup()
            }

            swapMatchesContainer.addView(cardView)
        }
    }

    // ✅ CORRECT: This function is now a member of MainPageActivity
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