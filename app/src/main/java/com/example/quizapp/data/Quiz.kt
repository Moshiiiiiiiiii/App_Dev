package com.example.quizapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quizzes")
data class Quiz(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val createdByUserId: Long,
    val createdByName: String,
    val timeLimitMinutes: Int = 0 // 0 = no limit
)
