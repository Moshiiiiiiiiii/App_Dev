package com.example.quizapp.ui

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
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
    private var timer: CountDownTimer? = null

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
            
            startTimer()
            showQuestion(0)
        }

        binding.buttonNext.setOnClickListener { onNextClicked() }
        binding.buttonPrevious.setOnClickListener { onPreviousClicked() }
    }

    private fun startTimer() {
        val minutes = quiz?.timeLimitMinutes ?: 0
        if (minutes <= 0) return

        binding.textTimer.visibility = View.VISIBLE
        
        timer = object : CountDownTimer(minutes * 60 * 1000L, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSeconds = millisUntilFinished / 1000
                val mins = totalSeconds / 60
                val secs = totalSeconds % 60
                binding.textTimer.text = String.format("%02d:%02d", mins, secs)
            }

            override fun onFinish() {
                binding.textTimer.text = "00:00"
                Toast.makeText(this@TakeQuizActivity, "Time's up! Submitting...", Toast.LENGTH_LONG).show()
                submitQuiz()
            }
        }.start()
    }

    private fun showQuestion(index: Int) {
        currentIndex = index
        val q = questions[index]
        
        // Update Progress
        binding.textProgress.text = "Question ${index + 1} of ${questions.size}"
        val progress = ((index + 1).toFloat() / questions.size * 100).toInt()
        binding.progressQuiz.setProgress(progress, true)

        binding.textQuestion.text = q.text
        binding.radioA.text = q.optionA
        binding.radioB.text = q.optionB
        binding.radioC.text = q.optionC
        binding.radioD.text = q.optionD
        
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

        binding.buttonPrevious.visibility = if (index > 0) View.VISIBLE else View.INVISIBLE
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
        
        if (userAnswers[currentIndex] == null) {
            Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show()
            return
        }

        if (currentIndex == questions.size - 1) {
            showSubmitConfirmation()
        } else {
            showQuestion(currentIndex + 1)
        }
    }

    private fun onPreviousClicked() {
        saveCurrentAnswer()
        if (currentIndex > 0) {
            showQuestion(currentIndex - 1)
        }
    }

    private fun showSubmitConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Finish Quiz")
            .setMessage("Are you sure you want to submit your answers?")
            .setPositiveButton("Submit") { _, _ -> submitQuiz() }
            .setNegativeButton("Cancel", null)
            .show()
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

        // Serialize answers to string "index:choice,index:choice"
        val answersJson = userAnswers.entries.joinToString(",") { "${it.key}:${it.value}" }

        lifecycleScope.launch {
            db.resultDao().insert(
                QuizResult(
                    quizId = currentQuiz.id,
                    quizTitle = currentQuiz.title,
                    studentId = user.id,
                    studentName = user.fullName,
                    score = score,
                    totalQuestions = questions.size,
                    userAnswersJson = answersJson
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

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}
