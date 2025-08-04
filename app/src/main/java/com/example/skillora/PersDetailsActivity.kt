package com.example.skillora

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class PersDetailsActivity : AppCompatActivity() {

    private var selectedImageUri: Uri? = null
    private lateinit var profileImagePreview: ImageView
    private lateinit var uploadIcon: ImageView

    // Spinners
    private lateinit var domainSpinner: Spinner
    private lateinit var learningLevelSpinner: Spinner

    // EditText for Skills to Learn
    private lateinit var skillsToLearnEt: EditText

    // Launcher for picking an image from gallery
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            // Display selected image and adjust visibility
            profileImagePreview.setImageURI(it)
            profileImagePreview.visibility = View.VISIBLE
            uploadIcon.visibility = View.GONE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pers_details)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Get email passed from LoginActivity/Registration Activity
        val email = intent.getStringExtra("email")
        // NOTE: As per your clarification, phone_no is handled at registration and not passed here.
        // If you *still* need to pass it from PersDetailsActivity to PersDetails2Activity (even if not re-collected here),
        // ensure it's retrieved from the incoming intent.
        // For now, I'm assuming it's NOT passed from PersDetailsActivity to PersDetails2Activity via this specific intent,
        // as per your latest clarification about its storage.
        // If it *is* still needed in PersDetails2Activity for the final API call,
        // then your LoginActivity/Registration Activity MUST pass it to PersDetailsActivity first.
        val initialPhoneNumber = intent.getStringExtra("phone_no") // If it was passed from login/registration

        if (email == null) {
            Toast.makeText(this, "Error: User email not found. Please log in again.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Initialize UI elements
        val nameEt = findViewById<EditText>(R.id.pd1_edit_name)
        profileImagePreview = findViewById(R.id.pd1_profile_image_preview)
        uploadIcon = findViewById(R.id.pd1_upload_icon)
        val profileUploadContainer = findViewById<LinearLayout>(R.id.pd1_profile_upload_container)

        domainSpinner = findViewById(R.id.pd1_spinner_occupation)
        learningLevelSpinner = findViewById(R.id.pd1_spinner_learning_level)

        skillsToLearnEt = findViewById(R.id.pd1_edit_skill_learn)

        val nextButton = findViewById<Button>(R.id.pd1_btn_next)
        val backButton = findViewById<ImageButton>(R.id.pd1_btn_back)

        // Set up Spinners
        setupDomainSpinner()
        setupLearningLevelSpinner()

        // Set up click listener for profile picture upload container
        profileUploadContainer.setOnClickListener {
            openImagePicker()
        }

        // Handle Next button click to go to PersDetails2Activity
        nextButton.setOnClickListener {
            // Get values from UI elements
            val name = nameEt.text.toString().trim()
            val userDomain = domainSpinner.selectedItem?.toString()
            val skillsToLearn = skillsToLearnEt.text.toString().trim()
            val learningLevel = learningLevelSpinner.selectedItem?.toString()

            // Get the actual hint strings from string resources for validation
            val userDomainHint = resources.getStringArray(R.array.occupation_options)[0].trim()
            val learningLevelHint = resources.getStringArray(R.array.learning_level_options)[0].trim()

            // Perform validation: Check if fields are blank or still show the hint
            if (name.isBlank() ||
                userDomain == userDomainHint || // Corrected: Just check if it's the hint
                skillsToLearn.isBlank() ||
                learningLevel == learningLevelHint) { // Corrected: Just check if it's the hint
                Toast.makeText(this, "Please fill all required personal details.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener

            }
            // Inside nextButton.setOnClickListener, just before startActivity(intentToPart2)
            Log.d("PersDetails1_Debug", "Passing to PersDetails2Activity:")
            Log.d("PersDetails1_Debug", "Email: ${email}")
            Log.d("PersDetails1_Debug", "Name: ${name}")
            Log.d("PersDetails1_Debug", "Profile URI: ${selectedImageUri?.toString()}")
            Log.d("PersDetails1_Debug", "User Domain: ${userDomain}")
            Log.d("PersDetails1_Debug", "Skills to Learn: ${skillsToLearn}")
            Log.d("PersDetails1_Debug", "Learning Level: ${learningLevel}")
// ... rest of your code to start activity

            // Collect data and pass to PersDetails2Activity
            val intentToPart2 = Intent(this, PersDetails2Activity::class.java).apply {
                putExtra("email", email)
                putExtra("name", name)
                // If phone_no is needed in PersDetails2Activity's API call, and it was received by *this* activity,
                // you must pass it here. Otherwise, leave this line out.
                // Assuming initialPhoneNumber contains it from a prior activity if needed in PersDetails2Activity.
                initialPhoneNumber?.let { putExtra("phone_no", it) } // Pass if it's not null

                putExtra("profile_picture_uri", selectedImageUri?.toString())
                putExtra("domain", userDomain) // User's learning domain/occupation
                putExtra("skills_to_learn", skillsToLearn)
                putExtra("learning_level", learningLevel)
            }

            startActivity(intentToPart2)
        }

        // Handle Back button click
        backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun openImagePicker() {
        pickImageLauncher.launch("image/*")
    }

    private fun setupDomainSpinner() {
        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.skills_to_learn_options,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        domainSpinner.adapter = adapter
        domainSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                // No specific action needed here unless you want dynamic UI changes based on selection
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Do nothing
            }
        }
    }

    private fun setupLearningLevelSpinner() {
        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.learning_level_options,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        learningLevelSpinner.adapter = adapter
    }
}