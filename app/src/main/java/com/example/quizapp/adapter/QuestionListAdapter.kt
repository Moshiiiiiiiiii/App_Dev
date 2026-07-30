package com.example.quizapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.quizapp.data.Question
import com.example.quizapp.databinding.ItemQuestionBinding

class QuestionListAdapter(
    private var items: List<Question>,
    private val onEdit: (Question) -> Unit,
    private val onDelete: (Question) -> Unit
) : RecyclerView.Adapter<QuestionListAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemQuestionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemQuestionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.textQuestionNum.text = "Q${position + 1}"
        holder.binding.textQuestionText.text = item.text
        
        val correctText = when(item.correctIndex) {
            0 -> "A: ${item.optionA}"
            1 -> "B: ${item.optionB}"
            2 -> "C: ${item.optionC}"
            3 -> "D: ${item.optionD}"
            else -> "Unknown"
        }
        holder.binding.textCorrectAnswer.text = "Correct: $correctText"

        holder.binding.buttonEdit.setOnClickListener { onEdit(item) }
        holder.binding.buttonDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newList: List<Question>) {
        items = newList
        notifyDataSetChanged()
    }
}
