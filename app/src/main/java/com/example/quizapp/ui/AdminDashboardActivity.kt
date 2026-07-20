package com.example.quizapp.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.quizapp.databinding.ActivityAdminDashboardBinding
import com.example.quizapp.util.Session

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.textWelcome.text = "Welcome, ${Session.currentUser?.fullName ?: "Admin"}"

        binding.buttonCreateQuiz.setOnClickListener {
            startActivity(Intent(this, CreateQuizActivity::class.java))
        }
        binding.buttonMyQuizzes.setOnClickListener {
            startActivity(Intent(this, MyQuizzesActivity::class.java))
        }
        binding.buttonCreateAccount.setOnClickListener {
            startActivity(Intent(this, CreateAccountActivity::class.java))
        }
        binding.buttonManageAccounts.setOnClickListener {
            startActivity(Intent(this, ManageAccountsActivity::class.java))
        }
        binding.buttonLogout.setOnClickListener {
            Session.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
