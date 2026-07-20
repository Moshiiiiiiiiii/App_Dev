package com.example.quizapp.util

import com.example.quizapp.data.User

/**
 * Holds the currently logged-in user for the lifetime of the app process.
 * Simple approach for a learning/demo project — for production, persist
 * session state (e.g. DataStore) and never keep passwords in memory.
 */
object Session {
    var currentUser: User? = null

    fun logout() {
        currentUser = null
    }
}
