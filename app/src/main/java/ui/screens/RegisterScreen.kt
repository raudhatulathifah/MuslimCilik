package com.example.muslimcilik.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.muslimcilik.Screen
import com.example.muslimcilik.data.User
import com.example.muslimcilik.database.AppDatabase
import com.example.muslimcilik.ui.theme.DarkGreenPrimary
import com.example.muslimcilik.ui.components.CustomButton
import com.example.muslimcilik.ui.components.CustomTextField
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(navController: NavController) {

    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            "Registrasi",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreenPrimary
        )

        Spacer(modifier = Modifier.height(32.dp))

        CustomTextField(
            value = name,
            onValueChange = { name = it },
            label = "Nama Pengguna"
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email"
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomTextField(
            value = password,
            onValueChange = { password = it },
            label = "Kata Sandi",
            isPassword = true
        )

        Spacer(modifier = Modifier.height(32.dp))

        CustomButton(
            text = "Registrasi",
            onClick = {
                if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(context, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@CustomButton
                }

                scope.launch {
                    db.userDao().insertUser(
                        User(username = name, email = email, password = password)
                    )

                    Toast.makeText(context, "Registrasi berhasil!", Toast.LENGTH_SHORT).show()
                    navController.navigate(Screen.Login.route)
                }
            }
        )
    }
}
