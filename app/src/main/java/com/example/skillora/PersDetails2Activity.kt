package com.example.skillora

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.ImageButton

import com.android.volley.AuthFailureError
import com.android.volley.NetworkResponse
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.HttpHeaderParser
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.IOException
import java.util.HashMap

// --- Start of VolleyMultipartRequest Class (Nested within this file) ---
// In your VolleyMultipartRequest class (within PersDetails2Activity.kt or its separate file)

abstract class VolleyMultipartRequest(
    method: Int,
    url: String,
    listener: Response.Listener<NetworkResponse>,
    errorListener: Response.ErrorListener
) : Request<NetworkResponse>(method, url, errorListener) {

    private val mListener: Response.Listener<NetworkResponse> = listener
    private val boundary: String = "apiclient-" + System.currentTimeMillis()
    private val mimeType: String = "multipart/form-data;boundary=$boundary"

    // --- CRITICAL FIX FOR UnsupportedOperationException IN getHeaders() ---
    override fun getHeaders(): MutableMap<String, String> {
        val headers: MutableMap<String, String> = HashMap(super.getHeaders()) // Create a new mutable HashMap, copying existing headers
        headers["Content-Type"] = mimeType // Now you can safely add your custom header
        return headers
    }
    // --- END CRITICAL FIX ---

    override fun getBodyContentType(): String = mimeType

    @Throws(AuthFailureError::class)
    override fun getBody(): ByteArray {
        val bos = ByteArrayOutputStream()
        val dos = DataOutputStream(bos)
        try {
            // Populate text parameters
            val params = getParams()
            for ((key, value) in params) {
                buildTextPart(dos, key, value)
            }

            // Populate file parameters (DataParts)
            val byteData = getByteData()
            for ((key, value) in byteData) {
                buildDataPart(dos, value, key)
            }

            dos.writeBytes("--$boundary--\r\n")
            return bos.toByteArray()
        } catch (e: IOException) {
            e.printStackTrace()
            throw AuthFailureError("IOException while building body: ${e.message}", e)
        }
    }

    @Throws(IOException::class)
    private fun buildTextPart(dataOutputStream: DataOutputStream, parameterName: String, parameterValue: String) {
        dataOutputStream.writeBytes("--$boundary\r\n")
        dataOutputStream.writeBytes("Content-Disposition: form-data; name=\"$parameterName\"\r\n")
        dataOutputStream.writeBytes("Content-Type: text/plain; charset=UTF-8\r\n\r\n")
        dataOutputStream.write(parameterValue.toByteArray(Charsets.UTF_8))
        dataOutputStream.writeBytes("\r\n")
    }

    @Throws(IOException::class)
    private fun buildDataPart(dataOutputStream: DataOutputStream, dataFile: DataPart, inputName: String) {
        dataOutputStream.writeBytes("--$boundary\r\n")
        dataOutputStream.writeBytes("Content-Disposition: form-data; name=\"$inputName\"; filename=\"" + dataFile.fileName + "\"\r\n")
        if (dataFile.type != null && dataFile.type!!.trim().isNotEmpty()) {
            dataOutputStream.writeBytes("Content-Type: " + dataFile.type + "\r\n")
        }
        dataOutputStream.writeBytes("Content-Transfer-Encoding: binary\r\n\r\n")
        dataOutputStream.write(dataFile.content)
        dataOutputStream.writeBytes("\r\n")
    }

    override fun parseNetworkResponse(response: NetworkResponse): Response<NetworkResponse> {
        return Response.success(response, HttpHeaderParser.parseCacheHeaders(response))
    }

    override fun deliverResponse(response: NetworkResponse) {
        mListener.onResponse(response)
    }

    abstract override fun getParams(): MutableMap<String, String>
    abstract fun getByteData(): MutableMap<String, DataPart>

    class DataPart {
        var fileName: String? = null
        var content: ByteArray? = null
        var type: String? = null

        constructor() {}
        constructor(fileName: String?, content: ByteArray?) {
            this.fileName = fileName
            this.content = content
        }

        constructor(fileName: String?, content: ByteArray?, type: String?) {
            this.fileName = fileName
            this.content = content
            this.type = type
        }
    }
}
// --- End of VolleyMultipartRequest Class ---


