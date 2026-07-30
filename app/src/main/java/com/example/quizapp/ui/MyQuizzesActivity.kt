package com.example.quizapp.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.quizapp.adapter.SimpleListAdapter
import com.example.quizapp.adapter.SimpleRow
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.databinding.ActivityMyQuizzesBinding
import com.example.quizapp.util.Session
import kotlinx.coroutines.launch

class MyQuizzesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyQuizzesBinding
    private val db by lazy { AppDatabase.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyQuizzesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerQuizzes.layoutManager = LinearLayoutManager(this)
        loadQuizzes()
    }

    private fun loadQuizzes() {
        val user = Session.currentUser ?: return
        lifecycleScope.launch {
            val quizzes = db.quizDao().getByCreator(user.id)
            val rows = quizzes.map { quiz ->
                val typeLabel = if (quiz.type == com.example.quizapp.data.QuizType.EXAM) "[EXAM]" else "[QUIZ]"
                SimpleRow(
                    title = "$typeLabel ${quiz.title}",
                    subtitle = quiz.description.ifEmpty { "No description" },
                    tag = quiz
                )
            }
            binding.recyclerQuizzes.adapter = SimpleListAdapter(rows) { row ->
                val quiz = row.tag as com.example.quizapp.data.Quiz
                val intent = Intent(this@MyQuizzesActivity, AddQuestionActivity::class.java)
                intent.putExtra("quizId", quiz.id)
                intent.putExtra("quizTitle", quiz.title)
                startActivity(intent)
            }
            binding.textEmpty.visibility = if (rows.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        loadQuizzes()
    }
}
