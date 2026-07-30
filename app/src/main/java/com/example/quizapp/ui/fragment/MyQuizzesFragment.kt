package com.example.quizapp.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.quizapp.adapter.MyQuizzesAdapter
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.data.Quiz
import com.example.quizapp.databinding.FragmentMyQuizzesBinding
import com.example.quizapp.ui.AddQuestionActivity
import com.example.quizapp.util.Session
import kotlinx.coroutines.launch

class MyQuizzesFragment : Fragment() {

    private var _binding: FragmentMyQuizzesBinding? = null
    private val binding get() = _binding!!
    private val db by lazy { AppDatabase.getInstance(requireContext()) }
    private lateinit var adapter: MyQuizzesAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMyQuizzesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        loadQuizzes()
    }

    private fun setupRecyclerView() {
        adapter = MyQuizzesAdapter(emptyList(),
            onEdit = { quiz ->
                val intent = Intent(requireContext(), AddQuestionActivity::class.java)
                intent.putExtra("quizId", quiz.id)
                intent.putExtra("quizTitle", quiz.title)
                startActivity(intent)
            },
            onDelete = { quiz ->
                showDeleteConfirm(quiz)
            }
        )
        binding.recyclerQuizzes.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerQuizzes.adapter = adapter
    }

    private fun loadQuizzes() {
        val user = Session.currentUser ?: return
        lifecycleScope.launch {
            val quizzes = db.quizDao().getByCreator(user.id)
            adapter.submitList(quizzes)
            binding.textEmpty.visibility = if (quizzes.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun showDeleteConfirm(quiz: Quiz) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Content")
            .setMessage("Are you sure you want to delete '${quiz.title}'? This will also remove all student results for this quiz.")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    db.quizDao().delete(quiz)
                    loadQuizzes()
                    Toast.makeText(requireContext(), "Quiz deleted", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadQuizzes()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
