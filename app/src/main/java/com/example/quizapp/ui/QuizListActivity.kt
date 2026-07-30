package com.example.quizapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.quizapp.adapter.AvailableQuizAdapter
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.data.Quiz
import com.example.quizapp.data.QuizType
import com.example.quizapp.databinding.ActivityQuizListBinding
import com.example.quizapp.util.Session
import kotlinx.coroutines.launch

class QuizListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizListBinding
    private val db by lazy { AppDatabase.getInstance(this) }
    private lateinit var adapter: AvailableQuizAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadQuizzes()
    }

    private fun setupRecyclerView() {
        adapter = AvailableQuizAdapter(emptyList(), emptyMap()) { quiz ->
            showStartConfirmation(quiz)
        }
        binding.recyclerQuizzes.layoutManager = LinearLayoutManager(this)
        binding.recyclerQuizzes.adapter = adapter
    }

    private fun loadQuizzes() {
        lifecycleScope.launch {
            val allQuizzes = db.quizDao().getAll()
            val currentTimestamp = System.currentTimeMillis()
            
            // Filter: Quizzes with scheduledDate <= currentTimestamp (or scheduledDate == 0)
            val availableQuizzes = allQuizzes.filter { 
                it.scheduledDate == 0L || it.scheduledDate <= currentTimestamp 
            }
            
            val counts = mutableMapOf<Long, Int>()
            availableQuizzes.forEach { quiz ->
                counts[quiz.id] = db.questionDao().countForQuiz(quiz.id)
            }
            
            adapter.submitList(availableQuizzes, counts)
            binding.textEmpty.visibility = if (availableQuizzes.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun showStartConfirmation(quiz: Quiz) {
        val user = Session.currentUser ?: return
        
        lifecycleScope.launch {
            // Check if already answered
            val existingResult = db.resultDao().getResultForStudent(quiz.id, user.id)
            if (existingResult != null) {
                AlertDialog.Builder(this@QuizListActivity)
                    .setTitle("Already Answered")
                    .setMessage("You have already completed this ${if (quiz.type == QuizType.EXAM) "Exam" else "Quiz"}. You cannot retake it.")
                    .setPositiveButton("OK", null)
                    .show()
                return@launch
            }

            val questionCount = db.questionDao().countForQuiz(quiz.id)
            val typeLabel = if (quiz.type == QuizType.EXAM) "Exam" else "Quiz"
            
            AlertDialog.Builder(this@QuizListActivity)
                .setTitle("Start $typeLabel")
                .setMessage("Title: ${quiz.title}\nQuestions: $questionCount\nTime Limit: ${if (quiz.timeLimitMinutes > 0) "${quiz.timeLimitMinutes} min" else "No limit"}\n\nAre you ready to begin?")
                .setPositiveButton("Start Now") { _, _ ->
                    val intent = Intent(this@QuizListActivity, TakeQuizActivity::class.java)
                    intent.putExtra("quizId", quiz.id)
                    startActivity(intent)
                }
                .setNegativeButton("Maybe Later", null)
                .show()
        }
    }
}
