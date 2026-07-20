package com.example.quizapp.data

import androidx.room.*

@Dao
interface QuestionDao {

    @Insert
    suspend fun insert(question: Question): Long

    @Delete
    suspend fun delete(question: Question)

    @Query("SELECT * FROM questions WHERE quizId = :quizId ORDER BY id ASC")
    suspend fun getForQuiz(quizId: Long): List<Question>

    @Query("SELECT COUNT(*) FROM questions WHERE quizId = :quizId")
    suspend fun countForQuiz(quizId: Long): Int
}
