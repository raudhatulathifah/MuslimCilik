package com.example.muslimcilik.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.muslimcilik.data.UserSession
import com.example.muslimcilik.database.AppDatabase
import com.example.muslimcilik.ui.theme.DarkGreenPrimary
import kotlinx.coroutines.launch

@Composable
fun EditUsernameScreen(navController: NavController) {

    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val scope = rememberCoroutineScope()

    val currentUser = UserSession.currentUser.value
    var newName by remember { mutableStateOf(currentUser?.username ?: "") }

    if (currentUser == null) {
        Toast.makeText(context, "User tidak ditemukan", Toast.LENGTH_SHORT).show()
        navController.popBackStack()
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f)),
        contentAlignment = Alignment.Center
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(0.9f),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                Text("Ganti Nama Pengguna", fontWeight = FontWeight.Bold, fontSize = 18.sp)

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Nama Baru") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    OutlinedButton(onClick = { navController.popBackStack() }) {
                        Text("Batal")
                    }

                    Button(
                        onClick = {
                            if (newName.isBlank()) return@Button

                            scope.launch {
                                db.userDao().updateUsername(currentUser.id, newName)

                                val updatedUser = db.userDao().getUserByEmail(currentUser.email)
                                if (updatedUser != null) {
                                    UserSession.refreshUser(updatedUser)
                                }

                                navController.popBackStack()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary)
                    ) {
                        Text("Simpan", color = Color.White)
                    }
                }
            }
        }
    }
}

