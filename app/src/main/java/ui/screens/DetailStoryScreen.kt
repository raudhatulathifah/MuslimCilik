package com.example.muslimcilik.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.muslimcilik.data.storyList
import com.example.muslimcilik.ui.theme.LightGreenBg

@Composable
fun DetailStoryScreen(navController: NavController, storyId: Int) {

    val story = storyList.find { it.id == storyId } ?: storyList[0]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreenBg)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {

        IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            story.title,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            story.content,
            fontSize = 16.sp,
            textAlign = TextAlign.Justify
        )

        Spacer(modifier = Modifier.height(80.dp))
    }
}
