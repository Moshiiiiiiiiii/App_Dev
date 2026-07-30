package com.example.quizapp.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.quizapp.data.Question
import com.example.quizapp.databinding.ItemReviewRowBinding

data class ReviewItem(
    val question: Question,
    val userChoiceIndex: Int
)

class ReviewAdapter(private val items: List<ReviewItem>) : RecyclerView.Adapter<ReviewAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemReviewRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReviewRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val q = item.question
        
        holder.binding.textQuestionNum.text = "Question ${position + 1}"
        holder.binding.textQuestionText.text = q.text
        
        val options = listOf(q.optionA, q.optionB, q.optionC, q.optionD)
        val userAnsText = if (item.userChoiceIndex in 0..3) options[item.userChoiceIndex] else "Not Answered"
        val correctAnsText = options[q.correctIndex]
        
        holder.binding.textYourAnswer.text = "Your Answer: $userAnsText"
        holder.binding.textCorrectAnswer.text = "Correct Answer: $correctAnsText"
        
        val isCorrect = item.userChoiceIndex == q.correctIndex
        
        if (isCorrect) {
            holder.binding.textStatus.text = "CORRECT"
            holder.binding.textStatus.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#4CAF50"))
            holder.binding.textYourAnswer.setTextColor(Color.parseColor("#4CAF50"))
            holder.binding.cardReview.strokeColor = Color.parseColor("#4CAF50")
            holder.binding.cardReview.setCardBackgroundColor(Color.parseColor("#F1F8E9"))
        } else {
            holder.binding.textStatus.text = "INCORRECT"
            holder.binding.textStatus.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F44336"))
            holder.binding.textYourAnswer.setTextColor(Color.parseColor("#F44336"))
            holder.binding.cardReview.strokeColor = Color.parseColor("#F44336")
            holder.binding.cardReview.setCardBackgroundColor(Color.parseColor("#FFEBEE"))
        }
    }

    override fun getItemCount(): Int = items.size
}
