package com.example.muslimcilik.ui.screens.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.muslimcilik.Screen
import com.example.muslimcilik.data.UserSession
import com.example.muslimcilik.data.quizList
import com.example.muslimcilik.ui.theme.DarkGreenPrimary
import com.example.muslimcilik.ui.theme.LightGreenBg
import com.example.muslimcilik.ui.theme.WhiteCard

@Composable
fun QuizListScreen(navController: NavController) {

    val userName = UserSession.currentUser.value?.username ?: "Sobat Cilik"
    val userEmail = UserSession.currentUser.value?.email ?: "Belum Login"

    // 🔍 State pencarian
    var searchQuery by remember { mutableStateOf("") }

    // 🔍 Filter kuis
    val filteredQuiz = quizList.filter {
        it.title.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreenBg)
            .padding(16.dp)
    ) {

        // Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.AccountCircle,
                    contentDescription = null,
                    modifier = Modifier.size(50.dp),
                    tint = DarkGreenPrimary
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text("Halo, $userName", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(userEmail, fontSize = 12.sp, color = Color.Gray)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        navController.navigate(Screen.QuizHistory.route)
                    }
                ) {
                    Icon(Icons.Default.History, "Riwayat", tint = DarkGreenPrimary)
                    Text("Riwayat", fontSize = 10.sp, color = DarkGreenPrimary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "Yuk, Main sambil Belajar Agama Islam!",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreenPrimary
            )

            Text(
                "Asah pengetahuanmu dengan kuis seru!",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 🔍 SEARCH BAR yang benar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari kuis...") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                trailingIcon = { Icon(Icons.Default.Search, null) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = WhiteCard,
                    unfocusedContainerColor = WhiteCard
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "Kuis Tersedia",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreenPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Daftar kuis berdasarkan filter
        items(filteredQuiz) { quiz ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = WhiteCard),
                shape = MaterialTheme.shapes.medium,
                elevation = CardDefaults.cardElevation(2.dp)
            ) {

                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color(0xFFE0E0E0), MaterialTheme.shapes.medium),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Image, null, tint = Color.Gray)
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(quiz.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            quiz.description,
                            fontSize = 10.sp,
                            color = Color.Gray,
                            maxLines = 2
                        )
                    }

                    Button(
                        onClick = {
                            navController.navigate("play_quiz/${quiz.id}")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary),
                        shape = MaterialTheme.shapes.small,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Kerjakan", fontSize = 12.sp)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}
