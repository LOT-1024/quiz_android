package com.example.quiztest.util

object AppLogger {
    fun d(tag: String, message: String) {
        try {
            android.util.Log.d(tag, message)
        } catch (_: Throwable) {
            println("[$tag] $message")
        }
    }

    fun w(tag: String, message: String, throwable: Throwable? = null) {
        try {
            android.util.Log.w(tag, message, throwable)
        } catch (_: Throwable) {
            println("[$tag] WARN: $message ${throwable?.message ?: ""}")
        }
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        try {
            android.util.Log.e(tag, message, throwable)
        } catch (_: Throwable) {
            println("[$tag] ERROR: $message ${throwable?.message ?: ""}")
        }
    }
}
