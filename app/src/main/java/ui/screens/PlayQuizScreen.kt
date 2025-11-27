package com.example.muslimcilik.ui.screens.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.muslimcilik.data.quizList
import com.example.muslimcilik.data.UserSession
import com.example.muslimcilik.database.AppDatabase
import com.example.muslimcilik.database.QuizHistory
import com.example.muslimcilik.ui.theme.DarkGreenPrimary
import com.example.muslimcilik.ui.theme.LightGreenBg
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PlayQuizScreen(navController: NavController, quizId: Int) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context) }

    val quiz = quizList.find { it.id == quizId } ?: quizList[0]

    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    val answers = remember { mutableStateMapOf<Int, Boolean>() }

    val currentQuestion = quiz.questions.getOrNull(currentQuestionIndex)
    val totalQuestions = quiz.questions.size

    if (currentQuestion != null) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightGreenBg)
                .padding(16.dp)
        ) {

            // HEADER
            Row(verticalAlignment = Alignment.CenterVertically) {

                Icon(
                    Icons.Default.Close,
                    contentDescription = "Close",
                    modifier = Modifier.clickable { navController.popBackStack() }
                )

                Spacer(modifier = Modifier.width(16.dp))

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(totalQuestions) { index ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .background(
                                    if (index <= currentQuestionIndex) DarkGreenPrimary else Color.LightGray,
                                    RoundedCornerShape(4.dp)
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                "Pertanyaan ${currentQuestionIndex + 1}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreenPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                currentQuestion.questionText,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(32.dp))

            // PILIHAN JAWABAN
            currentQuestion.options.forEachIndexed { index, optionText ->

                val isSelected = selectedOptionIndex == index

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .border(
                            width = 2.dp,
                            color = if (isSelected) DarkGreenPrimary else Color.Gray.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .background(
                            if (isSelected) DarkGreenPrimary.copy(alpha = 0.1f) else Color.Transparent,
                            shape = RoundedCornerShape(24.dp)
                        )
                        .clickable {
                            selectedOptionIndex = index
                            answers[currentQuestionIndex] =
                                index == currentQuestion.correctAnswerIndex
                        }
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .border(
                                    width = 2.dp,
                                    color = if (isSelected) DarkGreenPrimary else Color.Gray,
                                    shape = CircleShape
                                )
                                .padding(4.dp)
                        ) {
                            if (isSelected) {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .background(DarkGreenPrimary, CircleShape)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(optionText, fontSize = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // NAVIGASI SOAL
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = {
                        if (currentQuestionIndex > 0) {
                            currentQuestionIndex--
                            selectedOptionIndex = null
                        }
                    },
                    enabled = currentQuestionIndex > 0
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        null,
                        tint = if (currentQuestionIndex > 0) DarkGreenPrimary else Color.Gray
                    )
                }

                Box(
                    modifier = Modifier
                        .background(DarkGreenPrimary, RoundedCornerShape(8.dp))
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        "${currentQuestionIndex + 1} / $totalQuestions",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = {
                        if (currentQuestionIndex < totalQuestions - 1) {
                            currentQuestionIndex++
                            selectedOptionIndex = null
                        }
                    },
                    enabled = currentQuestionIndex < totalQuestions - 1
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        null,
                        tint = if (currentQuestionIndex < totalQuestions - 1) DarkGreenPrimary else Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // TOMBOL KUMPULKAN
            Button(
                onClick = {

                    val correctCount = answers.values.count { it }
                    val finalScore =
                        (correctCount.toFloat() / totalQuestions.toFloat() * 100).toInt()

                    UserSession.addHistory(quiz.id, quiz.title, finalScore)

                    // SIMPAN DATABASE
                    scope.launch {
                        val user = UserSession.currentUser.value
                        if (user != null) {
                            val date = SimpleDateFormat(
                                "dd MMM yyyy",
                                Locale("id", "ID")
                            ).format(Date())

                            val entry = QuizHistory(
                                userId = user.id,
                                quizId = quiz.id,
                                quizTitle = quiz.title,
                                score = finalScore,
                                date = date
                            )

                            db.quizDao().insertHistory(entry)
                        }
                    }

                    navController.navigate("result_quiz/$finalScore")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Kumpulkan", fontSize = 16.sp)
            }
        }
    }
}
