package com.example.quizapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Role {
    ADMIN,   // system administrator
    TEACHER, // quiz / account creator
    STUDENT
}

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    // NOTE: for a real production app, never store plain-text passwords.
    // Hash with something like BCrypt/Argon2 before storing.
    val password: String,
    val fullName: String,
    val role: Role
)
