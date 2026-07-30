package com.example.quizapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.quizapp.data.Quiz
import com.example.quizapp.data.QuizType
import com.example.quizapp.databinding.ItemAvailableQuizBinding

class AvailableQuizAdapter(
    private var items: List<Quiz>,
    private var questionCounts: Map<Long, Int>,
    private val onClick: (Quiz) -> Unit
) : RecyclerView.Adapter<AvailableQuizAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemAvailableQuizBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAvailableQuizBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val quiz = items[position]
        val count = questionCounts[quiz.id] ?: 0
        
        holder.binding.textTitle.text = quiz.title
        holder.binding.textAuthor.text = "By ${quiz.createdByName}"
        holder.binding.textQuestions.text = "$count Questions"
        
        if (quiz.type == QuizType.EXAM) {
            holder.binding.textTypeBadge.text = "EXAM"
            holder.binding.textTypeBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#F57C00") // Orange for Exam
            )
        } else {
            holder.binding.textTypeBadge.text = "QUIZ"
            holder.binding.textTypeBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#1976D2") // Blue for Quiz
            )
        }

        holder.itemView.setOnClickListener { onClick(quiz) }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<Quiz>, newCounts: Map<Long, Int>) {
        items = newItems
        questionCounts = newCounts
        notifyDataSetChanged()
    }
}
