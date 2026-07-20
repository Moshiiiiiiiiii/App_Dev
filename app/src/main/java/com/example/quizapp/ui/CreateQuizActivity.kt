package com.example.quizapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.data.Quiz
import com.example.quizapp.databinding.ActivityCreateQuizBinding
import com.example.quizapp.util.Session
import kotlinx.coroutines.launch

class CreateQuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateQuizBinding
    private val db by lazy { AppDatabase.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonNext.setOnClickListener { createQuizAndContinue() }
    }

    private fun createQuizAndContinue() {
        val title = binding.editTitle.text.toString().trim()
        val description = binding.editDescription.text.toString().trim()
        val timeLimitStr = binding.editTimeLimit.text.toString().trim()
        val timeLimit = timeLimitStr.toIntOrNull() ?: 0

        if (title.isEmpty()) {
            Toast.makeText(this, "Enter a quiz title", Toast.LENGTH_SHORT).show()
            return
        }

        val user = Session.currentUser ?: return

        lifecycleScope.launch {
            val quizId = db.quizDao().insert(
                Quiz(
                    title = title,
                    description = description,
                    createdByUserId = user.id,
                    createdByName = user.fullName,
                    timeLimitMinutes = timeLimit
                )
            )
            Toast.makeText(this@CreateQuizActivity, "Quiz created. Now add questions.", Toast.LENGTH_SHORT).show()
            val intent = Intent(this@CreateQuizActivity, AddQuestionActivity::class.java)
            intent.putExtra("quizId", quizId)
            intent.putExtra("quizTitle", title)
            startActivity(intent)
            finish()
        }
    }
}
