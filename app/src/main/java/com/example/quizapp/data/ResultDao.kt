package com.example.quizapp.data

import androidx.room.*

@Dao
interface ResultDao {

    @Insert
    suspend fun insert(result: QuizResult): Long

    @Query("SELECT * FROM quiz_results WHERE studentId = :studentId ORDER BY timestamp DESC")
    suspend fun getForStudent(studentId: Long): List<QuizResult>

    @Query("SELECT * FROM quiz_results WHERE quizId = :quizId ORDER BY timestamp DESC")
    suspend fun getForQuiz(quizId: Long): List<QuizResult>

    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC")
    suspend fun getAll(): List<QuizResult>

    @Query("SELECT * FROM quiz_results WHERE quizId IN (SELECT id FROM quizzes WHERE createdByUserId = :teacherId) ORDER BY timestamp DESC")
    suspend fun getForTeacher(teacherId: Long): List<QuizResult>

    @Query("SELECT * FROM quiz_results WHERE quizId = :quizId AND studentId = :studentId LIMIT 1")
    suspend fun getResultForStudent(quizId: Long, studentId: Long): QuizResult?
}
