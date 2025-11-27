package com.example.muslimcilik.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.muslimcilik.data.UserSession
import com.example.muslimcilik.ui.theme.DarkGreenPrimary
import com.example.muslimcilik.ui.theme.LightGreenBg
import com.example.muslimcilik.ui.theme.WhiteCard

@Composable
fun ProfileScreen(navController: NavController) {

    val user = UserSession.currentUser.value
    val profileImage = user?.photoUri

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreenBg)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // FOTO PROFIL
        Box(
            modifier = Modifier
                .size(95.dp)
                .clip(CircleShape)
                .background(Color(0xFF2E4E3F)),
            contentAlignment = Alignment.Center
        ) {
            if (!profileImage.isNullOrEmpty()) {
                Image(
                    painter = rememberAsyncImagePainter(profileImage),
                    contentDescription = "Foto Profil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(95.dp)
                        .clip(CircleShape)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Foto Profil",
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(user?.username ?: "-", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(user?.email ?: "-", fontSize = 14.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = { navController.navigate("edit_photo") },
        ) {
            Text("Edit Foto Profil", color = DarkGreenPrimary)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // MENU PILIHAN
        ProfileOptionButton(
            text = "Ganti Nama Pengguna",
            onClick = { navController.navigate("edit_username") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        ProfileOptionButton(
            text = "Ganti Kata Sandi",
            onClick = { navController.navigate("edit_password") }
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                UserSession.logout()
                navController.navigate("welcome") {
                    popUpTo("home") { inclusive = true }
                }
            },
            modifier = Modifier
                .fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(DarkGreenPrimary),
            shape = RoundedCornerShape(50)
        ) {
            Text("Keluar", color = Color.White)
        }
    }
}

@Composable
fun ProfileOptionButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = WhiteCard),
        shape = RoundedCornerShape(50)
    ) {
        Text(text, color = Color.Black)
    }
}
