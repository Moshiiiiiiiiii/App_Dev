package com.example.quizapp.data

import androidx.room.*

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: User): Long

    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    suspend fun login(username: String, password: String): User?

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): User?

    @Query("SELECT * FROM users WHERE role = :role ORDER BY fullName ASC")
    suspend fun getByRole(role: Role): List<User>

    @Query("SELECT * FROM users ORDER BY role ASC, fullName ASC")
    suspend fun getAll(): List<User>

    @Delete
    suspend fun delete(user: User)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int
}
