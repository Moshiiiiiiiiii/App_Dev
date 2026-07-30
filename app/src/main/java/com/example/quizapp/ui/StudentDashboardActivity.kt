package com.example.quizapp.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.quizapp.databinding.ActivityStudentDashboardBinding
import com.example.quizapp.util.Session

class StudentDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.textWelcome.text = "Welcome, ${Session.currentUser?.fullName ?: "Student"}"

        binding.buttonTakeQuiz.setOnClickListener {
            startActivity(Intent(this, QuizListActivity::class.java))
        }
        binding.buttonMyResults.setOnClickListener {
            startActivity(Intent(this, MyResultsActivity::class.java))
        }
        binding.buttonLogout.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Sign Out")
                .setMessage("Are you sure you want to sign out?")
                .setPositiveButton("Sign Out") { _, _ ->
                    Session.logout()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}
