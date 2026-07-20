package com.example.quizapp.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.data.Role
import com.example.quizapp.data.User
import com.example.quizapp.databinding.ActivityCreateAccountBinding
import kotlinx.coroutines.launch

class CreateAccountActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateAccountBinding
    private val db by lazy { AppDatabase.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateAccountBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonCreate.setOnClickListener { createAccount() }
        binding.textBackToLogin.setOnClickListener { finish() }
    }

    private fun createAccount() {
        val fullName = binding.editFullName.text.toString().trim()
        val username = binding.editUsername.text.toString().trim()
        val password = binding.editPassword.text.toString().trim()

        // Restricted to Student role as per requirements
        val role = Role.STUDENT

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }
        if (password.length < 4) {
            Toast.makeText(this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val existing = db.userDao().findByUsername(username)
            if (existing != null) {
                Toast.makeText(this@CreateAccountActivity, "Username already taken", Toast.LENGTH_SHORT).show()
                return@launch
            }

            db.userDao().insert(
                User(
                    username = username,
                    password = password,
                    fullName = fullName,
                    role = role
                )
            )
            Toast.makeText(
                this@CreateAccountActivity,
                "Account created for $fullName",
                Toast.LENGTH_SHORT
            ).show()
            finish()
        }
    }
}
