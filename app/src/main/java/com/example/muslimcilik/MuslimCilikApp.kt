package com.example.muslimcilik

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.muslimcilik.ui.theme.LightGreenBg
import com.example.muslimcilik.ui.theme.WhiteCard

// Screens
import com.example.muslimcilik.ui.screens.WelcomeScreen
import com.example.muslimcilik.ui.screens.LoginScreen
import com.example.muslimcilik.ui.screens.RegisterScreen
import com.example.muslimcilik.ui.screens.HomeScreen
import com.example.muslimcilik.ui.screens.ProfileScreen
import com.example.muslimcilik.ui.screens.StoryScreen
import com.example.muslimcilik.ui.screens.DetailStoryScreen

// Edit screens (pastikan file ini ada di projectmu)
import com.example.muslimcilik.ui.screens.EditUsernameScreen
import com.example.muslimcilik.ui.screens.EditPasswordScreen
import com.example.muslimcilik.ui.screens.EditPhotoScreen


// Quiz Screens
import com.example.muslimcilik.ui.screens.quiz.QuizListScreen
import com.example.muslimcilik.ui.screens.quiz.QuizHistoryScreen
import com.example.muslimcilik.ui.screens.quiz.PlayQuizScreen
import com.example.muslimcilik.ui.screens.quiz.ResultQuizScreen

@Composable
fun MuslimCilikApp() {

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Story.route,
        Screen.QuizList.route,
        Screen.QuizHistory.route,
        Screen.Profile.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = WhiteCard) {
                    listOf(
                        Screen.Home,
                        Screen.Story,
                        Screen.QuizList,
                        Screen.Profile
                    ).forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon!!, contentDescription = null) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route
                                    || (screen == Screen.QuizList && currentRoute == Screen.QuizHistory.route),
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = Screen.Welcome.route,
            modifier = Modifier
                .padding(padding)
                .background(LightGreenBg)
        ) {

            // AUTH
            composable(Screen.Welcome.route) { WelcomeScreen(navController) }
            composable(Screen.Login.route) { LoginScreen(navController) }
            composable(Screen.Register.route) { RegisterScreen(navController) }

            // HOME
            composable(Screen.Home.route) { HomeScreen(navController) }
            composable(Screen.Profile.route) { ProfileScreen(navController) }

            // PROFILE EDIT (tambahan) — pastikan composable screen-nya ada
            composable(Screen.EditUsername.route) { EditUsernameScreen(navController) }
            composable(Screen.EditPassword.route) { EditPasswordScreen(navController) }
            composable(Screen.EditPhoto.route) { EditPhotoScreen(navController) }
            // STORY
            composable(Screen.Story.route) { StoryScreen(navController) }
            composable(
                Screen.DetailStory.route,
                arguments = listOf(navArgument("storyId") { type = NavType.IntType })
            ) { backStack ->
                DetailStoryScreen(
                    navController,
                    storyId = backStack.arguments?.getInt("storyId") ?: 0
                )
            }

            // QUIZ
            composable(Screen.QuizList.route) { QuizListScreen(navController) }
            composable(Screen.QuizHistory.route) { QuizHistoryScreen(navController) }

            composable(
                Screen.PlayQuiz.route,
                arguments = listOf(navArgument("quizId") { type = NavType.IntType })
            ) { backStack ->
                PlayQuizScreen(
                    navController,
                    quizId = backStack.arguments?.getInt("quizId") ?: 0
                )
            }

            composable(
                Screen.ResultQuiz.route,
                arguments = listOf(navArgument("score") { type = NavType.IntType })
            ) { backStack ->
                ResultQuizScreen(
                    navController,
                    score = backStack.arguments?.getInt("score") ?: 0
                )
            }
        }
    }
}
