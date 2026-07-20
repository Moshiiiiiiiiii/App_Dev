package com.example.quizapp.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.quizapp.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val score = intent.getIntExtra("score", 0)
        val total = intent.getIntExtra("total", 0)
        val quizTitle = intent.getStringExtra("quizTitle") ?: ""
        val percent = if (total > 0) (score * 100 / total) else 0

        binding.textQuizTitle.text = quizTitle
        binding.textScore.text = "$score / $total"
        binding.textPercent.text = "$percent%"

        binding.textFeedback.text = when {
            percent >= 90 -> "Excellent work!"
            percent >= 70 -> "Great job!"
            percent >= 50 -> "Good effort, keep practicing."
            else -> "Keep studying, you'll get there."
        }

        binding.buttonDone.setOnClickListener {
            val intent = Intent(this, StudentDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}
