package com.example.muslimcilik.data

data class QuizQuestion(
    val questionText: String,
    val options: List<String>,
    val correctAnswerIndex: Int
)

data class QuizModel(
    val id: Int,
    val title: String,
    val description: String,
    val questions: List<QuizQuestion>
)
