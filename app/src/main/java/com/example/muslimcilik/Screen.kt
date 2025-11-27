package com.example.muslimcilik

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {

    // Auth
    object Welcome : Screen("welcome", "Welcome")
    object Login : Screen("login", "Login")
    object Register : Screen("register", "Register")

    // Home
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Profile : Screen("profile", "Profil", Icons.Default.Person)

    // Story
    object Story : Screen("story", "Cerita", Icons.Default.Book)
    object DetailStory : Screen("detail_story/{storyId}", "Detail")

    // Quiz
    object QuizList : Screen("quiz_list", "Kuis", Icons.Default.Quiz)
    object QuizHistory : Screen("quiz_history", "Riwayat")
    object PlayQuiz : Screen("play_quiz/{quizId}", "Main Quiz")
    object ResultQuiz : Screen("result_quiz/{score}", "Hasil")

    // Profile Editing
    object EditUsername : Screen("edit_username", "Ganti Username")
    object EditPassword : Screen("edit_password", "Ganti Password")
    object EditPhoto : Screen("edit_photo", "Edit Foto")
}

