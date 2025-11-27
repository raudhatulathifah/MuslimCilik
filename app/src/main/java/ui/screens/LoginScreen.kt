package com.example.muslimcilik.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.muslimcilik.Screen
import com.example.muslimcilik.data.UserSession
import com.example.muslimcilik.database.AppDatabase
import com.example.muslimcilik.ui.components.CustomTextField
import com.example.muslimcilik.ui.theme.DarkGreenPrimary
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavController) {

    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center   // ⬅️  Bikin konten berada di tengah layar
    ) {

        Text("Login", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        CustomTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email"
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            isPassword = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    Toast.makeText(context, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                isLoading = true

                scope.launch {
                    val userDao = db.userDao()
                    val user = userDao.getUserByEmail(email)

                    isLoading = false

                    if (user != null && user.password == password) {

                        UserSession.login(user)
                        Toast.makeText(context, "Login berhasil!", Toast.LENGTH_SHORT).show()

                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }

                    } else {
                        Toast.makeText(context, "Email atau password salah", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = DarkGreenPrimary)
        ) {
            Text(if (isLoading) "Memproses..." else "Masuk")
        }
    }
}

