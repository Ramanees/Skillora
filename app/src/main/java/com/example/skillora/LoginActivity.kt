package com.example.skillora

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.*

class LoginActivity : AppCompatActivity() {

    private lateinit var emailEt: EditText    // id: textView2
    private lateinit var passwordEt: EditText // id: textView3
    private lateinit var loginBtn: Button     // id: button
    private lateinit var tvSignUp: TextView   // id: textView5 (Sign up)
    private lateinit var progressBar: ProgressBar

    private val job = Job()
    private val uiScope = CoroutineScope(Dispatchers.Main + job)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        // inset handling
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        setupActions()
    }

    private fun bindViews() {
        emailEt = findViewById(R.id.textView2)
        passwordEt = findViewById(R.id.textView3)
        loginBtn = findViewById(R.id.button)
        tvSignUp = findViewById(R.id.textView5) // Sign up TextView

        progressBar = ProgressBar(this).apply {
            isIndeterminate = true
            visibility = View.GONE
        }
    }

    private fun setupActions() {
        // IME action
        passwordEt.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else false
        }

        loginBtn.setOnClickListener { attemptLogin() }

        // 🔹 Sign up click → open SignupActivity
        tvSignUp.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }

    private fun attemptLogin() {
        val email = emailEt.text?.toString()?.trim().orEmpty()
        val password = passwordEt.text?.toString()?.trim().orEmpty()

        if (!isValidEmail(email)) {
            emailEt.error = "Enter a valid email"
            return
        }
        if (password.isEmpty()) {
            passwordEt.error = "Password is required"
            return
        }

        setLoading(true)

        uiScope.launch {
            val result = withContext(Dispatchers.IO) {
                safeApiCall {
                    NetworkModule.api.login(email, password)
                }
            }
            handleLoginResult(result)
        }
    }

    private fun handleLoginResult(result: ApiResult<LoginResponse>) {
        setLoading(false)
        when (result) {
            is ApiResult.Success -> {
                val body = result.data
                if (body.status.equals("success", ignoreCase = true) && body.data != null) {
                    // ✅ body.data will now work
                    saveUserToPrefs(body.data.user_id, body.data.user_name, body.data.user_email)
                    Toast.makeText(this, body.message, Toast.LENGTH_SHORT).show()

                    // --- CORRECTED CODE BLOCK ---
                    val userEmailFromResponse = body.data.user_email
                    val intent = Intent(this@LoginActivity, MainPageActivity::class.java).apply {
                        putExtra("USER_EMAIL", userEmailFromResponse)
                    }
                    startActivity(intent)
                    finish()
                    // --- END CORRECTED CODE BLOCK ---
                } else {
                    Toast.makeText(this, body.message.ifBlank { "Login failed" }, Toast.LENGTH_LONG).show()
                }
            }
            is ApiResult.Error -> {
                Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
            }
            else -> {
                Toast.makeText(this, "Network Problem", Toast.LENGTH_LONG).show()
            }
        }
    }


    private fun setLoading(loading: Boolean) {
        loginBtn.isEnabled = !loading
        loginBtn.text = if (loading) "Signing in..." else "Login"
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun saveUserToPrefs(id: Int, name: String, email: String) {
        getSharedPreferences("skillora_prefs", Context.MODE_PRIVATE).edit {
            putInt("user_id", id)
            putString("user_name", name)
            putString("user_email", email)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }
}