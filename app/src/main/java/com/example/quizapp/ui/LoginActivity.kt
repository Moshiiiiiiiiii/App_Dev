package com.example.quizapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.data.Role
import com.example.quizapp.databinding.ActivityLoginBinding
import com.example.quizapp.util.Session
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val db by lazy { AppDatabase.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.textHint.text =
            "Default Admin: ${AppDatabase.DEFAULT_ADMIN_USERNAME} / ${AppDatabase.DEFAULT_ADMIN_PASSWORD}\n" +
            "Default Teacher: ${AppDatabase.DEFAULT_TEACHER_USERNAME} / ${AppDatabase.DEFAULT_TEACHER_PASSWORD}"

        binding.buttonLogin.setOnClickListener { attemptLogin() }
        binding.textRegister.setOnClickListener {
            startActivity(Intent(this, CreateAccountActivity::class.java))
        }
    }

    private fun attemptLogin() {
        val username = binding.editUsername.text.toString().trim()
        val password = binding.editPassword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Enter username and password", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val user = db.userDao().login(username, password)
            if (user == null) {
                Toast.makeText(this@LoginActivity, "Invalid username or password", Toast.LENGTH_SHORT).show()
                return@launch
            }
            Session.currentUser = user
            val intent = when (user.role) {
                Role.ADMIN -> Intent(this@LoginActivity, AdminDashboardActivity::class.java)
                Role.TEACHER -> Intent(this@LoginActivity, TeacherDashboardActivity::class.java)
                Role.STUDENT -> Intent(this@LoginActivity, StudentDashboardActivity::class.java)
            }
            startActivity(intent)
            finish()
        }
    }
}
