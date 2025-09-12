package com.example.skillora

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Toast

class ScheduleClassActivity : AppCompatActivity() {
    private lateinit var datePickerEditText: AutoCompleteTextView
    private lateinit var timeSlotPickerEditText: AutoCompleteTextView
    private lateinit var sessionModePickerEditText: AutoCompleteTextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_schedule_class)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        datePickerEditText = findViewById(R.id.datePickerEditText)

        // 3. Set a click listener to show the date picker
        datePickerEditText.setOnClickListener {
            showDatePickerDialog()
        }

        timeSlotPickerEditText = findViewById(R.id.timeSlotPickerEditText)

        // 3. Create the list of time slots
        val timeSlots = createTimeSlots()

        // 4. Create an adapter and set it to the AutoCompleteTextView
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, timeSlots)
        timeSlotPickerEditText.setAdapter(adapter)


        sessionModePickerEditText = findViewById(R.id.sessionModePickerEditText)

        // 3. Create the options
        val sessionModes = arrayOf("Online", "Offline")

        // 4. Create an adapter and set it
        val sessionModeAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, sessionModes)

        sessionModePickerEditText.setAdapter(sessionModeAdapter)


        val backButton: ImageView = findViewById(R.id.back_arrow)
        backButton.setOnClickListener {
            // Finish the current activity and go back to the previous screen
            finish()
        }

        // --- Start of Bottom Navigation Logic ---

        // Find the included bottom navigation layout
        val bottomNavContainer = findViewById<LinearLayout>(R.id.bottom_navigation_include)

        // Find the home icon inside the container
        val homeIcon: ImageView = bottomNavContainer.findViewById(R.id.navHome)

        // Set an OnClickListener to navigate to MainPageActivity
        homeIcon.setOnClickListener {
            startActivity(Intent(this, MainPageActivity::class.java))
        // Finish CategoriesActivity so the user can't go "back" to it from the main page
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

        val createSessionButton: Button = findViewById(R.id.createSessionButton)

        // 2. Set a click listener on the button
        createSessionButton.setOnClickListener {
            // 3. Create and show the toast message
            Toast.makeText(this, "Class scheduled", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDatePickerDialog() {
        // Get the current date as the default selection
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        // Create the DatePickerDialog
        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDayOfMonth ->
                // This block is executed when a date is selected

                // Create a Calendar instance for the selected date
                val selectedDate = Calendar.getInstance()
                selectedDate.set(selectedYear, selectedMonth, selectedDayOfMonth)

                // Format the date into a string
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.US)
                val formattedDate = dateFormat.format(selectedDate.time)

                // Set the formatted date to the EditText
                datePickerEditText.setText(formattedDate)
            },
            year,
            month,
            day
        )

        // Show the dialog
        datePickerDialog.show()
    }

    private fun createTimeSlots(): List<String> {
        val slots = mutableListOf<String>()
        for (hour in 0..23) {
            val startTime = String.format("%02d:00", hour)
            val endTime = String.format("%02d:00", hour + 1)
            // Special case for the last hour
            if (hour == 23) {
                slots.add("23:00 - 00:00")
            } else {
                slots.add("$startTime - $endTime")
            }
        }
        return slots
    }
}