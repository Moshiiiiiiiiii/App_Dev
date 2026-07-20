package com.example.quizapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.data.Question
import com.example.quizapp.data.Quiz
import com.example.quizapp.data.QuizResult
import com.example.quizapp.databinding.ActivityTakeQuizBinding
import com.example.quizapp.util.Session
import kotlinx.coroutines.launch

class TakeQuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTakeQuizBinding
    private val db by lazy { AppDatabase.getInstance(this) }

    private var quiz: Quiz? = null
    private var questions: List<Question> = emptyList()
    private var currentIndex = 0
    private val userAnswers = mutableMapOf<Int, Int>() // question index -> chosen option index

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTakeQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val quizId = intent.getLongExtra("quizId", -1)

        lifecycleScope.launch {
            quiz = db.quizDao().getById(quizId)
            questions = db.questionDao().getForQuiz(quizId)
            binding.textQuizTitle.text = quiz?.title ?: "Quiz"

            if (questions.isEmpty()) {
                Toast.makeText(this@TakeQuizActivity, "This quiz has no questions yet", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            showQuestion(0)
        }

        binding.buttonNext.setOnClickListener { onNextClicked() }
        binding.buttonPrevious.setOnClickListener { onPreviousClicked() }
    }

    private fun showQuestion(index: Int) {
        val q = questions[index]
        binding.textProgress.text = "Question ${index + 1} of ${questions.size}"
        binding.textQuestion.text = q.text
        binding.radioA.text = "A. ${q.optionA}"
        binding.radioB.text = "B. ${q.optionB}"
        binding.radioC.text = "C. ${q.optionC}"
        binding.radioD.text = "D. ${q.optionD}"
        binding.radioGroupOptions.clearCheck()

        userAnswers[index]?.let { chosen ->
            val radioId = when (chosen) {
                0 -> binding.radioA.id
                1 -> binding.radioB.id
                2 -> binding.radioC.id
                else -> binding.radioD.id
            }
            binding.radioGroupOptions.check(radioId)
        }

        binding.buttonPrevious.isEnabled = index > 0
        binding.buttonNext.text = if (index == questions.size - 1) "Submit" else "Next"
    }

    private fun saveCurrentAnswer() {
        val checkedId = binding.radioGroupOptions.checkedRadioButtonId
        if (checkedId != -1) {
            val chosenIndex = when (checkedId) {
                binding.radioA.id -> 0
                binding.radioB.id -> 1
                binding.radioC.id -> 2
                else -> 3
            }
            userAnswers[currentIndex] = chosenIndex
        }
    }

    private fun onNextClicked() {
        saveCurrentAnswer()
        if (currentIndex == questions.size - 1) {
            submitQuiz()
        } else {
            currentIndex++
            showQuestion(currentIndex)
        }
    }

    private fun onPreviousClicked() {
        saveCurrentAnswer()
        if (currentIndex > 0) {
            currentIndex--
            showQuestion(currentIndex)
        }
    }

    private fun submitQuiz() {
        var score = 0
        questions.forEachIndexed { index, question ->
            if (userAnswers[index] == question.correctIndex) {
                score++
            }
        }

        val user = Session.currentUser ?: return
        val currentQuiz = quiz ?: return

        lifecycleScope.launch {
            db.resultDao().insert(
                QuizResult(
                    quizId = currentQuiz.id,
                    quizTitle = currentQuiz.title,
                    studentId = user.id,
                    studentName = user.fullName,
                    score = score,
                    totalQuestions = questions.size
                )
            )

            val intent = Intent(this@TakeQuizActivity, ResultActivity::class.java)
            intent.putExtra("score", score)
            intent.putExtra("total", questions.size)
            intent.putExtra("quizTitle", currentQuiz.title)
            startActivity(intent)
            finish()
        }
    }
}
