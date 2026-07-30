package com.example.quizapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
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

        setupListeners()
    }

    private fun setupListeners() {
        binding.buttonManageTeachers.setOnClickListener {
            val intent = Intent(this, ManageAccountsActivity::class.java)
            intent.putExtra("role", "TEACHER")
            startActivity(intent)
        }
        binding.buttonManageStudents.setOnClickListener {
            val intent = Intent(this, ManageAccountsActivity::class.java)
            intent.putExtra("role", "STUDENT")
            startActivity(intent)
        }
        binding.buttonManageSubjects.setOnClickListener {
            Toast.makeText(this, "Manage Subjects coming soon", Toast.LENGTH_SHORT).show()
        }
        binding.buttonViewReports.setOnClickListener {
            Toast.makeText(this, "View Reports coming soon", Toast.LENGTH_SHORT).show()
        }
        binding.buttonBackup.setOnClickListener {
            Toast.makeText(this, "Database Backup started...", Toast.LENGTH_SHORT).show()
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
}
