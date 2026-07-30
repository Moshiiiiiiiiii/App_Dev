package com.example.quizapp.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.quizapp.adapter.SimpleListAdapter
import com.example.quizapp.adapter.SimpleRow
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.databinding.FragmentDashboardHomeBinding
import com.example.quizapp.util.Session
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardHomeFragment : Fragment() {

    private var _binding: FragmentDashboardHomeBinding? = null
    private val binding get() = _binding!!
    private val db by lazy { AppDatabase.getInstance(requireContext()) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.recyclerResponses.layoutManager = LinearLayoutManager(requireContext())
        loadResponses()
    }

    private fun loadResponses() {
        val user = Session.currentUser ?: return
        lifecycleScope.launch {
            val results = db.resultDao().getForTeacher(user.id)
            val rows = results.map { res ->
                val dateStr = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(res.timestamp))
                SimpleRow(
                    title = "${res.studentName} answered ${res.quizTitle}",
                    subtitle = "Score: ${res.score}/${res.totalQuestions} · $dateStr",
                    tag = res
                )
            }
            binding.recyclerResponses.adapter = SimpleListAdapter(rows)
            binding.textEmpty.visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
