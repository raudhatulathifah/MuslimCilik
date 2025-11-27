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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.muslimcilik.data.UserSession
import com.example.muslimcilik.database.AppDatabase
import com.example.muslimcilik.ui.theme.DarkGreenPrimary
import kotlinx.coroutines.launch

@Composable
fun EditPasswordScreen(navController: NavController) {

    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val scope = rememberCoroutineScope()

    val currentUser = UserSession.currentUser.value

    var currentPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }

    // Jika user null → langsung keluar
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

                Text("Ganti Kata Sandi", fontWeight = FontWeight.Bold, fontSize = 18.sp)

                Spacer(Modifier.height(12.dp))

                PasswordInputField(
                    label = "Kata Sandi Saat Ini",
                    value = currentPass,
                    onValueChange = { currentPass = it }
                )

                Spacer(Modifier.height(10.dp))

                PasswordInputField(
                    label = "Kata Sandi Baru",
                    value = newPass,
                    onValueChange = { newPass = it }
                )

                Spacer(Modifier.height(10.dp))

                PasswordInputField(
                    label = "Konfirmasi Kata Sandi Baru",
                    value = confirmPass,
                    onValueChange = { confirmPass = it }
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

                            if (currentPass != currentUser.password) {
                                Toast.makeText(context, "Password lama salah!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            if (newPass != confirmPass) {
                                Toast.makeText(context, "Konfirmasi tidak cocok!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            scope.launch {
                                db.userDao().updatePassword(currentUser.id, newPass)

                                val updatedUser = db.userDao().getUserByEmail(currentUser.email)
                                if (updatedUser != null) {
                                    UserSession.refreshUser(updatedUser)
                                }

                                Toast.makeText(context, "Password berhasil diubah!", Toast.LENGTH_SHORT).show()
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

@Composable
fun PasswordInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
