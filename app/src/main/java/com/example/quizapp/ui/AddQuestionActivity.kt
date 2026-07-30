package com.example.quizapp.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.quizapp.adapter.QuestionListAdapter
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.data.Question
import com.example.quizapp.databinding.ActivityAddQuestionBinding
import com.google.android.material.checkbox.MaterialCheckBox
import kotlinx.coroutines.launch

class AddQuestionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddQuestionBinding
    private val db by lazy { AppDatabase.getInstance(this) }
    private var quizId: Long = -1
    private var editingQuestion: Question? = null
    private lateinit var adapter: QuestionListAdapter

    private lateinit var checkBoxes: List<MaterialCheckBox>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddQuestionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        quizId = intent.getLongExtra("quizId", -1)
        val quizTitle = intent.getStringExtra("quizTitle") ?: ""
        binding.textQuizTitle.text = "Quiz: $quizTitle"

        checkBoxes = listOf(binding.checkA, binding.checkB, binding.checkC, binding.checkD)
        setupCheckBoxes()
        setupRecyclerView()
        refreshList()

        binding.buttonAddQuestion.setOnClickListener { saveQuestion() }
        binding.buttonFinish.setOnClickListener { finish() }
    }

    private fun setupCheckBoxes() {
        checkBoxes.forEachIndexed { index, checkBox ->
            checkBox.setOnCheckedChangeListener { buttonView, isChecked ->
                if (isChecked) {
                    // Uncheck others to make it mutually exclusive
                    checkBoxes.filter { it != buttonView }.forEach { it.isChecked = false }
                }
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = QuestionListAdapter(emptyList(), 
            onEdit = { question -> enterEditMode(question) },
            onDelete = { question -> showDeleteConfirm(question) }
        )
        binding.recyclerQuestions.layoutManager = LinearLayoutManager(this)
        binding.recyclerQuestions.adapter = adapter
    }

    private fun refreshList() {
        lifecycleScope.launch {
            val questions = db.questionDao().getForQuiz(quizId)
            adapter.submitList(questions)
            binding.textQuestionCount.text = "Added Questions (${questions.size})"
        }
    }

    private fun saveQuestion() {
        val text = binding.editQuestionText.text.toString().trim()
        val a = binding.editOptionA.text.toString().trim()
        val b = binding.editOptionB.text.toString().trim()
        val c = binding.editOptionC.text.toString().trim()
        val d = binding.editOptionD.text.toString().trim()
        
        val correctIndex = checkBoxes.indexOfFirst { it.isChecked }

        if (text.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }
        if (correctIndex == -1) {
            Toast.makeText(this, "Please select the correct answer", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            if (editingQuestion != null) {
                // Update mode
                val updated = editingQuestion!!.copy(
                    text = text,
                    optionA = a,
                    optionB = b,
                    optionC = c,
                    optionD = d,
                    correctIndex = correctIndex
                )
                db.questionDao().update(updated)
                Toast.makeText(this@AddQuestionActivity, "Question updated", Toast.LENGTH_SHORT).show()
            } else {
                // Add mode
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
                Toast.makeText(this@AddQuestionActivity, "Question added", Toast.LENGTH_SHORT).show()
            }
            exitEditMode()
            refreshList()
        }
    }

    private fun enterEditMode(question: Question) {
        editingQuestion = question
        binding.textHeader.text = "Editing Question"
        binding.buttonAddQuestion.text = "Update Question"
        
        binding.editQuestionText.setText(question.text)
        binding.editOptionA.setText(question.optionA)
        binding.editOptionB.setText(question.optionB)
        binding.editOptionC.setText(question.optionC)
        binding.editOptionD.setText(question.optionD)
        
        checkBoxes.forEachIndexed { index, checkBox ->
            checkBox.isChecked = (index == question.correctIndex)
        }
        
        // Scroll to top to see the form
        binding.editQuestionText.requestFocus()
    }

    private fun exitEditMode() {
        editingQuestion = null
        binding.textHeader.text = "Add Question"
        binding.buttonAddQuestion.text = "Add Question"
        clearForm()
    }

    private fun clearForm() {
        binding.editQuestionText.text?.clear()
        binding.editOptionA.text?.clear()
        binding.editOptionB.text?.clear()
        binding.editOptionC.text?.clear()
        binding.editOptionD.text?.clear()
        checkBoxes.forEach { it.isChecked = false }
    }

    private fun showDeleteConfirm(question: Question) {
        AlertDialog.Builder(this)
            .setTitle("Delete Question")
            .setMessage("Are you sure you want to delete this question?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    db.questionDao().delete(question)
                    refreshList()
                    Toast.makeText(this@AddQuestionActivity, "Question deleted", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
