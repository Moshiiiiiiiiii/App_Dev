package com.example.quizapp.data

import androidx.room.*

@Dao
interface QuizDao {

    @Insert
    suspend fun insert(quiz: Quiz): Long

    @Update
    suspend fun update(quiz: Quiz)

    @Delete
    suspend fun delete(quiz: Quiz)

    @Query("SELECT * FROM quizzes ORDER BY id DESC")
    suspend fun getAll(): List<Quiz>

    @Query("SELECT * FROM quizzes WHERE createdByUserId = :userId ORDER BY id DESC")
    suspend fun getByCreator(userId: Long): List<Quiz>

    @Query("SELECT * FROM quizzes WHERE id = :quizId LIMIT 1")
    suspend fun getById(quizId: Long): Quiz?
}
