package com.example.quizapp.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "quiz_results",
    foreignKeys = [
        ForeignKey(
            entity = Quiz::class,
            parentColumns = ["id"],
            childColumns = ["quizId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("quizId")]
)
data class QuizResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quizId: Long,
    val quizTitle: String,
    val studentId: Long,
    val studentName: String,
    val score: Int,
    val totalQuestions: Int,
    val userAnswersJson: String = "", // Map of questionIndex to chosenOptionIndex
    val timestamp: Long = System.currentTimeMillis()
)
