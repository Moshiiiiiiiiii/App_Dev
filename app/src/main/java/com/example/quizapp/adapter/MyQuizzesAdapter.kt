package com.example.quizapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.quizapp.data.Quiz
import com.example.quizapp.data.QuizType
import com.example.quizapp.databinding.ItemMyQuizBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MyQuizzesAdapter(
    private var items: List<Quiz>,
    private val onEdit: (Quiz) -> Unit,
    private val onDelete: (Quiz) -> Unit
) : RecyclerView.Adapter<MyQuizzesAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemMyQuizBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMyQuizBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val quiz = items[position]
        
        holder.binding.textTitle.text = quiz.title
        holder.binding.textSubtitle.text = quiz.description.ifEmpty { "No description" }
        
        val typeLabel = if (quiz.type == QuizType.EXAM) "EXAM" else "QUIZ"
        holder.binding.textTypeBadge.text = typeLabel
        holder.binding.textTypeBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(
            android.graphics.Color.parseColor(if (quiz.type == QuizType.EXAM) "#F57C00" else "#2196F3")
        )

        if (quiz.scheduledDate > 0) {
            val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(quiz.scheduledDate))
            holder.binding.textSchedule.text = "Scheduled: $dateStr"
            holder.binding.textSchedule.visibility = android.view.View.VISIBLE
        } else {
            holder.binding.textSchedule.visibility = android.view.View.GONE
        }

        holder.itemView.setOnClickListener { onEdit(quiz) }
        holder.binding.buttonDelete.setOnClickListener { onDelete(quiz) }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newList: List<Quiz>) {
        items = newList
        notifyDataSetChanged()
    }
}