class PersDetails2Activity : AppCompatActivity() {

    // UI elements for teacher details (lateinit for initialization in onCreate)
    private lateinit var domainCategorySpinner: Spinner
    private lateinit var skillsTeachEt: EditText
    private lateinit var experienceEt: EditText
    private lateinit var descriptionEt: EditText
    private lateinit var submitButton: Button
    private lateinit var backButton: ImageButton

    // Data from previous activity (PersDetailsActivity) - these are properties of the Activity
    private var userEmail: String? = null
    private var userName: String? = null
    // Removed: private var userPhoneNumber: String? = null // Phone number is NOT passed or updated via this flow
    private var userProfilePictureUri: Uri? = null
    private var userLearningDomain: String? = null // User's own occupation/domain from PersDetailsActivity
    private var userSkillsToLearn: String? = null
    private var userLearningLevel: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pers_details2)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Retrieve ALL data from the Intent (from PersDetailsActivity)
        userEmail = intent.getStringExtra("email")
        userName = intent.getStringExtra("name")
        // Removed: userPhoneNumber = intent.getStringExtra("phone_no") // Do not retrieve phone number
        val profileUriString = intent.getStringExtra("profile_picture_uri")
        userProfilePictureUri = profileUriString?.let { Uri.parse(it) }
        userLearningDomain = intent.getStringExtra("domain") // Key "domain" from PersDetailsActivity
        userSkillsToLearn = intent.getStringExtra("skills_to_learn")
        userLearningLevel = intent.getStringExtra("learning_level")
        Log.d("PersDetails2_Debug", "Received in PersDetails2Activity onCreate:")
        Log.d("PersDetails2_Debug", "User Email: $userEmail")
        Log.d("PersDetails2_Debug", "User Name: $userName")
        Log.d("PersDetails2_Debug", "User Profile URI: $userProfilePictureUri")
        Log.d("PersDetails2_Debug", "User Learning Domain: $userLearningDomain")
        Log.d("PersDetails2_Debug", "User Skills to Learn: $userSkillsToLearn")
        Log.d("PersDetails2_Debug", "User Learning Level: $userLearningLevel")

        // Critical check: if email is missing, we can't proceed.
        if (userEmail == null) {
            Toast.makeText(this, "Error: User email not found. Please log in again.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Initialize UI elements from activity_pers_details2.xml layout
        domainCategorySpinner = findViewById(R.id.pd2_spinner_category)
        skillsTeachEt = findViewById(R.id.pd2_edit_skills_teach)
        experienceEt = findViewById(R.id.pd2_edit_experience)
        descriptionEt = findViewById(R.id.pd2_edit_description)
        submitButton = findViewById(R.id.pd2_btn_next)
        backButton = findViewById(R.id.pd2_btn_back)

        // Set up Spinners
        setupDomainCategorySpinner()

        // Set up click listeners
        submitButton.setOnClickListener {
            submitAllUserDetails()
        }
        backButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupDomainCategorySpinner() {
        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.skills_to_learn_options, // Using 'occupation_options' for teaching categories as well
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        domainCategorySpinner.adapter = adapter
    }

    private fun submitAllUserDetails() {
        // Retrieve teacher details directly from UI elements.
        val teacherDomainFromUI = domainCategorySpinner.selectedItem?.toString()
        val skillsToTeachFromUI = skillsTeachEt.text.toString().trim()
        val experienceFromUI = experienceEt.text.toString().trim()
        val descriptionFromUI = descriptionEt.text.toString().trim()

        val teacherDomainHint = resources.getStringArray(R.array.occupation_options)[0].trim()

        // Determine if teaching details are being provided based on UI input (all fields must be non-blank/non-hint)
        val isProvidingTeachingDetailsInUI = teacherDomainFromUI != null && teacherDomainFromUI != teacherDomainHint &&
                skillsToTeachFromUI.isNotBlank() &&
                experienceFromUI.isNotBlank() &&
                descriptionFromUI.isNotBlank()

        // --- Start Basic Validations ---
        // Validate user profile fields (received from PersDetailsActivity)
        // Removed userPhoneNumber.isNullOrBlank() from this validation, as it's not managed here.
        if (userName.isNullOrBlank() || userLearningDomain.isNullOrBlank() ||
            userSkillsToLearn.isNullOrBlank() || userLearningLevel.isNullOrBlank()) {
            Toast.makeText(this, "Please go back and fill all required personal details (name, domain, skills to learn, level).", Toast.LENGTH_LONG).show()
            return
        }

        // Validate teacher details ONLY if user has started filling them
        if (isProvidingTeachingDetailsInUI) {
            // Specific validation for teaching fields
            if (teacherDomainFromUI == null || teacherDomainFromUI == teacherDomainHint ||
                skillsToTeachFromUI.isBlank() || experienceFromUI.isBlank() || descriptionFromUI.isBlank()) {
                Toast.makeText(this, "Please complete all required teacher details if you wish to teach.", Toast.LENGTH_LONG).show()
                return
            }
        }
        // --- End Basic Validations ---


        val url = "https://ngkjx5pt-80.inc1.devtunnels.ms/skillora-backend/update_user_profile.php" // Your PHP endpoint

        val request = object : VolleyMultipartRequest(
            Method.POST, url,
            Response.Listener { response ->
                val result = String(response.data)
                Log.d("UnifiedUpdate", "Response: $result")
                try {
                    val jsonResponse = JSONObject(result)
                    if (jsonResponse.getBoolean("status")) {
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_LONG).show()
                        // On success, navigate to the main page and clear back stack
                        startActivity(Intent(this, MainPageActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        })
                        finish() // Finish this activity
                    } else {
                        Toast.makeText(this, "Error: ${jsonResponse.getString("message")}", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Log.e("UnifiedUpdate", "JSON parsing error from server: ${e.message}", e)
                    Toast.makeText(this, "Server responded with invalid data. Please try again.", Toast.LENGTH_LONG).show()
                }
            },
            Response.ErrorListener { error ->
                Log.e("UnifiedUpdate", "Volley error: ${error.message}", error)
                Toast.makeText(this, "Network error: ${error.message ?: "Could not connect to server."}", Toast.LENGTH_LONG).show()
            }) {

            @Throws(AuthFailureError::class)
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                // User details for 'users' table (accessed via activity properties)
                params["email"] = userEmail ?: ""
                params["name"] = userName ?: ""
                // Removed: params["phoneno"] = userPhoneNumber ?: "" // DO NOT SEND PHONENO, it's not being updated here
                params["user_domain"] = userLearningDomain ?: "" // This maps to 'domain' in users table
                params["skills_to_learn"] = userSkillsToLearn ?: ""
                params["learning_level"] = userLearningLevel ?: ""

                // Teacher details for 'teacher_details' table (accessed via captured local variables)
                if (isProvidingTeachingDetailsInUI) {
                    params["teacher_domain"] = teacherDomainFromUI ?: "" // This maps to 'domain' in teacher_details table
                    params["course_name"] = skillsToTeachFromUI
                    params["experience"] = experienceFromUI
                    params["description"] = descriptionFromUI
                }

                return params
            }

            @Throws(AuthFailureError::class)
            override fun getByteData(): MutableMap<String, VolleyMultipartRequest.DataPart> {
                val params = HashMap<String, VolleyMultipartRequest.DataPart>()
                userProfilePictureUri?.let { uri ->
                    try {
                        contentResolver.openInputStream(uri)?.use { inputStream ->
                            val imageBytes = inputStream.readBytes()
                            val filename = getFileName(uri) // Get a suitable filename
                            params["profile_picture"] = VolleyMultipartRequest.DataPart(filename, imageBytes, "image/jpeg")
                        }
                    } catch (e: IOException) {
                        Log.e("UnifiedUpdate", "Error reading image URI for upload: ${e.message}", e)
                        // This error will be caught by Volley's general error listener and shown in Toast.
                    }
                }
                return params
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    // Helper function to get a more descriptive filename from a Uri
    private fun getFileName(uri: Uri): String {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = contentResolver.query(uri, null, null, null, null)
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    val columnIndex = cursor.getColumnIndex("_display_name")
                    if (columnIndex != -1) {
                        result = cursor.getString(columnIndex)
                    }
                }
            } finally {
                cursor?.close()
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/')
            if (cut != -1) {
                result = result?.substring(cut!! + 1)
            }
        }
        return result ?: "profile_image.jpg"
    }
}