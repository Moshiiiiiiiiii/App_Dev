package com.example.quizapp.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.quizapp.R
import com.example.quizapp.databinding.ActivityTeacherDashboardBinding
import com.example.quizapp.ui.fragment.DashboardHomeFragment
import com.example.quizapp.ui.fragment.MyQuizzesFragment
import com.example.quizapp.ui.fragment.PublishExamsFragment
import com.example.quizapp.ui.fragment.StudentScoresFragment
import com.example.quizapp.util.Session

class TeacherDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTeacherDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTeacherDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.textWelcome.text = "Welcome, ${Session.currentUser?.fullName ?: "Teacher"}"

        setupNavigation()
        setupListeners()

        // Set default fragment
        if (savedInstanceState == null) {
            replaceFragment(DashboardHomeFragment())
        }
    }

    private fun setupNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    replaceFragment(DashboardHomeFragment())
                    true
                }
                R.id.nav_my_quizzes -> {
                    replaceFragment(MyQuizzesFragment())
                    true
                }
                R.id.nav_publish -> {
                    replaceFragment(PublishExamsFragment())
                    true
                }
                R.id.nav_scores -> {
                    replaceFragment(StudentScoresFragment())
                    true
                }
                else -> false
            }
        }
        
        // Disable the placeholder item click
        binding.bottomNavigation.menu.findItem(R.id.nav_placeholder).isEnabled = false
    }

    private fun setupListeners() {
        binding.fabCreateQuiz.setOnClickListener {
            startActivity(Intent(this, CreateQuizActivity::class.java))
        }

        binding.buttonLogout.setOnClickListener {
            AlertDialog.Builder(this)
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

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
