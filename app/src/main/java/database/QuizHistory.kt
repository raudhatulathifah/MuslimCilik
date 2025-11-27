package com.example.muslimcilik.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_history")
data class QuizHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val userId: Int,
    val quizId: Int,
    val quizTitle: String,
    val score: Int,
    val date: String
)
