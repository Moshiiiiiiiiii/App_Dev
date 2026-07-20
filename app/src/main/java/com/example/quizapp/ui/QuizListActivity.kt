package com.example.quizapp.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.quizapp.adapter.SimpleListAdapter
import com.example.quizapp.adapter.SimpleRow
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.data.Quiz
import com.example.quizapp.databinding.ActivityQuizListBinding
import kotlinx.coroutines.launch

class QuizListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizListBinding
    private val db by lazy { AppDatabase.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerQuizzes.layoutManager = LinearLayoutManager(this)
        loadQuizzes()
    }

    private fun loadQuizzes() {
        lifecycleScope.launch {
            val quizzes = db.quizDao().getAll()
            val rows = quizzes.map { quiz ->
                val count = db.questionDao().countForQuiz(quiz.id)
                SimpleRow(
                    title = quiz.title,
                    subtitle = "By ${quiz.createdByName} · $count question(s)",
                    tag = quiz
                )
            }

            binding.recyclerQuizzes.adapter = SimpleListAdapter(rows) { row ->
                val quiz = row.tag as Quiz
                val intent = Intent(this@QuizListActivity, TakeQuizActivity::class.java)
                intent.putExtra("quizId", quiz.id)
                startActivity(intent)
            }
            binding.textEmpty.visibility = if (rows.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }
    }
}
