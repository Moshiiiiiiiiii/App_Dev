package com.example.quizapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.quizapp.R
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.data.Quiz
import com.example.quizapp.data.QuizType
import com.example.quizapp.databinding.ActivityCreateQuizBinding
import com.example.quizapp.util.Session
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CreateQuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateQuizBinding
    private val db by lazy { AppDatabase.getInstance(this) }
    private var selectedDate: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.editDate.setOnClickListener { showDatePicker() }
        binding.buttonNext.setOnClickListener { createQuizAndContinue() }
    }

    private fun showDatePicker() {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Select Availability Date")
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        picker.addOnPositiveButtonClickListener { selection ->
            selectedDate = selection
            val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(selection))
            binding.editDate.setText(dateStr)
        }
        
        picker.show(supportFragmentManager, "DATE_PICKER")
    }

    private fun createQuizAndContinue() {
        val title = binding.editTitle.text.toString().trim()
        val description = binding.editDescription.text.toString().trim()
        val timeLimitStr = binding.editTimeLimit.text.toString().trim()
        val timeLimit = timeLimitStr.toIntOrNull() ?: 0

        if (title.isEmpty()) {
            Toast.makeText(this, "Enter a title", Toast.LENGTH_SHORT).show()
            return
        }

        val type = if (binding.chipGroupType.checkedChipId == R.id.chipExam) {
            QuizType.EXAM
        } else {
            QuizType.QUIZ
        }

        val user = Session.currentUser ?: return

        lifecycleScope.launch {
            val quizId = db.quizDao().insert(
                Quiz(
                    title = title,
                    description = description,
                    createdByUserId = user.id,
                    createdByName = user.fullName,
                    timeLimitMinutes = timeLimit,
                    type = type,
                    scheduledDate = selectedDate
                )
            )
            val typeLabel = if (type == QuizType.EXAM) "Exam" else "Quiz"
            Toast.makeText(this@CreateQuizActivity, "$typeLabel created. Now add questions.", Toast.LENGTH_SHORT).show()
            
            val intent = Intent(this@CreateQuizActivity, AddQuestionActivity::class.java)
            intent.putExtra("quizId", quizId)
            intent.putExtra("quizTitle", title)
            startActivity(intent)
            finish()
        }
    }
}
