package com.example.quizapp.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.quizapp.adapter.SimpleListAdapter
import com.example.quizapp.adapter.SimpleRow
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.databinding.ActivityMyResultsBinding
import com.example.quizapp.util.Session
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

class MyResultsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyResultsBinding
    private val db by lazy { AppDatabase.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyResultsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerResults.layoutManager = LinearLayoutManager(this)
        loadResults()
    }

    private fun loadResults() {
        val user = Session.currentUser ?: return
        lifecycleScope.launch {
            val results = db.resultDao().getForStudent(user.id)
            val dateFormat = SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault())
            val rows = results.map {
                val percent = if (it.totalQuestions > 0) (it.score * 100 / it.totalQuestions) else 0
                SimpleRow(
                    title = it.quizTitle,
                    subtitle = "Score: ${it.score}/${it.totalQuestions} ($percent%) · ${dateFormat.format(Date(it.timestamp))}",
                    tag = it
                )
            }
            binding.recyclerResults.adapter = SimpleListAdapter(rows) { row ->
                val result = row.tag as com.example.quizapp.data.QuizResult
                val intent = Intent(this@MyResultsActivity, ReviewQuizActivity::class.java)
                intent.putExtra("quizId", result.quizId)
                intent.putExtra("quizTitle", result.quizTitle)
                intent.putExtra("userAnswersJson", result.userAnswersJson)
                startActivity(intent)
            }
            binding.textEmpty.visibility = if (rows.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }
    }
}
