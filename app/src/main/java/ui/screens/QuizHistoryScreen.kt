package com.example.muslimcilik.ui.screens.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.muslimcilik.data.UserSession
import com.example.muslimcilik.ui.theme.DarkGreenPrimary
import com.example.muslimcilik.ui.theme.WhiteCard
import com.example.muslimcilik.ui.theme.LightGreenBg
import com.example.muslimcilik.ui.theme.GoldAccent

@Composable
fun QuizHistoryScreen(navController: NavController) {

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreenBg)
            .padding(16.dp)
    ) {

        // ============================
        //         TITLE
        // ============================
        item {
            Text(
                "Riwayat",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ============================
            //    CARD JUMLAH KUIS
            // ============================
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B4D3E)),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(vertical = 28.dp, horizontal = 20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Kuis Diselesaikan",
                        fontSize = 15.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(50)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = UserSession.quizHistory.size.toString(),
                            fontSize = 34.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Total Kuis yang Pernah Kamu Kerjakan",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.75f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "Kuis yang Diselesaikan",
                fontWeight = FontWeight.Bold,
                color = DarkGreenPrimary,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        // ==============================
        //      LIST RIWAYAT ITEM
        // ==============================
        if (UserSession.quizHistory.isNotEmpty()) {
            items(UserSession.quizHistory) { history ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = WhiteCard),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {

                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(Color(0xFFE0E0E0), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Image, null, tint = Color.Gray)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                history.quizTitle,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row {
                                Text(
                                    "Tanggal: ${history.date}",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    "Nilai: ${history.score}",
                                    fontSize = 10.sp,
                                    color = DarkGreenPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Button(
                            onClick = {
                                navController.navigate("play_quiz/${history.quizId}")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.height(30.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("Kerjakan Lagi", fontSize = 10.sp)
                        }
                    }
                }
            }
        } else {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Belum ada riwayat.", color = Color.Gray)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}
