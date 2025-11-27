package com.example.muslimcilik.ui.screens.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.muslimcilik.Screen
import com.example.muslimcilik.ui.theme.LightGreenBg
import com.example.muslimcilik.ui.theme.ScoreGreen

@Composable
fun ResultQuizScreen(navController: NavController, score: Int) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreenBg)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            "Nilai Kamu",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = ScoreGreen
        )

        Spacer(modifier = Modifier.height(32.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(200.dp)
                .background(ScoreGreen, CircleShape)
        ) {
            Text(
                "$score",
                fontSize = 64.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(50.dp))

        Button(
            onClick = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                }
            },
            modifier = Modifier
                .width(200.dp)
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ScoreGreen),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text(
                "Selesai",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
