package com.example.muslimcilik.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import com.example.muslimcilik.data.User
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class QuizResult(
    val quizId: Int,
    val quizTitle: String,
    val score: Int,
    val date: String
)

object UserSession {

    var currentUser = mutableStateOf<User?>(null)
    var isLoggedIn = false

    var profileImageUri = mutableStateOf<String?>(null)

    val quizHistory = mutableStateListOf<QuizResult>()


    fun login(user: User) {
        currentUser.value = user
        isLoggedIn = true
    }

    fun logout() {
        currentUser.value = null
        isLoggedIn = false
        profileImageUri.value = null
        quizHistory.clear()
    }

    fun refreshUser(updated: User) {
        currentUser.value = updated
    }

    fun addHistory(id: Int, title: String, score: Int) {
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        quizHistory.add(
            0,
            QuizResult(id, title, score, date)
        )
        fun refreshUser(user: User) {
            currentUser.value = user
        }
    }
}
