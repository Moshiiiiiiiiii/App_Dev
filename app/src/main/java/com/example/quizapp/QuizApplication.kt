package com.example.quizapp

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class QuizApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Force light mode globally
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
    }
}
