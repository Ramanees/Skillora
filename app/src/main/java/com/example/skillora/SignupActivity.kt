package com.example.skillora

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.*


class SignupActivity : AppCompatActivity() {

    private lateinit var etName: EditText      // textView2
    private lateinit var etEmail: EditText     // textView3
    private lateinit var etPassword: EditText  // textView9
    private lateinit var etPhone: EditText     // textView11
    private lateinit var btnSignup: Button     // button
    private lateinit var tvLogin: TextView     // textView5

    private val job = Job()
    private val uiScope = CoroutineScope(Dispatchers.Main + job)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signup)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // bind views
        etName = findViewById(R.id.textView2)
        etEmail = findViewById(R.id.textView3)
        etPassword = findViewById(R.id.textView9)
        etPhone = findViewById(R.id.textView11)
        btnSignup = findViewById(R.id.button)
        tvLogin = findViewById(R.id.textView5)

        btnSignup.setOnClickListener { attemptSignup() }
        tvLogin.setOnClickListener { finish() } // go back to login
    }

    private fun attemptSignup() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val phone = etPhone.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            return
        }

        uiScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    NetworkModule.api.register(name, email, password, phone)
                }

                if (response.isSuccessful && response.body()?.status == "success") {
                    Toast.makeText(this@SignupActivity, "Signup successful!", Toast.LENGTH_LONG).show()
                    val intentToPersDetails = Intent(this@SignupActivity, PersDetailsActivity::class.java)
                    intentToPersDetails.putExtra("email", etEmail.text.toString())
                    startActivity(intentToPersDetails)
                    finish() // Back to login
                } else {
                    Toast.makeText(
                        this@SignupActivity,
                           response.body()?.message ?: "Signup failed",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@SignupActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }
}
