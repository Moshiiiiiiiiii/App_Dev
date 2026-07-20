package com.example.quizapp.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.data.Question
import com.example.quizapp.databinding.ActivityAddQuestionBinding
import kotlinx.coroutines.launch

class AddQuestionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddQuestionBinding
    private val db by lazy { AppDatabase.getInstance(this) }
    private var quizId: Long = -1
    private var questionCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddQuestionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        quizId = intent.getLongExtra("quizId", -1)
        val quizTitle = intent.getStringExtra("quizTitle") ?: ""
        binding.textQuizTitle.text = "Quiz: $quizTitle"

        refreshCount()

        binding.buttonAddQuestion.setOnClickListener { addQuestion() }
        binding.buttonFinish.setOnClickListener { finish() }
    }

    private fun refreshCount() {
        lifecycleScope.launch {
            questionCount = db.questionDao().countForQuiz(quizId)
            binding.textQuestionCount.text = "Questions added: $questionCount"
        }
    }

    private fun addQuestion() {
        val text = binding.editQuestionText.text.toString().trim()
        val a = binding.editOptionA.text.toString().trim()
        val b = binding.editOptionB.text.toString().trim()
        val c = binding.editOptionC.text.toString().trim()
        val d = binding.editOptionD.text.toString().trim()
        val correctIndex = binding.radioGroupCorrect.let {
            when (it.checkedRadioButtonId) {
                binding.radioA.id -> 0
                binding.radioB.id -> 1
                binding.radioC.id -> 2
                binding.radioD.id -> 3
                else -> -1
            }
        }

        if (text.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
            Toast.makeText(this, "Fill in the question and all four options", Toast.LENGTH_SHORT).show()
            return
        }
        if (correctIndex == -1) {
            Toast.makeText(this, "Select the correct answer", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            db.questionDao().insert(
                Question(
                    quizId = quizId,
                    text = text,
                    optionA = a,
                    optionB = b,
                    optionC = c,
                    optionD = d,
                    correctIndex = correctIndex
                )
            )
            clearForm()
            refreshCount()
            Toast.makeText(this@AddQuestionActivity, "Question added", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearForm() {
        binding.editQuestionText.text.clear()
        binding.editOptionA.text.clear()
        binding.editOptionB.text.clear()
        binding.editOptionC.text.clear()
        binding.editOptionD.text.clear()
        binding.radioGroupCorrect.clearCheck()
    }
}
