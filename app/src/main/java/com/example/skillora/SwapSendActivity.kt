package com.example.skillora

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SwapSendActivity : AppCompatActivity() {

    private lateinit var requestsRecyclerView: RecyclerView
    private lateinit var tabSendContainer: LinearLayout
    private lateinit var tabReceivedContainer: LinearLayout
    private lateinit var tabSendUnderline: View
    private lateinit var tabReceivedUnderline: View

    // ✅ FIX: Added a reference to the loading container
    private lateinit var loadingContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_swap_send)

        requestsRecyclerView = findViewById(R.id.swapCardsRecyclerView)
        tabSendContainer = findViewById(R.id.tabSendContainer)
        tabReceivedContainer = findViewById(R.id.tabReceivedContainer)
        tabSendUnderline = findViewById(R.id.sendUnderline)
        tabReceivedUnderline = findViewById(R.id.receiveUnderline)

        // ✅ FIX: Find the loading container view
        // NOTE: Ensure a LinearLayout with this ID exists in your activity_swap_send.xml
        loadingContainer = findViewById(R.id.loadingContainer)

        setupNavigation()

        tabSendContainer.setOnClickListener {
            updateTabsUI(isSendSelected = true)
            fetchSentRequests()
        }

        tabReceivedContainer.setOnClickListener {
            updateTabsUI(isSendSelected = false)
            fetchReceivedRequests()
        }

        // Load the initial tab
        updateTabsUI(isSendSelected = true)
        fetchSentRequests()
    }

    private fun setupNavigation() {
        val backButton: ImageView = findViewById(R.id.backArrow)
        backButton.setOnClickListener {
            // Finish the current activity and go back to the previous screen
            finish()
        }

        // --- Start of Bottom Navigation Logic ---

        // Find the included bottom navigation layout
        val bottomNavContainer = findViewById<LinearLayout>(R.id.included_bottom_nav)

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
    }

    private fun updateTabsUI(isSendSelected: Boolean) {
        if (isSendSelected) {
            tabSendUnderline.visibility = View.VISIBLE
            tabReceivedUnderline.visibility = View.INVISIBLE
        } else {
            tabSendUnderline.visibility = View.INVISIBLE
            tabReceivedUnderline.visibility = View.VISIBLE
        }
    }

    private fun fetchSentRequests() {
        // ✅ FIX: Show loading spinner and hide the list
        loadingContainer.visibility = View.VISIBLE
        requestsRecyclerView.visibility = View.GONE

        val currentUserId = getSharedPreferences("skillora_prefs", Context.MODE_PRIVATE).getInt("user_id", -1)
        if (currentUserId == -1) { /* ... */ return }

        RetrofitClient.apiService.getSentRequests(currentUserId).enqueue(object : Callback<List<SentRequest>> {
            override fun onResponse(call: Call<List<SentRequest>>, response: Response<List<SentRequest>>) {
                // ✅ FIX: Hide loading spinner and show the list
                loadingContainer.visibility = View.GONE
                requestsRecyclerView.visibility = View.VISIBLE

                if (response.isSuccessful) {
                    val sentRequests = response.body() ?: emptyList()
                    if (sentRequests.isEmpty()) {
                        Toast.makeText(this@SwapSendActivity, "You haven't sent any requests.", Toast.LENGTH_SHORT).show()
                    }
                    requestsRecyclerView.adapter = SwapSentAdapter(sentRequests, { launchCourseDetail(it) }, {
                        Toast.makeText(this@SwapSendActivity, "Cancelled request for ${it.course_name}", Toast.LENGTH_SHORT).show()
                    })
                }
            }
            override fun onFailure(call: Call<List<SentRequest>>, t: Throwable) {
                // ✅ FIX: Also manage visibility on failure
                loadingContainer.visibility = View.GONE
                requestsRecyclerView.visibility = View.VISIBLE
                Toast.makeText(this@SwapSendActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun fetchReceivedRequests() {
        // ✅ FIX: Show loading spinner and hide the list
        loadingContainer.visibility = View.VISIBLE
        requestsRecyclerView.visibility = View.GONE

        val currentUserId = getSharedPreferences("skillora_prefs", Context.MODE_PRIVATE).getInt("user_id", -1)
        if (currentUserId == -1) { /* ... */ return }

        RetrofitClient.apiService.getReceivedRequests(currentUserId).enqueue(object : Callback<List<SwapRequest>> {
            override fun onResponse(call: Call<List<SwapRequest>>, response: Response<List<SwapRequest>>) {
                // ✅ FIX: Hide loading spinner and show the list
                loadingContainer.visibility = View.GONE
                requestsRecyclerView.visibility = View.VISIBLE

                if (response.isSuccessful) {
                    val receivedRequests = response.body() ?: emptyList()
                    if (receivedRequests.isEmpty()) {
                        Toast.makeText(this@SwapSendActivity, "You have no new requests.", Toast.LENGTH_SHORT).show()
                    }
                    requestsRecyclerView.adapter = SwapReceivedAdapter(receivedRequests, { launchCourseDetail(it) }, {
                        Toast.makeText(this@SwapSendActivity, "Accepted ${it.course_name}", Toast.LENGTH_SHORT).show()
                    }, {
                        Toast.makeText(this@SwapSendActivity, "Declined ${it.course_name}", Toast.LENGTH_SHORT).show()
                    })
                }
            }
            override fun onFailure(call: Call<List<SwapRequest>>, t: Throwable) {
                // ✅ FIX: Also manage visibility on failure
                loadingContainer.visibility = View.GONE
                requestsRecyclerView.visibility = View.VISIBLE
                Toast.makeText(this@SwapSendActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // ✅ FIX: This function is now fully updated to use the complete data from your API
    private fun launchCourseDetail(courseData: Any) {
        val course = when (courseData) {
            is SentRequest -> Course(
                // This part is correct and should work now
                course_id = courseData.course_id,
                instructor_id = courseData.instructor_id,
                course_name = courseData.course_name,
                domain_name = courseData.domain,
                instructor_name = courseData.receiver_name,
                level = courseData.level,
                avatar_url = courseData.avatar_url,
                description = courseData.description,
                instructor_profession = "Experience: ${courseData.experience}"
            )
            is ReceivedRequest -> Course( // ✅ Use the new ReceivedRequest class
                // We are creating a "Course" object to represent the SENDER
                instructor_name = courseData.senderName,
                avatar_url = courseData.senderAvatar,
                instructor_profession = courseData.senderExperience,

                // The API does NOT provide the sender's course details,
                // so we must pass null or default values.
                course_id = null,
                instructor_id = null, // We need to fix the API to get this
                course_name = "Course offered by ${courseData.senderName}",
                domain_name = courseData.senderRole,
                level = null, // The API doesn't provide this for the sender's course
                description = "Details about the course offered by ${courseData.senderName} are not available."
            )
            else -> null
        }

        course?.let {
            val intent = Intent(this, CourseDetailActivity::class.java)
            intent.putExtra("EXTRA_COURSE", it)
            startActivity(intent)
        }
    }
}