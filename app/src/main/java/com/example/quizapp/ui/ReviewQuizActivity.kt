package com.example.quizapp.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.quizapp.adapter.ReviewAdapter
import com.example.quizapp.adapter.ReviewItem
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.databinding.ActivityReviewQuizBinding
import kotlinx.coroutines.launch

class ReviewQuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReviewQuizBinding
    private val db by lazy { AppDatabase.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReviewQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val quizId = intent.getLongExtra("quizId", -1)
        val userAnswersJson = intent.getStringExtra("userAnswersJson") ?: ""
        val quizTitle = intent.getStringExtra("quizTitle") ?: "Review"

        binding.textQuizTitle.text = "Review: $quizTitle"

        loadReviewData(quizId, userAnswersJson)
    }

    private fun loadReviewData(quizId: Long, answersJson: String) {
        // Parse answersJson "index:choice,index:choice"
        val answersMap = if (answersJson.isNotEmpty()) {
            answersJson.split(",").associate {
                val parts = it.split(":")
                parts[0].toInt() to parts[1].toInt()
            }
        } else emptyMap()

        lifecycleScope.launch {
            val questions = db.questionDao().getForQuiz(quizId)
            val reviewItems = questions.mapIndexed { index, question ->
                ReviewItem(
                    question = question,
                    userChoiceIndex = answersMap[index] ?: -1
                )
            }

            binding.recyclerReview.layoutManager = LinearLayoutManager(this@ReviewQuizActivity)
            binding.recyclerReview.adapter = ReviewAdapter(reviewItems)
        }
    }
}
